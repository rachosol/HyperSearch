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
                ?: "Archivo"
            val mime = resolver.getType(uri) ?: "*/*"
            entities.add(
                IndexedFileEntity(
                    uriString = uri.toString(),
                    documentId = uri.lastPathSegment ?: finalName,
                    treeUri = MANUAL_FILES_TREE_URI,
                    treeDisplayName = "Archivos añadidos",
                    name = finalName,
                    normalizedName = SearchMatcher.normalize(finalName),
                    extensionLabel = computeExtensionLabel(finalName, mime),
                    mimeType = mime,
                    sizeBytes = sizeBytes,
                    lastModifiedMillis = now,
                    folderName = "Descargas / Añadidos"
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
                else -> "ARCH"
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
        return rootDocId.substringAfterLast(':').ifBlank { "Carpeta vinculada" }
    }

    fun getSystemSettingsCatalog(): List<SystemSettingEntry> = listOf(
        SystemSettingEntry(
            id = "wifi",
            title = "Wi-Fi",
            subtitle = "Redes inalámbricas, Wi-Fi Dual y DNS privado",
            keywords = listOf("wifi", "red", "internet", "wlan", "inalambrica", "hyperos"),
            categoryTag = "Conectividad",
            primaryAction = Settings.ACTION_WIFI_SETTINGS,
            fallbackAction = Settings.ACTION_SETTINGS,
            iconKey = SystemIconKey.WIFI,
            isHyperOsFeatured = true
        ),
        SystemSettingEntry(
            id = "bluetooth",
            title = "Bluetooth",
            subtitle = "Auriculares, altavoces, Xiaomi Smart Hub y dispositivos",
            keywords = listOf("bluetooth", "bt", "auriculares", "audifonos", "emparejar", "reloj"),
            categoryTag = "Conectividad",
            primaryAction = Settings.ACTION_BLUETOOTH_SETTINGS,
            fallbackAction = Settings.ACTION_SETTINGS,
            iconKey = SystemIconKey.BLUETOOTH,
            isHyperOsFeatured = true
        ),
        SystemSettingEntry(
            id = "mobile_network",
            title = "Redes móviles y tarjetas SIM",
            subtitle = "Datos móviles 5G/4G, roaming, APN y SIM dual",
            keywords = listOf("sim", "datos", "movil", "5g", "4g", "lte", "red movil", "roaming"),
            categoryTag = "Conectividad",
            primaryAction = Settings.ACTION_NETWORK_OPERATOR_SETTINGS,
            fallbackAction = Settings.ACTION_WIRELESS_SETTINGS,
            iconKey = SystemIconKey.CELLULAR
        ),
        SystemSettingEntry(
            id = "hotspot",
            title = "Punto de acceso portátil",
            subtitle = "Zona Wi-Fi, compartir internet por USB o Bluetooth",
            keywords = listOf("hotspot", "zona wifi", "compartir internet", "anclaje", "tethering"),
            categoryTag = "Conectividad",
            primaryAction = Settings.ACTION_WIRELESS_SETTINGS,
            fallbackAction = Settings.ACTION_SETTINGS,
            iconKey = SystemIconKey.HOTSPOT
        ),
        SystemSettingEntry(
            id = "nfc",
            title = "NFC y pagos sin contacto",
            subtitle = "Activar NFC, billetera predeterminada y transferencia",
            keywords = listOf("nfc", "pagos", "contactless", "tarjeta", "wallet"),
            categoryTag = "Conectividad",
            primaryAction = Settings.ACTION_NFC_SETTINGS,
            fallbackAction = Settings.ACTION_WIRELESS_SETTINGS,
            iconKey = SystemIconKey.NFC
        ),
        SystemSettingEntry(
            id = "cast",
            title = "Emitir y pantalla inalámbrica",
            subtitle = "Proyectar pantalla en TV, Miracast e Interconectividad",
            keywords = listOf("cast", "emitir", "proyectar", "tv", "smartview", "pantalla inalambrica"),
            categoryTag = "Conectividad",
            primaryAction = Settings.ACTION_CAST_SETTINGS,
            fallbackAction = Settings.ACTION_WIRELESS_SETTINGS,
            iconKey = SystemIconKey.CAST
        ),
        SystemSettingEntry(
            id = "display",
            title = "Pantalla y brillo",
            subtitle = "Brillo automático, modo oscuro, colores y tasa de refresco 120Hz",
            keywords = listOf("pantalla", "brillo", "modo oscuro", "hz", "refresco", "lectura", "display"),
            categoryTag = "Pantalla",
            primaryAction = Settings.ACTION_DISPLAY_SETTINGS,
            fallbackAction = Settings.ACTION_SETTINGS,
            iconKey = SystemIconKey.DISPLAY,
            isHyperOsFeatured = true
        ),
        SystemSettingEntry(
            id = "sound",
            title = "Sonido y vibración",
            subtitle = "Volumen multimedia, tonos, háptica y Dolby Atmos",
            keywords = listOf("sonido", "volumen", "vibracion", "tono", "dolby", "silencio", "audio"),
            categoryTag = "Audio",
            primaryAction = Settings.ACTION_SOUND_SETTINGS,
            fallbackAction = Settings.ACTION_SETTINGS,
            iconKey = SystemIconKey.SOUND
        ),
        SystemSettingEntry(
            id = "notifications",
            title = "Notificaciones y centro de control",
            subtitle = "Estilo HyperOS, burbujas, badges y barra de estado",
            keywords = listOf("notificaciones", "centro de control", "barra de estado", "alertas", "iconos"),
            categoryTag = "Personalización",
            primaryAction = Settings.ACTION_ALL_APPS_NOTIFICATION_SETTINGS,
            fallbackAction = Settings.ACTION_NOTIFICATION_ASSISTANT_SETTINGS,
            iconKey = SystemIconKey.NOTIFICATIONS
        ),
        SystemSettingEntry(
            id = "assistant_default",
            title = "Asistente digital predeterminado",
            subtitle = "Asignar HyperSearch al botón de encendido o gesto de asistente",
            keywords = listOf("asistente", "boton", "encendido", "gemini", "google", "voz", "hyperos", "gesto"),
            categoryTag = "HyperOS",
            primaryAction = Settings.ACTION_VOICE_INPUT_SETTINGS,
            fallbackAction = Settings.ACTION_MANAGE_DEFAULT_APPS_SETTINGS,
            iconKey = SystemIconKey.BRIGHTNESS
        ),
        SystemSettingEntry(
            id = "battery",
            title = "Batería y rendimiento",
            subtitle = "Consumo de energía, ahorro de batería y carga rápida",
            keywords = listOf("bateria", "energia", "ahorro", "consumo", "rendimiento", "carga"),
            categoryTag = "Energía",
            primaryAction = Intent.ACTION_POWER_USAGE_SUMMARY,
            fallbackAction = Settings.ACTION_BATTERY_SAVER_SETTINGS,
            iconKey = SystemIconKey.BATTERY,
            isHyperOsFeatured = true
        ),
        SystemSettingEntry(
            id = "storage",
            title = "Almacenamiento",
            subtitle = "Espacio libre, caché de apps y memoria del sistema",
            keywords = listOf("almacenamiento", "memoria", "espacio", "disco", "gb", "limpiar"),
            categoryTag = "Sistema",
            primaryAction = Settings.ACTION_INTERNAL_STORAGE_SETTINGS,
            fallbackAction = Settings.ACTION_MEMORY_CARD_SETTINGS,
            iconKey = SystemIconKey.STORAGE,
            isHyperOsFeatured = true
        ),
        SystemSettingEntry(
            id = "apps_manage",
            title = "Aplicaciones instaladas",
            subtitle = "Permisos, aplicaciones predeterminadas y desinstalar",
            keywords = listOf("aplicaciones", "apps", "permisos", "predeterminadas", "cache", "desinstalar"),
            categoryTag = "Apps",
            primaryAction = Settings.ACTION_APPLICATION_SETTINGS,
            fallbackAction = Settings.ACTION_MANAGE_ALL_APPLICATIONS_SETTINGS,
            iconKey = SystemIconKey.APPS
        ),
        SystemSettingEntry(
            id = "security",
            title = "Seguridad y contraseñas",
            subtitle = "PIN, patrón, huella dactilar y desbloqueo facial",
            keywords = listOf("seguridad", "contraseña", "pin", "patron", "bloqueo", "huella", "facial"),
            categoryTag = "Seguridad",
            primaryAction = Settings.ACTION_SECURITY_SETTINGS,
            fallbackAction = Settings.ACTION_SETTINGS,
            iconKey = SystemIconKey.SECURITY
        ),
        SystemSettingEntry(
            id = "biometrics",
            title = "Huella dactilar y biometría",
            subtitle = "Registrar nueva huella o configurar desbloqueo biométrico",
            keywords = listOf("huella", "biometria", "dedo", "desbloqueo", "face"),
            categoryTag = "Seguridad",
            primaryAction = Settings.ACTION_BIOMETRIC_ENROLL,
            fallbackAction = Settings.ACTION_SECURITY_SETTINGS,
            iconKey = SystemIconKey.BIOMETRIC
        ),
        SystemSettingEntry(
            id = "privacy",
            title = "Privacidad y permisos",
            subtitle = "Panel de privacidad, acceso a ubicación, cámara y micrófono",
            keywords = listOf("privacidad", "permisos", "camara", "microfono", "datos"),
            categoryTag = "Seguridad",
            primaryAction = Settings.ACTION_PRIVACY_SETTINGS,
            fallbackAction = Settings.ACTION_SECURITY_SETTINGS,
            iconKey = SystemIconKey.PRIVACY
        ),
        SystemSettingEntry(
            id = "location",
            title = "Ubicación (GPS)",
            subtitle = "Servicios de ubicación, precisión Wi-Fi y apps con GPS",
            keywords = listOf("ubicacion", "gps", "mapa", "localizacion", "satelite"),
            categoryTag = "Privacidad",
            primaryAction = Settings.ACTION_LOCATION_SOURCE_SETTINGS,
            fallbackAction = Settings.ACTION_SETTINGS,
            iconKey = SystemIconKey.LOCATION
        ),
        SystemSettingEntry(
            id = "accounts",
            title = "Cuentas y sincronización",
            subtitle = "Cuenta Xiaomi, Google, copias de seguridad y contraseñas",
            keywords = listOf("cuentas", "google", "xiaomi", "sincronizacion", "nube", "backup"),
            categoryTag = "Cuentas",
            primaryAction = Settings.ACTION_SYNC_SETTINGS,
            fallbackAction = Settings.ACTION_ADD_ACCOUNT,
            iconKey = SystemIconKey.ACCOUNTS
        ),
        SystemSettingEntry(
            id = "language",
            title = "Idioma y teclado",
            subtitle = "Idiomas del sistema, Gboard, diccionario y dictado por voz",
            keywords = listOf("idioma", "teclado", "lenguaje", "español", "gboard", "escritura"),
            categoryTag = "Sistema",
            primaryAction = Settings.ACTION_LOCALE_SETTINGS,
            fallbackAction = Settings.ACTION_INPUT_METHOD_SETTINGS,
            iconKey = SystemIconKey.LANGUAGE
        ),
        SystemSettingEntry(
            id = "date_time",
            title = "Fecha y hora",
            subtitle = "Zona horaria automática, formato 24h y reloj dual",
            keywords = listOf("fecha", "hora", "reloj", "zona horaria", "calendario"),
            categoryTag = "Sistema",
            primaryAction = Settings.ACTION_DATE_SETTINGS,
            fallbackAction = Settings.ACTION_SETTINGS,
            iconKey = SystemIconKey.DATE
        ),
        SystemSettingEntry(
            id = "accessibility",
            title = "Accesibilidad",
            subtitle = "TalkBack, tamaño de texto, alto contraste y gestos",
            keywords = listOf("accesibilidad", "tamaño texto", "fuente", "talkback", "contraste", "zoom"),
            categoryTag = "Sistema",
            primaryAction = Settings.ACTION_ACCESSIBILITY_SETTINGS,
            fallbackAction = Settings.ACTION_SETTINGS,
            iconKey = SystemIconKey.ACCESSIBILITY
        ),
        SystemSettingEntry(
            id = "developer",
            title = "Opciones de desarrollador",
            subtitle = "Depuración USB, animaciones, ancho mínimo DPI y GPU",
            keywords = listOf("desarrollador", "adb", "usb", "depuracion", "dpi", "animacion", "developer"),
            categoryTag = "Avanzado",
            primaryAction = Settings.ACTION_APPLICATION_DEVELOPMENT_SETTINGS,
            fallbackAction = Settings.ACTION_DEVICE_INFO_SETTINGS,
            iconKey = SystemIconKey.DEVELOPER
        ),
        SystemSettingEntry(
            id = "hyperos_about",
            title = "Acerca del teléfono · HyperOS",
            subtitle = "Versión del sistema, almacenamiento, RAM y especificaciones",
            keywords = listOf("acerca", "hyperos", "version", "miui", "telefono", "modelo", "ram"),
            categoryTag = "HyperOS",
            primaryAction = Settings.ACTION_DEVICE_INFO_SETTINGS,
            fallbackAction = Settings.ACTION_SETTINGS,
            iconKey = SystemIconKey.ABOUT,
            isHyperOsFeatured = true
        ),
        SystemSettingEntry(
            id = "hyperos_updater",
            title = "Actualización del sistema",
            subtitle = "Buscar parches de seguridad y actualizaciones HyperOS",
            keywords = listOf("actualizacion", "update", "parche", "ota", "hyperos", "android"),
            categoryTag = "HyperOS",
            primaryAction = "android.settings.SYSTEM_UPDATE_SETTINGS",
            fallbackAction = Settings.ACTION_DEVICE_INFO_SETTINGS,
            componentPackage = "com.android.updater",
            componentClass = "com.android.updater.MainActivity",
            iconKey = SystemIconKey.UPDATE
        ),
        SystemSettingEntry(
            id = "all_settings",
            title = "Ajustes generales del sistema",
            subtitle = "Abrir la pantalla principal de Configuración",
            keywords = listOf("ajustes", "configuracion", "settings", "opciones", "sistema"),
            categoryTag = "Sistema",
            primaryAction = Settings.ACTION_SETTINGS,
            iconKey = SystemIconKey.BRIGHTNESS
        )
    )
}
