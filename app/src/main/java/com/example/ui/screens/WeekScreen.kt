package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CalendarToday
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.DateHelper
import com.example.data.DaySummary
import com.example.ui.CampusFitUiState
import com.example.ui.components.ActivityEntryRow
import com.example.ui.theme.CampusFitColors
import kotlin.math.max

@Composable
fun WeekScreen(
  state: CampusFitUiState,
  onSelectDay: (String) -> Unit,
  modifier: Modifier = Modifier,
) {
  val extraColors = CampusFitColors.current
  val weekDays = state.weekDays
  val selectedDay = state.selectedWeekDay
  val rangeLabel = if (weekDays.isNotEmpty()) {
    DateHelper.formatDateRange(weekDays.first().dateKey, weekDays.last().dateKey)
  } else {
    ""
  }

  Box(
    modifier = modifier.fillMaxSize(),
    contentAlignment = Alignment.TopCenter,
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .widthIn(max = 600.dp)
        .verticalScroll(rememberScrollState())
        .padding(horizontal = 20.dp, vertical = 12.dp),
      verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
      Column(modifier = Modifier.fillMaxWidth()) {
        Text(
          text = stringResource(R.string.week_title),
          style = MaterialTheme.typography.headlineMedium,
          color = MaterialTheme.colorScheme.onBackground,
        )
        if (rangeLabel.isNotBlank()) {
          Spacer(modifier = Modifier.height(2.dp))
          Text(
            text = rangeLabel,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }

      // Weekly Summary Card
      Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        color = extraColors.cardSurface,
        border = BorderStroke(1.dp, extraColors.border),
        tonalElevation = 0.dp,
      ) {
        Column(
          modifier = Modifier
            .fillMaxWidth()
            .padding(20.dp),
        ) {
          Text(
            text = stringResource(R.string.weekly_total_label),
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
          Spacer(modifier = Modifier.height(4.dp))
          Row(verticalAlignment = Alignment.Bottom) {
            Text(
              text = state.weeklyTotalMinutes.toString(),
              style = MaterialTheme.typography.displayLarge,
              color = MaterialTheme.colorScheme.onSurface,
              modifier = Modifier.testTag("weekly_total_minutes_value"),
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
              text = "min",
              style = MaterialTheme.typography.headlineSmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
              modifier = Modifier.padding(bottom = 8.dp),
            )
          }

          Spacer(modifier = Modifier.height(12.dp))

          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            Surface(
              color = MaterialTheme.colorScheme.surfaceVariant,
              shape = RoundedCornerShape(50),
            ) {
              Text(
                text = stringResource(R.string.week_goal_days_format, state.weeklyGoalDaysMet),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
              )
            }
            Surface(
              color = extraColors.waterSoft,
              shape = RoundedCornerShape(50),
            ) {
              Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Icon(
                  imageVector = Icons.Rounded.WaterDrop,
                  contentDescription = null,
                  modifier = Modifier.size(14.dp),
                  tint = extraColors.water,
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                  text = stringResource(R.string.weekly_water_format, state.weeklyTotalWaterMl),
                  style = MaterialTheme.typography.labelMedium,
                  color = MaterialTheme.colorScheme.onSurface,
                )
              }
            }
          }
        }
      }

      // 7-day Bar Chart Card
      WeekBarChartCard(
        weekDays = weekDays,
        selectedDateKey = selectedDay.dateKey,
        dailyGoalMinutes = state.dailyGoalMinutes,
        onSelectDay = onSelectDay,
      )

      if (state.isWeekEmpty) {
        EmptyWeekCard()
      }

      // Selected Day Breakdown Card
      SelectedDayDetailCard(
        day = selectedDay,
      )

      Spacer(modifier = Modifier.height(16.dp))
    }
  }
}

