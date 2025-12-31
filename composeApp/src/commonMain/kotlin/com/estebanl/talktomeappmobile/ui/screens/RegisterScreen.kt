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
import com.estebanl.talktomeappmobile.ui.viewmodel.RegisterViewModel
import org.koin.compose.viewmodel.koinViewModel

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
                title = { Text("Register") }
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
                label = { Text("Email") },
                modifier = Modifier.fillMaxWidth(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                singleLine = true,
                enabled = !uiState.isLoading
            )

            OutlinedTextField(
                value = uiState.password,
                onValueChange = viewModel::onPasswordChanged,
                label = { Text("Password") },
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
                    label = { Text("Name") },
                    modifier = Modifier.weight(1f),
                    singleLine = true,
                    enabled = !uiState.isLoading
                )

                OutlinedTextField(
                    value = uiState.surName,
                    onValueChange = viewModel::onSurNameChanged,
                    label = { Text("Surname") },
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
                label = { Text("Birthday") },
                placeholder = { Text("Select your birthday") },
                trailingIcon = {
                    IconButton(onClick = { viewModel.onDatePickerExpandedChanged(true) }) {
                        Icon(
                            imageVector = Icons.Default.DateRange,
                            contentDescription = "Select date"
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
                            Text("OK")
                        }
                    },
                    dismissButton = {
                        TextButton(
                            onClick = { viewModel.onDatePickerExpandedChanged(false) }
                        ) {
                            Text("Cancel")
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
                    label = { Text("Gender") },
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
                    label = { Text("Who Can Talk") },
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
                    Text("Register")
                }
            }
        }
    }
}
