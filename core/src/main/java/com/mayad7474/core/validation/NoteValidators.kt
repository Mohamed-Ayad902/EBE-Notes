package com.mayad7474.core.validation

import com.mayad7474.core.validation.ValidationResult.Invalid

object NoteValidators {

    private const val TITLE_MAX = 200

    fun validateTitle(raw: String): ValidationResult {
        val text = raw.trim()
        if (raw.trim().isEmpty()) return Invalid(ValidationErrorCode.EMPTY)
        if (text.length > TITLE_MAX) return Invalid(ValidationErrorCode.TOO_LONG, listOf(TITLE_MAX))
        return ValidationResult.Valid
    }

    fun validateContent(raw: String): ValidationResult {
        val text = raw.trim()
        if (text.isEmpty()) return Invalid(ValidationErrorCode.EMPTY)
        return ValidationResult.Valid
    }

    fun validateImage(mimeType: String? = null, sizeBytes: Long? = null): ValidationResult {
        if (mimeType == null) return ValidationResult.Valid

        if (!listOf("image/jpeg", "image/png").contains(mimeType))
            return Invalid(ValidationErrorCode.IMAGE_NOT_SUPPORTED, listOf(mimeType))

        if (sizeBytes != null && sizeBytes > 5_000_000L)
            return Invalid(ValidationErrorCode.IMAGE_TOO_LARGE, listOf(5_000_000L))

        return ValidationResult.Valid
    }
}