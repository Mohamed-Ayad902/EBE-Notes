package com.mayad7474.data.local.room

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "notes")
internal data class NoteEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val title: String,
    val content: String,
    @ColumnInfo(name = "last_modified_at") val lastModifiedAt: Long,
    @ColumnInfo(name = "image_filename") val imageFilename: String?
)