package com.estebanl.talktomeappmobile.logging

import kotlin.test.Test
import kotlin.test.assertNotNull

class LoggingTest {
    @Test
    fun simpleLoggerDoesNotCrash() {
        val logger = SimpleLogger()
        logger.d("Test", "debug")
        logger.i("Test", "info")
        logger.w("Test", "warn message", null)
        logger.e("Test", "error message", null)
        assertNotNull(logger)
    }
}
