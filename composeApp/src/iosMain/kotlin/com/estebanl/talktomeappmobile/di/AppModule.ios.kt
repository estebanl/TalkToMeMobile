package com.estebanl.talktomeappmobile.di

import org.koin.dsl.module

fun iosModule() = module {
    // Platform-specific singletons can be added here
    // For example, if you have iOS-specific services or database
    // single<YourDatabase> { getRoomDatabase(builder = getDatabaseBuilder().setDriver(BundledSQLiteDriver())) }
}
