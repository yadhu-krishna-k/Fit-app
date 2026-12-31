package com.example.ui.components

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.theme.CampusFitColors

@Composable
fun ProgressRingCard(
  activeMinutes: Int,
  goalMinutes: Int,
  progressFraction: Float,
  onEditGoal: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val extraColors = CampusFitColors.current
  val cappedFraction = progressFraction.coerceIn(0f, 1f)
  val animatedSweep by animateFloatAsState(
    targetValue = cappedFraction * 360f,
    animationSpec = spring(
      dampingRatio = Spring.DampingRatioNoBouncy,
      stiffness = Spring.StiffnessMediumLow,
    ),
    label = "progress_ring_sweep",
  )

  val ringDescription = stringResource(R.string.cd_progress_ring, activeMinutes, goalMinutes)
  val remaining = goalMinutes - activeMinutes
  val goalReached = activeMinutes >= goalMinutes
  val statusText = when {
    remaining > 0 -> stringResource(R.string.goal_remaining, remaining)
    remaining == 0 -> stringResource(R.string.goal_reached_exact)
    else -> stringResource(R.string.goal_reached_over, -remaining)
  }

  Surface(
    modifier = modifier.fillMaxWidth(),
    shape = MaterialTheme.shapes.large,
    color = extraColors.cardSurface,
    border = BorderStroke(1.dp, extraColors.border),
    tonalElevation = 0.dp,
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 20.dp, vertical = 20.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text = stringResource(R.string.active_minutes_label),
          style = MaterialTheme.typography.titleMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        TextButton(
          onClick = onEditGoal,
          contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
          modifier = Modifier
            .heightIn(min = 48.dp)
            .testTag("edit_goal_button"),
        ) {
          Icon(
            imageVector = Icons.Outlined.Edit,
            contentDescription = stringResource(R.string.cd_edit_goal),
            modifier = Modifier.size(18.dp),
            tint = MaterialTheme.colorScheme.onSurface,
          )
          Spacer(modifier = Modifier.width(6.dp))
          Text(
            text = stringResource(R.string.daily_goal_format, goalMinutes),
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurface,
          )
        }
      }

      Spacer(modifier = Modifier.height(12.dp))

      val trackColor = extraColors.ringTrack
      val arcColor = extraColors.lime
      val outlineColor = MaterialTheme.colorScheme.primary

      Box(
        modifier = Modifier
          .size(204.dp)
          .semantics { contentDescription = ringDescription },
        contentAlignment = Alignment.Center,
      ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
          val strokePx = 20.dp.toPx()
          val inset = strokePx / 2f
          val arcSize = Size(size.width - strokePx, size.height - strokePx)
          val topLeft = Offset(inset, inset)

          drawArc(
            color = trackColor,
            startAngle = -90f,
            sweepAngle = 360f,
            useCenter = false,
            topLeft = topLeft,
            size = arcSize,
            style = Stroke(width = strokePx, cap = StrokeCap.Round),
          )

          if (animatedSweep > 0.5f) {
            drawArc(
              color = arcColor,
              startAngle = -90f,
              sweepAngle = animatedSweep.coerceIn(0f, 360f),
              useCenter = false,
              topLeft = topLeft,
              size = arcSize,
              style = Stroke(width = strokePx, cap = StrokeCap.Round),
            )
          }

          if (goalReached) {
            val dotRadius = 3.dp.toPx()
            drawCircle(
              color = outlineColor,
              radius = dotRadius,
              center = Offset(size.width / 2f, inset),
            )
          }
        }

        Column(
          horizontalAlignment = Alignment.CenterHorizontally,
          verticalArrangement = Arrangement.Center,
          modifier = Modifier.padding(horizontal = 24.dp),
        ) {
          Text(
            text = activeMinutes.toString(),
            style = MaterialTheme.typography.displayLarge,
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.Center,
            modifier = Modifier.testTag("today_active_minutes_value"),
          )
          Text(
            text = "min",
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }

      Spacer(modifier = Modifier.height(16.dp))

      Row(
        modifier = Modifier
          .background(
            color = if (goalReached) extraColors.limeSoft else MaterialTheme.colorScheme.surfaceVariant,
            shape = RoundedCornerShape(50),
          )
          .padding(horizontal = 14.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center,
      ) {
        if (goalReached) {
          Icon(
            imageVector = Icons.Rounded.CheckCircle,
            contentDescription = null,
            modifier = Modifier.size(16.dp),
            tint = MaterialTheme.colorScheme.onSurface,
          )
          Spacer(modifier = Modifier.width(6.dp))
        }
        Text(
          text = statusText,
          style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
          color = MaterialTheme.colorScheme.onSurface,
          modifier = Modifier.testTag("today_goal_status"),
        )
      }
    }
  }
}
