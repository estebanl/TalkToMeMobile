package com.estebanl.talktomeappmobile.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Message
import androidx.compose.material.icons.filled.Create
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PersonOff
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import com.estebanl.talktomeappmobile.data.network.models.ProfileResponse
import com.estebanl.talktomeappmobile.ui.viewmodel.ProfileViewModel
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.ui.tooling.preview.Preview
import org.koin.compose.viewmodel.koinViewModel
import talktomeappmobile.composeapp.generated.resources.Res
import talktomeappmobile.composeapp.generated.resources.add
import talktomeappmobile.composeapp.generated.resources.add_new
import talktomeappmobile.composeapp.generated.resources.back
import talktomeappmobile.composeapp.generated.resources.edit_profile
import talktomeappmobile.composeapp.generated.resources.following
import talktomeappmobile.composeapp.generated.resources.friends
import talktomeappmobile.composeapp.generated.resources.gallery
import talktomeappmobile.composeapp.generated.resources.my_profile
import talktomeappmobile.composeapp.generated.resources.photos
import talktomeappmobile.composeapp.generated.resources.settings
import talktomeappmobile.composeapp.generated.resources.view_all
import com.estebanl.talktomeappmobile.ui.theme.AppTheme

@Composable
fun ProfileScreen(
    viewModel: ProfileViewModel = koinViewModel(),
    onBackClick: () -> Unit = {},
    onEditProfileClick: () -> Unit = {},
    onAddPhotoClick: () -> Unit = {},
    onViewAllPhotosClick: () -> Unit = {}
) {
    val uiState by viewModel.uiState.collectAsState()

    ProfileScreenContent(
        profile = uiState.profile,
        isLoading = uiState.isLoading,
        error = uiState.error,
        onBackClick = onBackClick,
        onEditProfileClick = onEditProfileClick,
        onSettingsClick = { viewModel.openBluetoothSettings() },
        onAddPhotoClick = onAddPhotoClick,
        onViewAllPhotosClick = onViewAllPhotosClick,
        onRetry = { viewModel.loadProfile() }
    )
}

@Composable
fun ProfileScreenContent(
    profile: ProfileResponse?,
    isLoading: Boolean,
    error: String?,
    onBackClick: () -> Unit,
    onEditProfileClick: () -> Unit,
    onSettingsClick: () -> Unit,
    onAddPhotoClick: () -> Unit,
    onViewAllPhotosClick: () -> Unit,
    onRetry: () -> Unit
) {
    Scaffold(
        topBar = {
            ProfileTopBar(
                onBackClick = onBackClick,
                onMoreClick = onSettingsClick
            )
        }
    ) { paddingValues ->
        when {
            isLoading -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            }
            error != null -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Text(text = error, color = MaterialTheme.colorScheme.error)
                        Button(onClick = onRetry) {
                            Text(stringResource(Res.string.back))
                        }
                    }
                }
            }
            profile != null -> {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues)
                        .verticalScroll(rememberScrollState())
                ) {
                    ProfileHeader(
                        profile = profile,
                        onEditProfileClick = onEditProfileClick,
                        onSettingsClick = onSettingsClick
                    )

                    Spacer(modifier = Modifier.height(24.dp))

                    ProfileStats(
                        friendsCount = "1.2k",
                        followingCount = "850",
                        photosCount = profile.photosCounter.toString()
                    )

                    Spacer(modifier = Modifier.height(32.dp))

                    PhotoGallerySection(
                        photos = profile.photos,
                        onAddPhotoClick = onAddPhotoClick,
                        onViewAllClick = onViewAllPhotosClick
                    )

                    Spacer(modifier = Modifier.height(24.dp))
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileTopBar(
    onBackClick: () -> Unit,
    onMoreClick: () -> Unit,
    modifier: Modifier = Modifier
) {

    Row(
        modifier = modifier
            .fillMaxWidth()
            .background(Color.White)
            .padding(horizontal = 16.dp, vertical = 16.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = Icons.Default.Person,
                contentDescription = stringResource(Res.string.my_profile),
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier
                    .size(32.dp)
                    .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.1f), CircleShape)
                    .padding(6.dp)
            )
            Spacer(modifier = Modifier.width(12.dp))
            Text(
                text = stringResource(Res.string.my_profile),
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                color = Color.Black
            )
        }
        IconButton(
            onClick = onMoreClick,
            modifier = Modifier
                .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.1f), CircleShape)
        ) {
            Icon(
                imageVector = Icons.Default.MoreVert,
                contentDescription = stringResource(Res.string.settings),
                tint = MaterialTheme.colorScheme.primary,
            )
        }
    }
}

