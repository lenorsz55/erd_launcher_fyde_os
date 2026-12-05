package com.example

import com.example.core.common.LauncherRoadmap
import com.example.domain.models.AnimationSpeed
import com.example.domain.models.AppCategory
import com.example.domain.models.AppInfo
import com.example.domain.models.LauncherPreferences
import com.example.domain.models.WallpaperPreset
import com.example.domain.usecases.LauncherArchitectureSpec
import com.example.presentation.home.ErdLauncherUiState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ErdLauncherUnitTest {

    @Test
    fun `architecture spec contains all 4 home regions and 8 categories`() {
        assertEquals(4, LauncherArchitectureSpec.homeBlueprints.size)
        assertEquals(8, AppCategory.entries.size)
        assertEquals(10, LauncherRoadmap.stages.size)
    }

    @Test
    fun `ui state correctly filters visible, favorite, pinned, and hidden apps`() {
        val apps = listOf(
            AppInfo("pkg.a", "Main", "Browser", AppCategory.INTERNET, isFavorite = true, isPinnedToHome = true),
            AppInfo("pkg.b", "Main", "Notes", AppCategory.OFFICE, isHidden = true, isFavorite = true),
            AppInfo("pkg.c", "Main", "Music", AppCategory.MULTIMEDIA, lastLaunchedEpochMs = 1000L),
        )
        val state = ErdLauncherUiState(installedApps = apps)

        assertEquals(2, state.visibleApps.size)
        assertEquals(1, state.favoriteApps.size)
        assertEquals(1, state.pinnedHomeApps.size)
        assertEquals(1, state.hiddenApps.size)
        assertEquals(1, state.recentApps.size)
        assertFalse(state.visibleApps.any { it.packageName == "pkg.b" })
    }

    @Test
    fun `default preferences stay within safe launcher bounds`() {
        val prefs = LauncherPreferences()
        assertEquals(WallpaperPreset.FYDE_AURORA, prefs.wallpaperPreset)
        assertEquals(AnimationSpeed.BALANCED, prefs.animationSpeed)
        assertTrue(prefs.gridColumns in 3..7)
        assertTrue(prefs.iconSizeDp in 40..72)
        assertTrue(prefs.panelTransparency in 0.25f..0.95f)
    }
}
