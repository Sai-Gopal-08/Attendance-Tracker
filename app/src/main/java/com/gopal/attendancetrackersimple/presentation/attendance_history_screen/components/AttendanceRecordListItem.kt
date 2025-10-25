@file:OptIn(ExperimentalTime::class)

package com.gopal.attendancetrackersimple.presentation.attendance_history_screen.components

import android.content.res.Configuration
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.AnimationVector1D
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.gopal.attendancetrackersimple.R
import com.gopal.attendancetrackersimple.presentation.common.CustomIcon
import com.gopal.attendancetrackersimple.presentation.model.AttendanceRecord
import com.gopal.attendancetrackersimple.presentation.model.AttendanceStatus
import com.gopal.attendancetrackersimple.util.SIZE_12
import com.gopal.attendancetrackersimple.util.SIZE_16
import com.gopal.attendancetrackersimple.util.SIZE_4
import com.gopal.attendancetrackersimple.util.SIZE_8
import com.gopal.attendancetrackersimple.util.getToday
import com.gopal.attendancetrackersimple.util.titleCase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.minus
import kotlin.math.roundToInt
import kotlin.time.ExperimentalTime

@Preview(name = "Attendance Item - Present", showBackground = true)
@Composable
private fun Preview_AttendanceRecord_Present() {
    AttendanceRecordListItem(
        attendanceRecord = AttendanceRecord.DEFAULT.copy(
            date = getToday().date
        ),
        isDateToday = true
    )
}

@Preview(name = "Attendance Item - Leave", showBackground = true)
@Composable
private fun Preview_AttendanceRecord_Leave() {
    AttendanceRecordListItem(
        attendanceRecord = AttendanceRecord.DEFAULT.copy(
            date = getToday().date.minus(2, DateTimeUnit.DAY),
            attendanceStatus = AttendanceStatus.LEAVE,
        ),
        isDateToday = false
    )
}

@Preview(name = "Attendance Item - Work From Home", showBackground = true)
@Composable
private fun Preview_AttendanceRecord_WFH() {
    AttendanceRecordListItem(
        attendanceRecord = AttendanceRecord(
            date = getToday().date.minus(4, DateTimeUnit.DAY),
            attendanceStatus = AttendanceStatus.WFH,
            isEditable = true
        ),
        isDateToday = false
    )
}

@Preview(name = "Attendance Item - Weekend", showBackground = true)
@Composable
private fun Preview_AttendanceRecord_Weekend() {
    AttendanceRecordListItem(
        attendanceRecord = AttendanceRecord(
            date = getToday().date.minus(10, DateTimeUnit.DAY),
            attendanceStatus = AttendanceStatus.WEEKEND,
            isEditable = false
        ),
        isDateToday = false
    )
}

@Preview(name = "Attendance Item - Not marked", showBackground = true)
@Composable
private fun Preview_AttendanceRecord_UnMarked() {
    AttendanceRecordListItem(
        attendanceRecord = AttendanceRecord(
            date = getToday().date.minus(10, DateTimeUnit.DAY),
            attendanceStatus = AttendanceStatus.UNMARKED,
            isEditable = false
        ),
        isDateToday = false
    )
}

@Preview(
    name = "Attendance Item - Work From Home (Dark)",
    showBackground = true,
    uiMode = Configuration.UI_MODE_NIGHT_YES
)
@Composable
private fun Preview_AttendanceRecord_WFH_Dark() {
    AttendanceRecordListItem(
        attendanceRecord = AttendanceRecord(
            date = getToday().date,
            attendanceStatus = AttendanceStatus.WFH,
            isEditable = false
        ),
        isDateToday = false,
        modifier = Modifier
    )
}

@Preview(showBackground = true)
@Composable
private fun SwipeToEditListItemPrev() {
    SwipeableAttendanceRecordItem(
        attendanceRecord = AttendanceRecord.DEFAULT,
        onSwipeToEdit = {},
        isDateToday = false,
        modifier = Modifier.padding(top = 200.dp)
    )
}

@Preview(
    showBackground = true,
    uiMode = Configuration.UI_MODE_NIGHT_YES,
    name = "Swipe To Edit List Item (Dark)"
)
@Composable
private fun SwipeToEditListItemPrevDark() {
    SwipeableAttendanceRecordItem(
        attendanceRecord = AttendanceRecord.DEFAULT,
        onSwipeToEdit = {},
        isDateToday = true,
        modifier = Modifier.padding(top = 200.dp)
    )
}

/**
 * Displays an attendance record item that can be swiped to trigger an edit action.
 * Shows an edit icon background when swiping is enabled and handles swipe gestures.
 *
 * @param attendanceRecord The [AttendanceRecord] to display.
 * @param onSwipeToEdit Callback invoked when the item is swiped far enough to trigger edit. The swiped [AttendanceRecord] is passed to this callback.
 * @param modifier Modifier for styling and layout.
 * @param canSwipe Whether the item can be swiped to edit (default: [AttendanceRecord.isEditable]).
 */