@Composable
fun ProfileHeader(
    profile: ProfileResponse,
    onEditProfileClick: () -> Unit,
    onSettingsClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(16.dp))

        Box(
            modifier = Modifier.size(180.dp)
        ) {
            AsyncImage(
                model = profile.profilePhotoUrl ?: "https://picsum.photos/seed/${profile.id}/400",
                contentDescription = null,
                modifier = Modifier
                    .fillMaxSize()
                    .clip(CircleShape)
                    .border(4.dp, Color.White, CircleShape),
                contentScale = ContentScale.Crop
            )

            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primary)
                    .align(Alignment.BottomEnd)
                    .offset(x = (-8).dp, y = (-8).dp)
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "${profile.name}, 26",
            fontSize = 32.sp,
            fontWeight = FontWeight.Bold,
            color = Color.Black
        )

        Spacer(modifier = Modifier.height(8.dp))

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Text(
                text = "📍",
                fontSize = 16.sp
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = "2 miles away",
                fontSize = 16.sp,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Medium
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = profile.about ?: "Exploring the city one cafe at a time.\nArchitect by day, photographer by night. ☕📷",
            fontSize = 14.sp,
            color = Color.Gray,
            textAlign = TextAlign.Center,
            lineHeight = 20.sp
        )

        Spacer(modifier = Modifier.height(24.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Button(
                onClick = onEditProfileClick,
                modifier = Modifier
                    .weight(1f)
                    .height(56.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary
                ),
                shape = RoundedCornerShape(16.dp)
            ) {
                Text(
                    text = stringResource(Res.string.edit_profile),
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }

            Button(
                onClick = onSettingsClick,
                modifier = Modifier
                    .weight(1f)
                    .height(56.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFFF5F5F5),
                    contentColor = Color.Black
                ),
                shape = RoundedCornerShape(16.dp)
            ) {
                Text(
                    text = stringResource(Res.string.settings),
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}

@Composable
fun ProfileStats(
    friendsCount: String,
    followingCount: String,
    photosCount: String
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 2.dp
        ),
        shape = RoundedCornerShape(16.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 24.dp),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            StatItem(
                count = friendsCount,
                label = stringResource(Res.string.friends)
            )
            VerticalDivider(
                modifier = Modifier.height(60.dp),
                color = Color(0xFFE0E0E0)
            )
            StatItem(
                count = followingCount,
                label = stringResource(Res.string.following)
            )
            VerticalDivider(
                modifier = Modifier.height(60.dp),
                color = Color(0xFFE0E0E0)
            )
            StatItem(
                count = photosCount,
                label = stringResource(Res.string.photos)
            )
        }
    }
}

@Composable
fun StatItem(
    count: String,
    label: String
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = count,
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold,
            color = Color.Black
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = label,
            fontSize = 12.sp,
            color = Color.Gray,
            fontWeight = FontWeight.Medium
        )
    }
}

@Composable
fun PhotoGallerySection(
    photos: List<String>?,
    onAddPhotoClick: () -> Unit,
    onViewAllClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = stringResource(Res.string.gallery),
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = Color.Black
            )

            Row(
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(
                    text = "+ ${stringResource(Res.string.add)}",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.clickable { onAddPhotoClick() }
                )
                Text(
                    text = stringResource(Res.string.view_all),
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium,
                    color = Color.Gray,
                    modifier = Modifier.clickable { onViewAllClick() }
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        LazyVerticalGrid(
            columns = GridCells.Fixed(3),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.height(400.dp)
        ) {
            item {
                AddPhotoCard(onClick = onAddPhotoClick)
            }

            val photoList = photos ?: emptyList()
            items(photoList.take(8)) { photo ->
                PhotoCard(photoUrl = photo)
            }

            if (photoList.size > 8) {
                item {
                    MorePhotosCard(count = photoList.size - 8)
                }
            }
        }
    }
}

@Composable
fun AddPhotoCard(onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .aspectRatio(1f)
            .clip(RoundedCornerShape(12.dp))
            .background(MaterialTheme.colorScheme.primaryContainer)
            .border(2.dp, MaterialTheme.colorScheme.primary, RoundedCornerShape(12.dp))
            .clickable { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = "🖼️",
                fontSize = 32.sp
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = stringResource(Res.string.add_new),
                fontSize = 10.sp,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.primary
            )
        }
    }
}

