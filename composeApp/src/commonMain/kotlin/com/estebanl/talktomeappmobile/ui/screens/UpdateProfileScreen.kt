package com.estebanl.talktomeappmobile.ui.screens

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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Logout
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
import androidx.compose.ui.text.font.FontWeight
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
import talktomeappmobile.composeapp.generated.resources.back
import talktomeappmobile.composeapp.generated.resources.basic_information
import talktomeappmobile.composeapp.generated.resources.bio
import talktomeappmobile.composeapp.generated.resources.both
import talktomeappmobile.composeapp.generated.resources.change_photo
import talktomeappmobile.composeapp.generated.resources.edit_profile
import talktomeappmobile.composeapp.generated.resources.error
import talktomeappmobile.composeapp.generated.resources.female
import talktomeappmobile.composeapp.generated.resources.gender_other
import talktomeappmobile.composeapp.generated.resources.i_am_interested_in
import talktomeappmobile.composeapp.generated.resources.male
import talktomeappmobile.composeapp.generated.resources.my_gender
import talktomeappmobile.composeapp.generated.resources.name
import talktomeappmobile.composeapp.generated.resources.retry
import talktomeappmobile.composeapp.generated.resources.save_changes
import talktomeappmobile.composeapp.generated.resources.surname
import talktomeappmobile.composeapp.generated.resources.tap_to_update

/**
 * Stateful wrapper for UpdateProfileScreen
 * Handles ViewModel interaction and state management
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UpdateProfileScreen(
    viewModel: ProfileViewModel = koinViewModel(),
    onBack: () -> Unit = {},
    onLogout: () -> Unit = {},
    onImagePick: ((String?, (FileData) -> Unit) -> Unit)? = null
) {
    val profileInfoState by viewModel.profileInfoState.collectAsState()
    val uploadState by viewModel.uploadState.collectAsState()

    var name by remember { mutableStateOf("") }
    var surname by remember { mutableStateOf("") }
    var bio by remember { mutableStateOf("") }
    var selectedGender by remember { mutableStateOf<String?>(null) }
    var selectedInterest by remember { mutableStateOf<String?>(null) }
    var selectedPhotoData by remember { mutableStateOf<FileData?>(null) }

    LaunchedEffect(profileInfoState.profile) {
        profileInfoState.profile?.let { profile ->
            name = profile.name
            surname = profile.surname
            bio = profile.about ?: ""
            selectedGender = profile.genderName
            selectedInterest = null
        }
    }

    LaunchedEffect(uploadState.uploadSuccess) {
        if (uploadState.uploadSuccess) {
            selectedPhotoData = null
            viewModel.clearUploadStatus()
            viewModel.loadProfile()
        }
    }

    UpdateProfileContent(
        isLoading = profileInfoState.isLoading,
        error = profileInfoState.error,
        profile = profileInfoState.profile,
        name = name,
        surname = surname,
        bio = bio,
        selectedGender = selectedGender,
        selectedInterest = selectedInterest,
        selectedPhotoData = selectedPhotoData,
        isUploading = uploadState.isUploading,
        uploadError = uploadState.uploadError,
        onBack = onBack,
        onLogout = onLogout,
        onNameChange = { name = it },
        onSurnameChange = { surname = it },
        onBioChange = { bio = it },
        onGenderSelect = { selectedGender = it },
        onInterestSelect = { selectedInterest = it },
        onImagePick = { 
            onImagePick?.invoke(null) { fileData ->
                selectedPhotoData = fileData
            }
        },
        onSaveChanges = {
            selectedPhotoData?.let { fileData ->
                viewModel.uploadPhoto(
                    photoData = fileData.data,
                    fileName = fileData.fileName,
                    mimeType = fileData.mimeType,
                    description = null
                )
            }
        },
        onRetry = { viewModel.loadProfile() }
    )
}

/**
 * Stateless UpdateProfile content composable
 * All state is passed as parameters and events are communicated via callbacks
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UpdateProfileContent(
    isLoading: Boolean,
    error: String?,
    profile: ProfileResponse?,
    name: String,
    surname: String,
    bio: String,
    selectedGender: String?,
    selectedInterest: String?,
    selectedPhotoData: FileData?,
    isUploading: Boolean,
    uploadError: String?,
    onBack: () -> Unit,
    onLogout: () -> Unit,
    onNameChange: (String) -> Unit,
    onSurnameChange: (String) -> Unit,
    onBioChange: (String) -> Unit,
    onGenderSelect: (String) -> Unit,
    onInterestSelect: (String) -> Unit,
    onImagePick: () -> Unit,
    onSaveChanges: () -> Unit,
    onRetry: () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxSize()
    ) {
        CenterAlignedTopAppBar(
            title = {
                Text(
                    text = stringResource(Res.string.edit_profile),
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
                )
            },
            navigationIcon = {
                IconButton(onClick = onBack) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = stringResource(Res.string.back)
                    )
                }
            },
            actions = {
                IconButton(onClick = onLogout) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.Logout,
                        contentDescription = stringResource(Res.string.back)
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
                isLoading -> {
                    CircularProgressIndicator()
                }

                error != null -> {
                    ErrorState(
                        error = error,
                        onRetry = onRetry
                    )
                }

                profile != null -> {
                    ProfileForm(
                        profile = profile,
                        name = name,
                        surname = surname,
                        bio = bio,
                        selectedGender = selectedGender,
                        selectedInterest = selectedInterest,
                        selectedPhotoData = selectedPhotoData,
                        isUploading = isUploading,
                        uploadError = uploadError,
                        onNameChange = onNameChange,
                        onSurnameChange = onSurnameChange,
                        onBioChange = onBioChange,
                        onGenderSelect = onGenderSelect,
                        onInterestSelect = onInterestSelect,
                        onImagePick = onImagePick,
                        onSaveChanges = onSaveChanges
                    )
                }
            }
        }
    }
}

/**
 * Stateless error state component
 */
