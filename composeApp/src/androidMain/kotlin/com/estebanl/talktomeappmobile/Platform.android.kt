package com.estebanl.talktomeappmobile

import android.os.Build

class AndroidPlatform : Platform {
    override val name: String = "Android ${Build.VERSION.SDK_INT}"
}

actual fun getPlatform(): Platform = AndroidPlatform()
actual fun testingData(): TestingData = TestingData("tidbits.bout-9k@icloud.com","Andres")