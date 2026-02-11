package com.estebanl.talktomeappmobile.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MultiChoiceSegmentedButtonRow
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.estebanl.talktomeappmobile.data.network.models.GenderModel
import com.estebanl.talktomeappmobile.ui.components.OutlinedSecureTextField
import com.estebanl.talktomeappmobile.ui.components.RoundedSnackbarHost
import com.estebanl.talktomeappmobile.ui.theme.AppTheme
import com.estebanl.talktomeappmobile.ui.viewmodel.RegisterViewModel
import com.estebanl.talktomeappmobile.utils.formatDateForDisplay
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.ui.tooling.preview.Preview
import org.koin.compose.viewmodel.koinViewModel
import talktomeappmobile.composeapp.generated.resources.Res
import talktomeappmobile.composeapp.generated.resources.birthday
import talktomeappmobile.composeapp.generated.resources.cancel
import talktomeappmobile.composeapp.generated.resources.connect_with_people_near_you
import talktomeappmobile.composeapp.generated.resources.email
import talktomeappmobile.composeapp.generated.resources.email_placeholder
import talktomeappmobile.composeapp.generated.resources.female
import talktomeappmobile.composeapp.generated.resources.gender_other
import talktomeappmobile.composeapp.generated.resources.i_am_interested_in
import talktomeappmobile.composeapp.generated.resources.join_now
import talktomeappmobile.composeapp.generated.resources.join_the_community
import talktomeappmobile.composeapp.generated.resources.male
import talktomeappmobile.composeapp.generated.resources.my_gender
import talktomeappmobile.composeapp.generated.resources.name
import talktomeappmobile.composeapp.generated.resources.ok
import talktomeappmobile.composeapp.generated.resources.password
import talktomeappmobile.composeapp.generated.resources.password_placeholder
import talktomeappmobile.composeapp.generated.resources.select_your_birthday
import talktomeappmobile.composeapp.generated.resources.surname
import talktomeappmobile.composeapp.generated.resources.terms_agreement
import talktomeappmobile.composeapp.generated.resources.name_required
import talktomeappmobile.composeapp.generated.resources.surname_required
import talktomeappmobile.composeapp.generated.resources.email_required_register
import talktomeappmobile.composeapp.generated.resources.invalid_email_format_register
import talktomeappmobile.composeapp.generated.resources.password_required_register
import talktomeappmobile.composeapp.generated.resources.password_min_length
import talktomeappmobile.composeapp.generated.resources.birthday_required
import talktomeappmobile.composeapp.generated.resources.must_be_18_years_old
import talktomeappmobile.composeapp.generated.resources.gender_required
import talktomeappmobile.composeapp.generated.resources.interest_required
import talktomeappmobile.composeapp.generated.resources.registration_success
import talktomeappmobile.composeapp.generated.resources.registration_failed
import kotlin.time.Clock

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RegisterScreen(
    viewModel: RegisterViewModel = koinViewModel(),
    onRegistrationSuccess: (String) -> Unit = {},
    onNavigateBack: () -> Unit = {}
) {
    val uiState by viewModel.uiState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }

    // Load validation error strings
    val nameRequired = stringResource(Res.string.name_required)
    val surnameRequired = stringResource(Res.string.surname_required)
    val emailRequired = stringResource(Res.string.email_required_register)
    val invalidEmailFormat = stringResource(Res.string.invalid_email_format_register)
    val passwordRequired = stringResource(Res.string.password_required_register)
    val passwordMinLength = stringResource(Res.string.password_min_length)
    val birthdayRequired = stringResource(Res.string.birthday_required)
    val mustBe18YearsOld = stringResource(Res.string.must_be_18_years_old)
    val genderRequired = stringResource(Res.string.gender_required)
    val interestRequired = stringResource(Res.string.interest_required)
    val registrationSuccess = stringResource(Res.string.registration_success)
    val registrationFailed = stringResource(Res.string.registration_failed)

    // Email validation regex (same as LoginScreen)
    val emailRegex = remember { Regex("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$") }

    // Create validation handler
    val handleRegister: () -> Unit = {
        val state = uiState
        var errorMessage: String? = null
        
        // Validate in form field order
        when {
            // 1. Name validation (first field in form)
            state.name.isBlank() -> {
                errorMessage = nameRequired
            }
            // 2. Surname validation (first field in form, alongside name)
            state.surName.isBlank() -> {
                errorMessage = surnameRequired
            }
            // 3. Email validations (second row in form)
            state.email.isBlank() -> {
                errorMessage = emailRequired
            }
            !state.email.matches(emailRegex) -> {
                errorMessage = invalidEmailFormat
            }
            // 4. Password validations (third row in form)
            state.password.isBlank() -> {
                errorMessage = passwordRequired
            }
            state.password.length < 6 -> {
                errorMessage = passwordMinLength
            }
            // 5. Birthday validations (fourth row in form)
            state.birthdayMillis == null -> {
                errorMessage = birthdayRequired
            }
            !viewModel.isAtLeast18YearsOld(state.birthdayMillis) -> {
                errorMessage = mustBe18YearsOld
            }
            // 6. Gender validation (fifth section in form)
            state.genderId.isBlank() -> {
                errorMessage = genderRequired
            }
            // 7. Interest In validation (sixth section in form)
            state.selectedWhoCanTalk.isEmpty() -> {
                errorMessage = interestRequired
            }
        }
        
        if (errorMessage != null) {
            // Show error via snackbar
            viewModel.setError(errorMessage)
        } else {
            // All validation passed, proceed with registration
            viewModel.register(registrationSuccess, registrationFailed)
        }
    }

    LaunchedEffect(uiState.errorMessage) {
        uiState.errorMessage?.let { message ->
            snackbarHostState.showSnackbar(message)
            viewModel.clearMessages()
        }
    }

    LaunchedEffect(uiState.successMessage) {
        uiState.successMessage?.let { message ->
            snackbarHostState.showSnackbar(message)
            viewModel.clearMessages()
            onRegistrationSuccess(uiState.email)
        }
    }

    RegisterScreenContent(
        name = uiState.name,
        surName = uiState.surName,
        email = uiState.email,
        password = uiState.password,
        birthdayMillis = uiState.birthdayMillis,
        isDatePickerExpanded = uiState.isDatePickerExpanded,
        selectedGender = uiState.selectedGender,
        selectedWhoCanTalk = uiState.selectedWhoCanTalk,
        genders = uiState.genders,
        isLoading = uiState.isLoading,
        onNameChanged = viewModel::onNameChanged,
        onSurNameChanged = viewModel::onSurNameChanged,
        onEmailChanged = viewModel::onEmailChanged,
        onPasswordChanged = viewModel::onPasswordChanged,
        onDatePickerExpandedChanged = viewModel::onDatePickerExpandedChanged,
        onDateSelected = viewModel::onDateSelected,
        onGenderSelected = viewModel::onGenderSelected,
        onWhoCanTalkSelected = viewModel::onWhoCanTalkSelected,
        onRegisterClick = handleRegister,
        onNavigateBack = onNavigateBack,
        snackbarHostState = snackbarHostState
    )
}