@Composable
fun ErrorState(
    error: String,
    onRetry: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = stringResource(Res.string.error),
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.error
        )
        Text(
            text = error,
            style = MaterialTheme.typography.bodyMedium
        )
        Button(onClick = onRetry) {
            Text(stringResource(Res.string.retry))
        }
    }
}

/**
 * Stateless profile form component
 */
@Composable
fun ProfileForm(
    profile: ProfileResponse,
    name: String,
    surname: String,
    bio: String,
    selectedGender: String?,
    selectedInterest: String?,
    selectedPhotoData: FileData?,
    isUploading: Boolean,
    uploadError: String?,
    onNameChange: (String) -> Unit,
    onSurnameChange: (String) -> Unit,
    onBioChange: (String) -> Unit,
    onGenderSelect: (String) -> Unit,
    onInterestSelect: (String) -> Unit,
    onImagePick: () -> Unit,
    onSaveChanges: () -> Unit
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp),
        contentPadding = PaddingValues(vertical = 24.dp)
    ) {
        item {
            ProfilePhotoSection(
                profilePhotoUrl = profile.profilePhotoUrl,
                selectedPhotoData = selectedPhotoData,
                onImagePick = onImagePick
            )
        }

        item {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = stringResource(Res.string.change_photo),
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 20.sp
                    ),
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = stringResource(Res.string.tap_to_update),
                    style = MaterialTheme.typography.bodyMedium,
                )
            }
        }

        item {
            SectionHeader(text = stringResource(Res.string.basic_information))
        }

        item {
            BasicInfoFields(
                name = name,
                surname = surname,
                bio = bio,
                onNameChange = onNameChange,
                onSurnameChange = onSurnameChange,
                onBioChange = onBioChange
            )
        }

        item {
            SectionHeader(text = stringResource(Res.string.my_gender))
        }

        item {
            GenderSelector(
                selectedGender = selectedGender,
                onGenderSelect = onGenderSelect
            )
        }

        item {
            SectionHeader(text = stringResource(Res.string.i_am_interested_in))
        }

        item {
            InterestSelector(
                selectedInterest = selectedInterest,
                onInterestSelect = onInterestSelect
            )
        }

        item {
            SaveButton(
                isUploading = isUploading,
                uploadError = uploadError,
                onSaveChanges = onSaveChanges
            )
        }
    }
}

/**
 * Stateless profile photo section
 */
