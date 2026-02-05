package com.tenesuzun.firebaseremoteconfigarge.ui

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.tenesuzun.firebaseremoteconfigarge.ui.theme.*

@Composable
fun MainScreen(
    modifier: Modifier = Modifier,
    viewModel: MainViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val context = LocalContext.current

    // Toast gösterimi
    LaunchedEffect(uiState.toastMessage) {
        uiState.toastMessage?.let { message ->
            Toast.makeText(context, message, Toast.LENGTH_LONG).show()
            viewModel.clearToast()
        }
    }

    // Force Update Dialog
    if (uiState.showForceUpdateDialog) {
        ForceUpdateDialog(
            currentVersion = uiState.currentVersionCode,
            minimumVersion = uiState.minimumVersionCode,
            onGoToMarket = { viewModel.onGoToMarketClick() },
            onDismiss = { viewModel.onForceUpdateDialogDismiss() }
        )
    }

    if (uiState.isLoading) {
        Box(
            modifier = modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                CircularProgressIndicator(color = Primary)
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = "Remote Config yükleniyor...",
                    color = Color.Gray
                )
            }
        }
    } else {
        Column(
            modifier = modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Header
            Text(
                text = "Firebase Remote Config Demo",
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.Center,
                color = Primary
            )

            // Config Status
            ConfigStatusCard(isConfigFetched = uiState.isConfigFetched)

            // 1. Feature Flag Section
            FeatureFlagCard(
                isEnabled = uiState.isNewDashboardEnabled,
                onClick = { viewModel.onFeatureFlagButtonClick() }
            )

            // 2. Force Update Section
            ForceUpdateCard(
                currentVersion = uiState.currentVersionCode,
                minimumVersion = uiState.minimumVersionCode,
                shouldForceUpdate = uiState.shouldForceUpdate,
                onClick = { viewModel.onForceUpdateButtonClick() }
            )

            // 3. API Endpoint Section
            ApiEndpointCard(
                apiUrl = uiState.apiBaseUrl,
                isQaEnvironment = uiState.isQaEnvironment,
                onClick = { viewModel.onApiEndpointButtonClick() }
            )

            // 4. Dynamic Text Section
            DynamicTextCard(
                buttonText = uiState.buttonText,
                onClick = { viewModel.showToast("Dinamik buton tıklandı! Text: ${uiState.buttonText}") }
            )

            // Refresh Button
            Button(
                onClick = { viewModel.fetchRemoteConfig() },
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = Primary),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("Remote Config'i Yenile")
            }
        }
    }
}

@Composable
fun ConfigStatusCard(isConfigFetched: Boolean) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = if (isConfigFetched) CardStatusSuccess else CardStatusWarning
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
        shape = RoundedCornerShape(12.dp)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .background(
                        color = if (isConfigFetched) Success else Warning,
                        shape = RoundedCornerShape(8.dp)
                    )
                    .padding(8.dp)
            ) {
                Text(
                    text = if (isConfigFetched) "OK" else "!",
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Text(
                text = if (isConfigFetched)
                    "Remote Config başarıyla yüklendi"
                else
                    "Default değerler kullanılıyor",
                fontWeight = FontWeight.Medium,
                color = Color.DarkGray
            )
        }
    }
}

@Composable
fun FeatureFlagCard(
    isEnabled: Boolean,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = CardFeatureFlag),
        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "Feature Flag",
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp,
                color = PrimaryDark
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Boolean değer kontrolü",
                fontSize = 13.sp,
                color = Color.Gray
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Key: feature_new_dashboard_enabled",
                fontSize = 12.sp,
                color = Color.Gray
            )
            Spacer(modifier = Modifier.height(12.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(
                    modifier = Modifier
                        .background(
                            color = if (isEnabled) Success else Error,
                            shape = RoundedCornerShape(8.dp)
                        )
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = if (isEnabled) "AÇIK" else "KAPALI",
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp
                    )
                }
                Spacer(modifier = Modifier.weight(1f))
                Button(
                    onClick = onClick,
                    colors = ButtonDefaults.buttonColors(containerColor = Primary),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text("Test Et")
                }
            }
        }
    }
}

