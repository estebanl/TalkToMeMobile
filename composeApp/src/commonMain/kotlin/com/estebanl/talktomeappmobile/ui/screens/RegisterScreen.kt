package com.estebanl.talktomeappmobile.ui.screens

import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.PressInteraction
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.jetbrains.compose.resources.stringResource
import com.estebanl.talktomeappmobile.data.network.models.GenderModel
import com.estebanl.talktomeappmobile.ui.components.OutlinedSecureTextField
import com.estebanl.talktomeappmobile.ui.components.RoundedSnackbarHost
import com.estebanl.talktomeappmobile.ui.viewmodel.RegisterViewModel
import talktomeappmobile.composeapp.generated.resources.Res
import org.koin.compose.viewmodel.koinViewModel
import talktomeappmobile.composeapp.generated.resources.*
import org.jetbrains.compose.ui.tooling.preview.Preview
import kotlin.time.Clock
import kotlinx.datetime.toLocalDateTime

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
        formatDateForDisplay = viewModel::formatDateForDisplay,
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
    formatDateForDisplay: (Long) -> String,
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
                formatDateForDisplay = formatDateForDisplay,
                accentColor = MaterialTheme.colorScheme.primary
            )

            GenderSelectionSection(
                selectedGender = selectedGender,
                genders = genders,
                isLoading = isLoading,
                onGenderSelected = onGenderSelected,
                accentColor = MaterialTheme.colorScheme.primary
            )

            InterestedInSection(
                selectedWhoCanTalk = selectedWhoCanTalk,
                genders = genders,
                isLoading = isLoading,
                onWhoCanTalkSelected = onWhoCanTalkSelected,
                accentColor = MaterialTheme.colorScheme.primary
            )

            Spacer(modifier = Modifier.height(16.dp))

            RegisterFooter(
                isLoading = isLoading,
                onRegisterClick = onRegisterClick,
                accentColor = MaterialTheme.colorScheme.primary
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
                tint = Color.Black
            )
        }
        Column(modifier = Modifier.padding(start = 8.dp, top = 8.dp)) {
            Text(
                text = stringResource(Res.string.join_the_community),
                fontSize = 32.sp,
                fontWeight = FontWeight.Bold,
            )
            Text(
                text = stringResource(Res.string.connect_with_people_near_you),
                fontSize = 16.sp,
                color = Color.Gray,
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
    formatDateForDisplay: (Long) -> String,
    accentColor: Color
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
            colors = OutlinedTextFieldDefaults.colors(
                unfocusedBorderColor = Color.LightGray,
                focusedBorderColor = accentColor
            )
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
            colors = OutlinedTextFieldDefaults.colors(
                unfocusedBorderColor = Color.LightGray,
                focusedBorderColor = accentColor
            )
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
        shape = RoundedCornerShape(12.dp),
        colors = OutlinedTextFieldDefaults.colors(
            unfocusedBorderColor = Color.LightGray,
            focusedBorderColor = accentColor
        )
    )

    OutlinedSecureTextField(
        value = password,
        onValueChange = onPasswordChanged,
        label = { Text(stringResource(Res.string.password)) },
        placeholder = { Text(stringResource(Res.string.password_placeholder)) },
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp),
        enabled = !isLoading,
        unfocusedBorderColor = Color.LightGray,
        focusedBorderColor = accentColor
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
        colors = OutlinedTextFieldDefaults.colors(
            unfocusedBorderColor = Color.LightGray,
            focusedBorderColor = accentColor,
            disabledBorderColor = Color.LightGray,
            disabledTextColor = MaterialTheme.colorScheme.onSurface
        ),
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
    accentColor: Color
) {
    Text(
        text = stringResource(Res.string.my_gender),
        fontSize = 12.sp,
        fontWeight = FontWeight.Bold,
        color = Color.Gray,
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
            selectedColor = accentColor,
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
            selectedColor = accentColor,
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
            selectedColor = accentColor,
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
    accentColor: Color
) {
    Text(
        text = stringResource(Res.string.i_am_interested_in),
        fontSize = 12.sp,
        fontWeight = FontWeight.Bold,
        color = Color.Gray,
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
            selectedColor = accentColor,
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
            selectedColor = accentColor,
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
            selectedColor = accentColor,
            enabled = !isLoading
        )
    }
}

