package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

@Dao
interface SearchIndexDao {

    // --- Apps ---
    @Query("SELECT * FROM indexed_apps ORDER BY normalizedLabel ASC")
    fun observeAllApps(): Flow<List<IndexedAppEntity>>

    @Query("SELECT * FROM indexed_apps ORDER BY normalizedLabel ASC")
    suspend fun getAllApps(): List<IndexedAppEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertApps(apps: List<IndexedAppEntity>)

    @Query("DELETE FROM indexed_apps")
    suspend fun clearApps()

    @Transaction
    suspend fun replaceAllApps(apps: List<IndexedAppEntity>) {
        clearApps()
        if (apps.isNotEmpty()) insertApps(apps)
    }

    // --- Contacts ---
    @Query("SELECT COUNT(*) FROM indexed_contacts")
    fun observeContactCount(): Flow<Int>

    @Query("SELECT * FROM indexed_contacts ORDER BY normalizedName ASC LIMIT :limit")
    suspend fun getTopContacts(limit: Int = 60): List<IndexedContactEntity>

    @Query(
        """
        SELECT indexed_contacts.* FROM indexed_contacts
        JOIN indexed_contacts_fts ON indexed_contacts.rowid = indexed_contacts_fts.rowid
        WHERE indexed_contacts_fts MATCH :ftsQuery
        LIMIT :limit
        """
    )
    suspend fun searchContactsFts(ftsQuery: String, limit: Int = 35): List<IndexedContactEntity>

    @Query(
        """
        SELECT * FROM indexed_contacts
        WHERE normalizedName LIKE :likeQuery OR phoneNumber LIKE :likeQuery
        LIMIT :limit
        """
    )
    suspend fun searchContactsFallback(likeQuery: String, limit: Int = 35): List<IndexedContactEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertContacts(contacts: List<IndexedContactEntity>)

    @Query("DELETE FROM indexed_contacts")
    suspend fun clearContacts()

    @Transaction
    suspend fun replaceAllContacts(contacts: List<IndexedContactEntity>) {
        clearContacts()
        if (contacts.isNotEmpty()) insertContacts(contacts)
    }

    // --- Files ---
    @Query("SELECT COUNT(*) FROM indexed_files")
    fun observeFileCount(): Flow<Int>

    @Query(
        """
        SELECT treeUri, treeDisplayName, COUNT(*) AS fileCount
        FROM indexed_files
        GROUP BY treeUri
        """
    )
    fun observeFolderCounts(): Flow<List<FolderCountTuple>>

    @Query("SELECT * FROM indexed_files ORDER BY lastModifiedMillis DESC LIMIT :limit")
    suspend fun getRecentFiles(limit: Int = 60): List<IndexedFileEntity>

    @Query(
        """
        SELECT indexed_files.* FROM indexed_files
        JOIN indexed_files_fts ON indexed_files.rowid = indexed_files_fts.rowid
        WHERE indexed_files_fts MATCH :ftsQuery
        ORDER BY indexed_files.lastModifiedMillis DESC
        LIMIT :limit
        """
    )
    suspend fun searchFilesFts(ftsQuery: String, limit: Int = 40): List<IndexedFileEntity>

    @Query(
        """
        SELECT * FROM indexed_files
        WHERE normalizedName LIKE :likeQuery OR extensionLabel LIKE :likeQuery
        ORDER BY lastModifiedMillis DESC
        LIMIT :limit
        """
    )
    suspend fun searchFilesFallback(likeQuery: String, limit: Int = 40): List<IndexedFileEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFiles(files: List<IndexedFileEntity>)

    @Query("DELETE FROM indexed_files WHERE treeUri = :treeUri")
    suspend fun deleteFilesForTree(treeUri: String)

    @Query("DELETE FROM indexed_files WHERE treeUri NOT IN (:activeTrees)")
    suspend fun pruneUnlinkedTrees(activeTrees: List<String>)

    @Query("DELETE FROM indexed_files")
    suspend fun clearAllFiles()

    @Transaction
    suspend fun replaceFilesForTree(treeUri: String, files: List<IndexedFileEntity>) {
        deleteFilesForTree(treeUri)
        if (files.isNotEmpty()) insertFiles(files)
    }
}
