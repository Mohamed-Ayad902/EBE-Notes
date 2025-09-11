package com.mayad7474.data.local.room

import androidx.room.*

@Dao
internal interface NoteDao {
    @Query("SELECT * FROM notes ORDER BY last_modified_at DESC")
    fun observeAll(): List<NoteEntity>

    @Query("SELECT * FROM notes WHERE id = :id LIMIT 1")
    suspend fun getById(id: Long): NoteEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(note: NoteEntity): Long

    @Update
    suspend fun update(note: NoteEntity)

    @Query("DELETE FROM notes WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("SELECT COUNT(*) FROM notes WHERE image_filename = :filename")
    suspend fun countByImageFilename(filename: String): Int
}
