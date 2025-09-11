package com.mayad7474.domain.model

import com.mayad7474.core.validation.IRequestValidation

data class Note(
    val id: Long,
    val title: String,
    val content: String,
    val lastModifiedAt: Long,
    val imageFilename: String?,
) : IRequestValidation {

    override fun isInitialState() = true

}