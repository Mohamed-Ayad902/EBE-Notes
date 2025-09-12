package com.mayad7474.domain.repository

import com.mayad7474.domain.model.CreateNoteRequest
import com.mayad7474.domain.model.Note
import com.mayad7474.domain.model.UpdateNoteRequest

interface INotesRepository {
    fun observeAllNotes(): List<Note>
    suspend fun getNoteById(id: Long): Note?
    suspend fun createNote(request: CreateNoteRequest): Long
    suspend fun updateNote(request: UpdateNoteRequest)
    suspend fun deleteNote(id: Long)

    /**
     * return a displayable uri (content://..) as a string for the stored image filename,
     * or null if file is missing this returning keeps domain free of android uri
     */
    suspend fun getImageContentUriString(filename: String): String?
}