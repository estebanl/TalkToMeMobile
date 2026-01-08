package com.estebanl.talktomeappmobile.data.network.models

import kotlinx.serialization.Serializable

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
    val creationDate: String,
    val profilePhoto: String? = null,
    val photoOfTheDay: String? = null,
    val photos: List<Photo>? = null,
    val photosCounter: Int = 0,
    val description: String? = null,
    val userName: String? = null,
    val hashId: Long? = null,
)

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
    val ids: List<Long>,
    val userGenderId: String? = null
)

@Serializable
data class UpdateWhoCanTalkProfileModel(
    val userName: String,
    val whoCanTalk: String
)

