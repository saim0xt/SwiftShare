# SwiftShare

**Fast, Secure, Offline File Sharing for Android**

<p align="center">
  <img src="https://img.shields.io/badge/Android-API%2026%2B-brightgreen.svg" alt="Android API">
  <img src="https://img.shields.io/badge/Kotlin-1.9.20-blue.svg" alt="Kotlin">
  <img src="https://img.shields.io/badge/Jetpack%20Compose-Latest-orange.svg" alt="Compose">
  <img src="https://img.shields.io/badge/License-MIT-yellow.svg" alt="License">
</p>

## 🚀 Features

- **📡 Wi-Fi Direct Transfer**: Fast peer-to-peer file sharing without internet
- **🔒 AES-256 Encryption**: Military-grade security for all transfers
- **✨ Beautiful UI**: Modern Material Design 3 with smooth animations
- **📱 100% Offline**: No internet, no cloud, no data leakage
- **⚡ High Speed**: Up to 40+ MB/s transfer speeds
- **📊 Progress Tracking**: Real-time speed and progress monitoring
- **📜 Transfer History**: View past transfers with detailed logs
- **🎨 Dark Theme**: Eye-friendly dark mode with vibrant accents

## 📸 Screenshots

[Home Screen] | [File Selection] | [Transfer Progress]

## 🛠️ Tech Stack

- **Language**: Kotlin
- **UI Framework**: Jetpack Compose
- **Architecture**: MVVM (Model-View-ViewModel)
- **Database**: Room (SQLite)
- **Networking**: Wi-Fi Direct API
- **Security**: AES-256 CBC Encryption
- **Async**: Kotlin Coroutines + Flow
- **Storage**: DataStore Preferences

## 📋 Prerequisites

- Android Studio (latest version)
- Android device with API 26+ (Android 8.0 or higher)
- Wi-Fi Direct support on device
- Physical device recommended (emulator has limited Wi-Fi Direct)

## 🔧 Setup & Installation

### 1. Clone the Repository
```bash
git clone https://github.com/yourusername/swiftshare.git
cd swiftshare
```

### 2. Open in Android Studio
- Open Android Studio
- Select "Open an Existing Project"
- Navigate to the cloned directory
- Wait for Gradle sync to complete

### 3. Build & Run
```bash
# Build APK
./gradlew assembleDebug

# Install on connected device
./gradlew installDebug
```

Or use Android Studio: `Run > Run 'app'`

## 📱 Usage

### Sending Files
1. Tap **"Send Files"** on the home screen
2. Select files from your device
3. Wait for nearby devices to appear
4. Tap on the recipient device
5. Files will be encrypted and transferred

### Receiving Files
1. Tap **"Receive Files"** on the home screen
2. Your device will become discoverable
3. Sender will see your device and connect
4. Files will be received and decrypted automatically

## 🔐 Security

- **AES-256 Encryption**: All files encrypted before transfer
- **CBC Mode**: Cipher Block Chaining with random IV
- **No Cloud Storage**: Files never leave your device network
- **Secure Key Exchange**: Keys exchanged via Wi-Fi Direct pairing
- **Zero Tracking**: No analytics, no telemetry

## 🏗️ Architecture

```
UI Layer (Jetpack Compose)
    ↓
Domain Layer
    ├── EncryptionManager (AES-256)
    ├── WifiDirectManager (P2P Connection)
    ├── TransferManager (File I/O)
    └── FilePickerManager (File Handling)
    ↓
Data Layer
    ├── Room Database (History)
    └── DataStore (Preferences)
```

## 📦 Dependencies

```kotlin
// Jetpack Compose
implementation("androidx.compose.material3:material3")
implementation("androidx.navigation:navigation-compose")

// Room Database
implementation("androidx.room:room-runtime")
implementation("androidx.room:room-ktx")

// Coroutines
implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android")

// DataStore
implementation("androidx.datastore:datastore-preferences")
```

## 🔒 Permissions

The app requires the following permissions:

- `ACCESS_WIFI_STATE` - Check Wi-Fi status
- `CHANGE_WIFI_STATE` - Enable Wi-Fi Direct
- `ACCESS_FINE_LOCATION` - Required for Wi-Fi Direct discovery
- `NEARBY_WIFI_DEVICES` - Android 13+ Wi-Fi Direct
- `READ_MEDIA_*` - Access photos, videos, audio

## 🧪 Testing

Requires **two physical Android devices** for proper testing:

1. **Device A**: Choose "Send Files" → Select files
2. **Device B**: Choose "Receive Files" → Wait for discovery
3. **Device A**: Select Device B from list
4. Monitor transfer progress on both devices

## 🚧 Future Roadmap

- [ ] QR code pairing for easier connections
- [ ] Bluetooth fallback for smaller files
- [ ] Group transfers (multi-device)
- [ ] File compression
- [ ] Pause/Resume transfers
- [ ] Light theme support
- [ ] Cross-platform (iOS) version

## 🤝 Contributing

Contributions are welcome! Please feel free to submit a Pull Request.

1. Fork the repository
2. Create your feature branch (`git checkout -b feature/AmazingFeature`)
3. Commit your changes (`git commit -m 'Add some AmazingFeature'`)
4. Push to the branch (`git push origin feature/AmazingFeature`)
5. Open a Pull Request

## 📄 License

This project is licensed under the MIT License - see the [LICENSE](LICENSE) file for details.

## 👨‍💻 Author

**Your Name**
- GitHub: [@yourusername](https://github.com/yourusername)
- Email: your.email@example.com

## 🙏 Acknowledgments

- Material Design 3 for design inspiration
- Android Wi-Fi Direct API documentation
- Jetpack Compose community

## ⚠️ Disclaimer

This app is for educational and personal use. Always respect privacy and data protection laws when sharing files.

---

**Made with ❤️ using Kotlin & Jetpack Compose**
