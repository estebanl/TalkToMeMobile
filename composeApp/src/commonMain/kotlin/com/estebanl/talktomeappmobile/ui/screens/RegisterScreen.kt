package com.estebanl.talktomeappmobile.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import org.jetbrains.compose.resources.stringResource
import com.estebanl.talktomeappmobile.ui.viewmodel.RegisterViewModel
import talktomeappmobile.composeapp.generated.resources.Res
import org.koin.compose.viewmodel.koinViewModel
import talktomeappmobile.composeapp.generated.resources.birthday
import talktomeappmobile.composeapp.generated.resources.cancel
import talktomeappmobile.composeapp.generated.resources.email
import talktomeappmobile.composeapp.generated.resources.gender
import talktomeappmobile.composeapp.generated.resources.name
import talktomeappmobile.composeapp.generated.resources.ok
import talktomeappmobile.composeapp.generated.resources.password
import talktomeappmobile.composeapp.generated.resources.register
import talktomeappmobile.composeapp.generated.resources.register_title
import talktomeappmobile.composeapp.generated.resources.select_date
import talktomeappmobile.composeapp.generated.resources.select_your_birthday
import talktomeappmobile.composeapp.generated.resources.surname
import talktomeappmobile.composeapp.generated.resources.who_can_talk

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RegisterScreen(
    viewModel: RegisterViewModel = koinViewModel(),
    onRegistrationSuccess: (String) -> Unit = {}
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

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(Res.string.register_title)) }
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedTextField(
                value = uiState.email,
                onValueChange = viewModel::onEmailChanged,
                label = { Text(stringResource(Res.string.email)) },
                modifier = Modifier.fillMaxWidth(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                singleLine = true,
                enabled = !uiState.isLoading
            )

            OutlinedTextField(
                value = uiState.password,
                onValueChange = viewModel::onPasswordChanged,
                label = { Text(stringResource(Res.string.password)) },
                modifier = Modifier.fillMaxWidth(),
                visualTransformation = PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                singleLine = true,
                enabled = !uiState.isLoading
            )


            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedTextField(
                    value = uiState.name,
                    onValueChange = viewModel::onNameChanged,
                    label = { Text(stringResource(Res.string.name)) },
                    modifier = Modifier.weight(1f),
                    singleLine = true,
                    enabled = !uiState.isLoading
                )

                OutlinedTextField(
                    value = uiState.surName,
                    onValueChange = viewModel::onSurNameChanged,
                    label = { Text(stringResource(Res.string.surname)) },
                    modifier = Modifier.weight(1f),
                    singleLine = true,
                    enabled = !uiState.isLoading
                )
            }


            val datePickerState = rememberDatePickerState(
                initialSelectedDateMillis = uiState.birthdayMillis
            )

            OutlinedTextField(
                value = viewModel.formatDateForDisplay(uiState.birthdayMillis),
                onValueChange = {},
                readOnly = true,
                label = { Text(stringResource(Res.string.birthday)) },
                placeholder = { Text(stringResource(Res.string.select_your_birthday)) },
                trailingIcon = {
                    IconButton(onClick = { viewModel.onDatePickerExpandedChanged(true) }) {
                        Icon(
                            imageVector = Icons.Default.DateRange,
                            contentDescription = stringResource(Res.string.select_date)
                        )
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                enabled = !uiState.isLoading
            )

            if (uiState.isDatePickerExpanded) {
                DatePickerDialog(
                    onDismissRequest = { viewModel.onDatePickerExpandedChanged(false) },
                    confirmButton = {
                        TextButton(
                            onClick = {
                                datePickerState.selectedDateMillis?.let {
                                    viewModel.onDateSelected(it)
                                }
                                viewModel.onDatePickerExpandedChanged(false)
                            }
                        ) {
                            Text(stringResource(Res.string.ok))
                        }
                    },
                    dismissButton = {
                        TextButton(
                            onClick = { viewModel.onDatePickerExpandedChanged(false) }
                        ) {
                            Text(stringResource(Res.string.cancel))
                        }
                    }
                ) {
                    DatePicker(state = datePickerState)
                }
            }

            ExposedDropdownMenuBox(
                expanded = uiState.isGenderDropdownExpanded,
                onExpandedChange = { viewModel.onGenderDropdownExpandedChanged(it) }
            ) {
                OutlinedTextField(
                    value = uiState.selectedGender?.description ?: "",
                    onValueChange = {},
                    readOnly = true,
                    label = { Text(stringResource(Res.string.gender)) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable),
                    trailingIcon = {
                        ExposedDropdownMenuDefaults.TrailingIcon(expanded = uiState.isGenderDropdownExpanded)
                    },
                    enabled = !uiState.isLoading,
                    colors = ExposedDropdownMenuDefaults.outlinedTextFieldColors()
                )
                ExposedDropdownMenu(
                    expanded = uiState.isGenderDropdownExpanded,
                    onDismissRequest = { viewModel.onGenderDropdownExpandedChanged(false) }
                ) {
                    uiState.genders.forEach { gender ->
                        DropdownMenuItem(
                            text = { Text(gender.description) },
                            onClick = { viewModel.onGenderSelected(gender) }
                        )
                    }
                }
            }


            ExposedDropdownMenuBox(
                expanded = uiState.isWhoCanTalkDropdownExpanded,
                onExpandedChange = { viewModel.onWhoCanTalkDropdownExpandedChanged(it) }
            ) {
                OutlinedTextField(
                    value = uiState.selectedWhoCanTalk.joinToString(", ") { it.description },
                    onValueChange = {},
                    readOnly = true,
                    label = { Text(stringResource(Res.string.who_can_talk)) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable),
                    trailingIcon = {
                        ExposedDropdownMenuDefaults.TrailingIcon(expanded = uiState.isWhoCanTalkDropdownExpanded)
                    },
                    enabled = !uiState.isLoading,
                    colors = ExposedDropdownMenuDefaults.outlinedTextFieldColors()
                )
                ExposedDropdownMenu(
                    expanded = uiState.isWhoCanTalkDropdownExpanded,
                    onDismissRequest = { viewModel.onWhoCanTalkDropdownExpandedChanged(false) }
                ) {
                    uiState.genders.forEach { gender ->
                        DropdownMenuItem(
                            text = {
                                Row(modifier = Modifier.fillMaxWidth()) {
                                    Checkbox(
                                        checked = uiState.selectedWhoCanTalk.any { it.id == gender.id },
                                        onCheckedChange = { viewModel.onWhoCanTalkSelected(gender) }
                                    )
                                    Text(gender.description, modifier = Modifier.padding(start = 8.dp))
                                }
                            },
                            onClick = { viewModel.onWhoCanTalkSelected(gender) }
                        )
                    }
                }
            }

            Button(
                onClick = viewModel::register,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 16.dp),
                enabled = !uiState.isLoading
            ) {
                if (uiState.isLoading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(24.dp),
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                } else {
                    Text(stringResource(Res.string.register))
                }
            }
        }
    }
}
