package com.example.core.common

enum class StageStatus {
    COMPLETED,
    IN_PROGRESS,
    PLANNED,
}

data class DevelopmentStage(
    val number: Int,
    val title: String,
    val summary: String,
    val status: StageStatus,
)

object LauncherRoadmap {
    val stages: List<DevelopmentStage> = listOf(
        DevelopmentStage(
            number = 1,
            title = "AŞAMA 1: Proje Mimarisi & Temel Altyapı",
            summary = "Modüler Clean/MVVM paket yapısı, ERD tema & fontlar, özel adaptive ikon, Manifest HOME yapılandırması.",
            status = StageStatus.COMPLETED,
        ),
        DevelopmentStage(
            number = 2,
            title = "AŞAMA 2: FydeOS Tarzı 4 Panelli Ana Ekran",
            summary = "Üst durum çubuğu, sol navigasyon paneli, orta masaüstü alanı ve sağ sistem bilgi paneli.",
            status = StageStatus.PLANNED,
        ),
        DevelopmentStage(
            number = 3,
            title = "AŞAMA 3: Gerçek Uygulama Yönetimi",
            summary = "PackageManager ile yüklü uygulamalar, gerçek ikonlar, başlatma, uzun basma menüsü, gizleme ve klasörler.",
            status = StageStatus.PLANNED,
        ),
        DevelopmentStage(
            number = 4,
            title = "AŞAMA 4: Gelişmiş Arama, Kategoriler & Favoriler",
            summary = "Anlık arama (uygulama, kategori, ayar), 8 kategori filtresi ve favori dock yönetimi.",
            status = StageStatus.PLANNED,
        ),
        DevelopmentStage(
            number = 5,
            title = "AŞAMA 5: Android AppWidgetHost Sistemi",
            summary = "Saat, takvim, hava durumu, pil, sistem ve not widget'ları; ekleme, taşıma, boyutlandırma.",
            status = StageStatus.PLANNED,
        ),
        DevelopmentStage(
            number = 6,
            title = "AŞAMA 6: Kişiselleştirme & DataStore",
            summary = "Dinamik duvar kâğıtları, ikon boyutu, ızgara düzeni, şeffaflık, açık/koyu mod ve kalıcı ayarlar.",
            status = StageStatus.PLANNED,
        ),
        DevelopmentStage(
            number = 7,
            title = "AŞAMA 7: Android Sistem Entegrasyonu",
            summary = "Gerçek Wi-Fi, Bluetooth, pil, RAM, depolama telemetrisi ve sistem ayar kısayolları.",
            status = StageStatus.PLANNED,
        ),
        DevelopmentStage(
            number = 8,
            title = "AŞAMA 8: Hareketler & Akıcı Animasyonlar",
            summary = "Yukarı/aşağı/yatay kaydırma, sürükle-bırak klasörleme ve spring geçiş animasyonları.",
            status = StageStatus.PLANNED,
        ),
        DevelopmentStage(
            number = 9,
            title = "AŞAMA 9: Test & Performans Optimizasyonu",
            summary = "Robolectric CUJ testleri, ikon önbellekleme, düşük RAM profili ve tablet uyumluluk doğrulaması.",
            status = StageStatus.PLANNED,
        ),
        DevelopmentStage(
            number = 10,
            title = "AŞAMA 10: Yayın & Cihaz Doğrulama",
            summary = "Son derleme, varsayılan HOME testleri ve üretim paketi hazırlığı.",
            status = StageStatus.PLANNED,
        ),
    )
}
