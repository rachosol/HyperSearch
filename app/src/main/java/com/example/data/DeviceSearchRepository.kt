package com.example.data

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.provider.ContactsContract
import android.provider.DocumentsContract
import android.provider.OpenableColumns
import android.provider.Settings
import androidx.core.content.ContextCompat
import com.example.R
import com.example.data.local.FolderCountTuple
import com.example.data.local.IndexedAppEntity
import com.example.data.local.IndexedContactEntity
import com.example.data.local.IndexedFileEntity
import com.example.data.local.SearchIndexDatabase
import com.example.model.ContactEntry
import com.example.model.FileEntry
import com.example.model.ScoredResult
import com.example.model.SystemIconKey
import com.example.model.SystemSettingEntry
import com.example.util.SearchMatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext

class DeviceSearchRepository(private val context: Context) {

    companion object {
        const val MANUAL_FILES_TREE_URI = "manual://picked_files"
    }

    private val dao = SearchIndexDatabase.getInstance(context).searchIndexDao()

    fun observeApps(): Flow<List<IndexedAppEntity>> = dao.observeAllApps()

    fun observeContactCount(): Flow<Int> = dao.observeContactCount()

    fun observeFileCount(): Flow<Int> = dao.observeFileCount()

    fun observeFolderCounts(): Flow<List<FolderCountTuple>> = dao.observeFolderCounts()

