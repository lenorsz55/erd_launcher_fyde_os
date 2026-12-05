package com.example.domain.models

enum class AppCategory(val labelTr: String) {
    ALL("Tümü"),
    INTERNET("İnternet"),
    SOCIAL("Sosyal Medya"),
    OFFICE("Ofis"),
    MULTIMEDIA("Multimedya"),
    GAMES("Oyunlar"),
    SYSTEM("Sistem"),
    TOOLS("Araçlar"),
}

data class AppInfo(
    val packageName: String,
    val activityName: String,
    val label: String,
    val category: AppCategory = AppCategory.TOOLS,
    val isSystemApp: Boolean = false,
    val isFavorite: Boolean = false,
    val isPinnedToHome: Boolean = false,
    val isHidden: Boolean = false,
    val folderId: String? = null,
    val lastLaunchedEpochMs: Long = 0L,
    val sortOrder: Int = 0,
)

data class AppFolder(
    val id: String,
    val name: String,
    val appPackages: List<String>,
)
