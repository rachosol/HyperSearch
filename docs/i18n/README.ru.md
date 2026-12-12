<div align="center">

<img src="../../app/src/main/res/mipmap-xxxhdpi/ic_launcher_round.png" width="96" alt="Логотип HyperSearch" />

# HyperSearch

**Полупрозрачный универсальный поиск в стиле Spotlight для Xiaomi HyperOS и Android.**

[![Платформа](https://img.shields.io/badge/Platform-Android-3DDC84?style=for-the-badge&logo=android&logoColor=white)](https://developer.android.com/)
[![Kotlin](https://img.shields.io/badge/Kotlin-2.x-7F52FF?style=for-the-badge&logo=kotlin&logoColor=white)](https://kotlinlang.org/)
[![Мин. SDK](https://img.shields.io/badge/Min%20SDK-24%20(Android%207.0%2B)-0078D4?style=for-the-badge)](https://developer.android.com/about/versions/nougat)
[![Лицензия](https://img.shields.io/badge/License-MIT-2EA44F?style=for-the-badge)](#автор-и-лицензия)
[![Последний релиз](https://img.shields.io/github/v/release/rachosol/HyperSearch?style=for-the-badge&label=Release)](https://github.com/rachosol/HyperSearch/releases)

<p>
  <a href="../../README.md">English</a> ·
  <a href="README.es.md">Español</a> ·
  <a href="README.pt.md">Português</a> ·
  <a href="README.fr.md">Français</a> ·
  <a href="README.de.md">Deutsch</a> ·
  <a href="README.it.md">Italiano</a> ·
  <a href="README.zh-CN.md">简体中文</a> ·
  <a href="README.ja.md">日本語</a> ·
  <a href="README.ko.md">한국어</a> ·
  <strong>Русский</strong>
</p>

</div>

---

## Скриншоты

<div align="center">
<table>
  <tr>
    <td align="center">
      <img src="../screenshots/01_home.png" width="240" alt="Полупрозрачный главный экран HyperSearch" /><br />
      <sub><strong>Полупрозрачный Spotlight</strong><br />Чистый стартовый экран поверх размытых обоев</sub>
    </td>
    <td align="center">
      <img src="../screenshots/02_feature.png" width="240" alt="Мгновенные результаты HyperSearch" /><br />
      <sub><strong>Мгновенный поиск</strong><br />Приложения, 106 настроек HyperOS, файлы и калькулятор</sub>
    </td>
    <td align="center">
      <img src="../screenshots/03_settings.png" width="240" alt="Источники и настройки HyperSearch" /><br />
      <sub><strong>Источники и настройки</strong><br />Тема, папки SAF, ассистент и параметры клавиатуры</sub>
    </td>
  </tr>
</table>
</div>

---

## Ключевые возможности

- **Поиск в ОЗУ быстрее 5 мс:** Предварительно нормализованный кэш в памяти для установленных приложений и системных настроек в связке с локальным полнотекстовым индексом **Room FTS4** для контактов и файлов.
- **Чистый полупрозрачный интерфейс в стиле Spotlight:** Нативное размытие фона Android 12+ (`windowBlurBehindRadius`), матовые карточки Material 3 и круглый значок приложения рядом с заголовком в верхней панели. При пустой строке поиска нижняя область остаётся свободной — отображаются только заголовок, строка поиска, фильтры категорий и недавняя история (если включена).
- **106 глубоких настроек и подразделов HyperOS и Android:** Мгновенный переход к **Приложениям по умолчанию** (браузер, рабочий стол, телефон, SMS, галерея, музыка, почта, цифровой помощник, открытие ссылок), Клонированию приложений, Автозапуску в фоне, Защите приложений, Разрешениям, Подключению, Экрану/120 Гц/AOD, Звуку/Dolby Atmos, Центру управления, Рабочему столу, Безопасности/Биометрии, Батарее/Производительности, Расширению памяти и Параметрам разработчика — с многоязычными синонимами и безопасным каскадным *fallback* без вылетов.
- **Нативная интеграция с системой:**
  - **Цифровой помощник по умолчанию:** Запуск по кнопке питания или жесту ассистента (`ACTION_ASSIST` / `VoiceInteractionService`).
  - **Плитка Центра управления:** Добавьте плитку *Поиск через HyperSearch* прямо в шторку HyperOS.
  - **Ярлыки иконки (App Shortcuts):** Долгое нажатие на значок открывает Универсальный поиск, Настройки HyperOS или Индексированные файлы.
- **Контакты, файлы SAF, калькулятор и голос:** Звонки и SMS из результатов поиска, индексация выбранных папок или отдельных файлов через Storage Access Framework (включая *Загрузки*), встроенный калькулятор (нажмите, чтобы скопировать) и голосовой поиск.
- **Гибкая настройка и 10 языков:** Темы **Авто**, **Тёмная** и **Светлая**, переключатель автооткрытия клавиатуры и полная локализация на **10 языков** (`en`, `es`, `pt`, `fr`, `de`, `it`, `zh-CN`, `ja`, `ko`, `ru`).
- **100% локальная приватность:** Без веб-поиска, без разрешения на доступ в Интернет, без аналитики и облачного отслеживания.

---

## Разрешения и конфиденциальность

HyperSearch обрабатывает **100% данных локально на устройстве**. Приложение **не** запрашивает разрешение `INTERNET` и никогда не передаёт запросы, контакты или метаданные файлов на внешние серверы.

| Разрешение / Механизм | Тип | Назначение | Опционально? |
| :--- | :--- | :--- | :---: |
| `READ_CONTACTS` | Во время работы | Поиск контактов по имени или номеру для быстрого звонка или отправки SMS. | Да |
| Storage Access Framework (`OPEN_DOCUMENT` / `OPEN_DOCUMENT_TREE`) | По выбору пользователя | Индексация только явно выбранных папок или файлов (без широких разрешений вроде `READ_EXTERNAL_STORAGE` или `MANAGE_EXTERNAL_STORAGE`). | Да |
| Секция `<queries>` в манифесте | При установке | Соответствующая правилам Google Play видимость приложений лаунчера, распознавания речи, звонилки и безопасная проверка экранов настроек HyperOS перед запуском. | Требуется для основного поиска |
| `INTERNET` | — | **Не запрашивается.** Вся индексация, вычисления и поиск работают полностью офлайн. | Не используется |

---

## Установка и требования

- **Минимальная версия Android:** Android 7.0 Nougat (API 24)
- **Рекомендуется:** Android 12+ (для нативного размытия окон) и **Xiaomi HyperOS** / MIUI (target SDK 36)
- **ID пакета:** `com.rachosol.hypersearch`

### Скачать APK

Загрузите последнюю сборку APK на странице [GitHub Releases](https://github.com/rachosol/HyperSearch/releases).

### Совет по интеграции в HyperOS

1. **Кнопка питания / Жест ассистента:** Откройте HyperSearch → Настройки → нажмите **Назначить** в разделе *Цифровой помощник по умолчанию*.
2. **Центр управления:** Откройте шторку → **Изменить** → добавьте **Поиск через HyperSearch**.

### Сборка из исходного кода

```bash
gradle assembleDebug
gradle :app:testDebugUnitTest
```

---

## Архитектура и стек технологий

- **Язык и UI:** Kotlin, Jetpack Compose, Material Design 3, адаптивные Edge-to-Edge WindowInsets
- **Архитектура:** MVVM (`ViewModel` + `StateFlow` + `collectAsStateWithLifecycle`) с Coroutines и Flow
- **Поиск и хранение:** Двухуровневый локальный движок: кэш в ОЗУ (<5 мс) + **Room SQLite FTS4** (`@Fts4`) и **Jetpack DataStore Preferences**
- **Системные API:** `TileService`, `VoiceInteractionService` и `ACTION_ASSIST`, Storage Access Framework, `Window.setBackgroundBlurRadius` (Android 12+), языки для отдельных приложений (`locales_config.xml`) и `Coil`
- **Тестирование:** JUnit 4, Robolectric и Jetpack Compose UI Test

---

## Автор и лицензия

Автор: **Ramiro Choperena** — [github.com/rachosol](https://github.com/rachosol)

Распространяется по **лицензии MIT**. Подробности см. в условиях лицензии репозитория.
