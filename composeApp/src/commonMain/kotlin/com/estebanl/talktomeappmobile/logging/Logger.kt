package com.estebanl.talktomeappmobile.logging

/**
 * Minimal logging API for KMP without extra libraries.
 */
interface Logger {
    fun d(tag: String = "App", message: String)
    fun i(tag: String = "App", message: String)
    fun w(tag: String = "App", message: String, t: Throwable? = null)
    fun e(tag: String = "App", message: String, t: Throwable? = null)
}

enum class LogLevel { DEBUG, INFO, WARN, ERROR }
