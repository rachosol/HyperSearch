<div align="center">

<img src="../../app/src/main/res/mipmap-xxxhdpi/ic_launcher_round.png" width="96" alt="HyperSearch 图标" />

# HyperSearch

**专为小米澎湃 OS (HyperOS) 与 Android 打造的半透明 Spotlight 风格全局搜索工具。**

[![平台](https://img.shields.io/badge/Platform-Android-3DDC84?style=for-the-badge&logo=android&logoColor=white)](https://developer.android.com/)
[![Kotlin](https://img.shields.io/badge/Kotlin-2.x-7F52FF?style=for-the-badge&logo=kotlin&logoColor=white)](https://kotlinlang.org/)
[![最低 SDK](https://img.shields.io/badge/Min%20SDK-24%20(Android%207.0%2B)-0078D4?style=for-the-badge)](https://developer.android.com/about/versions/nougat)
[![许可证](https://img.shields.io/badge/License-MIT-2EA44F?style=for-the-badge)](#作者与许可证)
[![最新版本](https://img.shields.io/github/v/release/rachosol/HyperSearch?style=for-the-badge&label=Release)](https://github.com/rachosol/HyperSearch/releases)

<p>
  <a href="../../README.md">English</a> ·
  <a href="README.es.md">Español</a> ·
  <a href="README.pt.md">Português</a> ·
  <a href="README.fr.md">Français</a> ·
  <a href="README.de.md">Deutsch</a> ·
  <a href="README.it.md">Italiano</a> ·
  <strong>简体中文</strong> ·
  <a href="README.ja.md">日本語</a> ·
  <a href="README.ko.md">한국어</a> ·
  <a href="README.ru.md">Русский</a>
</p>

</div>

---

## 应用截图

<div align="center">
<table>
  <tr>
    <td align="center">
      <img src="../screenshots/01_home.png" width="240" alt="HyperSearch 半透明主界面" /><br />
      <sub><strong>半透明 Spotlight 主界面</strong><br />模糊壁纸之上的极简零输入视图</sub>
    </td>
    <td align="center">
      <img src="../screenshots/02_feature.png" width="240" alt="HyperSearch 即时全局搜索结果" /><br />
      <sub><strong>毫秒级全局搜索</strong><br />应用、106 项 HyperOS 设置、文件与计算器</sub>
    </td>
    <td align="center">
      <img src="../screenshots/03_settings.png" width="240" alt="HyperSearch 搜索源与设置" /><br />
      <sub><strong>搜索源与 HyperOS 设置</strong><br />主题、SAF 文件夹、数字助理与键盘开关</sub>
    </td>
  </tr>
</table>
</div>

---

## 核心特性

- **<5 毫秒内存搜索引擎：** 已安装应用与系统设置使用预规范化内存热缓存，结合本地 **Room FTS4** 全文索引实现联系人与文件的瞬时检索。
- **纯净半透明 Spotlight 界面：** 原生 Android 12+ 跨窗口背景模糊（`windowBlurBehindRadius`）搭配 Material 3 磨砂玻璃卡片，并在顶部标题栏名称旁展示圆形应用品牌图标。未输入搜索词时保持界面清爽，仅保留顶部标题栏、搜索栏、分类筛选与可选最近搜索记录。
- **106 项 HyperOS 与 Android 深度设置：** 即搜即达**默认应用**（浏览器、桌面、电话、短信、相册、音乐、邮件、数字助理、打开链接）、应用双开、后台自启动、应用锁、权限管理、连接与共享、显示/120Hz/息屏显示、声音/杜比全景声、控制中心、桌面、安全与生物识别、电池与性能、内存扩展及开发者选项，支持多语言同义词与多级防崩溃 Intent 回退。
- **深度系统集成：**
  - **默认数字助理：** 通过电源键或屏幕底角手势一键唤出（`ACTION_ASSIST` / `VoiceInteractionService`）。
  - **控制中心快捷开关：** 直接在 HyperOS 控制中心添加「使用 HyperSearch 搜索」磁贴。
  - **桌面图标快捷方式（App Shortcuts）：** 长按图标直达全局搜索、HyperOS 设置或已索引文件。
- **联系人、SAF 文件、计算器与语音：** 搜索联系人直接拨号或发短信；基于 Storage Access Framework 零广域存储权限索引所选文件夹或单个文件（支持「下载」目录）；内置实时算式计算（点击即复制）与语音搜索。
- **灵活定制与 10 国语言：** 支持**自动 / 深色 / 浅色**磨砂主题、启动时自动弹出键盘开关，并内置 **10 种语言**完整本地化（`en`、`es`、`pt`、`fr`、`de`、`it`、`zh-CN`、`ja`、`ko`、`ru`）。
- **100% 本地隐私保护：** 无网络搜索回退、无联网权限、无统计分析与云端追踪。

---

## 权限与隐私说明

HyperSearch 的所有索引与搜索均 **100% 在设备本地运行**。应用**不申请** `INTERNET` 网络权限，绝不会向任何外部服务器上传搜索记录、联系人或文件信息。

| 权限 / 机制 | 类型 | 用途 | 是否可选 |
| :--- | :--- | :--- | :---: |
| `READ_CONTACTS` | 运行时权限 | 按姓名或号码检索本地联系人，并一键发起拨号或短信。 | 是 |
| Storage Access Framework (`OPEN_DOCUMENT` / `OPEN_DOCUMENT_TREE`) | 用户主动触发 | 仅索引用户手动选择的文件夹或文件（绝不申请 `READ_EXTERNAL_STORAGE` 或 `MANAGE_EXTERNAL_STORAGE`）。 | 是 |
| 清单 `<queries>` 声明 | 安装时 | 符合 Google Play 政策的包可见性声明，用于发现桌面应用、语音识别、拨号器并在跳转前校验 HyperOS 设置页面以防崩溃。 | 核心搜索必需 |
| `INTERNET` | — | **未申请。** 全部索引、计算与检索均完全离线运行。 | 未使用 |

---

## 安装与系统要求

- **最低 Android 版本：** Android 7.0 Nougat (API 24)
- **推荐环境：** Android 12+（支持原生跨窗口模糊效果）及 **小米 HyperOS** / MIUI（target SDK 36）
- **应用包名：** `com.rachosol.hypersearch`

### 下载安装包

前往 [GitHub Releases](https://github.com/rachosol/HyperSearch/releases) 下载最新编译好的 APK。

### HyperOS 集成提示

1. **电源键 / 语音助手手势：** 打开 HyperSearch → 设置 → 在*默认数字助理*下点击**指定**。
2. **控制中心磁贴：** 下拉控制中心 → 点击**编辑** → 添加**使用 HyperSearch 搜索**。

### 从源码构建

```bash
gradle assembleDebug
gradle :app:testDebugUnitTest
```

---

## 架构与技术栈

- **语言与界面：** Kotlin、Jetpack Compose、Material Design 3、自适应 Edge-to-Edge WindowInsets
- **架构模式：** MVVM（`ViewModel` + `StateFlow` + `collectAsStateWithLifecycle`）+ Coroutines 与 Flow
- **搜索与存储：** 双层本地检索引擎（<5 ms 内存热缓存 + **Room SQLite FTS4** `@Fts4`）及 **Jetpack DataStore Preferences**
- **系统 API：** `TileService`、`VoiceInteractionService` 与 `ACTION_ASSIST`、Storage Access Framework、Android 12+ `Window.setBackgroundBlurRadius`、应用独立语言（`locales_config.xml`）及 `Coil`
- **测试框架：** JUnit 4、Robolectric 与 Jetpack Compose UI Test

---

## 作者与许可证

作者：**Ramiro Choperena** — [github.com/rachosol](https://github.com/rachosol)

本项目基于 **MIT 许可证** 开源，详见仓库许可条款。
