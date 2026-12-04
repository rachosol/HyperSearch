package com.example.data

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.provider.Settings
import android.widget.Toast
import com.example.R
import com.example.model.FileEntry
import com.example.model.SystemSettingEntry

object ActionLauncher {

    fun launchApp(context: Context, packageName: String) {
        val intent = context.packageManager.getLaunchIntentForPackage(packageName)
        if (intent != null) {
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            safeStartActivity(context, intent)
        } else {
            openAppInfo(context, packageName)
        }
    }

    fun openAppInfo(context: Context, packageName: String) {
        val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
            data = Uri.fromParts("package", packageName, null)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        safeStartActivity(context, intent)
    }

    fun dialNumber(context: Context, phoneNumber: String) {
        val intent = Intent(Intent.ACTION_DIAL).apply {
            data = Uri.parse("tel:${Uri.encode(phoneNumber)}")
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        safeStartActivity(context, intent)
    }

    fun sendSms(context: Context, phoneNumber: String) {
        val intent = Intent(Intent.ACTION_SENDTO).apply {
            data = Uri.parse("smsto:${Uri.encode(phoneNumber)}")
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        safeStartActivity(context, intent)
    }

    fun viewContact(context: Context, lookupUri: Uri?) {
        if (lookupUri == null) return
        val intent = Intent(Intent.ACTION_VIEW, lookupUri).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        safeStartActivity(context, intent)
    }

    fun openFile(context: Context, file: FileEntry) {
        val intent = Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(file.uri, file.mimeType.ifBlank { "*/*" })
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        try {
            context.startActivity(intent)
        } catch (_: Exception) {
            try {
                val chooser = Intent.createChooser(
                    intent,
                    context.getString(R.string.chooser_open_file)
                ).apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                context.startActivity(chooser)
            } catch (_: Exception) {
                Toast.makeText(
                    context,
                    context.getString(R.string.toast_no_app_for_file, file.name),
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }

    /**
     * Launches a HyperOS/MIUI or standard Android system setting with strict anti-crash fallbacks:
     * 1. HyperOS/MIUI explicit ComponentName routes (verified resolvable & exported before launch)
     * 2. HyperOS/MIUI custom Intent actions
     * 3. Standard Android Settings.ACTION_* primary action
     * 4. Secondary fallback Settings.ACTION_*
     * 5. Ultimate fallback to Settings.ACTION_SETTINGS
     */
    fun openSystemSetting(context: Context, entry: SystemSettingEntry) {
        // 1. Try HyperOS / MIUI specific deep Activity components in priority order
        for ((pkg, cls) in entry.hyperOsComponents) {
            if (pkg.isBlank() || cls.isBlank()) continue
            val compIntent = Intent().apply {
                component = ComponentName(pkg, cls)
                entry.extras.forEach { (k, v) -> putExtra(k, v) }
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            if (isResolvableAndExported(context, compIntent) && tryStart(context, compIntent)) {
                return
            }
        }

        // 2. Try HyperOS / MIUI custom Intent actions
        for (hyperAction in entry.hyperOsActions) {
            if (hyperAction.isBlank()) continue
            val actionIntent = Intent(hyperAction).apply {
                entry.extras.forEach { (k, v) -> putExtra(k, v) }
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            if (isResolvableAndExported(context, actionIntent) && tryStart(context, actionIntent)) {
                return
            }
        }

        // 3. Try primary standard Android Settings action
        val primaryIntent = Intent(entry.primaryAction).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        if (isResolvable(context, primaryIntent) && tryStart(context, primaryIntent)) {
            return
        }

        // 4. Try secondary fallback action
        if (!entry.fallbackAction.isNullOrBlank()) {
            val fallbackIntent = Intent(entry.fallbackAction).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            if (isResolvable(context, fallbackIntent) && tryStart(context, fallbackIntent)) {
                return
            }
        }

        // 5. Ultimate fallback: main Settings screen (never throws ActivityNotFoundException)
        val settingsIntent = Intent(Settings.ACTION_SETTINGS).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        safeStartActivity(context, settingsIntent)
    }

    fun openAppSettings(context: Context) {
        openAppInfo(context, context.packageName)
    }

    private fun isResolvable(context: Context, intent: Intent): Boolean {
        return runCatching {
            context.packageManager.resolveActivity(intent, PackageManager.MATCH_DEFAULT_ONLY) != null
        }.getOrDefault(false)
    }

    private fun isResolvableAndExported(context: Context, intent: Intent): Boolean {
        return runCatching {
            val resolveInfo = context.packageManager.resolveActivity(
                intent,
                PackageManager.MATCH_DEFAULT_ONLY
            ) ?: return false
            val activityInfo = resolveInfo.activityInfo ?: return false
            activityInfo.exported && activityInfo.permission == null
        }.getOrDefault(false)
    }

    private fun tryStart(context: Context, intent: Intent): Boolean {
        return try {
            context.startActivity(intent)
            true
        } catch (_: Throwable) {
            false
        }
    }

    private fun safeStartActivity(context: Context, intent: Intent) {
        try {
            context.startActivity(intent)
        } catch (_: Throwable) {
            Toast.makeText(
                context,
                context.getString(R.string.toast_cannot_open_option),
                Toast.LENGTH_SHORT
            ).show()
        }
    }
}
