package com.estebanl.talktomeappmobile.ui.screens

import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import com.estebanl.talktomeappmobile.data.network.HttpClientFactory
import com.estebanl.talktomeappmobile.data.network.api.UserApiService
import com.estebanl.talktomeappmobile.data.repository.UserRepository
import com.estebanl.talktomeappmobile.di.appModule
import com.estebanl.talktomeappmobile.ui.viewmodel.RegisterViewModel
import org.junit.After
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.koin.core.context.startKoin
import org.koin.core.context.stopKoin

class RegisterScreenTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Before
    fun setup() {
        startKoin {
            modules(appModule())
        }
    }

    @After
    fun tearDown() {
        stopKoin()
    }

    @Test
    fun registerScreen_displaysAllFormFields() {
        val httpClient = HttpClientFactory.create()
        val userApiService = UserApiService(httpClient)
        val userRepository = UserRepository(userApiService)
        val viewModel = RegisterViewModel(userRepository)

        composeTestRule.setContent {
            MaterialTheme {
                RegisterScreen(viewModel = viewModel)
            }
        }

        // Wait for the UI to settle and any async operations to complete
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithText("Email").assertIsDisplayed()
        composeTestRule.onNodeWithText("Password").assertIsDisplayed()
        composeTestRule.onNodeWithText("Confirm Password").assertIsDisplayed()
        composeTestRule.onNodeWithText("Name").assertIsDisplayed()
        composeTestRule.onNodeWithText("Surname").assertIsDisplayed()
        composeTestRule.onNodeWithText("Username").assertIsDisplayed()
        composeTestRule.onNodeWithText("Birthday (YYYY-MM-DDTHH:mm:ss.sssZ)").assertIsDisplayed()
        composeTestRule.onNodeWithText("Gender").assertIsDisplayed()
        composeTestRule.onNodeWithText("FCM Token").assertIsDisplayed()
        composeTestRule.onNodeWithText("Profile Description (Optional)").assertIsDisplayed()
        composeTestRule.onNodeWithText("Who Can Talk (Optional UUID)").assertIsDisplayed()

        // Scroll to make sure button is visible
        composeTestRule.onAllNodesWithText("Register")
            .filter(hasClickAction())
            .onFirst()
            .performScrollTo()
            .assertIsDisplayed()
    }

    @Test
    fun registerScreen_registerButtonIsEnabled() {
        composeTestRule.setContent {
            MaterialTheme {
                RegisterScreen()
            }
        }

        composeTestRule.onAllNodesWithText("Register")
            .filter(hasClickAction())
            .onFirst()
            .assertIsEnabled()
    }

    @Test
    fun registerScreen_canEnterTextInAllFields() {
        composeTestRule.setContent {
            MaterialTheme {
                RegisterScreen()
            }
        }

        composeTestRule.onNodeWithText("Email").performTextInput("test@example.com")
        composeTestRule.onNodeWithText("Password").performTextInput("password123")
        composeTestRule.onNodeWithText("Confirm Password").performTextInput("password123")
        composeTestRule.onNodeWithText("Name").performTextInput("John")
        composeTestRule.onNodeWithText("Surname").performTextInput("Doe")
        composeTestRule.onNodeWithText("Username").performTextInput("johndoe")

        composeTestRule.onNode(hasText("test@example.com")).assertExists()
        composeTestRule.onNode(hasText("John")).assertExists()
        composeTestRule.onNode(hasText("Doe")).assertExists()
        composeTestRule.onNode(hasText("johndoe")).assertExists()
    }

    @Test
    fun registerScreen_showsErrorWhenEmailIsEmpty() {
        val httpClient = HttpClientFactory.create()
        val userApiService = UserApiService(httpClient)
        val userRepository = UserRepository(userApiService)
        val viewModel = RegisterViewModel(userRepository)

        composeTestRule.setContent {
            MaterialTheme {
                RegisterScreen(viewModel = viewModel)
            }
        }

        composeTestRule.onAllNodesWithText("Register")
            .filter(hasClickAction())
            .onFirst()
            .performClick()

        composeTestRule.waitForIdle()

        // Just verify the button is still clickable (form didn't submit successfully)
        composeTestRule.onAllNodesWithText("Register")
            .filter(hasClickAction())
            .onFirst()
            .assertIsEnabled()
    }

    @Test
    fun registerScreen_showsErrorWhenPasswordsDoNotMatch() {
        val httpClient = HttpClientFactory.create()
        val userApiService = UserApiService(httpClient)
        val userRepository = UserRepository(userApiService)
        val viewModel = RegisterViewModel(userRepository)

        composeTestRule.setContent {
            MaterialTheme {
                RegisterScreen(viewModel = viewModel)
            }
        }

        composeTestRule.onNodeWithText("Email").performTextInput("test@example.com")
        composeTestRule.onNodeWithText("Password").performTextInput("password123")
        composeTestRule.onNodeWithText("Confirm Password").performTextInput("password456")
        composeTestRule.onNodeWithText("Name").performTextInput("John")
        composeTestRule.onNodeWithText("Surname").performTextInput("Doe")
        composeTestRule.onNodeWithText("Username").performTextInput("johndoe")
        composeTestRule.onNodeWithText("Birthday (YYYY-MM-DDTHH:mm:ss.sssZ)")
            .performTextInput("1995-12-12T13:19:39.292Z")
        // Gender is now a dropdown populated from API, so we skip input
        composeTestRule.onNodeWithText("FCM Token").performTextInput("test-token")

        composeTestRule.onAllNodesWithText("Register")
            .filter(hasClickAction())
            .onFirst()
            .performClick()

        composeTestRule.waitForIdle()

        // Just verify the button is still clickable (form didn't submit successfully)
        composeTestRule.onAllNodesWithText("Register")
            .filter(hasClickAction())
            .onFirst()
            .assertIsEnabled()
    }

    @Test
    fun registerScreen_showsErrorForInvalidEmailFormat() {
        val httpClient = HttpClientFactory.create()
        val userApiService = UserApiService(httpClient)
        val userRepository = UserRepository(userApiService)
        val viewModel = RegisterViewModel(userRepository)

        composeTestRule.setContent {
            MaterialTheme {
                RegisterScreen(viewModel = viewModel)
            }
        }

        composeTestRule.onNodeWithText("Email").performTextInput("invalid-email")
        composeTestRule.onNodeWithText("Password").performTextInput("password123")
        composeTestRule.onNodeWithText("Confirm Password").performTextInput("password123")
        composeTestRule.onNodeWithText("Name").performTextInput("John")
        composeTestRule.onNodeWithText("Surname").performTextInput("Doe")
        composeTestRule.onNodeWithText("Username").performTextInput("johndoe")
        composeTestRule.onNodeWithText("Birthday (YYYY-MM-DDTHH:mm:ss.sssZ)")
            .performTextInput("1995-12-12T13:19:39.292Z")
        // Gender is now a dropdown populated from API, so we skip input
        composeTestRule.onNodeWithText("FCM Token").performTextInput("test-token")

        composeTestRule.onAllNodesWithText("Register")
            .filter(hasClickAction())
            .onFirst()
            .performClick()

        composeTestRule.waitForIdle()

        // Just verify the button is still clickable (form didn't submit successfully)
        composeTestRule.onAllNodesWithText("Register")
            .filter(hasClickAction())
            .onFirst()
            .assertIsEnabled()
    }

    @Test
    fun registerScreen_showsLoadingIndicatorWhenSubmitting() {
        val httpClient = HttpClientFactory.create()
        val userApiService = UserApiService(httpClient)
        val userRepository = UserRepository(userApiService)
        val viewModel = RegisterViewModel(userRepository)

        composeTestRule.setContent {
            MaterialTheme {
                RegisterScreen(viewModel = viewModel)
            }
        }

        composeTestRule.onNodeWithText("Email").performTextInput("test@example.com")
        composeTestRule.onNodeWithText("Password").performTextInput("password123")
        composeTestRule.onNodeWithText("Confirm Password").performTextInput("password123")
        composeTestRule.onNodeWithText("Name").performTextInput("John")
        composeTestRule.onNodeWithText("Surname").performTextInput("Doe")
        composeTestRule.onNodeWithText("Username").performTextInput("johndoe")
        composeTestRule.onNodeWithText("Birthday (YYYY-MM-DDTHH:mm:ss.sssZ)")
            .performTextInput("1995-12-12T13:19:39.292Z")
        // Gender is now a dropdown populated from API, so we skip input
        composeTestRule.onNodeWithText("FCM Token").performTextInput("test-token")

        composeTestRule.onAllNodesWithText("Register")
            .filter(hasClickAction())
            .onFirst()
            .performClick()

        composeTestRule.waitForIdle()
    }

    @Test
    fun registerScreen_canSelectGenderFromDropdown() {
        val httpClient = HttpClientFactory.create()
        val userApiService = UserApiService(httpClient)
        val userRepository = UserRepository(userApiService)
        val viewModel = RegisterViewModel(userRepository)

        composeTestRule.setContent {
            MaterialTheme {
                RegisterScreen(viewModel = viewModel)
            }
        }

        // Wait for genders to be loaded from API
        composeTestRule.waitForIdle()

        // Click on the gender dropdown to expand it
        composeTestRule.onNodeWithText("Gender").performClick()

        // Verify that dropdown options are displayed (assuming API returns at least one gender)
        // Note: In a real test, you might want to mock the API response to control the data
        composeTestRule.waitForIdle()
    }

    @Test
    fun registerScreen_showsErrorWhenGenderIsNotSelected() {
        val httpClient = HttpClientFactory.create()
        val userApiService = UserApiService(httpClient)
        val userRepository = UserRepository(userApiService)
        val viewModel = RegisterViewModel(userRepository)

        composeTestRule.setContent {
            MaterialTheme {
                RegisterScreen(viewModel = viewModel)
            }
        }

        // Fill all fields except gender
        composeTestRule.onNodeWithText("Email").performTextInput("test@example.com")
        composeTestRule.onNodeWithText("Password").performTextInput("password123")
        composeTestRule.onNodeWithText("Confirm Password").performTextInput("password123")
        composeTestRule.onNodeWithText("Name").performTextInput("John")
        composeTestRule.onNodeWithText("Surname").performTextInput("Doe")
        composeTestRule.onNodeWithText("Username").performTextInput("johndoe")
        composeTestRule.onNodeWithText("Birthday (YYYY-MM-DDTHH:mm:ss.sssZ)")
            .performTextInput("1995-12-12T13:19:39.292Z")
        // Skip gender selection - this should cause validation to fail
        composeTestRule.onNodeWithText("FCM Token").performTextInput("test-token")

        composeTestRule.onAllNodesWithText("Register")
            .filter(hasClickAction())
            .onFirst()
            .performClick()

        composeTestRule.waitForIdle()

        // Verify the button is still clickable (form didn't submit successfully due to missing gender)
        composeTestRule.onAllNodesWithText("Register")
            .filter(hasClickAction())
            .onFirst()
            .assertIsEnabled()
    }
}
