package com.mayad7474.createOrUpdate

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.core.content.FileProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.mayad7474.design.R
import com.mayad7474.extensions.ObserveAsState
import com.mayad7474.extensions.toStringRes
import com.mayad7474.theme.AppGradient
import com.mayad7474.theme.AppTheme
import com.mayad7474.theme.Orientation
import kotlinx.coroutines.launch
import java.io.File

@Composable
fun AddUpdateNoteScreen(
    viewModel: CreateNoteVM,
    noteId: Long?,
    onNavigateUp: () -> Unit,
) {
    val context = LocalContext.current
    val authority = "${context.packageName}.fileprovider"
    val state = viewModel.viewState.collectAsStateWithLifecycle().value
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val (showDeleteConfirm, setShowDeleteConfirm) = remember { mutableStateOf(false) }
    val requested = rememberSaveable(noteId) { mutableStateOf(false) }

    ObserveAsState(viewModel.eventFlow) {
        when (it) {
            AddUpdateEvent.Deleted -> onNavigateUp()
            is AddUpdateEvent.Failure -> scope.launch {
                snackbarHostState.showSnackbar(
                    message = "${it.exception.message}",
                    actionLabel = context.getString(R.string.dismiss)
                )
            }

            is AddUpdateEvent.Saved -> onNavigateUp()
        }
    }

    LaunchedEffect(noteId) {
        if (!requested.value) {
            noteId?.let {
                viewModel.sendIntent(AddUpdateIntent.GetNote(it))
                requested.value = true
            }
        }
    }

    val cameraTempFile = remember { mutableStateOf<File?>(null) }
    val takePictureLauncher =
        rememberLauncherForActivityResult(ActivityResultContracts.TakePicture()) { success ->
            if (success) {
                cameraTempFile.value?.let { file ->
                    val uri = FileProvider.getUriForFile(context, authority, file)
                    viewModel.sendIntent(AddUpdateIntent.UpdateImage(NoteImages.CONTENT, uri))
                }
            } else {
                cameraTempFile.value?.delete()
                cameraTempFile.value = null
            }
        }

    val pickVisualMediaLauncher =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
                uri?.let {
                    viewModel.sendIntent(
                        AddUpdateIntent.UpdateImage(
                            NoteImages.CONTENT,
                            it
                        )
                    )
                }
            }
        } else null

    val openDocumentLauncher =
        rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
            uri?.let {
                try {
                    context.contentResolver.takePersistableUriPermission(
                        it,
                        Intent.FLAG_GRANT_READ_URI_PERMISSION
                    )
                } catch (_: Throwable) {
                }
                viewModel.sendIntent(AddUpdateIntent.UpdateImage(NoteImages.CONTENT, it))
            }
        }

    Scaffold(Modifier.fillMaxSize(),
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) }
    ) { padding ->
        Column(
            Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(
                    bottom = padding.calculateBottomPadding(),
                    start = padding.calculateStartPadding(LayoutDirection.Ltr),
                    end = padding.calculateEndPadding(LayoutDirection.Ltr)
                )
        ) {
            AddUpdateTopBar(
                noteId = noteId,
                onSave = { viewModel.sendIntent(AddUpdateIntent.Save) },
                onDeleteConfirm = { setShowDeleteConfirm(true) },
                onCancel = onNavigateUp
            )

            AddUpdateContent(
                state = state,
                onTitleChanged = {
                    viewModel.sendIntent(
                        AddUpdateIntent.UpdateText(
                            CreateNoteFields.TITLE,
                            it
                        )
                    )
                },
                onContentChanged = {
                    viewModel.sendIntent(
                        AddUpdateIntent.UpdateText(
                            CreateNoteFields.CONTENT,
                            it
                        )
                    )
                },
                onRemoveImage = { viewModel.sendIntent(AddUpdateIntent.RemoveImage) },

                onTakePhoto = {
                    val temp = createTempImageFile(context)
                    cameraTempFile.value = temp
                    val uri = FileProvider.getUriForFile(context, authority, temp)
                    takePictureLauncher.launch(uri)
                },
                onPickGallery = {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && pickVisualMediaLauncher != null) {
                        pickVisualMediaLauncher.launch(
                            PickVisualMediaRequest(
                                ActivityResultContracts.PickVisualMedia.ImageOnly
                            )
                        )
                    } else {
                        openDocumentLauncher.launch(arrayOf("image/*"))
                    }
                },
                modifier = Modifier.weight(1f)
            )

        }

        if (state.isLoading) Box(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.45f)),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator()
        }

        if (showDeleteConfirm) {
            ConfirmDeleteDialog(
                onDismiss = { setShowDeleteConfirm(false) },
                onConfirm = {
                    setShowDeleteConfirm(false)
                    viewModel.sendIntent(AddUpdateIntent.Delete)
                    onNavigateUp()
                }
            )
        }
    }
}


