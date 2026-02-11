package com.estebanl.talktomeappmobile.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil3.compose.AsyncImage
import com.estebanl.talktomeappmobile.ui.components.RoundedSnackbarHost
import com.estebanl.talktomeappmobile.ui.theme.AppTheme
import com.estebanl.talktomeappmobile.ui.viewmodel.StartChatViewModel
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.ui.tooling.preview.Preview
import org.koin.compose.viewmodel.koinViewModel
import talktomeappmobile.composeapp.generated.resources.Res
import talktomeappmobile.composeapp.generated.resources.active_now
import talktomeappmobile.composeapp.generated.resources.content_desc_close
import talktomeappmobile.composeapp.generated.resources.message_location_hint
import talktomeappmobile.composeapp.generated.resources.meters_away
import talktomeappmobile.composeapp.generated.resources.say_something_nice
import talktomeappmobile.composeapp.generated.resources.send_message
import talktomeappmobile.composeapp.generated.resources.start_chat_with

/**
 * Stateful container for the Start Chat screen.
 * Manages ViewModel integration and side effects.
 */
@Composable
fun StartChatScreen(
    userId: String,
    fullName: String,
    profilePhotoUrl: String?,
    distance: String?,
    onDismiss: () -> Unit,
    viewModel: StartChatViewModel = koinViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(uiState.errorMessage, uiState.successMessage) {
        uiState.errorMessage?.let { message ->
            snackbarHostState.showSnackbar(message)
            viewModel.clearMessages()
        }
        uiState.successMessage?.let { message ->
            snackbarHostState.showSnackbar(message)
            viewModel.clearMessages()
            onDismiss()
        }
    }

    StartChatDialog(
        fullName = fullName,
        profilePhotoUrl = profilePhotoUrl,
        distance = distance,
        message = uiState.message,
        isSending = uiState.isSending,
        onDismiss = onDismiss,
        onMessageChange = viewModel::onMessageChanged,
        onSendMessage = { viewModel.sendMessage(userId) },
        snackbarHostState = snackbarHostState
    )
}

/**
 * Stateless dialog component for starting a chat.
 * Pure presentation with no internal state.
 */
@Composable
fun StartChatDialog(
    fullName: String,
    profilePhotoUrl: String?,
    distance: String?,
    message: String,
    isSending: Boolean,
    onDismiss: () -> Unit,
    onMessageChange: (String) -> Unit,
    onSendMessage: () -> Unit,
    snackbarHostState: SnackbarHostState,
    modifier: Modifier = Modifier
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = modifier
                .fillMaxWidth(0.9f)
                .padding(vertical = 48.dp),
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.surface
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .imePadding()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Header with drag handle and close button
                Box(
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopCenter)
                            .width(40.dp)
                            .height(4.dp)
                            .clip(RoundedCornerShape(2.dp))
                            .background(MaterialTheme.colorScheme.outlineVariant)
                    )
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.align(Alignment.TopEnd)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = stringResource(Res.string.content_desc_close),
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                UserProfileHeader(
                    fullName = fullName,
                    profilePhotoUrl = profilePhotoUrl
                )

                Spacer(modifier = Modifier.height(16.dp))

                UserInfoSection(
                    fullName = fullName,
                    distance = distance
                )

                Spacer(modifier = Modifier.height(16.dp))

                MessageInputSection(
                    message = message,
                    onMessageChange = onMessageChange,
                    enabled = !isSending
                )

                Spacer(modifier = Modifier.height(16.dp))

                SendMessageButton(
                    onClick = onSendMessage,
                    enabled = message.isNotBlank() && !isSending,
                    isLoading = isSending,
                    modifier = Modifier.fillMaxWidth()
                )

                RoundedSnackbarHost(snackbarHostState)
            }
        }
    }
}

/**
 * Stateless component displaying user profile avatar with online indicator.
 */
@Composable
fun UserProfileHeader(
    fullName: String,
    profilePhotoUrl: String?,
    modifier: Modifier = Modifier,
    size: Dp = 100.dp
) {
    Box(modifier = modifier) {
        if (profilePhotoUrl != null) {
            AsyncImage(
                model = profilePhotoUrl,
                contentDescription = fullName,
                modifier = Modifier
                    .size(size)
                    .clip(CircleShape),
                contentScale = ContentScale.Crop
            )
        } else {
            Box(
                modifier = Modifier
                    .size(size)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primary),
                contentAlignment = Alignment.Center
            ) {
                val initials = fullName.trim().split(" ")
                    .take(2)
                    .mapNotNull { it.firstOrNull()?.uppercase() }
                    .joinToString("")
                    .ifEmpty { "?" }
                Text(
                    text = initials,
                    color = MaterialTheme.colorScheme.onPrimary,
                    fontSize = 32.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
        // Online indicator badge
        Box(
            modifier = Modifier
                .size(size * 0.2f)
                .clip(CircleShape)
                .background(Color(0xFF4CAF50))
                .align(Alignment.BottomEnd)
        )
    }
}

/**
 * Stateless component displaying user information (name, distance, status).
 */
@Composable
fun UserInfoSection(
    fullName: String,
    distance: String?,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = stringResource(Res.string.start_chat_with, fullName),
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(8.dp))

        Row(
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (distance != null) {
                Icon(
                    imageVector = Icons.Default.LocationOn,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = stringResource(Res.string.meters_away, distance),
                    fontSize = 14.sp,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Medium
                )
                Text(
                    text = " • ",
                    fontSize = 14.sp,
                    color = MaterialTheme.colorScheme.primary
                )
            }
            Text(
                text = stringResource(Res.string.active_now),
                fontSize = 14.sp,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Medium
            )
        }
    }
}

