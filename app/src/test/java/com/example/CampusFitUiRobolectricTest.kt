package com.example

import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import androidx.test.core.app.ApplicationProvider
import com.example.data.ClockProvider
import com.example.data.SharedPreferencesCampusFitRepository
import com.example.ui.CampusFitApp
import com.example.ui.CampusFitViewModel
import com.example.ui.theme.CampusFitTheme
import java.util.Calendar
import java.util.TimeZone
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class CampusFitUiRobolectricTest {

  @get:Rule
  val composeTestRule = createComposeRule()

  private lateinit var viewModel: CampusFitViewModel

  @Before
  fun setUp() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val prefs = context.getSharedPreferences(
      SharedPreferencesCampusFitRepository.PREFS_NAME,
      Context.MODE_PRIVATE,
    )
    prefs.edit().clear().commit()

    val fixedClock = object : ClockProvider {
      override fun nowMillis(): Long {
        return Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
          set(2026, Calendar.DECEMBER, 31, 12, 0, 0)
          set(Calendar.MILLISECOND, 0)
        }.timeInMillis
      }

      override fun timeZone(): TimeZone = TimeZone.getTimeZone("UTC")
    }

    viewModel = CampusFitViewModel(
      repository = SharedPreferencesCampusFitRepository(prefs),
      clock = fixedClock,
      scheduleMidnightRefresh = false,
    )

    composeTestRule.setContent {
      CampusFitTheme {
        CampusFitApp(viewModel = viewModel)
      }
    }
  }

  @Test
  fun `end to end logging 12 walk plus 18 badminton delete walk and water undo`() {
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("today_active_minutes_value").assertTextEquals("0")
    composeTestRule.onNodeWithTag("today_water_ml_value").assertTextEquals("0")

    // Log 12 min walking
    composeTestRule.onNodeWithTag("log_activity_button").performScrollTo().performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("activity_type_walking").performClick()
    composeTestRule.onNodeWithTag("minutes_input").performTextInput("12")
    composeTestRule.onNodeWithTag("save_activity_button").performScrollTo().performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("today_active_minutes_value").assertTextEquals("12")

    // Log 18 min badminton -> reaches 30
    composeTestRule.onNodeWithTag("log_activity_button").performScrollTo().performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("activity_type_badminton").performClick()
    composeTestRule.onNodeWithTag("minutes_input").performTextInput("18")
    composeTestRule.onNodeWithTag("save_activity_button").performScrollTo().performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("today_active_minutes_value").assertTextEquals("30")
    composeTestRule.onNodeWithTag("today_goal_status").assertTextEquals("Goal reached")

    // Delete 12 min walk -> leaves 18
    composeTestRule.onNodeWithTag("delete_entry_walking_12").performScrollTo().performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("today_active_minutes_value").assertTextEquals("18")

    // Water: tap +250 mL twice -> 500 mL, then Undo -> 250 mL
    composeTestRule.onNodeWithTag("add_water_button").performScrollTo().performClick()
    composeTestRule.onNodeWithTag("add_water_button").performScrollTo().performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("today_water_ml_value").assertTextEquals("500")

    composeTestRule.onNodeWithTag("undo_water_button").performScrollTo().performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("today_water_ml_value").assertTextEquals("250")

    // Switch to Week tab -> verify weekly total reflects 18 min and 250 mL water
    composeTestRule.onNodeWithTag("nav_week").performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("weekly_total_minutes_value").assertTextEquals("18")
    composeTestRule.onNodeWithTag("selected_day_water_value").assertTextEquals("250 mL")
  }

  @Test
  fun `log activity sheet rejects invalid minutes inline`() {
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("log_activity_button").performScrollTo().performClick()
    composeTestRule.waitForIdle()

    composeTestRule.onNodeWithTag("minutes_input").performTextInput("12.5")
    composeTestRule.onNodeWithTag("save_activity_button").performScrollTo().performClick()
    composeTestRule.waitForIdle()

    composeTestRule.onNodeWithTag("minutes_input").performScrollTo()
    composeTestRule.onNodeWithTag("minutes_error_text", useUnmergedTree = true).assertIsDisplayed()
    composeTestRule.onNodeWithText(
      "Enter whole minutes only (no decimals or letters).",
      useUnmergedTree = true,
    ).assertIsDisplayed()
    composeTestRule.onNodeWithTag("save_activity_button").assertExists()
  }

  @Test
  fun `empty week shows graceful empty state`() {
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("nav_week").performClick()
    composeTestRule.waitForIdle()

    composeTestRule.onNodeWithTag("weekly_total_minutes_value").assertTextEquals("0")
    composeTestRule.onNodeWithTag("empty_week_state").performScrollTo().assertIsDisplayed()
  }
}
