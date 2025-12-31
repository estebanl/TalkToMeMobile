package com.estebanl.talktomeappmobile

interface Platform {
    val name: String
}

data class TestingData(val email: String = "", val name: String = "") {
     fun generateRandomEmail(): String {
        val randomString = (0..15).map { ('a'..'z').random() }.joinToString("")
        val domains = listOf("gmail.com", "yahoo.com", "outlook.com", "example.com")
        val randomDomain = domains.random()
        return "$randomString@$randomDomain"
    }
}


expect fun getPlatform(): Platform

expect fun testingData(): TestingData