<div align="center">

<img src="../../app/src/main/res/mipmap-xxxhdpi/ic_launcher_round.png" width="96" alt="HyperSearch Logo" />

# HyperSearch

**Transluzente universelle Suche im Spotlight-Stil für Xiaomi HyperOS und Android.**

[![Plattform](https://img.shields.io/badge/Platform-Android-3DDC84?style=for-the-badge&logo=android&logoColor=white)](https://developer.android.com/)
[![Kotlin](https://img.shields.io/badge/Kotlin-2.x-7F52FF?style=for-the-badge&logo=kotlin&logoColor=white)](https://kotlinlang.org/)
[![Min SDK](https://img.shields.io/badge/Min%20SDK-24%20(Android%207.0%2B)-0078D4?style=for-the-badge)](https://developer.android.com/about/versions/nougat)
[![Lizenz](https://img.shields.io/badge/License-MIT-2EA44F?style=for-the-badge)](#autor--lizenz)
[![Neuestes Release](https://img.shields.io/github/v/release/rachosol/HyperSearch?style=for-the-badge&label=Release)](https://github.com/rachosol/HyperSearch/releases)

<p>
  <a href="../../README.md">English</a> ·
  <a href="README.es.md">Español</a> ·
  <a href="README.pt.md">Português</a> ·
  <a href="README.fr.md">Français</a> ·
  <strong>Deutsch</strong> ·
  <a href="README.it.md">Italiano</a> ·
  <a href="README.zh-CN.md">简体中文</a> ·
  <a href="README.ja.md">日本語</a> ·
  <a href="README.ko.md">한국어</a> ·
  <a href="README.ru.md">Русский</a>
</p>

</div>

---

## Screenshots

<div align="center">
<table>
  <tr>
    <td align="center">
      <img src="../screenshots/01_home.png" width="240" alt="HyperSearch Transluzente Startseite" /><br />
      <sub><strong>Transluzente Spotlight-Ansicht</strong><br />Aufgeräumter Startbildschirm über unscharfem Hintergrund</sub>
    </td>
    <td align="center">
      <img src="../screenshots/02_feature.png" width="240" alt="HyperSearch Sofortergebnisse" /><br />
      <sub><strong>Universelle Sofortsuche</strong><br />Apps, 106 HyperOS-Einstellungen, Dateien &amp; Rechner</sub>
    </td>
    <td align="center">
      <img src="../screenshots/03_settings.png" width="240" alt="HyperSearch Quellen &amp; Einstellungen" /><br />
      <sub><strong>Quellen &amp; Einstellungen</strong><br />Design, SAF-Ordner, Assistent &amp; Tastaturoptionen</sub>
    </td>
  </tr>
</table>
</div>

---

## Hauptfunktionen

- **RAM-Suchmaschine unter 5 ms:** Vorab normalisierter In-Memory-Hot-Cache für installierte Apps und Systemeinstellungen kombiniert mit lokalem **Room-FTS4**-Volltextindex für Kontakte und Dateien.
- **Klare transluzente Spotlight-Oberfläche:** Nativer Android-12+-Fenster-Blur (`windowBlurBehindRadius`), mattierte Material-3-Flächen und ein rundes App-Symbol neben dem Titel in der oberen Kopfzeile. Bei leerer Suchleiste bleibt der untere Bereich sauber—nur Kopfzeile, Suchleiste, Kategoriefilter und optionaler Suchverlauf sind sichtbar.
- **106 tiefe HyperOS- & Android-Einstellungen:** Direktzugriff auf **Standard-Apps** (Browser, Launcher, Telefon, SMS, Galerie, Musik, E-Mail, digitaler Assistent, Links öffnen), Dual-Apps, Hintergrund-Autostart, App-Sperre, Berechtigungen, Konnektivität, Display/120Hz/AOD, Ton/Dolby Atmos, Kontrollzentrum, Startbildschirm, Sicherheit/Biometrie, Akku/Leistung, Speichererweiterung und Entwickleroptionen—mit mehrsprachigen Synonymen und absturzsicherem Fallback-Starter.
- **Native Systemintegration:**
  - **Standard-Digitalassistent:** Start per Ein/Aus-Taste oder Assistenten-Geste (`ACTION_ASSIST` / `VoiceInteractionService`).
  - **Kontrollzentrum-Kachel:** Füge die Kachel *Mit HyperSearch suchen* direkt zum HyperOS-Kontrollzentrum hinzu.
  - **App-Verknüpfungen (App Shortcuts):** Langes Drücken auf das App-Symbol für direkten Zugriff auf Suche, HyperOS-Einstellungen oder indizierte Dateien.
- **Kontakte, SAF-Dateien, Rechner & Sprache:** Kontakte direkt anrufen oder per SMS anschreiben, ausgewählte Ordner oder einzelne Dateien per Storage Access Framework indizieren (inkl. *Downloads*), Rechenaufgaben direkt lösen (Tippen zum Kopieren) oder per Sprache suchen.
- **Anpassbar & mehrsprachig:** Wechsel zwischen **Auto**, **Dunkel** und **Hell**, automatischer Tastaturfokus beim Start umschaltbar sowie vollständige Übersetzung in **10 Sprachen** (`en`, `es`, `pt`, `fr`, `de`, `it`, `zh-CN`, `ja`, `ko`, `ru`).
- **100 % lokale Privatsphäre:** Keine Websuche, keine Internetberechtigung, keine Telemetrie und kein Cloud-Tracking.

---

## Berechtigungen & Datenschutz

HyperSearch verarbeitet **100 % deiner Daten lokal auf dem Gerät**. Es fordert **keine** `INTERNET`-Berechtigung an und überträgt weder Suchanfragen noch Kontakte oder Dateimetadaten an externe Server.

| Berechtigung / Mechanismus | Typ | Zweck | Optional? |
| :--- | :--- | :--- | :---: |
| `READ_CONTACTS` | Laufzeit | Kontakte nach Name oder Nummer suchen und Anrufe oder SMS direkt starten. | Ja |
| Storage Access Framework (`OPEN_DOCUMENT` / `OPEN_DOCUMENT_TREE`) | Benutzergesteuert | Indiziert nur manuell ausgewählte Ordner oder Dateien (keine breiten Speicherberechtigungen wie `READ_EXTERNAL_STORAGE` oder `MANAGE_EXTERNAL_STORAGE`). | Ja |
| `<queries>`-Manifesteinträge | Installation | Google-Play-konforme Sichtbarkeit für Launcher-Apps, Spracherkennung, Telefon-App und sichere Prüfung von HyperOS-Einstellungsaktivitäten vor dem Start. | Erforderlich für Kernsuche |
| `INTERNET` | — | **Nicht angefordert.** Indizierung, Berechnungen und Suche laufen vollständig offline. | Nicht verwendet |

---

## Installation & Voraussetzungen

- **Minimale Android-Version:** Android 7.0 Nougat (API 24)
- **Empfohlen:** Android 12+ (für nativen Fenster-Blur) und **Xiaomi HyperOS** / MIUI (target SDK 36)
- **Paket-ID:** `com.rachosol.hypersearch`

### APK herunterladen

Lade die neueste APK direkt von der [GitHub Releases](https://github.com/rachosol/HyperSearch/releases)-Seite herunter.

### HyperOS-Integrationstipp

1. **Ein/Aus-Taste / Assistenten-Geste:** HyperSearch öffnen → Einstellungen → unter *Standard-Digitalassistent* auf **Zuweisen** tippen.
2. **Kontrollzentrum-Kachel:** Kontrollzentrum herunterziehen → **Bearbeiten** → **Mit HyperSearch suchen** hinzufügen.

### Aus dem Quellcode erstellen

```bash
gradle assembleDebug
gradle :app:testDebugUnitTest
```

---

## Architektur & Tech-Stack

- **Sprache & UI:** Kotlin, Jetpack Compose, Material Design 3, adaptive Edge-to-Edge WindowInsets
- **Architektur:** MVVM (`ViewModel` + `StateFlow` + `collectAsStateWithLifecycle`) mit Coroutines & Flow
- **Suche & Datenspeicherung:** Zweistufige lokale Engine aus vorab normalisiertem RAM-Hot-Cache (<5 ms) + **Room SQLite FTS4** (`@Fts4`) und **Jetpack DataStore Preferences**
- **System-APIs:** `TileService`, `VoiceInteractionService` & `ACTION_ASSIST`, Storage Access Framework, `Window.setBackgroundBlurRadius` (Android 12+), App-spezifische Sprachen (`locales_config.xml`) und `Coil`
- **Tests:** JUnit 4, Robolectric und Jetpack Compose UI Test

---

## Autor & Lizenz

Erstellt von **Ramiro Choperena** — [github.com/rachosol](https://github.com/rachosol)

Lizenziert unter der **MIT-Lizenz**. Weitere Details findest du in den Lizenzbedingungen des Repositorys.
