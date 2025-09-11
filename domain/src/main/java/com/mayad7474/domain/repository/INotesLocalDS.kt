package com.mayad7474.domain.repository

import com.mayad7474.domain.model.Note

internal interface INotesLocalDS {
    fun observeAllNotes(): List<Note>
    suspend fun getNoteById(id: Long): Note?
    suspend fun createNote(note: Note): Long
    suspend fun updateNote(note: Note)
    suspend fun deleteNote(id: Long)
    suspend fun countNotesReferencingImage(filename: String): Int
}