package com.estebanl.talktomeappmobile

import platform.UIKit.UIDevice

class IOSPlatform: Platform {
    override val name: String = UIDevice.currentDevice.systemName() + " " + UIDevice.currentDevice.systemVersion
}

actual fun getPlatform(): Platform = IOSPlatform()
actual fun testingData(): TestingData = TestingData("67.gusty_dowel@icloud.com","Chimoltrufia")