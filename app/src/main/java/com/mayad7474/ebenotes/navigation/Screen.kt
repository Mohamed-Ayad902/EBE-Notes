package com.mayad7474.ebenotes.navigation

import kotlinx.serialization.Serializable

sealed interface Screen {
    @Serializable
    data object Home : Screen

    @Serializable
    data class CreateUpdateNote(val noteId: Long?) : Screen
}