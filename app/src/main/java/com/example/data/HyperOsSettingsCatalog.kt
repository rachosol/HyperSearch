package com.example.data

import android.content.Context
import android.content.Intent
import android.provider.Settings
import androidx.annotation.StringRes
import com.example.R
import com.example.model.SystemIconKey
import com.example.model.SystemSettingEntry

/**
 * Comprehensive RAM-cached catalog of 106 Xiaomi HyperOS / MIUI & Android Settings deep entries.
 * Each entry prioritizes safe HyperOS/MIUI routes (ComponentName / custom actions) and automatically
 * falls back to standard Android Settings.ACTION_* and finally Settings.ACTION_SETTINGS.
 */
object HyperOsSettingsCatalog {

    internal const val ACTION_MANAGE_DEFAULT_APPS = "android.settings.MANAGE_DEFAULT_APPS_SETTINGS"
    internal const val ACTION_APP_OPEN_BY_DEFAULT = "android.settings.APP_OPEN_BY_DEFAULT_SETTINGS"
    internal const val ACTION_ALL_APPS_NOTIFICATION = "android.settings.ALL_APPS_NOTIFICATION_SETTINGS"
    internal const val ACTION_NOTIFICATION_HISTORY = "android.settings.NOTIFICATION_HISTORY"
    internal const val ACTION_NOTIFICATION_LISTENER = "android.settings.ACTION_NOTIFICATION_LISTENER_SETTINGS"
    internal const val ACTION_ZEN_MODE_PRIORITY = "android.settings.ZEN_MODE_PRIORITY_SETTINGS"
    internal const val ACTION_NIGHT_DISPLAY = "android.settings.NIGHT_DISPLAY_SETTINGS"
    internal const val ACTION_BIOMETRIC_ENROLL = "android.settings.BIOMETRIC_ENROLL"
    internal const val ACTION_DATA_USAGE = "android.settings.DATA_USAGE_SETTINGS"
    internal const val ACTION_VPN = "android.settings.VPN_SETTINGS"
    internal const val ACTION_SYSTEM_UPDATE = "android.settings.SYSTEM_UPDATE_SETTINGS"
    internal const val ACTION_PRIVACY = "android.settings.PRIVACY_SETTINGS"
    internal const val ACTION_CAPTIONING = "android.settings.CAPTIONING_SETTINGS"
    internal const val ACTION_BATTERY_SAVER = "android.settings.BATTERY_SAVER_SETTINGS"
    internal const val ACTION_IGNORE_BATTERY_OPT = "android.settings.IGNORE_BATTERY_OPTIMIZATION_SETTINGS"
    internal const val ACTION_MANAGE_OVERLAY = "android.settings.action.MANAGE_OVERLAY_PERMISSION"
    internal const val ACTION_APP_LOCALE = "android.settings.APP_LOCALE_SETTINGS"

    fun build(context: Context): List<SystemSettingEntry> =
        buildAppsEntries(context) +
            buildConnectivityEntries(context) +
            buildDisplayEntries(context) +
            buildSoundEntries(context) +
            buildNotificationsEntries(context) +
            HyperOsSettingsCatalogPart2.build(context)

    internal fun entry(
        context: Context,
        id: String,
        @StringRes titleRes: Int,
        @StringRes subRes: Int,
        @StringRes kwRes: Int,
        @StringRes tagRes: Int,
        primaryAction: String,
        fallbackAction: String? = Settings.ACTION_SETTINGS,
        hyperOsComponents: List<Pair<String, String>> = emptyList(),
        hyperOsActions: List<String> = emptyList(),
        extras: Map<String, String> = emptyMap(),
        universalKeywords: List<String> = emptyList(),
        iconKey: SystemIconKey
    ): SystemSettingEntry {
        val localizedKeywords = context.getString(kwRes)
            .split(',', '、', '，', ';')
            .map { it.trim() }
            .filter { it.isNotEmpty() }
        return SystemSettingEntry(
            id = id,
            title = context.getString(titleRes),
            subtitle = context.getString(subRes),
            keywords = (localizedKeywords + universalKeywords).distinct(),
            categoryTag = context.getString(tagRes),
            primaryAction = primaryAction,
            fallbackAction = fallbackAction,
            hyperOsComponents = hyperOsComponents,
            hyperOsActions = hyperOsActions,
            extras = extras,
            iconKey = iconKey
        )
    }

