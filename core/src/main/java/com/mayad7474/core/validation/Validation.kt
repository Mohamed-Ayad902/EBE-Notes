package com.mayad7474.core.validation

/** Marker for generic form fields. Useful for type-specific validator dispatch. */
interface FieldType

/** Special marker for image fields (attachments) */
interface ImageFieldType

data class FormField<T>(val value: T, val result: ValidationResult = ValidationResult.Valid)

sealed interface ValidationResult {
    data object Valid : ValidationResult

    data class Invalid(
        val code: ValidationErrorCode,
        val params: List<Any> = emptyList()
    ) : ValidationResult
}

enum class ValidationErrorCode {
    EMPTY,
    TOO_LONG,
    IMAGE_TOO_LARGE,
    IMAGE_NOT_SUPPORTED,
}