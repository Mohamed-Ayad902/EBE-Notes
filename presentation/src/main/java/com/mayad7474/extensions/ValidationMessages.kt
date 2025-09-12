package com.mayad7474.extensions

import com.mayad7474.core.validation.ValidationErrorCode
import com.mayad7474.core.validation.ValidationResult
import com.mayad7474.design.R

fun ValidationResult.toStringRes(): Int? {
    return when (this) {
        is ValidationResult.Valid -> null
        is ValidationResult.Invalid -> when (this.code) {
            ValidationErrorCode.EMPTY -> R.string.error_field_empty
            ValidationErrorCode.TOO_LONG -> R.string.error_field_too_long
            ValidationErrorCode.IMAGE_TOO_LARGE -> R.string.error_image_too_large
            ValidationErrorCode.IMAGE_NOT_SUPPORTED -> R.string.error_image_unsupported
        }
    }
}