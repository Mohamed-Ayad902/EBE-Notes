package com.mayad7474.data.repository

import com.mayad7474.data.local.room.NoteDao
import com.mayad7474.data.mapper.NoteMapper
import com.mayad7474.domain.model.Note
import com.mayad7474.domain.repository.INotesLocalDS
import javax.inject.Inject

internal class NoteLocalDSImpl @Inject constructor(private val dao: NoteDao) : INotesLocalDS {

    override fun observeAllNotes() =
        dao.observeAll().map { entity -> NoteMapper.mapToDomain(entity) }

    override suspend fun getNoteById(id: Long) =
        dao.getById(id)?.let { NoteMapper.mapToDomain(it) }

    override suspend fun createNote(note: Note): Long =
        dao.insert(NoteMapper.mapToEntity(note))

    override suspend fun updateNote(note: Note) =
        dao.update(NoteMapper.mapToEntity(note))

    override suspend fun deleteNote(id: Long) = dao.deleteById(id)

    override suspend fun countNotesReferencingImage(filename: String) =
        dao.countByImageFilename(filename)
}