package com.mayad7474.data.repository

import android.net.Uri
import com.mayad7474.data.utils.ImageStorageManager
import com.mayad7474.domain.model.CreateNoteRequest
import com.mayad7474.domain.model.Note
import com.mayad7474.domain.model.UpdateNoteRequest
import com.mayad7474.domain.repository.INotesLocalDS
import com.mayad7474.domain.repository.INotesRepository
import javax.inject.Inject

internal class NoteRepositoryImpl @Inject constructor(
    private val localDS: INotesLocalDS,
    private val imageStorageManager: ImageStorageManager,
) : INotesRepository {

    override fun observeAllNotes(): List<Note> = localDS.observeAllNotes()

    override suspend fun getNoteById(id: Long) = localDS.getNoteById(id)

    override suspend fun createNote(request: CreateNoteRequest): Long {
        val filename: String? = request.imageUriString?.let { uriStr ->
            val uri = Uri.parse(uriStr)
            imageStorageManager.copyFromUri(uri)
        }

        val now = System.currentTimeMillis()
        val note = Note(
            id = 0L,
            title = request.title,
            content = request.content,
            lastModifiedAt = now,
            imageFilename = filename
        )

        return localDS.createNote(note)
    }

    override suspend fun updateNote(request: UpdateNoteRequest) {
        val existingNote = localDS.getNoteById(request.id) ?: return

        val oldFilename = existingNote.imageFilename
        val newFilename: String?

        if (request.imageChanged) {
            if (request.newImageUriString != null) {
                val uri = Uri.parse(request.newImageUriString)
                newFilename = imageStorageManager.copyFromUri(uri)
            } else if (request.removeImage) {
                newFilename = null
            } else {
                newFilename = oldFilename
            }
        } else {
            newFilename = oldFilename
        }

        val updated = Note(
            id = request.id,
            title = request.title,
            content = request.content,
            lastModifiedAt = System.currentTimeMillis(),
            imageFilename = newFilename
        )

        localDS.updateNote(updated)

        if (oldFilename != null && oldFilename != newFilename) {
            val count = localDS.countNotesReferencingImage(oldFilename)
            if (count == 0) {
                imageStorageManager.deleteImage(oldFilename)
            }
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

    override suspend fun getImageContentUriString(filename: String): String? {
        try {
            val file = imageStorageManager.getImageFile(filename)
            if (!file.exists()) return null
            val contentUri = imageStorageManager.getContentUriForFile(filename)
            return contentUri.toString()
        } catch (t: Throwable) {
            return null
        }
    }
}