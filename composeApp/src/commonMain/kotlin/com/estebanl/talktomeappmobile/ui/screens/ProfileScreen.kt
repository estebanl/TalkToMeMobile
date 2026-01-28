package com.estebanl.talktomeappmobile.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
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
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import com.estebanl.talktomeappmobile.data.file.FileData
import com.estebanl.talktomeappmobile.data.network.models.ProfileResponse
import com.estebanl.talktomeappmobile.ui.theme.AppTheme
import com.estebanl.talktomeappmobile.ui.viewmodel.ProfileViewModel
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.ui.tooling.preview.Preview
import org.koin.compose.viewmodel.koinViewModel
import talktomeappmobile.composeapp.generated.resources.Res
import talktomeappmobile.composeapp.generated.resources.add
import talktomeappmobile.composeapp.generated.resources.add_new
import talktomeappmobile.composeapp.generated.resources.back
import talktomeappmobile.composeapp.generated.resources.delete
import talktomeappmobile.composeapp.generated.resources.edit_profile
import talktomeappmobile.composeapp.generated.resources.following
import talktomeappmobile.composeapp.generated.resources.friends
import talktomeappmobile.composeapp.generated.resources.gallery
import talktomeappmobile.composeapp.generated.resources.logout
import talktomeappmobile.composeapp.generated.resources.my_profile
import talktomeappmobile.composeapp.generated.resources.photos
import talktomeappmobile.composeapp.generated.resources.settings
import talktomeappmobile.composeapp.generated.resources.view_all

@Composable
fun ProfileScreen(
    viewModel: ProfileViewModel = koinViewModel(),
    onEditProfileClick: () -> Unit = {},
    onAddPhotoClick: () -> Unit = {},
    onViewAllPhotosClick: () -> Unit = {},
    onImagePick: ((String?, (FileData) -> Unit) -> Unit)? = null
) {
    val profileInfoState by viewModel.profileInfoState.collectAsState()
    val uploadState by viewModel.uploadState.collectAsState()
    val photoGalleryState by viewModel.photoGalleryState.collectAsState()

    ProfileScreenContent(
        profile = profileInfoState.profile,
        isLoading = profileInfoState.isLoading,
        error = profileInfoState.error,
        isUploading = uploadState.isUploading,
        photosCount = photoGalleryState.totalCount,
        onEditProfileClick = onEditProfileClick,
        onSettingsClick = { viewModel.openBluetoothSettings() },
        onLogoutClick = { viewModel.logout() },
        onAddPhotoClick = {
            // Platform-specific wrappers handle the upload
            onImagePick?.invoke(null) { }
        },
        onViewAllPhotosClick = onViewAllPhotosClick,
        onRetry = { viewModel.loadProfile() },
        viewModel = viewModel
    )
}

@Composable
fun ProfileScreenContent(
    profile: ProfileResponse?,
    isLoading: Boolean,
    error: String?,
    isUploading: Boolean = false,
    photosCount: Int = 0,
    onEditProfileClick: () -> Unit,
    onSettingsClick: () -> Unit,
    onLogoutClick: () -> Unit,
    onAddPhotoClick: () -> Unit,
    onViewAllPhotosClick: () -> Unit,
    onRetry: () -> Unit,
    viewModel: ProfileViewModel? = null
) {
    Box(modifier = Modifier.fillMaxSize()) {
        Scaffold(
            topBar = {
                ProfileTopBar(
                    onSettingsClick = onSettingsClick,
                    onLogoutClick = onLogoutClick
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
                        photosCount = photosCount.toString()
                    )

                    Spacer(modifier = Modifier.height(32.dp))

                    // Use stateless version for previews (when viewModel is null)
                    if (viewModel != null) {
                        PhotoGallerySection(
                            viewModel = viewModel,
                            fallbackPhotos = profile.photos,
                            onAddPhotoClick = onAddPhotoClick,
                            onViewAllClick = onViewAllPhotosClick
                        )
                    } else {
                        PhotoGallerySectionContent(
                            photos = profile.photos.map { PhotoItem(id = null, url = it) },
                            onAddPhotoClick = onAddPhotoClick,
                            onViewAllClick = onViewAllPhotosClick
                        )
                    }

                    Spacer(modifier = Modifier.height(24.dp))
                }
            }
        }
    }
        
        // Upload progress indicator overlay
        if (isUploading) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.7f)),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileTopBar(
    onSettingsClick: () -> Unit,
    onLogoutClick: () -> Unit
) {
    var showMenu by remember { mutableStateOf(false) }

    CenterAlignedTopAppBar(
        title = {
            Text(
                text = stringResource(Res.string.my_profile),
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
            )
        },
        navigationIcon = {
            IconButton(onClick = {}) {
                Icon(
                    imageVector = Icons.Default.Person,
                    contentDescription = stringResource(Res.string.back)
                )
            }
        },
        actions = {
            Box {
                IconButton(onClick = { showMenu = true }) {
                    Icon(
                        imageVector = Icons.Default.MoreVert,
                        contentDescription = stringResource(Res.string.settings)
                    )
                }
                
                DropdownMenu(
                    expanded = showMenu,
                    onDismissRequest = { showMenu = false }
                ) {
                    DropdownMenuItem(
                        text = { Text(stringResource(Res.string.settings)) },
                        onClick = {
                            showMenu = false
                            onSettingsClick()
                        }
                    )
                    DropdownMenuItem(
                        text = { Text(stringResource(Res.string.logout)) },
                        onClick = {
                            showMenu = false
                            onLogoutClick()
                        }
                    )
                }
            }
        },
        windowInsets = WindowInsets(0.dp)
    )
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
                    .clip(CircleShape),
                contentScale = ContentScale.Crop
            )

            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .align(Alignment.BottomEnd)
                    .offset(x = (-8).dp, y = (-8).dp)
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "${profile.name}, ${profile.age}",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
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
                fontWeight = FontWeight.Medium
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = profile.about ?: "Exploring the city one cafe at a time.\nArchitect by day, photographer by night. ☕📷",
            fontSize = 14.sp,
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
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = stringResource(Res.string.edit_profile),
                    fontWeight = FontWeight.SemiBold
                )
            }
            Button(
                onClick = onSettingsClick,
                modifier = Modifier.weight(1f),
            ) {
                Text(
                    text = stringResource(Res.string.settings),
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
            )
            StatItem(
                count = followingCount,
                label = stringResource(Res.string.following)
            )
            VerticalDivider(
                modifier = Modifier.height(60.dp),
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
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = label,
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium
        )
    }
}

