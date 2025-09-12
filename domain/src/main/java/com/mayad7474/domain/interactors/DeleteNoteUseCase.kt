package com.mayad7474.domain.interactors

import com.mayad7474.core.exceptions.NotesExceptions
import com.mayad7474.core.interactors.LocalUseCase
import com.mayad7474.domain.repository.INotesRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

class DeleteNoteUseCase(private val repo: INotesRepository) : LocalUseCase<Unit, Long>() {
    override fun executeLocalDS(body: Long?): Flow<Unit> = flow {
        if (body == null || body == -1L || body == 0L) throw NotesExceptions.ValidationException(
            Long::class,
            "Note ID cannot be null or -1 or 0"
        )
        emit(repo.deleteNote(body))
    }
}