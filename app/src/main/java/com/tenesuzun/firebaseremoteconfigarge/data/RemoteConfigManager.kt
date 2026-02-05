package com.tenesuzun.firebaseremoteconfigarge.data

import android.util.Log
import com.google.firebase.remoteconfig.FirebaseRemoteConfig
import com.google.firebase.remoteconfig.FirebaseRemoteConfigSettings
import com.tenesuzun.firebaseremoteconfigarge.BuildConfig
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class RemoteConfigManager @Inject constructor() {

    private val remoteConfig: FirebaseRemoteConfig = FirebaseRemoteConfig.getInstance()

    init {
        Log.d("RemoteConfigManager", "=== INIT START ===")

        val configSettings = FirebaseRemoteConfigSettings.Builder()
            .setMinimumFetchIntervalInSeconds(if (BuildConfig.DEBUG) 0 else 3600)
            .build()

        remoteConfig.setConfigSettingsAsync(configSettings)
        remoteConfig.setDefaultsAsync(RemoteConfigDefaults.defaults)

        Log.d("RemoteConfigManager", "=== INIT COMPLETE ===")
    }

    suspend fun fetchAndActivate(): Boolean {
        Log.d("RemoteConfigManager", "=== FETCH START ===")

        return try {
            val result = remoteConfig.fetchAndActivate().await()
            Log.d("RemoteConfigManager", "fetchAndActivate result: $result")
            Log.d("RemoteConfigManager", "Last fetch status: ${remoteConfig.info.lastFetchStatus}")
            Log.d("RemoteConfigManager", "Last fetch time: ${remoteConfig.info.fetchTimeMillis}")

            // Değerleri kontrol et
            val minVersion = remoteConfig.getLong(RemoteConfigKeys.MINIMUM_VERSION_CODE)
            Log.d("RemoteConfigManager", "minimum_version_code value: $minVersion")

            true // fetch başarılı
        } catch (e: Exception) {
            Log.e("RemoteConfigManager", "=== FETCH EXCEPTION ===")
            Log.e("RemoteConfigManager", "Exception type: ${e.javaClass.simpleName}")
            Log.e("RemoteConfigManager", "Exception message: ${e.message}")
            e.printStackTrace()
            false
        }
    }

    fun getBoolean(key: String): Boolean = remoteConfig.getBoolean(key)
    fun isFeatureEnabled(key: String): Boolean = getBoolean(key)
    fun getLong(key: String): Long = remoteConfig.getLong(key)
    fun getMinimumVersionCode(): Int = getLong(RemoteConfigKeys.MINIMUM_VERSION_CODE).toInt()
    fun getString(key: String): String = remoteConfig.getString(key)
    fun getApiBaseUrl(): String = getString(RemoteConfigKeys.API_BASE_URL)
    fun getButtonText(): String = getString(RemoteConfigKeys.BUTTON_TEXT)
}