package com.mayad7474.createOrUpdate

import android.net.Uri
import com.mayad7474.base.Event
import com.mayad7474.base.Intent
import com.mayad7474.base.State
import com.mayad7474.core.exceptions.NotesExceptions
import com.mayad7474.core.validation.FieldType
import com.mayad7474.core.validation.FormField
import com.mayad7474.core.validation.ImageFieldType

sealed interface AddUpdateIntent : Intent {
    data object Save : AddUpdateIntent
    data object Delete : AddUpdateIntent
    data object RemoveImage : AddUpdateIntent
    data class GetNote(val id: Long) : AddUpdateIntent
    data class UpdateText(val fieldType: CreateNoteFields, val value: String) : AddUpdateIntent
    data class UpdateImage(val imageFieldType: ImageFieldType, val image: Uri?) : AddUpdateIntent
}

enum class CreateNoteFields : FieldType {
    TITLE,
    CONTENT,
}

enum class NoteImages : ImageFieldType {
    CONTENT
}

sealed interface AddUpdateEvent : Event {
    data class Saved(val id: Long) : AddUpdateEvent
    data class Failure(val exception: NotesExceptions) : AddUpdateEvent
    data object Deleted : AddUpdateEvent
}

data class AddUpdateState(
    val noteId: Long? = null,
    val title: FormField<String> = FormField(""),
    val content: FormField<String> = FormField(""),
    val image: FormField<Uri?> = FormField(null),
    val isLoading: Boolean = false,
    val imageChanged: Boolean = false,
) : State