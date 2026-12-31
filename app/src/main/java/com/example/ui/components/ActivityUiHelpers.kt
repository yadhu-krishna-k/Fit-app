package com.example.ui.components

import androidx.annotation.StringRes
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.DirectionsBike
import androidx.compose.material.icons.automirrored.rounded.DirectionsWalk
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.FitnessCenter
import androidx.compose.material.icons.rounded.SportsTennis
import androidx.compose.ui.graphics.vector.ImageVector
import com.example.R
import com.example.data.ActivityType
import com.example.data.MinutesValidationError

fun ActivityType.icon(): ImageVector = when (this) {
  ActivityType.WALKING -> Icons.AutoMirrored.Rounded.DirectionsWalk
  ActivityType.CYCLING -> Icons.AutoMirrored.Rounded.DirectionsBike
  ActivityType.BADMINTON -> Icons.Rounded.SportsTennis
  ActivityType.GYM -> Icons.Rounded.FitnessCenter
  ActivityType.OTHER -> Icons.Rounded.Bolt
}

@StringRes
fun MinutesValidationError.toActivityErrorRes(): Int = when (this) {
  MinutesValidationError.EMPTY -> R.string.error_minutes_empty
  MinutesValidationError.NOT_WHOLE_NUMBER -> R.string.error_minutes_whole
  MinutesValidationError.OUT_OF_RANGE -> R.string.error_minutes_range
}

@StringRes
fun MinutesValidationError.toGoalErrorRes(): Int = when (this) {
  MinutesValidationError.EMPTY -> R.string.error_goal_empty
  MinutesValidationError.NOT_WHOLE_NUMBER -> R.string.error_goal_whole
  MinutesValidationError.OUT_OF_RANGE -> R.string.error_goal_range
}
