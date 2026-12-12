<div align="center">

<img src="app/src/main/res/mipmap-xxxhdpi/ic_launcher_round.png" width="96" alt="HyperSearch Logo" />

# HyperSearch

**Translucent Spotlight-style universal search built for Xiaomi HyperOS and Android.**

[![Platform](https://img.shields.io/badge/Platform-Android-3DDC84?style=for-the-badge&logo=android&logoColor=white)](https://developer.android.com/)
[![Kotlin](https://img.shields.io/badge/Kotlin-2.x-7F52FF?style=for-the-badge&logo=kotlin&logoColor=white)](https://kotlinlang.org/)
[![Min SDK](https://img.shields.io/badge/Min%20SDK-24%20(Android%207.0%2B)-0078D4?style=for-the-badge)](https://developer.android.com/about/versions/nougat)
[![License](https://img.shields.io/badge/License-MIT-2EA44F?style=for-the-badge)](#author--license)
[![Latest Release](https://img.shields.io/github/v/release/rachosol/HyperSearch?style=for-the-badge&label=Release)](https://github.com/rachosol/HyperSearch/releases)

<p>
  <strong>English</strong> ·
  <a href="docs/i18n/README.es.md">Español</a> ·
  <a href="docs/i18n/README.pt.md">Português</a> ·
  <a href="docs/i18n/README.fr.md">Français</a> ·
  <a href="docs/i18n/README.de.md">Deutsch</a> ·
  <a href="docs/i18n/README.it.md">Italiano</a> ·
  <a href="docs/i18n/README.zh-CN.md">简体中文</a> ·
  <a href="docs/i18n/README.ja.md">日本語</a> ·
  <a href="docs/i18n/README.ko.md">한국어</a> ·
  <a href="docs/i18n/README.ru.md">Русский</a>
</p>

</div>

---

## Screenshots

<div align="center">
<table>
  <tr>
    <td align="center">
      <img src="docs/screenshots/01_home.png" width="240" alt="HyperSearch Translucent Home" /><br />
      <sub><strong>Translucent Spotlight Home</strong><br />Clean zero-query overlay over blurred wallpaper</sub>
    </td>
    <td align="center">
      <img src="docs/screenshots/02_feature.png" width="240" alt="HyperSearch Instant Results" /><br />
      <sub><strong>Instant Universal Search</strong><br />Apps, 106 HyperOS settings, files &amp; calculator</sub>
    </td>
    <td align="center">
      <img src="docs/screenshots/03_settings.png" width="240" alt="HyperSearch Sources &amp; Settings" /><br />
      <sub><strong>Sources &amp; HyperOS Settings</strong><br />Theme, SAF folders, assistant &amp; keyboard options</sub>
    </td>
  </tr>
</table>
</div>

---

## Key Features

- **Sub-5 ms RAM Search Engine:** Pre-normalized in-memory hot cache for installed apps and system settings combined with a local **Room FTS4** full-text index for contacts and indexed files.
- **Clean Translucent Spotlight UI:** Native Android 12+ cross-window blur (`windowBlurBehindRadius`) with frosted Material 3 surfaces and a circular app brand icon next to the title in the top header. When the search bar is empty, the overlay stays clean and uncluttered—showing only the top header, search bar, category filters, and optional recent history.
- **106 Deep HyperOS & Android Settings:** Instantly jump to deep sub-menus including **Default Apps** (browser, launcher, phone, SMS, gallery, music, email, digital assistant, opening links), Dual Apps, Background Autostart, App Lock, Permissions, Connectivity, Display/120Hz/AOD, Sound/Dolby Atmos, Control Center, Home Screen, Security/Biometrics, Battery/Performance, Memory Extension, and Developer Options—with multilingual synonym matching and multi-stage anti-crash Intent fallbacks.
- **Native System Integration:**
  - **Default Digital Assistant:** Launch from the HyperOS power button or corner-swipe assistant gesture (`ACTION_ASSIST` / `VoiceInteractionService`).
  - **Control Center Tile:** Add the *Search with HyperSearch* Quick Settings tile directly to the HyperOS Control Center.
  - **Launcher App Shortcuts:** Long-press the app icon to jump straight into Universal Search, HyperOS Settings, or Indexed Files.
- **Contacts, SAF Files, Calculator & Voice:** Search contacts to call or message immediately, index selected folders or individual files via Storage Access Framework (including *Downloads*), evaluate inline math expressions (tap to copy), or use voice search.
- **Customizable & Multilingual:** Switch between **Auto**, **Dark**, and **Light** frosted themes, toggle automatic keyboard focus on launch, and enjoy full localization in **10 languages** (`en`, `es`, `pt`, `fr`, `de`, `it`, `zh-CN`, `ja`, `ko`, `ru`) with Android per-app language support.
- **100% On-Device Privacy:** Zero web search fallback, zero internet permission, zero analytics, and zero cloud tracking.

---

## Permissions & Privacy

HyperSearch processes **100% of your data locally on your device**. It does **not** request the `INTERNET` permission and never sends queries, contacts, or file metadata to any external server.

| Permission / Mechanism | Type | Purpose | Optional? |
| :--- | :--- | :--- | :---: |
| `READ_CONTACTS` | Runtime | Search your device contacts by name or phone number and initiate calls or SMS directly. | Yes |
| Storage Access Framework (`OPEN_DOCUMENT` / `OPEN_DOCUMENT_TREE`) | User-triggered | Index only the specific folders or files you manually pick (zero broad storage permissions like `READ_EXTERNAL_STORAGE` or `MANAGE_EXTERNAL_STORAGE`). | Yes |
| `<queries>` manifest declarations | Install-time | Play-Policy compliant visibility for launcher apps, speech recognition, dialer, and HyperOS settings activities so intents launch safely without crashing. | Required for core search |
| `INTERNET` | — | **Not requested.** All indexing, math evaluation, and search run strictly offline. | Not used |

---

## Installation & Requirements

- **Minimum Android Version:** Android 7.0 Nougat (API 24)
- **Recommended:** Android 12+ (for native cross-window frosted blur) and **Xiaomi HyperOS** / MIUI (target SDK 36)
- **Package ID:** `com.rachosol.hypersearch`

### Download APK

Grab the latest pre-built APK from the [GitHub Releases](https://github.com/rachosol/HyperSearch/releases) page.

### HyperOS Integration Tip

1. **Power Button / Assistant Gesture:** Open HyperSearch → tap the Settings icon → tap **Assign** under *Default Digital Assistant* (or go to *Settings → Apps → Default apps → Digital assistant app*).
2. **Control Center Tile:** Swipe down to open Control Center → tap **Edit** → add **Search with HyperSearch**.

### Build from Source

```bash
gradle assembleDebug
gradle :app:testDebugUnitTest
```

---

## Architecture & Tech Stack

- **Language & UI:** Kotlin, Jetpack Compose, Material Design 3, adaptive Edge-to-Edge WindowInsets
- **Architecture:** MVVM (`ViewModel` + `StateFlow` + `collectAsStateWithLifecycle`) with Coroutines & Flow
- **Search & Storage:** Dual-tier local engine combining a pre-normalized RAM hot cache (<5 ms) with **Room SQLite FTS4** (`@Fts4`) and **Jetpack DataStore Preferences**
- **System APIs:** `TileService` (Quick Settings), `VoiceInteractionService` & `ACTION_ASSIST`, Storage Access Framework, Android 12+ `Window.setBackgroundBlurRadius`, Android 13+ per-app `locales_config.xml`, and `Coil`
- **Testing:** JUnit 4, Robolectric, and Jetpack Compose UI Test

---

## Author & License

Created by **Ramiro Choperena** — [github.com/rachosol](https://github.com/rachosol)

Licensed under the **MIT License**. See the repository license terms for details.
