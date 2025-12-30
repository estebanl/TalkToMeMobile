package com.estebanl.talktomeappmobile.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.estebanl.talktomeappmobile.data.network.models.GenderModel
import com.estebanl.talktomeappmobile.data.repository.UserRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlin.time.Clock
import kotlin.time.Duration.Companion.days


private fun generateRandomEmail(): String {
    val randomString = (0..15).map { ('a'..'z').random() }.joinToString("")
    val domains = listOf("gmail.com", "yahoo.com", "outlook.com", "example.com")
    val randomDomain = domains.random()
    return "$randomString@$randomDomain"
}

const val DEBUG = true

data class RegisterUiState(
    val email: String = if (DEBUG) "tidbits.bout-9k@icloud.com" else "",
    val password: String = if (DEBUG) "P@ssw0rd!" else "",
    val name: String = if (DEBUG) "John" else "",
    val surName: String = if (DEBUG) "Colson" else "",
    val birthday: String = "",
    val birthdayMillis: Long? = Clock.System.now().toEpochMilliseconds() - (365.25 * 20).days.inWholeMilliseconds,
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

    fun onDatePickerExpandedChanged(expanded: Boolean) {
        _uiState.value = _uiState.value.copy(isDatePickerExpanded = expanded)
    }

    fun onDateSelected(dateMillis: Long) {
        val birthdayString = formatDateToIso8601(dateMillis)
        _uiState.value = _uiState.value.copy(
            birthdayMillis = dateMillis,
            birthday = birthdayString,
            isDatePickerExpanded = false,
            errorMessage = null
        )
    }

    private fun pad(n: Int): String = if (n < 10) "0$n" else n.toString()

    private fun formatDateToIso8601(millis: Long): String {
        // Convert milliseconds to ISO 8601 format without Java-specific APIs
        val seconds = millis / 1000
        val ms = millis % 1000

        // Simple calculation for date/time from epoch
        val totalDays = seconds / (24 * 3600)
        val secsInDay = seconds % (24 * 3600)

        val hours = (secsInDay / 3600).toInt()
        val minutes = ((secsInDay % 3600) / 60).toInt()
        val secs = (secsInDay % 60).toInt()

        // Calculate year, month, day from days since epoch (Jan 1, 1970)
        var year = 1970
        var daysLeft = totalDays

        while (true) {
            val daysInYear = if ((year % 4 == 0 && year % 100 != 0) || (year % 400 == 0)) 366L else 365L
            if (daysLeft < daysInYear) break
            daysLeft -= daysInYear
            year++
        }

        val isLeapYear = (year % 4 == 0 && year % 100 != 0) || (year % 400 == 0)
        val daysInMonths = if (isLeapYear) intArrayOf(31, 29, 31, 30, 31, 30, 31, 31, 30, 31, 30, 31) else intArrayOf(31, 28, 31, 30, 31, 30, 31, 31, 30, 31, 30, 31)

        var month = 0
        var day = daysLeft.toInt() + 1

        for (i in daysInMonths.indices) {
            if (day <= daysInMonths[i]) {
                month = i + 1
                break
            }
            day -= daysInMonths[i]
        }

        val msStr = when {
            ms < 10 -> "00$ms"
            ms < 100 -> "0$ms"
            else -> "$ms"
        }

        return "$year-${pad(month)}-${pad(day)}T${pad(hours)}:${pad(minutes)}:${pad(secs)}.${msStr}Z"
    }

    fun formatDateForDisplay(millis: Long?): String {
        if (millis == null) return ""

        val seconds = millis / 1000
        val totalDays = seconds / (24 * 3600)

        // Calculate year, month, day from days since epoch
        var year = 1970
        var daysLeft = totalDays

        while (true) {
            val daysInYear = if ((year % 4 == 0 && year % 100 != 0) || (year % 400 == 0)) 366L else 365L
            if (daysLeft < daysInYear) break
            daysLeft -= daysInYear
            year++
        }

        val isLeapYear = (year % 4 == 0 && year % 100 != 0) || (year % 400 == 0)
        val daysInMonths = if (isLeapYear) intArrayOf(31, 29, 31, 30, 31, 30, 31, 31, 30, 31, 30, 31) else intArrayOf(31, 28, 31, 30, 31, 30, 31, 31, 30, 31, 30, 31)

        var month = 0
        var day = daysLeft.toInt() + 1

        for (i in daysInMonths.indices) {
            if (day <= daysInMonths[i]) {
                month = i + 1
                break
            }
            day -= daysInMonths[i]
        }

        val monthNames = arrayOf("Jan", "Feb", "Mar", "Apr", "May", "Jun", "Jul", "Aug", "Sep", "Oct", "Nov", "Dec")
        val monthName = monthNames.getOrNull(month - 1) ?: "Jan"

        return "$monthName $day, $year"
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
