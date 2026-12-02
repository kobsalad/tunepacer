package com.tunepacer

import android.Manifest
import android.content.pm.PackageManager
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.ui.NavDisplay
import com.tunepacer.history.HistoryScreen
import com.tunepacer.run.DeveloperMode
import com.tunepacer.run.RunScreen
import com.tunepacer.spotify.SpotifyScreen
import com.tunepacer.ui.components.BottomNavBar
import com.tunepacer.ui.components.BottomNavButton
import com.tunepacer.ui.theme.TunePacerTheme
import com.tunepacer.ui.util.LocalSnackbarHostState
import com.tunepacer.ui.util.horizontalTabTransition
import kotlinx.serialization.Serializable

private sealed interface AppNavKey {
    @Serializable
    data object Run : NavKey

    @Serializable
    data object Spotify : NavKey

    @Serializable
    data object History : NavKey
}

private val appTabs = listOf(AppNavKey.Run, AppNavKey.Spotify, AppNavKey.History)

@Composable
fun App() {
    val context = LocalContext.current
    var runTabTapCount by remember { mutableIntStateOf(0) }

    // When the user accepts permissions, start the foreground service
    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        val fineGranted = permissions[Manifest.permission.ACCESS_FINE_LOCATION] ?: false
        val coarseGranted = permissions[Manifest.permission.ACCESS_COARSE_LOCATION] ?: false
        val activityGranted = permissions[Manifest.permission.ACTIVITY_RECOGNITION] ?: false
        if ((fineGranted || coarseGranted) && activityGranted) {
            ForegroundService.start(context.applicationContext)
        }
    }

    // Start the foreground service, or request permissions instead if needed
    LaunchedEffect(Unit) {
        val fineGranted = ContextCompat.checkSelfPermission(
            context, Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
        val coarseGranted = ContextCompat.checkSelfPermission(
            context, Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
        val activityGranted = ContextCompat.checkSelfPermission(
            context, Manifest.permission.ACTIVITY_RECOGNITION
        ) == PackageManager.PERMISSION_GRANTED

        if ((fineGranted || coarseGranted) && activityGranted) {
            ForegroundService.start(context.applicationContext)
        } else {
            permissionLauncher.launch(
                arrayOf(
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION,
                    Manifest.permission.ACTIVITY_RECOGNITION
                )
            )
        }
    }

    TunePacerTheme {
        val backStack = rememberNavBackStack(AppNavKey.Spotify)
        val saveableStateHolder = rememberSaveableStateHolder()
        val snackbarHostState = remember { SnackbarHostState() }

        CompositionLocalProvider(LocalSnackbarHostState provides snackbarHostState) {
            Scaffold(
                snackbarHost = { SnackbarHost(snackbarHostState) },
                bottomBar = {
                    BottomNavBar {
                        BottomNavButton(
                            onClick = {
                                if (!DeveloperMode.enabled.value) {
                                    runTabTapCount++
                                    if (runTabTapCount == 7) {
                                        DeveloperMode.enable()
                                        Toast.makeText(
                                            context,
                                            "You are now a developer!",
                                            Toast.LENGTH_SHORT
                                        ).show()
                                    }
                                }
                                backStack.clear()
                                backStack.add(AppNavKey.Spotify)
                                backStack.add(AppNavKey.Run)
                            },
                            selected = backStack.lastOrNull() == AppNavKey.Run,
                            label = "Run"
                        ) {
                            Icon(
                                painter = painterResource(R.drawable.ic_run),
                                modifier = Modifier.size(20.dp),
                                contentDescription = null
                            )
                        }
                        BottomNavButton(
                            onClick = {
                                runTabTapCount = 0
                                backStack.clear()
                                backStack.add(AppNavKey.Spotify)
                            },
                            selected = backStack.lastOrNull() == AppNavKey.Spotify,
                            label = "Spotify"
                        ) {
                            Icon(
                                painter = painterResource(R.drawable.ic_spotify),
                                modifier = Modifier.size(20.dp),
                                contentDescription = null
                            )
                        }
                        BottomNavButton(
                            onClick = {
                                runTabTapCount = 0
                                backStack.clear()
                                backStack.add(AppNavKey.Spotify)
                                backStack.add(AppNavKey.History)
                            },
                            selected = backStack.lastOrNull() == AppNavKey.History,
                            label = "History"
                        ) {
                            Icon(
                                painter = painterResource(R.drawable.ic_history),
                                modifier = Modifier.size(20.dp),
                                contentDescription = null
                            )
                        }
                    }
                }
            ) { innerPadding ->
                NavDisplay(
                    backStack = backStack,
                    modifier = Modifier.padding(innerPadding),
                    entryProvider = entryProvider {
                        entry(AppNavKey.Run, AppNavKey.Run.toString()) {
                            saveableStateHolder.SaveableStateProvider(AppNavKey.Run.toString()) {
                                RunScreen()
                            }
                        }
                        entry(AppNavKey.Spotify, AppNavKey.Spotify.toString()) {
                            saveableStateHolder.SaveableStateProvider(AppNavKey.Spotify.toString()) {
                                SpotifyScreen()
                            }
                        }
                        entry(AppNavKey.History, AppNavKey.History.toString()) {
                            saveableStateHolder.SaveableStateProvider(AppNavKey.History.toString()) {
                                HistoryScreen()
                            }
                        }
                    },
                    transitionSpec = { horizontalTabTransition(appTabs) },
                    popTransitionSpec = { horizontalTabTransition(appTabs) },
                    predictivePopTransitionSpec = { horizontalTabTransition(appTabs) }
                )
            }
        }
    }
}
