@file:OptIn(ExperimentalMaterial3Api::class)

package com.gopal.attendancetrackersimple.presentation.attendance_history_screen.components

import android.content.res.Configuration
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.gopal.attendancetrackersimple.R
import com.gopal.attendancetrackersimple.presentation.attendance_history_screen.HistoryViewModel
import com.gopal.attendancetrackersimple.presentation.common.FilterChipRowSection
import com.gopal.attendancetrackersimple.presentation.model.AttendanceFilter
import com.gopal.attendancetrackersimple.util.CARD_SHAPE
import com.gopal.attendancetrackersimple.util.SIZE_12
import com.gopal.attendancetrackersimple.util.SIZE_16

@Preview(name = "EditAttendanceModalContent Light", uiMode = Configuration.UI_MODE_NIGHT_NO, showBackground = true)
@Composable
private fun PreviewEditAttendanceModalContentLight() {
    DefaultEditAttendanceModalContentPreview()
}

@Preview(name = "EditAttendanceModalContent Dark", uiMode = Configuration.UI_MODE_NIGHT_YES, showBackground = true)
@Composable
private fun PreviewEditAttendanceModalContentDark() {
    DefaultEditAttendanceModalContentPreview(
        isSaveButtonEnabled = true
    )
}

@Preview(name = "EditAttendanceModalContent Disabled Light", uiMode = Configuration.UI_MODE_NIGHT_NO, showBackground = true)
@Composable
private fun PreviewEditAttendanceModalContentDisabledLight() {
    DefaultEditAttendanceModalContentPreview(
        isSaveButtonEnabled = false
    )
}

@Preview(name = "EditAttendanceModalContent Disabled Dark", uiMode = Configuration.UI_MODE_NIGHT_YES, showBackground = true)
@Composable
private fun PreviewEditAttendanceModalContentDisabledDark() {
    DefaultEditAttendanceModalContentPreview(
        isSaveButtonEnabled = false
    )
}

@Composable
private fun DefaultEditAttendanceModalContentPreview(
    modifier: Modifier = Modifier,
    onSaveButtonClick: () -> Unit = {},
    onChipSelected: (AttendanceFilter.EditSectionType) -> Unit = {},
    titleText: String = "17 August 2025",
    isSaveButtonEnabled: Boolean = true,
    selectedFilter: AttendanceFilter = AttendanceFilter.EditSectionType.Office,
    filters: List<AttendanceFilter.EditSectionType> = defaultFiltersList
) {
    val selectedFilter = remember { mutableStateOf(selectedFilter) }
    EditAttendanceModalContent(
        onSaveButtonClick = onSaveButtonClick,
        onChipSelected = {
            onChipSelected(it)
            selectedFilter.value = it
        },
        titleText = titleText,
        selectedFilter = selectedFilter.value as AttendanceFilter.EditSectionType,
        isSaveButtonEnabled = isSaveButtonEnabled,
        filters = filters,
        modifier = modifier
    )
}

/**
 * Displays a modal bottom sheet for editing attendance information.
 *
 * This composable shows a modal with selectable attendance filters and a save button.
 *
 * @param historyScreenUIState The UI state from [HistoryViewModel.HistoryScreenUIStateV2.Data] containing modal visibility and attendance data.
 * @param modifier Optional [Modifier] for styling.
 *
 * @see AttendanceFilter
 */
