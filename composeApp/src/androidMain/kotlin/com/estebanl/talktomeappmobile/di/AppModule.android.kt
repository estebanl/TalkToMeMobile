package com.estebanl.talktomeappmobile.di

import android.content.Context
import org.koin.dsl.module

fun androidModule(context: Context) = module {
    // Platform-specific singletons can be added here
    // For example, if you have Android-specific services or database
    // single<YourDatabase> { getRoomDatabase(builder = getDatabaseBuilder(context).setDriver(BundledSQLiteDriver())) }
}
