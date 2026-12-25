package com.example

import androidx.compose.ui.test.assertExists
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.example.auth.AuthScreen
import com.example.ui.theme.SpellCircleTheme
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith
import org.junit.Rule

/**
 * Instrumented test, which will execute on an Android device.
 *
 * See [testing documentation](http://d.android.com/tools/testing).
 */
@RunWith(AndroidJUnit4::class)
class ExampleInstrumentedTest {
  @get:Rule
  val composeRule = createComposeRule()

  @Test
  fun useAppContext() {
    // Context of the app under test.
    val appContext = InstrumentationRegistry.getInstrumentation().targetContext
    assertEquals(BuildConfig.APPLICATION_ID, appContext.packageName)
  }

  @Test
  fun authLandingOffersEmailSignInAndAccountCreation() {
    composeRule.setContent {
      SpellCircleTheme {
        AuthScreen(onAuthSuccess = {})
      }
    }

    composeRule.onNodeWithTag("auth_email_input").assertExists()
    composeRule.onNodeWithTag("auth_password_input").assertExists()
    composeRule.onNodeWithTag("email_sign_in_button").assertExists()
    composeRule.onNodeWithText("New here? Create an account").performClick()
    composeRule.onNodeWithTag("create_account_button").assertExists()
  }
}
