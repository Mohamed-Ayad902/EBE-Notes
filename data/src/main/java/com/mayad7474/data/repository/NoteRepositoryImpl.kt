package com.mayad7474.data.repository

import com.mayad7474.domain.model.Note
import com.mayad7474.domain.repository.INotesLocalDS
import com.mayad7474.domain.repository.INotesRepository
import javax.inject.Inject

class NoteRepositoryImpl @Inject constructor(private val localDS: INotesLocalDS) :
    INotesRepository {

    override fun observeAllNotes(): List<Note> = localDS.observeAllNotes()

    override suspend fun getNoteById(id: Long) = localDS.getNoteById(id)

    override suspend fun createNote(note: Note) = localDS.createNote(note)

    override suspend fun updateNote(note: Note) = localDS.updateNote(note)

    override suspend fun deleteNote(id: Long) = localDS.deleteNote(id)
}