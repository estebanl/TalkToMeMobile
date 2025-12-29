package com.estebanl.talktomeappmobile

interface Platform {
    val name: String
}

expect fun getPlatform(): Platform
