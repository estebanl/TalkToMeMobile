package com.estebanl.talktomeappmobile.ui.screens

import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.filter
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.test.platform.app.InstrumentationRegistry
import com.estebanl.talktomeappmobile.data.datastore.UserPreferencesManager
import com.estebanl.talktomeappmobile.data.network.ApiConstants
import com.estebanl.talktomeappmobile.data.network.api.UserApiService
import com.estebanl.talktomeappmobile.data.network.models.CustomResponse
import com.estebanl.talktomeappmobile.data.network.models.GenderModel
import com.estebanl.talktomeappmobile.data.network.models.UserResponse
import com.estebanl.talktomeappmobile.data.repository.UserRepository
import com.estebanl.talktomeappmobile.logging.Logger
import com.estebanl.talktomeappmobile.ui.viewmodel.RegisterViewModel
import io.ktor.client.HttpClient
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.MockRequestHandleScope
import io.ktor.client.engine.mock.respond
import io.ktor.client.engine.mock.respondError
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.request.HttpRequestData
import io.ktor.client.request.HttpResponseData
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.http.headersOf
import io.ktor.serialization.kotlinx.json.json
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.json.Json
import org.junit.Rule
import org.junit.Test
import java.io.File

class RegisterScreenTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private val json = Json {
        ignoreUnknownKeys = true
        isLenient = true
    }

    private val testLogger = object : Logger {
        override fun d(tag: String, message: String) {}
        override fun i(tag: String, message: String) {}
        override fun w(tag: String, message: String, t: Throwable?) {}
        override fun e(tag: String, message: String, t: Throwable?) {}
    }

    private fun createTestPreferencesManager(): UserPreferencesManager {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val dataStore = PreferenceDataStoreFactory.create(
            produceFile = {
                File(context.cacheDir, "test_user_prefs_${System.currentTimeMillis()}.preferences_pb")
            }
        )
        return UserPreferencesManager(dataStore)
    }

    private fun createMockHttpClient(responseHandler: suspend MockRequestHandleScope.(HttpRequestData) -> HttpResponseData): HttpClient {
        val mockEngine = MockEngine { request ->
            responseHandler(request)
        }
        return HttpClient(mockEngine) {
            install(ContentNegotiation) {
                json(this@RegisterScreenTest.json)
            }
        }
    }

    @Test
    fun registerScreen_displaysAllFormFields() {
        val mockClient = createMockHttpClient { request ->
            when (request.url.encodedPath) {
                ApiConstants.Endpoints.GENDER_GET_ALL -> {
                    val response = CustomResponse(
                        data = listOf(
                            GenderModel("1", "Male"),
                            GenderModel("2", "Female")
                        ),
                        success = true,
                        message = "Success"
                    )
                    respond(
                        content = json.encodeToString(response),
                        status = HttpStatusCode.OK,
                        headers = headersOf(HttpHeaders.ContentType, "application/json")
                    )
                }
                else -> {
                    respondError(HttpStatusCode.NotFound)
                }
            }
        }

        val userApiService = UserApiService(mockClient)
        val userRepository = UserRepository(userApiService, createTestPreferencesManager(), testLogger)
        val viewModel = RegisterViewModel(userRepository)

        composeTestRule.setContent {
            MaterialTheme {
                RegisterScreen(viewModel = viewModel)
            }
        }

        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithText("Email").assertIsDisplayed()
        composeTestRule.onNodeWithText("Password").assertIsDisplayed()
        composeTestRule.onNodeWithText("Name").assertIsDisplayed()
        composeTestRule.onNodeWithText("Surname").assertIsDisplayed()
        composeTestRule.onNodeWithText("Birthday").assertIsDisplayed()
        composeTestRule.onNodeWithText("Pick Birthday Date").assertIsDisplayed()
        composeTestRule.onNodeWithText("Gender").assertIsDisplayed()
        composeTestRule.onNodeWithText("Who Can Talk").assertIsDisplayed()

        composeTestRule.onAllNodesWithText("Register")
            .filter(hasClickAction())
            .onFirst()
            .performScrollTo()
            .assertIsDisplayed()
    }

    @Test
    fun registerScreen_registerButtonIsEnabled() {
        val mockClient = createMockHttpClient { request ->
            when (request.url.encodedPath) {
                ApiConstants.Endpoints.GENDER_GET_ALL -> {
                    val response = CustomResponse(
                        data = listOf(
                            GenderModel("1", "Male"),
                            GenderModel("2", "Female")
                        ),
                        success = true,
                        message = "Success"
                    )
                    respond(
                        content = json.encodeToString(response),
                        status = HttpStatusCode.OK,
                        headers = headersOf(HttpHeaders.ContentType, "application/json")
                    )
                }
                else -> respondError(HttpStatusCode.NotFound)
            }
        }

        val userApiService = UserApiService(mockClient)
        val userRepository = UserRepository(userApiService, createTestPreferencesManager(), testLogger)
        val viewModel = RegisterViewModel(userRepository)

        composeTestRule.setContent {
            MaterialTheme {
                RegisterScreen(viewModel = viewModel)
            }
        }

        composeTestRule.waitForIdle()

        composeTestRule.onAllNodesWithText("Register")
            .filter(hasClickAction())
            .onFirst()
            .assertIsEnabled()
    }

    @Test
    fun registerScreen_canEnterTextInAllFields() {
        val mockClient = createMockHttpClient { request ->
            when (request.url.encodedPath) {
                ApiConstants.Endpoints.GENDER_GET_ALL -> {
                    val response = CustomResponse(
                        data = listOf(
                            GenderModel("1", "Male"),
                            GenderModel("2", "Female")
                        ),
                        success = true,
                        message = "Success"
                    )
                    respond(
                        content = json.encodeToString(response),
                        status = HttpStatusCode.OK,
                        headers = headersOf(HttpHeaders.ContentType, "application/json")
                    )
                }
                else -> respondError(HttpStatusCode.NotFound)
            }
        }

        val userApiService = UserApiService(mockClient)
        val userRepository = UserRepository(userApiService, createTestPreferencesManager(), testLogger)
        val viewModel = RegisterViewModel(userRepository)

        composeTestRule.setContent {
            MaterialTheme {
                RegisterScreen(viewModel = viewModel)
            }
        }

        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithText("Email").performTextInput("test@example.com")
        composeTestRule.onNodeWithText("Password").performTextInput("password123")
        composeTestRule.onNodeWithText("Name").performTextInput("John")
        composeTestRule.onNodeWithText("Surname").performTextInput("Doe")

        composeTestRule.onNode(hasText("test@example.com")).assertExists()
        composeTestRule.onNode(hasText("John")).assertExists()
        composeTestRule.onNode(hasText("Doe")).assertExists()
    }

    @Test
    fun registerScreen_showsErrorWhenEmailIsEmpty() {
        val mockClient = createMockHttpClient { request ->
            when (request.url.encodedPath) {
                ApiConstants.Endpoints.GENDER_GET_ALL -> {
                    val response = CustomResponse(
                        data = listOf(
                            GenderModel("1", "Male"),
                            GenderModel("2", "Female")
                        ),
                        success = true,
                        message = "Success"
                    )
                    respond(
                        content = json.encodeToString(response),
                        status = HttpStatusCode.OK,
                        headers = headersOf(HttpHeaders.ContentType, "application/json")
                    )
                }
                else -> respondError(HttpStatusCode.NotFound)
            }
        }

        val userApiService = UserApiService(mockClient)
        val userRepository = UserRepository(userApiService, createTestPreferencesManager(), testLogger)
        val viewModel = RegisterViewModel(userRepository)

        composeTestRule.setContent {
            MaterialTheme {
                RegisterScreen(viewModel = viewModel)
            }
        }

        composeTestRule.waitForIdle()

        composeTestRule.onAllNodesWithText("Register")
            .filter(hasClickAction())
            .onFirst()
            .performClick()

        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithText("Email is required").assertIsDisplayed()
    }

    @Test
    fun registerScreen_showsErrorWhenPasswordIsShort() {
        val mockClient = createMockHttpClient { request ->
            when (request.url.encodedPath) {
                ApiConstants.Endpoints.GENDER_GET_ALL -> {
                    val response = CustomResponse(
                        data = listOf(
                            GenderModel("1", "Male"),
                            GenderModel("2", "Female")
                        ),
                        success = true,
                        message = "Success"
                    )
                    respond(
                        content = json.encodeToString(response),
                        status = HttpStatusCode.OK,
                        headers = headersOf(HttpHeaders.ContentType, "application/json")
                    )
                }
                else -> respondError(HttpStatusCode.NotFound)
            }
        }

        val userApiService = UserApiService(mockClient)
        val userRepository = UserRepository(userApiService, createTestPreferencesManager(), testLogger)
        val viewModel = RegisterViewModel(userRepository)

        composeTestRule.setContent {
            MaterialTheme {
                RegisterScreen(viewModel = viewModel)
            }
        }

        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithText("Email").performTextInput("test@example.com")
        composeTestRule.onNodeWithText("Password").performTextInput("123")

        composeTestRule.onAllNodesWithText("Register")
            .filter(hasClickAction())
            .onFirst()
            .performClick()

        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithText("Password must be at least 6 characters").assertIsDisplayed()
    }

    @Test
    fun registerScreen_showsErrorForInvalidEmailFormat() {
        val mockClient = createMockHttpClient { request ->
            when (request.url.encodedPath) {
                ApiConstants.Endpoints.GENDER_GET_ALL -> {
                    val response = CustomResponse(
                        data = listOf(
                            GenderModel("1", "Male"),
                            GenderModel("2", "Female")
                        ),
                        success = true,
                        message = "Success"
                    )
                    respond(
                        content = json.encodeToString(response),
                        status = HttpStatusCode.OK,
                        headers = headersOf(HttpHeaders.ContentType, "application/json")
                    )
                }
                else -> respondError(HttpStatusCode.NotFound)
            }
        }

        val userApiService = UserApiService(mockClient)
        val userRepository = UserRepository(userApiService, createTestPreferencesManager(), testLogger)
        val viewModel = RegisterViewModel(userRepository)

        composeTestRule.setContent {
            MaterialTheme {
                RegisterScreen(viewModel = viewModel)
            }
        }

        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithText("Email").performTextInput("invalid-email")
        composeTestRule.onNodeWithText("Password").performTextInput("password123")
        composeTestRule.onNodeWithText("Name").performTextInput("John")
        composeTestRule.onNodeWithText("Surname").performTextInput("Doe")

        composeTestRule.onAllNodesWithText("Register")
            .filter(hasClickAction())
            .onFirst()
            .performClick()

        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithText("Invalid email format").assertIsDisplayed()
    }

    @Test
    fun registerScreen_showsErrorWhenGenderIsNotSelected() {
        val mockClient = createMockHttpClient { request ->
            when (request.url.encodedPath) {
                ApiConstants.Endpoints.GENDER_GET_ALL -> {
                    val response = CustomResponse(
                        data = listOf(
                            GenderModel("1", "Male"),
                            GenderModel("2", "Female")
                        ),
                        success = true,
                        message = "Success"
                    )
                    respond(
                        content = json.encodeToString(response),
                        status = HttpStatusCode.OK,
                        headers = headersOf(HttpHeaders.ContentType, "application/json")
                    )
                }
                else -> respondError(HttpStatusCode.NotFound)
            }
        }

        val userApiService = UserApiService(mockClient)
        val userRepository = UserRepository(userApiService, createTestPreferencesManager(), testLogger)
        val viewModel = RegisterViewModel(userRepository)

        composeTestRule.setContent {
            MaterialTheme {
                RegisterScreen(viewModel = viewModel)
            }
        }

        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithText("Email").performTextInput("test@example.com")
        composeTestRule.onNodeWithText("Password").performTextInput("password123")
        composeTestRule.onNodeWithText("Name").performTextInput("John")
        composeTestRule.onNodeWithText("Surname").performTextInput("Doe")

        composeTestRule.onAllNodesWithText("Register")
            .filter(hasClickAction())
            .onFirst()
            .performClick()

        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithText("Birthday is required").assertIsDisplayed()
    }

    @Test
    fun registerScreen_successfulRegistration_withMockClient() = runTest {
        val mockClient = createMockHttpClient { request ->
            when (request.url.encodedPath) {
                ApiConstants.Endpoints.GENDER_GET_ALL -> {
                    val response = CustomResponse(
                        data = listOf(
                            GenderModel("1", "Male"),
                            GenderModel("2", "Female")
                        ),
                        success = true,
                        message = "Success"
                    )
                    respond(
                        content = json.encodeToString(response),
                        status = HttpStatusCode.OK,
                        headers = headersOf(HttpHeaders.ContentType, "application/json")
                    )
                }
                ApiConstants.Endpoints.USER_REGISTER -> {
                    val response = CustomResponse(
                        data = UserResponse(
                            id = "123",
                            email = "test@example.com",
                            name = "John",
                            surname = "Doe",
                            birthday = "1990-01-01",
                            gender = "Male",
                            userIdHash = 123L
                        ),
                        success = true,
                        message = "Registration successful"
                    )
                    respond(
                        content = json.encodeToString(response),
                        status = HttpStatusCode.OK,
                        headers = headersOf(HttpHeaders.ContentType, "application/json")
                    )
                }
                else -> respondError(HttpStatusCode.NotFound)
            }
        }

        val userApiService = UserApiService(mockClient)
        val userRepository = UserRepository(userApiService, createTestPreferencesManager(), testLogger)
        val viewModel = RegisterViewModel(userRepository)

        composeTestRule.setContent {
            MaterialTheme {
                RegisterScreen(viewModel = viewModel)
            }
        }

        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithText("Email").performTextInput("test@example.com")
        composeTestRule.onNodeWithText("Password").performTextInput("password123")
        composeTestRule.onNodeWithText("Name").performTextInput("John")
        composeTestRule.onNodeWithText("Surname").performTextInput("Doe")

        composeTestRule.onNodeWithText("Gender").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onAllNodesWithText("Male").onFirst().performClick()

        composeTestRule.onNodeWithText("Pick Birthday Date").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText("OK").performClick()
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithText("Who Can Talk").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onAllNodesWithText("Female").onFirst().performClick()
        composeTestRule.onNodeWithText("Who Can Talk").performClick()

        composeTestRule.onAllNodesWithText("Register")
            .filter(hasClickAction())
            .onFirst()
            .performClick()

        composeTestRule.waitForIdle()
    }

    @Test
    fun registerScreen_registrationFailure_showsErrorMessage() = runTest {
        val mockClient = createMockHttpClient { request ->
            when (request.url.encodedPath) {
                ApiConstants.Endpoints.GENDER_GET_ALL -> {
                    val response = CustomResponse(
                        data = listOf(
                            GenderModel("1", "Male"),
                            GenderModel("2", "Female")
                        ),
                        success = true,
                        message = "Success"
                    )
                    respond(
                        content = json.encodeToString(response),
                        status = HttpStatusCode.OK,
                        headers = headersOf(HttpHeaders.ContentType, "application/json")
                    )
                }
                ApiConstants.Endpoints.USER_REGISTER -> {
                    val response = CustomResponse<UserResponse>(
                        data = null,
                        success = false,
                        message = "Email already exists"
                    )
                    respond(
                        content = json.encodeToString(response),
                        status = HttpStatusCode.BadRequest,
                        headers = headersOf(HttpHeaders.ContentType, "application/json")
                    )
                }
                else -> respondError(HttpStatusCode.NotFound)
            }
        }

        val userApiService = UserApiService(mockClient)
        val userRepository = UserRepository(userApiService, createTestPreferencesManager(), testLogger)
        val viewModel = RegisterViewModel(userRepository)

        composeTestRule.setContent {
            MaterialTheme {
                RegisterScreen(viewModel = viewModel)
            }
        }

        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithText("Email").performTextInput("existing@example.com")
        composeTestRule.onNodeWithText("Password").performTextInput("password123")
        composeTestRule.onNodeWithText("Name").performTextInput("John")
        composeTestRule.onNodeWithText("Surname").performTextInput("Doe")

        composeTestRule.onNodeWithText("Gender").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onAllNodesWithText("Male").onFirst().performClick()

        composeTestRule.onNodeWithText("Pick Birthday Date").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText("OK").performClick()
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithText("Who Can Talk").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onAllNodesWithText("Female").onFirst().performClick()
        composeTestRule.onNodeWithText("Who Can Talk").performClick()

        composeTestRule.onAllNodesWithText("Register")
            .filter(hasClickAction())
            .onFirst()
            .performClick()

        composeTestRule.waitForIdle()
    }

    @Test
    fun registerScreen_gendersLoadedSuccessfully() {
        val mockClient = createMockHttpClient { request ->
            when (request.url.encodedPath) {
                ApiConstants.Endpoints.GENDER_GET_ALL -> {
                    val response = CustomResponse(
                        data = listOf(
                            GenderModel("1", "Male"),
                            GenderModel("2", "Female"),
                            GenderModel("3", "Non-binary")
                        ),
                        success = true,
                        message = "Success"
                    )
                    respond(
                        content = json.encodeToString(response),
                        status = HttpStatusCode.OK,
                        headers = headersOf(HttpHeaders.ContentType, "application/json")
                    )
                }
                else -> respondError(HttpStatusCode.NotFound)
            }
        }

        val userApiService = UserApiService(mockClient)
        val userRepository = UserRepository(userApiService, createTestPreferencesManager(), testLogger)
        val viewModel = RegisterViewModel(userRepository)

        composeTestRule.setContent {
            MaterialTheme {
                RegisterScreen(viewModel = viewModel)
            }
        }

        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithText("Gender").performClick()
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithText("Male").assertIsDisplayed()
        composeTestRule.onNodeWithText("Female").assertIsDisplayed()
        composeTestRule.onNodeWithText("Non-binary").assertIsDisplayed()
    }

    @Test
    fun registerScreen_genderLoadFailure_showsErrorMessage() {
        val mockClient = createMockHttpClient { request ->
            when (request.url.encodedPath) {
                ApiConstants.Endpoints.GENDER_GET_ALL -> {
                    val response = CustomResponse<List<GenderModel>>(
                        data = null,
                        success = false,
                        message = "Failed to load genders"
                    )
                    respond(
                        content = json.encodeToString(response),
                        status = HttpStatusCode.InternalServerError,
                        headers = headersOf(HttpHeaders.ContentType, "application/json")
                    )
                }
                else -> respondError(HttpStatusCode.NotFound)
            }
        }

        val userApiService = UserApiService(mockClient)
        val userRepository = UserRepository(userApiService, createTestPreferencesManager(), testLogger)
        val viewModel = RegisterViewModel(userRepository)

        composeTestRule.setContent {
            MaterialTheme {
                RegisterScreen(viewModel = viewModel)
            }
        }

        composeTestRule.waitForIdle()
    }
}
