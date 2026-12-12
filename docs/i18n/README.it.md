<div align="center">

<img src="../../app/src/main/res/mipmap-xxxhdpi/ic_launcher_round.png" width="96" alt="Logo HyperSearch" />

# HyperSearch

**Ricerca universale traslucida in stile Spotlight progettata per Xiaomi HyperOS e Android.**

[![Piattaforma](https://img.shields.io/badge/Platform-Android-3DDC84?style=for-the-badge&logo=android&logoColor=white)](https://developer.android.com/)
[![Kotlin](https://img.shields.io/badge/Kotlin-2.x-7F52FF?style=for-the-badge&logo=kotlin&logoColor=white)](https://kotlinlang.org/)
[![Min SDK](https://img.shields.io/badge/Min%20SDK-24%20(Android%207.0%2B)-0078D4?style=for-the-badge)](https://developer.android.com/about/versions/nougat)
[![Licenza](https://img.shields.io/badge/License-MIT-2EA44F?style=for-the-badge)](#autore-e-licenza)
[![Ultima Release](https://img.shields.io/github/v/release/rachosol/HyperSearch?style=for-the-badge&label=Release)](https://github.com/rachosol/HyperSearch/releases)

<p>
  <a href="../../README.md">English</a> ·
  <a href="README.es.md">Español</a> ·
  <a href="README.pt.md">Português</a> ·
  <a href="README.fr.md">Français</a> ·
  <a href="README.de.md">Deutsch</a> ·
  <strong>Italiano</strong> ·
  <a href="README.zh-CN.md">简体中文</a> ·
  <a href="README.ja.md">日本語</a> ·
  <a href="README.ko.md">한국어</a> ·
  <a href="README.ru.md">Русский</a>
</p>

</div>

---

## Screenshot

<div align="center">
<table>
  <tr>
    <td align="center">
      <img src="../screenshots/01_home.png" width="240" alt="Home traslucida HyperSearch" /><br />
      <sub><strong>Home Spotlight Traslucida</strong><br />Schermata iniziale pulita su sfondo sfocato</sub>
    </td>
    <td align="center">
      <img src="../screenshots/02_feature.png" width="240" alt="Risultati istantanei HyperSearch" /><br />
      <sub><strong>Ricerca Universale Istantanea</strong><br />App, 106 impostazioni HyperOS, file e calcolatrice</sub>
    </td>
    <td align="center">
      <img src="../screenshots/03_settings.png" width="240" alt="Fonti e impostazioni HyperSearch" /><br />
      <sub><strong>Fonti e Impostazioni</strong><br />Tema, cartelle SAF, assistente e opzioni tastiera</sub>
    </td>
  </tr>
</table>
</div>

---

## Funzionalità principali

- **Motore di ricerca in RAM (<5 ms):** Cache calda pre-normalizzata in memoria per app installate e impostazioni di sistema, unita a un indice locale full-text **Room FTS4** per contatti e file.
- **Interfaccia traslucida pulita stile Spotlight:** Sfocatura nativa tra finestre Android 12+ (`windowBlurBehindRadius`), superfici satinate Material 3 e icona circolare dell'app accanto al titolo nell'intestazione superiore. A barra vuota l'area inferiore resta pulita, mostrando solo l'intestazione, la barra di ricerca, i filtri di categoria e la cronologia recente opzionale.
- **106 impostazioni e sotto-opzioni HyperOS e Android:** Accesso immediato ad **App predefinite** (browser, launcher, telefono, SMS, galleria, musica, email, assistente digitale, apertura link), App clonate, Avvio automatico in background, Blocco app, Permessi, Connettività, Schermo/120Hz/AOD, Suono/Dolby Atmos, Centro di controllo, Schermata Home, Sicurezza/Biometria, Batteria/Prestazioni, Estensione memoria e Opzioni sviluppatore—con sinonimi multilingue e fallback sicuro anti-crash.
- **Integrazione nativa con il sistema:**
  - **Assistente digitale predefinito:** Avvio dal tasto di accensione o dal gesto assistente (`ACTION_ASSIST` / `VoiceInteractionService`).
  - **Riquadro Centro di controllo:** Aggiungi il riquadro *Cerca con HyperSearch* direttamente nel Centro di controllo HyperOS.
  - **Scorciatoie dell'icona (App Shortcuts):** Tieni premuta l'icona per aprire Ricerca universale, Impostazioni HyperOS o File indicizzati.
- **Contatti, file SAF, calcolatrice e voce:** Chiama o invia SMS direttamente dai risultati, indicizza cartelle o file selezionati tramite Storage Access Framework (incluso *Download*), calcola espressioni in linea (tocca per copiare) o cerca con la voce.
- **Personalizzabile e multilingue:** Scegli tra temi **Auto**, **Scuro** e **Chiaro**, gestisci l'apertura automatica della tastiera e approfitta della traduzione completa in **10 lingue** (`en`, `es`, `pt`, `fr`, `de`, `it`, `zh-CN`, `ja`, `ko`, `ru`).
- **Privacy 100% locale:** Nessuna ricerca web, nessun permesso Internet, nessuna telemetria o tracciamento cloud.

---

## Permessi e Privacy

HyperSearch elabora il **100% dei dati localmente sul dispositivo**. **Non** richiede il permesso `INTERNET` e non invia mai ricerche, contatti o metadati di file a server esterni.

| Permesso / Meccanismo | Tipo | Scopo | Opzionale? |
| :--- | :--- | :--- | :---: |
| `READ_CONTACTS` | Runtime | Cercare i contatti per nome o numero e avviare chiamate o SMS direttamente. | Sì |
| Storage Access Framework (`OPEN_DOCUMENT` / `OPEN_DOCUMENT_TREE`) | Attivato dall'utente | Indicizzare solo le cartelle o i file scelti manualmente (senza permessi ampi come `READ_EXTERNAL_STORAGE` o `MANAGE_EXTERNAL_STORAGE`). | Sì |
| Dichiarazioni `<queries>` nel manifest | Installazione | Visibilità conforme alle norme di Google Play per app del launcher, riconoscimento vocale, dialer e verifica sicura delle attività di impostazioni HyperOS. | Richiesto per la ricerca principale |
| `INTERNET` | — | **Non richiesto.** Indicizzazione, calcoli e ricerca funzionano completamente offline. | Non utilizzato |

---

## Installazione e Requisiti

- **Versione Android minima:** Android 7.0 Nougat (API 24)
- **Consigliato:** Android 12+ (per sfocatura traslucida nativa) e **Xiaomi HyperOS** / MIUI (target SDK 36)
- **ID pacchetto:** `com.rachosol.hypersearch`

### Scarica APK

Scarica l'ultima versione dalla pagina [GitHub Releases](https://github.com/rachosol/HyperSearch/releases).

### Suggerimento per HyperOS

1. **Tasto accensione / Gesto assistente:** Apri HyperSearch → Impostazioni → tocca **Assegna** sotto *Assistente digitale predefinito*.
2. **Centro di controllo:** Scorri verso il basso → tocca **Modifica** → aggiungi **Cerca con HyperSearch**.

### Compilazione dal codice sorgente

```bash
gradle assembleDebug
gradle :app:testDebugUnitTest
```

---

## Architettura e Stack Tecnico

- **Linguaggio e UI:** Kotlin, Jetpack Compose, Material Design 3, WindowInsets adattivi edge-to-edge
- **Architettura:** MVVM (`ViewModel` + `StateFlow` + `collectAsStateWithLifecycle`) con Coroutines e Flow
- **Ricerca e archiviazione:** Motore locale a due livelli con hot cache in RAM (<5 ms) + **Room SQLite FTS4** (`@Fts4`) e **Jetpack DataStore Preferences**
- **API di sistema:** `TileService`, `VoiceInteractionService` e `ACTION_ASSIST`, Storage Access Framework, `Window.setBackgroundBlurRadius` (Android 12+), lingue per app (`locales_config.xml`) e `Coil`
- **Test:** JUnit 4, Robolectric e Jetpack Compose UI Test

---

## Autore e Licenza

Creato da **Ramiro Choperena** — [github.com/rachosol](https://github.com/rachosol)

Rilasciato sotto **Licenza MIT**. Consulta i termini di licenza del repository per i dettagli.
