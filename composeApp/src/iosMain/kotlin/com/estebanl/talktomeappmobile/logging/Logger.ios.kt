package com.estebanl.talktomeappmobile.logging

actual fun platformLogger(minLevel: LogLevel): Logger = object : Logger {

    override fun d(tag: String, message: String) {
        println(message)
    }

    override fun i(tag: String, message: String) {
        println(message)
    }

    override fun w(tag: String, message: String, t: Throwable?) {
        println(message)
    }

    override fun e(tag: String, message: String, t: Throwable?) {
        println(message)
    }
}
