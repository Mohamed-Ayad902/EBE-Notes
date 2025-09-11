package com.mayad7474.domain.interactors

import com.mayad7474.core.exceptions.NotesExceptions
import com.mayad7474.core.interactors.LocalUseCase
import com.mayad7474.domain.model.Note
import com.mayad7474.domain.repository.INotesRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

class GetNoteByIdUseCase(private val repo: INotesRepository) : LocalUseCase<Note?, Long>() {
    override fun executeLocalDS(body: Long?): Flow<Note?> = flow {
        if (body == null || body == -1L) throw NotesExceptions.ValidationException(
            Long::class,
            "Note ID cannot be null or -1"
        )

        emit(repo.getNoteById(body))
    }
}