@Composable
fun ForceUpdateCard(
    currentVersion: Int,
    minimumVersion: Int,
    shouldForceUpdate: Boolean,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = if (shouldForceUpdate) CardForceUpdateError else CardForceUpdateOk
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "Force Update",
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp,
                color = if (shouldForceUpdate) Error else Success
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Versiyon kontrolü (Int/Long)",
                fontSize = 13.sp,
                color = Color.Gray
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Key: minimum_version_code",
                fontSize = 12.sp,
                color = Color.Gray
            )
            Spacer(modifier = Modifier.height(12.dp))

            Row(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Mevcut Versiyon: v$currentVersion",
                        fontSize = 14.sp,
                        color = Color.DarkGray
                    )
                    Text(
                        text = "Minimum Versiyon: v$minimumVersion",
                        fontSize = 14.sp,
                        color = Color.DarkGray
                    )
                }
                Column(horizontalAlignment = Alignment.End) {
                    Box(
                        modifier = Modifier
                            .background(
                                color = if (shouldForceUpdate) Error else Success,
                                shape = RoundedCornerShape(8.dp)
                            )
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = if (shouldForceUpdate) "GÜNCELLE" else "GÜNCEL",
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
            Button(
                onClick = onClick,
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (shouldForceUpdate) Error else Success
                ),
                shape = RoundedCornerShape(8.dp)
            ) {
                Text(if (shouldForceUpdate) "Güncelleme Kontrolü" else "Versiyon Kontrolü")
            }
        }
    }
}

@Composable
fun ApiEndpointCard(
    apiUrl: String,
    isQaEnvironment: Boolean,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = if (isQaEnvironment) CardApiQa else CardApiProd
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "API Endpoint Switch",
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp,
                color = if (isQaEnvironment) Warning else Info
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "String değer ile ortam seçimi",
                fontSize = 13.sp,
                color = Color.Gray
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Key: api_base_url",
                fontSize = 12.sp,
                color = Color.Gray
            )
            Spacer(modifier = Modifier.height(12.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .background(
                            color = if (isQaEnvironment) Warning else Info,
                            shape = RoundedCornerShape(8.dp)
                        )
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = if (isQaEnvironment) "QA" else "PROD",
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = apiUrl,
                fontSize = 12.sp,
                color = Color.DarkGray
            )

            Spacer(modifier = Modifier.height(12.dp))
            Button(
                onClick = onClick,
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (isQaEnvironment) Warning else Info
                ),
                shape = RoundedCornerShape(8.dp)
            ) {
                Text("API Bilgisini Göster")
            }
        }
    }
}

@Composable
fun DynamicTextCard(
    buttonText: String,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = CardDynamicText),
        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "Dynamic UI Text",
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp,
                color = Teal
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "String değer ile dinamik metin",
                fontSize = 13.sp,
                color = Color.Gray
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Key: button_text",
                fontSize = 12.sp,
                color = Color.Gray
            )
            Spacer(modifier = Modifier.height(12.dp))

            // Remote Config'den gelen text ile buton
            Button(
                onClick = onClick,
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = TealLight),
                shape = RoundedCornerShape(8.dp)
            ) {
                Text(
                    text = buttonText,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Bu butonun text'i Remote Config'den geliyor",
                fontSize = 11.sp,
                color = Color.Gray,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
fun ForceUpdateDialog(
    currentVersion: Int,
    minimumVersion: Int,
    onGoToMarket: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Color.White,
        shape = RoundedCornerShape(16.dp),
        title = {
            Text(
                text = "Force Update",
                fontWeight = FontWeight.Bold,
                fontSize = 20.sp,
                color = Error
            )
        },
        text = {
            Column {
                Text(
                    text = "Uygulamanın yeni bir sürümü mevcut. Devam etmek için güncelleme yapmanız gerekmektedir.",
                    fontSize = 14.sp,
                    color = Color.DarkGray
                )
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = "Mevcut versiyon: v$currentVersion",
                    fontSize = 13.sp,
                    color = Color.Gray
                )
                Text(
                    text = "Gerekli versiyon: v$minimumVersion",
                    fontSize = 13.sp,
                    color = Color.Gray
                )
            }
        },
        confirmButton = {
            Button(
                onClick = onGoToMarket,
                colors = ButtonDefaults.buttonColors(containerColor = Success),
                shape = RoundedCornerShape(8.dp)
            ) {
                Text("Güncelle")
            }
        },
        dismissButton = {
            OutlinedButton(
                onClick = onDismiss,
                shape = RoundedCornerShape(8.dp)
            ) {
                Text(
                    text = "Kapat",
                    color = Color.Gray
                )
            }
        }
    )
}

