package com.estebanl.talktomeappmobile.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Message
import androidx.compose.material.icons.filled.Create
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import com.estebanl.talktomeappmobile.data.network.models.ChatItemDto
import com.estebanl.talktomeappmobile.data.network.models.ChatParticipant
import com.estebanl.talktomeappmobile.ui.components.RoundedSnackbarHost
import com.estebanl.talktomeappmobile.ui.theme.AppTheme
import com.estebanl.talktomeappmobile.ui.viewmodel.ChatViewModel
import com.estebanl.talktomeappmobile.utils.formatTimestamp
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.ui.tooling.preview.Preview
import org.koin.compose.viewmodel.koinViewModel
import talktomeappmobile.composeapp.generated.resources.Res
import talktomeappmobile.composeapp.generated.resources.find_people_nearby
import talktomeappmobile.composeapp.generated.resources.looking_for_more_connections
import talktomeappmobile.composeapp.generated.resources.no_conversations_yet

@Composable
fun ChatScreen(
    viewModel: ChatViewModel = koinViewModel(),
    onChatClick: (String) -> Unit = {},
    onFindUsersClick: () -> Unit = {},
    onNewChatClick: () -> Unit = {}
) {
    val uiState by viewModel.uiState.collectAsState()
    val chatsState by viewModel.chatsState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }

    var searchQuery by remember { mutableStateOf("") }
    var selectedTabIndex by remember { mutableStateOf(0) }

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

    LaunchedEffect(chatsState.errorMessage) {
        chatsState.errorMessage?.let { message ->
            snackbarHostState.showSnackbar(message)
            viewModel.clearChatsError()
        }
    }

    ChatScreenContent(
        chats = chatsState.chats,
        isLoading = chatsState.isLoading,
        searchQuery = searchQuery,
        onSearchQueryChange = { searchQuery = it },
        selectedTabIndex = selectedTabIndex,
        onTabSelected = { selectedTabIndex = it },
        onChatClick = onChatClick,
        onFindPeopleClick = onFindUsersClick,
        onNewChatClick = onNewChatClick,
        snackbarHostState = snackbarHostState
    )
}

@Composable
fun ChatScreenContent(
    chats: List<ChatItemDto>,
    isLoading: Boolean,
    searchQuery: String,
    onSearchQueryChange: (String) -> Unit,
    selectedTabIndex: Int,
    onTabSelected: (Int) -> Unit,
    onChatClick: (String) -> Unit,
    onFindPeopleClick: () -> Unit,
    onNewChatClick: () -> Unit,
    snackbarHostState: SnackbarHostState,
    modifier: Modifier = Modifier
) {
    val tabs = listOf("All Chats", "Nearby (2km)", "Events")

    Box(
        modifier = modifier
            .fillMaxSize()
    ) {
        Column(
            modifier = Modifier.fillMaxSize()
        ) {
            ChatHeader(
                onNewChatClick = onNewChatClick
            )

            ChatSearchBar(
                searchQuery = searchQuery,
                onSearchQueryChange = onSearchQueryChange
            )

            ChatTabRow(
                tabs = tabs,
                selectedTabIndex = selectedTabIndex,
                onTabSelected = onTabSelected,
            )

            Spacer(modifier = Modifier.height(16.dp))

            if (isLoading) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            } else if (chats.isEmpty()) {
                EmptyChatState(
                    onFindPeopleClick = onFindPeopleClick
                )
            } else {
                ChatList(
                    chats = chats,
                    onChatClick = onChatClick,
                    onFindPeopleClick = onFindPeopleClick
                )
            }
        }

        RoundedSnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier.align(Alignment.BottomCenter)
        )
    }
}

@Composable
fun ChatHeader(
    onNewChatClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 16.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.Message,
                contentDescription = "Messages",
                modifier = Modifier
                    .size(32.dp)
                    .padding(6.dp)
            )
            Spacer(modifier = Modifier.width(12.dp))
            Text(
                text = "Messages",
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
            )
        }
        IconButton(
            onClick = onNewChatClick,
            modifier = Modifier
        ) {
            Icon(
                imageVector = Icons.Default.Create,
                contentDescription = "New Message",
            )
        }
    }
}

@Composable
fun ChatSearchBar(
    searchQuery: String,
    onSearchQueryChange: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    TextField(
        value = searchQuery,
        onValueChange = onSearchQueryChange,
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        placeholder = {
            Text(
                "Search conversations...",
            )
        },
        leadingIcon = {
            Icon(
                imageVector = Icons.Default.Search,
                contentDescription = "Search",
            )
        },
        shape = RoundedCornerShape(16.dp)
    )
}