/**
 * Stateless component for message input with location hint.
 */
@Composable
fun MessageInputSection(
    message: String,
    onMessageChange: (String) -> Unit,
    enabled: Boolean,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        OutlinedTextField(
            value = message,
            onValueChange = onMessageChange,
            placeholder = {
                Text(
                    text = stringResource(Res.string.say_something_nice),
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
                )
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(120.dp),
            enabled = enabled,
            shape = RoundedCornerShape(16.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = MaterialTheme.colorScheme.outlineVariant,
                unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant,
                disabledBorderColor = MaterialTheme.colorScheme.outlineVariant,
                focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                disabledContainerColor = MaterialTheme.colorScheme.surfaceVariant
            )
        )

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = stringResource(Res.string.message_location_hint),
            fontSize = 12.sp,
            color = MaterialTheme.colorScheme.primary,
            textAlign = TextAlign.Center
        )
    }
}

/**
 * Stateless component for send message button with loading state.
 */
@Composable
fun SendMessageButton(
    onClick: () -> Unit,
    enabled: Boolean,
    isLoading: Boolean,
    modifier: Modifier = Modifier
) {
    Button(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier.height(56.dp),
        shape = RoundedCornerShape(28.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = MaterialTheme.colorScheme.primary,
            disabledContainerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)
        )
    ) {
        if (isLoading) {
            CircularProgressIndicator(
                modifier = Modifier.size(24.dp),
                color = MaterialTheme.colorScheme.onPrimary
            )
        } else {
            Icon(
                imageVector = Icons.Default.LocationOn,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onPrimary,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = stringResource(Res.string.send_message),
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onPrimary
            )
        }
    }
}

// ============================================================
// PREVIEW FUNCTIONS
// ============================================================

@Preview
@Composable
fun PreviewStartChatDialog() {
    AppTheme {
        StartChatDialog(
            fullName = "Sarah Johnson",
            profilePhotoUrl = null,
            distance = "150",
            message = "",
            isSending = false,
            onDismiss = {},
            onMessageChange = {},
            onSendMessage = {},
            snackbarHostState = remember { SnackbarHostState() }
        )
    }
}

@Preview
@Composable
fun PreviewStartChatDialogWithMessage() {
    AppTheme {
        StartChatDialog(
            fullName = "Marcus Chen",
            profilePhotoUrl = null,
            distance = "75",
            message = "Hey! Are you at the coffee shop?",
            isSending = false,
            onDismiss = {},
            onMessageChange = {},
            onSendMessage = {},
            snackbarHostState = remember { SnackbarHostState() }
        )
    }
}

@Preview
@Composable
fun PreviewStartChatDialogSending() {
    AppTheme {
        StartChatDialog(
            fullName = "Emma Rodriguez",
            profilePhotoUrl = null,
            distance = null,
            message = "Nice to meet you!",
            isSending = true,
            onDismiss = {},
            onMessageChange = {},
            onSendMessage = {},
            snackbarHostState = remember { SnackbarHostState() }
        )
    }
}

@Preview
@Composable
fun PreviewUserProfileHeaderWithPhoto() {
    AppTheme {
        Surface {
            UserProfileHeader(
                fullName = "Alex Turner",
                profilePhotoUrl = "https://picsum.photos/200",
                modifier = Modifier.padding(16.dp)
            )
        }
    }
}

@Preview
@Composable
fun PreviewUserProfileHeaderWithInitials() {
    AppTheme {
        Surface {
            UserProfileHeader(
                fullName = "Sarah Johnson",
                profilePhotoUrl = null,
                modifier = Modifier.padding(16.dp)
            )
        }
    }
}

@Preview
@Composable
fun PreviewUserInfoSection() {
    AppTheme {
        Surface {
            UserInfoSection(
                fullName = "Michael Anderson",
                distance = "200",
                modifier = Modifier.padding(16.dp)
            )
        }
    }
}

@Preview
@Composable
fun PreviewUserInfoSectionNoDistance() {
    AppTheme {
        Surface {
            UserInfoSection(
                fullName = "Jessica Lee",
                distance = null,
                modifier = Modifier.padding(16.dp)
            )
        }
    }
}

@Preview
@Composable
fun PreviewMessageInputSection() {
    AppTheme {
        Surface {
            var message by remember { mutableStateOf("Hello there! Looking forward to meeting you.") }
            MessageInputSection(
                message = message,
                onMessageChange = { message = it },
                enabled = true,
                modifier = Modifier.padding(16.dp)
            )
        }
    }
}

@Preview
@Composable
fun PreviewMessageInputSectionDisabled() {
    AppTheme {
        Surface {
            MessageInputSection(
                message = "Sending...",
                onMessageChange = {},
                enabled = false,
                modifier = Modifier.padding(16.dp)
            )
        }
    }
}

@Preview
@Composable
fun PreviewSendMessageButton() {
    AppTheme {
        Surface {
            SendMessageButton(
                onClick = {},
                enabled = true,
                isLoading = false,
                modifier = Modifier
                    .padding(16.dp)
                    .fillMaxWidth()
            )
        }
    }
}

@Preview
@Composable
fun PreviewSendMessageButtonDisabled() {
    AppTheme {
        Surface {
            SendMessageButton(
                onClick = {},
                enabled = false,
                isLoading = false,
                modifier = Modifier
                    .padding(16.dp)
                    .fillMaxWidth()
            )
        }
    }
}

@Preview
@Composable
fun PreviewSendMessageButtonLoading() {
    AppTheme {
        Surface {
            SendMessageButton(
                onClick = {},
                enabled = false,
                isLoading = true,
                modifier = Modifier
                    .padding(16.dp)
                    .fillMaxWidth()
            )
        }
    }
}