@Composable
private fun RegisterScreenContent(
    name: String,
    surName: String,
    email: String,
    password: String,
    birthdayMillis: Long?,
    isDatePickerExpanded: Boolean,
    selectedGender: GenderModel?,
    selectedWhoCanTalk: List<GenderModel>,
    genders: List<GenderModel>,
    isLoading: Boolean,
    onNameChanged: (String) -> Unit,
    onSurNameChanged: (String) -> Unit,
    onEmailChanged: (String) -> Unit,
    onPasswordChanged: (String) -> Unit,
    onDatePickerExpandedChanged: (Boolean) -> Unit,
    onDateSelected: (Long) -> Unit,
    onGenderSelected: (GenderModel) -> Unit,
    onWhoCanTalkSelected: (GenderModel) -> Unit,
    onRegisterClick: () -> Unit,
    onNavigateBack: () -> Unit,
    snackbarHostState: SnackbarHostState
) {
    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            RegisterHeader(onNavigateBack = onNavigateBack)

            RegisterFormFields(
                name = name,
                surName = surName,
                email = email,
                password = password,
                birthdayMillis = birthdayMillis,
                isDatePickerExpanded = isDatePickerExpanded,
                isLoading = isLoading,
                onNameChanged = onNameChanged,
                onSurNameChanged = onSurNameChanged,
                onEmailChanged = onEmailChanged,
                onPasswordChanged = onPasswordChanged,
                onDatePickerExpandedChanged = onDatePickerExpandedChanged,
                onDateSelected = onDateSelected,
            )

            GenderSelectionSection(
                selectedGender = selectedGender,
                genders = genders,
                isLoading = isLoading,
                onGenderSelected = onGenderSelected,
            )

            InterestedInSection(
                selectedWhoCanTalk = selectedWhoCanTalk,
                genders = genders,
                isLoading = isLoading,
                onWhoCanTalkSelected = onWhoCanTalkSelected,
            )

            Spacer(modifier = Modifier.height(16.dp))

            RegisterFooter(
                isLoading = isLoading,
                onRegisterClick = onRegisterClick,
            )
        }

        RoundedSnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier.align(Alignment.BottomCenter)
        )
    }
}

