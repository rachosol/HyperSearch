package com.example.data

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.provider.ContactsContract
import android.provider.DocumentsContract
import android.provider.OpenableColumns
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

    fun getSystemSettingsCatalog(): List<SystemSettingEntry> =
        HyperOsSettingsCatalog.build(context)
}
