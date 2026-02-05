package com.tenesuzun.firebaseremoteconfigarge.ui

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tenesuzun.firebaseremoteconfigarge.BuildConfig
import com.tenesuzun.firebaseremoteconfigarge.data.RemoteConfigKeys
import com.tenesuzun.firebaseremoteconfigarge.data.RemoteConfigManager
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class MainUiState(
    val isLoading: Boolean = true,
    val isConfigFetched: Boolean = false,

    // Feature Flag
    val isNewDashboardEnabled: Boolean = false,

    // Force Update
    val minimumVersionCode: Int = 1,
    val currentVersionCode: Int = BuildConfig.VERSION_CODE,
    val shouldForceUpdate: Boolean = false,
    val showForceUpdateDialog: Boolean = false,

    // API Endpoint
    val apiBaseUrl: String = "",
    val isQaEnvironment: Boolean = false,

    // Dynamic Text
    val buttonText: String = "Devam Et",

    // Toast messages
    val toastMessage: String? = null
)

@HiltViewModel
class MainViewModel @Inject constructor(
    private val remoteConfigManager: RemoteConfigManager
) : ViewModel() {

    private val _uiState = MutableStateFlow(MainUiState())
    val uiState: StateFlow<MainUiState> = _uiState.asStateFlow()

    init {
        fetchRemoteConfig()
    }

    fun fetchRemoteConfig() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }

            val success = remoteConfigManager.fetchAndActivate()

            // Remote Config değerlerini oku
            val isFeatureEnabled = remoteConfigManager.isFeatureEnabled(RemoteConfigKeys.FEATURE_NEW_DASHBOARD_ENABLED)
            val minVersion = remoteConfigManager.getMinimumVersionCode()
            val apiUrl = remoteConfigManager.getApiBaseUrl()
            val btnText = remoteConfigManager.getButtonText()

            val currentVersion = BuildConfig.VERSION_CODE
            val needsUpdate = minVersion > currentVersion
            val isQa = apiUrl.contains("qa", ignoreCase = true) || apiUrl.contains("staging", ignoreCase = true)

            // Remote Config başarılı alındı VE güncelleme gerekiyorsa popup göster
            val shouldShowDialog = success && needsUpdate

            Log.d("RemoteConfig", "=== FORCE UPDATE DEBUG ===")
            Log.d("RemoteConfig", "success: $success")
            Log.d("RemoteConfig", "minVersion: $minVersion")
            Log.d("RemoteConfig", "currentVersion: $currentVersion")
            Log.d("RemoteConfig", "needsUpdate: $needsUpdate")
            Log.d("RemoteConfig", "shouldShowDialog: $shouldShowDialog")

            _uiState.update {
                it.copy(
                    isLoading = false,
                    isConfigFetched = success,
                    isNewDashboardEnabled = isFeatureEnabled,
                    minimumVersionCode = minVersion,
                    shouldForceUpdate = needsUpdate,
                    showForceUpdateDialog = shouldShowDialog,
                    apiBaseUrl = apiUrl,
                    isQaEnvironment = isQa,
                    buttonText = btnText
                )
            }
        }
    }

    fun onFeatureFlagButtonClick() {
        val isEnabled = _uiState.value.isNewDashboardEnabled
        val message = if (isEnabled) {
            "Feature Flag AÇIK - Yeni Dashboard aktif!"
        } else {
            "Feature Flag KAPALI - Eski Dashboard kullanılıyor"
        }
        showToast(message)
    }

    fun onForceUpdateButtonClick() {
        val state = _uiState.value
        if (state.shouldForceUpdate) {
            // Güncelleme gerekiyorsa dialog göster
            _uiState.update { it.copy(showForceUpdateDialog = true) }
        } else {
            showToast("Uygulama güncel!\nMevcut: v${state.currentVersionCode}\nMinimum: v${state.minimumVersionCode}")
        }
    }

    fun onForceUpdateDialogDismiss() {
        _uiState.update { it.copy(showForceUpdateDialog = false) }
    }

    fun onGoToMarketClick() {
        _uiState.update { it.copy(showForceUpdateDialog = false) }
        showToast("Markete yönlendiriliyorsunuz...")
    }

    fun onApiEndpointButtonClick() {
        val state = _uiState.value
        val envType = if (state.isQaEnvironment) "QA/STAGING" else "PRODUCTION"
        val message = "$envType ortamında çalışıyorsunuz\nAPI URL: ${state.apiBaseUrl}"
        showToast(message)
    }

    fun showToast(message: String) {
        _uiState.update { it.copy(toastMessage = message) }
    }

    fun clearToast() {
        _uiState.update { it.copy(toastMessage = null) }
    }
}
