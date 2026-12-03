package com.example.data.local

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Fts4
import androidx.room.FtsOptions
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "indexed_apps"
)
data class IndexedAppEntity(
    @PrimaryKey val packageName: String,
    val label: String,
    val normalizedLabel: String,
    val initials: String
)

@Entity(
    tableName = "indexed_contacts"
)
data class IndexedContactEntity(
    @PrimaryKey val id: Long,
    val displayName: String,
    val normalizedName: String,
    val phoneNumber: String,
    val lookupUriString: String?,
    val photoUriString: String?
)

@Fts4(
    contentEntity = IndexedContactEntity::class,
    tokenizer = FtsOptions.TOKENIZER_UNICODE61
)
@Entity(tableName = "indexed_contacts_fts")
data class IndexedContactFts(
    @PrimaryKey @ColumnInfo(name = "rowid") val rowId: Int,
    val normalizedName: String,
    val phoneNumber: String
)

@Entity(
    tableName = "indexed_files",
    indices = [Index(value = ["treeUri"])]
)
data class IndexedFileEntity(
    @PrimaryKey val uriString: String,
    val documentId: String,
    val treeUri: String,
    val treeDisplayName: String,
    val name: String,
    val normalizedName: String,
    val extensionLabel: String,
    val mimeType: String,
    val sizeBytes: Long,
    val lastModifiedMillis: Long,
    val folderName: String
)

@Fts4(
    contentEntity = IndexedFileEntity::class,
    tokenizer = FtsOptions.TOKENIZER_UNICODE61
)
@Entity(tableName = "indexed_files_fts")
data class IndexedFileFts(
    @PrimaryKey @ColumnInfo(name = "rowid") val rowId: Int,
    val normalizedName: String,
    val folderName: String,
    val extensionLabel: String
)

data class FolderCountTuple(
    val treeUri: String,
    val treeDisplayName: String,
    val fileCount: Int
)
