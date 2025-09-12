package com.mayad7474.domain.model

import com.mayad7474.core.validation.IRequestValidation

data class UpdateNoteRequest(
    val id: Long,
    val title: String,
    val content: String,
    val newImageUriString: String? = null,
    val imageChanged: Boolean = false,
    val removeImage: Boolean = false,
) : IRequestValidation {
    override fun isInitialState() =
        id == 0L && title.isEmpty() && content.isEmpty() && newImageUriString == null && !imageChanged && !removeImage
}
