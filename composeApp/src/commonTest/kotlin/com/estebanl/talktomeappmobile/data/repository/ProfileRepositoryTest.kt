package com.estebanl.talktomeappmobile.data.repository

import com.estebanl.talktomeappmobile.data.datastore.UserPreferencesManager
import com.estebanl.talktomeappmobile.data.network.api.ProfileApiService
import com.estebanl.talktomeappmobile.data.network.models.CustomResponse
import com.estebanl.talktomeappmobile.data.network.models.ProfileResponse
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertTrue

class ProfileRepositoryTest {

    private val mockProfileResponse = ProfileResponse(
        userName = "testuser",
        email = "test@example.com",
        photos = listOf("photo1.jpg", "photo2.jpg"),
        photoOfTheDay = "photo1.jpg",
        whoCanTalk = "Everyone",
        genderId = 1,
        country = "USA",
        city = "New York"
    )

    @Test
    fun `getProfileByUsername returns success when API call succeeds`() = runTest {
        val mockApiService = object : ProfileApiService(null!!) {
            override suspend fun getProfileByUsername(username: String, token: String): CustomResponse<ProfileResponse> {
                return CustomResponse(
                    isSuccess = true,
                    data = mockProfileResponse,
                    message = "Success"
                )
            }
        }

        val mockPreferencesManager = object : UserPreferencesManager(null!!) {
            override val authToken = flowOf("test-token")
        }

        val repository = ProfileRepository(mockApiService, mockPreferencesManager)

        val result = repository.getProfileByUsername("testuser")

        assertTrue(result.isSuccess)
        assertTrue(result.getOrNull()?.userName == "testuser")
    }

    @Test
    fun `getCurrentUserProfile returns failure when username is not found`() = runTest {
        val mockApiService = object : ProfileApiService(null!!) {
            override suspend fun getProfileByUsername(username: String, token: String): CustomResponse<ProfileResponse> {
                return CustomResponse(
                    isSuccess = true,
                    data = mockProfileResponse,
                    message = "Success"
                )
            }
        }

        val mockPreferencesManager = object : UserPreferencesManager(null!!) {
            override val userName = flowOf("")
            override val authToken = flowOf("test-token")
        }

        val repository = ProfileRepository(mockApiService, mockPreferencesManager)

        val result = repository.getCurrentUserProfile()

        assertTrue(result.isFailure)
    }

    @Test
    fun `getCurrentUserProfile returns failure when token is not found`() = runTest {
        val mockApiService = object : ProfileApiService(null!!) {
            override suspend fun getProfileByUsername(username: String, token: String): CustomResponse<ProfileResponse> {
                return CustomResponse(
                    isSuccess = true,
                    data = mockProfileResponse,
                    message = "Success"
                )
            }
        }

        val mockPreferencesManager = object : UserPreferencesManager(null!!) {
            override val userName = flowOf("testuser")
            override val authToken = flowOf("")
        }

        val repository = ProfileRepository(mockApiService, mockPreferencesManager)

        val result = repository.getCurrentUserProfile()

        assertTrue(result.isFailure)
    }
}

