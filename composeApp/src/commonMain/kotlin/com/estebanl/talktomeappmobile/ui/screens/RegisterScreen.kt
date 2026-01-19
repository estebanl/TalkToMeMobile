package com.estebanl.talktomeappmobile.ui.screens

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
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.jetbrains.compose.resources.stringResource
import com.estebanl.talktomeappmobile.ui.viewmodel.RegisterViewModel
import talktomeappmobile.composeapp.generated.resources.Res
import org.koin.compose.viewmodel.koinViewModel
import talktomeappmobile.composeapp.generated.resources.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RegisterScreen(
    viewModel: RegisterViewModel = koinViewModel(),
    onRegistrationSuccess: (String) -> Unit = {},
    onNavigateBack: () -> Unit = {}
) {
    val uiState by viewModel.uiState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    val cyanColor = Color(0xFF00BCD4)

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
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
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

            Text(
                text = stringResource(Res.string.join_the_community),
                fontSize = 32.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(horizontal = 24.dp)
            )

            Text(
                text = stringResource(Res.string.connect_with_people_near_you),
                fontSize = 16.sp,
                color = Color.Gray,
                modifier = Modifier.padding(horizontal = 24.dp)
            )

            Spacer(modifier = Modifier.height(8.dp))
            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedTextField(
                    value = uiState.name,
                    onValueChange = viewModel::onNameChanged,
                    label = { Text(stringResource(Res.string.name)) },
                    placeholder = { Text("Alex") },
                    modifier = Modifier.weight(1f),
                    singleLine = true,
                    enabled = !uiState.isLoading,
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        unfocusedBorderColor = Color.LightGray,
                        focusedBorderColor = cyanColor
                    )
                )

                OutlinedTextField(
                    value = uiState.surName,
                    onValueChange = viewModel::onSurNameChanged,
                    label = { Text(stringResource(Res.string.surname)) },
                    placeholder = { Text("Rivera") },
                    modifier = Modifier.weight(1f),
                    singleLine = true,
                    enabled = !uiState.isLoading,
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        unfocusedBorderColor = Color.LightGray,
                        focusedBorderColor = cyanColor
                    )
                )
            }

            OutlinedTextField(
                value = uiState.email,
                onValueChange = viewModel::onEmailChanged,
                label = { Text(stringResource(Res.string.email)) },
                placeholder = { Text("your@email.com") },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                singleLine = true,
                enabled = !uiState.isLoading,
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    unfocusedBorderColor = Color.LightGray,
                    focusedBorderColor = cyanColor
                )
            )

            OutlinedTextField(
                value = uiState.password,
                onValueChange = viewModel::onPasswordChanged,
                label = { Text(stringResource(Res.string.password)) },
                placeholder = { Text("Create a password") },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp),
                visualTransformation = PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                singleLine = true,
                enabled = !uiState.isLoading,
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    unfocusedBorderColor = Color.LightGray,
                    focusedBorderColor = cyanColor
                )
            )

            Spacer(modifier = Modifier.height(16.dp))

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
                    isSelected = uiState.selectedGender?.description?.lowercase() == "male",
                    onClick = {
                        uiState.genders.find { it.description.lowercase() == "male" }
                            ?.let { viewModel.onGenderSelected(it) }
                    },
                    modifier = Modifier.weight(1f),
                    selectedColor = cyanColor,
                    enabled = !uiState.isLoading
                )

                GenderButton(
                    text = stringResource(Res.string.female),
                    isSelected = uiState.selectedGender?.description?.lowercase() == "female",
                    onClick = {
                        uiState.genders.find { it.description.lowercase() == "female" }
                            ?.let { viewModel.onGenderSelected(it) }
                    },
                    modifier = Modifier.weight(1f),
                    selectedColor = cyanColor,
                    enabled = !uiState.isLoading
                )

                GenderButton(
                    text = stringResource(Res.string.non_binary),
                    isSelected = uiState.selectedGender?.description?.lowercase() == "non-binary",
                    onClick = {
                        uiState.genders.find { it.description.lowercase() == "non-binary" }
                            ?.let { viewModel.onGenderSelected(it) }
                    },
                    modifier = Modifier.weight(1f),
                    selectedColor = cyanColor,
                    enabled = !uiState.isLoading
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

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
                val maleGender = uiState.genders.find { it.description.lowercase() == "male" }
                val femaleGender = uiState.genders.find { it.description.lowercase() == "female" }
                val hasBothSelected = maleGender != null && femaleGender != null &&
                        uiState.selectedWhoCanTalk.any { it.id == maleGender.id } &&
                        uiState.selectedWhoCanTalk.any { it.id == femaleGender.id }

                GenderButton(
                    text = stringResource(Res.string.male),
                    isSelected = !hasBothSelected && uiState.selectedWhoCanTalk.any { it.description.lowercase() == "male" },
                    onClick = {
                        maleGender?.let { male ->
                            femaleGender?.let { female ->
                                if (uiState.selectedWhoCanTalk.any { it.id == female.id }) {
                                    viewModel.onWhoCanTalkSelected(female)
                                }
                            }
                            viewModel.onWhoCanTalkSelected(male)
                        }
                    },
                    modifier = Modifier.weight(1f),
                    selectedColor = cyanColor,
                    enabled = !uiState.isLoading
                )

                GenderButton(
                    text = stringResource(Res.string.female),
                    isSelected = !hasBothSelected && uiState.selectedWhoCanTalk.any { it.description.lowercase() == "female" },
                    onClick = {
                        femaleGender?.let { female ->
                            maleGender?.let { male ->
                                if (uiState.selectedWhoCanTalk.any { it.id == male.id }) {
                                    viewModel.onWhoCanTalkSelected(male)
                                }
                            }
                            viewModel.onWhoCanTalkSelected(female)
                        }
                    },
                    modifier = Modifier.weight(1f),
                    selectedColor = cyanColor,
                    enabled = !uiState.isLoading
                )

                GenderButton(
                    text = stringResource(Res.string.both),
                    isSelected = hasBothSelected,
                    onClick = {
                        maleGender?.let { male ->
                            femaleGender?.let { female ->
                                val hasEither = uiState.selectedWhoCanTalk.any { it.id == male.id || it.id == female.id }
                                if (!hasEither) {
                                    viewModel.onWhoCanTalkSelected(male)
                                    viewModel.onWhoCanTalkSelected(female)
                                } else {
                                    if (!uiState.selectedWhoCanTalk.any { it.id == male.id }) {
                                        viewModel.onWhoCanTalkSelected(male)
                                    }
                                    if (!uiState.selectedWhoCanTalk.any { it.id == female.id }) {
                                        viewModel.onWhoCanTalkSelected(female)
                                    }
                                }
                            }
                        }
                    },
                    modifier = Modifier.weight(1f),
                    selectedColor = cyanColor,
                    enabled = !uiState.isLoading
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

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
                onClick = viewModel::register,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp)
                    .padding(top = 8.dp, bottom = 24.dp)
                    .height(56.dp),
                enabled = !uiState.isLoading,
                shape = RoundedCornerShape(28.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = cyanColor,
                    disabledContainerColor = cyanColor.copy(alpha = 0.6f)
                )
            ) {
                if (uiState.isLoading) {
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
    }
}

@Composable
private fun GenderButton(
    text: String,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    selectedColor: Color = Color(0xFF00BCD4),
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
        border = ButtonDefaults.outlinedButtonBorder.copy(width = 1.dp)
    ) {
        Text(
            text = text,
            fontSize = 14.sp,
            fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal
        )
    }
}
