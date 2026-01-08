package com.estebanl.talktomeappmobile.logging

/**
 * Expect a platform-provided logger. Platforms must provide an actual implementation.
 */
expect fun platformLogger(minLevel: LogLevel = LogLevel.DEBUG): Logger
