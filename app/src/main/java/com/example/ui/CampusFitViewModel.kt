package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.ActivityEntry
import com.example.data.ActivityType
import com.example.data.CampusFitConstants
import com.example.data.CampusFitData
import com.example.data.CampusFitRepository
import com.example.data.CampusFitTab
import com.example.data.ClockProvider
import com.example.data.DateHelper
import com.example.data.DaySummary
import com.example.data.MinutesValidationError
import com.example.data.MinutesValidationResult
import com.example.data.MinutesValidator
import com.example.data.SystemClockProvider
import com.example.data.WaterEntry
import java.util.UUID
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class DeletedActivityRecord(
  val entry: ActivityEntry,
  val originalIndex: Int,
)

data class CampusFitUiState(
  val todayDateKey: String,
  val selectedTab: CampusFitTab = CampusFitTab.TODAY,
  val selectedWeekDateKey: String = todayDateKey,
  val dailyGoalMinutes: Int = CampusFitConstants.DEFAULT_DAILY_GOAL_MINUTES,
  val activities: List<ActivityEntry> = emptyList(),
  val waterDrinks: List<WaterEntry> = emptyList(),
  val lastDeletedActivity: DeletedActivityRecord? = null,
) {
  val todayActivities: List<ActivityEntry>
    get() = activities.filter { it.dateKey == todayDateKey }.reversed()

  val todayActiveMinutes: Int
    get() = activities
      .filter { it.dateKey == todayDateKey }
      .sumOf { it.minutes }

  val todayProgressFraction: Float
    get() = if (dailyGoalMinutes <= 0) {
      0f
    } else {
      (todayActiveMinutes.toFloat() / dailyGoalMinutes.toFloat()).coerceIn(0f, 1f)
    }

  val todayWaterDrinksCount: Int
    get() = waterDrinks.count { it.dateKey == todayDateKey }

  val todayWaterMl: Int
    get() = waterDrinks
      .filter { it.dateKey == todayDateKey }
      .sumOf { it.amountMl }

  val canUndoWaterToday: Boolean
    get() = todayWaterDrinksCount > 0

  val weekDays: List<DaySummary>
    get() {
      val keys = DateHelper.lastSevenDayKeys(todayDateKey)
      return keys.map { key ->
        val dayActivities = activities.filter { it.dateKey == key }.reversed()
        val dayWaterMl = waterDrinks.filter { it.dateKey == key }.sumOf { it.amountMl }
        DaySummary(
          dateKey = key,
          isToday = key == todayDateKey,
          activeMinutes = dayActivities.sumOf { it.minutes },
          waterMl = dayWaterMl,
          activities = dayActivities,
        )
      }
    }

  val weeklyTotalMinutes: Int
    get() = weekDays.sumOf { it.activeMinutes }

  val weeklyTotalWaterMl: Int
    get() = weekDays.sumOf { it.waterMl }

  val weeklyGoalDaysMet: Int
    get() = weekDays.count { it.activeMinutes >= dailyGoalMinutes }

  val isWeekEmpty: Boolean
    get() = weeklyTotalMinutes == 0 && weeklyTotalWaterMl == 0

  val selectedWeekDay: DaySummary
    get() = weekDays.firstOrNull { it.dateKey == selectedWeekDateKey } ?: weekDays.last()
}

