package com.gopal.attendancetrackersimple.presentation.home_screen.components

import android.content.res.Configuration
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import com.gopal.attendancetrackersimple.util.SIZE_8
import com.gopal.attendancetrackersimple.util.statusTextColor

@Preview(showBackground = true, name = "Good Status")
@Composable
private fun AttendanceStatusTextPrevGood() {
    val percentage = 100f
    val message = "You've completed $percentage% of your required office attendance this month."
    AttendanceStatusText(
        percentage = percentage,
        message = message
    )
}

@Preview(showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES, name = "Good Status - Dark Mode")
@Composable
private fun AttendanceStatusTextPrevGoodDark() {
    val percentage = 100f
    val message = "You've completed $percentage% of your required office attendance this month."
    AttendanceStatusText(
        percentage = percentage,
        message = message
    )
}

@Preview(showBackground = true, name = "Warn Status")
@Composable
private fun AttendanceStatusTextPrevWarn() {
    val percentage = 70f
    val message = "You've completed $percentage% of your required office attendance this month."
    AttendanceStatusText(
        percentage = percentage,
        message = message
    )
}

@Preview(showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES, name = "Warn Status - Dark Mode")
@Composable
private fun AttendanceStatusTextPrevWarnDark() {
    val percentage = 70f
    val message = "You've completed $percentage% of your required office attendance this month."
    AttendanceStatusText(
        percentage = percentage,
        message = message
    )
}

@Preview(showBackground = true, name = "Low Status")
@Composable
private fun AttendanceStatusTextPrevLow() {
    val percentage = 50f
    val message = "You've completed $percentage% of your required office attendance this month."
    AttendanceStatusText(
        percentage = percentage,
        message = message
    )
}

@Preview(showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES, name = "Low Status - Dark Mode")
@Composable
private fun AttendanceStatusTextPrevLowDark() {
    val percentage = 50f
    val message = "You've completed $percentage% of your required office attendance this month."
    AttendanceStatusText(
        percentage = percentage,
        message = message
    )
}

/**
 * Displays a status message for attendance, colored based on the percentage value.
 *
 * @param percentage The attendance percentage for the current month.
 * @param message The status message to display.
 * @param modifier Modifier for styling and layout.
 */
@Composable
fun AttendanceStatusText(
    percentage: Float,
    message: String,
    modifier: Modifier = Modifier
) {

    Text(
        text = message,
        style = MaterialTheme.typography.bodyLarge
            .copy(color = statusTextColor(percentage)),
        textAlign = TextAlign.Center,
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = SIZE_8)
    )
}
