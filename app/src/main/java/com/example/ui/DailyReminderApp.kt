package com.example.ui

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.ui.components.BengaliTimePickerDialog
import com.example.ui.components.EditMessageDialog
import com.example.ui.components.SystemIntentHelper
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.theme.DailyReminderTheme

private const val ROUTE_HOME = "home"
private const val ROUTE_SETTINGS = "settings"

@Composable
fun DailyReminderApp(
    viewModel: ReminderViewModel = viewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val navController = rememberNavController()
    val snackbarHostState = remember { SnackbarHostState() }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        viewModel.onPermissionResult(granted)
    }

    // Refresh permission and timezone status every time the user returns to the app
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                viewModel.refreshSystemStatus()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    LaunchedEffect(Unit) {
        viewModel.events.collect { event ->
            when (event) {
                is UiEvent.ShowSnackbar -> {
                    snackbarHostState.showSnackbar(event.message)
                }
            }
        }
    }

    val requestNotificationPermission: () -> Unit = {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        } else {
            val opened = SystemIntentHelper.openNotificationSettings(context)
            if (!opened) {
                viewModel.emitSnackbar("এই ডিভাইসে সরাসরি সেটিংস পাতা খোলা যায়নি")
            }
        }
    }

    val openExactAlarmSettings: () -> Unit = {
        val opened = SystemIntentHelper.openExactAlarmSettings(context)
        if (!opened) {
            viewModel.emitSnackbar("এই ডিভাইসে সরাসরি সেটিংস পাতা খোলা যায়নি")
        }
    }

    val openBatterySettings: () -> Unit = {
        val opened = SystemIntentHelper.openBatteryOptimizationSettings(context)
        if (!opened) {
            viewModel.emitSnackbar("এই ডিভাইসে সরাসরি সেটিংস পাতা খোলা যায়নি")
        }
    }

    DailyReminderTheme(themeMode = state.themeMode) {
        Scaffold(
            modifier = Modifier.fillMaxSize(),
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) }
        ) { innerPadding ->
            NavHost(
                navController = navController,
                startDestination = ROUTE_HOME,
                enterTransition = {
                    slideIntoContainer(
                        AnimatedContentTransitionScope.SlideDirection.Start,
                        animationSpec = tween(260)
                    )
                },
                exitTransition = {
                    slideOutOfContainer(
                        AnimatedContentTransitionScope.SlideDirection.Start,
                        animationSpec = tween(260)
                    )
                },
                popEnterTransition = {
                    slideIntoContainer(
                        AnimatedContentTransitionScope.SlideDirection.End,
                        animationSpec = tween(260)
                    )
                },
                popExitTransition = {
                    slideOutOfContainer(
                        AnimatedContentTransitionScope.SlideDirection.End,
                        animationSpec = tween(260)
                    )
                }
            ) {
                composable(ROUTE_HOME) {
                    HomeScreen(
                        state = state,
                        contentPadding = innerPadding,
                        onToggleReminder = viewModel::toggleReminder,
                        onChangeTimeClick = viewModel::openTimePicker,
                        onEditMessageClick = viewModel::openMessageEditor,
                        onTestNotification = viewModel::sendTestNotification,
                        onQuickSnooze = viewModel::triggerQuickSnooze,
                        onRequestNotificationPermission = requestNotificationPermission,
                        onRequestExactAlarmPermission = openExactAlarmSettings,
                        onRescheduleAll = viewModel::rescheduleAll,
                        onOpenSettings = {
                            navController.navigate(ROUTE_SETTINGS) {
                                launchSingleTop = true
                            }
                        }
                    )
                }

                composable(ROUTE_SETTINGS) {
                    SettingsScreen(
                        state = state,
                        contentPadding = innerPadding,
                        onBack = { navController.popBackStack() },
                        onRequestNotificationPermission = requestNotificationPermission,
                        onOpenNotificationSettings = {
                            if (!SystemIntentHelper.openNotificationSettings(context)) {
                                viewModel.emitSnackbar("এই ডিভাইসে সরাসরি সেটিংস পাতা খোলা যায়নি")
                            }
                        },
                        onRequestExactAlarmPermission = openExactAlarmSettings,
                        onOpenBatterySettings = openBatterySettings,
                        onRescheduleAll = viewModel::rescheduleAll,
                        onThemeModeSelected = viewModel::setThemeMode
                    )
                }
            }

            state.editingTimeReminder?.let { reminder ->
                BengaliTimePickerDialog(
                    reminder = reminder,
                    onDismiss = viewModel::dismissTimePicker,
                    onConfirm = { hour, minute ->
                        viewModel.saveReminderTime(reminder.id, hour, minute)
                    }
                )
            }

            state.editingMessageReminder?.let { reminder ->
                EditMessageDialog(
                    reminder = reminder,
                    onDismiss = viewModel::dismissMessageEditor,
                    onConfirm = { newBody ->
                        viewModel.saveReminderMessage(reminder.id, newBody)
                    }
                )
            }
        }
    }
}
