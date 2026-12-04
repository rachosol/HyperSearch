package com.example.data

import android.content.Context
import android.content.Intent
import android.provider.Settings
import com.example.R
import com.example.data.HyperOsSettingsCatalog.ACTION_BATTERY_SAVER
import com.example.data.HyperOsSettingsCatalog.ACTION_BIOMETRIC_ENROLL
import com.example.data.HyperOsSettingsCatalog.ACTION_CAPTIONING
import com.example.data.HyperOsSettingsCatalog.ACTION_IGNORE_BATTERY_OPT
import com.example.data.HyperOsSettingsCatalog.ACTION_PRIVACY
import com.example.data.HyperOsSettingsCatalog.ACTION_SYSTEM_UPDATE
import com.example.data.HyperOsSettingsCatalog.entry
import com.example.model.SystemIconKey
import com.example.model.SystemSettingEntry

/**
 * Second half of the 106-entry HyperOS / Android Settings catalog:
 * Home Screen, Security & Biometrics, Battery & Performance, and Additional Settings & System.
 */
internal object HyperOsSettingsCatalogPart2 {

    fun build(context: Context): List<SystemSettingEntry> =
        buildHomeScreenEntries(context) +
            buildSecurityEntries(context) +
            buildBatteryEntries(context) +
            buildSystemAdditionalEntries(context)

    private fun buildHomeScreenEntries(context: Context): List<SystemSettingEntry> = listOf(
        entry(
            context = context,
            id = "home_screen",
            titleRes = R.string.sys_home_screen_title,
            subRes = R.string.sys_home_screen_sub,
            kwRes = R.string.sys_home_screen_kw,
            tagRes = R.string.sys_tag_home,
            primaryAction = Settings.ACTION_HOME_SETTINGS,
            fallbackAction = Settings.ACTION_SETTINGS,
            hyperOsComponents = listOf(
                "com.miui.home" to "com.miui.home.settings.MiuiHomeSettingActivity"
            ),
            universalKeywords = listOf("home screen", "pantalla de inicio", "escritorio", "drawer", "cajon de apps"),
            iconKey = SystemIconKey.HOME
        ),
        entry(
            context = context,
            id = "home_app_vault",
            titleRes = R.string.sys_home_app_vault_title,
            subRes = R.string.sys_home_app_vault_sub,
            kwRes = R.string.sys_home_app_vault_kw,
            tagRes = R.string.sys_tag_home,
            primaryAction = Settings.ACTION_HOME_SETTINGS,
            fallbackAction = Settings.ACTION_SETTINGS,
            hyperOsComponents = listOf(
                "com.miui.home" to "com.miui.home.settings.MiuiHomeSettingActivity"
            ),
            universalKeywords = listOf("app vault", "boveda de aplicaciones", "minus one", "google discover", "widgets"),
            iconKey = SystemIconKey.HOME
        ),
        entry(
            context = context,
            id = "home_icon_size",
            titleRes = R.string.sys_home_icon_size_title,
            subRes = R.string.sys_home_icon_size_sub,
            kwRes = R.string.sys_home_icon_size_kw,
            tagRes = R.string.sys_tag_home,
            primaryAction = Settings.ACTION_HOME_SETTINGS,
            fallbackAction = Settings.ACTION_DISPLAY_SETTINGS,
            hyperOsComponents = listOf(
                "com.miui.home" to "com.miui.home.settings.MiuiHomeSettingActivity"
            ),
            universalKeywords = listOf("icon size", "tamano de iconos", "iconos", "icons"),
            iconKey = SystemIconKey.HOME
        ),
        entry(
            context = context,
            id = "home_layout_grid",
            titleRes = R.string.sys_home_layout_grid_title,
            subRes = R.string.sys_home_layout_grid_sub,
            kwRes = R.string.sys_home_layout_grid_kw,
            tagRes = R.string.sys_tag_home,
            primaryAction = Settings.ACTION_HOME_SETTINGS,
            fallbackAction = Settings.ACTION_SETTINGS,
            hyperOsComponents = listOf(
                "com.miui.home" to "com.miui.home.settings.MiuiHomeSettingActivity"
            ),
            universalKeywords = listOf("home screen layout", "cuadricula pantalla inicio", "4x6", "5x6", "grid", "lock layout"),
            iconKey = SystemIconKey.HOME
        ),
        entry(
            context = context,
            id = "system_navigation",
            titleRes = R.string.sys_system_navigation_title,
            subRes = R.string.sys_system_navigation_sub,
            kwRes = R.string.sys_system_navigation_kw,
            tagRes = R.string.sys_tag_home,
            primaryAction = Settings.ACTION_SETTINGS,
            fallbackAction = Settings.ACTION_ACCESSIBILITY_SETTINGS,
            hyperOsComponents = listOf(
                "com.miui.home" to "com.miui.home.settings.MiuiHomeSettingActivity",
                "com.android.settings" to "com.android.settings.FullScreenDisplaySettings"
            ),
            universalKeywords = listOf("system navigation", "navegacion del sistema", "gestos", "gestures", "botones", "buttons", "barra navegacion"),
            iconKey = SystemIconKey.NAVIGATION
        ),
        entry(
            context = context,
            id = "wallpaper",
            titleRes = R.string.sys_wallpaper_title,
            subRes = R.string.sys_wallpaper_sub,
            kwRes = R.string.sys_wallpaper_kw,
            tagRes = R.string.sys_tag_home,
            primaryAction = Intent.ACTION_SET_WALLPAPER,
            fallbackAction = Settings.ACTION_DISPLAY_SETTINGS,
            universalKeywords = listOf("wallpaper", "fondo de pantalla", "temas", "themes", "super wallpaper", "personalizacion"),
            iconKey = SystemIconKey.WALLPAPER
        ),
        entry(
            context = context,
            id = "lock_screen",
            titleRes = R.string.sys_lock_screen_title,
            subRes = R.string.sys_lock_screen_sub,
            kwRes = R.string.sys_lock_screen_kw,
            tagRes = R.string.sys_tag_home,
            primaryAction = Settings.ACTION_DISPLAY_SETTINGS,
            fallbackAction = Settings.ACTION_SECURITY_SETTINGS,
            hyperOsComponents = listOf(
                "com.android.settings" to "com.android.settings.MiuiSecurityCommonSettings"
            ),
            universalKeywords = listOf("lock screen", "pantalla de bloqueo", "double tap", "doble toque", "sleep", "suspension", "carousel"),
            iconKey = SystemIconKey.LOCK_SCREEN
        )
    )

