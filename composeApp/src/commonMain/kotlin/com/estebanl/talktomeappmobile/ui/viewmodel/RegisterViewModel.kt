package com.estebanl.talktomeappmobile.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.estebanl.talktomeappmobile.data.network.models.GenderModel
import com.estebanl.talktomeappmobile.data.repository.UserRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class RegisterUiState(
    val email: String = "",
    val password: String = "",
    val name: String = "",
    val surName: String = "",
    val birthday: String = "",
    val genderId: String = "",
    val profileDescription: String = "",
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val successMessage: String? = null,
    val genders: List<GenderModel> = emptyList(),
    val selectedGender: GenderModel? = null,
    val isGenderDropdownExpanded: Boolean = false,
    val selectedWhoCanTalk: List<GenderModel> = emptyList(),
    val isWhoCanTalkDropdownExpanded: Boolean = false
)

class RegisterViewModel(
    private val userRepository: UserRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(RegisterUiState())
    val uiState: StateFlow<RegisterUiState> = _uiState.asStateFlow()

    init {
        fetchGenders()
    }

    private fun fetchGenders() {
        viewModelScope.launch {
            val result = userRepository.getGenders()
            result.fold(
                onSuccess = { genders ->
                    _uiState.value = _uiState.value.copy(genders = genders)
                },
                onFailure = { error ->
                    _uiState.value = _uiState.value.copy(
                        errorMessage = error.message ?: "Failed to load genders"
                    )
                }
            )
        }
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


    fun onBirthdayChanged(birthday: String) {
        _uiState.value = _uiState.value.copy(birthday = birthday, errorMessage = null)
    }


    fun onProfileDescriptionChanged(profileDescription: String) {
        _uiState.value = _uiState.value.copy(profileDescription = profileDescription, errorMessage = null)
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
            val result = userRepository.register(
                email = state.email,
                password = state.password,
                name = state.name,
                surName = state.surName,
                userName = state.email,
                birthday = state.birthday,
                genderId = state.genderId,
                fcmToken = generateRandomFcmToken(),
                profileDescription = state.profileDescription.ifEmpty { null },
                whoCanTalk = whoCanTalkIds
            )

            result.fold(
                onSuccess = { message ->
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        successMessage = message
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
            state.birthday.isBlank() -> {
                _uiState.value = state.copy(errorMessage = "Birthday is required")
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
        }
        return true
    }

    private fun isValidEmail(email: String): Boolean {
        return email.contains("@") && email.contains(".")
    }

    private fun generateRandomFcmToken(): String {
        return "FCM_" + (0..31).map { (('0'..'9') + ('a'..'f')).random() }.joinToString("")
    }
}

