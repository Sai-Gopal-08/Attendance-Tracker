package com.gopal.attendancetrackersimple.presentation.home_screen.components

import android.content.res.Configuration
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import com.gopal.attendancetrackersimple.R
import com.gopal.attendancetrackersimple.util.PIE_ANIMATION_DURATION
import com.gopal.attendancetrackersimple.util.PIE_INNER_RADIUS_DP
import com.gopal.attendancetrackersimple.util.PIE_OUTER_RADIUS_DP
import com.gopal.attendancetrackersimple.util.PIE_STROKE_WIDTH_DP
import com.gopal.attendancetrackersimple.util.dpToPx
import com.gopal.attendancetrackersimple.util.getPieChartProgressColor

@Preview(showBackground = true)
@Composable
private fun AttendancePieChartPrev() {
    AttendancePieChart(
        modifier = Modifier.fillMaxSize(),
        daysAttended = 17,
        targetDays = 20
    )
}

@Preview(
    showBackground = true,
    uiMode = Configuration.UI_MODE_NIGHT_YES,
    name = "Dark Mode"
)
@Composable
private fun AttendancePieChartPreviewDarkMode() {
    AttendancePieChart(
        modifier = Modifier.fillMaxSize(),
        daysAttended = 17,
        targetDays = 20
    )
}

/**
 * Displays a pie chart representing attendance progress for the month.
 * Animates the progress and shows attended/target days.
 *
 * @param daysAttended Number of days attended in the month.
 * @param targetDays Target number of days to attend in the month.
 * @param modifier Modifier for styling and layout.
 * @param strokeWidth Stroke width of the pie chart.
 * @param outerCircleRadius Outer radius of the pie chart.
 * @param innerCircleRadius Inner radius of the pie chart.
 * @param backgroundCircleColor Color of the background circle.
 * @param innerCircleColor Color of the inner circle.
 * @param progressColor Color of the progress arc.
 * @param animationDuration Duration of the progress animation in milliseconds.
 */
@Composable
fun AttendancePieChart(
    daysAttended: Int,
    targetDays: Int,
    modifier: Modifier = Modifier,
    strokeWidth: Dp = PIE_STROKE_WIDTH_DP,
    outerCircleRadius: Dp = PIE_OUTER_RADIUS_DP,
    innerCircleRadius: Dp = PIE_INNER_RADIUS_DP,
    backgroundCircleColor: Color = colorResource(id = R.color.pie_bg),
    innerCircleColor: Color = colorResource(id = R.color.pie_inner_circle),
    progressColor: Color = getPieChartProgressColor(daysAttended, targetDays),
    animationDuration: Int = PIE_ANIMATION_DURATION
) {
    val percentage = remember(daysAttended, targetDays) {
        if (targetDays == 0) 0f else (daysAttended.toFloat() / targetDays.toFloat()) * 100f
    }

    val animatedPercentage = remember { Animatable(0f) }

    LaunchedEffect(percentage) {
        animatedPercentage.animateTo(
            targetValue = percentage,
            animationSpec = tween(durationMillis = animationDuration)
        )
    }

    // Convert Dp to Px
    val outerRadiusPx = outerCircleRadius.dpToPx()
    val innerRadiusPx = innerCircleRadius.dpToPx()
    val strokePx = strokeWidth.dpToPx()

    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.size(outerCircleRadius * 2)) {
            val arcPadding = strokePx / 2f
            val arcRadius = outerRadiusPx - arcPadding

            // Background Circle
            drawCircle(color = backgroundCircleColor, radius = outerRadiusPx, center = center)

            // Progress Arc
            drawArc(
                color = progressColor,
                startAngle = -90f,
                sweepAngle = (animatedPercentage.value / 100f) * 360f,
                useCenter = false,
                style = Stroke(width = strokePx, cap = StrokeCap.Round),
                size = Size(arcRadius * 2, arcRadius * 2),
                topLeft = Offset(center.x - arcRadius, center.y - arcRadius)
            )

            // Inner Circle
            drawCircle(color = innerCircleColor, radius = innerRadiusPx, center = center)
        }

        // Center Label
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = "$daysAttended / $targetDays",
                style = MaterialTheme.typography.titleLarge.copy(color = colorResource(R.color.pie_text_primary))
            )
            Text(
                text = stringResource(R.string.days),
                style = MaterialTheme.typography.bodyLarge.copy(color = colorResource(R.color.pie_text_secondary)),
            )
        }
    }
}
