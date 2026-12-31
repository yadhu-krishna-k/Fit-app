package com.example.data

import android.content.Context
import android.content.SharedPreferences
import org.json.JSONArray
import org.json.JSONException
import org.json.JSONObject

interface CampusFitRepository {
  fun load(): CampusFitData
  fun save(data: CampusFitData)
  fun clear()
}

class SharedPreferencesCampusFitRepository(
  private val prefs: SharedPreferences,
) : CampusFitRepository {

  constructor(context: Context) : this(
    context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE),
  )

  override fun load(): CampusFitData {
    val raw = prefs.getString(KEY_STATE_JSON, null) ?: return CampusFitData()
    return CampusFitJsonCodec.decode(raw)
  }

  override fun save(data: CampusFitData) {
    val encoded = CampusFitJsonCodec.encode(data)
    prefs.edit().putString(KEY_STATE_JSON, encoded).apply()
  }

  override fun clear() {
    prefs.edit().remove(KEY_STATE_JSON).apply()
  }

  companion object {
    const val PREFS_NAME = "campusfit_prefs"
    const val KEY_STATE_JSON = "campusfit_state_v1"
  }
}

object CampusFitJsonCodec {
  private const val KEY_VERSION = "version"
  private const val CURRENT_VERSION = 1
  private const val KEY_GOAL = "dailyGoalMinutes"
  private const val KEY_ACTIVITIES = "activities"
  private const val KEY_WATER_DRINKS = "waterDrinks"

  private const val KEY_ID = "id"
  private const val KEY_DATE = "date"
  private const val KEY_TYPE = "type"
  private const val KEY_MINUTES = "minutes"
  private const val KEY_AMOUNT_ML = "amountMl"
  private const val KEY_CREATED_AT = "createdAtMillis"

  fun encode(data: CampusFitData): String {
    val root = JSONObject()
    root.put(KEY_VERSION, CURRENT_VERSION)
    root.put(
      KEY_GOAL,
      data.dailyGoalMinutes.coerceIn(
        CampusFitConstants.MIN_MINUTES,
        CampusFitConstants.MAX_MINUTES,
      ),
    )

    val activitiesJson = JSONArray()
    data.activities.forEach { entry ->
      val obj = JSONObject()
        .put(KEY_ID, entry.id)
        .put(KEY_DATE, entry.dateKey)
        .put(KEY_TYPE, entry.type.storageKey)
        .put(KEY_MINUTES, entry.minutes)
        .put(KEY_CREATED_AT, entry.createdAtMillis)
      activitiesJson.put(obj)
    }
    root.put(KEY_ACTIVITIES, activitiesJson)

    val waterJson = JSONArray()
    data.waterDrinks.forEach { drink ->
      val obj = JSONObject()
        .put(KEY_ID, drink.id)
        .put(KEY_DATE, drink.dateKey)
        .put(KEY_AMOUNT_ML, drink.amountMl)
        .put(KEY_CREATED_AT, drink.createdAtMillis)
      waterJson.put(obj)
    }
    root.put(KEY_WATER_DRINKS, waterJson)

    return root.toString()
  }

  fun decode(rawJson: String): CampusFitData {
    return try {
      val root = JSONObject(rawJson)
      val rawGoal = root.optInt(KEY_GOAL, CampusFitConstants.DEFAULT_DAILY_GOAL_MINUTES)
      val goal = if (rawGoal in CampusFitConstants.MIN_MINUTES..CampusFitConstants.MAX_MINUTES) {
        rawGoal
      } else {
        CampusFitConstants.DEFAULT_DAILY_GOAL_MINUTES
      }

      val activities = mutableListOf<ActivityEntry>()
      val activitiesArray = root.optJSONArray(KEY_ACTIVITIES) ?: JSONArray()
      for (i in 0 until activitiesArray.length()) {
        val item = activitiesArray.optJSONObject(i) ?: continue
        val id = item.optString(KEY_ID)
        val date = item.optString(KEY_DATE)
        val minutes = item.optInt(KEY_MINUTES, 0)
        if (id.isBlank() || date.isBlank() || minutes !in CampusFitConstants.MIN_MINUTES..CampusFitConstants.MAX_MINUTES) {
          continue
        }
        activities += ActivityEntry(
          id = id,
          dateKey = date,
          type = ActivityType.fromStorageKey(item.optString(KEY_TYPE)),
          minutes = minutes,
          createdAtMillis = item.optLong(KEY_CREATED_AT, 0L),
        )
      }

      val waterDrinks = mutableListOf<WaterEntry>()
      val waterArray = root.optJSONArray(KEY_WATER_DRINKS) ?: JSONArray()
      for (i in 0 until waterArray.length()) {
        val item = waterArray.optJSONObject(i) ?: continue
        val id = item.optString(KEY_ID)
        val date = item.optString(KEY_DATE)
        val amountMl = item.optInt(KEY_AMOUNT_ML, 0)
        if (id.isBlank() || date.isBlank() || amountMl <= 0) {
          continue
        }
        waterDrinks += WaterEntry(
          id = id,
          dateKey = date,
          amountMl = amountMl,
          createdAtMillis = item.optLong(KEY_CREATED_AT, 0L),
        )
      }

      CampusFitData(
        dailyGoalMinutes = goal,
        activities = activities,
        waterDrinks = waterDrinks,
      )
    } catch (_: JSONException) {
      CampusFitData()
    }
  }
}
