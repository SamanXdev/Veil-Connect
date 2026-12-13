<div align="center">

<img src="app/src/main/res/drawable/ic_veil_logo.png" width="120" alt="Veil Connect icon" />

# Veil Connect

**Freedom for Everyone · آزادی برای همه 🕊️**

An open-source Android toolkit for discovering, testing, organizing, and managing Telegram proxies and V2Ray configurations.

[![Latest Release](https://img.shields.io/github/v/release/SamanXdev/Veil-Connect?color=2ea44f&label=release)](https://github.com/SamanXdev/Veil-Connect/releases/latest)
[![License: MIT](https://img.shields.io/badge/License-MIT-green.svg)](LICENSE)
[![Android](https://img.shields.io/badge/Android-7.0%2B-brightgreen.svg)](https://developer.android.com)
[![Kotlin](https://img.shields.io/badge/Kotlin-2.x-7F52FF.svg)](https://kotlinlang.org)
[![Jetpack Compose](https://img.shields.io/badge/Jetpack%20Compose-Material%203-4285F4.svg)](https://developer.android.com/develop/ui/compose)

[**Download the latest APK**](https://github.com/SamanXdev/Veil-Connect/releases/latest) · [GitHub Profile](https://github.com/SamanXdev)

</div>

---

## 📱 Screenshots

<p align="center">
  <a href="screenshots/01-home.png"><img src="screenshots/01-home.png" width="340" alt="Home screen" /></a>
  <a href="screenshots/02-telegram-proxies.png"><img src="screenshots/02-telegram-proxies.png" width="340" alt="Telegram proxies screen" /></a>
</p>
<p align="center">
  <a href="screenshots/03-v2ray-configs.png"><img src="screenshots/03-v2ray-configs.png" width="340" alt="V2Ray configurations screen" /></a>
  <a href="screenshots/04-settings.png"><img src="screenshots/04-settings.png" width="340" alt="Settings screen" /></a>
</p>
<p align="center">
  <a href="screenshots/05-themes.png"><img src="screenshots/05-themes.png" width="340" alt="Dark and light themes" /></a>
  <a href="screenshots/06-languages.png"><img src="screenshots/06-languages.png" width="340" alt="English and Persian support" /></a>
</p>

---

## 📖 About

Veil Connect is designed to make working with public proxy endpoints and V2Ray configurations easier through a single, practical Android application.

It collects connection information from multiple sources and provides tools to browse, filter, test, organize, and copy available configurations.

### Supported Protocols

| Category | Supported Protocols |
|:---|:---|
| Telegram Proxies | MTProto, SOCKS5 |
| V2Ray Configurations | VLESS, VMess, Trojan, Shadowsocks |

---

## ✨ Features

| Feature | Description |
|:---|:---|
| **Telegram Proxies** | Discover MTProto and SOCKS5 proxies, test latency, copy credentials, and open supported proxies in Telegram. |
| **V2Ray Configurations** | Retrieve and manage VLESS, VMess, Trojan, and Shadowsocks configurations. |
| **TCP Latency Testing** | Measure endpoint response time using real TCP socket connections. |
| **Daily Configurations** | Prepare fresh batches of configurations in different sizes. |
| **Smart Filtering** | Filter by protocol, availability, and latency. |
| **Favorites** | Keep frequently used proxies and configurations organized. |
| **Bulk Copy** | Copy individual configurations or multiple selected items. |
| **Source Manager** | Enable or disable built-in sources and add custom subscription URLs. |
| **Bilingual Interface** | English and Persian language support with RTL layout. |
| **Theme Customization** | Choose between Dark, Light, and System themes. |

---

## 📥 Download

The signed release APK is available on the [Releases](https://github.com/SamanXdev/Veil-Connect/releases/latest) page.

| File | Purpose |
|:---|:---|
| `Veil-Connect-1.0.0-release.apk` | Install directly on an Android device |
| `SHA256SUMS.txt` | Verify the downloaded file |

**Requirements:** Android 7.0 (API 24) or newer.

> If an older build with the `com.aistudio...` package is installed, uninstall it before installing this version. The current package is `com.samanxdev.veilconnect`.

---

## 🛠️ Tech Stack

| Technology | Purpose |
|:---|:---|
| **Kotlin** | Primary programming language |
| **Jetpack Compose** | Declarative UI development |
| **Material 3** | Modern Android design system |
| **Room** | Local database and data persistence |
| **OkHttp** | Networking |
| **Kotlin Coroutines & Flow** | Asynchronous operations and reactive data handling |
| **Gradle Kotlin DSL** | Build configuration |
| **JUnit & Robolectric** | Testing |

---

## 🏗️ Project Structure

```text
app/
└── src/
    └── main/
        ├── java/
        │   └── com/example/
        │       ├── data/
        │       │   ├── local/
        │       │   ├── model/
        │       │   ├── remote/
        │       │   └── repository/
        │       ├── ui/
        │       │   ├── components/
        │       │   ├── screens/
        │       │   ├── theme/
        │       │   └── viewmodel/
        │       └── MainActivity.kt
        └── res/
            └── drawable/
```

---

## 🚀 Getting Started

### Prerequisites

- [Android Studio](https://developer.android.com/studio)
- JDK 17 or newer
- Android SDK 36
- Android device or emulator running Android 7.0 (API 24) or newer

### Clone the Repository

```bash
git clone https://github.com/SamanXdev/Veil-Connect.git

cd Veil-Connect
```

### Open the Project

1. Launch Android Studio.
2. Select **Open** and choose the cloned project directory.
3. Wait for Gradle Sync to complete.
4. Connect an Android device or start an emulator.
5. Click **Run** to build and launch the application.

---

## 🔨 Building

The project includes the Gradle Wrapper, so a separate Gradle installation is not required.

### Debug APK

**Linux / macOS**

```bash
./gradlew assembleDebug
```

**Windows**

```bat
gradlew.bat assembleDebug
```

Output:

```text
app/build/outputs/apk/debug/app-debug.apk
```

### Release APK

```bash
./gradlew assembleRelease
```

### Android App Bundle

```bash
./gradlew bundleRelease
```

Output:

```text
app/build/outputs/bundle/release/app-release.aab
```

### Release Signing

Release builds are signed through environment variables, so credentials are never stored in the repository:

```text
KEYSTORE_PATH
STORE_PASSWORD
KEY_PASSWORD
```

Never commit keystore files, signing passwords, or private credentials to the repository.

---

## 🔐 Privacy & Security

Veil Connect is designed to provide proxy and configuration management tools without requiring user registration.

- No account registration is required.
- Endpoint testing is performed from the user's device.
- Proxy and configuration information is obtained from external sources.
- Users can manage the sources they choose to use.
- Third-party proxies and configurations should always be treated with caution.

---

## ⚠️ Disclaimer

Veil Connect is an independent open-source utility.

It does not provide, host, or sell VPN services, proxy servers, or third-party subscriptions.

The application does not guarantee the availability, reliability, or security of external proxies and configurations.

Users are responsible for ensuring that their use of the application and third-party services complies with applicable laws and service terms.

Veil Connect is not affiliated with Telegram, V2Ray, or any of their respective projects.

---

## 🤝 Contributing

Contributions, bug reports, and feature suggestions are welcome.

To contribute:

1. Fork the repository.
2. Create a feature branch:

   ```bash
   git checkout -b feature/your-feature
   ```

3. Commit your changes:

   ```bash
   git commit -m "Add your feature"
   ```

4. Push your branch:

   ```bash
   git push origin feature/your-feature
   ```

5. Open a Pull Request.

Please keep contributions consistent with the existing project structure, coding conventions, and design language.

---

## 📄 License

Veil Connect is distributed under the **MIT License**.

See the [LICENSE](LICENSE) file for details.

---

## 🌐 Connect with SamanX Dev

| Platform | Profile |
|:---|:---|
| 💻 GitHub | **[VISIT GITHUB PROFILE →](https://github.com/SamanXdev)** |
| 📸 Instagram | **[VISIT INSTAGRAM PROFILE →](https://www.instagram.com/samanx.dev/)** |

---

<p align="center">

**Built with ❤️ by SamanX Dev**

*Freedom for Everyone · آزادی برای همه 🕊️*

</p>
