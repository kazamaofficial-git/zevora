package com.kazamatech.zevora.core

/** Konfigurasi aplikasi (config in code). Ganti nilai placeholder sebelum rilis publik. */
object Config {
    /** Domain server Zevora (API lisensi + website). WAJIB HTTPS. */
    const val API_BASE = "https://zevora.example.com"
    const val SITE_URL = API_BASE

    const val TELEGRAM_USERNAME = "DhilzzKZ"
    const val TELEGRAM_URL = "https://t.me/$TELEGRAM_USERNAME"
    const val CHANNEL_URL = "https://t.me/kazamachannel"

    /** ID iklan reward. Nilai di bawah adalah ID UJI milik Google; ganti dengan ad unit AdMob milikmu. */
    const val REWARDED_AD_UNIT = "ca-app-pub-3940256099942544/5224354917"

    const val PACKAGE = "com.kazamatech.zevora"
}
