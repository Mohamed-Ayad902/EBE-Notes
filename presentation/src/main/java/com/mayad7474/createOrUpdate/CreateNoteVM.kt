package com.mayad7474.createOrUpdate

import android.net.Uri
import androidx.lifecycle.viewModelScope
import com.mayad7474.base.BaseViewModel
import com.mayad7474.core.Resource
import com.mayad7474.core.exceptions.NotesExceptions
import com.mayad7474.core.validation.FormField
import com.mayad7474.core.validation.NoteValidators
import com.mayad7474.core.validation.ValidationResult.Valid
import com.mayad7474.createOrUpdate.CreateNoteFields.CONTENT
import com.mayad7474.createOrUpdate.CreateNoteFields.TITLE
import com.mayad7474.domain.interactors.CreateNoteUseCase
import com.mayad7474.domain.interactors.DeleteNoteUseCase
import com.mayad7474.domain.interactors.GetImageUriUseCase
import com.mayad7474.domain.interactors.GetNoteByIdUseCase
import com.mayad7474.domain.interactors.UpdateNoteUseCase
import com.mayad7474.domain.model.CreateNoteRequest
import com.mayad7474.domain.model.UpdateNoteRequest
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class CreateNoteVM @Inject constructor(
    private val getImageUriUseCase: GetImageUriUseCase,
    private val getNoteByIdUseCase: GetNoteByIdUseCase,
    private val deleteNoteUseCase: DeleteNoteUseCase,
    private val updateNoteUseCase: UpdateNoteUseCase,
    private val createNoteUseCase: CreateNoteUseCase,
) : BaseViewModel<AddUpdateState, AddUpdateEvent, AddUpdateIntent>(AddUpdateState()) {

    override fun handleIntent(intent: AddUpdateIntent) {
        when (intent) {
            AddUpdateIntent.Save -> {
                val state = viewState.value
                if (state.noteId != null && state.noteId > 0L) updateNote()
                else createNote()
            }

            AddUpdateIntent.Delete -> deleteCurrentNote()
            AddUpdateIntent.RemoveImage -> setState(
                viewState.value.copy(
                    image = FormField(null),
                    imageChanged = true
                )
            )

            is AddUpdateIntent.UpdateText -> {
                when (intent.fieldType) {
                    TITLE -> setState(viewState.value.copy(title = FormField(intent.value)))
                    CONTENT -> setState(
                        viewState.value.copy(
                            content = FormField(
                                intent.value,
                                result = NoteValidators.validateContent(intent.value)
                            )
                        )
                    )
                }
            }

            is AddUpdateIntent.UpdateImage -> {
                when (intent.imageFieldType) {
                    NoteImages.CONTENT -> setState(
                        viewState.value.copy(
                            image = FormField(intent.image),
                            imageChanged = true
                        )
                    )
                }
            }


            is AddUpdateIntent.GetNote -> getNote(intent.id)
        }
    }

    private fun updateNote() {
        val state = viewState.value
        val imageUriString = state.image.value?.toString()
        if (state.noteId == null) return

        if (validateNote().not()) return

        val req = UpdateNoteRequest(
            id = state.noteId,
            title = state.title.value.trim(),
            content = state.content.value.trim(),
            newImageUriString = imageUriString,
            imageChanged = state.imageChanged,
            removeImage = state.image.value == null && state.imageChanged
        )

        updateNoteUseCase.invoke(viewModelScope, req) { resource ->
            when (resource) {
                is Resource.Progress -> setState(viewState.value.copy(isLoading = resource.loading))
                is Resource.Success -> sendEvent(AddUpdateEvent.Saved(req.id))
                is Resource.Failure -> sendEvent(AddUpdateEvent.Failure(resource.exception))
            }
        }
    }

    private fun createNote() {
        val state = viewState.value
        val imageUriString = state.image.value?.toString()
        if (state.noteId != null && state.noteId > 0L) return

        if (validateNote().not()) return

        val req = CreateNoteRequest(
            title = state.title.value.trim(),
            content = state.content.value.trim(),
            imageUriString = imageUriString
        )

        createNoteUseCase.invoke(viewModelScope, req) {
            when (it) {
                is Resource.Progress -> setState(viewState.value.copy(isLoading = it.loading))
                is Resource.Success -> {
                    val newId = it.model
                    setState(viewState.value.copy(noteId = newId))
                    sendEvent(AddUpdateEvent.Saved(newId))
                }

                is Resource.Failure -> sendEvent(AddUpdateEvent.Failure(it.exception))
            }
        }
    }

    private fun validateNote(): Boolean {
        val updatedState = viewState.value.copy(
            content = viewState.value.content.copy(result = NoteValidators.validateContent(viewState.value.content.value)),
            image = viewState.value.image.copy(result = NoteValidators.validateImage()),
        )

        val isValid = updatedState.content.result == Valid && updatedState.image.result == Valid
        if (isValid.not()) setState(updatedState)

        return isValid
    }

//    private var noteLoaded: Boolean = false

    private fun getNote(noteId: Long?) {
        if (noteId == null || noteId <= 0L) return

//        if (noteLoaded) return
        getNoteByIdUseCase.invoke(viewModelScope, noteId) {
            when (it) {
                is Resource.Progress -> setState(viewState.value.copy(isLoading = it.loading))
                is Resource.Success -> {
                    val note = it.model
                    if (note != null) {
                        setState(
                            viewState.value.copy(
                                noteId = note.id,
                                title = FormField(note.title),
                                content = FormField(note.content),
                                image = FormField(null),
                                imageChanged = false,
                                isLoading = true
                            )
                        )

                        note.imageFilename?.let { path -> resolveImage(path) }

                    } else sendEvent(AddUpdateEvent.Failure(NotesExceptions.NotFoundException("Note not found")))

//                    noteLoaded = true
                }

                is Resource.Failure -> sendEvent(AddUpdateEvent.Failure(it.exception))
            }
        }
    }

    private fun resolveImage(filePath: String) =
        getImageUriUseCase.invoke(viewModelScope, filePath) {
            when (it) {
                is Resource.Failure -> sendEvent(AddUpdateEvent.Failure(it.exception))
                is Resource.Progress -> setState(viewState.value.copy(isLoading = it.loading))
                is Resource.Success ->
                    setState(
                        viewState.value.copy(
                            image = FormField(Uri.parse(it.model)),
                            imageChanged = false,
                        )
                    )
            }
        }

    private fun deleteCurrentNote() {
        val id = viewState.value.noteId
        deleteNoteUseCase.invoke(viewModelScope, id) { resource ->
            when (resource) {
                is Resource.Progress -> setState(viewState.value.copy(isLoading = resource.loading))
                is Resource.Success -> sendEvent(AddUpdateEvent.Deleted)
                is Resource.Failure -> sendEvent(AddUpdateEvent.Failure(resource.exception))
            }
        }
    }
}