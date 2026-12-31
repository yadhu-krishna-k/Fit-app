package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.ActivityEntry
import com.example.ui.theme.CampusFitColors

@Composable
fun ActivityEntryRow(
  entry: ActivityEntry,
  onDelete: (() -> Unit)? = null,
  modifier: Modifier = Modifier,
) {
  val extraColors = CampusFitColors.current
  val typeLabel = stringResource(entry.type.labelRes)
  val deleteCd = stringResource(R.string.cd_delete_entry, typeLabel, entry.minutes)

  Surface(
    modifier = modifier
      .fillMaxWidth()
      .testTag("activity_entry_${entry.type.storageKey}_${entry.minutes}"),
    shape = MaterialTheme.shapes.medium,
    color = extraColors.cardSurface,
    border = BorderStroke(1.dp, extraColors.border),
    tonalElevation = 0.dp,
  ) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(
          start = 14.dp,
          top = 10.dp,
          bottom = 10.dp,
          end = if (onDelete != null) 4.dp else 16.dp,
        ),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Box(
        modifier = Modifier
          .size(40.dp)
          .background(MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(12.dp)),
        contentAlignment = Alignment.Center,
      ) {
        Icon(
          imageVector = entry.type.icon(),
          contentDescription = null,
          modifier = Modifier.size(20.dp),
          tint = MaterialTheme.colorScheme.onSurface,
        )
      }

      Spacer(modifier = Modifier.width(12.dp))

      Text(
        text = typeLabel,
        style = MaterialTheme.typography.titleMedium,
        color = MaterialTheme.colorScheme.onSurface,
        modifier = Modifier.weight(1f),
      )

      Text(
        text = stringResource(R.string.entry_minutes_format, entry.minutes),
        style = MaterialTheme.typography.titleMedium,
        color = MaterialTheme.colorScheme.onSurface,
      )

      if (onDelete != null) {
        Spacer(modifier = Modifier.width(4.dp))
        IconButton(
          onClick = onDelete,
          modifier = Modifier.testTag("delete_entry_${entry.type.storageKey}_${entry.minutes}"),
        ) {
          Icon(
            imageVector = Icons.Outlined.DeleteOutline,
            contentDescription = deleteCd,
            modifier = Modifier.size(22.dp),
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }
    }
  }
}
