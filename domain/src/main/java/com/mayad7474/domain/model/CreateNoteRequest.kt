package com.mayad7474.domain.model

import com.mayad7474.core.validation.IRequestValidation

data class CreateNoteRequest(
    val title: String,
    val content: String,
    val imageUriString: String? = null,
) : IRequestValidation {
    override fun isInitialState() = title.isEmpty() && content.isEmpty() && imageUriString == null
}