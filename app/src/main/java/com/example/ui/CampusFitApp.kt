package com.example.ui

import androidx.compose.animation.Crossfade
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.DeleteSweep
import androidx.compose.material.icons.outlined.Today
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.Today
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.data.CampusFitTab
import com.example.ui.components.ClearAllConfirmDialog
import com.example.ui.components.EditGoalDialog
import com.example.ui.components.LogActivitySheet
import com.example.ui.screens.TodayScreen
import com.example.ui.screens.WeekScreen
import com.example.ui.theme.CampusFitColors
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CampusFitApp(
  viewModel: CampusFitViewModel,
) {
  val state by viewModel.uiState.collectAsStateWithLifecycle()
  val extraColors = CampusFitColors.current
  val context = LocalContext.current
  val coroutineScope = rememberCoroutineScope()
  val snackbarHostState = remember { SnackbarHostState() }

  var showLogSheet by rememberSaveable { mutableStateOf(false) }
  var showEditGoalDialog by rememberSaveable { mutableStateOf(false) }
  var showClearAllDialog by rememberSaveable { mutableStateOf(false) }

  // Refresh local calendar date whenever the app resumes
  LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
    viewModel.refreshDate()
  }

  val undoLabel = stringResource(R.string.undo_action)
  val clearedMessage = stringResource(R.string.all_data_cleared)

  BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
    val useRail = maxWidth >= 840.dp

    Scaffold(
      modifier = Modifier.fillMaxSize(),
      containerColor = MaterialTheme.colorScheme.background,
      snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
      topBar = {
        TopAppBar(
          title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
              Box(
                modifier = Modifier
                  .size(12.dp)
                  .clip(CircleShape)
                  .background(extraColors.lime),
              )
              Spacer(modifier = Modifier.width(10.dp))
              Text(
                text = stringResource(R.string.app_name),
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onBackground,
              )
            }
          },
          actions = {
            IconButton(
              onClick = { showClearAllDialog = true },
              modifier = Modifier.testTag("clear_all_button"),
            ) {
              Icon(
                imageVector = Icons.Outlined.DeleteSweep,
                contentDescription = stringResource(R.string.cd_clear_all),
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
          },
          colors = TopAppBarDefaults.topAppBarColors(
            containerColor = MaterialTheme.colorScheme.background,
            scrolledContainerColor = MaterialTheme.colorScheme.background,
          ),
        )
      },
      bottomBar = {
        if (!useRail) {
          Column {
            HorizontalDivider(color = extraColors.border, thickness = 1.dp)
            NavigationBar(
              containerColor = extraColors.cardSurface,
              tonalElevation = 0.dp,
              windowInsets = WindowInsets.navigationBars,
            ) {
              NavigationBarItem(
                selected = state.selectedTab == CampusFitTab.TODAY,
                onClick = { viewModel.selectTab(CampusFitTab.TODAY) },
                icon = {
                  Icon(
                    imageVector = if (state.selectedTab == CampusFitTab.TODAY) {
                      Icons.Rounded.Today
                    } else {
                      Icons.Outlined.Today
                    },
                    contentDescription = null,
                  )
                },
                label = { Text(stringResource(R.string.tab_today)) },
                colors = NavigationBarItemDefaults.colors(
                  indicatorColor = extraColors.limeSoft,
                  selectedIconColor = MaterialTheme.colorScheme.onSurface,
                  selectedTextColor = MaterialTheme.colorScheme.onSurface,
                  unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                  unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                ),
                modifier = Modifier.testTag("nav_today"),
              )
              NavigationBarItem(
                selected = state.selectedTab == CampusFitTab.WEEK,
                onClick = { viewModel.selectTab(CampusFitTab.WEEK) },
                icon = {
                  Icon(
                    imageVector = if (state.selectedTab == CampusFitTab.WEEK) {
                      Icons.Rounded.BarChart
                    } else {
                      Icons.Outlined.BarChart
                    },
                    contentDescription = null,
                  )
                },
                label = { Text(stringResource(R.string.tab_week)) },
                colors = NavigationBarItemDefaults.colors(
                  indicatorColor = extraColors.limeSoft,
                  selectedIconColor = MaterialTheme.colorScheme.onSurface,
                  selectedTextColor = MaterialTheme.colorScheme.onSurface,
                  unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                  unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                ),
                modifier = Modifier.testTag("nav_week"),
              )
            }
          }
        }
      },
    ) { innerPadding ->
      Row(
        modifier = Modifier
          .fillMaxSize()
          .padding(innerPadding),
      ) {
        if (useRail) {
          NavigationRail(
            containerColor = extraColors.cardSurface,
            modifier = Modifier
              .fillMaxHeight()
              .windowInsetsPadding(WindowInsets.navigationBars),
          ) {
            NavigationRailItem(
              selected = state.selectedTab == CampusFitTab.TODAY,
              onClick = { viewModel.selectTab(CampusFitTab.TODAY) },
              icon = {
                Icon(
                  imageVector = if (state.selectedTab == CampusFitTab.TODAY) {
                    Icons.Rounded.Today
                  } else {
                    Icons.Outlined.Today
                  },
                  contentDescription = null,
                )
              },
              label = { Text(stringResource(R.string.tab_today)) },
              colors = NavigationRailItemDefaults.colors(
                indicatorColor = extraColors.limeSoft,
                selectedIconColor = MaterialTheme.colorScheme.onSurface,
                selectedTextColor = MaterialTheme.colorScheme.onSurface,
                unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
              ),
              modifier = Modifier.testTag("nav_today"),
            )
            NavigationRailItem(
              selected = state.selectedTab == CampusFitTab.WEEK,
              onClick = { viewModel.selectTab(CampusFitTab.WEEK) },
              icon = {
                Icon(
                  imageVector = if (state.selectedTab == CampusFitTab.WEEK) {
                    Icons.Rounded.BarChart
                  } else {
                    Icons.Outlined.BarChart
                  },
                  contentDescription = null,
                )
              },
              label = { Text(stringResource(R.string.tab_week)) },
              colors = NavigationRailItemDefaults.colors(
                indicatorColor = extraColors.limeSoft,
                selectedIconColor = MaterialTheme.colorScheme.onSurface,
                selectedTextColor = MaterialTheme.colorScheme.onSurface,
                unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
              ),
              modifier = Modifier.testTag("nav_week"),
            )
          }
          Box(
            modifier = Modifier
              .width(1.dp)
              .fillMaxHeight()
              .background(extraColors.border),
          )
        }

        Crossfade(
          targetState = state.selectedTab,
          label = "tab_crossfade",
          modifier = Modifier.weight(1f),
        ) { tab ->
          when (tab) {
            CampusFitTab.TODAY -> TodayScreen(
              state = state,
              onOpenLogSheet = { showLogSheet = true },
              onEditGoal = { showEditGoalDialog = true },
              onAddWater = { viewModel.addWaterDrink() },
              onUndoWater = { viewModel.undoLastWaterDrink() },
              onDeleteActivity = { entry ->
                val removed = viewModel.deleteActivity(entry.id)
                if (removed != null) {
                  val typeName = context.getString(removed.type.labelRes)
                  val message = context.getString(
                    R.string.entry_deleted_format,
                    typeName,
                    removed.minutes,
                  )
                  coroutineScope.launch {
                    snackbarHostState.currentSnackbarData?.dismiss()
                    val result = snackbarHostState.showSnackbar(
                      message = message,
                      actionLabel = undoLabel,
                      duration = SnackbarDuration.Long,
                    )
                    if (result == SnackbarResult.ActionPerformed) {
                      viewModel.undoDeleteActivity()
                    } else {
                      viewModel.clearPendingDeletedActivity()
                    }
                  }
                }
              },
            )

            CampusFitTab.WEEK -> WeekScreen(
              state = state,
              onSelectDay = { viewModel.selectWeekDate(it) },
            )
          }
        }
      }
    }
  }

  if (showLogSheet) {
    LogActivitySheet(
      onDismiss = { showLogSheet = false },
      onSave = { type, rawMinutes -> viewModel.logActivity(type, rawMinutes) },
    )
  }

  if (showEditGoalDialog) {
    EditGoalDialog(
      currentGoalMinutes = state.dailyGoalMinutes,
      onDismiss = { showEditGoalDialog = false },
      onSaveGoal = { rawGoal -> viewModel.updateDailyGoal(rawGoal) },
    )
  }

  if (showClearAllDialog) {
    ClearAllConfirmDialog(
      onDismiss = { showClearAllDialog = false },
      onConfirmClear = {
        viewModel.clearAllData()
        coroutineScope.launch {
          snackbarHostState.currentSnackbarData?.dismiss()
          snackbarHostState.showSnackbar(
            message = clearedMessage,
            duration = SnackbarDuration.Short,
          )
        }
      },
    )
  }
}
