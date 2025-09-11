package com.mayad7474.data.repository

import com.mayad7474.domain.model.Note
import com.mayad7474.domain.repository.INotesLocalDS
import com.mayad7474.domain.repository.INotesRepository
import com.mayad7474.infra.ImageStorageManager
import javax.inject.Inject

class NoteRepositoryImpl @Inject constructor(
    private val localDS: INotesLocalDS,
    private val imageStorageManager: ImageStorageManager,
) :
    INotesRepository {

    override fun observeAllNotes(): List<Note> = localDS.observeAllNotes()

    override suspend fun getNoteById(id: Long) = localDS.getNoteById(id)

    override suspend fun createNote(note: Note) = localDS.createNote(note)

    override suspend fun updateNote(note: Note) {
        val existing = localDS.getNoteById(note.id)
        localDS.updateNote(note)

        val oldFilename = existing?.imageFilename
        val newFilename = note.imageFilename

        if (oldFilename != null && oldFilename != newFilename) {
            val count = localDS.countNotesReferencingImage(oldFilename)
            if (count == 0) imageStorageManager.deleteImage(oldFilename)
        }
    }

    override suspend fun deleteNote(id: Long) {
        val note = localDS.getNoteById(id) ?: return
        localDS.deleteNote(id)

        note.imageFilename?.let { filename ->
            val count = localDS.countNotesReferencingImage(filename)
            if (count == 0) imageStorageManager.deleteImage(filename)
        }
    }
}