@Composable
fun ChatTabRow(
    tabs: List<String>,
    selectedTabIndex: Int,
    onTabSelected: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyRow(
        modifier = modifier.fillMaxWidth(),
        contentPadding = PaddingValues(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(tabs.size) { index ->
            val title = tabs[index]
            val isSelected = selectedTabIndex == index
            FilterChip(
                selected = isSelected,
                onClick = { onTabSelected(index) },
                label = {
                    Text(
                        text = title,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                        fontSize = 14.sp
                    )
                },
            )
        }
    }
}

@Composable
fun EmptyChatState(
    onFindPeopleClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = stringResource(Res.string.no_conversations_yet),
            style = MaterialTheme.typography.bodyLarge,
        )
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = stringResource(Res.string.looking_for_more_connections),
            style = MaterialTheme.typography.bodyMedium,
        )
        Spacer(modifier = Modifier.height(16.dp))
        Button(
            onClick = onFindPeopleClick,
            shape = RoundedCornerShape(24.dp)
        ) {
            Icon(
                imageVector = Icons.Default.Search,
                contentDescription = null,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(stringResource(Res.string.find_people_nearby))
        }
    }
}

@Composable
fun ChatList(
    chats: List<ChatItemDto>,
    onChatClick: (String) -> Unit,
    onFindPeopleClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp)
    ) {
        items(chats) { chat ->
            ChatListItem(
                chat = chat,
                onClick = { onChatClick(chat.chatId) }
            )
        }
        item {
            Spacer(modifier = Modifier.height(16.dp))
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = stringResource(Res.string.looking_for_more_connections),
                    style = MaterialTheme.typography.bodyMedium,
                )
                Spacer(modifier = Modifier.height(12.dp))
                Button(
                    onClick = onFindPeopleClick,
                    shape = RoundedCornerShape(24.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Search,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(stringResource(Res.string.find_people_nearby))
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
fun ChatListItem(
    chat: ChatItemDto,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val participant = chat.participants.firstOrNull()

    Card(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp)
            .clickable(onClick = onClick),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        shape = RoundedCornerShape(16.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            ChatParticipantAvatar(
                participant = participant,
            )

            Spacer(modifier = Modifier.width(12.dp))

            ChatItemInfo(
                participantName = participant?.fullName ?: "Unknown",
                lastMessage = chat.lastMessage ?: "New conversation",
                modifier = Modifier.weight(1f)
            )

            Spacer(modifier = Modifier.width(8.dp))

            ChatItemMetadata(
                timestamp = chat.lastMessageTimestamp,
                showUnreadBadge = true
            )
        }
    }
}

@Composable
fun ChatParticipantAvatar(
    participant: ChatParticipant?,
    modifier: Modifier = Modifier
) {
    Box(modifier = modifier) {
        if (participant?.profilePhotoUrl != null) {
            AsyncImage(
                model = participant.profilePhotoUrl,
                contentDescription = "Profile Picture",
                modifier = Modifier
                    .size(56.dp)
                    .clip(CircleShape),
                contentScale = ContentScale.Crop
            )
        } else {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = participant?.fullName?.take(2) ?: "??",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                )
            }
        }

        Box(
            modifier = Modifier
                .size(16.dp)
                .clip(CircleShape)
                .align(Alignment.BottomEnd)
        )
    }
}

