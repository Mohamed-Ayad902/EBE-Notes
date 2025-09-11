package com.mayad7474.data.mapper

import com.mayad7474.core.IMapper
import com.mayad7474.data.local.room.NoteEntity
import com.mayad7474.domain.model.Note

internal object NoteMapper : IMapper<NoteEntity, Note> {
    override fun mapToDomain(entity: NoteEntity) = Note(
        id = entity.id,
        title = entity.title,
        content = entity.content,
        lastModifiedAt = entity.lastModifiedAt,
        imageFilename = entity.imageFilename
    )

    override fun mapToEntity(domain: Note) = NoteEntity(
        id = domain.id,
        title = domain.title,
        content = domain.content,
        lastModifiedAt = domain.lastModifiedAt,
        imageFilename = domain.imageFilename
    )
}