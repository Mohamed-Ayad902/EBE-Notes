package com.mayad7474.core.exceptions

import kotlin.reflect.KClass

sealed class NotesExceptions(
    message: String? = null,
    cause: Throwable? = null,
) : Exception(message, cause) {

    class ValidationException(clazz: KClass<*>, message: String? = null) :
        NotesExceptions(StringBuilder("There is missing input for this class: ${clazz.simpleName}").apply {
            message?.let { append(", message: $message") }
        }.toString())

    class StorageException(
        message: String? = null,
        cause: Throwable? = null,
    ) : NotesExceptions(message, cause)

    class NotFoundException(message: String? = null) : NotesExceptions(message)

    data class Unknown(override val message: String?) : NotesExceptions(message)
}