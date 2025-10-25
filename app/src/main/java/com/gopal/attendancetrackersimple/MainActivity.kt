package com.gopal.attendancetrackersimple

import android.os.Build
import android.os.Bundle
import android.window.OnBackInvokedDispatcher
import androidx.activity.ComponentActivity
import androidx.activity.addCallback
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.NavHostController
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.gopal.attendancetrackersimple.navigation.BottomNavigationBar
import com.gopal.attendancetrackersimple.navigation.BottomNavigationItem
import com.gopal.attendancetrackersimple.navigation.Screen
import com.gopal.attendancetrackersimple.navigation.SetupNavGraph
import com.gopal.attendancetrackersimple.presentation.common.ObserveAsEvents
import com.gopal.attendancetrackersimple.presentation.common.SnackBarController
import com.gopal.attendancetrackersimple.ui.theme.AttendanceTrackerSimpleTheme
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    private lateinit var navController: NavHostController

    @Inject
    lateinit var viewModelFactory: ViewModelProvider.Factory

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        finishTasksOnBackPress()
        setContent {
            navController = rememberNavController()
            MainScreenContent(
                navController = navController,
                viewModelFactory = viewModelFactory,
                modifier = Modifier.fillMaxSize()
            )
        }
    }

    private fun finishTasksOnBackPress() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            onBackInvokedDispatcher.registerOnBackInvokedCallback(
                OnBackInvokedDispatcher.PRIORITY_DEFAULT
            ) {
                finishAffinity()
            }
        } else {
            onBackPressedDispatcher.addCallback {
                finishAffinity()
            }
        }
    }
}

@Composable
private fun MainScreenContent(
    navController: NavHostController,
    viewModelFactory: ViewModelProvider.Factory,
    modifier: Modifier = Modifier
) {
    AttendanceTrackerSimpleTheme {

        val snackBarHostState = remember { SnackbarHostState() }
        val scope = rememberCoroutineScope()

        val navBackStackEntry by navController.currentBackStackEntryAsState()
        val currentRoute = navBackStackEntry?.destination?.route
        val selectedItemIndex = BottomNavigationItem.navigationItems.indexOfFirst { it.route == currentRoute }

        ObserveAsEvents(SnackBarController.events, snackBarHostState) { event ->
            scope.launch {
                snackBarHostState.currentSnackbarData?.dismiss()
                val result = snackBarHostState.showSnackbar(
                    message = event.message,
                    actionLabel = event.snackBarAction?.name,
                    duration = SnackbarDuration.Short
                )
                if (result == SnackbarResult.ActionPerformed) {
                    event.snackBarAction?.action?.invoke()
                }
            }
        }

        Scaffold(
            modifier = modifier,
            snackbarHost = {
                SnackbarHost(hostState = snackBarHostState)
            },
            bottomBar = {
                BottomNavigationBar(
                    selectedItemIndex = selectedItemIndex,
                    onBottomNavItemClick = { route ->
                        navController.navigate(route) {
                            if (route == Screen.Home.route) {
                                popUpTo(
                                    navController.graph.startDestinationRoute
                                        ?: Screen.Home.route
                                ) { inclusive = true }
                            }
                            launchSingleTop = true
                        }
                    }
                )
            }
        ) { innerPadding ->
            SetupNavGraph(
                viewModelFactory = viewModelFactory,
                navController = navController,
                innerPadding = innerPadding
            )
        }
    }
}