package com.example.domain.models

enum class WallpaperPreset(val title: String) {
    FYDE_AURORA("Fyde Aurora"),
    NEON_NEBULA("Neon Nebula"),
    ELECTRIC_HORIZON("Elektrik Ufuk"),
    MIDNIGHT_PRISM("Gece Prizması"),
    CUSTOM_PHOTO("Özel Fotoğraf"),
}

enum class ThemeAccentPreset(val title: String) {
    NEON_PURPLE("Neon Mor"),
    ELECTRIC_BLUE("Elektrik Mavi"),
    CYBER_PINK("Pembe & Mor"),
}

enum class AnimationSpeed(val multiplier: Float, val title: String) {
    FAST(0.55f, "Hızlı"),
    BALANCED(1.0f, "Dengeli"),
    SMOOTH(1.45f, "Akıcı"),
}

data class LauncherPreferences(
    val wallpaperPreset: WallpaperPreset = WallpaperPreset.FYDE_AURORA,
    val customWallpaperPath: String = "",
    val accentPreset: ThemeAccentPreset = ThemeAccentPreset.NEON_PURPLE,
    val iconSizeDp: Int = 52,
    val gridColumns: Int = 5,
    val panelTransparency: Float = 0.66f,
    val darkMode: Boolean = true,
    val animationSpeed: AnimationSpeed = AnimationSpeed.BALANCED,
    val fontScale: Float = 1.0f,
    val showDock: Boolean = true,
    val dockMaxItems: Int = 6,
    val weatherCity: String = "İstanbul",
    val weatherLat: Double = 41.0082,
    val weatherLon: Double = 28.9784,
)
