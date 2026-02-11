package com.estebanl.talktomeappmobile.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.estebanl.talktomeappmobile.data.network.models.GenderModel
import com.estebanl.talktomeappmobile.data.network.models.RegisterUserRequest.Companion.generateRandomFcmToken
import com.estebanl.talktomeappmobile.data.repository.AuthRepository
import com.estebanl.talktomeappmobile.data.service.GenderCacheService
import com.estebanl.talktomeappmobile.testingData
import com.estebanl.talktomeappmobile.utils.formatDateToIso8601
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlin.time.Clock
import kotlin.time.Duration.Companion.days


data class RegisterUiState(
    val email: String = testingData().email,
    val password: String = "",
    val name: String = testingData().name,
    val surName: String = "",
    val birthday: String = "",
    val birthdayMillis: Long? = null,
    val genderId: String = "",
    val profileDescription: String = "",
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val successMessage: String? = null,
    val genders: List<GenderModel> = emptyList(),
    val selectedGender: GenderModel? = null,
    val isGenderDropdownExpanded: Boolean = false,
    val selectedWhoCanTalk: List<GenderModel> = emptyList(),
    val isWhoCanTalkDropdownExpanded: Boolean = false,
    val isDatePickerExpanded: Boolean = false
)

class RegisterViewModel(
    private val authRepository: AuthRepository,
    private val genderCacheService: GenderCacheService
) : ViewModel() {

    private val _uiState = MutableStateFlow(RegisterUiState())
    val uiState: StateFlow<RegisterUiState> = _uiState.asStateFlow()

    init {
        observeGenderCache()
    }

    private fun observeGenderCache() {
        viewModelScope.launch {
            genderCacheService.genders.collect { genders ->
                _uiState.value = _uiState.value.copy(genders = genders)
            }
        }

        viewModelScope.launch {
            genderCacheService.error.collect { error ->
                if (error != null) {
                    _uiState.value = _uiState.value.copy(errorMessage = error)
                }
            }
        }
    }

    fun retryLoadGenders() {
        genderCacheService.retry()
    }

    fun onGenderSelected(gender: GenderModel) {
        _uiState.value = _uiState.value.copy(
            selectedGender = gender,
            genderId = gender.id,
            isGenderDropdownExpanded = false,
            errorMessage = null
        )
    }

    fun onGenderDropdownExpandedChanged(expanded: Boolean) {
        _uiState.value = _uiState.value.copy(isGenderDropdownExpanded = expanded)
    }

    fun onEmailChanged(email: String) {
        _uiState.value = _uiState.value.copy(email = email, errorMessage = null)
    }

    fun onPasswordChanged(password: String) {
        _uiState.value = _uiState.value.copy(password = password, errorMessage = null)
    }


    fun onNameChanged(name: String) {
        _uiState.value = _uiState.value.copy(name = name, errorMessage = null)
    }

    fun onSurNameChanged(surName: String) {
        _uiState.value = _uiState.value.copy(surName = surName, errorMessage = null)
    }

    fun onDatePickerExpandedChanged(expanded: Boolean) {
        _uiState.value = _uiState.value.copy(isDatePickerExpanded = expanded)
    }

    fun onDateSelected(dateMillis: Long) {
        val birthdayString = formatDateToIso8601(dateMillis)
        _uiState.value = _uiState.value.copy(
            birthdayMillis = dateMillis,
            birthday = birthdayString,
            errorMessage = null
        )
    }


    fun onWhoCanTalkSelected(gender: GenderModel) {
        val currentSelected = _uiState.value.selectedWhoCanTalk.toMutableList()
        if (currentSelected.any { it.id == gender.id }) {
            currentSelected.removeAll { it.id == gender.id }
        } else {
            currentSelected.add(gender)
        }
        _uiState.value = _uiState.value.copy(
            selectedWhoCanTalk = currentSelected,
            errorMessage = null
        )
    }

    fun onWhoCanTalkDropdownExpandedChanged(expanded: Boolean) {
        _uiState.value = _uiState.value.copy(isWhoCanTalkDropdownExpanded = expanded)
    }

    fun clearMessages() {
        _uiState.value = _uiState.value.copy(errorMessage = null, successMessage = null)
    }

    fun setError(message: String) {
        _uiState.value = _uiState.value.copy(errorMessage = message)
    }

    fun register(successMessage: String, failureMessage: String) {
        val state = _uiState.value
        
        // Validation now happens in the UI layer (RegisterScreen)
        _uiState.value = state.copy(isLoading = true, errorMessage = null, successMessage = null)

        viewModelScope.launch {
            val whoCanTalkIds = state.selectedWhoCanTalk.map { it.id }.takeIf { it.isNotEmpty() }
            // Birthday is guaranteed to be set due to validation
            val birthdayToUse = state.birthday

            val result = authRepository.registerAndLogin(
                email = state.email,
                password = state.password,
                name = state.name,
                surName = state.surName,
                userName = state.email,
                birthday = birthdayToUse,
                genderId = state.genderId,
                fcmToken = generateRandomFcmToken(),
                profileDescription = state.profileDescription.ifEmpty { null },
                whoCanTalk = whoCanTalkIds
            )

            result.fold(
                onSuccess = { _ ->
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        successMessage = successMessage
                    )
                },
                onFailure = { error ->
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        errorMessage = error.message ?: failureMessage
                    )
                }
            )
        }
    }

    internal fun isAtLeast18YearsOld(birthdayMillis: Long): Boolean {
        val now = Clock.System.now().toEpochMilliseconds()
        val eighteenYearsInMillis = (365.25 * 18).days.inWholeMilliseconds
        return (now - birthdayMillis) >= eighteenYearsInMillis
    }
}

