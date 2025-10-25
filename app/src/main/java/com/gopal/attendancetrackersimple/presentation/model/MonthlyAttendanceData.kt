package com.gopal.attendancetrackersimple.presentation.model

import com.gopal.attendancetrackersimple.util.titleCase
import kotlinx.datetime.LocalDate
import kotlin.random.Random

data class MonthlyAttendanceData(
    val header: String,
    val data: List<AttendanceRecord>
) {
    companion object {
        val DEFAULT = MonthlyAttendanceData(
            header = "July 2025",
            data = (1..15).map { day ->
                AttendanceRecord.DEFAULT.copy(date = LocalDate(2025, 7, day))
            }
        )

        fun getSampleDataForPager(currentYear: Int) = List(12) { monthIndex ->
            val monthName = LocalDate(currentYear, monthIndex + 1, 1).month.name
            val allStatuses = AttendanceStatus.entries
            MonthlyAttendanceData(
                header = "${monthName.titleCase()} Month $currentYear",
                data = List(28) { dayIndex ->
                    AttendanceRecord(
                        date = LocalDate(currentYear, monthIndex + 1, dayIndex + 1),
                        attendanceStatus = allStatuses[Random.nextInt(allStatuses.size)],
                        isEditable = true
                    )
                }
            )
        }
    }
}