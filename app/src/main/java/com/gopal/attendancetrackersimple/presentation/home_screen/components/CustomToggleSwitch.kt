package com.gopal.attendancetrackersimple.presentation.home_screen.components

import androidx.annotation.DrawableRes
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.DateRange
import androidx.compose.material.icons.outlined.Menu
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import com.gopal.attendancetrackersimple.util.SIZE_0
import com.gopal.attendancetrackersimple.util.SIZE_24
import com.gopal.attendancetrackersimple.util.SIZE_32
import com.gopal.attendancetrackersimple.util.SIZE_4
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Preview
@Composable
private fun CustomToggleSwitchPrev() {
    var isChecked by remember { mutableStateOf(false) }
    var isAnimating by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        CustomToggleSwitch(
            checked = isChecked,
            onCheckedChange = {
                scope.launch {
                    isChecked = it
                    isAnimating = true
                    delay(900)
                    isAnimating = false
                }
            },
            enabled = !isAnimating
        )
    }

}

/**
 * A custom animated toggle switch composable with icons, colors, and shape customization.
 * Supports checked/unchecked states, enables/disables, and animated transitions.
 *
 * @param checked Whether the switch is checked (on) or not.
 * @param onCheckedChange Callback invoked when the checked state changes.
 * @param modifier Modifier for styling and layout.
 * @param enabled Whether the switch is enabled for interaction.
 * @param defaults Configuration options for the switch's appearance and behavior. See [CustomToggleSwitchDefaults] for details.
 */
@Composable
fun CustomToggleSwitch(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    defaults: CustomToggleSwitchDefaults = CustomToggleSwitchDefaults(
        colors = defaultCustomToggleSwitchColors(),
        thumbSize = SIZE_32,
        icons = CustomToggleSwitchIcons()
    )
) {
    val animationDuration = defaults.animationDuration ?: 800
    val elevation = defaults.elevation ?: SIZE_0
    val borderWidth = defaults.borderWidth ?: SIZE_0
    val borderColor = defaults.borderColor ?: Color.Transparent
    val trackShape = defaults.trackShape ?: CircleShape
    val colors = defaults.colors
    val switchWidth = defaults.thumbSize * 2
    val switchHeight = defaults.thumbSize + SIZE_4
    val thumbShape = CircleShape

    val trackColor by animateColorAsState(
        targetValue = if (checked) colors.checkedTrackColor else colors.uncheckedTrackColor,
        animationSpec = tween(durationMillis = animationDuration),
        label = "TrackColor"
    )
    val thumbColor by animateColorAsState(
        targetValue = if (checked) colors.checkedThumbColor else colors.uncheckedThumbColor,
        animationSpec = tween(durationMillis = animationDuration),
        label = "ThumbColor"
    )
    val thumbOffset by animateDpAsState(
        targetValue = if (checked) defaults.thumbSize else SIZE_0,
        animationSpec = tween(durationMillis = animationDuration),
        label = "ThumbOffset"
    )

    Box(
        modifier = modifier
            .size(width = switchWidth, height = switchHeight)
            .clip(trackShape)
            .background(trackColor)
            .clickable(enabled = enabled) { onCheckedChange(!checked) },
        contentAlignment = Alignment.CenterStart
    ) {
        Box(
            modifier = Modifier
                .offset(x = thumbOffset)
                .size(defaults.thumbSize)
                .shadow(elevation, thumbShape)
                .clip(thumbShape)
                .background(thumbColor)
                .border(width = borderWidth, color = borderColor, shape = thumbShape),
            contentAlignment = Alignment.Center
        ) {
            defaults.icons?.let {
                CustomToggleIconView(
                    icon = if (checked) it.checkedIcon else it.uncheckedIcon,
                    contentDescription = if (checked) "Front" else "back",
                    modifier = Modifier.size(defaults.thumbSize),
                    tint = colors.iconTint
                )
            }

        }
    }


}

@Composable
private fun CustomToggleIconView(
    icon: CustomToggleIcon,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    tint: Color = Color.Unspecified
) {
    when (icon) {
        is CustomToggleIcon.VectorIcon -> {
            Icon(
                imageVector = icon.imageVector,
                contentDescription = contentDescription,
                modifier = modifier,
                tint = tint
            )
        }
        is CustomToggleIcon.DrawableResourceIcon -> {
            Icon(
                painter = painterResource(id = icon.drawableRes),
                contentDescription = contentDescription,
                modifier = modifier,
                tint = tint
            )
        }

    }

}

/**
 * Configuration options for customizing the appearance and behavior of the CustomToggleSwitch.
 *
 * @property colors Colors for track, thumb, and icon. See [CustomToggleSwitchColors] for details.
 * @property thumbSize Size of the toggle thumb.
 * @property icons Icons for checked and unchecked states. See [CustomToggleSwitchIcons] for details.
 * @property animationDuration Duration of the toggle animation in milliseconds.
 * @property elevation Elevation of the thumb.
 * @property borderColor Color of the thumb border.
 * @property borderWidth Width of the thumb border.
 * @property trackShape Shape of the track background.
 */
data class CustomToggleSwitchDefaults (
    val colors: CustomToggleSwitchColors,
    val thumbSize: Dp = SIZE_24,
    val icons: CustomToggleSwitchIcons? = null,
    val animationDuration: Int? = null,
    val elevation: Dp? = null,
    val borderColor: Color? = null,
    val borderWidth: Dp? = null,
    val trackShape: Shape? = null
)

/**
 * Defines the color scheme for the CustomToggleSwitch.
 *
 * @property checkedTrackColor Track color when checked.
 * @property checkedThumbColor Thumb color when checked.
 * @property uncheckedTrackColor Track color when unchecked.
 * @property uncheckedThumbColor Thumb color when unchecked.
 * @property iconTint Tint color for the icons.
 */
data class CustomToggleSwitchColors(
    val checkedTrackColor: Color,
    val checkedThumbColor: Color,
    val uncheckedTrackColor: Color,
    val uncheckedThumbColor: Color,
    val iconTint: Color
)

/**
 * Holds the icons for checked and unchecked states of the CustomToggleSwitch.
 *
 * @property checkedIcon Icon to display when checked. See [CustomToggleIcon] for details.
 * @property uncheckedIcon Icon to display when unchecked. See [CustomToggleIcon] for details.
 */
data class CustomToggleSwitchIcons(
    val checkedIcon: CustomToggleIcon = CustomToggleIcon.VectorIcon(Icons.Outlined.Menu),
    val uncheckedIcon: CustomToggleIcon = CustomToggleIcon.VectorIcon(Icons.Outlined.DateRange)
)

/**
 * Represents an icon for the CustomToggleSwitch, either as a vector or drawable resource.
 */
sealed class CustomToggleIcon {
    /**
     * Icon represented by an ImageVector.
     * @property imageVector The vector image to use.
     */
    data class VectorIcon(val imageVector: ImageVector): CustomToggleIcon()
    /**
     * Icon represented by a drawable resource ID.
     * @property drawableRes The drawable resource ID to use.
     */
    data class DrawableResourceIcon(@param:DrawableRes val drawableRes: Int): CustomToggleIcon()
}

@Composable
private fun defaultCustomToggleSwitchColors(): CustomToggleSwitchColors {
    return CustomToggleSwitchColors(
        checkedTrackColor = Color.Gray,
        checkedThumbColor = MaterialTheme.colorScheme.primary,
        uncheckedTrackColor = Color.Gray,
        uncheckedThumbColor = MaterialTheme.colorScheme.primary,
        iconTint = Color.Red
    )
}