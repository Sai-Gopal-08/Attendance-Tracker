package com.gopal.attendancetrackersimple.presentation.model

import androidx.annotation.StringRes
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Home
import com.gopal.attendancetrackersimple.R

/**
 * Represents the filter types used for attendance tracking in the app.
 *
 * This sealed class provides a common parent for all attendance filter types, including those used for filtering
 * attendance history and editing attendance records. Each filter type has a label resource and an icon for UI display.
 *
 * @property labelResource The string resource ID for the filter's label.
 * @property icon The icon representing the filter in the UI.
 */
sealed class AttendanceFilter(
    @param:StringRes val labelResource: Int,
    val icon: CustomIconType
) {
    /**
     * Filter types for attendance history section.
     *
     * Includes filters for viewing all records, present records, and absent records.
     */
    sealed class FilterSectionType(
        @StringRes labelResource: Int,
        icon: CustomIconType
    ) : AttendanceFilter(labelResource, icon) {
        /** Filter for viewing all attendance records. */
        data object All : FilterSectionType(
            R.string.filter_all,
            CustomIconType.VectorIcon(Icons.AutoMirrored.Filled.List, R.string.filter_all)
        )
        /** Filter for viewing present attendance records. */
        data object Present : FilterSectionType(
            R.string.filter_present,
            CustomIconType.VectorIcon(Icons.Default.Check, R.string.filter_present)
        )
        /** Filter for viewing absent (WFH) attendance records. */
        data object WFH : FilterSectionType(
            R.string.filter_wfh,
            CustomIconType.VectorIcon(Icons.Default.Home, R.string.filter_wfh)
        )
    }
    /**
     * Filter types for editing attendance records.
     *
     * Includes filters for office, work from home, and leave.
     */
    sealed class EditSectionType(
        @StringRes labelResource: Int,
        icon: CustomIconType
    ) : AttendanceFilter(labelResource, icon) {
        /** Filter for marking attendance as office. */
        data object Office : EditSectionType(
            R.string.filter_office,
            CustomIconType.DrawableResourceIcon(
                R.drawable.office_filter_icon,
                R.string.filter_office
            )
        )
        /** Filter for marking attendance as work from home. */
        data object WFH : EditSectionType(
            R.string.filter_wfh,
            CustomIconType.VectorIcon(Icons.Default.Home, R.string.filter_wfh)
        )
        /** Filter for marking attendance as leave. */
        data object Leave : EditSectionType(
            R.string.filter_leave,
            CustomIconType.DrawableResourceIcon(R.drawable.filter_leave_icon, R.string.filter_leave)
        )
    }
}