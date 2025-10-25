package com.gopal.attendancetrackersimple.presentation.home_screen

import android.content.res.Configuration
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.tooling.preview.Preview
import com.gopal.attendancetrackersimple.R
import com.gopal.attendancetrackersimple.presentation.home_screen.components.AttendanceFab
import com.gopal.attendancetrackersimple.presentation.home_screen.components.SwitchToRotateCard

@Composable
fun HomeScreen(
    onHomeScreenUserAction: (HomeViewModel.HomeScreenUserAction) -> Unit,
    homeUIState: HomeViewModel.HomeUIState,
    modifier: Modifier = Modifier
) {
    Scaffold(
        modifier = modifier,
        containerColor = colorResource(R.color.screen_bg),
        floatingActionButton = {
            AttendanceFab(
                onMark = {
                    onHomeScreenUserAction(HomeViewModel.HomeScreenUserAction.MarkAttendance)
                },
                onUndo = {
                    onHomeScreenUserAction(HomeViewModel.HomeScreenUserAction.UndoAttendance)
                },
                isMarkedToday = homeUIState.isTodayPresent
            )
        }
    ) { paddingValues ->
        SwitchToRotateCard(
            onToggleChange = {
                onHomeScreenUserAction(HomeViewModel.HomeScreenUserAction.OnCardStateChange(it))
            },
            homeUIState = homeUIState,
            modifier = Modifier.padding(paddingValues)
        )
    }
}

@Preview
@Composable
private fun HomeScreenPrev() {
    HomeScreen(
        onHomeScreenUserAction = {},
        homeUIState = HomeViewModel.HomeUIState.DEFAULT,
        modifier = Modifier.fillMaxSize()
    )
}

@Preview(
    showBackground = true,
    uiMode = Configuration.UI_MODE_NIGHT_YES,
)
@Composable
private fun HomeScreenPrevDark() {
    HomeScreen(
        onHomeScreenUserAction = {},
        homeUIState = HomeViewModel.HomeUIState.DEFAULT,
        modifier = Modifier.fillMaxSize()
    )
}

@Preview
@Composable
private fun HomeScreenPrevTodayNotMarkedAttendance() {
    HomeScreen(
        onHomeScreenUserAction = {},
        homeUIState = HomeViewModel.HomeUIState.DEFAULT.copy(isTodayPresent = false),
        modifier = Modifier.fillMaxSize()
    )
}

@Preview(
    showBackground = true,
    uiMode = Configuration.UI_MODE_NIGHT_YES,
)
@Composable
private fun HomeScreenPrevTodayNotMarkedAttendanceDark() {
    HomeScreen(
        onHomeScreenUserAction = {},
        homeUIState = HomeViewModel.HomeUIState.DEFAULT.copy(isTodayPresent = false),
        modifier = Modifier.fillMaxSize()
    )
}