package com.estebanl.talktomeappmobile.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Navigation
import androidx.compose.material.icons.outlined.EmojiEmotions
import androidx.compose.material3.Card
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow.Companion.Ellipsis
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import com.estebanl.talktomeappmobile.data.network.models.MessageDto
import com.estebanl.talktomeappmobile.ui.components.RoundedSnackbarHost
import com.estebanl.talktomeappmobile.ui.theme.AppTheme
import com.estebanl.talktomeappmobile.ui.viewmodel.ChatMessageViewModel
import com.estebanl.talktomeappmobile.utils.formatFullDateTime
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.ui.tooling.preview.Preview
import org.koin.compose.viewmodel.koinViewModel
import talktomeappmobile.composeapp.generated.resources.Res
import talktomeappmobile.composeapp.generated.resources.back

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChatMessageScreen(
    chatId: String,
    viewModel: ChatMessageViewModel = koinViewModel(),
    onBackClick: () -> Unit = {},
    onInfoClick: () -> Unit = {},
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
        onInfoClick = onInfoClick,
        snackbarHostState = snackbarHostState,
        modifier = Modifier.fillMaxSize()
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChatMessageTopBar(
    displayName: String = "Name",
    photoUrl: String? = null,
    onBackClick: () -> Unit = {},
    onInfoClick: () -> Unit = {}
) {
    CenterAlignedTopAppBar(
        title = {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                if (photoUrl != null) {
                    AsyncImage(
                        model = photoUrl,
                        contentDescription = "Profile Photo",
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape),
                        contentScale = androidx.compose.ui.layout.ContentScale.Crop
                    )
                }
                Text(
                    text = displayName,
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 1,
                    overflow = Ellipsis
                )
            }
        },
        navigationIcon = {
            IconButton(onClick = { onBackClick() }) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = stringResource(Res.string.back)
                )
            }
        },
        actions = {
            IconButton(onClick = { onInfoClick() }) {
                Icon(
                    imageVector = Icons.Default.Info,
                    contentDescription = stringResource(Res.string.back)
                )
            }
        },
        windowInsets = WindowInsets(0.dp)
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
    onInfoClick: () -> Unit,
    snackbarHostState: SnackbarHostState,
    modifier: Modifier = Modifier
) {
    val focusManager = LocalFocusManager.current
    
    Box(modifier = modifier) {
        Column(modifier = Modifier.fillMaxSize()) {
            ChatMessageTopBar(
                displayName = recipientName,
                photoUrl = recipientPhotoUrl,
                onBackClick = onBackClick,
                onInfoClick = onInfoClick
            )

            Box(
                modifier = Modifier
                    .weight(1f)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null
                    ) {
                        focusManager.clearFocus()
                    }
            ) {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    reverseLayout = true
                ) {
                    item {
                        Spacer(modifier = Modifier.height(8.dp))
                    }

                    item {
                        ProximityCard(
                            recipientName = recipientName,
                            distance = "50m",
                            status = "Walking towards your location"
                        )
                    }

                    items(messages) { msg ->
                        val isMine = msg.senderId == currentUserId
                        MessageItem(
                            ChatMessage(
                                text = msg.messageBody,
                                isMine = isMine,
                                timestamp = msg.createdAt
                            )
                        )
                    }
                }
            }

            ChatBottomBar(
                message = message,
                onMessageChanged = onMessageChanged,
                onSend = onSend,
                isSending = isSending
            )
        }

        RoundedSnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 72.dp)
        )
    }
}