    private fun buildSecurityEntries(context: Context): List<SystemSettingEntry> = listOf(
        entry(
            context = context,
            id = "security",
            titleRes = R.string.sys_security_title,
            subRes = R.string.sys_security_sub,
            kwRes = R.string.sys_security_kw,
            tagRes = R.string.sys_tag_security,
            primaryAction = Settings.ACTION_SECURITY_SETTINGS,
            fallbackAction = Settings.ACTION_SETTINGS,
            universalKeywords = listOf("passwords and security", "contrasenas y seguridad", "security", "seguridad"),
            iconKey = SystemIconKey.SECURITY
        ),
        entry(
            context = context,
            id = "screen_lock",
            titleRes = R.string.sys_screen_lock_title,
            subRes = R.string.sys_screen_lock_sub,
            kwRes = R.string.sys_screen_lock_kw,
            tagRes = R.string.sys_tag_security,
            primaryAction = Settings.ACTION_SECURITY_SETTINGS,
            fallbackAction = Settings.ACTION_SETTINGS,
            hyperOsComponents = listOf(
                "com.android.settings" to "com.android.settings.MiuiSecurityChooseUnlock"
            ),
            universalKeywords = listOf("screen lock", "bloqueo de pantalla", "pin", "pattern", "patron", "password", "clave"),
            iconKey = SystemIconKey.LOCK_SCREEN
        ),
        entry(
            context = context,
            id = "biometrics",
            titleRes = R.string.sys_biometrics_title,
            subRes = R.string.sys_biometrics_sub,
            kwRes = R.string.sys_biometrics_kw,
            tagRes = R.string.sys_tag_security,
            primaryAction = ACTION_BIOMETRIC_ENROLL,
            fallbackAction = Settings.ACTION_SECURITY_SETTINGS,
            hyperOsComponents = listOf(
                "com.android.settings" to "com.android.settings.NewFingerprintActivity"
            ),
            universalKeywords = listOf("fingerprint", "huella dactilar", "huella", "biometrics", "biometria"),
            iconKey = SystemIconKey.BIOMETRIC
        ),
        entry(
            context = context,
            id = "face_unlock",
            titleRes = R.string.sys_face_unlock_title,
            subRes = R.string.sys_face_unlock_sub,
            kwRes = R.string.sys_face_unlock_kw,
            tagRes = R.string.sys_tag_security,
            primaryAction = ACTION_BIOMETRIC_ENROLL,
            fallbackAction = Settings.ACTION_SECURITY_SETTINGS,
            hyperOsComponents = listOf(
                "com.android.settings" to "com.android.settings.faceunlock.KeyguardSettingsFaceUnlockActivity"
            ),
            universalKeywords = listOf("face unlock", "desbloqueo facial", "datos faciales", "rostro", "face data"),
            iconKey = SystemIconKey.FACE_UNLOCK
        ),
        entry(
            context = context,
            id = "bluetooth_unlock",
            titleRes = R.string.sys_bluetooth_unlock_title,
            subRes = R.string.sys_bluetooth_unlock_sub,
            kwRes = R.string.sys_bluetooth_unlock_kw,
            tagRes = R.string.sys_tag_security,
            primaryAction = Settings.ACTION_SECURITY_SETTINGS,
            fallbackAction = Settings.ACTION_BLUETOOTH_SETTINGS,
            hyperOsComponents = listOf(
                "com.android.settings" to "com.android.settings.MiuiSecurityBluetoothSettings"
            ),
            universalKeywords = listOf("bluetooth unlock", "desbloqueo bluetooth", "mi band", "smart lock", "wearable"),
            iconKey = SystemIconKey.BLUETOOTH
        ),
        entry(
            context = context,
            id = "privacy",
            titleRes = R.string.sys_privacy_title,
            subRes = R.string.sys_privacy_sub,
            kwRes = R.string.sys_privacy_kw,
            tagRes = R.string.sys_tag_privacy,
            primaryAction = ACTION_PRIVACY,
            fallbackAction = Settings.ACTION_SECURITY_SETTINGS,
            universalKeywords = listOf("privacy", "privacidad", "dashboard", "camera access", "mic access", "ads"),
            iconKey = SystemIconKey.PRIVACY
        ),
        entry(
            context = context,
            id = "location",
            titleRes = R.string.sys_location_title,
            subRes = R.string.sys_location_sub,
            kwRes = R.string.sys_location_kw,
            tagRes = R.string.sys_tag_privacy,
            primaryAction = Settings.ACTION_LOCATION_SOURCE_SETTINGS,
            fallbackAction = Settings.ACTION_SETTINGS,
            universalKeywords = listOf("location", "ubicacion", "gps", "maps", "localizacion"),
            iconKey = SystemIconKey.LOCATION
        ),
        entry(
            context = context,
            id = "encryption_creds",
            titleRes = R.string.sys_encryption_creds_title,
            subRes = R.string.sys_encryption_creds_sub,
            kwRes = R.string.sys_encryption_creds_kw,
            tagRes = R.string.sys_tag_security,
            primaryAction = Settings.ACTION_SECURITY_SETTINGS,
            fallbackAction = Settings.ACTION_SETTINGS,
            hyperOsComponents = listOf(
                "com.android.settings" to "com.android.settings.TrustedCredentialsSettings"
            ),
            universalKeywords = listOf("encryption", "credentials", "cifrado", "credenciales", "certificates", "certificados", "ca"),
            iconKey = SystemIconKey.SECURITY
        ),
        entry(
            context = context,
            id = "trust_agents",
            titleRes = R.string.sys_trust_agents_title,
            subRes = R.string.sys_trust_agents_sub,
            kwRes = R.string.sys_trust_agents_kw,
            tagRes = R.string.sys_tag_security,
            primaryAction = Settings.ACTION_SECURITY_SETTINGS,
            fallbackAction = Settings.ACTION_SETTINGS,
            universalKeywords = listOf("trust agents", "agentes de confianza", "extend unlock", "smart lock"),
            iconKey = SystemIconKey.SECURITY
        ),
        entry(
            context = context,
            id = "emergency_sos",
            titleRes = R.string.sys_emergency_sos_title,
            subRes = R.string.sys_emergency_sos_sub,
            kwRes = R.string.sys_emergency_sos_kw,
            tagRes = R.string.sys_tag_security,
            primaryAction = Settings.ACTION_SECURITY_SETTINGS,
            fallbackAction = Settings.ACTION_SETTINGS,
            universalKeywords = listOf("emergency", "sos", "emergencia", "safety", "alerta"),
            iconKey = SystemIconKey.SECURITY
        ),
        entry(
            context = context,
            id = "find_device",
            titleRes = R.string.sys_find_device_title,
            subRes = R.string.sys_find_device_sub,
            kwRes = R.string.sys_find_device_kw,
            tagRes = R.string.sys_tag_security,
            primaryAction = Settings.ACTION_SECURITY_SETTINGS,
            fallbackAction = Settings.ACTION_SETTINGS,
            hyperOsComponents = listOf(
                "com.xiaomi.finddevice" to "com.xiaomi.finddevice.v2.ui.FindDeviceStatusActivity"
            ),
            universalKeywords = listOf("find device", "encontrar dispositivo", "find my phone", "buscar telefono", "perdido"),
            iconKey = SystemIconKey.LOCATION
        )
    )

