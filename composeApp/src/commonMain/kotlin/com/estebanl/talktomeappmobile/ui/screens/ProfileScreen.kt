package com.estebanl.talktomeappmobile.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddAPhoto
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.unit.dp
import com.estebanl.talktomeappmobile.ui.viewmodel.ProfileViewModel
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun ProfileScreen(
    viewModel: ProfileViewModel = koinViewModel(),
    onLogout: () -> Unit = {},
    onImagePick: ((String?, (ByteArray, String) -> Unit) -> Unit)? = null
) {
    val uiState by viewModel.uiState.collectAsState()
    var photoDescription by remember { mutableStateOf("") }
    var selectedPhotoData by remember { mutableStateOf<Pair<ByteArray, String>?>(null) }

    LaunchedEffect(uiState.uploadSuccess) {
        if (uiState.uploadSuccess) {
            photoDescription = ""
            selectedPhotoData = null
            viewModel.clearUploadStatus()
        }
    }

    Box(
        modifier = Modifier.fillMaxSize(),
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
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Text(
                        text = profile.userName ?: "Unknown User",
                        style = MaterialTheme.typography.headlineLarge
                    )

                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Text(
                                text = "Upload Photo",
                                style = MaterialTheme.typography.titleLarge
                            )

                            if (selectedPhotoData != null) {
                                Text(
                                    text = "Selected: ${selectedPhotoData!!.second}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                OutlinedButton(
                                    onClick = {
                                        onImagePick?.invoke(photoDescription) { data, fileName ->
                                            selectedPhotoData = Pair(data, fileName)
                                        }
                                    },
                                    modifier = Modifier.weight(1f),
                                    enabled = !uiState.isUploading
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.AddAPhoto,
                                        contentDescription = "Pick Photo"
                                    )
                                    Spacer(modifier = Modifier.padding(4.dp))
                                    Text("Pick Photo")
                                }

                                Button(
                                    onClick = {
                                        selectedPhotoData?.let { (data, fileName) ->
                                            viewModel.uploadPhoto(
                                                photoData = data,
                                                fileName = fileName,
                                                description = photoDescription.takeIf { it.isNotBlank() }
                                            )
                                        }
                                    },
                                    modifier = Modifier.weight(1f),
                                    enabled = selectedPhotoData != null && !uiState.isUploading
                                ) {
                                    if (uiState.isUploading) {
                                        CircularProgressIndicator(
                                            modifier = Modifier.height(20.dp)
                                        )
                                    } else {
                                        Icon(
                                            imageVector = Icons.Default.Check,
                                            contentDescription = "Upload"
                                        )
                                        Spacer(modifier = Modifier.padding(4.dp))
                                        Text("Upload")
                                    }
                                }
                            }

                            OutlinedTextField(
                                value = photoDescription,
                                onValueChange = { photoDescription = it },
                                label = { Text("Description (Optional)") },
                                modifier = Modifier.fillMaxWidth(),
                                enabled = !uiState.isUploading
                            )

                            if (uiState.uploadError != null) {
                                Text(
                                    text = uiState.uploadError ?: "Upload failed",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.error
                                )
                            }

                            if (uiState.uploadSuccess) {
                                Text(
                                    text = "Photo uploaded successfully!",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }

                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Text(
                                text = "Profile Information",
                                style = MaterialTheme.typography.titleLarge
                            )

                            ProfileInfoItem(label = "ID", value = profile.id)

                            ProfileInfoItem(label = "Creation Date", value = profile.creationDate)

                            profile.description?.let { description ->
                                ProfileInfoItem(label = "Description", value = description)
                            }

                            ProfileInfoItem(label = "Photos Count", value = profile.photosCounter.toString())

                            profile.profilePhoto?.let { profilePhoto ->
                                ProfileInfoItem(label = "Profile Photo", value = profilePhoto)
                            }

                            profile.photoOfTheDay?.let { photoUrl ->
                                ProfileInfoItem(label = "Photo of the Day", value = photoUrl)
                            }
                        }
                    }

                    profile.photos?.let { photos ->
                        if (photos.isNotEmpty()) {
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                            ) {
                                Column(
                                    modifier = Modifier.padding(16.dp),
                                    verticalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Text(
                                        text = "Photos (${photos.size})",
                                        style = MaterialTheme.typography.titleLarge
                                    )
                                    photos.forEachIndexed { index, photo ->
                                        Column {
                                            Text(
                                                text = "Photo ${index + 1}",
                                                style = MaterialTheme.typography.labelMedium,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                            photo.photoUrl?.let { url ->
                                                Text(
                                                    text = url,
                                                    style = MaterialTheme.typography.bodySmall
                                                )
                                            }
                                            photo.description?.let { desc ->
                                                Text(
                                                    text = "Description: $desc",
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }
                                        }
                                        if (index < photos.size - 1) {
                                            Spacer(modifier = Modifier.height(8.dp))
                                        }
                                    }
                                }
                            }
                        }
                    }

                    Button(
                        onClick = {
                            viewModel.logout()
                            onLogout()
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Logout")
                    }
                }
            }
        }
    }
}

@Composable
private fun ProfileInfoItem(label: String, value: String) {
    Column {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyLarge
        )
    }
}

