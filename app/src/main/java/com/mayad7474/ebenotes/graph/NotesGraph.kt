package com.mayad7474.ebenotes.graph

import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import androidx.navigation.toRoute
import com.mayad7474.createOrUpdate.AddUpdateNoteScreen
import com.mayad7474.ebenotes.navigation.Screen
import com.mayad7474.home.HomeScreen

fun NavGraphBuilder.notesGraph(navController: NavController) {
    composable<Screen.Home> {
        HomeScreen(
            viewmodel = hiltViewModel(),
            onNext = { navController.navigate(Screen.CreateUpdateNote(it)) }
        )
    }
    composable<Screen.CreateUpdateNote> {
        val args = it.toRoute<Screen.CreateUpdateNote>()
        AddUpdateNoteScreen(
            viewModel = hiltViewModel(),
            noteId = args.noteId,
            onNavigateUp = { navController.navigateUp() }
        )
    }
}