    private fun buildBatteryEntries(context: Context): List<SystemSettingEntry> = listOf(
        entry(
            context = context,
            id = "battery",
            titleRes = R.string.sys_battery_title,
            subRes = R.string.sys_battery_sub,
            kwRes = R.string.sys_battery_kw,
            tagRes = R.string.sys_tag_power,
            primaryAction = Intent.ACTION_POWER_USAGE_SUMMARY,
            fallbackAction = ACTION_BATTERY_SAVER,
            hyperOsComponents = listOf(
                "com.miui.securitycenter" to "com.miui.powercenter.PowerMainActivity"
            ),
            universalKeywords = listOf("battery", "bateria", "energia", "power", "charging", "carga"),
            iconKey = SystemIconKey.BATTERY
        ),
        entry(
            context = context,
            id = "battery_saver",
            titleRes = R.string.sys_battery_saver_title,
            subRes = R.string.sys_battery_saver_sub,
            kwRes = R.string.sys_battery_saver_kw,
            tagRes = R.string.sys_tag_power,
            primaryAction = ACTION_BATTERY_SAVER,
            fallbackAction = Intent.ACTION_POWER_USAGE_SUMMARY,
            hyperOsComponents = listOf(
                "com.miui.securitycenter" to "com.miui.powercenter.savemode.PowerSaveActivity"
            ),
            universalKeywords = listOf("battery saver", "ahorro de bateria", "low power", "ahorrar energia"),
            iconKey = SystemIconKey.BATTERY_SAVER
        ),
        entry(
            context = context,
            id = "ultra_battery_saver",
            titleRes = R.string.sys_ultra_battery_saver_title,
            subRes = R.string.sys_ultra_battery_saver_sub,
            kwRes = R.string.sys_ultra_battery_saver_kw,
            tagRes = R.string.sys_tag_power,
            primaryAction = ACTION_BATTERY_SAVER,
            fallbackAction = Intent.ACTION_POWER_USAGE_SUMMARY,
            hyperOsComponents = listOf(
                "com.miui.securitycenter" to "com.miui.powercenter.PowerMainActivity"
            ),
            universalKeywords = listOf("ultra battery saver", "ahorro de bateria extremo", "super ahorro", "extreme"),
            iconKey = SystemIconKey.BATTERY_SAVER
        ),
        entry(
            context = context,
            id = "performance_mode",
            titleRes = R.string.sys_performance_mode_title,
            subRes = R.string.sys_performance_mode_sub,
            kwRes = R.string.sys_performance_mode_kw,
            tagRes = R.string.sys_tag_power,
            primaryAction = Intent.ACTION_POWER_USAGE_SUMMARY,
            fallbackAction = ACTION_BATTERY_SAVER,
            hyperOsComponents = listOf(
                "com.miui.securitycenter" to "com.miui.powercenter.PowerMainActivity"
            ),
            universalKeywords = listOf("performance mode", "modos de rendimiento", "equilibrado", "balanced", "gaming", "boost"),
            iconKey = SystemIconKey.PERFORMANCE
        ),
        entry(
            context = context,
            id = "battery_app_usage",
            titleRes = R.string.sys_battery_app_usage_title,
            subRes = R.string.sys_battery_app_usage_sub,
            kwRes = R.string.sys_battery_app_usage_kw,
            tagRes = R.string.sys_tag_power,
            primaryAction = ACTION_IGNORE_BATTERY_OPT,
            fallbackAction = Intent.ACTION_POWER_USAGE_SUMMARY,
            hyperOsComponents = listOf(
                "com.miui.powerkeeper" to "com.miui.powerkeeper.ui.HiddenAppsContainerManagementActivity"
            ),
            hyperOsActions = listOf("miui.intent.action.POWER_HIDE_MODE_APP_LIST"),
            universalKeywords = listOf("battery usage by app", "uso de bateria por aplicacion", "sin restricciones", "no restrictions", "powerkeeper"),
            iconKey = SystemIconKey.BATTERY
        ),
        entry(
            context = context,
            id = "optimized_charging",
            titleRes = R.string.sys_optimized_charging_title,
            subRes = R.string.sys_optimized_charging_sub,
            kwRes = R.string.sys_optimized_charging_kw,
            tagRes = R.string.sys_tag_power,
            primaryAction = Intent.ACTION_POWER_USAGE_SUMMARY,
            fallbackAction = Settings.ACTION_SETTINGS,
            hyperOsComponents = listOf(
                "com.miui.securitycenter" to "com.miui.powercenter.PowerMainActivity"
            ),
            universalKeywords = listOf("optimized charging", "carga optimizada", "battery health", "salud bateria", "80%", "night charging", "boost charging"),
            iconKey = SystemIconKey.BATTERY
        )
    )