@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AddUpdateTopBar(
    noteId: Long?,
    onSave: () -> Unit,
    onDeleteConfirm: () -> Unit,
    onCancel: () -> Unit,
) {
    val dimens = AppTheme.dimens
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(dimens.extraMassive.minus(dimens.large))
            .background(AppGradient)
    ) {
        TopAppBar(
            title = {
                Text(
                    text = stringResource(if (noteId == null) R.string.create_note else R.string.edit_note),
                    color = Color.White,
                    style = MaterialTheme.typography.titleSmall
                )
            },
            actions = {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(dimens.small)
                ) {
                    if (noteId != null && noteId > 0L) {
                        ActionButton(
                            icon = {
                                Icon(
                                    Icons.Default.Delete,
                                    contentDescription = stringResource(R.string.delete),
                                    tint = Color.Black
                                )
                            },
                            onClick = onDeleteConfirm
                        )
                    }
                    ActionButton(
                        icon = {
                            Icon(
                                painter = painterResource(R.drawable.done),
                                contentDescription = stringResource(R.string.done),
                                tint = Color.Black
                            )
                        },
                        onClick = onSave
                    )
                    ActionButton(
                        icon = {
                            Icon(
                                Icons.Default.Close,
                                contentDescription = stringResource(R.string.cancel),
                                tint = Color.Black
                            )
                        },
                        onClick = onCancel
                    )
                }
            },
            colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent),
        )
    }
}

@Composable
private fun ActionButton(
    icon: @Composable () -> Unit,
    onClick: () -> Unit,
) {
    val dimens = AppTheme.dimens
    IconButton(
        onClick = onClick,
        modifier = Modifier
            .size(dimens.mediumLarge)
            .clip(RoundedCornerShape(dimens.small))
            .background(Color.White)
            .padding(dimens.small / 2)
    ) {
        icon()
    }
}


@Composable
private fun AddUpdateContent(
    state: AddUpdateState,
    onTitleChanged: (String) -> Unit,
    onContentChanged: (String) -> Unit,
    onRemoveImage: () -> Unit,
    onTakePhoto: () -> Unit,
    onPickGallery: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val dimens = AppTheme.dimens

    if (AppTheme.orientation == Orientation.Portrait) {
        Column(
            modifier = modifier
                .verticalScroll(rememberScrollState())
                .padding(dimens.small)
        ) {
            TextField(
                value = state.title.value,
                onValueChange = onTitleChanged,
                placeholder = { Text(stringResource(R.string.title_optional)) },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                shape = RoundedCornerShape(dimens.small),
                colors = TextFieldDefaults.colors(
                    unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                    focusedContainerColor = MaterialTheme.colorScheme.surface,
                    unfocusedIndicatorColor = Color.Transparent,
                    focusedIndicatorColor = Color.Transparent,
                )
            )

            Spacer(modifier = Modifier.height(dimens.smallMedium))

            TextField(
                value = state.content.value,
                onValueChange = onContentChanged,
                placeholder = { Text(stringResource(R.string.content)) },
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = dimens.unexpected * 2, max = dimens.unexpected * 5),
                shape = RoundedCornerShape(dimens.small),
                colors = TextFieldDefaults.colors(
                    unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                    focusedContainerColor = MaterialTheme.colorScheme.surface,
                    unfocusedIndicatorColor = Color.Transparent,
                    focusedIndicatorColor = Color.Transparent,
                )
            )

            val validationTextError = state.content.result.toStringRes()
            if (validationTextError != null) {
                Text(
                    text = stringResource(validationTextError),
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier.padding(top = dimens.extraSmall)
                )
            }

            Spacer(modifier = Modifier.height(dimens.small))

            FullWidthImage(
                imageUri = state.image.value,
                onRemoveImage = onRemoveImage,
                onTakePhoto = onTakePhoto,
                onPickGallery = onPickGallery,
            )
        }
    } else {
        Row(
            modifier = modifier
                .fillMaxSize()
                .padding(dimens.small)
        ) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .verticalScroll(rememberScrollState())
                    .padding(end = dimens.small)
            ) {
                TextField(
                    value = state.title.value,
                    onValueChange = onTitleChanged,
                    placeholder = { Text(stringResource(R.string.title_optional)) },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    shape = RoundedCornerShape(dimens.small),
                    colors = TextFieldDefaults.colors(
                        unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                        focusedContainerColor = MaterialTheme.colorScheme.surface,
                        unfocusedIndicatorColor = Color.Transparent,
                        focusedIndicatorColor = Color.Transparent,
                    )
                )

                Spacer(modifier = Modifier.height(dimens.smallMedium))

                TextField(
                    value = state.content.value,
                    onValueChange = onContentChanged,
                    placeholder = { Text(stringResource(R.string.content)) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = dimens.unexpected * 2),
                    shape = RoundedCornerShape(dimens.small),
                    colors = TextFieldDefaults.colors(
                        unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                        focusedContainerColor = MaterialTheme.colorScheme.surface,
                        unfocusedIndicatorColor = Color.Transparent,
                        focusedIndicatorColor = Color.Transparent,
                    )
                )

                val validationTextError = state.content.result.toStringRes()
                if (validationTextError != null) {
                    Text(
                        text = stringResource(validationTextError),
                        color = MaterialTheme.colorScheme.error,
                        modifier = Modifier.padding(top = dimens.extraSmall)
                    )
                }
            }

            Box(
                modifier = Modifier
                    .weight(2f)
                    .fillMaxHeight()
                    .padding(start = dimens.small)
            ) {
                FullWidthImage(
                    imageUri = state.image.value,
                    onRemoveImage = onRemoveImage,
                    onTakePhoto = onTakePhoto,
                    onPickGallery = onPickGallery,
                )
            }
        }
    }
}


