package com.estebanl.talktomeappmobile.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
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
    viewModel: ChatViewModel = koinViewModel(),
    onChatClick: (String) -> Unit = {},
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

    Box(
        modifier = Modifier
            .fillMaxSize()
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            horizontalAlignment = Alignment.Start,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            SnackbarHost(snackbarHostState)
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
                        Column(
                            modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onChatClick(chat.chatId) }
                            .padding(vertical = 8.dp)
                        ) {
                            Text(
                                text = chat.lastMessage ?: "New conversation",
                                style = MaterialTheme.typography.bodyMedium
                            )
                            Text(
                                text = "Chat With: ${chat.chatWith}",
                                style = MaterialTheme.typography.bodySmall
                            )
                            chat.lastMessageTimestamp?.let { timestamp ->
                                Text(text = timestamp, style = MaterialTheme.typography.labelSmall)
                            }
                        }
                    }
                }
            }
        }
    }
}
