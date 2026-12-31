package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.ActivityType
import com.example.data.MinutesValidationError
import com.example.ui.theme.CampusFitColors

private val QuickPickMinutes = listOf(10, 15, 20, 30, 45)

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun LogActivitySheet(
  onDismiss: () -> Unit,
  onSave: (ActivityType, String) -> MinutesValidationError?,
) {
  val extraColors = CampusFitColors.current
  val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

  var selectedType by rememberSaveable { mutableStateOf(ActivityType.WALKING) }
  var minutesText by rememberSaveable { mutableStateOf("") }
  var error by remember { mutableStateOf<MinutesValidationError?>(null) }
  var submittedOnce by remember { mutableStateOf(false) }

  fun attemptSave() {
    if (submittedOnce) return
    val validationError = onSave(selectedType, minutesText)
    if (validationError == null) {
      submittedOnce = true
      onDismiss()
    } else {
      error = validationError
    }
  }

  ModalBottomSheet(
    onDismissRequest = onDismiss,
    sheetState = sheetState,
    containerColor = extraColors.cardSurface,
    tonalElevation = 0.dp,
    modifier = Modifier.testTag("log_activity_sheet"),
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .verticalScroll(rememberScrollState())
        .padding(horizontal = 20.dp)
        .navigationBarsPadding()
        .padding(bottom = 24.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Text(
          text = stringResource(R.string.sheet_log_activity_title),
          style = MaterialTheme.typography.headlineSmall,
          color = MaterialTheme.colorScheme.onSurface,
        )
        IconButton(onClick = onDismiss) {
          Icon(
            imageVector = Icons.Rounded.Close,
            contentDescription = stringResource(R.string.cancel),
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }

      Spacer(modifier = Modifier.height(16.dp))

      Text(
        text = stringResource(R.string.sheet_activity_type_label),
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )

      Spacer(modifier = Modifier.height(10.dp))

      FlowRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.fillMaxWidth(),
      ) {
        ActivityType.entries.forEach { type ->
          val isSelected = type == selectedType
          val label = stringResource(type.labelRes)
          Surface(
            onClick = { selectedType = type },
            shape = MaterialTheme.shapes.medium,
            color = if (isSelected) extraColors.lime else MaterialTheme.colorScheme.surfaceVariant,
            border = BorderStroke(
              width = if (isSelected) 1.5.dp else 1.dp,
              color = if (isSelected) MaterialTheme.colorScheme.primary else extraColors.border,
            ),
            modifier = Modifier
              .heightIn(min = 48.dp)
              .semantics { selected = isSelected }
              .testTag("activity_type_${type.storageKey}"),
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Icon(
                imageVector = type.icon(),
                contentDescription = null,
                modifier = Modifier.size(18.dp),
                tint = if (isSelected) extraColors.onLime else MaterialTheme.colorScheme.onSurface,
              )
              Spacer(modifier = Modifier.width(6.dp))
              Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = if (isSelected) extraColors.onLime else MaterialTheme.colorScheme.onSurface,
              )
            }
          }
        }
      }

      Spacer(modifier = Modifier.height(20.dp))

      OutlinedTextField(
        value = minutesText,
        onValueChange = { next ->
          minutesText = next
          if (error != null) error = null
        },
        label = { Text(stringResource(R.string.sheet_minutes_label)) },
        placeholder = { Text(stringResource(R.string.sheet_minutes_hint)) },
        singleLine = true,
        isError = error != null,
        supportingText = {
          val currentError = error
          if (currentError != null) {
            Text(
              text = stringResource(currentError.toActivityErrorRes()),
              color = MaterialTheme.colorScheme.error,
              modifier = Modifier.testTag("minutes_error_text"),
            )
          } else {
            Text(text = stringResource(R.string.sheet_minutes_hint))
          }
        },
        keyboardOptions = KeyboardOptions(
          keyboardType = KeyboardType.Number,
          imeAction = ImeAction.Done,
        ),
        keyboardActions = KeyboardActions(
          onDone = { attemptSave() },
        ),
        colors = OutlinedTextFieldDefaults.colors(
          focusedBorderColor = MaterialTheme.colorScheme.primary,
          unfocusedBorderColor = extraColors.border,
          errorBorderColor = MaterialTheme.colorScheme.error,
        ),
        shape = MaterialTheme.shapes.medium,
        modifier = Modifier
          .fillMaxWidth()
          .testTag("minutes_input"),
      )

      Spacer(modifier = Modifier.height(8.dp))

      Text(
        text = stringResource(R.string.sheet_quick_pick_label),
        style = MaterialTheme.typography.labelMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )

      Spacer(modifier = Modifier.height(8.dp))

      FlowRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        QuickPickMinutes.forEach { preset ->
          val presetSelected = minutesText.trim() == preset.toString()
          Surface(
            onClick = {
              minutesText = preset.toString()
              error = null
            },
            shape = MaterialTheme.shapes.small,
            color = if (presetSelected) extraColors.limeSoft else MaterialTheme.colorScheme.surfaceVariant,
            border = BorderStroke(
              1.dp,
              if (presetSelected) MaterialTheme.colorScheme.primary else extraColors.border,
            ),
            modifier = Modifier
              .heightIn(min = 48.dp)
              .testTag("quick_pick_$preset"),
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Text(
                text = stringResource(R.string.entry_minutes_format, preset),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurface,
              )
            }
          }
        }
      }

      Spacer(modifier = Modifier.height(24.dp))

      Button(
        onClick = { attemptSave() },
        enabled = !submittedOnce,
        shape = MaterialTheme.shapes.medium,
        colors = ButtonDefaults.buttonColors(
          containerColor = extraColors.lime,
          contentColor = extraColors.onLime,
        ),
        elevation = ButtonDefaults.buttonElevation(0.dp, 0.dp, 0.dp),
        contentPadding = PaddingValues(vertical = 14.dp),
        modifier = Modifier
          .fillMaxWidth()
          .heightIn(min = 52.dp)
          .testTag("save_activity_button"),
      ) {
        Text(
          text = stringResource(R.string.sheet_save),
          style = MaterialTheme.typography.titleMedium,
        )
      }
    }
  }
}
