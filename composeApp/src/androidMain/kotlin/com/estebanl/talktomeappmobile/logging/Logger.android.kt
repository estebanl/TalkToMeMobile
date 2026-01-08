package com.estebanl.talktomeappmobile.logging

import android.util.Log

actual fun platformLogger(minLevel: LogLevel): Logger = object : Logger {
    private fun shouldLog(level: LogLevel) = level.ordinal >= minLevel.ordinal

    override fun d(tag: String, message: String) {
        if (!shouldLog(LogLevel.DEBUG)) return
        Log.d(tag, message)
    }

    override fun i(tag: String, message: String) {
        if (!shouldLog(LogLevel.INFO)) return
        Log.i(tag, message)
    }

    override fun w(tag: String, message: String, t: Throwable?) {
        if (!shouldLog(LogLevel.WARN)) return
        Log.w(tag, message, t)
    }

    override fun e(tag: String, message: String, t: Throwable?) {
        if (!shouldLog(LogLevel.ERROR)) return
        Log.e(tag, message, t)
    }
}
