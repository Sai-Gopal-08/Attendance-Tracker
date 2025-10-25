package com.gopal.attendancetrackersimple.presentation.common

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.stringResource
import com.gopal.attendancetrackersimple.R
import com.gopal.attendancetrackersimple.presentation.model.AttendanceFilter
import com.gopal.attendancetrackersimple.util.SIZE_12
import com.gopal.attendancetrackersimple.util.SIZE_16

@Composable
fun FilterChipRowSection(
    onFilterSelected: (AttendanceFilter) -> Unit,
    filters: List<AttendanceFilter>,
    selectedFilter: AttendanceFilter?,
    modifier: Modifier = Modifier,
    horizontalArrangement: Arrangement.Horizontal = Arrangement.spacedBy(SIZE_12),
) {
    LazyRow(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = SIZE_16, vertical = SIZE_12),
        horizontalArrangement = horizontalArrangement,
        verticalAlignment = Alignment.CenterVertically
    ) {
        items(filters) { filter ->
            val isSelected = selectedFilter == filter
            val iconTint = if (isSelected) {
                colorResource(id = R.color.color_chip_selected_text)
            } else {
                colorResource(id = R.color.color_chip_unselected_text)
            }
            FilterChip(
                selected = isSelected,
                onClick = { onFilterSelected(filter) },
                label = {
                    Text(text = stringResource(filter.labelResource))
                },
                leadingIcon = {
                    CustomIcon(
                        customIconType = filter.icon,
                        tint = iconTint
                    )
                },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = colorResource(id = R.color.color_chip_selected_bg),
                    selectedLabelColor = colorResource(id = R.color.color_chip_selected_text),
                    containerColor = colorResource(id = R.color.color_chip_unselected_bg),
                    labelColor = colorResource(id = R.color.color_chip_unselected_text),
                    disabledLabelColor = colorResource(id = R.color.color_chip_disabled_label)
                )
            )
        }
    }
}