    private fun buildAppsEntries(context: Context): List<SystemSettingEntry> = listOf(
        entry(
            context = context,
            id = "apps_hub",
            titleRes = R.string.sys_apps_hub_title,
            subRes = R.string.sys_apps_hub_sub,
            kwRes = R.string.sys_apps_hub_kw,
            tagRes = R.string.sys_tag_apps,
            primaryAction = Settings.ACTION_APPLICATION_SETTINGS,
            fallbackAction = Settings.ACTION_MANAGE_ALL_APPLICATIONS_SETTINGS,
            hyperOsComponents = listOf(
                "com.android.settings" to "com.android.settings.applications.AppDashboardActivity",
                "com.miui.securitycenter" to "com.miui.appmanager.ApplicationsDetailsActivity"
            ),
            universalKeywords = listOf("apps", "aplicaciones", "applications", "hyperos"),
            iconKey = SystemIconKey.APPS
        ),
        entry(
            context = context,
            id = "apps_manage",
            titleRes = R.string.sys_apps_title,
            subRes = R.string.sys_apps_sub,
            kwRes = R.string.sys_apps_kw,
            tagRes = R.string.sys_tag_apps,
            primaryAction = Settings.ACTION_MANAGE_ALL_APPLICATIONS_SETTINGS,
            fallbackAction = Settings.ACTION_APPLICATION_SETTINGS,
            hyperOsComponents = listOf(
                "com.miui.securitycenter" to "com.miui.appmanager.AppManagerMainActivity"
            ),
            universalKeywords = listOf("manage apps", "administrar aplicaciones", "cache", "uninstall", "desinstalar"),
            iconKey = SystemIconKey.APPS
        ),
        entry(
            context = context,
            id = "apps_default",
            titleRes = R.string.sys_apps_default_title,
            subRes = R.string.sys_apps_default_sub,
            kwRes = R.string.sys_apps_default_kw,
            tagRes = R.string.sys_tag_apps,
            primaryAction = ACTION_MANAGE_DEFAULT_APPS,
            fallbackAction = Settings.ACTION_APPLICATION_SETTINGS,
            hyperOsComponents = listOf(
                "com.android.settings" to "com.android.settings.applications.DefaultAppSettingsActivity",
                "com.miui.securitycenter" to "com.miui.appmanager.PreferredAppsActivity"
            ),
            universalKeywords = listOf("default apps", "aplicaciones predeterminadas", "apps por defecto", "predeterminadas", "default"),
            iconKey = SystemIconKey.DEFAULT_APPS
        ),
        entry(
            context = context,
            id = "apps_default_browser",
            titleRes = R.string.sys_apps_default_browser_title,
            subRes = R.string.sys_apps_default_browser_sub,
            kwRes = R.string.sys_apps_default_browser_kw,
            tagRes = R.string.sys_tag_apps,
            primaryAction = ACTION_MANAGE_DEFAULT_APPS,
            fallbackAction = Settings.ACTION_APPLICATION_SETTINGS,
            universalKeywords = listOf("default browser", "navegador predeterminado", "chrome", "firefox", "mi browser", "web"),
            iconKey = SystemIconKey.DEFAULT_APPS
        ),
        entry(
            context = context,
            id = "apps_default_launcher",
            titleRes = R.string.sys_apps_default_launcher_title,
            subRes = R.string.sys_apps_default_launcher_sub,
            kwRes = R.string.sys_apps_default_launcher_kw,
            tagRes = R.string.sys_tag_apps,
            primaryAction = Settings.ACTION_HOME_SETTINGS,
            fallbackAction = ACTION_MANAGE_DEFAULT_APPS,
            hyperOsComponents = listOf(
                "com.android.settings" to "com.android.settings.HomeSettings"
            ),
            universalKeywords = listOf("default launcher", "lanzador predeterminado", "home app", "poco launcher", "nova"),
            iconKey = SystemIconKey.HOME
        ),
        entry(
            context = context,
            id = "apps_default_phone",
            titleRes = R.string.sys_apps_default_phone_title,
            subRes = R.string.sys_apps_default_phone_sub,
            kwRes = R.string.sys_apps_default_phone_kw,
            tagRes = R.string.sys_tag_apps,
            primaryAction = ACTION_MANAGE_DEFAULT_APPS,
            fallbackAction = Settings.ACTION_APPLICATION_SETTINGS,
            universalKeywords = listOf("default phone", "dialer", "telefono predeterminado", "marcador", "llamadas"),
            iconKey = SystemIconKey.DEFAULT_APPS
        ),
        entry(
            context = context,
            id = "apps_default_sms",
            titleRes = R.string.sys_apps_default_sms_title,
            subRes = R.string.sys_apps_default_sms_sub,
            kwRes = R.string.sys_apps_default_sms_kw,
            tagRes = R.string.sys_tag_apps,
            primaryAction = ACTION_MANAGE_DEFAULT_APPS,
            fallbackAction = Settings.ACTION_APPLICATION_SETTINGS,
            universalKeywords = listOf("default sms", "mensajes predeterminados", "messaging", "sms"),
            iconKey = SystemIconKey.DEFAULT_APPS
        ),
        entry(
            context = context,
            id = "apps_default_gallery",
            titleRes = R.string.sys_apps_default_gallery_title,
            subRes = R.string.sys_apps_default_gallery_sub,
            kwRes = R.string.sys_apps_default_gallery_kw,
            tagRes = R.string.sys_tag_apps,
            primaryAction = ACTION_MANAGE_DEFAULT_APPS,
            fallbackAction = Settings.ACTION_APPLICATION_SETTINGS,
            universalKeywords = listOf("default gallery", "galeria predeterminada", "photos", "fotos", "imagenes"),
            iconKey = SystemIconKey.DEFAULT_APPS
        ),
        entry(
            context = context,
            id = "apps_default_music",
            titleRes = R.string.sys_apps_default_music_title,
            subRes = R.string.sys_apps_default_music_sub,
            kwRes = R.string.sys_apps_default_music_kw,
            tagRes = R.string.sys_tag_apps,
            primaryAction = ACTION_MANAGE_DEFAULT_APPS,
            fallbackAction = Settings.ACTION_APPLICATION_SETTINGS,
            universalKeywords = listOf("default music", "musica predeterminada", "audio player", "spotify", "mp3"),
            iconKey = SystemIconKey.RINGTONE
        ),
        entry(
            context = context,
            id = "apps_default_email",
            titleRes = R.string.sys_apps_default_email_title,
            subRes = R.string.sys_apps_default_email_sub,
            kwRes = R.string.sys_apps_default_email_kw,
            tagRes = R.string.sys_tag_apps,
            primaryAction = ACTION_MANAGE_DEFAULT_APPS,
            fallbackAction = Settings.ACTION_APPLICATION_SETTINGS,
            universalKeywords = listOf("default email", "correo predeterminado", "mail", "gmail", "outlook"),
            iconKey = SystemIconKey.DEFAULT_APPS
        ),
        entry(
            context = context,
            id = "assistant_default",
            titleRes = R.string.sys_assistant_title,
            subRes = R.string.sys_assistant_sub,
            kwRes = R.string.sys_assistant_kw,
            tagRes = R.string.sys_tag_apps,
            primaryAction = Settings.ACTION_VOICE_INPUT_SETTINGS,
            fallbackAction = ACTION_MANAGE_DEFAULT_APPS,
            universalKeywords = listOf("assistant", "asistente digital", "default assistant", "hypersearch", "gemini", "power button"),
            iconKey = SystemIconKey.DEFAULT_APPS
        ),
        entry(
            context = context,
            id = "apps_open_links",
            titleRes = R.string.sys_apps_open_links_title,
            subRes = R.string.sys_apps_open_links_sub,
            kwRes = R.string.sys_apps_open_links_kw,
            tagRes = R.string.sys_tag_apps,
            primaryAction = ACTION_APP_OPEN_BY_DEFAULT,
            fallbackAction = ACTION_MANAGE_DEFAULT_APPS,
            universalKeywords = listOf("opening links", "apertura de enlaces", "abrir enlaces", "app links", "urls", "deep links"),
            iconKey = SystemIconKey.DEFAULT_APPS
        ),
        entry(
            context = context,
            id = "apps_dual",
            titleRes = R.string.sys_apps_dual_title,
            subRes = R.string.sys_apps_dual_sub,
            kwRes = R.string.sys_apps_dual_kw,
            tagRes = R.string.sys_tag_apps,
            primaryAction = Settings.ACTION_APPLICATION_SETTINGS,
            fallbackAction = Settings.ACTION_SETTINGS,
            hyperOsComponents = listOf(
                "com.miui.securitycore" to "com.miui.xspace.ui.activity.XSpaceSettingActivity",
                "com.miui.securitycenter" to "com.miui.xspace.ui.activity.XSpaceSettingActivity"
            ),
            hyperOsActions = listOf("miui.intent.action.XSPACE_SETTING"),
            universalKeywords = listOf("dual apps", "aplicaciones duales", "clonar apps", "clone", "xspace", "whatsapp dual"),
            iconKey = SystemIconKey.DUAL_APPS
        ),
        entry(
            context = context,
            id = "apps_permissions",
            titleRes = R.string.sys_apps_permissions_title,
            subRes = R.string.sys_apps_permissions_sub,
            kwRes = R.string.sys_apps_permissions_kw,
            tagRes = R.string.sys_tag_apps,
            primaryAction = ACTION_PRIVACY,
            fallbackAction = Settings.ACTION_APPLICATION_SETTINGS,
            hyperOsComponents = listOf(
                "com.miui.securitycenter" to "com.miui.permcenter.MainAcitivty",
                "com.miui.securitycenter" to "com.miui.permcenter.permissions.PermissionsEditorActivity"
            ),
            hyperOsActions = listOf("miui.intent.action.APP_PERM_EDITOR"),
            universalKeywords = listOf("permissions", "permisos", "permcenter", "access"),
            iconKey = SystemIconKey.PERMISSIONS
        ),
        entry(
            context = context,
            id = "apps_app_permissions",
            titleRes = R.string.sys_apps_app_permissions_title,
            subRes = R.string.sys_apps_app_permissions_sub,
            kwRes = R.string.sys_apps_app_permissions_kw,
            tagRes = R.string.sys_tag_apps,
            primaryAction = ACTION_PRIVACY,
            fallbackAction = Settings.ACTION_APPLICATION_SETTINGS,
            hyperOsComponents = listOf(
                "com.miui.securitycenter" to "com.miui.permcenter.permissions.SystemAppPermissionDialogActivity",
                "com.android.permissioncontroller" to "com.android.permissioncontroller.permission.ui.ManagePermissionsActivity"
            ),
            universalKeywords = listOf("app permissions", "permisos de aplicaciones", "camera", "microphone", "contacts", "location"),
            iconKey = SystemIconKey.PERMISSIONS
        ),
        entry(
            context = context,
            id = "apps_autostart",
            titleRes = R.string.sys_apps_autostart_title,
            subRes = R.string.sys_apps_autostart_sub,
            kwRes = R.string.sys_apps_autostart_kw,
            tagRes = R.string.sys_tag_apps,
            primaryAction = Settings.ACTION_APPLICATION_SETTINGS,
            fallbackAction = Settings.ACTION_SETTINGS,
            hyperOsComponents = listOf(
                "com.miui.securitycenter" to "com.miui.permcenter.autostart.AutoStartManagementActivity"
            ),
            hyperOsActions = listOf("miui.intent.action.OP_AUTO_START"),
            universalKeywords = listOf("autostart", "inicio automatico", "background autostart", "segundo plano", "boot"),
            iconKey = SystemIconKey.AUTOSTART
        ),
        entry(
            context = context,
            id = "apps_lock",
            titleRes = R.string.sys_apps_lock_title,
            subRes = R.string.sys_apps_lock_sub,
            kwRes = R.string.sys_apps_lock_kw,
            tagRes = R.string.sys_tag_apps,
            primaryAction = Settings.ACTION_SECURITY_SETTINGS,
            fallbackAction = Settings.ACTION_APPLICATION_SETTINGS,
            hyperOsComponents = listOf(
                "com.miui.securitycenter" to "com.miui.applicationlock.SettingLockActivity",
                "com.miui.securitycenter" to "com.miui.applicationlock.ConfirmAccessControl"
            ),
            hyperOsActions = listOf("miui.intent.action.APP_LOCK"),
            universalKeywords = listOf("app lock", "bloqueo de aplicaciones", "bloquear apps", "hidden apps", "ocultar apps"),
            iconKey = SystemIconKey.APP_LOCK
        ),
        entry(
            context = context,
            id = "apps_uninstall_system",
            titleRes = R.string.sys_apps_uninstall_system_title,
            subRes = R.string.sys_apps_uninstall_system_sub,
            kwRes = R.string.sys_apps_uninstall_system_kw,
            tagRes = R.string.sys_tag_apps,
            primaryAction = Settings.ACTION_MANAGE_ALL_APPLICATIONS_SETTINGS,
            fallbackAction = Settings.ACTION_APPLICATION_SETTINGS,
            hyperOsComponents = listOf(
                "com.miui.securitycenter" to "com.miui.appmanager.AppManagerMainActivity"
            ),
            universalKeywords = listOf("uninstall system apps", "desinstalar aplicaciones del sistema", "bloatware", "remove system apps"),
            iconKey = SystemIconKey.APPS
        ),
        entry(
            context = context,
            id = "apps_special_access",
            titleRes = R.string.sys_apps_special_access_title,
            subRes = R.string.sys_apps_special_access_sub,
            kwRes = R.string.sys_apps_special_access_kw,
            tagRes = R.string.sys_tag_apps,
            primaryAction = ACTION_MANAGE_OVERLAY,
            fallbackAction = Settings.ACTION_USAGE_ACCESS_SETTINGS,
            universalKeywords = listOf("special app access", "acceso especial", "overlay", "unknown sources", "fuentes desconocidas", "pip"),
            iconKey = SystemIconKey.PERMISSIONS
        )
    )

