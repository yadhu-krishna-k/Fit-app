package com.example.data

import androidx.annotation.StringRes
import com.example.R

object CampusFitConstants {
  const val DEFAULT_DAILY_GOAL_MINUTES = 30
  const val WATER_INCREMENT_ML = 250
  const val MIN_MINUTES = 1
  const val MAX_MINUTES = 1440
  const val WEEK_DAYS_COUNT = 7
}

enum class ActivityType(
  val storageKey: String,
  @param:StringRes val labelRes: Int,
) {
  WALKING("walking", R.string.activity_walking),
  CYCLING("cycling", R.string.activity_cycling),
  BADMINTON("badminton", R.string.activity_badminton),
  GYM("gym", R.string.activity_gym),
  OTHER("other", R.string.activity_other);

  companion object {
    fun fromStorageKey(key: String?): ActivityType =
      entries.firstOrNull { it.storageKey.equals(key, ignoreCase = true) } ?: OTHER
  }
}

data class ActivityEntry(
  val id: String,
  val dateKey: String,
  val type: ActivityType,
  val minutes: Int,
  val createdAtMillis: Long,
)

data class WaterEntry(
  val id: String,
  val dateKey: String,
  val amountMl: Int,
  val createdAtMillis: Long,
)

data class CampusFitData(
  val dailyGoalMinutes: Int = CampusFitConstants.DEFAULT_DAILY_GOAL_MINUTES,
  val activities: List<ActivityEntry> = emptyList(),
  val waterDrinks: List<WaterEntry> = emptyList(),
)

data class DaySummary(
  val dateKey: String,
  val isToday: Boolean,
  val activeMinutes: Int,
  val waterMl: Int,
  val activities: List<ActivityEntry>,
)

enum class CampusFitTab {
  TODAY,
  WEEK,
}