@Composable
private fun RegisterHeader(
    onNavigateBack: () -> Unit
) {
    Row {
        IconButton(
            onClick = onNavigateBack,
            modifier = Modifier.padding(start = 8.dp, top = 8.dp)
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = "Back",
            )
        }
        Column(modifier = Modifier.padding(start = 8.dp, top = 8.dp)) {
            Text(
                text = stringResource(Res.string.join_the_community),
                fontWeight = FontWeight.Bold,
                style = MaterialTheme.typography.titleLarge,
                autoSize = TextAutoSize.StepBased(MaterialTheme.typography.titleSmall.fontSize,MaterialTheme.typography.titleLarge.fontSize),
            )
            Text(
                text = stringResource(Res.string.connect_with_people_near_you),
                style = MaterialTheme.typography.labelMedium,
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun RegisterFormFields(
    name: String,
    surName: String,
    email: String,
    password: String,
    birthdayMillis: Long?,
    isDatePickerExpanded: Boolean,
    isLoading: Boolean,
    onNameChanged: (String) -> Unit,
    onSurNameChanged: (String) -> Unit,
    onEmailChanged: (String) -> Unit,
    onPasswordChanged: (String) -> Unit,
    onDatePickerExpandedChanged: (Boolean) -> Unit,
    onDateSelected: (Long) -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        OutlinedTextField(
            value = name,
            onValueChange = onNameChanged,
            label = { Text(stringResource(Res.string.name)) },
            placeholder = { Text("") },
            modifier = Modifier.weight(1f),
            singleLine = true,
            enabled = !isLoading,
            shape = RoundedCornerShape(12.dp),
        )

        OutlinedTextField(
            value = surName,
            onValueChange = onSurNameChanged,
            label = { Text(stringResource(Res.string.surname)) },
            placeholder = { Text("") },
            modifier = Modifier.weight(1f),
            singleLine = true,
            enabled = !isLoading,
            shape = RoundedCornerShape(12.dp),
        )
    }

    OutlinedTextField(
        value = email,
        onValueChange = onEmailChanged,
        label = { Text(stringResource(Res.string.email)) },
        placeholder = { Text(stringResource(Res.string.email_placeholder)) },
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp),
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
        singleLine = true,
        enabled = !isLoading,
        shape = RoundedCornerShape(12.dp)
    )

    OutlinedSecureTextField(
        value = password,
        onValueChange = onPasswordChanged,
        label = { Text(stringResource(Res.string.password)) },
        placeholder = { Text(stringResource(Res.string.password_placeholder)) },
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp),
        enabled = !isLoading
    )

    // Use birthdayMillis if set, otherwise start at 18 years ago for convenience
    val defaultBirthdayMillis = remember {
        Clock.System.now().toEpochMilliseconds() - (365.25 * 18 * 24 * 3600 * 1000).toLong()
    }
    
    val datePickerState = rememberDatePickerState(
        initialSelectedDateMillis = birthdayMillis ?: defaultBirthdayMillis
    )

    OutlinedTextField(
        value = birthdayMillis?.let { formatDateForDisplay(it) } ?: "",
        onValueChange = {},
        label = { Text(stringResource(Res.string.birthday)) },
        placeholder = { Text(stringResource(Res.string.select_your_birthday)) },
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp),
        readOnly = true,
        enabled = !isLoading,
        singleLine = true,
        shape = RoundedCornerShape(12.dp),
        trailingIcon = {
            IconButton(onClick = { onDatePickerExpandedChanged(true) }) {
                Icon(
                    imageVector = Icons.Default.DateRange,
                    contentDescription = null
                )
            }
        },
    )

    if (isDatePickerExpanded) {
        DatePickerDialog(
            onDismissRequest = { onDatePickerExpandedChanged(false) },
            confirmButton = {
                TextButton(
                    onClick = {
                        datePickerState.selectedDateMillis?.let { selectedMillis ->
                            onDateSelected(selectedMillis)
                        }
                        onDatePickerExpandedChanged(false)
                    }
                ) {
                    Text(stringResource(Res.string.ok))
                }
            },
            dismissButton = {
                TextButton(onClick = { onDatePickerExpandedChanged(false) }) {
                    Text(stringResource(Res.string.cancel))
                }
            }
        ) {
            DatePicker(
                state = datePickerState,
                showModeToggle = false
            )
        }
    }
}

