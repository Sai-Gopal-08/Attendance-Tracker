package com.gopal.attendancetrackersimple.presentation.attendance_history_screen.components

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import com.gopal.attendancetrackersimple.R
import com.gopal.attendancetrackersimple.presentation.model.AttendanceRecord
import com.gopal.attendancetrackersimple.presentation.model.MonthlyAttendanceData
import com.gopal.attendancetrackersimple.util.SIZE_12
import com.gopal.attendancetrackersimple.util.SIZE_16
import com.gopal.attendancetrackersimple.util.SIZE_4
import com.gopal.attendancetrackersimple.util.SIZE_8
import com.gopal.attendancetrackersimple.util.getKotlinLocalDate
import kotlinx.datetime.LocalDate

@Preview(showBackground = true)
@Composable
private fun AttendanceRecordListViewPrev() {
    val todayDate = getKotlinLocalDate()
    AttendanceRecordListView(
        todayDate = todayDate,
        monthlyAttendanceDataList = listOf(
            MonthlyAttendanceData.DEFAULT,
            MonthlyAttendanceData.DEFAULT.copy(header = "August 2025"),
            MonthlyAttendanceData.DEFAULT.copy(header = "September 2025")
        ),
        onSwipeToEdit = {},
        modifier = Modifier
            .fillMaxSize()
            .padding(vertical = SIZE_16)
    )
}

@Preview(
    showBackground = true,
    uiMode = android.content.res.Configuration.UI_MODE_NIGHT_YES,
    name = "Attendance Record List View (Dark Mode)"
)
@Composable
private fun AttendanceRecordListViewPrevDark() {
    val todayDate = getKotlinLocalDate()
    AttendanceRecordListView(
        todayDate = todayDate,
        monthlyAttendanceDataList = listOf(
            MonthlyAttendanceData.DEFAULT,
            MonthlyAttendanceData.DEFAULT.copy(header = "August 2025"),
            MonthlyAttendanceData.DEFAULT.copy(header = "September 2025")
        ),
        onSwipeToEdit = {},
        modifier = Modifier
            .fillMaxSize()
            .padding(vertical = SIZE_16)
    )
}

/**
 * Displays a vertical list of monthly attendance records, with sticky headers for each month.
 * Each month section is headed by its formatted month-year string, and each record is swipeable for edit.
 *
 * @param monthlyAttendanceDataList List of [MonthlyAttendanceData] to display, each with a header and records.
 * @param modifier Modifier for styling and layout.
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun AttendanceRecordListView(
    onSwipeToEdit: (AttendanceRecord) -> Unit,
    todayDate: LocalDate,
    monthlyAttendanceDataList: List<MonthlyAttendanceData>,
    modifier: Modifier = Modifier
) {
    val lazyListState = rememberLazyListState()

    LazyColumn(
        modifier = modifier,
        state = lazyListState,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        monthlyAttendanceDataList.forEach { monthData ->
            stickyHeader {
                SimpleMonthHeader(formattedMonthYear = monthData.header)
            }

            items(
                items = monthData.data,
                key = { it.date.toString() }
            ) { attendanceRecord ->
                SwipeableAttendanceRecordItem(
                    isDateToday = attendanceRecord.date == todayDate,
                    attendanceRecord = attendanceRecord,
                    onSwipeToEdit = onSwipeToEdit,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

@Composable
private fun SimpleMonthHeader(
    formattedMonthYear: String,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = SIZE_16, vertical = SIZE_8),
        elevation = CardDefaults.cardElevation(defaultElevation = SIZE_4),
        colors = CardDefaults.cardColors(
            containerColor = colorResource(id = R.color.sticky_header_bg)
        ),
        shape = MaterialTheme.shapes.medium
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(SIZE_12),
        ) {
            Text(
                text = formattedMonthYear,
                style = MaterialTheme.typography.headlineMedium.copy(
                    fontWeight = FontWeight.Bold,
                    color = colorResource(id = R.color.sticky_header_text),
                    textAlign = TextAlign.Start
                )
            )
        }
    }
}