    private fun buildConnectivityEntries(context: Context): List<SystemSettingEntry> = listOf(
        entry(
            context = context,
            id = "wifi",
            titleRes = R.string.sys_wifi_title,
            subRes = R.string.sys_wifi_sub,
            kwRes = R.string.sys_wifi_kw,
            tagRes = R.string.sys_tag_connectivity,
            primaryAction = Settings.ACTION_WIFI_SETTINGS,
            fallbackAction = Settings.ACTION_WIRELESS_SETTINGS,
            universalKeywords = listOf("wifi", "wi-fi", "wlan", "internet", "red", "wireless"),
            iconKey = SystemIconKey.WIFI
        ),
        entry(
            context = context,
            id = "wifi_additional",
            titleRes = R.string.sys_wifi_additional_title,
            subRes = R.string.sys_wifi_additional_sub,
            kwRes = R.string.sys_wifi_additional_kw,
            tagRes = R.string.sys_tag_connectivity,
            primaryAction = Settings.ACTION_WIFI_IP_SETTINGS,
            fallbackAction = Settings.ACTION_WIFI_SETTINGS,
            hyperOsComponents = listOf(
                "com.android.settings" to "com.android.settings.wifi.MiuiWifiSettings"
            ),
            universalKeywords = listOf("additional wifi", "ajustes adicionales wifi", "mac", "ip", "saved networks", "redes guardadas", "wps"),
            iconKey = SystemIconKey.WIFI
        ),
        entry(
            context = context,
            id = "wifi_assistant",
            titleRes = R.string.sys_wifi_assistant_title,
            subRes = R.string.sys_wifi_assistant_sub,
            kwRes = R.string.sys_wifi_assistant_kw,
            tagRes = R.string.sys_tag_connectivity,
            primaryAction = Settings.ACTION_WIFI_SETTINGS,
            fallbackAction = Settings.ACTION_WIRELESS_SETTINGS,
            hyperOsComponents = listOf(
                "com.android.settings" to "com.android.settings.wifi.WifiAssistantSettings",
                "com.android.settings" to "com.android.settings.wifi.linkturbo.WifiLinkTurboSettings"
            ),
            universalKeywords = listOf("wifi assistant", "asistente wifi", "dual wifi", "traffic mode", "modo trafico"),
            iconKey = SystemIconKey.WIFI
        ),
        entry(
            context = context,
            id = "bluetooth",
            titleRes = R.string.sys_bluetooth_title,
            subRes = R.string.sys_bluetooth_sub,
            kwRes = R.string.sys_bluetooth_kw,
            tagRes = R.string.sys_tag_connectivity,
            primaryAction = Settings.ACTION_BLUETOOTH_SETTINGS,
            fallbackAction = Settings.ACTION_WIRELESS_SETTINGS,
            universalKeywords = listOf("bluetooth", "bt", "auriculares", "headphones", "earbuds", "smartwatch"),
            iconKey = SystemIconKey.BLUETOOTH
        ),
        entry(
            context = context,
            id = "mobile_network",
            titleRes = R.string.sys_mobile_title,
            subRes = R.string.sys_mobile_sub,
            kwRes = R.string.sys_mobile_kw,
            tagRes = R.string.sys_tag_connectivity,
            primaryAction = Settings.ACTION_NETWORK_OPERATOR_SETTINGS,
            fallbackAction = Settings.ACTION_DATA_ROAMING_SETTINGS,
            hyperOsComponents = listOf(
                "com.android.phone" to "com.android.phone.settings.MiuiSimSettings"
            ),
            universalKeywords = listOf("mobile networks", "redes moviles", "sim", "5g", "4g", "lte", "apn", "roaming"),
            iconKey = SystemIconKey.CELLULAR
        ),
        entry(
            context = context,
            id = "dual_sim",
            titleRes = R.string.sys_dual_sim_title,
            subRes = R.string.sys_dual_sim_sub,
            kwRes = R.string.sys_dual_sim_kw,
            tagRes = R.string.sys_tag_connectivity,
            primaryAction = Settings.ACTION_DATA_ROAMING_SETTINGS,
            fallbackAction = Settings.ACTION_NETWORK_OPERATOR_SETTINGS,
            hyperOsComponents = listOf(
                "com.android.phone" to "com.android.phone.settings.MiuiSimSettings"
            ),
            universalKeywords = listOf("dual sim", "esim", "tarjetas sim", "sim cards", "volte", "vowifi"),
            iconKey = SystemIconKey.CELLULAR
        ),
        entry(
            context = context,
            id = "hotspot",
            titleRes = R.string.sys_hotspot_title,
            subRes = R.string.sys_hotspot_sub,
            kwRes = R.string.sys_hotspot_kw,
            tagRes = R.string.sys_tag_connectivity,
            primaryAction = Settings.ACTION_WIRELESS_SETTINGS,
            fallbackAction = Settings.ACTION_WIFI_SETTINGS,
            hyperOsComponents = listOf(
                "com.android.settings" to "com.android.settings.TetherSettings",
                "com.android.settings" to "com.android.settings.MiuiTetherSettings"
            ),
            universalKeywords = listOf("hotspot", "zona wifi", "punto de acceso", "tethering", "compartir internet", "usb tethering"),
            iconKey = SystemIconKey.HOTSPOT
        ),
        entry(
            context = context,
            id = "vpn",
            titleRes = R.string.sys_vpn_title,
            subRes = R.string.sys_vpn_sub,
            kwRes = R.string.sys_vpn_kw,
            tagRes = R.string.sys_tag_connectivity,
            primaryAction = ACTION_VPN,
            fallbackAction = Settings.ACTION_WIRELESS_SETTINGS,
            hyperOsComponents = listOf(
                "com.android.settings" to "com.android.settings.vpn2.VpnSettings"
            ),
            universalKeywords = listOf("vpn", "wireguard", "openvpn", "proxy", "tunel", "red privada"),
            iconKey = SystemIconKey.VPN
        ),
        entry(
            context = context,
            id = "private_dns",
            titleRes = R.string.sys_private_dns_title,
            subRes = R.string.sys_private_dns_sub,
            kwRes = R.string.sys_private_dns_kw,
            tagRes = R.string.sys_tag_connectivity,
            primaryAction = Settings.ACTION_WIRELESS_SETTINGS,
            fallbackAction = Settings.ACTION_WIFI_SETTINGS,
            hyperOsComponents = listOf(
                "com.android.settings" to "com.android.settings.SubSettings"
            ),
            universalKeywords = listOf("private dns", "dns privado", "dns", "adguard", "cloudflare", "1.1.1.1", "doh"),
            iconKey = SystemIconKey.DNS
        ),
        entry(
            context = context,
            id = "nfc",
            titleRes = R.string.sys_nfc_title,
            subRes = R.string.sys_nfc_sub,
            kwRes = R.string.sys_nfc_kw,
            tagRes = R.string.sys_tag_connectivity,
            primaryAction = Settings.ACTION_NFC_SETTINGS,
            fallbackAction = Settings.ACTION_WIRELESS_SETTINGS,
            universalKeywords = listOf("nfc", "tag", "etiquetas", "contactless"),
            iconKey = SystemIconKey.NFC
        ),
        entry(
            context = context,
            id = "nfc_payment",
            titleRes = R.string.sys_nfc_payment_title,
            subRes = R.string.sys_nfc_payment_sub,
            kwRes = R.string.sys_nfc_payment_kw,
            tagRes = R.string.sys_tag_connectivity,
            primaryAction = Settings.ACTION_NFC_PAYMENT_SETTINGS,
            fallbackAction = Settings.ACTION_NFC_SETTINGS,
            universalKeywords = listOf("contactless payments", "pagos sin contacto", "google wallet", "tap and pay", "nfc pay"),
            iconKey = SystemIconKey.NFC
        ),
        entry(
            context = context,
            id = "cast",
            titleRes = R.string.sys_cast_title,
            subRes = R.string.sys_cast_sub,
            kwRes = R.string.sys_cast_kw,
            tagRes = R.string.sys_tag_connectivity,
            primaryAction = Settings.ACTION_CAST_SETTINGS,
            fallbackAction = Settings.ACTION_WIRELESS_SETTINGS,
            hyperOsComponents = listOf(
                "com.android.settings" to "com.android.settings.wfd.WifiDisplaySettings"
            ),
            universalKeywords = listOf("cast", "emitir", "proyeccion inalambrica", "miracast", "tv", "interconnectivity", "mirror"),
            iconKey = SystemIconKey.CAST
        ),
        entry(
            context = context,
            id = "android_auto",
            titleRes = R.string.sys_android_auto_title,
            subRes = R.string.sys_android_auto_sub,
            kwRes = R.string.sys_android_auto_kw,
            tagRes = R.string.sys_tag_connectivity,
            primaryAction = Settings.ACTION_WIRELESS_SETTINGS,
            fallbackAction = Settings.ACTION_SETTINGS,
            hyperOsComponents = listOf(
                "com.google.android.projection.gearhead" to "com.google.android.apps.auto.components.settings.ui.CarSettingsActivity"
            ),
            universalKeywords = listOf("android auto", "car", "coche", "auto", "vehiculo"),
            iconKey = SystemIconKey.ANDROID_AUTO
        ),
        entry(
            context = context,
            id = "printing",
            titleRes = R.string.sys_printing_title,
            subRes = R.string.sys_printing_sub,
            kwRes = R.string.sys_printing_kw,
            tagRes = R.string.sys_tag_connectivity,
            primaryAction = Settings.ACTION_PRINT_SETTINGS,
            fallbackAction = Settings.ACTION_WIRELESS_SETTINGS,
            universalKeywords = listOf("print", "printing", "imprimir", "impresora", "printer"),
            iconKey = SystemIconKey.PRINT
        ),
        entry(
            context = context,
            id = "data_usage",
            titleRes = R.string.sys_data_usage_title,
            subRes = R.string.sys_data_usage_sub,
            kwRes = R.string.sys_data_usage_kw,
            tagRes = R.string.sys_tag_connectivity,
            primaryAction = ACTION_DATA_USAGE,
            fallbackAction = Settings.ACTION_WIRELESS_SETTINGS,
            hyperOsComponents = listOf(
                "com.miui.securitycenter" to "com.miui.networkassistant.ui.NetworkAssistantActivity"
            ),
            universalKeywords = listOf("data usage", "uso de datos", "consumo datos", "megabytes", "gb", "traffic"),
            iconKey = SystemIconKey.DATA_USAGE
        ),
        entry(
            context = context,
            id = "airplane_mode",
            titleRes = R.string.sys_airplane_mode_title,
            subRes = R.string.sys_airplane_mode_sub,
            kwRes = R.string.sys_airplane_mode_kw,
            tagRes = R.string.sys_tag_connectivity,
            primaryAction = Settings.ACTION_AIRPLANE_MODE_SETTINGS,
            fallbackAction = Settings.ACTION_WIRELESS_SETTINGS,
            universalKeywords = listOf("airplane mode", "modo avion", "flight mode", "vuelo"),
            iconKey = SystemIconKey.AIRPLANE
        )
    )