@Composable
fun ProximityCard(
    recipientName: String,
    distance: String,
    status: String
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        shape = RoundedCornerShape(16.dp)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(MaterialTheme.colorScheme.primary),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Navigation,
                    contentDescription = "Navigation",
                    tint = Color.White,
                    modifier = Modifier.size(28.dp)
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "$recipientName is $distance away",
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontWeight = FontWeight.SemiBold
                    ),
                )
                Text(
                    text = status,
                    style = MaterialTheme.typography.bodySmall,
                )
            }
        }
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
            )
        }
        else -> {
            Column(
                modifier = Modifier.fillMaxWidth().padding(bottom = 4.dp),
                horizontalAlignment = if (message.isMine) Alignment.End else Alignment.Start
            ) {
                Row(
                    verticalAlignment = Alignment.Bottom,
                    horizontalArrangement = if (message.isMine) Arrangement.End else Arrangement.Start
                ) {
                    if (!message.isMine) {
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .clip(CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                    }

                    Surface(
                        color = if (message.isMine) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                        shape = RoundedCornerShape(
                            topStart = 18.dp,
                            topEnd = 18.dp,
                            bottomStart = if (message.isMine) 18.dp else 4.dp,
                            bottomEnd = if (message.isMine) 4.dp else 18.dp
                        ),
                        modifier = Modifier.widthIn(max = 260.dp)
                    ) {
                        Text(
                            text = message.text,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                            style = MaterialTheme.typography.bodyMedium.copy(
                                fontSize = 15.sp
                            )
                        )
                    }
                }

                message.timestamp?.let {
                    Text(
                        text = formatFullDateTime(it),
                        modifier = Modifier.padding(top = 4.dp, start = if (message.isMine) 0.dp else 40.dp),
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = 11.sp
                        ),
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
    Surface(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .padding(horizontal = 12.dp)
                .imePadding(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = { },
                modifier = Modifier.size(40.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = "Add",
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.width(8.dp))

            Surface(
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(24.dp),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    BasicTextField(
                        value = message,
                        onValueChange = onMessageChanged,
                        modifier = Modifier.weight(1f),
                        enabled = !isSending,
                        textStyle = MaterialTheme.typography.bodyMedium,
                        keyboardOptions = KeyboardOptions.Default,
                        keyboardActions = KeyboardActions.Default,
                        decorationBox = { innerTextField ->
                            if (message.isEmpty()) {
                                Text(
                                    text = "Message...",
                                    style = MaterialTheme.typography.bodyMedium
                                )
                            }
                            innerTextField()
                        }
                    )

                    IconButton(
                        onClick = { },
                        modifier = Modifier.size(24.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.EmojiEmotions,
                            contentDescription = "Emoji",
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.width(8.dp))

            IconButton(
                onClick = onSend,
                enabled = !isSending && message.isNotBlank(),
                modifier = Modifier.size(40.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(
                            if (message.isNotBlank() && !isSending) MaterialTheme.colorScheme.primary
                            else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.12f)
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    if (isSending) {
                        CircularProgressIndicator(modifier = Modifier.size(20.dp))
                    } else {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.Send,
                            contentDescription = "Send",
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }
    }
}

data class ChatMessage(
    val text: String,
    val isMine: Boolean = false,
    val isTimestamp: Boolean = false,
    val isStatus: Boolean = false,
    val timestamp: String? = null
)

@Preview(showBackground = true)
@Composable
fun ChatMessageScreenPreview() {
    val messages = listOf(
        MessageDto(id = "1", chatId = "c", senderId = "u1", senderName = "Alice", recipientId = "u2", messageBody = "Hi there", createdAt = "2026-01-28T17:57:28.351856Z"),
        MessageDto(id = "2", chatId = "c", senderId = "u2", senderName = "Bob", recipientId = "u1", messageBody = "Hello!", createdAt = "2026-01-28T16:57:28.351856Z"),
        MessageDto(id = "3", chatId = "c", senderId = "u1", senderName = "Alice", recipientId = "u2", messageBody = "How are you?", createdAt = "2026-01-28T18:57:28.351856Z")
    )

    val snackbarHostState = remember { SnackbarHostState() }

    AppTheme {
        ChatMessageScreenContent(
            messages = messages,
            currentUserId = "u1",
            message = "",
            onMessageChanged = {},
            onSend = {},
            isSending = false,
            onBackClick = {},
            snackbarHostState = snackbarHostState,
            modifier = Modifier.fillMaxSize(),
            recipientName = "Bob",
            onInfoClick = {},
            recipientPhotoUrl = null,
        )
    }
}
