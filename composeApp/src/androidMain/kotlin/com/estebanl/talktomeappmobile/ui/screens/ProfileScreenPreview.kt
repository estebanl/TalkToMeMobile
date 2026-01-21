package com.estebanl.talktomeappmobile.ui.screens

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.estebanl.talktomeappmobile.data.network.models.ProfileResponse

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun ProfileScreenPreview() {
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

@Preview(showBackground = true)
@Composable
fun ProfileScreenLoadingPreview() {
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

@Preview(showBackground = true)
@Composable
fun ProfileScreenErrorPreview() {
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

@Preview(showBackground = true)
@Composable
fun ProfileTopBarPreview() {
    ProfileTopBar(
        onBackClick = {},
        onMoreClick = {}
    )
}

@Preview(showBackground = true)
@Composable
fun ProfileHeaderPreview() {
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

@Preview(showBackground = true)
@Composable
fun ProfileStatsPreview() {
    ProfileStats(
        friendsCount = "1.2k",
        followingCount = "850",
        photosCount = "42"
    )
}

@Preview(showBackground = true)
@Composable
fun StatItemPreview() {
    StatItem(
        count = "1.2k",
        label = "FRIENDS"
    )
}

@Preview(showBackground = true)
@Composable
fun PhotoGallerySectionPreview() {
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

@Preview(showBackground = true)
@Composable
fun AddPhotoCardPreview() {
    AddPhotoCard(onClick = {})
}

@Preview(showBackground = true)
@Composable
fun PhotoCardPreview() {
    PhotoCard(photoUrl = "https://picsum.photos/seed/photo1/300")
}

@Preview(showBackground = true)
@Composable
fun MorePhotosCardPreview() {
    MorePhotosCard(count = 37)
}