    private fun buildDisplayEntries(context: Context): List<SystemSettingEntry> = listOf(
        entry(
            context = context,
            id = "display",
            titleRes = R.string.sys_display_title,
            subRes = R.string.sys_display_sub,
            kwRes = R.string.sys_display_kw,
            tagRes = R.string.sys_tag_display,
            primaryAction = Settings.ACTION_DISPLAY_SETTINGS,
            fallbackAction = Settings.ACTION_SETTINGS,
            universalKeywords = listOf("display", "pantalla", "screen", "brillo", "brightness"),
            iconKey = SystemIconKey.DISPLAY
        ),
        entry(
            context = context,
            id = "auto_brightness",
            titleRes = R.string.sys_auto_brightness_title,
            subRes = R.string.sys_auto_brightness_sub,
            kwRes = R.string.sys_auto_brightness_kw,
            tagRes = R.string.sys_tag_display,
            primaryAction = Settings.ACTION_DISPLAY_SETTINGS,
            fallbackAction = Settings.ACTION_SETTINGS,
            hyperOsComponents = listOf(
                "com.android.settings" to "com.android.settings.display.BrightnessActivity"
            ),
            universalKeywords = listOf("auto brightness", "brillo automatico", "sunlight mode", "modo luz solar", "adaptive brightness"),
            iconKey = SystemIconKey.DISPLAY
        ),
        entry(
            context = context,
            id = "dark_mode",
            titleRes = R.string.sys_dark_mode_title,
            subRes = R.string.sys_dark_mode_sub,
            kwRes = R.string.sys_dark_mode_kw,
            tagRes = R.string.sys_tag_display,
            primaryAction = Settings.ACTION_DISPLAY_SETTINGS,
            fallbackAction = ACTION_NIGHT_DISPLAY,
            hyperOsComponents = listOf(
                "com.android.settings" to "com.android.settings.display.DarkModeActivity"
            ),
            universalKeywords = listOf("dark mode", "modo oscuro", "tema oscuro", "night mode", "amoled"),
            iconKey = SystemIconKey.DARK_MODE
        ),
        entry(
            context = context,
            id = "dark_mode_schedule",
            titleRes = R.string.sys_dark_mode_schedule_title,
            subRes = R.string.sys_dark_mode_schedule_sub,
            kwRes = R.string.sys_dark_mode_schedule_kw,
            tagRes = R.string.sys_tag_display,
            primaryAction = Settings.ACTION_DISPLAY_SETTINGS,
            fallbackAction = ACTION_NIGHT_DISPLAY,
            hyperOsComponents = listOf(
                "com.android.settings" to "com.android.settings.display.DarkModeActivity"
            ),
            universalKeywords = listOf("schedule dark mode", "programar modo oscuro", "sunset sunrise", "horario oscuro"),
            iconKey = SystemIconKey.DARK_MODE
        ),
        entry(
            context = context,
            id = "refresh_rate",
            titleRes = R.string.sys_refresh_rate_title,
            subRes = R.string.sys_refresh_rate_sub,
            kwRes = R.string.sys_refresh_rate_kw,
            tagRes = R.string.sys_tag_display,
            primaryAction = Settings.ACTION_DISPLAY_SETTINGS,
            fallbackAction = Settings.ACTION_SETTINGS,
            hyperOsComponents = listOf(
                "com.android.settings" to "com.android.settings.display.ScreenFpsPreferenceActivity"
            ),
            universalKeywords = listOf("refresh rate", "tasa de refresco", "120hz", "90hz", "60hz", "144hz", "hz", "fps"),
            iconKey = SystemIconKey.REFRESH_RATE
        ),
        entry(
            context = context,
            id = "color_scheme",
            titleRes = R.string.sys_color_scheme_title,
            subRes = R.string.sys_color_scheme_sub,
            kwRes = R.string.sys_color_scheme_kw,
            tagRes = R.string.sys_tag_display,
            primaryAction = Settings.ACTION_DISPLAY_SETTINGS,
            fallbackAction = Settings.ACTION_SETTINGS,
            hyperOsComponents = listOf(
                "com.android.settings" to "com.android.settings.display.ScreenEffect"
            ),
            universalKeywords = listOf("color scheme", "esquema de colores", "temperatura de color", "vivid", "saturated", "p3", "srgb"),
            iconKey = SystemIconKey.COLOR_SCHEME
        ),
        entry(
            context = context,
            id = "reading_mode",
            titleRes = R.string.sys_reading_mode_title,
            subRes = R.string.sys_reading_mode_sub,
            kwRes = R.string.sys_reading_mode_kw,
            tagRes = R.string.sys_tag_display,
            primaryAction = ACTION_NIGHT_DISPLAY,
            fallbackAction = Settings.ACTION_DISPLAY_SETTINGS,
            hyperOsComponents = listOf(
                "com.android.settings" to "com.android.settings.display.PaperModeActivity"
            ),
            universalKeywords = listOf("reading mode", "modo lectura", "blue light", "luz azul", "eye care", "paper"),
            iconKey = SystemIconKey.READING_MODE
        ),
        entry(
            context = context,
            id = "aod",
            titleRes = R.string.sys_aod_title,
            subRes = R.string.sys_aod_sub,
            kwRes = R.string.sys_aod_kw,
            tagRes = R.string.sys_tag_display,
            primaryAction = Settings.ACTION_DISPLAY_SETTINGS,
            fallbackAction = Settings.ACTION_SETTINGS,
            hyperOsComponents = listOf(
                "com.miui.aod" to "com.miui.aod.settings.AodStyleActivity",
                "com.miui.aod" to "com.miui.aod.settings.AodSettingActivity"
            ),
            universalKeywords = listOf("aod", "always on display", "pantalla siempre activa", "reloj pantalla apagada", "ambient"),
            iconKey = SystemIconKey.AOD
        ),
        entry(
            context = context,
            id = "aod_notif_effect",
            titleRes = R.string.sys_aod_notif_effect_title,
            subRes = R.string.sys_aod_notif_effect_sub,
            kwRes = R.string.sys_aod_notif_effect_kw,
            tagRes = R.string.sys_tag_display,
            primaryAction = Settings.ACTION_DISPLAY_SETTINGS,
            fallbackAction = ACTION_ALL_APPS_NOTIFICATION,
            hyperOsComponents = listOf(
                "com.miui.aod" to "com.miui.aod.settings.AodNotificationEffectActivity"
            ),
            universalKeywords = listOf("notification effect", "efectos de notificacion", "edge lighting", "borde iluminado", "pulse"),
            iconKey = SystemIconKey.AOD
        ),
        entry(
            context = context,
            id = "text_size",
            titleRes = R.string.sys_text_size_title,
            subRes = R.string.sys_text_size_sub,
            kwRes = R.string.sys_text_size_kw,
            tagRes = R.string.sys_tag_display,
            primaryAction = Settings.ACTION_DISPLAY_SETTINGS,
            fallbackAction = Settings.ACTION_ACCESSIBILITY_SETTINGS,
            hyperOsComponents = listOf(
                "com.android.settings" to "com.android.settings.display.PageLayoutActivity"
            ),
            universalKeywords = listOf("text size", "font size", "tamano de texto", "fuente", "letra", "tipografia"),
            iconKey = SystemIconKey.TEXT_SIZE
        ),
        entry(
            context = context,
            id = "auto_rotate",
            titleRes = R.string.sys_auto_rotate_title,
            subRes = R.string.sys_auto_rotate_sub,
            kwRes = R.string.sys_auto_rotate_kw,
            tagRes = R.string.sys_tag_display,
            primaryAction = Settings.ACTION_DISPLAY_SETTINGS,
            fallbackAction = Settings.ACTION_SETTINGS,
            universalKeywords = listOf("auto rotate", "rotacion automatica", "girar pantalla", "orientation", "landscape"),
            iconKey = SystemIconKey.ROTATE
        )
    )

