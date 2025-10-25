package com.gopal.attendancetrackersimple.navigation

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.gopal.attendancetrackersimple.navigation.route.AttendanceHistoryRoute
import com.gopal.attendancetrackersimple.navigation.route.HomeScreenRoute
import com.gopal.attendancetrackersimple.presentation.attendance_history_screen.HistoryViewModel
import com.gopal.attendancetrackersimple.presentation.home_screen.HomeViewModel

@Composable
fun SetupNavGraph(
    viewModelFactory: ViewModelProvider.Factory,
    innerPadding: PaddingValues,
    navController: NavHostController,
    startDestination: String = Screen.Home.route
) {
    NavHost(
        modifier = Modifier.padding(innerPadding),
        navController = navController,
        startDestination = startDestination
    ) {
        composable(route = Screen.Home.route) { navBackStackEntry ->
            val homeScreenVM: HomeViewModel = viewModel(
                viewModelStoreOwner = navBackStackEntry,
                factory = viewModelFactory
            )
            HomeScreenRoute(
                homeScreenVM = homeScreenVM
            )
        }

        composable(route = Screen.AttendanceHistory.route) {navBackStackEntry ->
            val attendanceHistoryVM: HistoryViewModel = viewModel(
                viewModelStoreOwner = navBackStackEntry,
                factory = viewModelFactory
            )
            AttendanceHistoryRoute(
                attendanceHistoryVM = attendanceHistoryVM
            )
        }
    }
}