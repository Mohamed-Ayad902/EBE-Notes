package com.mayad7474.core.exceptions

import com.mayad7474.core.logger.AppLogger
import com.mayad7474.core.validation.IRequestValidation
import java.io.IOException
import java.net.UnknownHostException
import java.util.concurrent.TimeoutException

/**
 * Convert any Throwable into NotesExceptions in a predictable way
 * Logging uses [AppLogger] which logs in abstract way,
 */
fun Throwable.toNotesException(): NotesExceptions {
    if (this is NotesExceptions) return this

    val mapped = when (this) {
        is IllegalArgumentException -> NotesExceptions.ValidationException(
            IRequestValidation::class,
            this.message
        )

        is java.io.FileNotFoundException -> NotesExceptions.NotFoundException(this.message)
        is UnknownHostException, is java.net.ConnectException, is IOException, is TimeoutException ->
            NotesExceptions.StorageException(this.message, this)

        else -> NotesExceptions.Unknown(this.message ?: this.toString())
    }

    AppLogger.e(
        "ErrorMapper",
        "Mapped ${this::class.java.simpleName} -> ${mapped::class.java.simpleName}",
        this
    )
    return mapped
}