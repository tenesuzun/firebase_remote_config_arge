package com.tenesuzun.firebaseremoteconfigarge.data

/**
 * Remote Config için default değerler.
 * Firebase'e bağlanamadığında veya fetch başarısız olduğunda bu değerler kullanılır.
 * Uygulamanın her zaman çalışır durumda kalmasını garanti eder.
 */
object RemoteConfigDefaults {

    val defaults: Map<String, Any> = mapOf(
        // Feature flag default olarak kapalı - yeni özellikler güvenli şekilde açılır
        RemoteConfigKeys.FEATURE_NEW_DASHBOARD_ENABLED to false,

        // Minimum version 1 - hiçbir force update tetiklenmez
        RemoteConfigKeys.MINIMUM_VERSION_CODE to 1L,

        // Production API URL default
        RemoteConfigKeys.API_BASE_URL to "https://api.production.example.com",

        // Default button text
        RemoteConfigKeys.BUTTON_TEXT to "Devam Et"
    )
}
