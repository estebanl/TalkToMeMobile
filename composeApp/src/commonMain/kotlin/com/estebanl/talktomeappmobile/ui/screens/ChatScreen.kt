package com.estebanl.talktomeappmobile.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.clickable
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.estebanl.talktomeappmobile.ui.viewmodel.ChatViewModel
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun ChatScreen(
    userId: String? = null,
    fullName: String? = null,
    username: String? = null,
    viewModel: ChatViewModel = koinViewModel(),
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
        }
    }

    // No Scaffold here — the app has a top-level Scaffold. Use local SnackbarHost and a header Text instead.
    Box(modifier = Modifier
        .fillMaxSize()) {

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            horizontalAlignment = Alignment.Start,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Place a local snackbar host so messages can be shown without adding another Scaffold
            SnackbarHost(snackbarHostState)

            Text(
                text = fullName?.takeIf { it.isNotBlank() }?.let { "Chat with $it" } ?: "Chat",
                style = MaterialTheme.typography.headlineLarge
            )

            if (!username.isNullOrBlank()) {
                Text(text = "@${username}", style = MaterialTheme.typography.bodyMedium)
            }

            if (!userId.isNullOrBlank()) {
                Text(text = "User ID: ${userId}", style = MaterialTheme.typography.bodySmall)
            }

            Spacer(modifier = Modifier.height(8.dp))

            if (userId.isNullOrBlank()) {
                val chatsState by viewModel.chatsState.collectAsState()

                LaunchedEffect(chatsState.errorMessage) {
                    chatsState.errorMessage?.let { message ->
                        snackbarHostState.showSnackbar(message)
                        viewModel.clearChatsError()
                    }
                }

                if (chatsState.isLoading) {
                    CircularProgressIndicator()
                } else if (chatsState.chats.isEmpty()) {
                    Text(text = "No conversations yet", style = MaterialTheme.typography.bodyMedium)
                } else {
                    LazyColumn(modifier = Modifier.fillMaxWidth()) {
                        items(chatsState.chats) { chat ->
                            Column(modifier = Modifier
                                .fillMaxWidth()
                                .clickable { /* TODO: navigate to selected chat */ }
                                .padding(vertical = 8.dp)
                            ) {
                                Text(text = chat.lastMessage ?: "New conversation", style = MaterialTheme.typography.bodyMedium)
                                Text(text = "Participants: ${chat.participantIds.joinToString(", ")}", style = MaterialTheme.typography.bodySmall)
                                chat.lastMessageTimestamp?.let { timestamp ->
                                    Text(text = timestamp, style = MaterialTheme.typography.labelSmall)
                                }
                            }
                        }
                    }
                }
            } else {
                Text(text = "Your conversations will appear here", style = MaterialTheme.typography.bodyMedium)
            }

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(
                value = uiState.message,
                onValueChange = viewModel::onMessageChanged,
                label = { Text("Message") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                enabled = !uiState.isSending
            )

            Button(
                onClick = { viewModel.sendMessage(userId) },
                enabled = uiState.message.isNotBlank() && !uiState.isSending,
                modifier = Modifier.align(Alignment.End)
            ) {
                if (uiState.isSending) {
                    CircularProgressIndicator(modifier = Modifier.height(24.dp))
                } else {
                    Text("Send")
                }
            }
        }
    }
}
 

