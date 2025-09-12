package com.mayad7474.domain.interactors

import com.mayad7474.core.exceptions.NotesExceptions
import com.mayad7474.core.interactors.LocalUseCase
import com.mayad7474.domain.model.CreateNoteRequest
import com.mayad7474.domain.repository.INotesRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

class CreateNoteUseCase(private val repo: INotesRepository) : LocalUseCase<Long, CreateNoteRequest>() {
    override fun executeLocalDS(body: CreateNoteRequest?): Flow<Long> = flow {
        if (body == null || body.isInitialState()) throw NotesExceptions.ValidationException(CreateNoteRequest::class)

        emit(repo.createNote(body))
    }
}