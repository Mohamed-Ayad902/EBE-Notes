package com.mayad7474.home

import android.util.Log
import androidx.lifecycle.viewModelScope
import com.mayad7474.base.BaseViewModel
import com.mayad7474.core.Resource
import com.mayad7474.domain.interactors.GetAllNotesUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class HomeVM @Inject constructor(
    private val getAllNotesUseCase: GetAllNotesUseCase,
) : BaseViewModel<HomeUiState, HomeEvents, HomeIntent>(HomeUiState()) {

    override fun handleIntent(intent: HomeIntent) {
        when (intent) {
            HomeIntent.LoadNotes -> getNotes()
            is HomeIntent.CreateOrUpdateNote -> sendEvent(HomeEvents.Next(intent.noteId))
        }
    }

    private fun getNotes() = getAllNotesUseCase.invoke(viewModelScope) {
        when (it) {
            is Resource.Failure -> sendEvent(HomeEvents.Failure(it.exception))
            is Resource.Progress -> setState(viewState.value.copy(isLoading = it.loading))
            is Resource.Success -> {
                setState(viewState.value.copy(notes = it.model))
                Log.d("HomeVM", "getNotes: ${it.model}")
            }
        }
    }
}