package com.gopal.attendancetrackersimple.presentation.home_screen.components


import android.content.res.Configuration
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import com.gopal.attendancetrackersimple.R
import com.gopal.attendancetrackersimple.presentation.model.AttendanceRecord
import com.gopal.attendancetrackersimple.presentation.model.AttendanceStatus
import com.gopal.attendancetrackersimple.util.DAY_CELL_CIRCLE_SIZE
import com.gopal.attendancetrackersimple.util.DAY_CELL_DATE_TEXT_SIZE
import com.gopal.attendancetrackersimple.util.DAY_CELL_DAY_TEXT_SIZE
import com.gopal.attendancetrackersimple.util.DAY_CELL_HEIGHT
import com.gopal.attendancetrackersimple.util.SIZE_16
import com.gopal.attendancetrackersimple.util.SIZE_4
import com.gopal.attendancetrackersimple.util.SIZE_8
import com.gopal.attendancetrackersimple.util.getKotlinLocalDate
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.DayOfWeek
import kotlinx.datetime.LocalDate
import kotlinx.datetime.Month
import kotlinx.datetime.minus
import kotlinx.datetime.plus
import kotlin.random.Random

@Preview(showBackground = true)
@Composable
private fun PreviewMonthAttendanceView() {
    val today = getKotlinLocalDate()
    val month = today.month
    val year = 2025
    val days = generateSampleAttendance(month, year)
    MonthlyDetailsCardContent(todayDate = getKotlinLocalDate(), monthHeader = "${month.name} $year", days = days)
}

@Preview(
    showBackground = true,
    uiMode = Configuration.UI_MODE_NIGHT_YES,
    name = "Dark Mode"
)
@Composable
private fun PreviewMonthAttendanceViewDark() {
    val todayDate = getKotlinLocalDate()
    val month = todayDate.month
    val year = 2025
    val days = generateSampleAttendance(month, year)
    MonthlyDetailsCardContent(todayDate = getKotlinLocalDate(), monthHeader = "${month.name} $year", days = days)
}

@Preview(
    showBackground = true,
    widthDp = 320,
    heightDp = 480,
    name = "Small Screen"
)
@Composable
private fun PreviewMonthAttendanceViewSmallScreen() {
    val todayDate = getKotlinLocalDate()
    val month = todayDate.month
    val year = 2025
    val days = generateSampleAttendance(month, year)
    MonthlyDetailsCardContent(todayDate = todayDate, monthHeader = "${month.name} $year", days = days)
}

/**
 * Displays a grid of attendance records for a given month.
 * Each cell shows the day and attendance status.
 *
 * @param days List of [AttendanceRecord] for the month (should include padding for grid alignment).
 * @param modifier Modifier for styling and layout.
 */
@Composable
fun MonthlyDetailsCardContent(
    todayDate: LocalDate,
    monthHeader: String,
    days: List<AttendanceRecord>,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .padding(SIZE_16)
            .fillMaxWidth(),
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = monthHeader,
            style = MaterialTheme.typography.titleLarge,
            color = colorResource(id = R.color.home_details_card_attendance_text_card),
            modifier = Modifier.padding(bottom = SIZE_8)
        )
        LazyVerticalGrid(
            columns = GridCells.Fixed(7),
            modifier = Modifier.fillMaxWidth(),
            userScrollEnabled = false,
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalArrangement = Arrangement.spacedBy(SIZE_4)
        ) {
            items(
                items = days,
                key = { it.date.toString() }
            ) { day ->
                val isDateToday = day.date == todayDate
                DayCell(
                    isDateToday = isDateToday,
                    attendanceRecord = day,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

@Composable
private fun DayCell(
    isDateToday: Boolean,
    attendanceRecord: AttendanceRecord,
    modifier: Modifier = Modifier
) {
    val color = colorResource(attendanceRecord.attendanceStatus.color)
    val backgroundColor = if (isDateToday) colorResource(R.color.color_date_chip_highlight) else color
    val textColor = colorResource(id = R.color.home_details_card_attendance_text_primary)
    val secondaryTextColor = colorResource(id = R.color.home_details_card_attendance_text_secondary)
    Column(
        modifier = modifier
            .padding(SIZE_4)
            .fillMaxWidth()
            .height(DAY_CELL_HEIGHT),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        HighlightedDayCellContent(
            isDateToday = isDateToday,
            highlightColor = backgroundColor,
            color = color,
            attendanceRecord = attendanceRecord,
            secondaryTextColor = secondaryTextColor,
            textColor = textColor
        )
    }
}

@Composable
private fun HighlightedDayCellContent(
    isDateToday: Boolean,
    highlightColor: Color,
    color: Color,
    attendanceRecord: AttendanceRecord,
    secondaryTextColor: Color,
    textColor: Color
) {
    Box(
        modifier = Modifier.size(DAY_CELL_CIRCLE_SIZE),
        contentAlignment = Alignment.Center
    ) {
        // Outer circle for attendance status
        Box(
            modifier = Modifier
                .matchParentSize()
                .background(if (isDateToday) highlightColor else color, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            // Inner circle for today's highlight
            if (isDateToday) {
                Box(
                    modifier = Modifier
                        .size(DAY_CELL_CIRCLE_SIZE * 0.75f)
                        .background(color, CircleShape),
                    contentAlignment = Alignment.Center
                ) {}
            }
            // Day number text
            Text(
                text = attendanceRecord.date.day.toString(),
                color = if (attendanceRecord.attendanceStatus == AttendanceStatus.WEEKEND) secondaryTextColor else textColor,
                fontWeight = FontWeight.Bold,
                fontSize = DAY_CELL_DATE_TEXT_SIZE
            )
        }
    }
    Text(
        text = attendanceRecord.date.dayOfWeek.name.take(3),
        fontSize = DAY_CELL_DAY_TEXT_SIZE,
        color = if (isDateToday) highlightColor else secondaryTextColor
    )
}

// Generate valid sample data for August 2025
fun generateSampleAttendance(month: Month, year: Int = 2025): List<AttendanceRecord> {
    val days = mutableListOf<AttendanceRecord>()
    var current = LocalDate(year, month, 1)
    val statusesForWeekdays = AttendanceStatus.entries.filter { it != AttendanceStatus.WEEKEND }
    while (current.month == month) {
        val status = when (current.dayOfWeek) {
            DayOfWeek.SATURDAY, DayOfWeek.SUNDAY -> AttendanceStatus.WEEKEND
            else -> statusesForWeekdays[Random.nextInt(statusesForWeekdays.size)]
        }
        days.add(AttendanceRecord(current, status, isEditable = true))
        current = current.plus(1, DateTimeUnit.DAY)
    }
    // Pad start of first week if month doesn't start on Monday
    val firstDayOfWeek = days.first().date.dayOfWeek.ordinal // Monday=0
    if (firstDayOfWeek > 0) {
        repeat(firstDayOfWeek) {
            val padDate = days.first().date.minus(1, DateTimeUnit.DAY)
            days.add(0, AttendanceRecord(padDate, AttendanceStatus.WEEKEND, isEditable = false))
        }
    }
    // Pad end of last week to fill 7 columns
    while (days.size % 7 != 0) {
        val padDate = days.last().date.plus(1, DateTimeUnit.DAY)
        days.add(AttendanceRecord(padDate, AttendanceStatus.WEEKEND, isEditable = false))
    }
    return days
}