    fun hasContactsPermission(): Boolean {
        return ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.READ_CONTACTS
        ) == PackageManager.PERMISSION_GRANTED
    }

    suspend fun syncInstalledAppsToDb(): Int = withContext(Dispatchers.IO) {
        val pm = context.packageManager
        val mainIntent = Intent(Intent.ACTION_MAIN, null).apply {
            addCategory(Intent.CATEGORY_LAUNCHER)
        }
        val resolveInfos = pm.queryIntentActivities(mainIntent, 0)
        val selfPkg = context.packageName
        val seenPackages = HashSet<String>()
        val entities = ArrayList<IndexedAppEntity>(resolveInfos.size)

        for (info in resolveInfos) {
            val pkg = info.activityInfo?.packageName ?: continue
            if (pkg == selfPkg || !seenPackages.add(pkg)) continue
            val label = info.loadLabel(pm)?.toString()?.trim().orEmpty()
            if (label.isEmpty()) continue
            entities.add(
                IndexedAppEntity(
                    packageName = pkg,
                    label = label,
                    normalizedLabel = SearchMatcher.normalize(label),
                    initials = SearchMatcher.extractInitials(label)
                )
            )
        }
        entities.sortBy { it.normalizedLabel }
        dao.replaceAllApps(entities)
        entities.size
    }

    suspend fun syncContactsToDb(): Int = withContext(Dispatchers.IO) {
        if (!hasContactsPermission()) {
            dao.clearContacts()
            return@withContext 0
        }

        val resolver = context.contentResolver
        val phoneMap = LinkedHashMap<Long, String>()

        val phoneProjection = arrayOf(
            ContactsContract.CommonDataKinds.Phone.CONTACT_ID,
            ContactsContract.CommonDataKinds.Phone.NUMBER
        )
        resolver.query(
            ContactsContract.CommonDataKinds.Phone.CONTENT_URI,
            phoneProjection,
            null,
            null,
            null
        )?.use { cursor ->
            val idIdx = cursor.getColumnIndex(ContactsContract.CommonDataKinds.Phone.CONTACT_ID)
            val numIdx = cursor.getColumnIndex(ContactsContract.CommonDataKinds.Phone.NUMBER)
            while (cursor.moveToNext()) {
                if (idIdx >= 0 && numIdx >= 0) {
                    val contactId = cursor.getLong(idIdx)
                    val number = cursor.getString(numIdx)?.trim()
                    if (!number.isNullOrEmpty() && !phoneMap.containsKey(contactId)) {
                        phoneMap[contactId] = number
                    }
                }
            }
        }

        val entities = mutableListOf<IndexedContactEntity>()
        val contactProjection = arrayOf(
            ContactsContract.Contacts._ID,
            ContactsContract.Contacts.DISPLAY_NAME_PRIMARY,
            ContactsContract.Contacts.LOOKUP_KEY,
            ContactsContract.Contacts.PHOTO_THUMBNAIL_URI
        )
        resolver.query(
            ContactsContract.Contacts.CONTENT_URI,
            contactProjection,
            null,
            null,
            "${ContactsContract.Contacts.DISPLAY_NAME_PRIMARY} ASC"
        )?.use { cursor ->
            val idIdx = cursor.getColumnIndex(ContactsContract.Contacts._ID)
            val nameIdx = cursor.getColumnIndex(ContactsContract.Contacts.DISPLAY_NAME_PRIMARY)
            val lookupIdx = cursor.getColumnIndex(ContactsContract.Contacts.LOOKUP_KEY)
            val photoIdx = cursor.getColumnIndex(ContactsContract.Contacts.PHOTO_THUMBNAIL_URI)

            while (cursor.moveToNext()) {
                val id = if (idIdx >= 0) cursor.getLong(idIdx) else continue
                val name = if (nameIdx >= 0) cursor.getString(nameIdx)?.trim() else null
                if (name.isNullOrEmpty()) continue
                val lookupKey = if (lookupIdx >= 0) cursor.getString(lookupIdx) else null
                val lookupUriStr = if (!lookupKey.isNullOrEmpty()) {
                    ContactsContract.Contacts.getLookupUri(id, lookupKey).toString()
                } else null
                val photoStr = if (photoIdx >= 0) cursor.getString(photoIdx) else null

                entities.add(
                    IndexedContactEntity(
                        id = id,
                        displayName = name,
                        normalizedName = SearchMatcher.normalize(name),
                        phoneNumber = phoneMap[id].orEmpty(),
                        lookupUriString = lookupUriStr,
                        photoUriString = photoStr
                    )
                )
            }
        }

        dao.replaceAllContacts(entities)
        entities.size
    }

    suspend fun syncSafFolderToDb(treeUri: Uri, maxFiles: Int = 600): Int =
        withContext(Dispatchers.IO) {
            val resolver = context.contentResolver
            val rootDocId = DocumentsContract.getTreeDocumentId(treeUri)
            val folderName = resolveTreeDisplayName(treeUri, rootDocId)
            val treeUriStr = treeUri.toString()
            val collected = mutableListOf<IndexedFileEntity>()
            val queue = ArrayDeque<Pair<String, Int>>()
            queue.add(rootDocId to 0)

            val projection = arrayOf(
                DocumentsContract.Document.COLUMN_DOCUMENT_ID,
                DocumentsContract.Document.COLUMN_DISPLAY_NAME,
                DocumentsContract.Document.COLUMN_MIME_TYPE,
                DocumentsContract.Document.COLUMN_SIZE,
                DocumentsContract.Document.COLUMN_LAST_MODIFIED
            )

            while (queue.isNotEmpty() && collected.size < maxFiles) {
                val (currentDocId, depth) = queue.removeFirst()
                val childrenUri = DocumentsContract.buildChildDocumentsUriUsingTree(treeUri, currentDocId)
                try {
                    resolver.query(childrenUri, projection, null, null, null)?.use { cursor ->
                        val idIdx = cursor.getColumnIndex(DocumentsContract.Document.COLUMN_DOCUMENT_ID)
                        val nameIdx = cursor.getColumnIndex(DocumentsContract.Document.COLUMN_DISPLAY_NAME)
                        val mimeIdx = cursor.getColumnIndex(DocumentsContract.Document.COLUMN_MIME_TYPE)
                        val sizeIdx = cursor.getColumnIndex(DocumentsContract.Document.COLUMN_SIZE)
                        val modIdx = cursor.getColumnIndex(DocumentsContract.Document.COLUMN_LAST_MODIFIED)

                        while (cursor.moveToNext() && collected.size < maxFiles) {
                            val docId = if (idIdx >= 0) cursor.getString(idIdx) else continue
                            val name = if (nameIdx >= 0) cursor.getString(nameIdx) else continue
                            if (name.startsWith(".")) continue
                            val mime = if (mimeIdx >= 0) cursor.getString(mimeIdx) ?: "*/*" else "*/*"
                            if (mime == DocumentsContract.Document.MIME_TYPE_DIR) {
                                if (depth < 3) {
                                    queue.add(docId to (depth + 1))
                                }
                            } else {
                                val size = if (sizeIdx >= 0 && !cursor.isNull(sizeIdx)) cursor.getLong(sizeIdx) else 0L
                                val modified = if (modIdx >= 0 && !cursor.isNull(modIdx)) cursor.getLong(modIdx) else 0L
                                val docUri = DocumentsContract.buildDocumentUriUsingTree(treeUri, docId)
                                val ext = computeExtensionLabel(name, mime)
                                collected.add(
                                    IndexedFileEntity(
                                        uriString = docUri.toString(),
                                        documentId = docId,
                                        treeUri = treeUriStr,
                                        treeDisplayName = folderName,
                                        name = name,
                                        normalizedName = SearchMatcher.normalize(name),
                                        extensionLabel = ext,
                                        mimeType = mime,
                                        sizeBytes = size,
                                        lastModifiedMillis = modified,
                                        folderName = folderName
                                    )
                                )
                            }
                        }
                    }
                } catch (_: SecurityException) {
                    // Folder permission may have been revoked
                } catch (_: Exception) {
                    // Skip unreadable subfolder
                }
            }

            dao.replaceFilesForTree(treeUriStr, collected)
            collected.size
        }

    suspend fun removeSafFolderFromDb(treeUriString: String) = withContext(Dispatchers.IO) {
        dao.deleteFilesForTree(treeUriString)
    }

    suspend fun indexPickedFilesToDb(uris: List<Uri>): Int = withContext(Dispatchers.IO) {
        if (uris.isEmpty()) return@withContext 0
        val resolver = context.contentResolver
        val now = System.currentTimeMillis()
        val entities = mutableListOf<IndexedFileEntity>()

        for (uri in uris) {
            runCatching {
                resolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            var displayName: String? = null
            var sizeBytes = 0L
            runCatching {
                resolver.query(
                    uri,
                    arrayOf(OpenableColumns.DISPLAY_NAME, OpenableColumns.SIZE),
                    null,
                    null,
                    null
                )?.use { cursor ->
                    if (cursor.moveToFirst()) {
                        val nameIdx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                        val sizeIdx = cursor.getColumnIndex(OpenableColumns.SIZE)
                        if (nameIdx >= 0) displayName = cursor.getString(nameIdx)
                        if (sizeIdx >= 0 && !cursor.isNull(sizeIdx)) sizeBytes = cursor.getLong(sizeIdx)
                    }
                }
            }
            val finalName = displayName?.takeIf { it.isNotBlank() }
                ?: uri.lastPathSegment?.substringAfterLast('/')?.ifBlank { null }
                ?: context.getString(R.string.default_file_name)
            val mime = resolver.getType(uri) ?: "*/*"
            entities.add(
                IndexedFileEntity(
                    uriString = uri.toString(),
                    documentId = uri.lastPathSegment ?: finalName,
                    treeUri = MANUAL_FILES_TREE_URI,
                    treeDisplayName = context.getString(R.string.picked_files_folder_title),
                    name = finalName,
                    normalizedName = SearchMatcher.normalize(finalName),
                    extensionLabel = computeExtensionLabel(finalName, mime),
                    mimeType = mime,
                    sizeBytes = sizeBytes,
                    lastModifiedMillis = now,
                    folderName = context.getString(R.string.picked_files_folder_subtitle)
                )
            )
        }

        if (entities.isNotEmpty()) {
            dao.insertFiles(entities)
        }
        entities.size
    }

    suspend fun pruneUnlinkedTrees(activeTreeUris: List<String>) = withContext(Dispatchers.IO) {
        dao.pruneUnlinkedTrees(activeTreeUris + MANUAL_FILES_TREE_URI)
    }

    suspend fun getTopContacts(): List<ContactEntry> = withContext(Dispatchers.IO) {
        dao.getTopContacts(60).map { it.toDomain() }
    }

    suspend fun getRecentFiles(): List<FileEntry> = withContext(Dispatchers.IO) {
        dao.getRecentFiles(60).map { it.toDomain() }
    }

    suspend fun searchContactsFts(
        rawQuery: String,
        normQuery: String,
        queryTokens: List<String>
    ): List<ScoredResult<ContactEntry>> = withContext(Dispatchers.IO) {
        val ftsQuery = SearchMatcher.buildFtsPrefixQuery(rawQuery)
        val candidates = if (ftsQuery != null) {
            runCatching { dao.searchContactsFts(ftsQuery, 40) }.getOrElse { emptyList() }
                .ifEmpty { dao.searchContactsFallback("%$normQuery%", 40) }
        } else {
            dao.searchContactsFallback("%$normQuery%", 40)
        }

        candidates.map { entity ->
            val score = SearchMatcher.scorePreNormalized(
                normalizedQuery = normQuery,
                queryTokens = queryTokens,
                normalizedPrimary = entity.normalizedName,
                normalizedSecondaries = if (entity.phoneNumber.isNotEmpty()) listOf(entity.phoneNumber) else emptyList()
            ).coerceAtLeast(30)
            ScoredResult(entity.toDomain(), score)
        }.sortedByDescending { it.score }
    }

    suspend fun searchFilesFts(
        rawQuery: String,
        normQuery: String,
        queryTokens: List<String>
    ): List<ScoredResult<FileEntry>> = withContext(Dispatchers.IO) {
        val ftsQuery = SearchMatcher.buildFtsPrefixQuery(rawQuery)
        val candidates = if (ftsQuery != null) {
            runCatching { dao.searchFilesFts(ftsQuery, 45) }.getOrElse { emptyList() }
                .ifEmpty { dao.searchFilesFallback("%$normQuery%", 45) }
        } else {
            dao.searchFilesFallback("%$normQuery%", 45)
        }

        candidates.map { entity ->
            val score = SearchMatcher.scorePreNormalized(
                normalizedQuery = normQuery,
                queryTokens = queryTokens,
                normalizedPrimary = entity.normalizedName,
                normalizedSecondaries = listOf(
                    entity.extensionLabel.lowercase(),
                    entity.folderName.lowercase()
                )
            ).coerceAtLeast(30)
            ScoredResult(entity.toDomain(), score)
        }.sortedByDescending { it.score }
    }

    private fun IndexedContactEntity.toDomain(): ContactEntry = ContactEntry(
        id = id,
        displayName = displayName,
        phoneNumber = phoneNumber.ifBlank { null },
        lookupUri = lookupUriString?.let { Uri.parse(it) },
        photoUri = photoUriString?.let { Uri.parse(it) }
    )

    private fun IndexedFileEntity.toDomain(): FileEntry = FileEntry(
        documentId = documentId,
        name = name,
        uri = Uri.parse(uriString),
        mimeType = mimeType,
        sizeBytes = sizeBytes,
        lastModifiedMillis = lastModifiedMillis,
        folderName = folderName
    )

    private fun computeExtensionLabel(name: String, mimeType: String): String {
        val dot = name.lastIndexOf('.')
        return if (dot in 1 until name.length - 1) {
            name.substring(dot + 1).uppercase().take(5)
        } else {
            when {
                mimeType.startsWith("image/") -> "IMG"
                mimeType.startsWith("video/") -> "VID"
                mimeType.startsWith("audio/") -> "AUD"
                mimeType == "application/pdf" -> "PDF"
                else -> "FILE"
            }
        }
    }

    private fun resolveTreeDisplayName(treeUri: Uri, rootDocId: String): String {
        val docUri = DocumentsContract.buildDocumentUriUsingTree(treeUri, rootDocId)
        try {
            context.contentResolver.query(
                docUri,
                arrayOf(DocumentsContract.Document.COLUMN_DISPLAY_NAME),
                null,
                null,
                null
            )?.use { cursor ->
                if (cursor.moveToFirst()) {
                    val name = cursor.getString(0)
                    if (!name.isNullOrBlank()) return name
                }
            }
        } catch (_: Exception) {
            // Fallback below
        }
        return rootDocId.substringAfterLast(':').ifBlank { context.getString(R.string.default_folder_name) }
    }

    fun getSystemSettingsCatalog(): List<SystemSettingEntry> = listOf(
        SystemSettingEntry(
            id = "wifi",
            title = context.getString(R.string.sys_wifi_title),
            subtitle = context.getString(R.string.sys_wifi_sub),
            keywords = listOf("wifi", "wi-fi", "red", "network", "wireless", "internet", "wlan", "inalambrica", "hyperos"),
            categoryTag = context.getString(R.string.sys_tag_connectivity),
            primaryAction = Settings.ACTION_WIFI_SETTINGS,
            fallbackAction = Settings.ACTION_SETTINGS,
            iconKey = SystemIconKey.WIFI,
            isHyperOsFeatured = true
        ),
        SystemSettingEntry(
            id = "bluetooth",
            title = context.getString(R.string.sys_bluetooth_title),
            subtitle = context.getString(R.string.sys_bluetooth_sub),
            keywords = listOf("bluetooth", "bt", "auriculares", "headphones", "speakers", "audifonos", "emparejar", "pair", "reloj"),
            categoryTag = context.getString(R.string.sys_tag_connectivity),
            primaryAction = Settings.ACTION_BLUETOOTH_SETTINGS,
            fallbackAction = Settings.ACTION_SETTINGS,
            iconKey = SystemIconKey.BLUETOOTH,
            isHyperOsFeatured = true
        ),
        SystemSettingEntry(
            id = "mobile_network",
            title = context.getString(R.string.sys_mobile_title),
            subtitle = context.getString(R.string.sys_mobile_sub),
            keywords = listOf("sim", "datos", "data", "movil", "mobile", "cellular", "5g", "4g", "lte", "red movil", "roaming"),
            categoryTag = context.getString(R.string.sys_tag_connectivity),
            primaryAction = Settings.ACTION_NETWORK_OPERATOR_SETTINGS,
            fallbackAction = Settings.ACTION_WIRELESS_SETTINGS,
            iconKey = SystemIconKey.CELLULAR
        ),
        SystemSettingEntry(
            id = "hotspot",
            title = context.getString(R.string.sys_hotspot_title),
            subtitle = context.getString(R.string.sys_hotspot_sub),
            keywords = listOf("hotspot", "zona wifi", "compartir internet", "anclaje", "tethering", "portable"),
            categoryTag = context.getString(R.string.sys_tag_connectivity),
            primaryAction = Settings.ACTION_WIRELESS_SETTINGS,
            fallbackAction = Settings.ACTION_SETTINGS,
            iconKey = SystemIconKey.HOTSPOT
        ),
        SystemSettingEntry(
            id = "nfc",
            title = context.getString(R.string.sys_nfc_title),
            subtitle = context.getString(R.string.sys_nfc_sub),
            keywords = listOf("nfc", "pagos", "payments", "contactless", "tarjeta", "wallet"),
            categoryTag = context.getString(R.string.sys_tag_connectivity),
            primaryAction = Settings.ACTION_NFC_SETTINGS,
            fallbackAction = Settings.ACTION_WIRELESS_SETTINGS,
            iconKey = SystemIconKey.NFC
        ),
        SystemSettingEntry(
            id = "cast",
            title = context.getString(R.string.sys_cast_title),
            subtitle = context.getString(R.string.sys_cast_sub),
            keywords = listOf("cast", "emitir", "proyectar", "mirror", "tv", "smartview", "wireless display", "pantalla inalambrica"),
            categoryTag = context.getString(R.string.sys_tag_connectivity),
            primaryAction = Settings.ACTION_CAST_SETTINGS,
            fallbackAction = Settings.ACTION_WIRELESS_SETTINGS,
            iconKey = SystemIconKey.CAST
        ),
        SystemSettingEntry(
            id = "display",
            title = context.getString(R.string.sys_display_title),
            subtitle = context.getString(R.string.sys_display_sub),
            keywords = listOf("pantalla", "display", "screen", "brillo", "brightness", "modo oscuro", "dark mode", "hz", "refresco", "refresh", "lectura"),
            categoryTag = context.getString(R.string.sys_tag_display),
            primaryAction = Settings.ACTION_DISPLAY_SETTINGS,
            fallbackAction = Settings.ACTION_SETTINGS,
            iconKey = SystemIconKey.DISPLAY,
            isHyperOsFeatured = true
        ),
        SystemSettingEntry(
            id = "sound",
            title = context.getString(R.string.sys_sound_title),
            subtitle = context.getString(R.string.sys_sound_sub),
            keywords = listOf("sonido", "sound", "volumen", "volume", "vibracion", "vibration", "tono", "ringtone", "dolby", "silencio", "audio"),
            categoryTag = context.getString(R.string.sys_tag_audio),
            primaryAction = Settings.ACTION_SOUND_SETTINGS,
            fallbackAction = Settings.ACTION_SETTINGS,
            iconKey = SystemIconKey.SOUND
        ),
        SystemSettingEntry(
            id = "notifications",
            title = context.getString(R.string.sys_notifications_title),
            subtitle = context.getString(R.string.sys_notifications_sub),
            keywords = listOf("notificaciones", "notifications", "centro de control", "control center", "barra de estado", "status bar", "alertas", "iconos"),
            categoryTag = context.getString(R.string.sys_tag_personalization),
            primaryAction = Settings.ACTION_ALL_APPS_NOTIFICATION_SETTINGS,
            fallbackAction = Settings.ACTION_NOTIFICATION_ASSISTANT_SETTINGS,
            iconKey = SystemIconKey.NOTIFICATIONS
        ),
        SystemSettingEntry(
            id = "assistant_default",
            title = context.getString(R.string.sys_assistant_title),
            subtitle = context.getString(R.string.sys_assistant_sub),
            keywords = listOf("asistente", "assistant", "boton", "button", "encendido", "power", "gemini", "google", "voz", "voice", "hyperos", "gesto"),
            categoryTag = context.getString(R.string.sys_tag_hyperos),
            primaryAction = Settings.ACTION_VOICE_INPUT_SETTINGS,
            fallbackAction = Settings.ACTION_MANAGE_DEFAULT_APPS_SETTINGS,
            iconKey = SystemIconKey.BRIGHTNESS
        ),
        SystemSettingEntry(
            id = "battery",
            title = context.getString(R.string.sys_battery_title),
            subtitle = context.getString(R.string.sys_battery_sub),
            keywords = listOf("bateria", "battery", "energia", "power", "ahorro", "saver", "consumo", "rendimiento", "performance", "carga"),
            categoryTag = context.getString(R.string.sys_tag_power),
            primaryAction = Intent.ACTION_POWER_USAGE_SUMMARY,
            fallbackAction = Settings.ACTION_BATTERY_SAVER_SETTINGS,
            iconKey = SystemIconKey.BATTERY,
            isHyperOsFeatured = true
        ),
        SystemSettingEntry(
            id = "storage",
            title = context.getString(R.string.sys_storage_title),
            subtitle = context.getString(R.string.sys_storage_sub),
            keywords = listOf("almacenamiento", "storage", "memoria", "memory", "espacio", "space", "disco", "gb", "limpiar"),
            categoryTag = context.getString(R.string.sys_tag_system),
            primaryAction = Settings.ACTION_INTERNAL_STORAGE_SETTINGS,
            fallbackAction = Settings.ACTION_MEMORY_CARD_SETTINGS,
            iconKey = SystemIconKey.STORAGE,
            isHyperOsFeatured = true
        ),
        SystemSettingEntry(
            id = "apps_manage",
            title = context.getString(R.string.sys_apps_title),
            subtitle = context.getString(R.string.sys_apps_sub),
            keywords = listOf("aplicaciones", "apps", "applications", "permisos", "permissions", "predeterminadas", "default", "cache", "desinstalar", "uninstall"),
            categoryTag = context.getString(R.string.sys_tag_apps),
            primaryAction = Settings.ACTION_APPLICATION_SETTINGS,
            fallbackAction = Settings.ACTION_MANAGE_ALL_APPLICATIONS_SETTINGS,
            iconKey = SystemIconKey.APPS
        ),
        SystemSettingEntry(
            id = "security",
            title = context.getString(R.string.sys_security_title),
            subtitle = context.getString(R.string.sys_security_sub),
            keywords = listOf("seguridad", "security", "contraseña", "password", "pin", "patron", "pattern", "bloqueo", "lock", "huella", "facial"),
            categoryTag = context.getString(R.string.sys_tag_security),
            primaryAction = Settings.ACTION_SECURITY_SETTINGS,
            fallbackAction = Settings.ACTION_SETTINGS,
            iconKey = SystemIconKey.SECURITY
        ),
        SystemSettingEntry(
            id = "biometrics",
            title = context.getString(R.string.sys_biometrics_title),
            subtitle = context.getString(R.string.sys_biometrics_sub),
            keywords = listOf("huella", "fingerprint", "biometria", "biometrics", "dedo", "desbloqueo", "unlock", "face"),
            categoryTag = context.getString(R.string.sys_tag_security),
            primaryAction = Settings.ACTION_BIOMETRIC_ENROLL,
            fallbackAction = Settings.ACTION_SECURITY_SETTINGS,
            iconKey = SystemIconKey.BIOMETRIC
        ),
        SystemSettingEntry(
            id = "privacy",
            title = context.getString(R.string.sys_privacy_title),
            subtitle = context.getString(R.string.sys_privacy_sub),
            keywords = listOf("privacidad", "privacy", "permisos", "permissions", "camara", "camera", "microfono", "mic", "datos"),
            categoryTag = context.getString(R.string.sys_tag_security),
            primaryAction = Settings.ACTION_PRIVACY_SETTINGS,
            fallbackAction = Settings.ACTION_SECURITY_SETTINGS,
            iconKey = SystemIconKey.PRIVACY
        ),
        SystemSettingEntry(
            id = "location",
            title = context.getString(R.string.sys_location_title),
            subtitle = context.getString(R.string.sys_location_sub),
            keywords = listOf("ubicacion", "location", "gps", "mapa", "map", "localizacion", "satelite"),
            categoryTag = context.getString(R.string.sys_tag_privacy),
            primaryAction = Settings.ACTION_LOCATION_SOURCE_SETTINGS,
            fallbackAction = Settings.ACTION_SETTINGS,
            iconKey = SystemIconKey.LOCATION
        ),
        SystemSettingEntry(
            id = "accounts",
            title = context.getString(R.string.sys_accounts_title),
            subtitle = context.getString(R.string.sys_accounts_sub),
            keywords = listOf("cuentas", "accounts", "google", "xiaomi", "sincronizacion", "sync", "nube", "cloud", "backup"),
            categoryTag = context.getString(R.string.sys_tag_accounts),
            primaryAction = Settings.ACTION_SYNC_SETTINGS,
            fallbackAction = Settings.ACTION_ADD_ACCOUNT,
            iconKey = SystemIconKey.ACCOUNTS
        ),
        SystemSettingEntry(
            id = "language",
            title = context.getString(R.string.sys_language_title),
            subtitle = context.getString(R.string.sys_language_sub),
            keywords = listOf("idioma", "language", "teclado", "keyboard", "lenguaje", "locale", "español", "english", "gboard", "escritura"),
            categoryTag = context.getString(R.string.sys_tag_system),
            primaryAction = Settings.ACTION_LOCALE_SETTINGS,
            fallbackAction = Settings.ACTION_INPUT_METHOD_SETTINGS,
            iconKey = SystemIconKey.LANGUAGE
        ),
        SystemSettingEntry(
            id = "date_time",
            title = context.getString(R.string.sys_date_title),
            subtitle = context.getString(R.string.sys_date_sub),
            keywords = listOf("fecha", "date", "hora", "time", "reloj", "clock", "zona horaria", "timezone", "calendario"),
            categoryTag = context.getString(R.string.sys_tag_system),
            primaryAction = Settings.ACTION_DATE_SETTINGS,
            fallbackAction = Settings.ACTION_SETTINGS,
            iconKey = SystemIconKey.DATE
        ),
        SystemSettingEntry(
            id = "accessibility",
            title = context.getString(R.string.sys_accessibility_title),
            subtitle = context.getString(R.string.sys_accessibility_sub),
            keywords = listOf("accesibilidad", "accessibility", "tamaño texto", "font size", "fuente", "talkback", "contraste", "zoom"),
            categoryTag = context.getString(R.string.sys_tag_system),
            primaryAction = Settings.ACTION_ACCESSIBILITY_SETTINGS,
            fallbackAction = Settings.ACTION_SETTINGS,
            iconKey = SystemIconKey.ACCESSIBILITY
        ),
        SystemSettingEntry(
            id = "developer",
            title = context.getString(R.string.sys_developer_title),
            subtitle = context.getString(R.string.sys_developer_sub),
            keywords = listOf("desarrollador", "developer", "adb", "usb", "depuracion", "debugging", "dpi", "animacion", "gpu"),
            categoryTag = context.getString(R.string.sys_tag_advanced),
            primaryAction = Settings.ACTION_APPLICATION_DEVELOPMENT_SETTINGS,
            fallbackAction = Settings.ACTION_DEVICE_INFO_SETTINGS,
            iconKey = SystemIconKey.DEVELOPER
        ),
        SystemSettingEntry(
            id = "hyperos_about",
            title = context.getString(R.string.sys_about_title),
            subtitle = context.getString(R.string.sys_about_sub),
            keywords = listOf("acerca", "about", "hyperos", "version", "miui", "telefono", "phone", "modelo", "ram", "specs"),
            categoryTag = context.getString(R.string.sys_tag_hyperos),
            primaryAction = Settings.ACTION_DEVICE_INFO_SETTINGS,
            fallbackAction = Settings.ACTION_SETTINGS,
            iconKey = SystemIconKey.ABOUT,
            isHyperOsFeatured = true
        ),
        SystemSettingEntry(
            id = "hyperos_updater",
            title = context.getString(R.string.sys_updater_title),
            subtitle = context.getString(R.string.sys_updater_sub),
            keywords = listOf("actualizacion", "update", "updater", "parche", "patch", "ota", "hyperos", "android"),
            categoryTag = context.getString(R.string.sys_tag_hyperos),
            primaryAction = "android.settings.SYSTEM_UPDATE_SETTINGS",
            fallbackAction = Settings.ACTION_DEVICE_INFO_SETTINGS,
            componentPackage = "com.android.updater",
            componentClass = "com.android.updater.MainActivity",
            iconKey = SystemIconKey.UPDATE
        ),
        SystemSettingEntry(
            id = "all_settings",
            title = context.getString(R.string.sys_all_settings_title),
            subtitle = context.getString(R.string.sys_all_settings_sub),
            keywords = listOf("ajustes", "configuracion", "settings", "opciones", "options", "sistema", "system"),
            categoryTag = context.getString(R.string.sys_tag_system),
            primaryAction = Settings.ACTION_SETTINGS,
            iconKey = SystemIconKey.BRIGHTNESS
        )
    )
}
