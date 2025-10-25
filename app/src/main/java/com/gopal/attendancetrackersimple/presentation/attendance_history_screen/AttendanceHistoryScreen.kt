package com.gopal.attendancetrackersimple.presentation.attendance_history_screen

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.colorResource
import com.gopal.attendancetrackersimple.R
import com.gopal.attendancetrackersimple.presentation.attendance_history_screen.components.AttendanceRecordHorizontalPager
import com.gopal.attendancetrackersimple.presentation.attendance_history_screen.components.EditAttendanceModal
import com.gopal.attendancetrackersimple.util.SIZE_12
import com.gopal.attendancetrackersimple.util.SIZE_16

@Composable
fun AttendanceHistoryScreen(
    onEditModalUserAction: (HistoryViewModel.EditModalUserAction) -> Unit,
    onUserAction: (HistoryViewModel.HistoryScreenUserAction) -> Unit,
    historyScreenUIState: HistoryViewModel.HistoryScreenUIStateV2,
) {
    when (historyScreenUIState) {
        is HistoryViewModel.HistoryScreenUIStateV2.Data -> {
            AttendanceDataScreen(
                onUserAction = onUserAction,
                historyScreenDataUIState = historyScreenUIState,
                modifier = Modifier
                    .fillMaxSize()
                    .background(colorResource(R.color.screen_bg))
                    .padding(vertical = SIZE_16)
            )
            EditAttendanceModal(
                onEditModalUserAction = onEditModalUserAction,
                historyScreenUIState = historyScreenUIState,
            )
        }

        is HistoryViewModel.HistoryScreenUIStateV2.Loading -> {
            AttendanceLoadingScreen(
                modifier = Modifier.fillMaxSize().background(colorResource(R.color.screen_bg))
            )
        }

        is HistoryViewModel.HistoryScreenUIStateV2.Error -> {
            AttendanceErrorScreen(
                modifier = Modifier.fillMaxSize().background(colorResource(R.color.screen_bg))
            )
        }
    }
}

@Composable
private fun AttendanceDataScreen(
    onUserAction: (HistoryViewModel.HistoryScreenUserAction) -> Unit,
    historyScreenDataUIState: HistoryViewModel.HistoryScreenUIStateV2.Data,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(SIZE_12, Alignment.Top),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        AttendanceRecordHorizontalPager(
            currentYear = historyScreenDataUIState.currentYear,
            emptyState = historyScreenDataUIState.emptyState,
            associatedMonthlyAttendanceDataList = historyScreenDataUIState.associatedMonthlyAttendanceDataList,
            onGoToNextYearButtonClick = {
                onUserAction(
                    HistoryViewModel.HistoryScreenUserAction.OnGoToNextYearButtonClick
                )
            },
            onGoToPreviousYearButtonClick = {
                onUserAction(
                    HistoryViewModel.HistoryScreenUserAction.OnGoToPreviousYearButtonClick
                )
            },
            isPreviousButtonEnabled = historyScreenDataUIState.navData.isPreviousButtonEnabled,
            isNextButtonEnabled = historyScreenDataUIState.navData.isNextButtonEnabled,
            yearsBack = historyScreenDataUIState.numberOfYearsOfDataAvailable,
            todayDate = historyScreenDataUIState.todayDate,
            onSwipeToEdit = {
                onUserAction(
                    HistoryViewModel.HistoryScreenUserAction.OnAttendanceRecordSwipedToEdit(it)
                )
            },
            selectedFilter = (historyScreenDataUIState.currentFilter
                ?: historyScreenDataUIState.defaultFilter),
            onFilterSelected = {
                onUserAction(
                    HistoryViewModel.HistoryScreenUserAction.OnAttendanceFilterSelected(it)
                )
            }
        )
    }
}

@Composable
private fun AttendanceLoadingScreen(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier,
        contentAlignment = Alignment.Center
    ) {
        CircularProgressIndicator()
    }
}

@Composable
private fun AttendanceErrorScreen(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier,
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = "Something went wrong!"
        )
    }
}