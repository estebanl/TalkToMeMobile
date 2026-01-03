package com.estebanl.talktomeappmobile.di

import com.estebanl.talktomeappmobile.Greeting
import com.estebanl.talktomeappmobile.data.datastore.UserPreferencesManager
import com.estebanl.talktomeappmobile.data.network.HttpClientFactory
import com.estebanl.talktomeappmobile.data.network.api.*
import com.estebanl.talktomeappmobile.data.repository.BeaconRepository
import com.estebanl.talktomeappmobile.data.repository.BeaconRepositoryInterface
import com.estebanl.talktomeappmobile.data.repository.MockBeaconRepository
import com.estebanl.talktomeappmobile.data.repository.ProfileRepository
import com.estebanl.talktomeappmobile.data.repository.UserRepository
import com.estebanl.talktomeappmobile.ui.viewmodel.ConfirmAccountViewModel
import com.estebanl.talktomeappmobile.ui.viewmodel.LoginViewModel
import com.estebanl.talktomeappmobile.ui.viewmodel.ProfileViewModel
import com.estebanl.talktomeappmobile.ui.viewmodel.UsersAroundViewModel
import com.estebanl.talktomeappmobile.ui.viewmodel.RegisterViewModel
import org.koin.core.module.dsl.singleOf
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

fun appModule() = module {
    singleOf(::Greeting)

    single { HttpClientFactory.create() }

    single { UserApiService(get()) }
    single { ProfileApiService(get()) }
    single { FirebaseApiService(get()) }
    single { GenderApiService(get()) }
    single { WalkingViewApiService(get()) }
    single { BeaconApiService(get()) }

    single { UserPreferencesManager(get()) }
    single { UserRepository(get(), get()) }
    single { ProfileRepository(get(), get()) }
    //single { BeaconRepository(get(), get()) }
    single<BeaconRepositoryInterface> { MockBeaconRepository() }

    viewModelOf(::RegisterViewModel)
    viewModelOf(::LoginViewModel)
    viewModelOf(::ConfirmAccountViewModel)
    viewModelOf(::ProfileViewModel)

    viewModelOf(::UsersAroundViewModel)
}