@Composable
fun PhotoGallerySection(
    viewModel: ProfileViewModel,
    fallbackPhotos: List<String>,
    onAddPhotoClick: () -> Unit,
    onViewAllClick: () -> Unit
) {
    val photoGalleryState by viewModel.photoGalleryState.collectAsState()
    
    // Convert UserPhotoResponse to simple photo items with ID
    val photoItems = if (photoGalleryState.photos.isNotEmpty()) {
        photoGalleryState.photos.map { PhotoItem(id = it.id, url = it.photoUrl) }
    } else {
        fallbackPhotos.map { PhotoItem(id = null, url = it) }
    }
    
    PhotoGallerySectionContent(
        photos = photoItems,
        onAddPhotoClick = onAddPhotoClick,
        onViewAllClick = onViewAllClick,
        onDeletePhoto = { photoId -> viewModel.deletePhoto(photoId) }
    )
}

// Simple data class to hold photo info
data class PhotoItem(
    val id: String?,
    val url: String
)

@Composable
fun PhotoGallerySectionContent(
    photos: List<PhotoItem>,
    onAddPhotoClick: () -> Unit,
    onViewAllClick: () -> Unit,
    onDeletePhoto: ((String) -> Unit)? = null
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
            )

            Row(
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(
                    text = "+ ${stringResource(Res.string.add)}",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier.clickable { onAddPhotoClick() }
                )
                Text(
                    text = stringResource(Res.string.view_all),
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium,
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

            items(photos.take(8)) { photo ->
                PhotoCard(
                    photoUrl = photo.url,
                    photoId = photo.id,
                    onDelete = onDeletePhoto
                )
            }

            if (photos.size > 8) {
                item {
                    MorePhotosCard(count = photos.size - 8)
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
            .clickable { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            IconButton(onClick = onClick){
                Icon(imageVector = Icons.Default.Add,
                    contentDescription = stringResource(Res.string.settings),
                    modifier = Modifier.fillMaxSize())
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = stringResource(Res.string.add_new),
                fontSize = 10.sp,
                fontWeight = FontWeight.Medium,
            )
        }
    }
}

@Composable
fun PhotoCard(
    photoUrl: String,
    photoId: String? = null,
    onDelete: ((String) -> Unit)? = null
) {
    Box(
        modifier = Modifier
            .aspectRatio(1f)
            .clip(RoundedCornerShape(12.dp))
    ) {
        AsyncImage(
            model = photoUrl,
            contentDescription = null,
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop
        )
        
        // Show delete button only if photoId and onDelete are provided
        if (photoId != null && onDelete != null) {
            IconButton(
                onClick = { onDelete(photoId) },
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(4.dp)
                    .size(32.dp)
                    .background(
                        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.8f),
                        shape = CircleShape
                    )
            ) {
                Icon(
                    imageVector = Icons.Default.Close,
                    contentDescription = stringResource(Res.string.delete),
                    tint = MaterialTheme.colorScheme.error,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

@Composable
fun MorePhotosCard(count: Int) {
    Box(
        modifier = Modifier
            .aspectRatio(1f)
            .clip(RoundedCornerShape(12.dp)),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = "+$count",
            fontSize = 32.sp,
            fontWeight = FontWeight.Bold,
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
            onEditProfileClick = {},
            onSettingsClick = {},
            onLogoutClick = {},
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
            onEditProfileClick = {},
            onSettingsClick = {},
            onLogoutClick = {},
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
            onEditProfileClick = {},
            onSettingsClick = {},
            onLogoutClick = {},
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
            onSettingsClick = {},
            onLogoutClick = {}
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
        PhotoGallerySectionContent(
            photos = listOf(
                PhotoItem("1", "https://picsum.photos/seed/photo1/300"),
                PhotoItem("2", "https://picsum.photos/seed/photo2/300"),
                PhotoItem("3", "https://picsum.photos/seed/photo3/300"),
                PhotoItem("4", "https://picsum.photos/seed/photo4/300"),
                PhotoItem("5", "https://picsum.photos/seed/photo5/300"),
                PhotoItem("6", "https://picsum.photos/seed/photo6/300"),
                PhotoItem("7", "https://picsum.photos/seed/photo7/300"),
                PhotoItem("8", "https://picsum.photos/seed/photo8/300"),
                PhotoItem("9", "https://picsum.photos/seed/photo9/300"),
                PhotoItem("10", "https://picsum.photos/seed/photo10/300")
            ),
            onAddPhotoClick = {},
            onViewAllClick = {},
            onDeletePhoto = { }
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
