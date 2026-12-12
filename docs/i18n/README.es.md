<div align="center">

<img src="../../app/src/main/res/mipmap-xxxhdpi/ic_launcher_round.png" width="96" alt="Logo de HyperSearch" />

# HyperSearch

**Buscador universal translúcido estilo Spotlight diseñado para Xiaomi HyperOS y Android.**

[![Plataforma](https://img.shields.io/badge/Platform-Android-3DDC84?style=for-the-badge&logo=android&logoColor=white)](https://developer.android.com/)
[![Kotlin](https://img.shields.io/badge/Kotlin-2.x-7F52FF?style=for-the-badge&logo=kotlin&logoColor=white)](https://kotlinlang.org/)
[![SDK Mínimo](https://img.shields.io/badge/Min%20SDK-24%20(Android%207.0%2B)-0078D4?style=for-the-badge)](https://developer.android.com/about/versions/nougat)
[![Licencia](https://img.shields.io/badge/License-MIT-2EA44F?style=for-the-badge)](#autor-y-licencia)
[![Último Release](https://img.shields.io/github/v/release/rachosol/HyperSearch?style=for-the-badge&label=Release)](https://github.com/rachosol/HyperSearch/releases)

<p>
  <a href="../../README.md">English</a> ·
  <strong>Español</strong> ·
  <a href="README.pt.md">Português</a> ·
  <a href="README.fr.md">Français</a> ·
  <a href="README.de.md">Deutsch</a> ·
  <a href="README.it.md">Italiano</a> ·
  <a href="README.zh-CN.md">简体中文</a> ·
  <a href="README.ja.md">日本語</a> ·
  <a href="README.ko.md">한국어</a> ·
  <a href="README.ru.md">Русский</a>
</p>

</div>

---

## Capturas de pantalla

<div align="center">
<table>
  <tr>
    <td align="center">
      <img src="../screenshots/01_home.png" width="240" alt="Inicio translúcido de HyperSearch" /><br />
      <sub><strong>Inicio Spotlight Translúcido</strong><br />Vista inicial limpia sobre fondo desenfocado</sub>
    </td>
    <td align="center">
      <img src="../screenshots/02_feature.png" width="240" alt="Resultados instantáneos de HyperSearch" /><br />
      <sub><strong>Búsqueda Universal Instantánea</strong><br />Apps, 106 ajustes de HyperOS, archivos y calculadora</sub>
    </td>
    <td align="center">
      <img src="../screenshots/03_settings.png" width="240" alt="Configuración y fuentes de HyperSearch" /><br />
      <sub><strong>Fuentes y Configuración</strong><br />Tema, carpetas SAF, asistente y control de teclado</sub>
    </td>
  </tr>
</table>
</div>

---

## Características principales

- **Motor de búsqueda en RAM (<5 ms):** Caché caliente pre-normalizada en memoria para aplicaciones instaladas y ajustes del sistema, combinada con un índice local de texto completo **Room FTS4** para contactos y archivos.
- **Interfaz translúcida limpia estilo Spotlight:** Desenfoque nativo entre ventanas en Android 12+ (`windowBlurBehindRadius`), superficies translúcidas Material 3 e icono circular de la app junto al título en la barra superior. Al abrir sin texto, mantiene el espacio inferior despejado mostrando solo la cabecera, la barra de búsqueda, los filtros de categoría y el historial reciente si está activo.
- **106 ajustes y subopciones profundas de HyperOS y Android:** Encuentra al instante menús internos como **Aplicaciones predeterminadas** (navegador, lanzador, teléfono, SMS, galería, música, correo, asistente digital, apertura de enlaces), Aplicaciones duales, Inicio automático en segundo plano, Bloqueo de aplicaciones, Permisos, Conectividad, Pantalla/120Hz/AOD, Sonido/Dolby Atmos, Centro de control, Pantalla de inicio, Seguridad/Biometría, Batería/Rendimiento, Extensión de memoria y Opciones de desarrollador, con sinónimos multilingües y lanzamiento anti-crash con *fallback* automático.
- **Integración nativa con el sistema:**
  - **Asistente digital predeterminado:** Ábrelo desde el botón de encendido o el gesto de asistente (`ACTION_ASSIST` / `VoiceInteractionService`).
  - **Acceso en el Centro de control:** Añade el mosaico *Buscar con HyperSearch* directamente al Centro de control de HyperOS.
  - **Atajos del icono (App Shortcuts):** Mantén pulsado el icono para ir directo a Búsqueda universal, Ajustes de HyperOS o Archivos indexados.
- **Contactos, archivos SAF, calculadora y voz:** Busca contactos para llamar o enviar SMS al instante, indexa carpetas o archivos puntuales con Storage Access Framework (incluida *Descargas*), calcula operaciones en línea (toca para copiar) o busca por voz.
- **Personalizable y multilingüe:** Cambia entre los temas translúcidos **Auto**, **Oscuro** y **Claro**, elige si abrir automáticamente el teclado al iniciar y disfruta de traducción completa en **10 idiomas** (`en`, `es`, `pt`, `fr`, `de`, `it`, `zh-CN`, `ja`, `ko`, `ru`).
- **Privacidad 100% local:** Sin búsqueda web, sin permiso de Internet, sin analíticas ni rastreadores.

---

## Permisos y Privacidad

HyperSearch procesa el **100% de tus datos de forma local en el dispositivo**. **No** solicita el permiso `INTERNET` y nunca envía consultas, contactos ni metadatos de archivos a servidores externos.

| Permiso / Mecanismo | Tipo | Propósito | ¿Opcional? |
| :--- | :--- | :--- | :---: |
| `READ_CONTACTS` | Tiempo de ejecución | Buscar contactos por nombre o número para iniciar llamadas o SMS directamente. | Sí |
| Storage Access Framework (`OPEN_DOCUMENT` / `OPEN_DOCUMENT_TREE`) | Iniciado por el usuario | Indexar únicamente las carpetas o archivos que elijas de forma explícita (sin permisos amplios como `READ_EXTERNAL_STORAGE` ni `MANAGE_EXTERNAL_STORAGE`). | Sí |
| Declaraciones `<queries>` en el manifiesto | Instalación | Visibilidad conforme a políticas de Play para listar apps del lanzador, reconocimiento de voz, marcador y verificar actividades de ajustes de HyperOS antes de abrirlas. | Necesario para búsqueda principal |
| `INTERNET` | — | **No solicitado.** Toda la indexación, cálculo y búsqueda se ejecuta 100% sin conexión. | No usado |

---

## Instalación y Requisitos

- **Versión mínima de Android:** Android 7.0 Nougat (API 24)
- **Recomendado:** Android 12+ (para desenfoque translúcido nativo) y **Xiaomi HyperOS** / MIUI (target SDK 36)
- **ID de paquete:** `com.rachosol.hypersearch`

### Descargar APK

Descarga la última versión compilada desde la sección de [Releases en GitHub](https://github.com/rachosol/HyperSearch/releases).

### Consejo de integración en HyperOS

1. **Botón de encendido / Gesto de asistente:** Abre HyperSearch → toca el icono de Configuración → pulsa **Asignar** en *Asistente digital predeterminado* (o ve a *Ajustes → Aplicaciones → Aplicaciones predeterminadas → App de asistencia digital*).
2. **Centro de control:** Desliza hacia abajo en el Centro de control → toca **Editar** → agrega **Buscar con HyperSearch**.

### Compilar desde el código fuente

```bash
gradle assembleDebug
gradle :app:testDebugUnitTest
```

---

## Arquitectura / Stack Técnico

- **Lenguaje e interfaz:** Kotlin, Jetpack Compose, Material Design 3, WindowInsets adaptativos de borde a borde
- **Arquitectura:** MVVM (`ViewModel` + `StateFlow` + `collectAsStateWithLifecycle`) con Coroutines y Flow
- **Motor de búsqueda y almacenamiento:** Arquitectura local en dos niveles: caché caliente pre-normalizada en RAM (<5 ms) + **Room SQLite FTS4** (`@Fts4`) y **Jetpack DataStore Preferences**
- **APIs del sistema:** `TileService` (Ajustes rápidos), `VoiceInteractionService` y `ACTION_ASSIST`, Storage Access Framework, `Window.setBackgroundBlurRadius` (Android 12+), idiomas por app (`locales_config.xml`) y `Coil`
- **Pruebas:** JUnit 4, Robolectric y Jetpack Compose UI Test

---

## Autor y Licencia

Creado por **Ramiro Choperena** — [github.com/rachosol](https://github.com/rachosol)

Distribuido bajo la **Licencia MIT**. Consulta los términos de licencia del repositorio para más detalles.