@Composable
fun EditAttendanceModal(
    onEditModalUserAction: (HistoryViewModel.EditModalUserAction) -> Unit,
    historyScreenUIState: HistoryViewModel.HistoryScreenUIStateV2.Data,
    modifier: Modifier = Modifier
) {
    historyScreenUIState.editAttendanceModalUIState?.let { editAttendanceModalState ->
        EditAttendanceModalSheet(
            onDismiss = {
                onEditModalUserAction(
                    HistoryViewModel.EditModalUserAction.OnEditModalDismissed
                )
            },
            isModalVisible = editAttendanceModalState.modalVisibility,
            modifier = modifier,
        ) {
            // Content of the modal
            EditAttendanceModalContent(
                onSaveButtonClick = {
                    onEditModalUserAction(
                        HistoryViewModel.EditModalUserAction.OnSaveButtonClicked
                    )
                },
                onChipSelected = { filter ->
                    onEditModalUserAction(
                        HistoryViewModel.EditModalUserAction.OnAttendanceFilterUpdated(filter)
                    )
                },
                titleText = editAttendanceModalState.title,
                selectedFilter = editAttendanceModalState.selectedFilter,
                isSaveButtonEnabled = editAttendanceModalState.isSaveButtonEnabled,
                filters = defaultFiltersList
            )
        }
    }
}

@Composable
private fun EditAttendanceModalSheet(
    onDismiss: () -> Unit,
    isModalVisible: Boolean,
    modifier: Modifier = Modifier,
    skipPartiallyExpanded: Boolean = true,
    content: @Composable () -> Unit
) {
    val state = rememberModalBottomSheetState(
        skipPartiallyExpanded = skipPartiallyExpanded
    )

    if (isModalVisible) {
        ModalBottomSheet(
            modifier = modifier,
            onDismissRequest = onDismiss,
            sheetState = state,
            shape = CARD_SHAPE,
            dragHandle = {
                Box(modifier = Modifier.fillMaxWidth()) {
                    IconButton(
                        onClick = onDismiss
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = stringResource(R.string.edit_modal_close_desc),
                        )
                    }
                }
            }
        ) {
            content()
        }
    }
}

@Composable
private fun EditAttendanceModalContent(
    onSaveButtonClick: () -> Unit,
    onChipSelected: (AttendanceFilter.EditSectionType) -> Unit,
    titleText: String,
    selectedFilter: AttendanceFilter.EditSectionType?,
    isSaveButtonEnabled: Boolean,
    modifier: Modifier = Modifier,
    filters: List<AttendanceFilter.EditSectionType> = defaultFiltersList
) {
    Column(
        modifier = modifier
            .background(color = colorResource(R.color.screen_bg))
            .navigationBarsPadding()
            .padding(SIZE_12),
        horizontalAlignment = Alignment.Start,
        verticalArrangement = Arrangement.spacedBy(SIZE_16, Alignment.CenterVertically)
    ) {
        Text(
            text = titleText,
            style = MaterialTheme.typography.titleLarge.copy(color = colorResource(R.color.primary_text))
        )

        Text(
            text = stringResource(R.string.edit_modal_description),
            style = MaterialTheme.typography.bodyLarge.copy(color = colorResource(R.color.primary_text))
        )

        FilterChipRowSection(
            onFilterSelected = { onChipSelected(it as AttendanceFilter.EditSectionType) },
            filters = filters,
            selectedFilter = selectedFilter,
            horizontalArrangement = Arrangement.spacedBy(SIZE_12, Alignment.CenterHorizontally),
        )

        Button(
            modifier = Modifier.fillMaxWidth(),
            onClick = onSaveButtonClick,
            enabled = isSaveButtonEnabled,
            shape = CARD_SHAPE,
            colors = ButtonDefaults.buttonColors(
                containerColor = colorResource(R.color.color_chip_selected_bg),
                contentColor = colorResource(R.color.color_chip_selected_text),
                disabledContainerColor = colorResource(R.color.color_chip_disabled_label),
                disabledContentColor = colorResource(R.color.color_chip_unselected_text)
            )
        ) {
            Text(
                text = stringResource(R.string.edit_modal_update_attendance_button_text),
                style = MaterialTheme.typography.bodyLarge
            )
        }
    }
}

private val defaultFiltersList = listOf(
    AttendanceFilter.EditSectionType.Office,
    AttendanceFilter.EditSectionType.WFH,
    AttendanceFilter.EditSectionType.Leave
)
