package com.gopal.attendancetrackersimple.util

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.colorResource
import com.gopal.attendancetrackersimple.R
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import kotlin.time.Clock
import kotlin.time.ExperimentalTime

private typealias daysAttended = Int
private typealias targetDays = Int

val getPieChartProgressColor: @Composable (daysAttended, targetDays) -> Color
    get() = { attended, target ->
        val percentage = calculatePercentage(attended, target)
        when {
            percentage >= 100 -> colorResource(id = R.color.progress_good)
            percentage >= 50 -> colorResource(id = R.color.progress_warn)
            else -> colorResource(id = R.color.progress_low)
        }
    }

val calculatePercentage: (attended: Int, target: Int) -> Int = { attended, target ->
    if (target == 0) 0 else ((attended.toFloat() / target.toFloat()) * 100).toInt()
}

private typealias percentage = Float
val statusTextColor: @Composable (percentage) -> Color
    get() = { percentage ->
        when {
            percentage >= 100f -> colorResource(id = R.color.progress_text_good)
            percentage >= 60f  -> colorResource(id = R.color.progress_text_warn)
            else              -> colorResource(id = R.color.progress_text_low)
        }
    }

@OptIn(ExperimentalTime::class)
fun getToday() = Clock.System.now().toLocalDateTime(TimeZone.currentSystemDefault())

fun getKotlinLocalDate(): LocalDate {
    val now = getToday()
    return LocalDate(year = now.year, month = now.month, day = now.day)
}

@Composable
fun getNavIconTintColor(isEnabled: Boolean): Color {
    val tintColor = colorResource(id = R.color.primary_text)
    return if (isEnabled) {
        tintColor
    } else {
        tintColor.copy(alpha = 0.5f)
    }
}