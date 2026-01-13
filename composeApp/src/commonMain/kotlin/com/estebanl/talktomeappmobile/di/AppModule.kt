package com.estebanl.talktomeappmobile.di

import com.estebanl.talktomeappmobile.Greeting
import com.estebanl.talktomeappmobile.data.datastore.UserPreferencesManager
import com.estebanl.talktomeappmobile.data.network.HttpClientFactory
import com.estebanl.talktomeappmobile.data.network.TokenManager
import com.estebanl.talktomeappmobile.data.network.api.BeaconApiService
import com.estebanl.talktomeappmobile.data.network.api.FirebaseApiService
import com.estebanl.talktomeappmobile.data.network.api.GenderApiService
import com.estebanl.talktomeappmobile.data.network.api.ProfileApiService
import com.estebanl.talktomeappmobile.data.network.api.UserApiService
import com.estebanl.talktomeappmobile.data.network.api.WalkingViewApiService
import com.estebanl.talktomeappmobile.data.repository.BeaconRepositoryInterface
import com.estebanl.talktomeappmobile.data.repository.MockBeaconRepository
import com.estebanl.talktomeappmobile.data.repository.ProfileRepository
import com.estebanl.talktomeappmobile.data.repository.UserRepository
import com.estebanl.talktomeappmobile.ui.viewmodel.ConfirmAccountViewModel
import com.estebanl.talktomeappmobile.ui.viewmodel.LoginViewModel
import com.estebanl.talktomeappmobile.ui.viewmodel.ProfileViewModel
import com.estebanl.talktomeappmobile.ui.viewmodel.RegisterViewModel
import com.estebanl.talktomeappmobile.ui.viewmodel.UsersAroundViewModel
import org.koin.core.module.dsl.singleOf
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

fun appModule() = module {
    singleOf(::Greeting)

    // Logger binding (platform-specific implementation)
    single<com.estebanl.talktomeappmobile.logging.Logger> { com.estebanl.talktomeappmobile.logging.platformLogger() }

    single(qualifier = org.koin.core.qualifier.named("authClient")) { HttpClientFactory.create() }
    single(qualifier = org.koin.core.qualifier.named("apiClient")) {
        HttpClientFactory.createWithAuth(get())
    }

    single { UserApiService(get(qualifier = org.koin.core.qualifier.named("authClient"))) }
    single { ProfileApiService(get(qualifier = org.koin.core.qualifier.named("apiClient"))) }
    single { FirebaseApiService(get(qualifier = org.koin.core.qualifier.named("apiClient"))) }
    single { GenderApiService(get(qualifier = org.koin.core.qualifier.named("apiClient"))) }
    single { WalkingViewApiService(get(qualifier = org.koin.core.qualifier.named("apiClient"))) }
    single { BeaconApiService(get(qualifier = org.koin.core.qualifier.named("apiClient"))) }

    single { UserPreferencesManager(get()) }
    single { TokenManager(get(), get(), get()) }
    single { UserRepository(get(), get(), get()) }
    single { ProfileRepository(get(), get(),get()) }
    //single { BeaconRepository(get(), get()) }
    single<BeaconRepositoryInterface> { MockBeaconRepository() }

    viewModelOf(::RegisterViewModel)
    viewModelOf(::LoginViewModel)
    viewModelOf(::ConfirmAccountViewModel)
    viewModelOf(::ProfileViewModel)

    viewModelOf(::UsersAroundViewModel)
}