@Composable
private fun FullWidthImage(
    imageUri: Uri?,
    onRemoveImage: () -> Unit,
    onTakePhoto: () -> Unit,
    onPickGallery: () -> Unit,
) {
    val dimens = AppTheme.dimens
    val imageAspect = 16f / 9f

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(dimens.small))
    ) {
        if (imageUri != null) {
            AsyncImage(
                model = imageUri,
                contentDescription = stringResource(R.string.attached_image),
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(imageAspect),
                contentScale = ContentScale.Crop
            )
        } else {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(imageAspect)
                    .background(MaterialTheme.colorScheme.surfaceVariant),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        painter = painterResource(R.drawable.gallery),
                        contentDescription = stringResource(R.string.no_image_icon),
                        modifier = Modifier.size(dimens.large)
                    )
                    Spacer(modifier = Modifier.height(dimens.small))
                    Text(
                        text = stringResource(R.string.no_image_attached_select_either_from_camera_or_gallery),
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.fillMaxWidth(),
                        textAlign = TextAlign.Center
                    )
                }
            }
        }

        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .height(dimens.extraHuge)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color.Transparent,
                            MaterialTheme.colorScheme.background.copy(alpha = .9f)
                        )
                    )
                )
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.Center)
                    .padding(horizontal = dimens.small),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                ActionButton(
                    icon = {
                        Icon(
                            painter = painterResource(R.drawable.camera),
                            contentDescription = stringResource(R.string.take_photo),
                            tint = Color.Black
                        )
                    },
                    onClick = onTakePhoto
                )
                Spacer(modifier = Modifier.width(dimens.small))
                ActionButton(
                    icon = {
                        Icon(
                            painter = painterResource(R.drawable.gallery),
                            contentDescription = stringResource(R.string.pick_from_gallery),
                            tint = Color.Black
                        )
                    },
                    onClick = onPickGallery
                )
                Spacer(modifier = Modifier.width(dimens.small))
                if (imageUri != null)
                    ActionButton(
                        icon = {
                            Icon(
                                painterResource(R.drawable.delete),
                                contentDescription = stringResource(R.string.remove_image),
                                tint = Color.Black
                            )
                        },
                        onClick = onRemoveImage,
                    )
            }
        }
    }
}


@Composable
private fun ConfirmDeleteDialog(onDismiss: () -> Unit, onConfirm: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.delete_note)) },
        text = { Text(stringResource(R.string.are_you_sure_this_cannot_be_undone)) },
        confirmButton = {
            TextButton(onClick = onConfirm) { Text(stringResource(R.string.delete)) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(stringResource(R.string.cancel)) }
        }
    )
}

@Composable
private fun SpacerHeight(height: Dp) = Spacer(modifier = Modifier.height(height))

private fun createTempImageFile(context: Context): File =
    File.createTempFile("capture_", ".jpg", context.cacheDir)
        .apply { if (!exists()) createNewFile() }
