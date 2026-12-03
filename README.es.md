<div align="center">

# HyperSearch

**Buscador universal translúcido estilo Spotlight diseñado para Xiaomi HyperOS y Android.**

[English](README.md) · [Español](README.es.md)

![Banner principal de HyperSearch](docs/images/hero-banner.jpg)

</div>

---

## Descripción general

**HyperSearch** lleva una capa de búsqueda universal translúcida con efecto cristal esmerilado, inspirada en Spotlight de iPhone, directamente a **Xiaomi HyperOS** y Android moderno. Está pensado para responder al instante combinando caché rápida en memoria RAM con un índice local **Room FTS4**, de modo que aplicaciones, contactos, archivos indexados, ajustes del sistema y cálculos matemáticos aparecen en milisegundos sin enviar tus datos a servidores externos.

## Características principales

- **Interfaz translúcida integrada con el sistema**: Aprovecha el desenfoque nativo entre ventanas de Android 12+ (`windowBlurBehindRadius`) y superficies de cristal Material 3 para mantener visible tu fondo de pantalla y launcher detrás de la búsqueda.
- **Búsqueda instantánea en milisegundos**: Combina caché en memoria para apps y ajustes de HyperOS con búsqueda de texto completo Room FTS4 para contactos y archivos indexados.
- **25 accesos directos del sistema e HyperOS**: Abre al instante Wi-Fi, Bluetooth, Redes móviles y doble SIM, Zona Wi-Fi portátil, NFC, Emitir / Interconectividad, Pantalla y tasa de refresco 120Hz, Sonido y Dolby Atmos, Notificaciones y Centro de control, Asistente digital predeterminado, Batería, Almacenamiento, Seguridad, Biometría, Opciones de desarrollador y más.
- **Lánzalo desde cualquier lugar**:
  - **Botón de Asistente en HyperOS**: Asigna HyperSearch como asistente digital predeterminado para abrirlo desde el botón de encendido o el gesto desde la esquina (`ACTION_ASSIST`).
  - **Control Center (Tile rápido)**: Añade el mosaico *Buscar con HyperSearch* directamente en el Centro de control de HyperOS.
  - **Atajos de icono**: Mantén pulsado el icono de la app para abrir directamente Búsqueda universal, Ajustes de HyperOS o Archivos indexados.
- **Contactos y marcación rápida**: Busca contactos para llamar o enviar SMS al instante, o escribe cualquier número de teléfono directamente en la barra de búsqueda.
- **Indexación de archivos y descargas con SAF**: Indexa subcarpetas o selecciona archivos puntuales desde carpetas restringidas como *Descargas* usando el Storage Access Framework de Android, sin permisos amplios de almacenamiento.
- **Calculadora instantánea y búsqueda por voz**: Resuelve expresiones matemáticas al vuelo (toca para copiar el resultado) o utiliza el micrófono para buscar con la voz.
- **Apariencia personalizable**: Cambia entre los modos **Auto**, **Oscuro** y **Claro**, y decide si el teclado debe abrirse automáticamente al iniciar.
- **100 % local y privado**: Búsqueda exclusivamente en el dispositivo, sin componente de búsqueda web ni telemetría externa.

---

## Capturas y diseño visual

<p align="center">
  <img src="docs/images/spotlight-showcase.jpg" alt="Vista translúcida estilo Spotlight de HyperSearch" width="100%" />
</p>

<p align="center">
  <img src="docs/images/hyperos-integration.jpg" alt="Integración con HyperOS e indexación local FTS4" width="100%" />
</p>

---

## Idiomas incluidos

HyperSearch cuenta con localización completa (interfaz, catálogo de ajustes del sistema y soporte de idioma por aplicación mediante `locales_config.xml`):

| Código | Idioma | Código | Idioma |
| :--- | :--- | :--- | :--- |
| `es` | Español | `it` | Italiano |
| `en` | English (Predeterminado) | `zh-CN` | 简体中文 |
| `pt` | Português | `ja` | 日本語 |
| `fr` | Français | `ko` | 한국어 |
| `de` | Deutsch | `ru` | Русский |

---

## Stack técnico

- **Lenguaje e interfaz**: Kotlin, Jetpack Compose, Material Design 3, diseño Edge-to-Edge adaptativo
- **Persistencia e indexación local**: Room Database con FTS4 (`@Fts4`) + DataStore Preferences
- **Concurrencia**: Kotlin Coroutines y `StateFlow` (`collectAsStateWithLifecycle`)
- **Integración con Android / HyperOS**: `TileService` (Ajustes rápidos), Activity de Asistente `ACTION_ASSIST`, Storage Access Framework (`OpenDocumentTree` / `OpenMultipleDocuments`) y `Window.setBackgroundBlurRadius`
- **Pruebas**: JUnit 4, Robolectric, Jetpack Compose UI Test

---

## Compilación y pruebas

1. Abre el proyecto en **Android Studio** o compílalo desde la terminal con Gradle:
   ```bash
   gradle assembleDebug
   ```
2. Ejecuta las pruebas unitarias y de interfaz con Robolectric:
   ```bash
   gradle :app:testDebugUnitTest
   ```

> **Consejo para HyperOS**: Para asignar HyperSearch al botón de encendido o gesto de asistente, abre **Ajustes → Aplicaciones → Aplicaciones predeterminadas → Aplicación de asistente digital** (o pulsa **Asignar** dentro del panel *Fuentes e HyperOS* de la propia app).
