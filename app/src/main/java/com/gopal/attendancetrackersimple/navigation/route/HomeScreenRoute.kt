package com.gopal.attendancetrackersimple.navigation.route

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Modifier
import com.gopal.attendancetrackersimple.presentation.home_screen.HomeScreen
import com.gopal.attendancetrackersimple.presentation.home_screen.HomeViewModel

@Composable
fun HomeScreenRoute(
    homeScreenVM: HomeViewModel
) {
    val homeScreenUIState = homeScreenVM.homeScreenUIState.collectAsState()
    HomeScreen(
        onHomeScreenUserAction = homeScreenVM::handleUserAction,
        homeUIState = homeScreenUIState.value,
        modifier = Modifier.fillMaxSize()
    )
}