@Composable
fun ProfilePhotoSection(
    profilePhotoUrl: String?,
    selectedPhotoData: FileData?,
    onImagePick: () -> Unit
) {
    Box(
        contentAlignment = Alignment.BottomEnd,
        modifier = Modifier.padding(bottom = 8.dp)
    ) {
        val model = selectedPhotoData?.data ?: profilePhotoUrl

        AsyncImage(
            model = model,
            contentDescription = "Profile Photo",
            modifier = Modifier
                .size(120.dp)
                .clip(CircleShape)
                .border(3.dp, MaterialTheme.colorScheme.primary, CircleShape),
            contentScale = ContentScale.Crop
        )

        IconButton(
            onClick = onImagePick,
            modifier = Modifier
                .offset(x = 4.dp, y = 4.dp)
                .clip(CircleShape)
                .size(36.dp)
        ) {
            Icon(
                imageVector = Icons.Default.CameraAlt,
                contentDescription = stringResource(Res.string.change_photo),
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

/**
 * Stateless section header
 */
@Composable
fun SectionHeader(text: String) {
    Spacer(modifier = Modifier.height(8.dp))
    Text(
        text = text,
        style = MaterialTheme.typography.labelMedium.copy(
            fontWeight = FontWeight.SemiBold,
            letterSpacing = 1.sp
        ),
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 8.dp)
    )
}

/**
 * Stateless basic info fields
 */
@Composable
fun BasicInfoFields(
    name: String,
    surname: String,
    bio: String,
    onNameChange: (String) -> Unit,
    onSurnameChange: (String) -> Unit,
    onBioChange: (String) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {

        OutlinedTextField(
            value = name,
            onValueChange = onNameChange,
            label = { Text(stringResource(Res.string.name)) },
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = surname,
            onValueChange = onSurnameChange,
            label = { Text(stringResource(Res.string.surname)) },
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = bio,
            onValueChange = onBioChange,
            label = {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(stringResource(Res.string.bio))
                    Text(
                        text = "${bio.length}/150",
                        style = MaterialTheme.typography.bodySmall,
                    )
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(120.dp),
            maxLines = 4,
        )
    }
}

/**
 * Stateless gender selector
 */
@Composable
fun GenderSelector(
    selectedGender: String?,
    onGenderSelect: (String) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        GenderButton(
            text = stringResource(Res.string.male),
            isSelected = selectedGender == "Male",
            onClick = { onGenderSelect("Male") },
            modifier = Modifier.weight(1f)
        )
        GenderButton(
            text = stringResource(Res.string.female),
            isSelected = selectedGender == "Female",
            onClick = { onGenderSelect("Female") },
            modifier = Modifier.weight(1f)
        )
        GenderButton(
            text = stringResource(Res.string.gender_other),
            isSelected = selectedGender == "Other",
            onClick = { onGenderSelect("Other") },
            modifier = Modifier.weight(1f)
        )
    }
}

/**
 * Stateless interest selector
 */
@Composable
fun InterestSelector(
    selectedInterest: String?,
    onInterestSelect: (String) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        InterestButton(
            text = stringResource(Res.string.male),
            isSelected = selectedInterest == "Male",
            onClick = { onInterestSelect("Male") },
            modifier = Modifier.weight(1f)
        )
        InterestButton(
            text = stringResource(Res.string.female),
            isSelected = selectedInterest == "Female",
            onClick = { onInterestSelect("Female") },
            modifier = Modifier.weight(1f)
        )
        InterestButton(
            text = stringResource(Res.string.both),
            isSelected = selectedInterest == "Both",
            onClick = { onInterestSelect("Both") },
            modifier = Modifier.weight(1f)
        )
    }
}

/**
 * Stateless save button
 */
@Composable
fun SaveButton(
    isUploading: Boolean,
    uploadError: String?,
    onSaveChanges: () -> Unit
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Spacer(modifier = Modifier.height(16.dp))
        Button(
            onClick = onSaveChanges,
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
            enabled = !isUploading,
            shape = RoundedCornerShape(28.dp),
        ) {
            if (isUploading) {
                CircularProgressIndicator(
                    modifier = Modifier.size(24.dp),
                )
            } else {
                Text(
                    text = stringResource(Res.string.save_changes),
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold
                    )
                )
            }
        }

        if (uploadError != null) {
            Text(
                text = uploadError,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.error,
                modifier = Modifier.padding(top = 8.dp)
            )
        }
    }
}

/**
 * Stateless gender button component
 */
@Composable
fun GenderButton(
    text: String,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Button(
        onClick = onClick,
        modifier = modifier.height(48.dp),
        shape = RoundedCornerShape(24.dp),
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.bodyMedium.copy(
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
            )
        )
    }
}

/**
 * Stateless interest button component
 */
@Composable
fun InterestButton(
    text: String,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Button(
        onClick = onClick,
        modifier = modifier.height(48.dp),
        shape = RoundedCornerShape(24.dp),
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.bodyMedium.copy(
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
            )
        )
    }
}