@Composable
private fun GenderSelectionSection(
    selectedGender: GenderModel?,
    genders: List<GenderModel>,
    isLoading: Boolean,
    onGenderSelected: (GenderModel) -> Unit,
) {
    Text(
        text = stringResource(Res.string.my_gender),
        fontSize = 12.sp,
        fontWeight = FontWeight.Bold,
        modifier = Modifier.padding(horizontal = 24.dp)
    )

    val maleGender = genders.find { it.description.lowercase() == "male" }
    val femaleGender = genders.find { it.description.lowercase() == "female" }
    val otherGender = genders.find { it.description.lowercase() == "other" }

    SingleChoiceSegmentedButtonRow(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp)
    ) {
        maleGender?.let { male ->
            SegmentedButton(
                selected = selectedGender?.id == male.id,
                onClick = { onGenderSelected(male) },
                shape = SegmentedButtonDefaults.itemShape(index = 0, count = 3),
                enabled = !isLoading
            ) {
                Text(stringResource(Res.string.male))
            }
        }

        femaleGender?.let { female ->
            SegmentedButton(
                selected = selectedGender?.id == female.id,
                onClick = { onGenderSelected(female) },
                shape = SegmentedButtonDefaults.itemShape(index = 1, count = 3),
                enabled = !isLoading
            ) {
                Text(stringResource(Res.string.female))
            }
        }

        otherGender?.let { other ->
            SegmentedButton(
                selected = selectedGender?.id == other.id,
                onClick = { onGenderSelected(other) },
                shape = SegmentedButtonDefaults.itemShape(index = 2, count = 3),
                enabled = !isLoading
            ) {
                Text(stringResource(Res.string.gender_other))
            }
        }
    }
}

@Composable
private fun InterestedInSection(
    selectedWhoCanTalk: List<GenderModel>,
    genders: List<GenderModel>,
    isLoading: Boolean,
    onWhoCanTalkSelected: (GenderModel) -> Unit,
) {
    Text(
        text = stringResource(Res.string.i_am_interested_in),
        fontSize = 12.sp,
        fontWeight = FontWeight.Bold,
        modifier = Modifier.padding(horizontal = 24.dp)
    )

    val maleGender = genders.find { it.description.lowercase() == "male" }
    val femaleGender = genders.find { it.description.lowercase() == "female" }

    MultiChoiceSegmentedButtonRow(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp)
    ) {
        maleGender?.let { male ->
            SegmentedButton(
                checked = selectedWhoCanTalk.any { it.id == male.id },
                onCheckedChange = { onWhoCanTalkSelected(male) },
                shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2),
                enabled = !isLoading
            ) {
                Text(stringResource(Res.string.male))
            }
        }

        femaleGender?.let { female ->
            SegmentedButton(
                checked = selectedWhoCanTalk.any { it.id == female.id },
                onCheckedChange = { onWhoCanTalkSelected(female) },
                shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2),
                enabled = !isLoading
            ) {
                Text(stringResource(Res.string.female))
            }
        }
    }
}