class CampusFitViewModel(
  private val repository: CampusFitRepository,
  private val clock: ClockProvider = SystemClockProvider,
  scheduleMidnightRefresh: Boolean = true,
) : ViewModel() {

  private val _uiState = MutableStateFlow(loadInitialState())
  val uiState: StateFlow<CampusFitUiState> = _uiState.asStateFlow()

  private var midnightJob: Job? = null

  init {
    if (scheduleMidnightRefresh) {
      scheduleNextMidnightCheck()
    }
  }

  private fun loadInitialState(): CampusFitUiState {
    val saved = repository.load()
    val todayKey = DateHelper.dateKeyFor(clock.nowMillis(), clock.timeZone())
    return CampusFitUiState(
      todayDateKey = todayKey,
      selectedWeekDateKey = todayKey,
      dailyGoalMinutes = saved.dailyGoalMinutes,
      activities = saved.activities,
      waterDrinks = saved.waterDrinks,
    )
  }

  private fun scheduleNextMidnightCheck() {
    midnightJob?.cancel()
    midnightJob = viewModelScope.launch {
      val delayMs = DateHelper.millisUntilNextMidnight(clock.nowMillis(), clock.timeZone())
      delay(delayMs)
      refreshDate()
      scheduleNextMidnightCheck()
    }
  }

  fun refreshDate() {
    val latestToday = DateHelper.dateKeyFor(clock.nowMillis(), clock.timeZone())
    _uiState.update { current ->
      if (latestToday == current.todayDateKey) {
        current
      } else {
        val newWeekKeys = DateHelper.lastSevenDayKeys(latestToday, clock.timeZone())
        val updatedSelectedDay = if (
          current.selectedWeekDateKey == current.todayDateKey ||
          current.selectedWeekDateKey !in newWeekKeys
        ) {
          latestToday
        } else {
          current.selectedWeekDateKey
        }
        current.copy(
          todayDateKey = latestToday,
          selectedWeekDateKey = updatedSelectedDay,
          lastDeletedActivity = null,
        )
      }
    }
  }

  fun selectTab(tab: CampusFitTab) {
    _uiState.update { it.copy(selectedTab = tab) }
  }

  fun selectWeekDate(dateKey: String) {
    _uiState.update { state ->
      val validKeys = state.weekDays.map { it.dateKey }
      if (dateKey in validKeys) state.copy(selectedWeekDateKey = dateKey) else state
    }
  }

  fun logActivity(
    type: ActivityType,
    rawMinutes: String,
  ): MinutesValidationError? {
    return when (val result = MinutesValidator.validate(rawMinutes)) {
      is MinutesValidationResult.Invalid -> result.error
      is MinutesValidationResult.Valid -> {
        refreshDate()
        val now = clock.nowMillis()
        val todayKey = DateHelper.dateKeyFor(now, clock.timeZone())
        val entry = ActivityEntry(
          id = UUID.randomUUID().toString(),
          dateKey = todayKey,
          type = type,
          minutes = result.minutes,
          createdAtMillis = now,
        )
        updateAndPersist { current ->
          current.copy(
            todayDateKey = todayKey,
            activities = current.activities + entry,
            lastDeletedActivity = null,
          )
        }
        null
      }
    }
  }

  fun deleteActivity(entryId: String): ActivityEntry? {
    var removedEntry: ActivityEntry? = null
    updateAndPersist { current ->
      val index = current.activities.indexOfFirst { it.id == entryId }
      if (index < 0) return@updateAndPersist current
      val entry = current.activities[index]
      removedEntry = entry
      val updated = current.activities.toMutableList().apply { removeAt(index) }
      current.copy(
        activities = updated,
        lastDeletedActivity = DeletedActivityRecord(entry = entry, originalIndex = index),
      )
    }
    return removedEntry
  }

  fun undoDeleteActivity() {
    updateAndPersist { current ->
      val record = current.lastDeletedActivity ?: return@updateAndPersist current
      if (current.activities.any { it.id == record.entry.id }) {
        return@updateAndPersist current.copy(lastDeletedActivity = null)
      }
      val mutable = current.activities.toMutableList()
      val safeIndex = record.originalIndex.coerceIn(0, mutable.size)
      mutable.add(safeIndex, record.entry)
      current.copy(
        activities = mutable,
        lastDeletedActivity = null,
      )
    }
  }

  fun clearPendingDeletedActivity() {
    _uiState.update { it.copy(lastDeletedActivity = null) }
  }

  fun addWaterDrink() {
    refreshDate()
    val now = clock.nowMillis()
    val todayKey = DateHelper.dateKeyFor(now, clock.timeZone())
    val drink = WaterEntry(
      id = UUID.randomUUID().toString(),
      dateKey = todayKey,
      amountMl = CampusFitConstants.WATER_INCREMENT_ML,
      createdAtMillis = now,
    )
    updateAndPersist { current ->
      current.copy(
        todayDateKey = todayKey,
        waterDrinks = current.waterDrinks + drink,
      )
    }
  }

  fun undoLastWaterDrink() {
    refreshDate()
    updateAndPersist { current ->
      val lastIndex = current.waterDrinks.indexOfLast { it.dateKey == current.todayDateKey }
      if (lastIndex < 0) return@updateAndPersist current
      val updated = current.waterDrinks.toMutableList().apply { removeAt(lastIndex) }
      current.copy(waterDrinks = updated)
    }
  }

  fun updateDailyGoal(rawMinutes: String): MinutesValidationError? {
    return when (val result = MinutesValidator.validate(rawMinutes)) {
      is MinutesValidationResult.Invalid -> result.error
      is MinutesValidationResult.Valid -> {
        updateAndPersist { current ->
          current.copy(dailyGoalMinutes = result.minutes)
        }
        null
      }
    }
  }

  fun clearAllData() {
    val todayKey = DateHelper.dateKeyFor(clock.nowMillis(), clock.timeZone())
    repository.clear()
    _uiState.update { current ->
      current.copy(
        todayDateKey = todayKey,
        selectedWeekDateKey = todayKey,
        dailyGoalMinutes = CampusFitConstants.DEFAULT_DAILY_GOAL_MINUTES,
        activities = emptyList(),
        waterDrinks = emptyList(),
        lastDeletedActivity = null,
      )
    }
  }

  private fun updateAndPersist(transform: (CampusFitUiState) -> CampusFitUiState) {
    val nextState = transform(_uiState.value)
    _uiState.value = nextState
    repository.save(
      CampusFitData(
        dailyGoalMinutes = nextState.dailyGoalMinutes,
        activities = nextState.activities,
        waterDrinks = nextState.waterDrinks,
      ),
    )
  }

  class Factory(
    private val repository: CampusFitRepository,
    private val clock: ClockProvider = SystemClockProvider,
  ) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
      require(modelClass.isAssignableFrom(CampusFitViewModel::class.java)) {
        "Unknown ViewModel class: ${modelClass.name}"
      }
      return CampusFitViewModel(repository = repository, clock = clock) as T
    }
  }
}
