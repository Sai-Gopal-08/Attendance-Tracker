package com.gopal.attendancetrackersimple.presentation.attendance_history_screen.components

import android.content.res.Configuration
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.gopal.attendancetrackersimple.R
import com.gopal.attendancetrackersimple.presentation.attendance_history_screen.HistoryViewModel
import com.gopal.attendancetrackersimple.presentation.model.AttendanceFilter.FilterSectionType
import com.gopal.attendancetrackersimple.presentation.model.AttendanceRecord
import com.gopal.attendancetrackersimple.presentation.model.MonthlyAttendanceData
import com.gopal.attendancetrackersimple.util.SIZE_16
import com.gopal.attendancetrackersimple.util.SIZE_32
import com.gopal.attendancetrackersimple.util.TOTAL_PAGES
import com.gopal.attendancetrackersimple.util.getKotlinLocalDate
import com.gopal.attendancetrackersimple.util.getNavIconTintColor
import kotlinx.coroutines.launch
import kotlinx.datetime.LocalDate

@Preview(showBackground = true)
@Composable
private fun AttendanceRecordHorizontalPagerPrev() {
    var currentYear by remember { mutableIntStateOf(2025) }
    val todayDate = getKotlinLocalDate()

    AttendanceRecordHorizontalPager(
        onSwipeToEdit = {},
        currentYear = currentYear,
        associatedMonthlyAttendanceDataList = MonthlyAttendanceData.getSampleDataForPager(currentYear),
        onGoToNextYearButtonClick = {
            currentYear += 1
        },
        onGoToPreviousYearButtonClick = {
            currentYear -= 1
        },
        todayDate = todayDate,
        yearsBack = TOTAL_PAGES,
        isNextButtonEnabled = currentYear < 2025,
        isPreviousButtonEnabled = currentYear > (2025 - TOTAL_PAGES),
        selectedFilter = FilterSectionType.Present,
        onFilterSelected = {},
        modifier = Modifier
            .fillMaxSize()
            .offset(y = 100.dp)
    )
}

@Preview(
    showBackground = true,
    uiMode = Configuration.UI_MODE_NIGHT_YES,
    name = "Dark Mode"
)
@Composable
private fun AttendanceRecordHorizontalPagerPrevDark() {
    var currentYear by remember { mutableIntStateOf(2025) }
    val todayDate = getKotlinLocalDate()
    AttendanceRecordHorizontalPager(
        onSwipeToEdit = {},
        currentYear = currentYear,
        associatedMonthlyAttendanceDataList = MonthlyAttendanceData.getSampleDataForPager(currentYear),
        onGoToNextYearButtonClick = {
            currentYear += 1
        },
        onGoToPreviousYearButtonClick = {
            currentYear -= 1
        },
        todayDate = todayDate,
        isNextButtonEnabled = currentYear < 2025,
        isPreviousButtonEnabled = currentYear > (2025 - TOTAL_PAGES),
        yearsBack = TOTAL_PAGES,
        selectedFilter = FilterSectionType.All,
        onFilterSelected = {},
        modifier = Modifier
            .fillMaxSize()
            .offset(y = 100.dp)
    )
}

/**
 * Displays a year-based attendance record pager for viewing and navigating attendance history.
 *
 * The pager shows attendance data for each year, with navigation buttons to move between years.
 * User cannot swipe horizontally; navigation is strictly via previous/next year buttons. The pager
 * displays a list of monthly attendance data for the selected year, and supports filtering and editing
 * attendance records. The component is customizable via modifier and supports enabling/disabling navigation
 * buttons based on the current year.
 *
 * @param onSwipeToEdit Callback invoked when a record is swiped for editing.
 * @param onGoToPreviousYearButtonClick Callback for previous year navigation.
 * @param onGoToNextYearButtonClick Callback for next year navigation.
 * @param onFilterSelected Callback for filter selection changes.
 * @param selectedFilter The currently selected attendance filter.
 * @param todayDate The current date, used for highlighting and logic.
 * @param currentYear The year currently displayed in the pager.
 * @param yearsBack The number of years to display in the pager.
 * @param isNextButtonEnabled Whether the next year button is enabled.
 * @param isPreviousButtonEnabled Whether the previous year button is enabled.
 * @param associatedMonthlyAttendanceDataList List of monthly attendance data for the current year.
 * @param modifier Modifier for styling and layout.
 */
