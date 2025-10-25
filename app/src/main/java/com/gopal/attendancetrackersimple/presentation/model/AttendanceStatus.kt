package com.gopal.attendancetrackersimple.presentation.model

import androidx.annotation.ColorRes
import androidx.annotation.StringRes
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.rounded.Warning
import com.gopal.attendancetrackersimple.R

enum class AttendanceStatus(
    val icon: CustomIconType,
    @param:StringRes val label: Int,
    @param:ColorRes val color: Int
) {
    PRESENT(CustomIconType.VectorIcon(imageVector = Icons.Default.CheckCircle, contentDescriptionResource = R.string.label_present), R.string.label_present, R.color.status_present),
    LEAVE(CustomIconType.VectorIcon(imageVector = Icons.Rounded.Warning, contentDescriptionResource = R.string.label_leave), R.string.label_leave, R.color.status_leave),
    WFH(CustomIconType.VectorIcon(imageVector = Icons.Default.Home, contentDescriptionResource = R.string.label_leave), R.string.label_wfh, R.color.status_wfh),
    WEEKEND(CustomIconType.VectorIcon(imageVector = Icons.Default.DateRange, contentDescriptionResource = R.string.label_leave), R.string.label_weekend, R.color.status_weekend),
    UNMARKED(CustomIconType.VectorIcon(imageVector = Icons.Default.CheckCircle, contentDescriptionResource = R.string.label_unmarked), R.string.label_unmarked, R.color.status_unmarked)
}