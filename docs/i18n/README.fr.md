<div align="center">

<img src="../../app/src/main/res/mipmap-xxxhdpi/ic_launcher_round.png" width="96" alt="Logo HyperSearch" />

# HyperSearch

**Recherche universelle translucide de style Spotlight conçue pour Xiaomi HyperOS et Android.**

[![Plateforme](https://img.shields.io/badge/Platform-Android-3DDC84?style=for-the-badge&logo=android&logoColor=white)](https://developer.android.com/)
[![Kotlin](https://img.shields.io/badge/Kotlin-2.x-7F52FF?style=for-the-badge&logo=kotlin&logoColor=white)](https://kotlinlang.org/)
[![Min SDK](https://img.shields.io/badge/Min%20SDK-24%20(Android%207.0%2B)-0078D4?style=for-the-badge)](https://developer.android.com/about/versions/nougat)
[![Licence](https://img.shields.io/badge/License-MIT-2EA44F?style=for-the-badge)](#auteur-et-licence)
[![Dernière version](https://img.shields.io/github/v/release/rachosol/HyperSearch?style=for-the-badge&label=Release)](https://github.com/rachosol/HyperSearch/releases)

<p>
  <a href="../../README.md">English</a> ·
  <a href="README.es.md">Español</a> ·
  <a href="README.pt.md">Português</a> ·
  <strong>Français</strong> ·
  <a href="README.de.md">Deutsch</a> ·
  <a href="README.it.md">Italiano</a> ·
  <a href="README.zh-CN.md">简体中文</a> ·
  <a href="README.ja.md">日本語</a> ·
  <a href="README.ko.md">한국어</a> ·
  <a href="README.ru.md">Русский</a>
</p>

</div>

---

## Captures d'écran

<div align="center">
<table>
  <tr>
    <td align="center">
      <img src="../screenshots/01_home.png" width="240" alt="Accueil translucide HyperSearch" /><br />
      <sub><strong>Accueil Spotlight Translucide</strong><br />Vue initiale épurée sur fond d'écran flouté</sub>
    </td>
    <td align="center">
      <img src="../screenshots/02_feature.png" width="240" alt="Résultats instantanés HyperSearch" /><br />
      <sub><strong>Recherche Universelle Instantanée</strong><br />Apps, 106 paramètres HyperOS, fichiers et calculatrice</sub>
    </td>
    <td align="center">
      <img src="../screenshots/03_settings.png" width="240" alt="Paramètres et sources HyperSearch" /><br />
      <sub><strong>Sources et Paramètres</strong><br />Thème, dossiers SAF, assistant et options clavier</sub>
    </td>
  </tr>
</table>
</div>

---

## Fonctionnalités principales

- **Moteur de recherche en RAM (<5 ms) :** Cache chaud pré-normalisé en mémoire pour les applications installées et paramètres système, combiné à un index local plein texte **Room FTS4** pour les contacts et fichiers.
- **Interface translucide épurée style Spotlight :** Flou natif inter-fenêtres Android 12+ (`windowBlurBehindRadius`), surfaces givrées Material 3 et icône circulaire de l'application à côté du titre dans l'en-tête supérieur. Lorsque le champ de recherche est vide, la partie inférieure reste dégagée avec uniquement l'en-tête, la barre de recherche, les filtres de catégorie et l'historique récent si actif.
- **106 paramètres et sous-options HyperOS et Android :** Accédez immédiatement aux **Applications par défaut** (navigateur, lanceur, téléphone, SMS, galerie, musique, e-mail, assistant numérique, ouverture de liens), Applications doubles, Démarrage automatique, Verrouillage d'applications, Autorisations, Connectivité, Affichage/120Hz/AOD, Son/Dolby Atmos, Centre de contrôle, Écran d'accueil, Sécurité/Biométrie, Batterie/Performances, Extension de mémoire et Options pour les développeurs—avec synonymes multilingues et repli sécurisé anti-crash.
- **Intégration système native :**
  - **Assistant numérique par défaut :** Lancez depuis le bouton d'alimentation ou le geste d'assistant (`ACTION_ASSIST` / `VoiceInteractionService`).
  - **Tuile Centre de contrôle :** Ajoutez la tuile *Rechercher avec HyperSearch* au Centre de contrôle HyperOS.
  - **Raccourcis d'icône (App Shortcuts) :** Appui long sur l'icône pour ouvrir Recherche universelle, Paramètres HyperOS ou Fichiers indexés.
- **Contacts, fichiers SAF, calculatrice et voix :** Appelez ou envoyez un SMS directement, indexez des dossiers ou fichiers précis via le Storage Access Framework (y compris *Téléchargements*), calculez des expressions en direct (touchez pour copier) ou utilisez la recherche vocale.
- **Personnalisable et multilingue :** Basculez entre les thèmes **Auto**, **Sombre** et **Clair**, choisissez l'ouverture automatique du clavier et profitez d'une traduction complète en **10 langues** (`en`, `es`, `pt`, `fr`, `de`, `it`, `zh-CN`, `ja`, `ko`, `ru`).
- **Confidentialité 100% locale :** Aucune recherche web, aucune permission Internet, aucune télémétrie ni suivi cloud.

---

## Autorisations et Confidentialité

HyperSearch traite **100% de vos données localement sur l'appareil**. Il ne demande **pas** la permission `INTERNET` et n'envoie jamais vos recherches, contacts ou fichiers vers un serveur externe.

| Autorisation / Mécanisme | Type | Finalité | Optionnel ? |
| :--- | :--- | :--- | :---: |
| `READ_CONTACTS` | Exécution | Rechercher vos contacts par nom ou numéro et lancer directement un appel ou un SMS. | Oui |
| Storage Access Framework (`OPEN_DOCUMENT` / `OPEN_DOCUMENT_TREE`) | Déclenché par l'utilisateur | Indexer uniquement les dossiers ou fichiers sélectionnés manuellement (sans autorisations larges comme `READ_EXTERNAL_STORAGE` ou `MANAGE_EXTERNAL_STORAGE`). | Oui |
| Déclarations `<queries>` du manifeste | Installation | Visibilité conforme aux règles Google Play pour découvrir les apps du lanceur, la reconnaissance vocale, le numéroteur et vérifier les activités de paramètres HyperOS avant ouverture. | Requis pour la recherche principale |
| `INTERNET` | — | **Non demandée.** Toute l'indexation, le calcul et la recherche s'exécutent hors ligne. | Non utilisée |

---

## Installation et Prérequis

- **Version Android minimale :** Android 7.0 Nougat (API 24)
- **Recommandé :** Android 12+ (pour le flou translucide natif) et **Xiaomi HyperOS** / MIUI (target SDK 36)
- **Identifiant du package :** `com.rachosol.hypersearch`

### Télécharger l'APK

Téléchargez la dernière version compilée depuis les [Releases GitHub](https://github.com/rachosol/HyperSearch/releases).

### Astuce d'intégration HyperOS

1. **Bouton d'alimentation / Geste d'assistant :** Ouvrez HyperSearch → Paramètres → touchez **Assigner** sous *Assistant numérique par défaut*.
2. **Centre de contrôle :** Balayez vers le bas → touchez **Modifier** → ajoutez **Rechercher avec HyperSearch**.

### Compiler depuis les sources

```bash
gradle assembleDebug
gradle :app:testDebugUnitTest
```

---

## Architecture et Stack Technique

- **Langage et UI :** Kotlin, Jetpack Compose, Material Design 3, WindowInsets adaptatifs bord à bord
- **Architecture :** MVVM (`ViewModel` + `StateFlow` + `collectAsStateWithLifecycle`) avec Coroutines et Flow
- **Recherche et stockage :** Moteur local à deux niveaux combinant cache chaud en RAM (<5 ms) + **Room SQLite FTS4** (`@Fts4`) et **Jetpack DataStore Preferences**
- **APIs système :** `TileService`, `VoiceInteractionService` et `ACTION_ASSIST`, Storage Access Framework, `Window.setBackgroundBlurRadius` (Android 12+), langues par application (`locales_config.xml`) et `Coil`
- **Tests :** JUnit 4, Robolectric et Jetpack Compose UI Test

---

## Auteur et Licence

Créé par **Ramiro Choperena** — [github.com/rachosol](https://github.com/rachosol)

Distribué sous **licence MIT**. Consultez les conditions de licence du dépôt pour plus de détails.
