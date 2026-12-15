package com.example.presentation.navigation

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Dashboard
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material.icons.outlined.Widgets
import androidx.compose.material.icons.rounded.Dashboard
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.Widgets
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.R
import com.example.permissions.PermissionManager
import com.example.presentation.MainViewModel
import com.example.presentation.screens.CustomizeScreen
import com.example.presentation.screens.DashboardScreen
import com.example.presentation.screens.ModulesScreen
import com.example.ui.island.IslandCallbacks

const val ROUTE_DASHBOARD = "dashboard"
const val ROUTE_MODULES = "modules"
const val ROUTE_CUSTOMIZE = "customize"

private data class NavDestination(
    val route: String,
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
)

private val Destinations = listOf(
    NavDestination(
        route = ROUTE_DASHBOARD,
        labelRes = R.string.nav_dashboard,
        selectedIcon = Icons.Rounded.Dashboard,
        unselectedIcon = Icons.Outlined.Dashboard,
        testTag = "nav_dashboard"
    ),
    NavDestination(
        route = ROUTE_MODULES,
        labelRes = R.string.nav_modules,
        selectedIcon = Icons.Rounded.Widgets,
        unselectedIcon = Icons.Outlined.Widgets,
        testTag = "nav_modules"
    ),
    NavDestination(
        route = ROUTE_CUSTOMIZE,
        labelRes = R.string.nav_customize,
        selectedIcon = Icons.Rounded.Tune,
        unselectedIcon = Icons.Outlined.Tune,
        testTag = "nav_customize"
    )
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DynamicPillAppShell(viewModel: MainViewModel) {
    val context = LocalContext.current
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route ?: ROUTE_DASHBOARD

    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val snapshot by viewModel.snapshot.collectAsStateWithLifecycle()
    val timerState by viewModel.timerState.collectAsStateWithLifecycle()
    val permissions by viewModel.permissions.collectAsStateWithLifecycle()
    val isOverlayRunning by viewModel.isOverlayRunning.collectAsStateWithLifecycle()
    val batteryTelemetry by viewModel.batteryTelemetry.collectAsStateWithLifecycle()
    val selectableApps by viewModel.selectableApps.collectAsStateWithLifecycle()
    val statusMessage by viewModel.statusMessage.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(statusMessage) {
        statusMessage?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            viewModel.clearStatusMessage()
        }
    }

    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
        viewModel.refreshState()
    }

    val runtimePermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) {
        viewModel.refreshState()
    }

    val islandCallbacks = remember(viewModel) {
        IslandCallbacks(
            onPillTap = viewModel::onIslandTap,
            onCollapse = viewModel::onIslandCollapse,
            onTogglePlayPause = viewModel::onTogglePlayPause,
            onSkipNext = viewModel::onSkipNext,
            onSkipPrevious = viewModel::onSkipPrevious,
            onToggleTimerPause = viewModel::onToggleTimerPause,
            onStopTimer = viewModel::onStopTimer,
            onOpenNotification = viewModel::onOpenNotification,
            onDismissNotification = viewModel::onDismissNotification,
            onToggleCallMute = viewModel::onToggleCallMute,
            onToggleCallSpeaker = viewModel::onToggleCallSpeaker
        )
    }

    val onNavigate: (String) -> Unit = { route ->
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useNavRail = maxWidth >= 600.dp

        Scaffold(
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = { SnackbarHost(snackbarHostState) },
            topBar = {
                CenterAlignedTopAppBar(
                    title = {
                        Text(
                            text = stringResource(R.string.app_name),
                            style = MaterialTheme.typography.titleLarge
                        )
                    },
                    colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                        containerColor = MaterialTheme.colorScheme.background
                    )
                )
            },
            bottomBar = {
                if (!useNavRail) {
                    NavigationBar(
                        containerColor = MaterialTheme.colorScheme.surface
                    ) {
                        Destinations.forEach { dest ->
                            val selected = currentRoute == dest.route
                            NavigationBarItem(
                                selected = selected,
                                onClick = { onNavigate(dest.route) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                        contentDescription = stringResource(dest.labelRes)
                                    )
                                },
                                label = { Text(stringResource(dest.labelRes)) },
                                modifier = Modifier.testTag(dest.testTag)
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (useNavRail) {
                    NavigationRail(
                        containerColor = MaterialTheme.colorScheme.surface
                    ) {
                        Destinations.forEach { dest ->
                            val selected = currentRoute == dest.route
                            NavigationRailItem(
                                selected = selected,
                                onClick = { onNavigate(dest.route) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                        contentDescription = stringResource(dest.labelRes)
                                    )
                                },
                                label = { Text(stringResource(dest.labelRes)) },
                                modifier = Modifier.testTag(dest.testTag)
                            )
                        }
                    }
                }

                NavHost(
                    navController = navController,
                    startDestination = ROUTE_DASHBOARD,
                    modifier = Modifier.weight(1f)
                ) {
                    composable(ROUTE_DASHBOARD) {
                        DashboardScreen(
                            settings = settings,
                            snapshot = snapshot,
                            timerState = timerState,
                            permissions = permissions,
                            isOverlayRunning = isOverlayRunning,
                            batteryTelemetry = batteryTelemetry,
                            islandCallbacks = islandCallbacks,
                            onToggleOverlay = { enabled ->
                                if (!viewModel.setIslandEnabled(enabled) && enabled) {
                                    context.startActivity(PermissionManager.createOverlaySettingsIntent(context))
                                }
                            },
                            onGrantOverlay = {
                                context.startActivity(PermissionManager.createOverlaySettingsIntent(context))
                            },
                            onGrantNotificationListener = {
                                context.startActivity(PermissionManager.createNotificationListenerSettingsIntent())
                            },
                            onGrantPostNotifications = {
                                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                    runtimePermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                }
                            },
                            onGrantBluetooth = {
                                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                                    runtimePermissionLauncher.launch(Manifest.permission.BLUETOOTH_CONNECT)
                                }
                            },
                            onGrantPhoneState = {
                                runtimePermissionLauncher.launch(Manifest.permission.READ_PHONE_STATE)
                            },
                            onTriggerBattery = viewModel::triggerBatteryDemo,
                            onTriggerMusic = viewModel::triggerMusicDemo,
                            onTriggerNotification = viewModel::triggerNotificationDemo,
                            onTriggerCall = viewModel::triggerCallDemo,
                            onTriggerBluetooth = viewModel::triggerBluetoothDemo,
                            onTriggerVolume = viewModel::triggerVolumeDemo,
                            onClearIsland = viewModel::clearIslandEvents,
                            onStartCountdown = viewModel::startCountdown,
                            onStartStopwatch = viewModel::startStopwatch,
                            onToggleTimerPause = viewModel::onToggleTimerPause,
                            onStopTimer = viewModel::onStopTimer
                        )
                    }

                    composable(ROUTE_MODULES) {
                        ModulesScreen(
                            settings = settings,
                            batteryTelemetry = batteryTelemetry,
                            selectableApps = selectableApps,
                            onUpdateSettings = viewModel::updateSettings,
                            onTogglePackageAllowed = viewModel::togglePackageAllowed,
                            onSelectPrivacyMode = viewModel::setPrivacyMode
                        )
                    }

                    composable(ROUTE_CUSTOMIZE) {
                        CustomizeScreen(
                            settings = settings,
                            snapshot = snapshot,
                            islandCallbacks = islandCallbacks,
                            onUpdateSettings = viewModel::updateSettings,
                            onSelectIslandTheme = viewModel::setIslandTheme,
                            onSelectAppTheme = viewModel::setAppTheme,
                            onResetDimensions = viewModel::resetDimensions
                        )
                    }
                }
            }
        }
    }
}
