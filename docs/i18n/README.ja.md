<div align="center">

<img src="../../app/src/main/res/mipmap-xxxhdpi/ic_launcher_round.png" width="96" alt="HyperSearch ロゴ" />

# HyperSearch

**Xiaomi HyperOS および Android 向けに設計された半透明 Spotlight スタイルのユニバーサル検索アプリ。**

[![プラットフォーム](https://img.shields.io/badge/Platform-Android-3DDC84?style=for-the-badge&logo=android&logoColor=white)](https://developer.android.com/)
[![Kotlin](https://img.shields.io/badge/Kotlin-2.x-7F52FF?style=for-the-badge&logo=kotlin&logoColor=white)](https://kotlinlang.org/)
[![最小 SDK](https://img.shields.io/badge/Min%20SDK-24%20(Android%207.0%2B)-0078D4?style=for-the-badge)](https://developer.android.com/about/versions/nougat)
[![ライセンス](https://img.shields.io/badge/License-MIT-2EA44F?style=for-the-badge)](#作者とライセンス)
[![最新リリース](https://img.shields.io/github/v/release/rachosol/HyperSearch?style=for-the-badge&label=Release)](https://github.com/rachosol/HyperSearch/releases)

<p>
  <a href="../../README.md">English</a> ·
  <a href="README.es.md">Español</a> ·
  <a href="README.pt.md">Português</a> ·
  <a href="README.fr.md">Français</a> ·
  <a href="README.de.md">Deutsch</a> ·
  <a href="README.it.md">Italiano</a> ·
  <a href="README.zh-CN.md">简体中文</a> ·
  <strong>日本語</strong> ·
  <a href="README.ko.md">한국어</a> ·
  <a href="README.ru.md">Русский</a>
</p>

</div>

---

## スクリーンショット

<div align="center">
<table>
  <tr>
    <td align="center">
      <img src="../screenshots/01_home.png" width="240" alt="HyperSearch 半透明ホーム画面" /><br />
      <sub><strong>半透明 Spotlight ホーム</strong><br />ぼかし壁紙上のすっきりした初期画面</sub>
    </td>
    <td align="center">
      <img src="../screenshots/02_feature.png" width="240" alt="HyperSearch 即時検索結果" /><br />
      <sub><strong>瞬時のユニバーサル検索</strong><br />アプリ、106 種の HyperOS 設定、ファイル、電卓</sub>
    </td>
    <td align="center">
      <img src="../screenshots/03_settings.png" width="240" alt="HyperSearch ソースと設定" /><br />
      <sub><strong>ソースと HyperOS 設定</strong><br />テーマ、SAF フォルダ、アシスタント、キーボード設定</sub>
    </td>
  </tr>
</table>
</div>

---

## 主な機能

- **5 ms 未満の RAM 検索エンジン：** インストール済みアプリとシステム設定の事前正規化インメモリキャッシュに、連絡先・ファイル用のローカル **Room FTS4** 全文インデックスを組み合わせた超高速検索。
- **すっきりした半透明 Spotlight UI：** Android 12 以降のネイティブ背景ぼかし（`windowBlurBehindRadius`）とすりガラス調 Material 3 サーフェスを採用し、上部ヘッダーのタイトル横に円形のアプリアイコンを表示。検索欄が空のときは、ヘッダー・検索バー・カテゴリチップ・任意の検索履歴のみを清潔に表示します。
- **106 種類の HyperOS・Android 詳細設定：** **デフォルトアプリ**（ブラウザ、ランチャー、電話、SMS、ギャラリー、音楽、メール、デジタルアシスタント、リンクを開く）、デュアルアプリ、バックグラウンド自動起動、アプリロック、権限、接続、ディスプレイ/120Hz/AOD、サウンド/Dolby Atmos、コントロールセンター、ホーム画面、セキュリティ/生体認証、バッテリー/パフォーマンス、メモリ増設、開発者向けオプションを多言語同義語とクラッシュ防止フォールバックで安全に開けます。
- **ネイティブシステム統合：**
  - **デフォルトのデジタルアシスタント：** 電源ボタン長押しやアシスタントジェスチャーから起動（`ACTION_ASSIST` / `VoiceInteractionService`）。
  - **コントロールセンタータイル：** HyperOS のコントロールセンターに「HyperSearch で検索」タイルを追加可能。
  - **アプリアイコンショートカット（App Shortcuts）：** アイコン長押しでユニバーサル検索、HyperOS 設定、インデックス済みファイルへ直接ジャンプ。
- **連絡先・SAF ファイル・電卓・音声検索：** 連絡先から直接発信・SMS 送信、Storage Access Framework による選択フォルダ／ファイル（ダウンロード含む）の安全インデックス、インライン電卓（タップでコピー）、音声検索に対応。
- **カスタマイズ＆ 10 言語対応：** **自動 / ダーク / ライト** テーマ切替、起動時キーボード自動表示のオン/オフ、**10 言語**（`en`、`es`、`pt`、`fr`、`de`、`it`、`zh-CN`、`ja`、`ko`、`ru`）完全ローカライズに対応。
- **100% オンデバイス・プライバシー：** Web 検索フォールバックなし、インターネット権限なし、解析・トラッキング一切なし。

---

## 権限とプライバシー

HyperSearch は **100% デバイス内でローカル処理** を行います。`INTERNET` 権限は**要求せず**、検索語句や連絡先、ファイル情報を外部サーバーへ送信することは一切ありません。

| 権限 / 仕組み | 種類 | 目的 | 任意？ |
| :--- | :--- | :--- | :---: |
| `READ_CONTACTS` | 実行時 | 連絡先を名前や電話番号で検索し、直接通話や SMS 送信を行うため。 | はい |
| Storage Access Framework (`OPEN_DOCUMENT` / `OPEN_DOCUMENT_TREE`) | ユーザー操作 | 明示的に選択したフォルダまたはファイルのみをインデックス化（`READ_EXTERNAL_STORAGE` や `MANAGE_EXTERNAL_STORAGE` は不使用）。 | はい |
| マニフェスト `<queries>` 宣言 | インストール時 | Google Play ポリシー準拠でランチャーアプリ、音声認識、ダイヤラー、HyperOS 設定画面の存在を確認し安全に起動するため。 | コア検索に必須 |
| `INTERNET` | — | **要求しません。** インデックス作成・計算・検索は完全にオフラインで完結します。 | 不使用 |

---

## インストールと動作要件

- **最小 Android バージョン：** Android 7.0 Nougat (API 24)
- **推奨環境：** Android 12 以降（ネイティブ背景ぼかし対応）および **Xiaomi HyperOS** / MIUI（target SDK 36）
- **パッケージ ID：** `com.rachosol.hypersearch`

### APK のダウンロード

最新のビルド済み APK は [GitHub Releases](https://github.com/rachosol/HyperSearch/releases) から入手できます。

### HyperOS 連携のヒント

1. **電源ボタン / アシスタントジェスチャー：** HyperSearch を開く → 設定 → *デフォルトのデジタルアシスタント* の **割り当て** をタップ。
2. **コントロールセンタータイル：** コントロールセンターを開く → **編集** → **HyperSearch で検索** を追加。

### ソースからビルド

```bash
gradle assembleDebug
gradle :app:testDebugUnitTest
```

---

## アーキテクチャ / 技術スタック

- **言語と UI：** Kotlin、Jetpack Compose、Material Design 3、Edge-to-Edge WindowInsets
- **アーキテクチャ：** MVVM（`ViewModel` + `StateFlow` + `collectAsStateWithLifecycle`）+ Coroutines & Flow
- **検索と永続化：** 事前正規化 RAM ホットキャッシュ（<5 ms）+ **Room SQLite FTS4**（`@Fts4`）および **Jetpack DataStore Preferences**
- **システム API：** `TileService`、`VoiceInteractionService` & `ACTION_ASSIST`、Storage Access Framework、Android 12+ `Window.setBackgroundBlurRadius`、アプリ別言語（`locales_config.xml`）、`Coil`
- **テスト：** JUnit 4、Robolectric、Jetpack Compose UI Test

---

## 作者とライセンス

作成者：**Ramiro Choperena** — [github.com/rachosol](https://github.com/rachosol)

**MIT ライセンス** の下で公開されています。詳細はリポジトリのライセンス条項をご確認ください。
