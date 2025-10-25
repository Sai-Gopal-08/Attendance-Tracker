package com.gopal.attendancetrackersimple.presentation.home_screen.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import com.gopal.attendancetrackersimple.R
import com.gopal.attendancetrackersimple.util.SIZE_16
import com.gopal.attendancetrackersimple.util.SIZE_4

@Composable
fun MonthlyStatsText(
    monthName: String,
    totalWorkingDays: Int,
    officeDays: Int,
    workFromHomeDays: Int,
    leaveDays: Int,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(colorResource(R.color.screen_bg)),
        horizontalAlignment = Alignment.Start,
        verticalArrangement = Arrangement.spacedBy(SIZE_4, Alignment.Top)
    ) {
        MonthlyStatItem(
            text = stringResource(
                R.string.monthly_stats_working_days,
                monthName,
                totalWorkingDays
            ),
        )
        MonthlyStatItem(
            text = stringResource(
                R.string.monthly_stats_worked_days,
                monthName,
                officeDays
            ),
            textColor = colorResource(R.color.status_present)
        )
        MonthlyStatItem(
            text = stringResource(
                R.string.monthly_stats_wfh_days,
                monthName,
                workFromHomeDays
            ),
            textColor = colorResource(R.color.status_wfh)
        )
        MonthlyStatItem(
            text = stringResource(
                R.string.monthly_stats_leave_days,
                monthName,
                leaveDays
            ),
            textColor = colorResource(R.color.status_leave)
        )
    }
}

@Composable
private fun MonthlyStatItem(
    text: String,
    modifier: Modifier = Modifier,
    textColor: Color = colorResource(R.color.primary_text)
) {
    Text(
        modifier = modifier,
        text = text,
        style = androidx.compose.material3.MaterialTheme.typography.bodyMedium
            .copy(
                color = textColor, textAlign = TextAlign.Start
            )
    )
}

@Preview(showBackground = true)
@Composable
private fun MonthlyStatsTextPreview() {
    MonthlyStatsText(
        modifier = Modifier.padding(SIZE_16),
        monthName = "October",
        totalWorkingDays = 22,
        officeDays = 10,
        workFromHomeDays = 8,
        leaveDays = 4
    )
}

@Preview(showBackground = true, uiMode = android.content.res.Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun MonthlyStatsTextDarkPreview() {
    MonthlyStatsText(
        modifier = Modifier.padding(SIZE_16),
        monthName = "October",
        totalWorkingDays = 22,
        officeDays = 10,
        workFromHomeDays = 8,
        leaveDays = 4
    )
}