package com.mayad7474.domain.interactors

import com.mayad7474.core.exceptions.NotesExceptions
import com.mayad7474.core.interactors.LocalUseCase
import com.mayad7474.domain.repository.INotesRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

class GetImageUriUseCase(private val repo: INotesRepository) : LocalUseCase<String, String>() {
    override fun executeLocalDS(body: String?): Flow<String> = flow {
        if (body.isNullOrEmpty()) throw NotesExceptions.ValidationException(
            String::class,
            "please pass the correct image path"
        )

        repo.getImageContentUriString(body)?.let { emit(it) }
    }
}