@Composable
private fun RegisterFooter(
    isLoading: Boolean,
    onRegisterClick: () -> Unit,
) {
    Text(
        text = stringResource(Res.string.terms_agreement),
        fontSize = 12.sp,
        textAlign = TextAlign.Center,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 32.dp)
    )

    Button(
        onClick = onRegisterClick,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp)
            .padding(top = 8.dp, bottom = 24.dp)
            .height(56.dp),
        enabled = !isLoading,
        shape = RoundedCornerShape(28.dp),
    ) {
        if (isLoading) {
            CircularProgressIndicator(
                modifier = Modifier.size(24.dp),
            )
        } else {
            Text(
                text = stringResource(Res.string.join_now),
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Preview
@Composable
private fun PreviewRegisterHeader() {
    AppTheme {
        Surface {
            Column {
                RegisterHeader(onNavigateBack = {})
            }
        }
    }
}

@Preview
@Composable
private fun PreviewRegisterFormFields() {
    AppTheme {
        Surface {
            Column {
                RegisterFormFields(
                    name = "Alex",
                    surName = "Rivera",
                    email = "alex@example.com",
                    password = "password123",
                    birthdayMillis = Clock.System.now().toEpochMilliseconds() - (365.25 * 25 * 24 * 3600 * 1000).toLong(),
                    isDatePickerExpanded = false,
                    isLoading = false,
                    onNameChanged = {},
                    onSurNameChanged = {},
                    onEmailChanged = {},
                    onPasswordChanged = {},
                    onDatePickerExpandedChanged = {},
                    onDateSelected = {},
                )
            }
        }
    }
}

@Preview
@Composable
private fun PreviewGenderSelectionSection() {
    val sampleGenders = listOf(
        GenderModel(id = "1", description = "Male"),
        GenderModel(id = "2", description = "Female"),
        GenderModel(id = "3", description = "Other")
    )
    AppTheme {
        Surface {
            Column {
                GenderSelectionSection(
                    selectedGender = sampleGenders[0],
                    genders = sampleGenders,
                    isLoading = false,
                    onGenderSelected = {},
                )
            }
        }
    }
}


@Preview
@Composable
private fun PreviewInterestedInSection() {
    val sampleGenders = listOf(
        GenderModel(id = "1", description = "Male"),
        GenderModel(id = "2", description = "Female"),
        GenderModel(id = "3", description = "Other")
    )
    AppTheme {
        Surface {
            Column {
                InterestedInSection(
                    selectedWhoCanTalk = listOf(sampleGenders[1]),
                    genders = sampleGenders,
                    isLoading = false,
                    onWhoCanTalkSelected = {},
                )
            }
        }
    }
}

@Preview
@Composable
private fun PreviewRegisterFooter() {
    AppTheme {
        Surface {
            Column {
                RegisterFooter(
                    isLoading = false,
                    onRegisterClick = {},
                )
            }
        }
    }
}

@Preview
@Composable
private fun PreviewRegisterFooterLoading() {
    AppTheme {
        Surface {
            Column {
                RegisterFooter(
                    isLoading = true,
                    onRegisterClick = {},
                )
            }
        }
    }
}

@Preview
@Composable
private fun PreviewRegisterScreenContent() {
    val sampleGenders = listOf(
        GenderModel(id = "1", description = "Male"),
        GenderModel(id = "2", description = "Female"),
        GenderModel(id = "3", description = "Other")
    )
    AppTheme {
        Surface {
            RegisterScreenContent(
                name = "Alex",
                surName = "Rivera",
                email = "alex@example.com",
                password = "password123",
                birthdayMillis = Clock.System.now().toEpochMilliseconds() - (365.25 * 25 * 24 * 3600 * 1000).toLong(),
                isDatePickerExpanded = false,
                selectedGender = sampleGenders[0],
                selectedWhoCanTalk = listOf(sampleGenders[1]),
                genders = sampleGenders,
                isLoading = false,
                onNameChanged = {},
                onSurNameChanged = {},
                onEmailChanged = {},
                onPasswordChanged = {},
                onDatePickerExpandedChanged = {},
                onDateSelected = {},
                onGenderSelected = {},
                onWhoCanTalkSelected = {},
                onRegisterClick = {},
                onNavigateBack = {},
                snackbarHostState = SnackbarHostState()
            )
        }
    }
}

