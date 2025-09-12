package com.mayad7474.home

import com.mayad7474.base.Event
import com.mayad7474.base.Intent
import com.mayad7474.base.State
import com.mayad7474.core.exceptions.NotesExceptions
import com.mayad7474.domain.model.Note

data class HomeUiState(
    val isLoading: Boolean = false,
    val notes: List<Note> = emptyList(),
) : State

sealed interface HomeEvents : Event {
    data class Failure(val exception: NotesExceptions) : HomeEvents
    data class Next(val noteId: Long?) : HomeEvents
}

sealed interface HomeIntent : Intent {
    data object LoadNotes : HomeIntent
    data class CreateOrUpdateNote(val noteId: Long?) : HomeIntent
}