// ==================== Previews ====================

@Preview(showBackground = true)
@Composable
fun PreviewGenderButtonUpdate() {
    AppTheme {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            GenderButton(
                text = "Male",
                isSelected = true,
                onClick = {}
            )
            GenderButton(
                text = "Female",
                isSelected = false,
                onClick = {}
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun PreviewInterestButton() {
    AppTheme {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            InterestButton(
                text = "Male",
                isSelected = true,
                onClick = {}
            )
            InterestButton(
                text = "Both",
                isSelected = false,
                onClick = {}
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun PreviewErrorState() {
    AppTheme {
        ErrorState(
            error = "Failed to load profile. Please check your connection.",
            onRetry = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
fun PreviewSectionHeader() {
    AppTheme {
        Column(modifier = Modifier.padding(16.dp)) {
            SectionHeader(text = "Basic Information")
        }
    }
}

@Preview(showBackground = true)
@Composable
fun PreviewBasicInfoFields() {
    AppTheme {
        BasicInfoFields(
            name = "John",
            surname = "Doe",
            bio = "Hello, I'm a software developer who loves hiking and photography.",
            onNameChange = {},
            onSurnameChange = {},
            onBioChange = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
fun PreviewGenderSelector() {
    AppTheme {
        Column(modifier = Modifier.padding(16.dp)) {
            GenderSelector(
                selectedGender = "Male",
                onGenderSelect = {}
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun PreviewInterestSelector() {
    AppTheme {
        Column(modifier = Modifier.padding(16.dp)) {
            InterestSelector(
                selectedInterest = "Both",
                onInterestSelect = {}
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun PreviewSaveButton() {
    AppTheme {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            SaveButton(
                isUploading = false,
                uploadError = null,
                onSaveChanges = {}
            )
            SaveButton(
                isUploading = true,
                uploadError = null,
                onSaveChanges = {}
            )
            SaveButton(
                isUploading = false,
                uploadError = "Failed to upload photo",
                onSaveChanges = {}
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun PreviewProfilePhotoSection() {
    AppTheme {
        ProfilePhotoSection(
            profilePhotoUrl = null,
            selectedPhotoData = null,
            onImagePick = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
fun PreviewUpdateProfileContent() {
    AppTheme {
        UpdateProfileContent(
            isLoading = false,
            error = null,
            profile = ProfileResponse(
                id = "1",
                name = "John",
                surname = "Doe",
                username = "johndoe",
                email = "john@example.com",
                genderName = "Male",
                about = "Software developer passionate about mobile apps",
                profilePhotoUrl = null
            ),
            name = "John",
            surname = "Doe",
            bio = "Software developer passionate about mobile apps",
            selectedGender = "Male",
            selectedInterest = "Both",
            selectedPhotoData = null,
            isUploading = false,
            uploadError = null,
            onBack = {},
            onLogout = {},
            onNameChange = {},
            onSurnameChange = {},
            onBioChange = {},
            onGenderSelect = {},
            onInterestSelect = {},
            onImagePick = {},
            onSaveChanges = {},
            onRetry = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
fun PreviewUpdateProfileContentLoading() {
    AppTheme {
        UpdateProfileContent(
            isLoading = true,
            error = null,
            profile = null,
            name = "",
            surname = "",
            bio = "",
            selectedGender = null,
            selectedInterest = null,
            selectedPhotoData = null,
            isUploading = false,
            uploadError = null,
            onBack = {},
            onLogout = {},
            onNameChange = {},
            onSurnameChange = {},
            onBioChange = {},
            onGenderSelect = {},
            onInterestSelect = {},
            onImagePick = {},
            onSaveChanges = {},
            onRetry = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
fun PreviewUpdateProfileContentError() {
    AppTheme {
        UpdateProfileContent(
            isLoading = false,
            error = "Failed to load profile. Please check your connection.",
            profile = null,
            name = "",
            surname = "",
            bio = "",
            selectedGender = null,
            selectedInterest = null,
            selectedPhotoData = null,
            isUploading = false,
            uploadError = null,
            onBack = {},
            onLogout = {},
            onNameChange = {},
            onSurnameChange = {},
            onBioChange = {},
            onGenderSelect = {},
            onInterestSelect = {},
            onImagePick = {},
            onSaveChanges = {},
            onRetry = {}
        )
    }
}
