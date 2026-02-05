# Firebase Remote Config Demo

Bu proje, Firebase Remote Config'in Android uygulamalarında nasıl kullanılacağını gösteren bir demo uygulamasıdır.

## 🎯 Özellikler

| Özellik | Açıklama | Remote Config Key |
|---------|----------|-------------------|
| **Feature Flag** | Boolean değer ile özellik açma/kapama | `feature_new_dashboard_enabled` |
| **Force Update** | Minimum versiyon kontrolü ile zorunlu güncelleme | `minimum_version_code` |
| **API Endpoint Switch** | String değer ile ortam değiştirme (QA/PROD) | `api_base_url` |
| **Dynamic UI Text** | Dinamik buton metni | `button_text` |

## 🏗️ Mimari

- **MVVM** (Model-View-ViewModel)
- **Hilt** (Dependency Injection)
- **Jetpack Compose** (UI)
- **Kotlin Coroutines** (Asenkron işlemler)
- **StateFlow** (Reaktif state yönetimi)

## 📁 Proje Yapısı

```
app/src/main/java/com/tenesuzun/firebaseremoteconfigarge/
├── FirebaseRemoteConfigApp.kt    # Hilt Application class
├── MainActivity.kt               # Ana Activity
├── data/
│   ├── RemoteConfigKeys.kt       # Remote Config key tanımları
│   ├── RemoteConfigDefaults.kt   # Default değerler
│   └── RemoteConfigManager.kt    # Firebase Remote Config yönetimi
├── di/
│   └── AppModule.kt              # Hilt dependency modülü
└── ui/
    ├── MainScreen.kt             # Ana ekran UI
    ├── MainViewModel.kt          # ViewModel ve UI State
    └── theme/
        ├── Color.kt              # Renk tanımları
        ├── Theme.kt              # Tema ayarları
        └── Type.kt               # Tipografi
```

## 🚀 Kurulum

### 1. Repository'yi Klonla
```bash
git clone https://github.com/YOUR_USERNAME/FirebaseRemoteConfigArge.git
cd FirebaseRemoteConfigArge
```

### 2. Firebase Projesi Oluştur
1. [Firebase Console](https://console.firebase.google.com)'a git
2. Yeni proje oluştur
3. Android uygulaması ekle:
   - Package name: `com.tenesuzun.firebaseremoteconfigarge`
4. `google-services.json` dosyasını indir
5. Dosyayı `app/` klasörüne koy

### 3. Remote Config Parametrelerini Ayarla
Firebase Console → Remote Config → Add Parameter:

| Parameter | Type | Örnek Değer |
|-----------|------|-------------|
| `feature_new_dashboard_enabled` | Boolean | `true` |
| `minimum_version_code` | Number | `1` |
| `api_base_url` | String | `https://api.production.example.com` |
| `button_text` | String | `Devam Et` |

**Önemli:** Parametreleri ekledikten sonra **"Publish Changes"** butonuna basmayı unutma!

### 4. Projeyi Çalıştır
Android Studio'da projeyi aç ve Run butonuna bas.

## 📱 Kullanım Senaryoları

### Feature Flag
- `feature_new_dashboard_enabled = true` → "AÇIK" badge'i gösterir
- `feature_new_dashboard_enabled = false` → "KAPALI" badge'i gösterir

### Force Update
- `minimum_version_code` değeri uygulamanın `versionCode`'undan büyükse → Otomatik popup açılır
- Popup'ta "Güncelle" → Toast mesajı gösterir
- Popup'ta "Kapat" → Kullanıcı uygulamaya devam eder

### API Endpoint Switch
- URL içinde "qa" veya "staging" geçiyorsa → "QA" ortamı gösterilir
- Aksi halde → "PROD" ortamı gösterilir

### Dynamic UI Text
- `button_text` değeri direkt buton üzerinde görüntülenir

## 🔧 Teknik Detaylar

### Remote Config Fetch Stratejisi
```kotlin
// Debug modda: Her seferinde yeni veri çek
// Release modda: 1 saat cache'le
setMinimumFetchIntervalInSeconds(if (BuildConfig.DEBUG) 0 else 3600)
```

### Force Update Mantığı
```kotlin
val needsUpdate = minVersion > currentVersion
val shouldShowDialog = success && needsUpdate
```
- Remote Config **başarılı** alınmalı
- `minimum_version_code` > `BuildConfig.VERSION_CODE` olmalı

## 📦 Kullanılan Kütüphaneler

| Kütüphane | Versiyon | Amaç |
|-----------|----------|------|
| Firebase BOM | 33.7.0 | Firebase dependency yönetimi |
| Firebase Remote Config | - | Uzaktan yapılandırma |
| Hilt | 2.51.1 | Dependency Injection |
| Compose BOM | 2024.09.00 | Jetpack Compose UI |
| KSP | 2.0.21-1.0.27 | Annotation Processing |

## ⚠️ Önemli Notlar

- `google-services.json` dosyası **güvenlik nedeniyle** repository'de yer almaz
- Firebase Console'da değişiklik yaptıktan sonra **Publish Changes** yapmayı unutma
- Debug modda fetch interval 0 olduğu için her seferinde yeni veri çekilir
- Production'da Firebase throttling'e dikkat et (saatte 5 fetch limiti)

## 📄 Lisans

Bu proje eğitim amaçlı oluşturulmuştur.
