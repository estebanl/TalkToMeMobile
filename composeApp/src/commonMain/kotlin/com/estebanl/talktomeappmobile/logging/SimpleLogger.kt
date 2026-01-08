package com.estebanl.talktomeappmobile.logging

/**
 * Very small logger suitable for debug/common use. Uses println/System.err.
 */
class SimpleLogger(private val minLevel: LogLevel = LogLevel.DEBUG) : Logger {
    private fun shouldLog(level: LogLevel) = level.ordinal >= minLevel.ordinal

    override fun d(tag: String, message: String) {
        if (!shouldLog(LogLevel.DEBUG)) return
        println("D/$tag: $message")
    }

    override fun i(tag: String, message: String) {
        if (!shouldLog(LogLevel.INFO)) return
        println("I/$tag: $message")
    }

    override fun w(tag: String, message: String, t: Throwable?) {
        if (!shouldLog(LogLevel.WARN)) return
        println("W/$tag: $message ${t?.stackTraceToString() ?: ""}")
    }

    override fun e(tag: String, message: String, t: Throwable?) {
        if (!shouldLog(LogLevel.ERROR)) return
        println("E/$tag: $message ${t?.stackTraceToString() ?: ""}")
    }
}
