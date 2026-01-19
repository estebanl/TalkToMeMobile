package com.estebanl.talktomeappmobile.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBackIos
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.estebanl.talktomeappmobile.data.network.models.MessageDto
import com.estebanl.talktomeappmobile.ui.viewmodel.ChatMessageViewModel
import org.koin.compose.viewmodel.koinViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChatMessageScreen(
    chatId: String,
    viewModel: ChatMessageViewModel = koinViewModel(),
    onBackClick: () -> Unit = {},
    onVideoCallClick: () -> Unit = {},
) {
    val uiState by viewModel.uiState.collectAsState()
    val messagesState by viewModel.messagesState.collectAsState()
    val chatDetailsState by viewModel.chatDetailsState.collectAsState()
    val currentUserId by viewModel.loggedInUserId.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(uiState.errorMessage, messagesState.errorMessage) {
        uiState.errorMessage?.let { snackbarHostState.showSnackbar(it); viewModel.clearMessages() }
        messagesState.errorMessage?.let { snackbarHostState.showSnackbar(it) }
    }

    LaunchedEffect(chatId) {
        viewModel.loadMessages(chatId)
        viewModel.loadChatDetails(chatId)
    }

    ChatMessageScreenContent(
        messages = messagesState.messages,
        currentUserId = currentUserId,
        message = uiState.message,
        onMessageChanged = viewModel::onMessageChanged,
        onSend = {viewModel.sendMessage(chatId)},
        isSending = uiState.isSending,
        recipientName = chatDetailsState.recipientName,
        recipientPhotoUrl = chatDetailsState.recipientPhotoUrl,
        onBackClick = onBackClick,
        onVideoCallClick = onVideoCallClick,
        snackbarHostState = snackbarHostState,
        modifier = Modifier.fillMaxSize()
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChatMessageTopBar(
    displayName: String = "ADD NAME",
    photoUrl: String? = null,
    onBackClick: () -> Unit = {},
    onVideoCallClick: () -> Unit = {}
) {
    CenterAlignedTopAppBar(
        title = {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.padding(vertical = 4.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(Color.LightGray),
                    contentAlignment = Alignment.Center
                ) {
                    if (photoUrl != null) {
                        coil3.compose.AsyncImage(
                            model = photoUrl,
                            contentDescription = "Profile Photo",
                            modifier = Modifier
                                .fillMaxSize()
                                .clip(CircleShape),
                            contentScale = androidx.compose.ui.layout.ContentScale.Crop
                        )
                    }
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(top = 2.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color(0xFFE9E9EB))
                            .padding(horizontal = 8.dp, vertical = 2.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = displayName,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.sp
                            )
                        )
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                            contentDescription = null,
                            modifier = Modifier.size(12.dp),
                            tint = Color.Gray
                        )
                    }
                }
            }
        },
        navigationIcon = {
            IconButton(onClick = onBackClick) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBackIos,
                    contentDescription = "Back",
                    tint = Color(0xFF007AFF) // iOS Blue
                )
            }
        },
        actions = {
            IconButton(onClick = onVideoCallClick) {
                Icon(
                    imageVector = Icons.Default.Videocam,
                    contentDescription = "Video Call",
                    tint = Color(0xFF007AFF)
                )
            }
        },
        colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
            containerColor = Color.White
        )
    )
}

@Composable
fun ChatMessageScreenContent(
    messages: List<MessageDto>,
    currentUserId: String?,
    message: String,
    onMessageChanged: (String) -> Unit,
    onSend: () -> Unit,
    isSending: Boolean,
    recipientName: String,
    recipientPhotoUrl: String?,
    onBackClick: () -> Unit,
    onVideoCallClick: () -> Unit,
    snackbarHostState: SnackbarHostState,
    modifier: Modifier = Modifier
) {
    Box(modifier = modifier.background(Color.White)) {
        Column(modifier = Modifier.fillMaxSize()) {
            ChatMessageTopBar(
                displayName = recipientName,
                photoUrl = recipientPhotoUrl,
                onBackClick = onBackClick,
                onVideoCallClick = onVideoCallClick
            )

            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(2.dp),
                reverseLayout = true
            ) {
                items(messages) { msg ->
                    val isMine = msg.senderId == currentUserId
                    MessageItem(
                        ChatMessage(
                            text = msg.messageBody,
                            isMine = isMine
                        )
                    )
                }
            }

            ChatBottomBar(
                message = message,
                onMessageChanged = onMessageChanged,
                onSend = onSend,
                isSending = isSending
            )
        }

        // simple snackbar host above bottom bar
        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 72.dp)
        )
    }
}

@Composable
fun MessageItem(message: ChatMessage) {
    when {
        message.isTimestamp -> {
            Text(
                text = message.text,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 12.dp),
                textAlign = TextAlign.Center,
                style = MaterialTheme.typography.labelSmall,
                color = Color.Gray
            )
        }
        message.isStatus -> {
            Text(
                text = message.text,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(end = 4.dp),
                textAlign = TextAlign.End,
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                color = Color.Gray
            )
        }
        else -> {
            Box(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = if (message.isMine) Alignment.CenterEnd else Alignment.CenterStart
            ) {
                Surface(
                    color = if (message.isMine) Color(0xFF007AFF) else Color(0xFFE9E9EB),
                    shape = RoundedCornerShape(
                        topStart = 18.dp,
                        topEnd = 18.dp,
                        bottomStart = if (message.isMine) 18.dp else 4.dp,
                        bottomEnd = if (message.isMine) 4.dp else 18.dp
                    ),
                    modifier = Modifier.widthIn(max = 280.dp)
                ) {
                    Text(
                        text = message.text,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        color = if (message.isMine) Color.White else Color.Black,
                        style = MaterialTheme.typography.bodyLarge
                    )
                }
            }
        }
    }
}

@Composable
fun ChatBottomBar(
    message: String,
    onMessageChanged: (String) -> Unit,
    onSend: () -> Unit,
    isSending: Boolean
) {
    Surface(
        color = Color.White,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .padding(horizontal = 8.dp, vertical = 8.dp)
                .navigationBarsPadding()
                .imePadding(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = { },
                modifier = Modifier.size(36.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = "Add",
                    tint = Color.Gray,
                    modifier = Modifier
                        .size(24.dp)
                        .clip(CircleShape)
                        .background(Color(0xFFE9E9EB))
                        .padding(4.dp)
                )
            }

            Spacer(modifier = Modifier.width(4.dp))

            OutlinedTextField(
                value = message,
                onValueChange = onMessageChanged,
                label = { Text("Message") },
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 36.dp, max = 120.dp),
                singleLine = true,
                enabled = !isSending,
                keyboardOptions = KeyboardOptions(
                    imeAction = ImeAction.Send
                ),
                keyboardActions = KeyboardActions(
                    onSend = {
                        if (!isSending && message.isNotBlank()) {
                            onSend()
                        }
                    }
                )
            )

            Spacer(modifier = Modifier.width(8.dp))

            Button(
                onClick = onSend,
                enabled = !isSending
            ) {
                if (isSending) {
                    CircularProgressIndicator(modifier = Modifier.height(20.dp))
                } else {
                    Text(text = "Send")
                }
            }
        }
    }
}

data class ChatMessage(
    val text: String,
    val isMine: Boolean = false,
    val isTimestamp: Boolean = false,
    val isStatus: Boolean = false
)
