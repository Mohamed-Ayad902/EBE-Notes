package com.mayad7474.domain.repository

import com.mayad7474.domain.model.Note

interface INotesRepository {
    fun observeAllNotes(): List<Note>
    suspend fun getNoteById(id: Long): Note?
    suspend fun createNote(note: Note): Long
    suspend fun updateNote(note: Note)
    suspend fun deleteNote(id: Long)
}