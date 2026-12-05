package com.example.data.applications

import android.content.BroadcastReceiver
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.drawable.AdaptiveIconDrawable
import android.graphics.drawable.BitmapDrawable
import android.graphics.drawable.Drawable
import android.net.Uri
import android.os.Build
import android.provider.Settings
import android.util.LruCache
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.core.content.ContextCompat
import com.example.data.local.AppFolderEntity
import com.example.data.local.AppMetaDao
import com.example.data.local.AppUserMetaEntity
import com.example.domain.models.AppCategory
import com.example.domain.models.AppFolder
import com.example.domain.models.AppInfo
import java.util.UUID
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class AndroidPackageAppRepository(
    private val context: Context,
    private val appMetaDao: AppMetaDao,
) : AppRepository {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val pm: PackageManager = context.packageManager

    // Memory-efficient LRU cache for app icons (max ~120 icons at 96x96px)
    private val iconCache = LruCache<String, ImageBitmap>(120)
    private val rawInstalledApps = MutableStateFlow<List<InstalledAppRaw>>(emptyList())

    private data class InstalledAppRaw(
        val packageName: String,
        val activityName: String,
        val label: String,
        val category: AppCategory,
        val isSystemApp: Boolean,
    )

    init {
        scope.launch {
            refreshInstalledApps()
        }
    }

    fun observePackageChanges(): Flow<Unit> = callbackFlow {
        val receiver = object : BroadcastReceiver() {
            override fun onReceive(ctx: Context?, intent: Intent?) {
                trySend(Unit)
            }
        }
        val filter = IntentFilter().apply {
            addAction(Intent.ACTION_PACKAGE_ADDED)
            addAction(Intent.ACTION_PACKAGE_REMOVED)
            addAction(Intent.ACTION_PACKAGE_CHANGED)
            addDataScheme("package")
        }
        ContextCompat.registerReceiver(
            context,
            receiver,
            filter,
            ContextCompat.RECEIVER_NOT_EXPORTED,
        )
        awaitClose {
            try {
                context.unregisterReceiver(receiver)
            } catch (_: Exception) {
            }
        }
    }

    override fun observeInstalledApps(): Flow<List<AppInfo>> =
        combine(rawInstalledApps, appMetaDao.observeAllMeta()) { installed, metaList ->
            val metaByPkg = metaList.associateBy { it.packageName }
            installed.map { raw ->
                val meta = metaByPkg[raw.packageName]
                AppInfo(
                    packageName = raw.packageName,
                    activityName = raw.activityName,
                    label = raw.label,
                    category = raw.category,
                    isSystemApp = raw.isSystemApp,
                    isFavorite = meta?.isFavorite ?: false,
                    isPinnedToHome = meta?.isPinnedToHome ?: false,
                    isHidden = meta?.isHidden ?: false,
                    folderId = meta?.folderId,
                    lastLaunchedEpochMs = meta?.lastLaunchedEpochMs ?: 0L,
                    sortOrder = meta?.sortOrder ?: 0,
                )
            }
        }

    fun observeFolders(): Flow<List<AppFolder>> =
        combine(appMetaDao.observeFolders(), appMetaDao.observeAllMeta()) { folders, metaList ->
            folders.map { folder ->
                AppFolder(
                    id = folder.id,
                    name = folder.name,
                    appPackages = metaList
                        .filter { it.folderId == folder.id && !it.isHidden }
                        .sortedBy { it.sortOrder }
                        .map { it.packageName },
                )
            }
        }

    override suspend fun refreshInstalledApps() = withContext(Dispatchers.IO) {
        val mainIntent = Intent(Intent.ACTION_MAIN, null).apply {
            addCategory(Intent.CATEGORY_LAUNCHER)
        }
        val resolveInfos = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            pm.queryIntentActivities(
                mainIntent,
                PackageManager.ResolveInfoFlags.of(0L),
            )
        } else {
            @Suppress("DEPRECATION")
            pm.queryIntentActivities(mainIntent, 0)
        }

        val mapped = resolveInfos
            .asSequence()
            .filter { it.activityInfo != null && it.activityInfo.packageName != context.packageName }
            .distinctBy { "${it.activityInfo.packageName}/${it.activityInfo.name}" }
            .map { info ->
                val appInfo = info.activityInfo.applicationInfo
                val label = info.loadLabel(pm)?.toString()?.trim().orEmpty()
                    .ifEmpty { info.activityInfo.packageName }
                val isSystem = (appInfo.flags and ApplicationInfo.FLAG_SYSTEM) != 0
                InstalledAppRaw(
                    packageName = info.activityInfo.packageName,
                    activityName = info.activityInfo.name,
                    label = label,
                    category = resolveCategory(appInfo, info.activityInfo.packageName, label, isSystem),
                    isSystemApp = isSystem,
                )
            }
            .sortedBy { it.label.lowercase() }
            .toList()

        rawInstalledApps.value = mapped

        // Seed sensible initial favorites & pinned apps once from REAL installed apps (no fake apps)
        seedInitialShortcutsIfNeeded(mapped)
    }

    private suspend fun seedInitialShortcutsIfNeeded(installed: List<InstalledAppRaw>) {
        if (installed.isEmpty()) return
        val existingMeta = mutableListOf<AppUserMetaEntity>()
        for (app in installed.take(12)) {
            appMetaDao.getMeta(app.packageName)?.let { existingMeta.add(it) }
        }
        // Only auto-pin a few real installed apps on very first launch when no pinned/favorite exists yet
        val anyMeta = installed.any { appMetaDao.getMeta(it.packageName) != null }
        if (!anyMeta) {
            installed.take(8).forEachIndexed { index, raw ->
                appMetaDao.upsertMeta(
                    AppUserMetaEntity(
                        packageName = raw.packageName,
                        isFavorite = index < 5,
                        isPinnedToHome = true,
                        sortOrder = index,
                    )
                )
            }
        }
    }

    suspend fun getOrLoadAppIcon(packageName: String, activityName: String): ImageBitmap? {
        val key = "$packageName/$activityName"
        iconCache.get(key)?.let { return it }

        return withContext(Dispatchers.IO) {
            try {
                val component = ComponentName(packageName, activityName)
                val drawable = try {
                    pm.getActivityIcon(component)
                } catch (_: Exception) {
                    pm.getApplicationIcon(packageName)
                }
                val bitmap = drawableToBitmap(drawable, 96)
                val imageBitmap = bitmap.asImageBitmap()
                iconCache.put(key, imageBitmap)
                imageBitmap
            } catch (_: Exception) {
                null
            }
        }
    }

    override suspend fun launchApp(packageName: String, activityName: String): Boolean {
        val launched = withContext(Dispatchers.Main) {
            try {
                val componentIntent = Intent(Intent.ACTION_MAIN).apply {
                    addCategory(Intent.CATEGORY_LAUNCHER)
                    component = ComponentName(packageName, activityName)
                    flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED
                }
                context.startActivity(componentIntent)
                true
            } catch (_: Exception) {
                try {
                    val fallback = pm.getLaunchIntentForPackage(packageName)?.apply {
                        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    }
                    if (fallback != null) {
                        context.startActivity(fallback)
                        true
                    } else {
                        false
                    }
                } catch (_: Exception) {
                    false
                }
            }
        }
        if (launched) {
            withContext(Dispatchers.IO) {
                val current = appMetaDao.getMeta(packageName) ?: AppUserMetaEntity(packageName)
                appMetaDao.upsertMeta(current.copy(lastLaunchedEpochMs = System.currentTimeMillis()))
            }
        }
        return launched
    }

    override suspend fun toggleFavorite(packageName: String) = withContext(Dispatchers.IO) {
        val current = appMetaDao.getMeta(packageName) ?: AppUserMetaEntity(packageName)
        appMetaDao.upsertMeta(current.copy(isFavorite = !current.isFavorite))
    }

    suspend fun togglePinnedToHome(packageName: String) = withContext(Dispatchers.IO) {
        val current = appMetaDao.getMeta(packageName) ?: AppUserMetaEntity(packageName)
        appMetaDao.upsertMeta(current.copy(isPinnedToHome = !current.isPinnedToHome))
    }

    override suspend fun toggleHidden(packageName: String) = withContext(Dispatchers.IO) {
        val current = appMetaDao.getMeta(packageName) ?: AppUserMetaEntity(packageName)
        appMetaDao.upsertMeta(
            current.copy(
                isHidden = !current.isHidden,
                isPinnedToHome = if (!current.isHidden) false else current.isPinnedToHome,
                isFavorite = if (!current.isHidden) false else current.isFavorite,
            )
        )
    }

    suspend fun createFolder(name: String, initialPackageName: String? = null) =
        withContext(Dispatchers.IO) {
            val trimmed = name.trim()
            if (trimmed.isEmpty()) return@withContext
            val folderId = UUID.randomUUID().toString()
            appMetaDao.upsertFolder(AppFolderEntity(id = folderId, name = trimmed))
            if (initialPackageName != null) {
                val current = appMetaDao.getMeta(initialPackageName)
                    ?: AppUserMetaEntity(initialPackageName)
                appMetaDao.upsertMeta(
                    current.copy(
                        folderId = folderId,
                        isPinnedToHome = true,
                    )
                )
            }
        }

    suspend fun moveAppToFolder(packageName: String, folderId: String?) =
        withContext(Dispatchers.IO) {
            val current = appMetaDao.getMeta(packageName) ?: AppUserMetaEntity(packageName)
            appMetaDao.upsertMeta(current.copy(folderId = folderId))
        }

    suspend fun deleteFolder(folderId: String) = withContext(Dispatchers.IO) {
        appMetaDao.clearFolderFromApps(folderId)
        appMetaDao.deleteFolder(folderId)
    }

    suspend fun swapPinnedOrder(pkgA: String, pkgB: String, orderedPackages: List<String>) =
        withContext(Dispatchers.IO) {
            val mutable = orderedPackages.toMutableList()
            val idxA = mutable.indexOf(pkgA)
            val idxB = mutable.indexOf(pkgB)
            if (idxA >= 0 && idxB >= 0) {
                mutable[idxA] = pkgB
                mutable[idxB] = pkgA
                mutable.forEachIndexed { idx, pkg ->
                    val current = appMetaDao.getMeta(pkg) ?: AppUserMetaEntity(pkg, isPinnedToHome = true)
                    appMetaDao.upsertMeta(current.copy(sortOrder = idx))
                }
            }
        }

    fun openAppInfo(packageName: String) {
        try {
            val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                data = Uri.parse("package:$packageName")
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        } catch (_: Exception) {
        }
    }

    fun requestUninstallApp(packageName: String) {
        try {
            val intent = Intent(Intent.ACTION_DELETE).apply {
                data = Uri.parse("package:$packageName")
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        } catch (_: Exception) {
        }
    }

    private fun resolveCategory(
        appInfo: ApplicationInfo,
        pkg: String,
        label: String,
        isSystem: Boolean,
    ): AppCategory {
        val pkgLower = pkg.lowercase()
        val labelLower = label.lowercase()

        when (appInfo.category) {
            ApplicationInfo.CATEGORY_GAME -> return AppCategory.GAMES
            ApplicationInfo.CATEGORY_AUDIO,
            ApplicationInfo.CATEGORY_VIDEO,
            ApplicationInfo.CATEGORY_IMAGE,
            -> return AppCategory.MULTIMEDIA
            ApplicationInfo.CATEGORY_SOCIAL -> return AppCategory.SOCIAL
            ApplicationInfo.CATEGORY_PRODUCTIVITY -> return AppCategory.OFFICE
            ApplicationInfo.CATEGORY_NEWS -> return AppCategory.INTERNET
            ApplicationInfo.CATEGORY_MAPS -> return AppCategory.TOOLS
        }

        return when {
            pkgLower.contains("browser") || pkgLower.contains("chrome") ||
                pkgLower.contains("firefox") || pkgLower.contains("webview") ||
                labelLower.contains("chrome") || labelLower.contains("tarayıcı") -> AppCategory.INTERNET

            pkgLower.contains("whatsapp") || pkgLower.contains("telegram") ||
                pkgLower.contains("instagram") || pkgLower.contains("messaging") ||
                pkgLower.contains("mms") || pkgLower.contains("dialer") ||
                pkgLower.contains("contacts") || pkgLower.contains("twitter") -> AppCategory.SOCIAL

            pkgLower.contains("docs") || pkgLower.contains("sheets") ||
                pkgLower.contains("slides") || pkgLower.contains("office") ||
                pkgLower.contains("gmail") || pkgLower.contains("mail") ||
                pkgLower.contains("calendar") || pkgLower.contains("keep") ||
                pkgLower.contains("notes") -> AppCategory.OFFICE

            pkgLower.contains("music") || pkgLower.contains("youtube") ||
                pkgLower.contains("gallery") || pkgLower.contains("photos") ||
                pkgLower.contains("camera") || pkgLower.contains("video") ||
                pkgLower.contains("spotify") -> AppCategory.MULTIMEDIA

            pkgLower.contains("game") || pkgLower.contains("play.games") -> AppCategory.GAMES

            pkgLower.contains("settings") || pkgLower.contains("vending") ||
                pkgLower.contains("system") || isSystem -> AppCategory.SYSTEM

            else -> AppCategory.TOOLS
        }
    }

    private fun drawableToBitmap(drawable: Drawable, sizePx: Int): Bitmap {
        if (drawable is BitmapDrawable && drawable.bitmap != null) {
            return Bitmap.createScaledBitmap(drawable.bitmap, sizePx, sizePx, true)
        }
        val bitmap = Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O && drawable is AdaptiveIconDrawable) {
            drawable.setBounds(0, 0, canvas.width, canvas.height)
            drawable.draw(canvas)
        } else {
            drawable.setBounds(0, 0, canvas.width, canvas.height)
            drawable.draw(canvas)
        }
        return bitmap
    }
}
