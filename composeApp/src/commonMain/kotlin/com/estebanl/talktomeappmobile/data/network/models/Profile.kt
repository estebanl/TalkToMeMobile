package com.estebanl.talktomeappmobile.data.network.models

import kotlinx.serialization.Serializable
import kotlin.time.Clock
import kotlin.time.Instant

@Serializable
data class Photo(
    val id: String,
    val photoUrl: String? = null,
    val description: String? = null,
    val profileId: String? = null
)

@Serializable
data class ProfileResponse(
    val id: String,
    val email: String,
    val name: String,
    val surname: String,
    val genderId: String? = null,
    val genderName: String? = null,
    val birthday: String? = null,
    val displayedBirthday: String? = null,
    val creationDate: String? = null,
    val profilePhotoUrl: String? = null,
    val photoOfTheDay: String? = null,
    val photosCounter: Int = 0,
    val about: String? = null,
    val username: String? = null,
    val userIdHash: Long? = null,
    val fcmToken: String? = null,
) {
    val fullName: String get() = "$name $surname"
    val photos: List<String> = listOf("https://picsum.photos/seed/picsum/200/300","https://picsum.photos/seed/picsum/200/300","https://picsum.photos/seed/picsum/200/300","https://picsum.photos/seed/picsum/200/300")
    val age = birthday?.let {
        try {
            (Clock.System.now() - Instant.parse(it)).inWholeDays / 365
        } catch (_: Exception) {
            null
        }
    }?.coerceAtLeast(18) ?: 18
}

@Serializable
data class AddPhotoToProfileModel(
    val userName: String,
    val userEmail: String,
    val description: String? = null
)

@Serializable
data class AddOrUpdatePhotoToProfileModel(
    val userName: String,
    val photo: String
)

@Serializable
data class GetProfilesByUserNamesModel(
    val userNames: List<String>
)

@Serializable
data class GetProfilesByHashIdsModel(
    val hashes: List<Long>,
    val userGenderId: String? = null
)

@Serializable
data class UpdateWhoCanTalkProfileModel(
    val userName: String,
    val whoCanTalk: String
)

@Serializable
data class ProfilePhotoResponse(
    val photoUrl: String = "",
    val userId: String? = null
)

@Serializable
data class UserPhotoResponse(
    val id: String,
    val photoUrl: String,
    val userId: String,
    val description: String? = null,
    val creationDate: String // ISO 8601 format
)

@Serializable
data class UserPhotosListResponse(
    val photos: List<UserPhotoResponse>,
    val totalCount: Int,
    val page: Int,
    val pageSize: Int,
    val hasMorePages: Boolean
)

