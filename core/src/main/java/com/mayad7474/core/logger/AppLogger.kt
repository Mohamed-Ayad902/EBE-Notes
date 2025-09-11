package com.mayad7474.core.logger

/**
 * Global logger holder used for code that cannot receive injected Logger
 */
object AppLogger {
    @Volatile     // volatile so writes are visible across threads
    private var _logger: ILogger? = null

    // Lazily created fallback logger only instantiated if needed
    private val fallback: ILogger by lazy { ConsoleLogger() }

    fun install(logger: ILogger) { _logger = logger }

    fun uninstall() { _logger = null }

    private fun logger(): ILogger = _logger ?: fallback

    fun d(tag: String, message: String) = logger().d(tag, message)
    fun i(tag: String, message: String) = logger().i(tag, message)
    fun w(tag: String, message: String, throwable: Throwable? = null) = logger().w(tag, message, throwable)
    fun e(tag: String, message: String, throwable: Throwable? = null) = logger().e(tag, message, throwable)
}