@Composable
fun ChatItemInfo(
    participantName: String,
    lastMessage: String,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = participantName,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f, fill = false)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "• ${(100..5000).random()}m away",
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium
            )
        }

        Spacer(modifier = Modifier.height(4.dp))

        Text(
            text = lastMessage,
            fontSize = 14.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
fun ChatItemMetadata(
    timestamp: String?,
    showUnreadBadge: Boolean,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.End
    ) {
        Text(
            text = formatTimestamp(timestamp),
            fontSize = 12.sp,
        )

        if (showUnreadBadge) {
            Spacer(modifier = Modifier.height(4.dp))
            Box(
                modifier = Modifier
                    .size(20.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "1",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}



@Preview(showBackground = true)
@Composable
private fun ChatHeaderPreview() {
    AppTheme {
        ChatHeader(
            onNewChatClick = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun ChatSearchBarPreview() {
    AppTheme {
        ChatSearchBar(
            searchQuery = "John Doe",
            onSearchQueryChange = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun ChatTabRowPreview() {
    AppTheme {
        ChatTabRow(
            tabs = listOf("All Chats", "Nearby (2km)", "Events"),
            selectedTabIndex = 0,
            onTabSelected = {},
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun EmptyChatStatePreview() {
    AppTheme {
        EmptyChatState(
            onFindPeopleClick = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun ChatParticipantAvatarPreview() {
    AppTheme {
        ChatParticipantAvatar(
            participant = ChatParticipant(
                id = "1",
                fullName = "John Doe",
                username = "johndoe",
                profilePhotoUrl = null
            ),
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun ChatItemInfoPreview() {
    AppTheme {
        ChatItemInfo(
            participantName = "John Doe",
            lastMessage = "Hey! How are you doing?",
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun ChatItemInfoLongMessagePreview() {
    AppTheme {
        ChatItemInfo(
            participantName = "Jane Smith",
            lastMessage = "Hey! I wanted to let you know that I'm going to be a bit late today because of the traffic. I'll be there as soon as I can!",
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun ChatItemInfoVeryLongMessagePreview() {
    AppTheme {
        ChatItemInfo(
            participantName = "Mike Johnson",
            lastMessage = "This is an extremely long message that goes on and on and on and should definitely be truncated with an ellipsis because it contains way too much text to fit in a single line and would break the entire UI layout if we didn't handle it properly with the TextOverflow.Ellipsis property",
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun ChatItemInfoLongNameAndMessagePreview() {
    AppTheme {
        ChatItemInfo(
            participantName = "Alexander Christopher Montgomery",
            lastMessage = "This is also a very long message combined with a long name to test the worst case scenario for our UI layout",
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun ChatItemMetadataPreview() {
    AppTheme {
        ChatItemMetadata(
            timestamp = "2 hours ago",
            showUnreadBadge = true
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun ChatListItemPreview() {
    AppTheme {
        ChatListItem(
            chat = ChatItemDto(
                chatId = "1",
                participants = listOf(
                    ChatParticipant(
                        id = "1",
                        fullName = "John Doe",
                        username = "johndoe",
                        profilePhotoUrl = null
                    )
                ),
                lastMessage = "Hey! How are you doing?",
                lastMessageTimestamp = "2 hours ago"
            ),
            onClick = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun ChatListItemLongMessagePreview() {
    AppTheme {
        ChatListItem(
            chat = ChatItemDto(
                chatId = "1",
                participants = listOf(
                    ChatParticipant(
                        id = "1",
                        fullName = "Sarah Johnson",
                        username = "sarahj",
                        profilePhotoUrl = null
                    )
                ),
                lastMessage = "Hey! I wanted to let you know that I'm going to be running late for our meeting today because there's unexpected traffic on the highway. I'll be there as soon as I possibly can!",
                lastMessageTimestamp = "5 min ago"
            ),
            onClick = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun ChatListItemLongNameAndMessagePreview() {
    AppTheme {
        ChatListItem(
            chat = ChatItemDto(
                chatId = "1",
                participants = listOf(
                    ChatParticipant(
                        id = "1",
                        fullName = "Alexander Christopher Montgomery III",
                        username = "alexmontgomery",
                        profilePhotoUrl = null
                    )
                ),
                lastMessage = "This is an extremely long message that should be truncated properly because it contains way too much text to fit in a single line without breaking the UI layout completely",
                lastMessageTimestamp = "Yesterday"
            ),
            onClick = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun ChatListItemEmptyMessagePreview() {
    AppTheme {
        ChatListItem(
            chat = ChatItemDto(
                chatId = "1",
                participants = listOf(
                    ChatParticipant(
                        id = "1",
                        fullName = "Emma Wilson",
                        username = "emmaw",
                        profilePhotoUrl = null
                    )
                ),
                lastMessage = null,
                lastMessageTimestamp = "Just now"
            ),
            onClick = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun ChatListPreview() {
    AppTheme {
        val sampleChats = listOf(
            ChatItemDto(
                chatId = "1",
                participants = listOf(
                    ChatParticipant(
                        id = "1",
                        fullName = "John Doe",
                        username = "johndoe",
                        profilePhotoUrl = null
                    )
                ),
                lastMessage = "Hey! How are you doing?",
                lastMessageTimestamp = "2 hours ago"
            ),
            ChatItemDto(
                chatId = "2",
                participants = listOf(
                    ChatParticipant(
                        id = "2",
                        fullName = "Jane Smith",
                        username = "janesmith",
                        profilePhotoUrl = null
                    )
                ),
                lastMessage = "See you tomorrow!",
                lastMessageTimestamp = "Yesterday"
            ),
            ChatItemDto(
                chatId = "3",
                participants = listOf(
                    ChatParticipant(
                        id = "3",
                        fullName = "Mike Johnson",
                        username = "mikej",
                        profilePhotoUrl = null
                    )
                ),
                lastMessage = "Thanks for the help!",
                lastMessageTimestamp = "3 days ago"
            )
        )

        ChatList(
            chats = sampleChats,
            onChatClick = {},
            onFindPeopleClick = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun ChatListLongMessagesPreview() {
    AppTheme {
        val sampleChats = listOf(
            ChatItemDto(
                chatId = "1",
                participants = listOf(
                    ChatParticipant(
                        id = "1",
                        fullName = "Sarah Martinez",
                        username = "sarahm",
                        profilePhotoUrl = null
                    )
                ),
                lastMessage = "Hey! I wanted to let you know that I'm going to be running late for our meeting today because there's unexpected traffic on the highway",
                lastMessageTimestamp = "5 min ago"
            ),
            ChatItemDto(
                chatId = "2",
                participants = listOf(
                    ChatParticipant(
                        id = "2",
                        fullName = "Alexander Christopher Montgomery",
                        username = "alexm",
                        profilePhotoUrl = null
                    )
                ),
                lastMessage = "This is an extremely long message that should be truncated properly because it contains way too much text to fit in a single line",
                lastMessageTimestamp = "15 min ago"
            ),
            ChatItemDto(
                chatId = "3",
                participants = listOf(
                    ChatParticipant(
                        id = "3",
                        fullName = "Emma",
                        username = "emma",
                        profilePhotoUrl = null
                    )
                ),
                lastMessage = "Short msg",
                lastMessageTimestamp = "1 hour ago"
            ),
            ChatItemDto(
                chatId = "4",
                participants = listOf(
                    ChatParticipant(
                        id = "4",
                        fullName = "Dr. Jonathan Robert Williams Jr.",
                        username = "drwilliams",
                        profilePhotoUrl = null
                    )
                ),
                lastMessage = "I appreciate your help with the project yesterday. It really made a huge difference and I couldn't have done it without your support and expertise!",
                lastMessageTimestamp = "Yesterday"
            ),
            ChatItemDto(
                chatId = "5",
                participants = listOf(
                    ChatParticipant(
                        id = "5",
                        fullName = "Lisa",
                        username = "lisa",
                        profilePhotoUrl = null
                    )
                ),
                lastMessage = null,
                lastMessageTimestamp = "2 days ago"
            )
        )

        ChatList(
            chats = sampleChats,
            onChatClick = {},
            onFindPeopleClick = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun ChatScreenContentPreview() {
    AppTheme {
        val sampleChats = listOf(
            ChatItemDto(
                chatId = "1",
                participants = listOf(
                    ChatParticipant(
                        id = "1",
                        fullName = "John Doe John Doe John Doe",
                        username = "johndoe",
                        profilePhotoUrl = null
                    )
                ),
                lastMessage = "Hey! How are you doing?",
                lastMessageTimestamp = "2 hours ago"
            ),
            ChatItemDto(
                chatId = "2",
                participants = listOf(
                    ChatParticipant(
                        id = "2",
                        fullName = "Jane Smith",
                        username = "janesmith",
                        profilePhotoUrl = null
                    )
                ),
                lastMessage = "See you tomorrow!",
                lastMessageTimestamp = "Yesterday"
            )
        )

        ChatScreenContent(
            chats = sampleChats,
            isLoading = false,
            searchQuery = "",
            onSearchQueryChange = {},
            selectedTabIndex = 0,
            onTabSelected = {},
            onChatClick = {},
            onFindPeopleClick = {},
            onNewChatClick = {},
            snackbarHostState = SnackbarHostState()
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun ChatScreenContentEmptyPreview() {
    AppTheme {
        ChatScreenContent(
            chats = emptyList(),
            isLoading = false,
            searchQuery = "",
            onSearchQueryChange = {},
            selectedTabIndex = 0,
            onTabSelected = {},
            onChatClick = {},
            onFindPeopleClick = {},
            onNewChatClick = {},
            snackbarHostState = SnackbarHostState()
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun ChatScreenContentLoadingPreview() {
    AppTheme {
        ChatScreenContent(
            chats = emptyList(),
            isLoading = true,
            searchQuery = "",
            onSearchQueryChange = {},
            selectedTabIndex = 0,
            onTabSelected = {},
            onChatClick = {},
            onFindPeopleClick = {},
            onNewChatClick = {},
            snackbarHostState = SnackbarHostState()
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun ChatScreenContentLongMessagesPreview() {
    AppTheme {
        val sampleChats = listOf(
            ChatItemDto(
                chatId = "1",
                participants = listOf(
                    ChatParticipant(
                        id = "1",
                        fullName = "Sarah Martinez Rodriguez",
                        username = "sarahm",
                        profilePhotoUrl = null
                    )
                ),
                lastMessage = "Hey! I wanted to let you know that I'm going to be running late for our meeting today because there's unexpected traffic on the highway. I'll message you when I'm closer!",
                lastMessageTimestamp = "5 min ago"
            ),
            ChatItemDto(
                chatId = "2",
                participants = listOf(
                    ChatParticipant(
                        id = "2",
                        fullName = "Alex",
                        username = "alex",
                        profilePhotoUrl = null
                    )
                ),
                lastMessage = "Cool!",
                lastMessageTimestamp = "10 min ago"
            ),
            ChatItemDto(
                chatId = "3",
                participants = listOf(
                    ChatParticipant(
                        id = "3",
                        fullName = "Dr. Jonathan Robert Williams Jr.",
                        username = "drwilliams",
                        profilePhotoUrl = null
                    )
                ),
                lastMessage = "I really appreciate all the help you provided yesterday with the project. It made a significant difference and I couldn't have completed it without your expertise and support throughout the entire process!",
                lastMessageTimestamp = "Yesterday"
            ),
            ChatItemDto(
                chatId = "4",
                participants = listOf(
                    ChatParticipant(
                        id = "4",
                        fullName = "Maria",
                        username = "maria",
                        profilePhotoUrl = null
                    )
                ),
                lastMessage = "This is a moderately long message that should demonstrate how the UI handles text that extends beyond a single short phrase but isn't extremely long either",
                lastMessageTimestamp = "2 days ago"
            ),
            ChatItemDto(
                chatId = "5",
                participants = listOf(
                    ChatParticipant(
                        id = "5",
                        fullName = "Christopher Michael Alexander",
                        username = "chris",
                        profilePhotoUrl = null
                    )
                ),
                lastMessage = null,
                lastMessageTimestamp = "3 days ago"
            )
        )

        ChatScreenContent(
            chats = sampleChats,
            isLoading = false,
            searchQuery = "",
            onSearchQueryChange = {},
            selectedTabIndex = 0,
            onTabSelected = {},
            onChatClick = {},
            onFindPeopleClick = {},
            onNewChatClick = {},
            snackbarHostState = SnackbarHostState()
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun ChatScreenContentWorstCasePreview() {
    AppTheme {
        val sampleChats = listOf(
            ChatItemDto(
                chatId = "1",
                participants = listOf(
                    ChatParticipant(
                        id = "1",
                        fullName = "Alexander Christopher Montgomery Williams III",
                        username = "alexwilliams",
                        profilePhotoUrl = null
                    )
                ),
                lastMessage = "This is an extremely long message that contains a lot of information and should definitely be truncated with an ellipsis because nobody wants to read an entire paragraph in the chat preview list and it would completely break the UI layout if we didn't handle this properly with TextOverflow.Ellipsis!!!",
                lastMessageTimestamp = "Just now"
            ),
            ChatItemDto(
                chatId = "2",
                participants = listOf(
                    ChatParticipant(
                        id = "2",
                        fullName = "Dr. Elizabeth Anne Richardson-Thompson PhD",
                        username = "drelizabeth",
                        profilePhotoUrl = null
                    )
                ),
                lastMessage = "I wanted to reach out regarding the meeting we had scheduled for next week. Unfortunately, due to unforeseen circumstances and scheduling conflicts, I need to reschedule to a later date that works better for both of us.",
                lastMessageTimestamp = "5 min ago"
            ),
            ChatItemDto(
                chatId = "3",
                participants = listOf(
                    ChatParticipant(
                        id = "3",
                        fullName = "Robert",
                        username = "rob",
                        profilePhotoUrl = null
                    )
                ),
                lastMessage = "👍",
                lastMessageTimestamp = "1 hour ago"
            )
        )

        ChatScreenContent(
            chats = sampleChats,
            isLoading = false,
            searchQuery = "",
            onSearchQueryChange = {},
            selectedTabIndex = 0,
            onTabSelected = {},
            onChatClick = {},
            onFindPeopleClick = {},
            onNewChatClick = {},
            snackbarHostState = SnackbarHostState()
        )
    }
}

