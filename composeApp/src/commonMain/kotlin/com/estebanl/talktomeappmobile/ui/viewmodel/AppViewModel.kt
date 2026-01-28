package com.estebanl.talktomeappmobile.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.estebanl.talktomeappmobile.data.datastore.UserPreferencesManager
import kotlinx.coroutines.launch

class AppViewModel(private val userPreferencesManager: UserPreferencesManager) : ViewModel() {

    fun logout(){
        viewModelScope.launch {
            userPreferencesManager.logout()
        }
    }
}