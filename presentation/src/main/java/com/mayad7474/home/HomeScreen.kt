package com.mayad7474.home

import android.text.format.DateFormat
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.mayad7474.design.R
import com.mayad7474.domain.model.Note
import com.mayad7474.extensions.ObserveAsState
import com.mayad7474.theme.AppGradient
import com.mayad7474.theme.AppTheme
import com.mayad7474.theme.Orientation
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(viewmodel: HomeVM, onNext: (Long?) -> Unit) {
    val state = viewmodel.viewState.collectAsStateWithLifecycle().value
    val snackBarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val dimens = AppTheme.dimens

    LaunchedEffect(Unit) {
        viewmodel.sendIntent(HomeIntent.LoadNotes)
    }

    ObserveAsState(viewmodel.eventFlow) { event ->
        when (event) {
            is HomeEvents.Next -> onNext(event.noteId)
            is HomeEvents.Failure -> scope.launch {
                snackBarHostState.showSnackbar("Error: ${event.exception.message ?: "unknown"}")
            }
        }
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(dimens.extraMassive.minus(dimens.large))
                    .background(AppGradient)
            ) {
                TopAppBar(
                    title = {
                        Text(
                            "EBE - Notes",
                            color = Color.White,
                            style = MaterialTheme.typography.titleSmall
                        )
                    },
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent),
                )
            }
        },
        floatingActionButton = {
            Box(modifier = Modifier.navigationBarsPadding()) {
                CreateNoteFAB { onNext(null) }
            }
        }
    ) { padding ->
        HomeScreenCore(
            state = state,
            onNext = { viewmodel.sendIntent(HomeIntent.CreateOrUpdateNote(it)) },
            modifier = Modifier.padding(padding)
        )
    }
}

@Composable
private fun CreateNoteFAB(onNext: () -> Unit) {
    val dimens = AppTheme.dimens

    val shape = RoundedCornerShape(dimens.extraLarge)
    val interactionSource = remember { MutableInteractionSource() }

    Row(
        modifier = Modifier
            .shadow(dimens.small, shape = shape)
            .background(brush = AppGradient, shape = shape)
            .clickable(
                interactionSource = interactionSource,
                indication = LocalIndication.current
            ) { onNext() }
            .padding(horizontal = dimens.smallMedium, vertical = dimens.small),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(dimens.small)
    ) {
        Icon(
            imageVector = Icons.Default.Add,
            contentDescription = "Create note",
            tint = Color.White,
            modifier = Modifier.size(dimens.medium)
        )

        Text(
            text = "Create note",
            color = Color.White,
            style = MaterialTheme.typography.bodyMedium
        )
    }
}

@Composable
private fun HomeScreenCore(
    state: HomeUiState,
    onNext: (Long?) -> Unit,
    modifier: Modifier = Modifier,
) {
    val dimens = AppTheme.dimens
    val columns = if (AppTheme.orientation == Orientation.Landscape) 2 else 1
    if (state.isLoading) {
        Box(modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }
        return
    }

    if (state.notes.isEmpty()) {
        Box(modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("No notes yet", style = MaterialTheme.typography.bodyLarge)
                Spacer(Modifier.height(dimens.small))
                Text("Tap + to create your first note", style = MaterialTheme.typography.bodyMedium)
            }
        }
        return
    }

    LazyVerticalGrid(
        columns = GridCells.Fixed(columns),
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(dimens.small.plus(dimens.extraSmall))
    ) {
        items(state.notes, key = { it.id }) { note ->
            NoteItem(
                note = note,
                onClick = { onNext(note.id) },
                modifier = Modifier.padding(dimens.small)
            )
        }
    }
}

@Composable
private fun NoteItem(note: Note, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val dimens = AppTheme.dimens

    Card(
        onClick = onClick,
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(vertical = dimens.extraSmall, horizontal = dimens.small),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = note.title.ifBlank { note.content.take(15) },
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    fontWeight = FontWeight.SemiBold,
                    style = MaterialTheme.typography.bodyMedium
                )
                Spacer(modifier = Modifier.height(dimens.extraSmall))
                Text(
                    text = "Modified ${
                        DateFormat.format(
                            "dd MMM yyyy • HH:mm",
                            note.lastModifiedAt
                        )
                    }",
                    style = MaterialTheme.typography.bodySmall
                )
            }

            if (note.imageFilename != null) {
                Icon(
                    painter = painterResource(id = R.drawable.gallery),
                    contentDescription = "has image",
                    modifier = Modifier.size(dimens.medium)
                )
                Spacer(modifier = Modifier.width(dimens.small))
            }

        }
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
private fun Preview() {
    HomeScreenCore(
        state = HomeUiState(
            notes = listOf(
                Note(
                    id = 1,
                    title = "Title",
                    content = "Content",
                    lastModifiedAt = System.currentTimeMillis() - 3600_000,
                    imageFilename = null
                )
            )
        ), onNext = {}
    )
}