package com.estebanl.talktomeappmobile.data.network.models

import kotlinx.serialization.Serializable

@Serializable
data class ProfileResponse(
    val userName: String,
    val email: String? = null,
    val photos: List<String>? = null,
    val photoOfTheDay: String? = null,
    val whoCanTalk: String? = null,
    val genderId: Int? = null,
    val country: String? = null,
    val city: String? = null
)

@Serializable
data class AddPhotoToProfileModel(
    val userName: String,
    val photo: String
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
data class UpdateWhoCanTalkProfileModel(
    val userName: String,
    val whoCanTalk: String
)

