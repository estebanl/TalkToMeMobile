package com.estebanl.talktomeappmobile.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.estebanl.talktomeappmobile.data.network.models.GenderModel
import com.estebanl.talktomeappmobile.data.network.models.RegisterUserRequest.Companion.generateRandomFcmToken
import com.estebanl.talktomeappmobile.data.repository.UserRepository
import com.estebanl.talktomeappmobile.data.service.GenderCacheService
import com.estebanl.talktomeappmobile.testingData
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import kotlin.time.Clock
import kotlin.time.Duration.Companion.days


data class RegisterUiState(
    val email: String = testingData().email,
    val password: String = "",
    val name: String = testingData().name,
    val surName: String = "",
    val birthday: String = "",
    val birthdayMillis: Long? = Clock.System.now().toEpochMilliseconds() - (365.25 * 18).days.inWholeMilliseconds,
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
    private val userRepository: UserRepository,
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

    private fun pad(n: Int): String = if (n < 10) "0$n" else n.toString()

    fun formatDateForDisplay(millis: Long): String {
        val instant = kotlinx.datetime.Instant.fromEpochMilliseconds(millis)
        val localDate = instant.toLocalDateTime(TimeZone.currentSystemDefault()).date
        return "${pad(localDate.monthNumber)}/${pad(localDate.dayOfMonth)}/${localDate.year}"
    }

    private fun formatDateToIso8601(millis: Long): String {
        return kotlinx.datetime.Instant.fromEpochMilliseconds(millis).toString()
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

    fun register() {
        val state = _uiState.value

        if (!validateForm(state)) {
            return
        }

        _uiState.value = state.copy(isLoading = true, errorMessage = null, successMessage = null)

        viewModelScope.launch {
            val whoCanTalkIds = state.selectedWhoCanTalk.map { it.id }.takeIf { it.isNotEmpty() }
            val birthdayToUse = state.birthday.ifBlank {
                formatDateToIso8601(
                    Clock.System.now()
                        .toEpochMilliseconds() - (365.25 * 18).days.inWholeMilliseconds
                )
            }

            val result = userRepository.registerAndLogin(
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
                        successMessage = "Registration and login successful"
                    )
                },
                onFailure = { error ->
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        errorMessage = error.message ?: "Registration failed"
                    )
                }
            )
        }
    }

    private fun validateForm(state: RegisterUiState): Boolean {
        when {
            state.email.isBlank() -> {
                _uiState.value = state.copy(errorMessage = "Email is required")
                return false
            }
            !isValidEmail(state.email) -> {
                _uiState.value = state.copy(errorMessage = "Invalid email format")
                return false
            }
            state.password.isBlank() -> {
                _uiState.value = state.copy(errorMessage = "Password is required")
                return false
            }
            state.password.length < 6 -> {
                _uiState.value = state.copy(errorMessage = "Password must be at least 6 characters")
                return false
            }
            state.name.isBlank() -> {
                _uiState.value = state.copy(errorMessage = "Name is required")
                return false
            }
            state.surName.isBlank() -> {
                _uiState.value = state.copy(errorMessage = "Surname is required")
                return false
            }
            state.genderId.isBlank() -> {
                _uiState.value = state.copy(errorMessage = "Gender is required")
                return false
            }
            state.selectedWhoCanTalk.isEmpty() -> {
                _uiState.value = state.copy(errorMessage = "Who Can Talk is required")
                return false
            }
            state.birthdayMillis != null && !isAtLeast18YearsOld(state.birthdayMillis) -> {
                _uiState.value = state.copy(errorMessage = "You must be at least 18 years old")
                return false
            }
        }
        return true
    }

    private fun isValidEmail(email: String): Boolean {
        return email.contains("@") && email.contains(".")
    }

    private fun isAtLeast18YearsOld(birthdayMillis: Long): Boolean {
        val now = Clock.System.now().toEpochMilliseconds()
        val eighteenYearsInMillis = (365.25 * 18).days.inWholeMilliseconds
        return (now - birthdayMillis) >= eighteenYearsInMillis
    }
}