@Composable
fun AttendanceRecordHorizontalPager(
    onSwipeToEdit: (AttendanceRecord) -> Unit,
    onGoToPreviousYearButtonClick: () -> Unit,
    onGoToNextYearButtonClick: () -> Unit,
    onFilterSelected: (FilterSectionType) -> Unit,
    selectedFilter: FilterSectionType,
    todayDate: LocalDate,
    currentYear: Int,
    yearsBack: Int,
    isNextButtonEnabled: Boolean,
    isPreviousButtonEnabled: Boolean,
    associatedMonthlyAttendanceDataList: List<MonthlyAttendanceData>,
    modifier: Modifier = Modifier,
    emptyState: HistoryViewModel.HistoryScreenUIStateV2.EmptyState? = null,
) {
    val backgroundColor = colorResource(id = R.color.screen_bg)

    val initialPage = yearsBack // Start on the current year
    val pagerState = rememberPagerState(
        initialPage = initialPage,
        pageCount = { yearsBack }
    )
    val coroutineScope = rememberCoroutineScope()

    Column(
        modifier = modifier.background(backgroundColor),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        NavigationButtons(
            onGoToPreviousYearButtonClick = {
                coroutineScope.launch {
                    if (isPreviousButtonEnabled) {
                        onGoToPreviousYearButtonClick()
                        pagerState.scrollToPage(pagerState.currentPage - 1)
                    }
                }
            },
            onGoToNextYearButtonClick = {
                coroutineScope.launch {
                    if (isNextButtonEnabled) {
                        onGoToNextYearButtonClick()
                        pagerState.scrollToPage(pagerState.currentPage + 1)
                    }
                }
            },
            currentYear = currentYear,
            isPreviousButtonEnabled = isPreviousButtonEnabled,
            isNextButtonEnabled = isNextButtonEnabled
        )

        HistoryFilterSection(
            selectedFilter = selectedFilter,
            onFilterSelected = onFilterSelected,
        )

        emptyState?.let {
            EmptyStateScreen(
                customIconType = it.customIconType,
                mainTitle = it.mainTitle,
                tipText = it.tipText,
                modifier = Modifier.fillMaxSize()
            )
        } ?: HorizontalPager(
            state = pagerState,
            userScrollEnabled = false,
            modifier = Modifier
        ) { pageIndex ->
            AttendanceRecordListView(
                onSwipeToEdit = onSwipeToEdit,
                todayDate = todayDate,
                monthlyAttendanceDataList = associatedMonthlyAttendanceDataList,
                modifier = Modifier.fillMaxSize()
            )
        }
    }
}

@Composable
private fun NavigationButtons(
    onGoToPreviousYearButtonClick: () -> Unit,
    onGoToNextYearButtonClick: () -> Unit,
    currentYear: Int,
    isPreviousButtonEnabled: Boolean,
    isNextButtonEnabled: Boolean,
    modifier: Modifier = Modifier
) {
    val yearTextColor = colorResource(id = R.color.primary_text)
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = SIZE_16),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        val iconButtonSizeModifier = Modifier.size(SIZE_32)

        IconButton(
            enabled = isPreviousButtonEnabled,
            onClick = onGoToPreviousYearButtonClick
        ) {
            Icon(
                modifier = iconButtonSizeModifier,
                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = stringResource(id = R.string.previous_year_iconButton_description),
                tint = getNavIconTintColor(isPreviousButtonEnabled)
            )
        }

        Text(
            text = currentYear.toString(),
            style = MaterialTheme.typography.headlineMedium,
            color = yearTextColor
        )

        IconButton(
            enabled = isNextButtonEnabled,
            onClick = onGoToNextYearButtonClick
        ) {
            Icon(
                modifier = iconButtonSizeModifier,
                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                contentDescription = stringResource(id = R.string.next_year_iconButton_description),
                tint = getNavIconTintColor(isNextButtonEnabled)
            )
        }
    }
}