    private fun buildSystemAdditionalEntries(context: Context): List<SystemSettingEntry> = listOf(
        entry(
            context = context,
            id = "additional_settings",
            titleRes = R.string.sys_additional_settings_title,
            subRes = R.string.sys_additional_settings_sub,
            kwRes = R.string.sys_additional_settings_kw,
            tagRes = R.string.sys_tag_system,
            primaryAction = Settings.ACTION_SETTINGS,
            fallbackAction = Settings.ACTION_DEVICE_INFO_SETTINGS,
            hyperOsComponents = listOf(
                "com.android.settings" to "com.android.settings.Settings\$AdditionalSettingsActivity"
            ),
            universalKeywords = listOf("additional settings", "ajustes adicionales", "more settings", "hyperos"),
            iconKey = SystemIconKey.BRIGHTNESS
        ),
        entry(
            context = context,
            id = "date_time",
            titleRes = R.string.sys_date_title,
            subRes = R.string.sys_date_sub,
            kwRes = R.string.sys_date_kw,
            tagRes = R.string.sys_tag_system,
            primaryAction = Settings.ACTION_DATE_SETTINGS,
            fallbackAction = Settings.ACTION_SETTINGS,
            universalKeywords = listOf("date and time", "fecha y hora", "timezone", "zona horaria", "reloj", "clock", "24h"),
            iconKey = SystemIconKey.DATE
        ),
        entry(
            context = context,
            id = "language",
            titleRes = R.string.sys_language_title,
            subRes = R.string.sys_language_sub,
            kwRes = R.string.sys_language_kw,
            tagRes = R.string.sys_tag_system,
            primaryAction = Settings.ACTION_LOCALE_SETTINGS,
            fallbackAction = Settings.ACTION_INPUT_METHOD_SETTINGS,
            universalKeywords = listOf("languages", "idiomas y entradas", "locale", "lenguaje", "idioma"),
            iconKey = SystemIconKey.LANGUAGE
        ),
        entry(
            context = context,
            id = "keyboard_input",
            titleRes = R.string.sys_keyboard_input_title,
            subRes = R.string.sys_keyboard_input_sub,
            kwRes = R.string.sys_keyboard_input_kw,
            tagRes = R.string.sys_tag_system,
            primaryAction = Settings.ACTION_INPUT_METHOD_SETTINGS,
            fallbackAction = Settings.ACTION_LOCALE_SETTINGS,
            universalKeywords = listOf("keyboard", "teclado", "input methods", "metodos de entrada", "gboard", "swiftkey", "autofill"),
            iconKey = SystemIconKey.KEYBOARD
        ),
        entry(
            context = context,
            id = "region",
            titleRes = R.string.sys_region_title,
            subRes = R.string.sys_region_sub,
            kwRes = R.string.sys_region_kw,
            tagRes = R.string.sys_tag_system,
            primaryAction = Settings.ACTION_LOCALE_SETTINGS,
            fallbackAction = Settings.ACTION_SETTINGS,
            hyperOsComponents = listOf(
                "com.android.settings" to "com.android.settings.RegionSettings"
            ),
            universalKeywords = listOf("region", "pais", "country", "zona", "xiaomi region"),
            iconKey = SystemIconKey.REGION
        ),
        entry(
            context = context,
            id = "accessibility",
            titleRes = R.string.sys_accessibility_title,
            subRes = R.string.sys_accessibility_sub,
            kwRes = R.string.sys_accessibility_kw,
            tagRes = R.string.sys_tag_system,
            primaryAction = Settings.ACTION_ACCESSIBILITY_SETTINGS,
            fallbackAction = Settings.ACTION_SETTINGS,
            universalKeywords = listOf("accessibility", "accesibilidad", "talkback", "magnification", "zoom"),
            iconKey = SystemIconKey.ACCESSIBILITY
        ),
        entry(
            context = context,
            id = "accessibility_vision",
            titleRes = R.string.sys_accessibility_vision_title,
            subRes = R.string.sys_accessibility_vision_sub,
            kwRes = R.string.sys_accessibility_vision_kw,
            tagRes = R.string.sys_tag_system,
            primaryAction = Settings.ACTION_ACCESSIBILITY_SETTINGS,
            fallbackAction = Settings.ACTION_DISPLAY_SETTINGS,
            universalKeywords = listOf("vision", "accesibilidad vision", "talkback", "color correction", "high contrast", "daltonismo", "lupa"),
            iconKey = SystemIconKey.ACCESSIBILITY
        ),
        entry(
            context = context,
            id = "accessibility_hearing",
            titleRes = R.string.sys_accessibility_hearing_title,
            subRes = R.string.sys_accessibility_hearing_sub,
            kwRes = R.string.sys_accessibility_hearing_kw,
            tagRes = R.string.sys_tag_system,
            primaryAction = ACTION_CAPTIONING,
            fallbackAction = Settings.ACTION_ACCESSIBILITY_SETTINGS,
            universalKeywords = listOf("hearing", "audicion", "subtitulos", "captions", "mono audio", "live transcribe"),
            iconKey = SystemIconKey.ACCESSIBILITY
        ),
        entry(
            context = context,
            id = "accessibility_physical",
            titleRes = R.string.sys_accessibility_physical_title,
            subRes = R.string.sys_accessibility_physical_sub,
            kwRes = R.string.sys_accessibility_physical_kw,
            tagRes = R.string.sys_tag_system,
            primaryAction = Settings.ACTION_ACCESSIBILITY_SETTINGS,
            fallbackAction = Settings.ACTION_SETTINGS,
            universalKeywords = listOf("physical", "fisico", "interaccion", "switch access", "touch delay", "click", "power button ends call"),
            iconKey = SystemIconKey.ACCESSIBILITY
        ),
        entry(
            context = context,
            id = "one_handed_mode",
            titleRes = R.string.sys_one_handed_mode_title,
            subRes = R.string.sys_one_handed_mode_sub,
            kwRes = R.string.sys_one_handed_mode_kw,
            tagRes = R.string.sys_tag_system,
            primaryAction = Settings.ACTION_ACCESSIBILITY_SETTINGS,
            fallbackAction = Settings.ACTION_SETTINGS,
            hyperOsComponents = listOf(
                "com.android.settings" to "com.android.settings.OneHandedModeActivity"
            ),
            universalKeywords = listOf("one handed mode", "modo a una mano", "una mano", "compact screen"),
            iconKey = SystemIconKey.ONE_HAND
        ),
        entry(
            context = context,
            id = "quick_ball",
            titleRes = R.string.sys_quick_ball_title,
            subRes = R.string.sys_quick_ball_sub,
            kwRes = R.string.sys_quick_ball_kw,
            tagRes = R.string.sys_tag_hyperos,
            primaryAction = Settings.ACTION_SETTINGS,
            fallbackAction = Settings.ACTION_ACCESSIBILITY_SETTINGS,
            hyperOsComponents = listOf(
                "com.miui.touchassistant" to "com.miui.touchassistant.SettingsActivity"
            ),
            universalKeywords = listOf("quick ball", "bola flotante", "touch assistant", "boton flotante", "assistive touch"),
            iconKey = SystemIconKey.FLOATING
        ),
        entry(
            context = context,
            id = "floating_windows",
            titleRes = R.string.sys_floating_windows_title,
            subRes = R.string.sys_floating_windows_sub,
            kwRes = R.string.sys_floating_windows_kw,
            tagRes = R.string.sys_tag_hyperos,
            primaryAction = Settings.ACTION_SETTINGS,
            fallbackAction = Settings.ACTION_APPLICATION_SETTINGS,
            hyperOsComponents = listOf(
                "com.miui.securitycenter" to "com.miui.gamebooster.videobox.settings.VideoBoxSettingsActivity",
                "com.android.settings" to "com.android.settings.freeform.FreeformGuideSettings"
            ),
            universalKeywords = listOf("floating windows", "ventanas flotantes", "sidebar", "barra lateral", "video toolbox", "split screen"),
            iconKey = SystemIconKey.FLOATING
        ),
        entry(
            context = context,
            id = "memory_extension",
            titleRes = R.string.sys_memory_extension_title,
            subRes = R.string.sys_memory_extension_sub,
            kwRes = R.string.sys_memory_extension_kw,
            tagRes = R.string.sys_tag_hyperos,
            primaryAction = Settings.ACTION_INTERNAL_STORAGE_SETTINGS,
            fallbackAction = Settings.ACTION_SETTINGS,
            hyperOsComponents = listOf(
                "com.android.settings" to "com.android.settings.MemoryExtensionActivity"
            ),
            universalKeywords = listOf("memory extension", "extension de memoria", "ram virtual", "virtual ram", "swap", "zram"),
            iconKey = SystemIconKey.RAM
        ),
        entry(
            context = context,
            id = "storage",
            titleRes = R.string.sys_storage_title,
            subRes = R.string.sys_storage_sub,
            kwRes = R.string.sys_storage_kw,
            tagRes = R.string.sys_tag_system,
            primaryAction = Settings.ACTION_INTERNAL_STORAGE_SETTINGS,
            fallbackAction = Settings.ACTION_MEMORY_CARD_SETTINGS,
            universalKeywords = listOf("storage", "almacenamiento", "espacio", "space", "disco", "gb"),
            iconKey = SystemIconKey.STORAGE
        ),
        entry(
            context = context,
            id = "cleaner",
            titleRes = R.string.sys_cleaner_title,
            subRes = R.string.sys_cleaner_sub,
            kwRes = R.string.sys_cleaner_kw,
            tagRes = R.string.sys_tag_hyperos,
            primaryAction = Settings.ACTION_INTERNAL_STORAGE_SETTINGS,
            fallbackAction = Settings.ACTION_SETTINGS,
            hyperOsComponents = listOf(
                "com.miui.cleanmaster" to "com.miui.optimizecenter.MainActivity",
                "com.miui.securitycenter" to "com.miui.optimizecenter.MainActivity"
            ),
            hyperOsActions = listOf("miui.intent.action.GARBAGE_CLEANUP"),
            universalKeywords = listOf("cleaner", "limpiador", "clean cache", "basura", "junk", "liberar espacio"),
            iconKey = SystemIconKey.CLEANER
        ),
        entry(
            context = context,
            id = "backup_restore",
            titleRes = R.string.sys_backup_restore_title,
            subRes = R.string.sys_backup_restore_sub,
            kwRes = R.string.sys_backup_restore_kw,
            tagRes = R.string.sys_tag_system,
            primaryAction = ACTION_PRIVACY,
            fallbackAction = Settings.ACTION_SYNC_SETTINGS,
            hyperOsComponents = listOf(
                "com.miui.cloudbackup" to "com.miui.cloudbackup.activity.CloudBackupMainActivity",
                "com.android.settings" to "com.android.settings.backup.BackupSettingsActivity"
            ),
            universalKeywords = listOf("backup", "restore", "copia de seguridad", "restaurar", "respaldo", "xiaomi cloud", "google one"),
            iconKey = SystemIconKey.BACKUP
        ),
        entry(
            context = context,
            id = "factory_reset",
            titleRes = R.string.sys_factory_reset_title,
            subRes = R.string.sys_factory_reset_sub,
            kwRes = R.string.sys_factory_reset_kw,
            tagRes = R.string.sys_tag_system,
            primaryAction = ACTION_PRIVACY,
            fallbackAction = Settings.ACTION_SETTINGS,
            hyperOsComponents = listOf(
                "com.android.settings" to "com.android.settings.MasterClear"
            ),
            universalKeywords = listOf("factory reset", "restablecer de fabrica", "formatear", "borrar todo", "wipe", "reset"),
            iconKey = SystemIconKey.RESET
        ),
        entry(
            context = context,
            id = "developer",
            titleRes = R.string.sys_developer_title,
            subRes = R.string.sys_developer_sub,
            kwRes = R.string.sys_developer_kw,
            tagRes = R.string.sys_tag_advanced,
            primaryAction = Settings.ACTION_APPLICATION_DEVELOPMENT_SETTINGS,
            fallbackAction = Settings.ACTION_DEVICE_INFO_SETTINGS,
            universalKeywords = listOf("developer options", "opciones de desarrollador", "adb", "usb debugging", "dpi", "oem unlock", "fps"),
            iconKey = SystemIconKey.DEVELOPER
        ),
        entry(
            context = context,
            id = "hyperos_about",
            titleRes = R.string.sys_about_title,
            subRes = R.string.sys_about_sub,
            kwRes = R.string.sys_about_kw,
            tagRes = R.string.sys_tag_hyperos,
            primaryAction = Settings.ACTION_DEVICE_INFO_SETTINGS,
            fallbackAction = Settings.ACTION_SETTINGS,
            universalKeywords = listOf("about phone", "sobre el telefono", "acerca del telefono", "hyperos", "imei", "specs", "model"),
            iconKey = SystemIconKey.ABOUT
        ),
        entry(
            context = context,
            id = "hyperos_updater",
            titleRes = R.string.sys_updater_title,
            subRes = R.string.sys_updater_sub,
            kwRes = R.string.sys_updater_kw,
            tagRes = R.string.sys_tag_hyperos,
            primaryAction = ACTION_SYSTEM_UPDATE,
            fallbackAction = Settings.ACTION_DEVICE_INFO_SETTINGS,
            hyperOsComponents = listOf(
                "com.android.updater" to "com.android.updater.MainActivity"
            ),
            universalKeywords = listOf("system update", "actualizaciones del sistema", "ota", "patch", "parche", "hyperos update"),
            iconKey = SystemIconKey.UPDATE
        ),
        entry(
            context = context,
            id = "security_status",
            titleRes = R.string.sys_security_status_title,
            subRes = R.string.sys_security_status_sub,
            kwRes = R.string.sys_security_status_kw,
            tagRes = R.string.sys_tag_security,
            primaryAction = Settings.ACTION_SECURITY_SETTINGS,
            fallbackAction = ACTION_SYSTEM_UPDATE,
            universalKeywords = listOf("security status", "estado de seguridad", "google play protect", "play system update", "parche seguridad"),
            iconKey = SystemIconKey.SECURITY
        ),
        entry(
            context = context,
            id = "accounts",
            titleRes = R.string.sys_accounts_title,
            subRes = R.string.sys_accounts_sub,
            kwRes = R.string.sys_accounts_kw,
            tagRes = R.string.sys_tag_accounts,
            primaryAction = Settings.ACTION_SYNC_SETTINGS,
            fallbackAction = Settings.ACTION_ADD_ACCOUNT,
            universalKeywords = listOf("accounts", "cuentas", "sync", "sincronizacion", "xiaomi account", "google account"),
            iconKey = SystemIconKey.ACCOUNTS
        ),
        entry(
            context = context,
            id = "all_settings",
            titleRes = R.string.sys_all_settings_title,
            subRes = R.string.sys_all_settings_sub,
            kwRes = R.string.sys_all_settings_kw,
            tagRes = R.string.sys_tag_system,
            primaryAction = Settings.ACTION_SETTINGS,
            fallbackAction = null,
            universalKeywords = listOf("settings", "ajustes", "configuracion", "preferencias", "system"),
            iconKey = SystemIconKey.BRIGHTNESS
        )
    )
}
