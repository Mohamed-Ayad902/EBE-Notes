package com.mayad7474.domain.interactors

import com.mayad7474.core.exceptions.NotesExceptions
import com.mayad7474.core.interactors.LocalUseCase
import com.mayad7474.domain.model.Note
import com.mayad7474.domain.model.UpdateNoteRequest
import com.mayad7474.domain.repository.INotesRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

class UpdateNoteUseCase(private val repo: INotesRepository) :
    LocalUseCase<Unit, UpdateNoteRequest>() {
    override fun executeLocalDS(body: UpdateNoteRequest?): Flow<Unit> = flow {
        if (body == null || body.isInitialState()) throw NotesExceptions.ValidationException(Note::class)

        emit(repo.updateNote(body))
    }
}