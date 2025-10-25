package com.gopal.attendancetrackersimple.presentation.home_screen.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.gopal.attendancetrackersimple.R
import com.gopal.attendancetrackersimple.presentation.home_screen.HomeViewModel
import com.gopal.attendancetrackersimple.presentation.home_screen.HomeViewModel.HomeUIState.CardState
import com.gopal.attendancetrackersimple.util.ANIMATION_DURATION
import com.gopal.attendancetrackersimple.util.CARD_ELEVATION
import com.gopal.attendancetrackersimple.util.CARD_SHAPE
import com.gopal.attendancetrackersimple.util.SIZE_16
import com.gopal.attendancetrackersimple.util.SIZE_32
import com.gopal.attendancetrackersimple.util.SIZE_4

@Preview
@Composable
private fun SwitchToRotateCardPrev() {
    val homeUIState = remember { mutableStateOf(HomeViewModel.HomeUIState.DEFAULT) }
    SwitchToRotateCard(
        onToggleChange = {
            homeUIState.value = homeUIState.value.copy(cardState = it)
        },
        homeUIState = homeUIState.value,
        modifier = Modifier.fillMaxSize(),
    )
}

/**
 * Displays a card that can be rotated between monthly overview and details.
 * Handles animation, card state, and toggle switch.
 *
 * @param onToggleChange Callback when the toggle switch changes state.
 * @param homeUIState The UI state containing attendance and card data.
 * @param modifier Modifier for styling and layout.
 */
@Composable
fun SwitchToRotateCard(
    onToggleChange: (CardState) -> Unit,
    homeUIState: HomeViewModel.HomeUIState,
    modifier: Modifier = Modifier,
) {
    val cardState: CardState = homeUIState.cardState
    var isAnimating by remember { mutableStateOf(false) }
    val rotationY = remember { Animatable(0f) }
    val isChecked = cardState == CardState.MonthlyOverview

    LaunchedEffect(cardState) {
        isAnimating = true
        val targetRotation = if (isChecked) 0f else 180f
        rotationY.animateTo(
            targetRotation,
            animationSpec = tween(durationMillis = ANIMATION_DURATION)
        )
        isAnimating = false
    }

    BoxWithConstraints(
        modifier = modifier,
        contentAlignment = Alignment.Center
    ) {
        val cardSize = this.maxWidth * 0.94f
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(colorResource(R.color.screen_bg)),
            verticalArrangement = Arrangement.spacedBy(SIZE_16, Alignment.Top),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            MonthlyStatsText(
                monthName = homeUIState.monthHeader,
                totalWorkingDays = homeUIState.effectiveNumberOfWorkingDays,
                officeDays = homeUIState.numberOfWorkedDays,
                workFromHomeDays = homeUIState.numberOfWfhDays,
                leaveDays = homeUIState.numberOfLeaveDays,
                modifier = Modifier.fillMaxWidth().padding(start = SIZE_16)
            )
            Card(
                modifier = Modifier
                    .size(cardSize)
                    .graphicsLayer {
                        this.rotationY = rotationY.value
                        cameraDistance = 12 * density
                    }
                    .addElevationInDarkMode,
                shape = CARD_SHAPE,
                elevation = CardDefaults.cardElevation(CARD_ELEVATION),
                colors = CardDefaults.cardColors(
                    containerColor = colorResource(R.color.screen_bg)
                )
            ) {
                val contentModifier = Modifier
                    .fillMaxSize()

                if (rotationY.value <= 90f) {
                    MonthlyOverviewCard(
                        homeUIState = homeUIState,
                        modifier = contentModifier
                    )
                } else {
                    MonthlyDetailsCard(
                        homeUIState = homeUIState,
                        modifier = contentModifier.graphicsLayer { scaleX = -1f }
                    )
                }
            }

            ToggleToSwitchRow(
                isChecked = isChecked,
                isAnimating = isAnimating,
                onToggleChange = onToggleChange,
            )
        }
    }
}

/**
 * Row containing the toggle switch and labels for monthly details and overview.
 *
 * @param isChecked Whether the toggle is checked (overview selected).
 * @param isAnimating Whether the card is currently animating.
 * @param onToggleChange Callback when the toggle changes state.
 * @param animationDuration Duration of the toggle animation in milliseconds.
 */
@Composable
private fun ToggleToSwitchRow(
    isChecked: Boolean,
    isAnimating: Boolean,
    onToggleChange: (CardState) -> Unit,
    animationDuration: Int = ANIMATION_DURATION
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically
    )
    {
        val textStyle =
            MaterialTheme.typography.bodyMedium.copy(color = colorResource(R.color.primary_text))
        Text(
            text = stringResource(R.string.monthly_details),
            style = textStyle
        )

        CustomToggleSwitch(
            checked = isChecked,
            onCheckedChange = {
                if (!isAnimating) {
                    val newState: CardState =
                        (if (it) CardState.MonthlyOverview else CardState.MonthlyDetails)
                    onToggleChange(newState)
                }
            },
            enabled = !isAnimating,
            defaults = CustomToggleSwitchDefaults(
                colors = CustomToggleSwitchColors(
                    checkedTrackColor = colorResource(id = R.color.toggle_checked_track),
                    uncheckedTrackColor = colorResource(id = R.color.toggle_unchecked_track),
                    checkedThumbColor = colorResource(id = R.color.toggle_checked_thumb),
                    uncheckedThumbColor = colorResource(id = R.color.toggle_unchecked_thumb),
                    iconTint = colorResource(id = R.color.toggle_icon_tint)
                ),
                elevation = SIZE_4,
                animationDuration = animationDuration,
                thumbSize = SIZE_32
            )
        )

        Text(
            text = stringResource(R.string.monthly_overview),
            style = textStyle
        )
    }
}

/**
 * Displays the monthly overview card content.
 *
 * @param homeUIState The UI state containing attendance summary data.
 * @param modifier Modifier for styling and layout.
 */
@Composable
private fun MonthlyOverviewCard(
    homeUIState: HomeViewModel.HomeUIState,
    modifier: Modifier = Modifier,
) {
    MonthlyOverviewCardContent(
        daysAttended = homeUIState.numberOfWorkedDays,
        targetDays = homeUIState.effectiveNumberOfWorkingDays,
        percentage = homeUIState.percentage,
        statusMessage = homeUIState.statusMessage,
        modifier = modifier
    )
}

/**
 * Displays the monthly details card content.
 *
 * @param homeUIState The UI state containing attendance details data.
 * @param modifier Modifier for styling and layout.
 */
@Composable
private fun MonthlyDetailsCard(
    homeUIState: HomeViewModel.HomeUIState,
    modifier: Modifier = Modifier,
) {
    MonthlyDetailsCardContent(
        monthHeader = homeUIState.monthHeader,
        days = homeUIState.attendanceDays,
        todayDate = homeUIState.todayDate,
        modifier = modifier
    )
}

private val Modifier.addElevationInDarkMode: Modifier
    @Composable
    get() = if (isSystemInDarkTheme()) {
        val elevationColor = colorResource(id = R.color.card_shadow_color)
        this.shadow(
            elevation = CARD_ELEVATION,
            shape = CARD_SHAPE,
            ambientColor = elevationColor,
            spotColor = elevationColor
        )
    } else {
        this
    }