@Composable
private fun WeekBarChartCard(
  weekDays: List<DaySummary>,
  selectedDateKey: String,
  dailyGoalMinutes: Int,
  onSelectDay: (String) -> Unit,
) {
  val extraColors = CampusFitColors.current
  val maxMinutes = max(
    dailyGoalMinutes,
    weekDays.maxOfOrNull { it.activeMinutes } ?: 0,
  ).coerceAtLeast(1)

  val maxBarHeight = 148.dp

  Surface(
    modifier = Modifier.fillMaxWidth(),
    shape = MaterialTheme.shapes.large,
    color = extraColors.cardSurface,
    border = BorderStroke(1.dp, extraColors.border),
    tonalElevation = 0.dp,
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 12.dp, vertical = 18.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text = stringResource(R.string.active_minutes_label),
          style = MaterialTheme.typography.titleSmall,
          color = MaterialTheme.colorScheme.onSurface,
          modifier = Modifier.padding(start = 6.dp),
        )
        Text(
          text = stringResource(R.string.week_goal_line_label, dailyGoalMinutes),
          style = MaterialTheme.typography.labelMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          modifier = Modifier.padding(end = 6.dp),
        )
      }

      Spacer(modifier = Modifier.height(16.dp))

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalAlignment = Alignment.Bottom,
      ) {
        weekDays.forEach { day ->
          val isSelected = day.dateKey == selectedDateKey
          val metGoal = day.activeMinutes >= dailyGoalMinutes
          val shortDay = DateHelper.formatShortDayName(day.dateKey)
          val dayNumber = DateHelper.formatDayNumber(day.dateKey)
          val fullLabel = DateHelper.formatFullDate(day.dateKey)
          val cd = stringResource(
            R.string.cd_week_bar,
            fullLabel,
            day.activeMinutes,
            day.waterMl,
          )
          val barFraction = (day.activeMinutes.toFloat() / maxMinutes.toFloat()).coerceIn(0f, 1f)
          val barHeight = if (day.activeMinutes == 0) {
            6.dp
          } else {
            (maxBarHeight * barFraction).coerceAtLeast(16.dp)
          }

          val barColor = when {
            day.activeMinutes == 0 -> extraColors.ringTrack
            metGoal -> extraColors.lime
            else -> MaterialTheme.colorScheme.primary
          }

          Column(
            modifier = Modifier
              .weight(1f)
              .clip(MaterialTheme.shapes.small)
              .background(
                if (isSelected) MaterialTheme.colorScheme.surfaceVariant else extraColors.cardSurface,
              )
              .clickable(role = Role.Button) { onSelectDay(day.dateKey) }
              .padding(vertical = 8.dp, horizontal = 2.dp)
              .heightIn(min = 48.dp)
              .semantics {
                contentDescription = cd
                selected = isSelected
              }
              .testTag("week_bar_${day.dateKey}"),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Bottom,
          ) {
            Box(
              modifier = Modifier
                .height(maxBarHeight + 22.dp)
                .fillMaxWidth(),
              contentAlignment = Alignment.BottomCenter,
            ) {
              Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                  text = day.activeMinutes.toString(),
                  style = MaterialTheme.typography.labelMedium.copy(
                    fontWeight = if (isSelected || day.activeMinutes > 0) FontWeight.Bold else FontWeight.Medium,
                  ),
                  color = if (day.activeMinutes == 0) {
                    MaterialTheme.colorScheme.onSurfaceVariant
                  } else {
                    MaterialTheme.colorScheme.onSurface
                  },
                  maxLines = 1,
                )
                Spacer(modifier = Modifier.height(6.dp))
                Box(
                  modifier = Modifier
                    .width(24.dp)
                    .height(barHeight)
                    .clip(RoundedCornerShape(topStart = 8.dp, topEnd = 8.dp, bottomStart = 4.dp, bottomEnd = 4.dp))
                    .background(barColor),
                )
              }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
              text = shortDay,
              style = MaterialTheme.typography.labelSmall.copy(
                fontWeight = if (day.isToday || isSelected) FontWeight.Bold else FontWeight.Medium,
              ),
              color = if (isSelected || day.isToday) {
                MaterialTheme.colorScheme.onSurface
              } else {
                MaterialTheme.colorScheme.onSurfaceVariant
              },
              maxLines = 1,
            )
            Spacer(modifier = Modifier.height(2.dp))
            Box(
              modifier = Modifier
                .size(26.dp)
                .clip(CircleShape)
                .background(
                  when {
                    isSelected -> MaterialTheme.colorScheme.primary
                    day.isToday -> extraColors.limeSoft
                    else -> extraColors.cardSurface
                  },
                ),
              contentAlignment = Alignment.Center,
            ) {
              Text(
                text = dayNumber,
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                color = if (isSelected) {
                  MaterialTheme.colorScheme.onPrimary
                } else {
                  MaterialTheme.colorScheme.onSurface
                },
                maxLines = 1,
              )
            }
          }
        }
      }
    }
  }
}

