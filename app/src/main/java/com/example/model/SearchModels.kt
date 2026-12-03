package com.example.model

import android.net.Uri
import androidx.annotation.StringRes
import com.example.R

enum class SearchCategory(@StringRes val labelRes: Int) {
    ALL(R.string.cat_all),
    APPS(R.string.cat_apps),
    CONTACTS(R.string.cat_contacts),
    FILES(R.string.cat_files),
    SYSTEM(R.string.cat_system)
}

data class AppEntry(
    val label: String,
    val packageName: String
)

data class ContactEntry(
    val id: Long,
    val displayName: String,
    val phoneNumber: String?,
    val lookupUri: Uri?,
    val photoUri: Uri?
)

data class FileEntry(
    val documentId: String,
    val name: String,
    val uri: Uri,
    val mimeType: String,
    val sizeBytes: Long,
    val lastModifiedMillis: Long,
    val folderName: String
) {
    val isImage: Boolean get() = mimeType.startsWith("image/")
    val isVideo: Boolean get() = mimeType.startsWith("video/")
    val isAudio: Boolean get() = mimeType.startsWith("audio/")
    val isPdf: Boolean get() = mimeType == "application/pdf"
    val extensionLabel: String
        get() {
            val dot = name.lastIndexOf('.')
            return if (dot in 1 until name.length - 1) {
                name.substring(dot + 1).uppercase().take(5)
            } else {
                when {
                    isImage -> "IMG"
                    isVideo -> "VID"
                    isAudio -> "AUD"
                    isPdf -> "PDF"
                    else -> "FILE"
                }
            }
        }
}

enum class SystemIconKey {
    WIFI, BLUETOOTH, CELLULAR, HOTSPOT, DISPLAY, BRIGHTNESS,
    SOUND, BATTERY, STORAGE, APPS, NOTIFICATIONS, SECURITY,
    BIOMETRIC, LOCATION, LANGUAGE, DATE, ACCESSIBILITY,
    DEVELOPER, ABOUT, NFC, CAST, UPDATE, PRIVACY, ACCOUNTS
}

data class SystemSettingEntry(
    val id: String,
    val title: String,
    val subtitle: String,
    val keywords: List<String>,
    val categoryTag: String,
    val primaryAction: String,
    val fallbackAction: String? = null,
    val componentPackage: String? = null,
    val componentClass: String? = null,
    val iconKey: SystemIconKey,
    val isHyperOsFeatured: Boolean = false
)

data class CalcResult(
    val expression: String,
    val formattedResult: String
)

data class IndexedFolder(
    val uriString: String,
    val displayName: String,
    val fileCount: Int
)

data class ScoredResult<T>(
    val item: T,
    val score: Int
)
