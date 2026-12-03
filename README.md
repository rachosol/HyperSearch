<div align="center">

# HyperSearch

**Translucent Spotlight-style universal search built for Xiaomi HyperOS and Android.**

[English](README.md) · [Español](README.es.md)

![HyperSearch Hero Banner](docs/images/hero-banner.jpg)

</div>

---

## Overview

**HyperSearch** brings an iPhone Spotlight–inspired, frosted-glass universal search overlay directly into **Xiaomi HyperOS** and modern Android. Designed for instant responsiveness, it combines an in-memory hot cache with a local **Room FTS4** full-text index so apps, contacts, indexed files, system settings, and math calculations appear in milliseconds—without sending your personal data to external servers.

## Key Features

- **Translucent System-Integrated UI**: Uses native Android 12+ cross-window blur (`windowBlurBehindRadius`) and frosted Material 3 glass surfaces so your wallpaper and launcher stay softly visible behind search.
- **Instant Sub-Millisecond Search**: Combines an in-memory hot cache for apps and HyperOS settings with a Room FTS4 index for contacts and user-selected files.
- **25 HyperOS & Android System Shortcuts**: Jump directly to Wi-Fi, Bluetooth, Dual SIM & Mobile Networks, Portable Hotspot, NFC, Cast/Interconnectivity, Display & 120Hz Refresh Rate, Sound & Dolby Atmos, Notifications & Control Center, Default Digital Assistant, Battery, Storage, Security, Biometrics, Developer Options, and more.
- **Launch From Anywhere**:
  - **Default Digital Assistant**: Bind HyperSearch to the HyperOS power button or corner-swipe assistant gesture (`ACTION_ASSIST`).
  - **Control Center Quick Tile**: Add the *Search with HyperSearch* tile directly to the HyperOS Control Center.
  - **App Shortcuts**: Long-press the launcher icon for direct jumps to Universal Search, HyperOS Settings, or Indexed Files.
- **Contacts & Quick Dialing**: Search contacts to place calls or send SMS immediately, or type any phone number directly into the search bar.
- **SAF File & Downloads Indexing**: Safely index subfolders or pick specific files from restricted directories like *Downloads* using Android's Storage Access Framework—no broad storage permissions required.
- **Instant Math Calculator & Voice Search**: Evaluate arithmetic expressions inline (tap to copy the result) or trigger hands-free voice search.
- **Customizable Experience**: Switch between **Auto**, **Dark**, and **Light** frosted themes and toggle whether the keyboard opens automatically on launch.
- **100% On-Device & Private**: Purely local indexing with zero web search fallback or external telemetry.

---

## Visual Showcase

<p align="center">
  <img src="docs/images/spotlight-showcase.jpg" alt="HyperSearch Translucent Spotlight Showcase" width="100%" />
</p>

<p align="center">
  <img src="docs/images/hyperos-integration.jpg" alt="HyperOS Integration and Local FTS4 Indexing" width="100%" />
</p>

---

## Supported Languages

HyperSearch includes full localization (UI, system settings catalog, and Android per-app language support via `locales_config.xml`):

| Code | Language | Code | Language |
| :--- | :--- | :--- | :--- |
| `en` | English (Default) | `it` | Italiano |
| `es` | Español | `zh-CN` | 简体中文 |
| `pt` | Português | `ja` | 日本語 |
| `fr` | Français | `ko` | 한국어 |
| `de` | Deutsch | `ru` | Русский |

---

## Tech Stack

- **Language & UI**: Kotlin, Jetpack Compose, Material Design 3, Adaptive Edge-to-Edge WindowInsets
- **Local Persistence & Indexing**: Room Database with FTS4 (`@Fts4`) full-text search + DataStore Preferences
- **Concurrency**: Kotlin Coroutines & `StateFlow` (`collectAsStateWithLifecycle`)
- **System Integration**: `TileService` (Quick Settings), `ACTION_ASSIST` Assistant Activity, Storage Access Framework (`OpenDocumentTree` / `OpenMultipleDocuments`), Android 12+ `Window.setBackgroundBlurRadius`
- **Testing**: JUnit 4, Robolectric, Jetpack Compose UI Test

---

## Build & Run

1. Open the project in **Android Studio** (or build via CLI with Gradle):
   ```bash
   gradle assembleDebug
   ```
2. Run local JVM & Robolectric UI tests:
   ```bash
   gradle :app:testDebugUnitTest
   ```

> **HyperOS Tip**: To assign HyperSearch to the power button or assistant gesture, open **Settings → Apps → Default apps → Digital assistant app** (or tap **Assign** inside HyperSearch's *Sources & HyperOS* panel).