    private fun buildSoundEntries(context: Context): List<SystemSettingEntry> = listOf(
        entry(
            context = context,
            id = "sound",
            titleRes = R.string.sys_sound_title,
            subRes = R.string.sys_sound_sub,
            kwRes = R.string.sys_sound_kw,
            tagRes = R.string.sys_tag_audio,
            primaryAction = Settings.ACTION_SOUND_SETTINGS,
            fallbackAction = Settings.ACTION_SETTINGS,
            universalKeywords = listOf("sound", "sonido", "vibracion", "vibration", "audio"),
            iconKey = SystemIconKey.SOUND
        ),
        entry(
            context = context,
            id = "volume",
            titleRes = R.string.sys_volume_title,
            subRes = R.string.sys_volume_sub,
            kwRes = R.string.sys_volume_kw,
            tagRes = R.string.sys_tag_audio,
            primaryAction = Settings.ACTION_SOUND_SETTINGS,
            fallbackAction = Settings.ACTION_SETTINGS,
            universalKeywords = listOf("volume", "volumen", "media", "multimedia", "alarm", "alarma", "ring"),
            iconKey = SystemIconKey.SOUND
        ),
        entry(
            context = context,
            id = "dnd_silent",
            titleRes = R.string.sys_dnd_silent_title,
            subRes = R.string.sys_dnd_silent_sub,
            kwRes = R.string.sys_dnd_silent_kw,
            tagRes = R.string.sys_tag_audio,
            primaryAction = ACTION_ZEN_MODE_PRIORITY,
            fallbackAction = Settings.ACTION_SOUND_SETTINGS,
            hyperOsComponents = listOf(
                "com.android.settings" to "com.android.settings.dndmode.DoNotDisturbModeActivity"
            ),
            universalKeywords = listOf("dnd", "do not disturb", "no molestar", "silencio", "silent mode", "mute"),
            iconKey = SystemIconKey.DND
        ),
        entry(
            context = context,
            id = "sound_effects",
            titleRes = R.string.sys_sound_effects_title,
            subRes = R.string.sys_sound_effects_sub,
            kwRes = R.string.sys_sound_effects_kw,
            tagRes = R.string.sys_tag_audio,
            primaryAction = Settings.ACTION_SOUND_SETTINGS,
            fallbackAction = Settings.ACTION_SETTINGS,
            hyperOsComponents = listOf(
                "com.miui.misound" to "com.miui.misound.HeadsetSettingsActivity"
            ),
            universalKeywords = listOf("dolby atmos", "equalizer", "ecualizador", "sound effects", "efectos de sonido", "xiaomi sound", "eq"),
            iconKey = SystemIconKey.SOUND
        ),
        entry(
            context = context,
            id = "haptics",
            titleRes = R.string.sys_haptics_title,
            subRes = R.string.sys_haptics_sub,
            kwRes = R.string.sys_haptics_kw,
            tagRes = R.string.sys_tag_audio,
            primaryAction = Settings.ACTION_SOUND_SETTINGS,
            fallbackAction = Settings.ACTION_SETTINGS,
            hyperOsComponents = listOf(
                "com.android.settings" to "com.android.settings.haptic.HapticDetailActivity"
            ),
            universalKeywords = listOf("haptics", "haptic feedback", "respuesta haptica", "vibracion al tocar", "touch vibration"),
            iconKey = SystemIconKey.HAPTICS
        ),
        entry(
            context = context,
            id = "ringtones",
            titleRes = R.string.sys_ringtones_title,
            subRes = R.string.sys_ringtones_sub,
            kwRes = R.string.sys_ringtones_kw,
            tagRes = R.string.sys_tag_audio,
            primaryAction = Settings.ACTION_SOUND_SETTINGS,
            fallbackAction = Settings.ACTION_SETTINGS,
            universalKeywords = listOf("ringtone", "tonos de llamada", "notification tone", "melodia", "timbre"),
            iconKey = SystemIconKey.RINGTONE
        ),
        entry(
            context = context,
            id = "sound_assistant",
            titleRes = R.string.sys_sound_assistant_title,
            subRes = R.string.sys_sound_assistant_sub,
            kwRes = R.string.sys_sound_assistant_kw,
            tagRes = R.string.sys_tag_audio,
            primaryAction = Settings.ACTION_SOUND_SETTINGS,
            fallbackAction = Settings.ACTION_SETTINGS,
            universalKeywords = listOf("sound assistant", "asistente de sonido", "multi audio", "volumen por app"),
            iconKey = SystemIconKey.SOUND
        )
    )

