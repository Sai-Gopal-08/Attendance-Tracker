package com.gopal.attendancetrackersimple.util

import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import com.gopal.attendancetrackersimple.presentation.model.AttendanceFilter
import com.gopal.attendancetrackersimple.presentation.model.AttendanceStatus

@Composable
fun Dp.dpToPx() = with(LocalDensity.current) { this@dpToPx.toPx() }


@Composable
fun Int.pxToDp() = with(LocalDensity.current) { this@pxToDp.toDp() }

/**
 * Converts a string to title case, where the first letter of each word is capitalized.
 * Words are defined as sequences of characters separated by spaces.
 *
 * @return A new string with each word in title case.
 */
fun String.titleCase(): String =
    this.split(" ").joinToString(" ") { word ->
        word.lowercase().replaceFirstChar { if (it.isLowerCase()) it.titlecase() else it.toString() }
    }

fun AttendanceStatus.toEditTypeAttendanceFilter(): AttendanceFilter.EditSectionType {
    return when (this) {
        AttendanceStatus.PRESENT -> AttendanceFilter.EditSectionType.Office
        AttendanceStatus.LEAVE -> AttendanceFilter.EditSectionType.Leave
        AttendanceStatus.WFH -> AttendanceFilter.EditSectionType.WFH
        else -> AttendanceFilter.EditSectionType.Leave
    }
}

private typealias DomainAttendanceStatusTypeAlias = com.gopal.attendancetrackersimple.domain.model.db.AttendanceStatus
fun AttendanceFilter.EditSectionType.toDbAttendanceStatus(): DomainAttendanceStatusTypeAlias {
    return when (this) {
        AttendanceFilter.EditSectionType.Office -> com.gopal.attendancetrackersimple.domain.model.db.AttendanceStatus.Present
        AttendanceFilter.EditSectionType.WFH -> com.gopal.attendancetrackersimple.domain.model.db.AttendanceStatus.WFH
        AttendanceFilter.EditSectionType.Leave -> com.gopal.attendancetrackersimple.domain.model.db.AttendanceStatus.Leave
    }
}