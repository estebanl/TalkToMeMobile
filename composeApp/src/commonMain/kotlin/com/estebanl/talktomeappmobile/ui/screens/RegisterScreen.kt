package com.estebanl.talktomeappmobile.ui.screens

import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.PressInteraction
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
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.graphics.Color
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
import talktomeappmobile.composeapp.generated.resources.both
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
        onRegisterClick = viewModel::register,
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

    val datePickerState = rememberDatePickerState(
        initialSelectedDateMillis = birthdayMillis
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
        interactionSource = remember { MutableInteractionSource() }
            .also { interactionSource ->
                LaunchedEffect(interactionSource) {
                    interactionSource.interactions.collect { interaction ->
                        if (interaction is PressInteraction.Release) {
                            onDatePickerExpandedChanged(true)
                        }
                    }
                }
            }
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

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        GenderButton(
            text = stringResource(Res.string.male),
            isSelected = selectedGender?.description?.lowercase() == "male",
            onClick = {
                genders.find { it.description.lowercase() == "male" }
                    ?.let { onGenderSelected(it) }
            },
            modifier = Modifier.weight(1f),
            enabled = !isLoading
        )

        GenderButton(
            text = stringResource(Res.string.female),
            isSelected = selectedGender?.description?.lowercase() == "female",
            onClick = {
                genders.find { it.description.lowercase() == "female" }
                    ?.let { onGenderSelected(it) }
            },
            modifier = Modifier.weight(1f),
            enabled = !isLoading
        )

        GenderButton(
            text = stringResource(Res.string.gender_other),
            isSelected = selectedGender?.description?.lowercase() == "other",
            onClick = {
                genders.find { it.description.lowercase() == "other" }
                    ?.let { onGenderSelected(it) }
            },
            modifier = Modifier.weight(1f),
            enabled = !isLoading
        )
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

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        val maleGender = genders.find { it.description.lowercase() == "male" }
        val femaleGender = genders.find { it.description.lowercase() == "female" }
        val hasBothSelected = maleGender != null && femaleGender != null &&
                selectedWhoCanTalk.any { it.id == maleGender.id } &&
                selectedWhoCanTalk.any { it.id == femaleGender.id }

        GenderButton(
            text = stringResource(Res.string.male),
            isSelected = !hasBothSelected && selectedWhoCanTalk.any { it.description.lowercase() == "male" },
            onClick = {
                maleGender?.let { male ->
                    femaleGender?.let { female ->
                        if (selectedWhoCanTalk.any { it.id == female.id }) {
                            onWhoCanTalkSelected(female)
                        }
                    }
                    onWhoCanTalkSelected(male)
                }
            },
            modifier = Modifier.weight(1f),
            enabled = !isLoading
        )

        GenderButton(
            text = stringResource(Res.string.female),
            isSelected = !hasBothSelected && selectedWhoCanTalk.any { it.description.lowercase() == "female" },
            onClick = {
                femaleGender?.let { female ->
                    maleGender?.let { male ->
                        if (selectedWhoCanTalk.any { it.id == male.id }) {
                            onWhoCanTalkSelected(male)
                        }
                    }
                    onWhoCanTalkSelected(female)
                }
            },
            modifier = Modifier.weight(1f),
            enabled = !isLoading
        )

        GenderButton(
            text = stringResource(Res.string.both),
            isSelected = hasBothSelected,
            onClick = {
                maleGender?.let { male ->
                    femaleGender?.let { female ->
                        val hasEither = selectedWhoCanTalk.any { it.id == male.id || it.id == female.id }
                        if (!hasEither) {
                            onWhoCanTalkSelected(male)
                            onWhoCanTalkSelected(female)
                        } else {
                            if (!selectedWhoCanTalk.any { it.id == male.id }) {
                                onWhoCanTalkSelected(male)
                            }
                            if (!selectedWhoCanTalk.any { it.id == female.id }) {
                                onWhoCanTalkSelected(female)
                            }
                        }
                    }
                }
            },
            modifier = Modifier.weight(1f),
            enabled = !isLoading
        )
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


@Composable
private fun GenderButton(
    text: String,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {
    OutlinedButton(
        onClick = onClick,
        modifier = modifier.height(48.dp),
        enabled = enabled,
        shape = RoundedCornerShape(24.dp),
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = if (isSelected) MaterialTheme.colorScheme.primary else Color.Transparent,
            contentColor = if (isSelected) Color.White else Color.Unspecified,
            disabledContainerColor = if (isSelected) MaterialTheme.colorScheme.primary.copy(alpha = 0.6f) else Color.Transparent,
            disabledContentColor = if (isSelected) Color.White.copy(alpha = 0.6f) else Color.Unspecified
        ),
    ) {
        Text(
            text = text,
            fontSize = 14.sp,
            fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal
        )
    }
}

@Preview
@Composable
private fun PreviewGenderButton() {
    AppTheme {
        Surface {
            Row(
                modifier = Modifier.padding(16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                GenderButton(
                    text = "Male",
                    isSelected = true,
                    onClick = {},
                    modifier = Modifier.weight(1f)
                )
                GenderButton(
                    text = "Female",
                    isSelected = false,
                    onClick = {},
                    modifier = Modifier.weight(1f)
                )
            }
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
                    selectedWhoCanTalk = listOf(sampleGenders[0], sampleGenders[1]),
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

