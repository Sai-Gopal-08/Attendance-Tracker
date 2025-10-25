package com.gopal.attendancetrackersimple.presentation.home_screen.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.gopal.attendancetrackersimple.R

@Preview(name = "Attendance FAB - Not Marked (Mark)", showBackground = true)
@Composable
private fun AttendanceFabPreview_NotMarked() {
    AttendanceFab(
        isMarkedToday = false,
        onMark = { /* Preview: No action needed */ },
        onUndo = { /* Preview: No action needed */ }
    )
}

@Preview(name = "Attendance FAB - Marked (Undo)", showBackground = true)
@Composable
private fun AttendanceFabPreview_Marked() {
    AttendanceFab(
        isMarkedToday = true,
        onMark = { /* Preview: No action needed */ },
        onUndo = { /* Preview: No action needed */ }
    )
}

@Preview(
    name = "Attendance FAB - Not Marked (Mark) [Dark]",
    showBackground = true,
    uiMode = android.content.res.Configuration.UI_MODE_NIGHT_YES
)
@Composable
private fun AttendanceFabPreview_NotMarked_Dark() {
    AttendanceFab(
        isMarkedToday = false,
        onMark = { /* Preview: No action needed */ },
        onUndo = { /* Preview: No action needed */ }
    )
}

@Preview(
    name = "Attendance FAB - Marked (Undo) [Dark]",
    showBackground = true,
    uiMode = android.content.res.Configuration.UI_MODE_NIGHT_YES
)
@Composable
private fun AttendanceFabPreview_Marked_Dark() {
    AttendanceFab(
        isMarkedToday = true,
        onMark = { /* Preview: No action needed */ },
        onUndo = { /* Preview: No action needed */ }
    )
}

/**
 * Floating action button for marking or undoing attendance for today.
 * Changes icon, label, and color based on attendance state.
 *
 * @param isMarkedToday Whether attendance is already marked for today.
 * @param onMark Callback when attendance is marked.
 * @param onUndo Callback when attendance is undone.
 * @param modifier Modifier for styling and layout.
 */
@Composable
fun AttendanceFab(
    isMarkedToday: Boolean,
    onMark: () -> Unit,
    onUndo: () -> Unit,
    modifier: Modifier = Modifier
) {
    val fabBackgroundColor = if (!isMarkedToday) {
        colorResource(id = R.color.fab_mark_background)
    } else {
        colorResource(id = R.color.fab_undo_background)
    }

    val fabLabel = stringResource(
        id = if (!isMarkedToday)
            R.string.fab_mark_attendance
        else
            R.string.fab_undo_attendance
    )

    val fabIcon = if (!isMarkedToday) Icons.Default.Check else Icons.Default.Close

    ExtendedFloatingActionButton(
        text = { Text(text = fabLabel) },
        icon = { Icon(fabIcon, contentDescription = fabLabel) },
        onClick = if (!isMarkedToday) onMark else onUndo,
        containerColor = fabBackgroundColor,
        contentColor = colorResource(id = R.color.fab_content),
        modifier = modifier
    )
}
