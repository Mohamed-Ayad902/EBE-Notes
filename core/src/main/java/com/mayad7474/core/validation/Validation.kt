package com.mayad7474.core.validation

interface FieldType

data class FormField<T>(val value: T, val result: ValidationResult = ValidationResult.Valid)

sealed interface ValidationResult {
    data object Valid : ValidationResult;
    data class Invalid(val reason: String) : ValidationResult
}