package com.example.domain.usecases

enum class HomeRegionId {
    TOP_STATUS_BAR,
    LEFT_NAVIGATION_PANEL,
    CENTER_APPLICATION_WORKSPACE,
    RIGHT_SYSTEM_INFO_PANEL,
}

data class HomeComponentBlueprint(
    val region: HomeRegionId,
    val codeLabel: String,
    val title: String,
    val elements: List<String>,
)

object LauncherArchitectureSpec {
    val homeBlueprints: List<HomeComponentBlueprint> = listOf(
        HomeComponentBlueprint(
            region = HomeRegionId.TOP_STATUS_BAR,
            codeLabel = "A",
            title = "Üst Durum Çubuğu",
            elements = listOf(
                "ERD Launcher Logosu",
                "Tarih & Saat",
                "Hava Durumu",
                "Wi-Fi & Bluetooth",
                "Pil & Bildirim Göstergesi",
                "Ayarlar Kısayolu",
            ),
        ),
        HomeComponentBlueprint(
            region = HomeRegionId.LEFT_NAVIGATION_PANEL,
            codeLabel = "B",
            title = "Sol Navigasyon Paneli",
            elements = listOf(
                "Ana Ekran",
                "Uygulamalar",
                "Favoriler",
                "Son Kullanılanlar",
                "Dosyalar",
                "Ayarlar",
            ),
        ),
        HomeComponentBlueprint(
            region = HomeRegionId.CENTER_APPLICATION_WORKSPACE,
            codeLabel = "C",
            title = "Orta Uygulama Alanı",
            elements = listOf(
                "Büyük Anlık Arama Çubuğu",
                "8 Uygulama Kategorisi",
                "Gerçek Uygulama İkonları & Klasörler",
                "Favori Dock & Sayfa Kaydırma",
            ),
        ),
        HomeComponentBlueprint(
            region = HomeRegionId.RIGHT_SYSTEM_INFO_PANEL,
            codeLabel = "D",
            title = "Sağ Bilgi Paneli",
            elements = listOf(
                "Büyük Dijital Saat & Tarih",
                "Canlı Hava Durumu",
                "Cihaz Modeli & Android Sürümü",
                "RAM, Depolama, Pil & Hızlı Ayarlar",
            ),
        ),
    )

    val plannedPackages: List<String> = listOf(
        "core/theme • Renk, Tipografi, GlassSurface",
        "core/common • SystemIntentHelper, Roadmap, Result",
        "core/permissions • HOME & Runtime İzin Denetimi",
        "domain/models • AppInfo, Preferences, SystemStatus, Widget",
        "domain/usecases • Kategori, Arama, Masaüstü Blueprint",
        "data/applications • PackageManager Entegrasyon Sözleşmesi",
        "data/settings • DataStore Kalıcı Tercih Sözleşmesi",
        "data/widgets • AppWidgetHost Yaşam Döngüsü Sözleşmesi",
        "presentation/* • home, appdrawer, favorites, search, widgets, settings, systeminfo",
    )
}
