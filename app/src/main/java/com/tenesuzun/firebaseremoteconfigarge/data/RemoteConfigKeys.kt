package com.tenesuzun.firebaseremoteconfigarge.data

/**
 * Remote Config'den gelecek tüm key'lerin merkezi tanımı.
 * Bu sayede typo hatalarından kaçınır ve tek noktadan yönetim sağlarız.
 */
object RemoteConfigKeys {
    // Feature Flags
    const val FEATURE_NEW_DASHBOARD_ENABLED = "feature_new_dashboard_enabled"

    // Force Update
    const val MINIMUM_VERSION_CODE = "minimum_version_code"

    // API Endpoint
    const val API_BASE_URL = "api_base_url"

    // Dynamic UI Texts
    const val BUTTON_TEXT = "button_text"
}