@Composable
private fun EmptyWeekCard() {
  val extraColors = CampusFitColors.current

  Surface(
    modifier = Modifier
      .fillMaxWidth()
      .testTag("empty_week_state"),
    shape = MaterialTheme.shapes.large,
    color = MaterialTheme.colorScheme.surfaceVariant,
    border = BorderStroke(1.dp, extraColors.border),
    tonalElevation = 0.dp,
  ) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(18.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Box(
        modifier = Modifier
          .size(44.dp)
          .background(extraColors.cardSurface, CircleShape),
        contentAlignment = Alignment.Center,
      ) {
        Icon(
          imageVector = Icons.Rounded.CalendarToday,
          contentDescription = null,
          modifier = Modifier.size(20.dp),
          tint = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }
      Spacer(modifier = Modifier.width(14.dp))
      Column(modifier = Modifier.weight(1f)) {
        Text(
          text = stringResource(R.string.week_empty_title),
          style = MaterialTheme.typography.titleMedium,
          color = MaterialTheme.colorScheme.onSurface,
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
          text = stringResource(R.string.week_empty_subtitle),
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }
    }
  }
}

@Composable
private fun SelectedDayDetailCard(
  day: DaySummary,
) {
  val extraColors = CampusFitColors.current
  val mediumDate = DateHelper.formatMediumDate(day.dateKey)

  Surface(
    modifier = Modifier
      .fillMaxWidth()
      .testTag("selected_day_detail_card"),
    shape = MaterialTheme.shapes.large,
    color = extraColors.cardSurface,
    border = BorderStroke(1.dp, extraColors.border),
    tonalElevation = 0.dp,
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .padding(20.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
          Text(
            text = mediumDate,
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.testTag("selected_day_date_text"),
          )
          if (day.isToday) {
            Spacer(modifier = Modifier.width(8.dp))
            Surface(
              color = extraColors.limeSoft,
              shape = RoundedCornerShape(50),
            ) {
              Text(
                text = stringResource(R.string.week_today_badge),
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
              )
            }
          }
        }
      }

      Spacer(modifier = Modifier.height(14.dp))

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        Surface(
          modifier = Modifier.weight(1f),
          shape = MaterialTheme.shapes.medium,
          color = MaterialTheme.colorScheme.surfaceVariant,
        ) {
          Column(modifier = Modifier.padding(14.dp)) {
            Text(
              text = stringResource(R.string.week_day_active_label),
              style = MaterialTheme.typography.labelMedium,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
              text = stringResource(R.string.entry_minutes_format, day.activeMinutes),
              style = MaterialTheme.typography.headlineSmall,
              color = MaterialTheme.colorScheme.onSurface,
              modifier = Modifier.testTag("selected_day_active_value"),
            )
          }
        }

        Surface(
          modifier = Modifier.weight(1f),
          shape = MaterialTheme.shapes.medium,
          color = extraColors.waterSoft,
        ) {
          Column(modifier = Modifier.padding(14.dp)) {
            Text(
              text = stringResource(R.string.week_day_water_label),
              style = MaterialTheme.typography.labelMedium,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
              text = "${day.waterMl} ${stringResource(R.string.water_unit_ml)}",
              style = MaterialTheme.typography.headlineSmall,
              color = MaterialTheme.colorScheme.onSurface,
              modifier = Modifier.testTag("selected_day_water_value"),
            )
          }
        }
      }

      Spacer(modifier = Modifier.height(16.dp))
      HorizontalDivider(color = extraColors.border)
      Spacer(modifier = Modifier.height(14.dp))

      if (day.activities.isEmpty()) {
        Text(
          text = stringResource(R.string.week_day_empty_entries),
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          textAlign = TextAlign.Start,
          modifier = Modifier
            .fillMaxWidth()
            .testTag("selected_day_empty_text"),
        )
      } else {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
          day.activities.forEach { entry ->
            ActivityEntryRow(entry = entry, onDelete = null)
          }
        }
      }
    }
  }
}