@Composable
fun PhotoCard(photoUrl: String) {
    AsyncImage(
        model = photoUrl,
        contentDescription = null,
        modifier = Modifier
            .aspectRatio(1f)
            .clip(RoundedCornerShape(12.dp)),
        contentScale = ContentScale.Crop
    )
}

@Composable
fun MorePhotosCard(count: Int) {
    Box(
        modifier = Modifier
            .aspectRatio(1f)
            .clip(RoundedCornerShape(12.dp))
            .background(Color(0x80000000)),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = "+$count",
            fontSize = 32.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White
        )
    }
}

@Preview(showBackground = true)
@Composable
fun ProfileScreenPreview() {
    AppTheme {
        ProfileScreenContent(
            profile = ProfileResponse(
                id = "123",
                email = "alex@example.com",
                name = "Alex",
                surname = "Johnson",
                about = "Exploring the city one cafe at a time.\nArchitect by day, photographer by night. ☕📷",
                profilePhotoUrl = "https://picsum.photos/seed/alex/400",
                userIdHash = 12345L,
                photosCounter = 10
            ),
            isLoading = false,
            error = null,
            onBackClick = {},
            onEditProfileClick = {},
            onSettingsClick = {},
            onAddPhotoClick = {},
            onViewAllPhotosClick = {},
            onRetry = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
fun ProfileScreenLoadingPreview() {
    AppTheme {
        ProfileScreenContent(
            profile = null,
            isLoading = true,
            error = null,
            onBackClick = {},
            onEditProfileClick = {},
            onSettingsClick = {},
            onAddPhotoClick = {},
            onViewAllPhotosClick = {},
            onRetry = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
fun ProfileScreenErrorPreview() {
    AppTheme {
        ProfileScreenContent(
            profile = null,
            isLoading = false,
            error = "Failed to load profile",
            onBackClick = {},
            onEditProfileClick = {},
            onSettingsClick = {},
            onAddPhotoClick = {},
            onViewAllPhotosClick = {},
            onRetry = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
fun ProfileTopBarPreview() {
    AppTheme {
        ProfileTopBar(
            onBackClick = {},
            onMoreClick = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
fun ProfileHeaderPreview() {
    AppTheme {
        ProfileHeader(
            profile = ProfileResponse(
                id = "123",
                email = "alex@example.com",
                name = "Alex",
                surname = "Johnson",
                about = "Exploring the city one cafe at a time.\nArchitect by day, photographer by night. ☕📷",
                profilePhotoUrl = "https://picsum.photos/seed/alex/400",
                userIdHash = 12345L,
                photosCounter = 0
            ),
            onEditProfileClick = {},
            onSettingsClick = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
fun ProfileStatsPreview() {
    AppTheme {
        ProfileStats(
            friendsCount = "1.2k",
            followingCount = "850",
            photosCount = "42"
        )
    }
}

@Preview(showBackground = true)
@Composable
fun StatItemPreview() {
    AppTheme {
        StatItem(
            count = "1.2k",
            label = "FRIENDS"
        )
    }
}

@Preview(showBackground = true)
@Composable
fun PhotoGallerySectionPreview() {
    AppTheme {
        PhotoGallerySection(
            photos = listOf(
                "https://picsum.photos/seed/photo1/300",
                "https://picsum.photos/seed/photo2/300",
                "https://picsum.photos/seed/photo3/300",
                "https://picsum.photos/seed/photo4/300",
                "https://picsum.photos/seed/photo5/300",
                "https://picsum.photos/seed/photo6/300",
                "https://picsum.photos/seed/photo7/300",
                "https://picsum.photos/seed/photo8/300",
                "https://picsum.photos/seed/photo9/300",
                "https://picsum.photos/seed/photo10/300"
            ),
            onAddPhotoClick = {},
            onViewAllClick = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
fun AddPhotoCardPreview() {
    AppTheme {
        AddPhotoCard(onClick = {})
    }
}

@Preview(showBackground = true)
@Composable
fun PhotoCardPreview() {
    AppTheme {
        PhotoCard(photoUrl = "https://picsum.photos/seed/photo1/300")
    }
}

@Preview(showBackground = true)
@Composable
fun MorePhotosCardPreview() {
    AppTheme {
        MorePhotosCard(count = 37)
    }
}
