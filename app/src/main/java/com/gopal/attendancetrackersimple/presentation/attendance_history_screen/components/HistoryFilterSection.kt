package com.gopal.attendancetrackersimple.presentation.attendance_history_screen.components

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.tooling.preview.Preview
import com.gopal.attendancetrackersimple.R
import com.gopal.attendancetrackersimple.presentation.common.FilterChipRowSection
import com.gopal.attendancetrackersimple.presentation.model.AttendanceFilter
import com.gopal.attendancetrackersimple.presentation.model.AttendanceFilter.FilterSectionType
import com.gopal.attendancetrackersimple.util.SIZE_16
import com.gopal.attendancetrackersimple.util.SIZE_4
import com.gopal.attendancetrackersimple.util.SIZE_8


@Preview(name = "HistoryFilterSection - All Selected", showBackground = true)
@Composable
private fun HistoryFilterSectionPreview_AllSelected() {
    var selectedFilter: FilterSectionType by remember { mutableStateOf(FilterSectionType.All) }

    HistoryFilterSection(
        selectedFilter = selectedFilter,
        onFilterSelected = { filter ->
            selectedFilter = filter
        }
    )
}

@Preview(name = "HistoryFilterSection - Present Selected", showBackground = true)
@Composable
private fun HistoryFilterSectionPreview_PresentSelected() {
    var selectedFilter: FilterSectionType by remember { mutableStateOf(FilterSectionType.Present) }

    HistoryFilterSection(
        selectedFilter = selectedFilter,
        onFilterSelected = { filter -> selectedFilter = filter }
    )
}

@Preview(name = "HistoryFilterSection - Absent Selected", showBackground = true)
@Composable
private fun HistoryFilterSectionPreview_AbsentSelected() {
    var selectedFilter: FilterSectionType by remember { mutableStateOf(FilterSectionType.WFH) }

    HistoryFilterSection(
        selectedFilter = selectedFilter,
        onFilterSelected = { filter -> selectedFilter = filter }
    )
}

@Preview(
    name = "HistoryFilterSection - All Selected (Dark)",
    showBackground = true,
    uiMode = android.content.res.Configuration.UI_MODE_NIGHT_YES
)
@Composable
private fun HistoryFilterSectionPreview_AllSelected_Dark() {
    var selectedFilter: FilterSectionType by remember { mutableStateOf(FilterSectionType.All) }
    HistoryFilterSection(
        selectedFilter = selectedFilter,
        onFilterSelected = { filter ->
            selectedFilter = filter
        }
    )
}

@Preview(
    name = "HistoryFilterSection - Present Selected (Dark)",
    showBackground = true,
    uiMode = android.content.res.Configuration.UI_MODE_NIGHT_YES
)
@Composable
private fun HistoryFilterSectionPreview_PresentSelected_Dark() {
    var selectedFilter: FilterSectionType by remember { mutableStateOf(FilterSectionType.Present) }
    HistoryFilterSection(
        selectedFilter = selectedFilter,
        onFilterSelected = { filter -> selectedFilter = filter }
    )
}

@Preview(
    name = "HistoryFilterSection - Absent Selected (Dark)",
    showBackground = true,
    uiMode = android.content.res.Configuration.UI_MODE_NIGHT_YES
)
@Composable
private fun HistoryFilterSectionPreview_AbsentSelected_Dark() {
    var selectedFilter: FilterSectionType by remember { mutableStateOf(FilterSectionType.WFH) }
    HistoryFilterSection(
        selectedFilter = selectedFilter,
        onFilterSelected = { filter -> selectedFilter = filter }
    )
}


/**
 * Displays a horizontal row of filter chips for attendance records, allowing the user to select a filter.
 * The selected filter is highlighted, and the provided callback is invoked when a filter is selected.
 *
 * @param selectedFilter The currently selected [FilterSectionType].
 * @param onFilterSelected Callback invoked when a filter is selected. The selected [FilterSectionType] is passed to this callback.
 * @param modifier Modifier for styling and layout.
 * @param filters List of [FilterSectionType] to display (defaults to All, Present, Absent).
 */
@Composable
fun HistoryFilterSection(
    selectedFilter: FilterSectionType,
    onFilterSelected: (FilterSectionType) -> Unit,
    modifier: Modifier = Modifier,
    filters: List<FilterSectionType> = defaultFiltersList
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = SIZE_8, horizontal = SIZE_16),
        elevation = CardDefaults.elevatedCardElevation(defaultElevation = SIZE_4),
        shape = CardDefaults.elevatedShape,
        colors = CardDefaults.cardColors(
            containerColor = colorResource(id = R.color.color_filter_card_container)
        )
    ) {
        FilterChipRowSection(
            modifier = modifier,
            filters = filters as List<AttendanceFilter>,
            selectedFilter = selectedFilter as AttendanceFilter,
            onFilterSelected = { filter ->
                onFilterSelected(filter as FilterSectionType)
            }
        )
    }
}

private val defaultFiltersList: List<FilterSectionType> = listOf(
    FilterSectionType.All,
    FilterSectionType.Present,
    FilterSectionType.WFH
)