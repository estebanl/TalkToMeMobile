package com.estebanl.talktomeappmobile.ui.screens

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.estebanl.talktomeappmobile.data.network.models.MessageDto

@Preview(showBackground = true)
@Composable
fun ChatMessageScreenPreview() {
    val messages = listOf(
        MessageDto(id = "1", chatId = "c", senderId = "u1", senderName = "Alice", recipientId = "u2", messageBody = "Hi there"),
        MessageDto(id = "2", chatId = "c", senderId = "u2", senderName = "Bob", recipientId = "u1", messageBody = "Hello!"),
        MessageDto(id = "3", chatId = "c", senderId = "u1", senderName = "Alice", recipientId = "u2", messageBody = "How are you?")
    )

    val snackbarHostState = remember { SnackbarHostState() }

    Surface {
        ChatMessageScreenContent(
            messages = messages,
            currentUserId = "u1",
            message = "",
            onMessageChanged = {},
            onSend = {},
            isSending = false,
            onBackClick = {},
            onVideoCallClick = {},
            snackbarHostState = snackbarHostState,
            modifier = Modifier.fillMaxSize(),
            recipientName = "Bob",
            recipientPhotoUrl = null
        )
    }
}
