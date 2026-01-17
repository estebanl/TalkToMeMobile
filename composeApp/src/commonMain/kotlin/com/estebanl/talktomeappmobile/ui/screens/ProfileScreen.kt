package com.estebanl.talktomeappmobile.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material3.Button
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.estebanl.talktomeappmobile.data.file.FileData
import com.estebanl.talktomeappmobile.ui.viewmodel.ProfileViewModel
import org.koin.compose.viewmodel.koinViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    viewModel: ProfileViewModel = koinViewModel(),
    onLogout: () -> Unit = {},
    onImagePick: ((String?, (FileData) -> Unit) -> Unit)? = null
) {
    val uiState by viewModel.uiState.collectAsState()
    var photoDescription by remember { mutableStateOf("") }
    var selectedPhotoData by remember { mutableStateOf<FileData?>(null) }

    LaunchedEffect(uiState.uploadSuccess) {
        if (uiState.uploadSuccess) {
            photoDescription = ""
            selectedPhotoData = null
            viewModel.clearUploadStatus()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        CenterAlignedTopAppBar(
            title = { Text("Edit Profile") },
            actions = {
                IconButton(onClick = { viewModel.logout(); onLogout() }) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ExitToApp,
                        contentDescription = "Logout"
                    )
                }
            },
            windowInsets = WindowInsets(0.dp)
        )

        Box(
            modifier = Modifier
                .fillMaxSize()
                .weight(1f),
            contentAlignment = Alignment.Center
        ) {
            when {
                uiState.isLoading -> {
                    CircularProgressIndicator()
                }

                uiState.error != null -> {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "Error",
                            style = MaterialTheme.typography.headlineSmall,
                            color = MaterialTheme.colorScheme.error
                        )
                        Text(
                            text = uiState.error ?: "Unknown error",
                            style = MaterialTheme.typography.bodyMedium
                        )
                        Button(onClick = { viewModel.loadProfile() }) {
                            Text("Retry")
                        }
                    }
                }

                uiState.profile != null -> {
                    val profile = uiState.profile!!
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(20.dp),
                        contentPadding = PaddingValues(vertical = 24.dp)
                    ) {
                        // Avatar Section
                        item {
                            Box(contentAlignment = Alignment.BottomEnd) {
                                val model = selectedPhotoData?.data ?: profile.profilePhotoUrl

                                AsyncImage(
                                    model = model,
                                    contentDescription = "Profile Photo",
                                    modifier = Modifier
                                        .size(120.dp)
                                        .clip(CircleShape)
                                        .background(MaterialTheme.colorScheme.surfaceVariant)
                                        .border(2.dp, MaterialTheme.colorScheme.primary, CircleShape),
                                    contentScale = ContentScale.Crop
                                )

                                IconButton(
                                    onClick = {
                                        onImagePick?.invoke(photoDescription) { fileData ->
                                            selectedPhotoData = fileData
                                        }
                                    },
                                    modifier = Modifier
                                        .offset(x = 4.dp, y = 4.dp)
                                        .clip(CircleShape)
                                        .background(MaterialTheme.colorScheme.primary)
                                        .size(32.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.CameraAlt,
                                        contentDescription = "Edit Photo",
                                        tint = MaterialTheme.colorScheme.onPrimary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }

                        // Fields
                        item {
                            OutlinedTextField(
                                value = profile.username ?: "",
                                onValueChange = {},
                                label = { Text("Username") },
                                modifier = Modifier.fillMaxWidth(),
                                readOnly = true,
                                shape = RoundedCornerShape(12.dp)
                            )
                        }

                        item {
                            OutlinedTextField(
                                value = profile.name,
                                onValueChange = {},
                                label = { Text("Name") },
                                modifier = Modifier.fillMaxWidth(),
                                readOnly = true,
                                shape = RoundedCornerShape(12.dp)
                            )
                        }

                        item {
                            OutlinedTextField(
                                value = profile.surname,
                                onValueChange = {},
                                label = { Text("Surname") },
                                modifier = Modifier.fillMaxWidth(),
                                readOnly = true,
                                shape = RoundedCornerShape(12.dp)
                            )
                        }

                        item {
                            OutlinedTextField(
                                value = profile.email,
                                onValueChange = {},
                                label = { Text("Email") },
                                modifier = Modifier.fillMaxWidth(),
                                readOnly = true,
                                shape = RoundedCornerShape(12.dp)
                            )
                        }

                        item {
                            OutlinedTextField(
                                value = profile.id,
                                onValueChange = {},
                                label = { Text("ID") },
                                modifier = Modifier.fillMaxWidth(),
                                readOnly = true,
                                shape = RoundedCornerShape(12.dp)
                            )
                        }

                        profile.userIdHash?.let { hash ->
                            item {
                                OutlinedTextField(
                                    value = hash.toString(),
                                    onValueChange = {},
                                    label = { Text("User ID Hash") },
                                    modifier = Modifier.fillMaxWidth(),
                                    readOnly = true,
                                    shape = RoundedCornerShape(12.dp)
                                )
                            }
                        }

                        profile.creationDate?.let { date ->
                            item {
                                OutlinedTextField(
                                    value = date,
                                    onValueChange = {},
                                    label = { Text("Creation Date") },
                                    modifier = Modifier.fillMaxWidth(),
                                    readOnly = true,
                                    shape = RoundedCornerShape(12.dp)
                                )
                            }
                        }

                        profile.birthday?.let { birthday ->
                            item {
                                OutlinedTextField(
                                    value = birthday,
                                    onValueChange = {},
                                    label = { Text("Birthday") },
                                    modifier = Modifier.fillMaxWidth(),
                                    readOnly = true,
                                    shape = RoundedCornerShape(12.dp)
                                )
                            }
                        }

                        profile.displayedBirthday?.let { dBirthday ->
                            item {
                                OutlinedTextField(
                                    value = dBirthday,
                                    onValueChange = {},
                                    label = { Text("Displayed Birthday") },
                                    modifier = Modifier.fillMaxWidth(),
                                    readOnly = true,
                                    shape = RoundedCornerShape(12.dp)
                                )
                            }
                        }

                        profile.genderId?.let { gId ->
                            item {
                                OutlinedTextField(
                                    value = gId,
                                    onValueChange = {},
                                    label = { Text("Gender ID") },
                                    modifier = Modifier.fillMaxWidth(),
                                    readOnly = true,
                                    shape = RoundedCornerShape(12.dp)
                                )
                            }
                        }

                        profile.genderName?.let { gName ->
                            item {
                                OutlinedTextField(
                                    value = gName,
                                    onValueChange = {},
                                    label = { Text("Gender") },
                                    modifier = Modifier.fillMaxWidth(),
                                    readOnly = true,
                                    shape = RoundedCornerShape(12.dp)
                                )
                            }
                        }

                        profile.about?.let { about ->
                            item {
                                OutlinedTextField(
                                    value = about,
                                    onValueChange = {},
                                    label = { Text("About") },
                                    modifier = Modifier.fillMaxWidth(),
                                    readOnly = true,
                                    shape = RoundedCornerShape(12.dp)
                                )
                            }
                        }

                        // Profile photo URLs and counters
                        profile.profilePhotoUrl?.let { url ->
                            item {
                                OutlinedTextField(
                                    value = url,
                                    onValueChange = {},
                                    label = { Text("Profile Photo URL") },
                                    modifier = Modifier.fillMaxWidth(),
                                    readOnly = true,
                                    shape = RoundedCornerShape(12.dp)
                                )
                            }
                        }

                        profile.photoOfTheDay?.let { pod ->
                            item {
                                OutlinedTextField(
                                    value = pod,
                                    onValueChange = {},
                                    label = { Text("Photo of the Day") },
                                    modifier = Modifier.fillMaxWidth(),
                                    readOnly = true,
                                    shape = RoundedCornerShape(12.dp)
                                )
                            }
                        }

                        item {
                            OutlinedTextField(
                                value = profile.photosCounter.toString(),
                                onValueChange = {},
                                label = { Text("Photos Counter") },
                                modifier = Modifier.fillMaxWidth(),
                                readOnly = true,
                                shape = RoundedCornerShape(12.dp)
                            )
                        }

                        profile.fcmToken?.let { token ->
                            item {
                                OutlinedTextField(
                                    value = token,
                                    onValueChange = {},
                                    label = { Text("FCM Token") },
                                    modifier = Modifier.fillMaxWidth(),
                                    readOnly = true,
                                    shape = RoundedCornerShape(12.dp)
                                )
                            }
                            item {
                                Button(onClick = { viewModel.updateFcmToken() }) {
                                    Text("Update FCM Token")
                                }
                            }
                        }

                        if (selectedPhotoData != null) {
                            item {
                                OutlinedTextField(
                                    value = photoDescription,
                                    onValueChange = { photoDescription = it },
                                    label = { Text("New Photo Description") },
                                    modifier = Modifier.fillMaxWidth(),
                                    enabled = !uiState.isUploading,
                                    shape = RoundedCornerShape(12.dp)
                                )
                            }
                        }

                        item {
                            Spacer(Modifier.height(8.dp))
                            Button(
                                onClick = {
                                    selectedPhotoData?.let { fileData ->
                                        viewModel.uploadPhoto(
                                            photoData = fileData.data,
                                            fileName = fileData.fileName,
                                            mimeType = fileData.mimeType,
                                            description = photoDescription.takeIf { it.isNotBlank() }
                                        )
                                    }
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(50.dp),
                                enabled = selectedPhotoData != null && !uiState.isUploading,
                                shape = RoundedCornerShape(25.dp)
                            ) {
                                if (uiState.isUploading) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(24.dp),
                                        color = MaterialTheme.colorScheme.onPrimary
                                    )
                                } else {
                                    Text("Save changes")
                                }
                            }

                            if (uiState.uploadError != null) {
                                Text(
                                    text = uiState.uploadError ?: "Upload failed",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.error,
                                    modifier = Modifier.padding(top = 8.dp)
                                )
                            }
                        }

                        profile.photos?.let { photos ->
                            if (photos.isNotEmpty()) {
                                item {
                                    Text(
                                        text = "My Photos",
                                        style = MaterialTheme.typography.titleMedium,
                                        modifier = Modifier
                                            .padding(top = 16.dp)
                                            .fillMaxWidth()
                                    )
                                }
                                itemsIndexed(photos) { index, photo ->
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = 8.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        AsyncImage(
                                            model = photo.photoUrl,
                                            contentDescription = photo.description,
                                            modifier = Modifier
                                                .size(80.dp)
                                                .clip(RoundedCornerShape(8.dp)),
                                            contentScale = ContentScale.Crop
                                        )
                                        Spacer(Modifier.width(16.dp))
                                        Column {
                                            Text(
                                                text = "Photo ${index + 1}",
                                                style = MaterialTheme.typography.labelMedium
                                            )
                                            photo.description?.let {
                                                Text(
                                                    text = it,
                                                    style = MaterialTheme.typography.bodySmall
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
