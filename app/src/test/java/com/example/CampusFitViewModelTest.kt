package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.data.ActivityType
import com.example.data.ClockProvider
import com.example.data.DateHelper
import com.example.data.MinutesValidationError
import com.example.data.MinutesValidationResult
import com.example.data.MinutesValidator
import com.example.data.SharedPreferencesCampusFitRepository
import com.example.ui.CampusFitViewModel
import java.util.Calendar
import java.util.TimeZone
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

private class MutableClock(
  var currentMillis: Long,
  private val tz: TimeZone = TimeZone.getTimeZone("UTC"),
) : ClockProvider {
  override fun nowMillis(): Long = currentMillis
  override fun timeZone(): TimeZone = tz
}

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class CampusFitViewModelTest {

  private lateinit var context: Context
  private lateinit var repository: SharedPreferencesCampusFitRepository
  private lateinit var clock: MutableClock
  private lateinit var viewModel: CampusFitViewModel

  @Before
  fun setUp() {
    context = ApplicationProvider.getApplicationContext()
    val prefs = context.getSharedPreferences(
      SharedPreferencesCampusFitRepository.PREFS_NAME,
      Context.MODE_PRIVATE,
    )
    prefs.edit().clear().commit()
    repository = SharedPreferencesCampusFitRepository(prefs)

    val cal = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
      set(2026, Calendar.DECEMBER, 31, 10, 0, 0)
      set(Calendar.MILLISECOND, 0)
    }
    clock = MutableClock(cal.timeInMillis)
    viewModel = CampusFitViewModel(
      repository = repository,
      clock = clock,
      scheduleMidnightRefresh = false,
    )
  }

  @Test
  fun `starts empty with 30 minute goal`() {
    val state = viewModel.uiState.value
    assertEquals(30, state.dailyGoalMinutes)
    assertEquals(0, state.todayActiveMinutes)
    assertEquals(0, state.todayWaterMl)
    assertTrue(state.todayActivities.isEmpty())
    assertTrue(state.isWeekEmpty)
    assertEquals(7, state.weekDays.size)
    assertTrue(state.weekDays.all { it.activeMinutes == 0 })
  }

  @Test
  fun `walking 12 plus badminton 18 reaches 30 and deleting walk leaves 18`() {
    assertNull(viewModel.logActivity(ActivityType.WALKING, "12"))
    assertNull(viewModel.logActivity(ActivityType.BADMINTON, "18"))

    val afterBoth = viewModel.uiState.value
    assertEquals(30, afterBoth.todayActiveMinutes)
    assertEquals(1.0f, afterBoth.todayProgressFraction, 0.0001f)
    assertEquals(2, afterBoth.todayActivities.size)

    val walkEntry = afterBoth.todayActivities.first { it.type == ActivityType.WALKING }
    assertNotNull(viewModel.deleteActivity(walkEntry.id))

    val afterDelete = viewModel.uiState.value
    assertEquals(18, afterDelete.todayActiveMinutes)
    assertEquals(0.6f, afterDelete.todayProgressFraction, 0.0001f)
    assertEquals(1, afterDelete.todayActivities.size)
    assertEquals(ActivityType.BADMINTON, afterDelete.todayActivities.first().type)

    // Undo restores the deleted walk back to 30 minutes
    viewModel.undoDeleteActivity()
    val afterUndo = viewModel.uiState.value
    assertEquals(30, afterUndo.todayActiveMinutes)
    assertEquals(2, afterUndo.todayActivities.size)
  }

  @Test
  fun `ring progress caps at 100 percent while actual minutes exceed goal`() {
    assertNull(viewModel.logActivity(ActivityType.GYM, "45"))
    val state = viewModel.uiState.value
    assertEquals(45, state.todayActiveMinutes)
    assertEquals(1.0f, state.todayProgressFraction, 0.0001f)
  }

  @Test
  fun `two water taps then undo leaves 250 mL`() {
    viewModel.addWaterDrink()
    viewModel.addWaterDrink()
    assertEquals(500, viewModel.uiState.value.todayWaterMl)
    assertEquals(2, viewModel.uiState.value.todayWaterDrinksCount)
    assertTrue(viewModel.uiState.value.canUndoWaterToday)

    viewModel.undoLastWaterDrink()
    assertEquals(250, viewModel.uiState.value.todayWaterMl)
    assertEquals(1, viewModel.uiState.value.todayWaterDrinksCount)

    viewModel.undoLastWaterDrink()
    assertEquals(0, viewModel.uiState.value.todayWaterMl)
    assertFalse(viewModel.uiState.value.canUndoWaterToday)
  }

  @Test
  fun `validator rejects invalid minute values and accepts 1 to 1440`() {
    assertEquals(
      MinutesValidationResult.Invalid(MinutesValidationError.EMPTY),
      MinutesValidator.validate("   "),
    )
    assertEquals(
      MinutesValidationResult.Invalid(MinutesValidationError.NOT_WHOLE_NUMBER),
      MinutesValidator.validate("12.5"),
    )
    assertEquals(
      MinutesValidationResult.Invalid(MinutesValidationError.NOT_WHOLE_NUMBER),
      MinutesValidator.validate("-5"),
    )
    assertEquals(
      MinutesValidationResult.Invalid(MinutesValidationError.NOT_WHOLE_NUMBER),
      MinutesValidator.validate("20m"),
    )
    assertEquals(
      MinutesValidationResult.Invalid(MinutesValidationError.OUT_OF_RANGE),
      MinutesValidator.validate("0"),
    )
    assertEquals(
      MinutesValidationResult.Invalid(MinutesValidationError.OUT_OF_RANGE),
      MinutesValidator.validate("1441"),
    )
    assertEquals(MinutesValidationResult.Valid(1), MinutesValidator.validate("1"))
    assertEquals(MinutesValidationResult.Valid(1440), MinutesValidator.validate("1440"))
  }

  @Test
  fun `data persists across viewmodel relaunch via SharedPreferences JSON`() {
    assertNull(viewModel.updateDailyGoal("45"))
    assertNull(viewModel.logActivity(ActivityType.CYCLING, "20"))
    viewModel.addWaterDrink()

    val relaunched = CampusFitViewModel(
      repository = repository,
      clock = clock,
      scheduleMidnightRefresh = false,
    )
    val state = relaunched.uiState.value
    assertEquals(45, state.dailyGoalMinutes)
    assertEquals(20, state.todayActiveMinutes)
    assertEquals(250, state.todayWaterMl)
    assertEquals(ActivityType.CYCLING, state.todayActivities.first().type)
  }

  @Test
  fun `corrupted JSON safely resets to empty state`() {
    val prefs = context.getSharedPreferences(
      SharedPreferencesCampusFitRepository.PREFS_NAME,
      Context.MODE_PRIVATE,
    )
    prefs.edit()
      .putString(SharedPreferencesCampusFitRepository.KEY_STATE_JSON, "{not valid json")
      .commit()

    val recovered = CampusFitViewModel(
      repository = SharedPreferencesCampusFitRepository(prefs),
      clock = clock,
      scheduleMidnightRefresh = false,
    )
    assertEquals(30, recovered.uiState.value.dailyGoalMinutes)
    assertEquals(0, recovered.uiState.value.todayActiveMinutes)
    assertEquals(0, recovered.uiState.value.todayWaterMl)
  }

  @Test
  fun `date rollover moves yesterday entries into week history`() {
    val dayOneKey = DateHelper.dateKeyFor(clock.nowMillis(), clock.timeZone())
    assertNull(viewModel.logActivity(ActivityType.WALKING, "15"))
    viewModel.addWaterDrink()

    // Advance past midnight into next day
    clock.currentMillis += 24L * 60L * 60L * 1000L
    viewModel.refreshDate()

    val state = viewModel.uiState.value
    val dayTwoKey = DateHelper.dateKeyFor(clock.nowMillis(), clock.timeZone())
    assertEquals(dayTwoKey, state.todayDateKey)
    assertEquals(0, state.todayActiveMinutes)
    assertEquals(0, state.todayWaterMl)
    assertEquals(15, state.weeklyTotalMinutes)
    assertEquals(250, state.weeklyTotalWaterMl)

    val yesterdaySummary = state.weekDays.first { it.dateKey == dayOneKey }
    assertEquals(15, yesterdaySummary.activeMinutes)
    assertEquals(250, yesterdaySummary.waterMl)
  }

  @Test
  fun `clear all resets entries and goal to defaults`() {
    assertNull(viewModel.updateDailyGoal("60"))
    assertNull(viewModel.logActivity(ActivityType.OTHER, "25"))
    viewModel.addWaterDrink()

    viewModel.clearAllData()

    val state = viewModel.uiState.value
    assertEquals(30, state.dailyGoalMinutes)
    assertEquals(0, state.todayActiveMinutes)
    assertEquals(0, state.todayWaterMl)
    assertTrue(state.activities.isEmpty())
    assertTrue(state.waterDrinks.isEmpty())
  }
}
