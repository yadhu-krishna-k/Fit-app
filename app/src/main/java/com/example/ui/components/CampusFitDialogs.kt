package com.example.ui.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.MinutesValidationError
import com.example.ui.theme.CampusFitColors

@Composable
fun EditGoalDialog(
  currentGoalMinutes: Int,
  onDismiss: () -> Unit,
  onSaveGoal: (String) -> MinutesValidationError?,
) {
  val extraColors = CampusFitColors.current
  var goalInput by rememberSaveable(currentGoalMinutes) { mutableStateOf(currentGoalMinutes.toString()) }
  var error by remember { mutableStateOf<MinutesValidationError?>(null) }

  fun attemptSave() {
    val validationError = onSaveGoal(goalInput)
    if (validationError == null) {
      onDismiss()
    } else {
      error = validationError
    }
  }

  AlertDialog(
    onDismissRequest = onDismiss,
    containerColor = extraColors.cardSurface,
    tonalElevation = 0.dp,
    title = {
      Text(
        text = stringResource(R.string.dialog_edit_goal_title),
        style = MaterialTheme.typography.headlineSmall,
      )
    },
    text = {
      Column(modifier = Modifier.fillMaxWidth()) {
        OutlinedTextField(
          value = goalInput,
          onValueChange = { next ->
            goalInput = next
            if (error != null) error = null
          },
          label = { Text(stringResource(R.string.dialog_edit_goal_label)) },
          singleLine = true,
          isError = error != null,
          supportingText = {
            val currentError = error
            if (currentError != null) {
              Text(
                text = stringResource(currentError.toGoalErrorRes()),
                color = MaterialTheme.colorScheme.error,
                modifier = Modifier.testTag("goal_error_text"),
              )
            } else {
              Text(text = stringResource(R.string.dialog_edit_goal_hint))
            }
          },
          keyboardOptions = KeyboardOptions(
            keyboardType = KeyboardType.Number,
            imeAction = ImeAction.Done,
          ),
          keyboardActions = KeyboardActions(onDone = { attemptSave() }),
          colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = MaterialTheme.colorScheme.primary,
            unfocusedBorderColor = extraColors.border,
          ),
          shape = MaterialTheme.shapes.medium,
          modifier = Modifier
            .fillMaxWidth()
            .testTag("goal_input"),
        )
        Spacer(modifier = Modifier.height(4.dp))
      }
    },
    dismissButton = {
      TextButton(
        onClick = onDismiss,
        modifier = Modifier.heightIn(min = 48.dp),
      ) {
        Text(text = stringResource(R.string.cancel))
      }
    },
    confirmButton = {
      Button(
        onClick = { attemptSave() },
        colors = ButtonDefaults.buttonColors(
          containerColor = MaterialTheme.colorScheme.primary,
          contentColor = MaterialTheme.colorScheme.onPrimary,
        ),
        elevation = ButtonDefaults.buttonElevation(0.dp, 0.dp, 0.dp),
        modifier = Modifier
          .heightIn(min = 48.dp)
          .testTag("save_goal_button"),
      ) {
        Text(text = stringResource(R.string.save))
      }
    },
  )
}

@Composable
fun ClearAllConfirmDialog(
  onDismiss: () -> Unit,
  onConfirmClear: () -> Unit,
) {
  val extraColors = CampusFitColors.current

  AlertDialog(
    onDismissRequest = onDismiss,
    containerColor = extraColors.cardSurface,
    tonalElevation = 0.dp,
    title = {
      Text(
        text = stringResource(R.string.clear_all_dialog_title),
        style = MaterialTheme.typography.headlineSmall,
      )
    },
    text = {
      Text(
        text = stringResource(R.string.clear_all_dialog_body),
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
    },
    dismissButton = {
      TextButton(
        onClick = onDismiss,
        modifier = Modifier.heightIn(min = 48.dp),
      ) {
        Text(text = stringResource(R.string.cancel))
      }
    },
    confirmButton = {
      Button(
        onClick = {
          onConfirmClear()
          onDismiss()
        },
        colors = ButtonDefaults.buttonColors(
          containerColor = MaterialTheme.colorScheme.error,
          contentColor = MaterialTheme.colorScheme.onError,
        ),
        elevation = ButtonDefaults.buttonElevation(0.dp, 0.dp, 0.dp),
        modifier = Modifier
          .heightIn(min = 48.dp)
          .testTag("confirm_clear_all_button"),
      ) {
        Text(text = stringResource(R.string.clear_all_confirm))
      }
    },
  )
}
