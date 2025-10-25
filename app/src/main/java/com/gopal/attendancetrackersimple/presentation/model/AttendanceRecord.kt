package com.gopal.attendancetrackersimple.presentation.model

import kotlinx.datetime.LocalDate

data class AttendanceRecord(
    val date: LocalDate,
    val attendanceStatus: AttendanceStatus,
    val isEditable: Boolean
) {
    companion object {
        val DEFAULT = AttendanceRecord(
            date = LocalDate(2025, 8, 16),
            attendanceStatus = AttendanceStatus.PRESENT,
            isEditable = true
        )
    }
}
