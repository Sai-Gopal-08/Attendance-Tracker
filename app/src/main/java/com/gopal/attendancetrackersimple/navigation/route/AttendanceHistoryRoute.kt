package com.gopal.attendancetrackersimple.navigation.route

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import com.gopal.attendancetrackersimple.presentation.attendance_history_screen.AttendanceHistoryScreen
import com.gopal.attendancetrackersimple.presentation.attendance_history_screen.HistoryViewModel

@Composable
fun AttendanceHistoryRoute(
    attendanceHistoryVM: HistoryViewModel
) {
    val uiState = attendanceHistoryVM.uiState.collectAsState()
    AttendanceHistoryScreen(
        onEditModalUserAction = attendanceHistoryVM::handleEditModalAction,
        onUserAction = attendanceHistoryVM::handleUserAction,
        historyScreenUIState = uiState.value,
    )
}