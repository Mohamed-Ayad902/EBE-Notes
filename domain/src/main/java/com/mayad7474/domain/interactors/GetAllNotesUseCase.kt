package com.mayad7474.domain.interactors

import com.mayad7474.core.interactors.LocalUseCase
import com.mayad7474.domain.model.Note
import com.mayad7474.domain.repository.INotesRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

class GetAllNotesUseCase(private val repo: INotesRepository) : LocalUseCase<List<Note>, Unit>() {
    override fun executeLocalDS(body: Unit?): Flow<List<Note>> = flow {
        emit(repo.observeAllNotes())
    }
}