    private fun buildNotificationsEntries(context: Context): List<SystemSettingEntry> = listOf(
        entry(
            context = context,
            id = "notifications",
            titleRes = R.string.sys_notifications_title,
            subRes = R.string.sys_notifications_sub,
            kwRes = R.string.sys_notifications_kw,
            tagRes = R.string.sys_tag_notifications,
            primaryAction = ACTION_ALL_APPS_NOTIFICATION,
            fallbackAction = Settings.ACTION_SETTINGS,
            hyperOsComponents = listOf(
                "com.miui.notification" to "com.miui.notification.management.activity.NotificationManageActivity"
            ),
            universalKeywords = listOf("notifications", "notificaciones", "control center", "centro de control", "badges"),
            iconKey = SystemIconKey.NOTIFICATIONS
        ),
        entry(
            context = context,
            id = "app_notifications",
            titleRes = R.string.sys_app_notifications_title,
            subRes = R.string.sys_app_notifications_sub,
            kwRes = R.string.sys_app_notifications_kw,
            tagRes = R.string.sys_tag_notifications,
            primaryAction = ACTION_ALL_APPS_NOTIFICATION,
            fallbackAction = Settings.ACTION_APPLICATION_SETTINGS,
            universalKeywords = listOf("app notifications", "notificaciones de aplicaciones", "mute app", "silenciar app", "alertas"),
            iconKey = SystemIconKey.NOTIFICATIONS
        ),
        entry(
            context = context,
            id = "control_center_style",
            titleRes = R.string.sys_control_center_style_title,
            subRes = R.string.sys_control_center_style_sub,
            kwRes = R.string.sys_control_center_style_kw,
            tagRes = R.string.sys_tag_notifications,
            primaryAction = ACTION_ALL_APPS_NOTIFICATION,
            fallbackAction = Settings.ACTION_DISPLAY_SETTINGS,
            hyperOsComponents = listOf(
                "com.android.settings" to "com.android.settings.controlcenter.ControlCenterSettings"
            ),
            universalKeywords = listOf("control center style", "estilo del centro de control", "quick settings", "smart home", "tiles"),
            iconKey = SystemIconKey.STATUS_BAR
        ),
        entry(
            context = context,
            id = "lock_screen_notif",
            titleRes = R.string.sys_lock_screen_notif_title,
            subRes = R.string.sys_lock_screen_notif_sub,
            kwRes = R.string.sys_lock_screen_notif_kw,
            tagRes = R.string.sys_tag_notifications,
            primaryAction = ACTION_ALL_APPS_NOTIFICATION,
            fallbackAction = Settings.ACTION_SECURITY_SETTINGS,
            universalKeywords = listOf("lock screen notifications", "notificaciones pantalla de bloqueo", "ocultar contenido", "sensitive"),
            iconKey = SystemIconKey.LOCK_SCREEN
        ),
        entry(
            context = context,
            id = "status_bar",
            titleRes = R.string.sys_status_bar_title,
            subRes = R.string.sys_status_bar_sub,
            kwRes = R.string.sys_status_bar_kw,
            tagRes = R.string.sys_tag_notifications,
            primaryAction = ACTION_ALL_APPS_NOTIFICATION,
            fallbackAction = Settings.ACTION_DISPLAY_SETTINGS,
            hyperOsComponents = listOf(
                "com.android.settings" to "com.android.settings.StatusBarSettings"
            ),
            universalKeywords = listOf("status bar", "barra de estado", "notch", "velocidad de red", "network speed", "porcentaje bateria", "battery percentage"),
            iconKey = SystemIconKey.STATUS_BAR
        ),
        entry(
            context = context,
            id = "notif_history",
            titleRes = R.string.sys_notif_history_title,
            subRes = R.string.sys_notif_history_sub,
            kwRes = R.string.sys_notif_history_kw,
            tagRes = R.string.sys_tag_notifications,
            primaryAction = ACTION_NOTIFICATION_HISTORY,
            fallbackAction = ACTION_NOTIFICATION_LISTENER,
            universalKeywords = listOf("notification history", "historial de notificaciones", "notificaciones borradas", "log"),
            iconKey = SystemIconKey.NOTIFICATIONS
        )
    )
}
