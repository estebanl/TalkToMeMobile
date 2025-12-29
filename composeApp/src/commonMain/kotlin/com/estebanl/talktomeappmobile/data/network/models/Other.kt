package com.estebanl.talktomeappmobile.data.network.models

import kotlinx.serialization.Serializable

@Serializable
data class GenderOutcomeModel(
    val id: Int,
    val name: String
)

@Serializable
data class CreateWalkingViewModel(
    val userName: String,
    val latitude: Double,
    val longitude: Double
)