@Composable
private fun RegisterFooter(
    isLoading: Boolean,
    onRegisterClick: () -> Unit,
    accentColor: Color
) {
    Text(
        text = stringResource(Res.string.terms_agreement),
        fontSize = 12.sp,
        color = Color.Gray,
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
        colors = ButtonDefaults.buttonColors(
            containerColor = accentColor,
            disabledContainerColor = accentColor.copy(alpha = 0.6f)
        )
    ) {
        if (isLoading) {
            CircularProgressIndicator(
                modifier = Modifier.size(24.dp),
                color = Color.White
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
    selectedColor: Color = MaterialTheme.colorScheme.primary,
    enabled: Boolean = true
) {
    OutlinedButton(
        onClick = onClick,
        modifier = modifier.height(48.dp),
        enabled = enabled,
        shape = RoundedCornerShape(24.dp),
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = if (isSelected) selectedColor else Color.Transparent,
            contentColor = if (isSelected) Color.White else Color.Gray,
            disabledContainerColor = if (isSelected) selectedColor.copy(alpha = 0.6f) else Color.Transparent,
            disabledContentColor = if (isSelected) Color.White.copy(alpha = 0.6f) else Color.Gray.copy(alpha = 0.6f)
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

@Preview
@Composable
private fun PreviewRegisterHeader() {
    Surface {
        Column {
            RegisterHeader(onNavigateBack = {})
        }
    }
}

@Preview
@Composable
private fun PreviewRegisterFormFields() {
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
                formatDateForDisplay = { millis ->
                    val instant = kotlinx.datetime.Instant.fromEpochMilliseconds(millis)
                    val localDate = instant.toLocalDateTime(kotlinx.datetime.TimeZone.currentSystemDefault()).date
                    val pad = { n: Int -> if (n < 10) "0$n" else n.toString() }
                    "${pad(localDate.monthNumber)}/${pad(localDate.dayOfMonth)}/${localDate.year}"
                },
                accentColor = Color(0xFF00BCD4)
            )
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

    Surface {
        Column {
            GenderSelectionSection(
                selectedGender = sampleGenders[0],
                genders = sampleGenders,
                isLoading = false,
                onGenderSelected = {},
                accentColor = Color(0xFF00BCD4)
            )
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

    Surface {
        Column {
            InterestedInSection(
                selectedWhoCanTalk = listOf(sampleGenders[0], sampleGenders[1]),
                genders = sampleGenders,
                isLoading = false,
                onWhoCanTalkSelected = {},
                accentColor = Color(0xFF00BCD4)
            )
        }
    }
}

@Preview
@Composable
private fun PreviewRegisterFooter() {
    Surface {
        Column {
            RegisterFooter(
                isLoading = false,
                onRegisterClick = {},
                accentColor = Color(0xFF00BCD4)
            )
        }
    }
}

@Preview
@Composable
private fun PreviewRegisterFooterLoading() {
    Surface {
        Column {
            RegisterFooter(
                isLoading = true,
                onRegisterClick = {},
                accentColor = MaterialTheme.colorScheme.primary
            )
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
            formatDateForDisplay = { millis ->
                val instant = kotlinx.datetime.Instant.fromEpochMilliseconds(millis)
                val localDate = instant.toLocalDateTime(kotlinx.datetime.TimeZone.currentSystemDefault()).date
                val pad = { n: Int -> if (n < 10) "0$n" else n.toString() }
                "${pad(localDate.monthNumber)}/${pad(localDate.dayOfMonth)}/${localDate.year}"
            },
            onGenderSelected = {},
            onWhoCanTalkSelected = {},
            onRegisterClick = {},
            onNavigateBack = {},
            snackbarHostState = SnackbarHostState()
        )
    }
}

