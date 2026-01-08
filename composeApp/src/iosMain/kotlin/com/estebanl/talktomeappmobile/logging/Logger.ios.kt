package com.estebanl.talktomeappmobile.logging

import platform.Foundation.NSLog

actual fun platformLogger(minLevel: LogLevel): Logger = object : Logger {
    private fun shouldLog(level: LogLevel) = level.ordinal >= minLevel.ordinal

    override fun d(tag: String, message: String) {
        if (!shouldLog(LogLevel.DEBUG)) return
        NSLog("D/%@: %@", tag, message)
    }

    override fun i(tag: String, message: String) {
        if (!shouldLog(LogLevel.INFO)) return
        NSLog("I/%@: %@", tag, message)
    }

    override fun w(tag: String, message: String, t: Throwable?) {
        if (!shouldLog(LogLevel.WARN)) return
        NSLog("W/%@: %@ %@", tag, message, t?.message ?: "")
    }

    override fun e(tag: String, message: String, t: Throwable?) {
        if (!shouldLog(LogLevel.ERROR)) return
        NSLog("E/%@: %@ %@", tag, message, t?.message ?: "")
    }
}