@Composable
fun SwipeableAttendanceRecordItem(
    onSwipeToEdit: (AttendanceRecord) -> Unit,
    isDateToday: Boolean,
    attendanceRecord: AttendanceRecord,
    modifier: Modifier = Modifier,
    canSwipe: Boolean = attendanceRecord.isEditable // default behavior
) {
    val offsetX = remember { Animatable(0f) }
    val scope = rememberCoroutineScope()

    var componentWidth by remember { mutableIntStateOf(0) } // in pixels
    val swipeThreshold = componentWidth / 2f

    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = SIZE_8, horizontal = SIZE_4)
            .onGloballyPositioned {
                componentWidth = it.size.width
            }
    ) {
        // Background with Edit icon
        if (canSwipe) {
            EditIcon()
        }

        // Foreground: swipeable content
        Box(
            modifier = Modifier
                .offset { IntOffset(offsetX.value.roundToInt(), 0) }
                .swipeToEditModifier(
                    onSwipeToEdit = {
                        onSwipeToEdit(attendanceRecord)
                    },
                    canSwipe = canSwipe,
                    swipeThreshold = swipeThreshold,
                    offsetX = offsetX,
                    scope = scope
                )
        ) {
            AttendanceRecordListItem(
                attendanceRecord = attendanceRecord,
                isDateToday = isDateToday,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
private fun BoxScope.EditIcon() {
    Box(
        modifier = Modifier
            .matchParentSize()
            .background(colorResource(id = R.color.edit_background))
            .padding(start = SIZE_16),
        contentAlignment = Alignment.CenterStart
    ) {
        Icon(
            imageVector = Icons.Default.Edit,
            contentDescription = stringResource(id = R.string.cd_edit),
            tint = colorResource(id = R.color.edit_icon_color)
        )
    }
}

private suspend fun animateSmoothlyToStart(offsetX: Animatable<Float, AnimationVector1D>) {
    offsetX.animateTo(
        targetValue = 0f,
        animationSpec = tween(
            durationMillis = 350,
            easing = FastOutSlowInEasing
        )
    )
}


@Composable
private fun AttendanceRecordListItem(
    isDateToday: Boolean,
    attendanceRecord: AttendanceRecord,
    modifier: Modifier = Modifier,
) {

    ListItem(
        modifier = modifier,
        colors = ListItemDefaults.colors(
            containerColor = colorResource(R.color.history_screen_background)
        ),
        headlineContent = {
            Text(
                text = attendanceRecord.date.dayOfWeek.name.titleCase(),
                style = MaterialTheme.typography.titleLarge.copy(color = colorResource(id = R.color.color_date_text))
            )
        },
        supportingContent = {
            Text(
                text = stringResource(attendanceRecord.attendanceStatus.label),
                style = MaterialTheme.typography.labelMedium.copy(color = colorResource(id = R.color.color_date_text))
            )
        },
        leadingContent = {
            Row(
                horizontalArrangement = Arrangement.spacedBy(SIZE_8, Alignment.CenterHorizontally),
                verticalAlignment = Alignment.CenterVertically
            ) {
                DateChip(
                    dayOfMonth = attendanceRecord.date.day.toString(),
                    monthShortName = attendanceRecord.date.month.name.take(3),
                    dateChipColor = colorResource(
                        id = if (isDateToday) R.color.color_date_chip_highlight else R.color.color_date_chip_bg
                    )
                )
            }
        },
        trailingContent = {
            CustomIcon(
                tint = colorResource(id = attendanceRecord.attendanceStatus.color),
                customIconType = attendanceRecord.attendanceStatus.icon,
            )
        }
    )
}

@Composable
private fun DateChip(
    dayOfMonth: String,
    monthShortName: String,
    dateChipColor: Color
) {
    Column(
        modifier = Modifier
            .size(64.dp)
            .background(
                color = dateChipColor,
                shape = RoundedCornerShape(size = SIZE_12)
            )
            .padding(horizontal = SIZE_12, vertical = SIZE_4),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        Text(
            text = dayOfMonth,
            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold, fontSize = 30.sp, color = colorResource(id = R.color.color_date_text)),
        )
        Text(
            text = monthShortName,
            style = MaterialTheme.typography.titleMedium.copy(color = colorResource(id = R.color.color_date_text)),
        )
    }
}

private fun Modifier.swipeToEditModifier(
    onSwipeToEdit: () -> Unit,
    canSwipe: Boolean,
    swipeThreshold: Float,
    offsetX: Animatable<Float, AnimationVector1D>,
    scope: CoroutineScope
): Modifier = this.pointerInput(canSwipe) {
    if (canSwipe) {
        detectHorizontalDragGestures(
            onHorizontalDrag = { _, dragAmount ->
                scope.launch {
                    offsetX.snapTo((offsetX.value + dragAmount).coerceAtLeast(0f))
                }
            },
            onDragEnd = {
                scope.launch {
                    if (offsetX.value > swipeThreshold) {
                        onSwipeToEdit()
                    }
                    // Smooth return
                    animateSmoothlyToStart(offsetX)
                }
            },
            onDragCancel = {
                scope.launch {
                    animateSmoothlyToStart(offsetX)
                }
            }
        )
    }
}
