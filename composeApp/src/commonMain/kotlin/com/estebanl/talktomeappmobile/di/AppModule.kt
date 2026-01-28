package com.estebanl.talktomeappmobile.di

import com.estebanl.talktomeappmobile.Greeting
import com.estebanl.talktomeappmobile.data.datastore.UserPreferencesManager
import com.estebanl.talktomeappmobile.data.network.HttpClientFactory
import com.estebanl.talktomeappmobile.data.network.TokenManager
import com.estebanl.talktomeappmobile.data.network.api.FirebaseApiService
import com.estebanl.talktomeappmobile.data.network.api.GenderApiService
import com.estebanl.talktomeappmobile.data.network.api.LookupApiService
import com.estebanl.talktomeappmobile.data.network.api.ProfileApiService
import com.estebanl.talktomeappmobile.data.network.api.UserApiService
import com.estebanl.talktomeappmobile.data.network.api.WalkingViewApiService
import com.estebanl.talktomeappmobile.data.network.api.ChatApiService
import com.estebanl.talktomeappmobile.data.notifications.FcmManager
import com.estebanl.talktomeappmobile.data.repository.ChatRepository
import com.estebanl.talktomeappmobile.data.repository.LookupRepository
import com.estebanl.talktomeappmobile.data.repository.ProfileRepository
import com.estebanl.talktomeappmobile.data.repository.UserRepository
import com.estebanl.talktomeappmobile.data.service.GenderCacheService
import com.estebanl.talktomeappmobile.ui.screens.DemoViewModel
import com.estebanl.talktomeappmobile.ui.viewmodel.AppViewModel
import com.estebanl.talktomeappmobile.ui.viewmodel.ChatMessageViewModel
import com.estebanl.talktomeappmobile.ui.viewmodel.ChatViewModel
import com.estebanl.talktomeappmobile.ui.viewmodel.ConfirmAccountViewModel
import com.estebanl.talktomeappmobile.ui.viewmodel.LoginViewModel
import com.estebanl.talktomeappmobile.ui.viewmodel.ProfileViewModel
import com.estebanl.talktomeappmobile.ui.viewmodel.RegisterViewModel
import com.estebanl.talktomeappmobile.ui.viewmodel.ResetPasswordViewModel
import com.estebanl.talktomeappmobile.ui.viewmodel.StartChatViewModel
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
    single { LookupApiService(get(qualifier = org.koin.core.qualifier.named("apiClient"))) }
    single { WalkingViewApiService(get(qualifier = org.koin.core.qualifier.named("apiClient"))) }
    single { ChatApiService(get(qualifier = org.koin.core.qualifier.named("apiClient"))) }

    single { ChatRepository(get(), get()) }

    single { UserPreferencesManager(get()) }
    single { TokenManager(get(), get(), get()) }
    single { UserRepository(get(), get(), get()) }
    single { LookupRepository(get(), get()) }
    single { GenderCacheService(get(), get()) }
    single { ProfileRepository(get(), get(),get()) }
    // FCM manager: observes token and registers it for authenticated users
    single { FcmManager(get(), get(), get()) }

    viewModelOf(::RegisterViewModel)
    viewModelOf(::LoginViewModel)
    viewModelOf(::ResetPasswordViewModel)
    viewModelOf(::ConfirmAccountViewModel)
    viewModelOf(::ProfileViewModel)

    viewModelOf(::UsersAroundViewModel)
    viewModelOf(::ChatViewModel)
    viewModelOf(::ChatMessageViewModel)
    viewModelOf(::StartChatViewModel)
    viewModelOf(::DemoViewModel)
    viewModelOf(::AppViewModel)
}
