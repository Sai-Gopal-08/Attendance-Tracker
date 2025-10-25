package com.gopal.attendancetrackersimple.presentation.home_screen.components

import android.content.res.Configuration
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.tooling.preview.Preview
import com.gopal.attendancetrackersimple.R
import com.gopal.attendancetrackersimple.util.SIZE_12

/**
 * Preview for MonthlyOverviewCardContent composable.
 * Used for design validation in the IDE.
 */
@Preview(showBackground = true)
@Composable
private fun MonthlyOverviewCardContentPrev() {
    MonthlyOverviewCardContent(
        daysAttended = 17,
        targetDays = 20,
        percentage = 90f,
        statusMessage = "You've completed 90% of your required office attendance this month.",
        modifier = Modifier.fillMaxSize()
    )
}

/**
 * Preview for MonthlyOverviewCardContent composable in dark mode.
 * Used for design validation in the IDE.
 */
@Preview(
    showBackground = true,
    uiMode = Configuration.UI_MODE_NIGHT_YES,
    name = "Dark Mode"
)
@Composable
private fun MonthlyOverviewCardContentPrevDark() {
    MonthlyOverviewCardContent(
        daysAttended = 17,
        targetDays = 20,
        percentage = 90f,
        statusMessage = "You've completed 90% of your required office attendance this month.",
        modifier = Modifier.fillMaxSize()
    )
}

/**
 * Displays the monthly overview card content, including attendance pie chart and status text.
 *
 * @param daysAttended Number of days attended in the month.
 * @param targetDays Target number of days to attend in the month.
 * @param percentage Attendance percentage for the month.
 * @param statusMessage Status message to display below the pie chart.
 * @param modifier Modifier for styling and layout.
 */
@Composable
fun MonthlyOverviewCardContent(
    daysAttended: Int,
    targetDays: Int,
    percentage: Float,
    statusMessage: String,
    modifier: Modifier = Modifier
) {
    val backgroundColor = colorResource(id = R.color.screen_bg)
    Column(
        modifier = modifier.background(backgroundColor),
        verticalArrangement = Arrangement.spacedBy(SIZE_12, Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        AttendancePieChart(
            daysAttended = daysAttended,
            targetDays = targetDays,
        )

        AttendanceStatusText(
            percentage = percentage,
            message = statusMessage
        )
    }

}