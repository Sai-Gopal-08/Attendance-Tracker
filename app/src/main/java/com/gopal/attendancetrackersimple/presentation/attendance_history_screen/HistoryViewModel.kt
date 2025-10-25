package com.gopal.attendancetrackersimple.presentation.attendance_history_screen

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.gopal.attendancetrackersimple.R
import com.gopal.attendancetrackersimple.domain.use_cases.UseCases
import com.gopal.attendancetrackersimple.presentation.model.AttendanceFilter
import com.gopal.attendancetrackersimple.presentation.model.AttendanceRecord
import com.gopal.attendancetrackersimple.presentation.model.AttendanceStatus
import com.gopal.attendancetrackersimple.presentation.model.CustomIconType
import com.gopal.attendancetrackersimple.presentation.model.MonthlyAttendanceData
import com.gopal.attendancetrackersimple.util.AttendanceDateUtil
import com.gopal.attendancetrackersimple.util.CoroutineSupervisor
import com.gopal.attendancetrackersimple.util.NO_RECORDS_UPDATED
import com.gopal.attendancetrackersimple.util.StringResolver
import com.gopal.attendancetrackersimple.util.titleCase
import com.gopal.attendancetrackersimple.util.toDbAttendanceStatus
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.datetime.LocalDate
import kotlinx.datetime.Month
import kotlinx.datetime.number

private typealias DomainAttendanceRecord = com.gopal.attendancetrackersimple.domain.model.db.AttendanceRecord
private typealias PresentationAttendanceRecord = AttendanceRecord
private typealias PresentationAttendanceStatus = AttendanceStatus

class HistoryViewModel(
    private val useCases: UseCases,
    private val stringResolver: StringResolver,
    private val attendanceDateUtil: AttendanceDateUtil
): ViewModel() {
    private val currentDateFromRepo = useCases.getCurrentDate()
    private val currentDate = LocalDate(
        year = currentDateFromRepo.year,
        month = currentDateFromRepo.monthNumber,
        day = currentDateFromRepo.dayOfMonth
    )

    private val listOfYearsDataAvailable by lazy {
        CoroutineSupervisor.asyncDeferred(viewModelScope) {
            useCases.getAllYearsListUseCase()
        }
    }

    private val numberOfYearsDataAvailable by lazy {
        CoroutineSupervisor.asyncDeferred(viewModelScope) {
            if (listOfYearsDataAvailable.await().isEmpty()) 1 else listOfYearsDataAvailable.await().size
        }
    }

    private val _uiState: MutableStateFlow<HistoryScreenUIStateV2> = MutableStateFlow(HistoryScreenUIStateV2.Loading)
    val uiState = _uiState.asStateFlow()

    init {
        CoroutineSupervisor.launch(viewModelScope) {
            val data = fetchDataForYear(currentDate.year)
            val emptyState = getEmptyStateFromGivenData(
                data = data,
                customIconType = CustomIconType.DrawableResourceIcon(
                    drawableRes = R.drawable.first_time_no_data_icon,
                    contentDescriptionResource = R.string.first_time_no_data_icon_desc
                ),
                mainTitle = stringResolver.getString(R.string.empty_state_no_data),
                tipText = stringResolver.getString(R.string.empty_state_first_time_tip)
            )
            updateUIState(
                newState = HistoryScreenUIStateV2.Data(
                    currentYear = currentDate.year,
                    associatedMonthlyAttendanceDataList = data,
                    numberOfYearsOfDataAvailable = numberOfYearsDataAvailable.await(),
                    currentFilter = null,
                    editAttendanceModalUIState = null,
                    navData = getUpdatedNavDataForYear(currentDate.year),
                    todayDate = currentDate,
                    emptyState = emptyState
                )
            )
        }
    }

    fun handleUserAction(action: HistoryScreenUserAction) {
        when(action) {
            is HistoryScreenUserAction.OnAttendanceFilterSelected -> updateDataWithFilter(action.selectedFilter)
            is HistoryScreenUserAction.OnAttendanceRecordSwipedToEdit -> updateUIStateToShowEditModal(action.attendanceRecord)
            is HistoryScreenUserAction.OnGoToNextYearButtonClick -> getNextYearDataIfAny()
            is HistoryScreenUserAction.OnGoToPreviousYearButtonClick -> getLastYearDataIfAny()
        }
    }

    fun handleEditModalAction(action: EditModalUserAction) {
        when(action) {
            is EditModalUserAction.OnAttendanceFilterUpdated -> handleAttendanceFilterUpdateAction(action.updatedFilter)
            is EditModalUserAction.OnEditModalDismissed -> handleEditModalDismissedAction()
            is EditModalUserAction.OnSaveButtonClicked -> handleSaveButtonClickAction()
        }
    }

    private fun handleSaveButtonClickAction() {
        CoroutineSupervisor.launch(viewModelScope, onException = { onLoadError() }) {
            withEditDataState { data, editData ->
                updateUIState(data.copy(
                    editAttendanceModalUIState = editData.copy(
                        updateAttendanceOperationState = UpdateAttendanceOperationState.Loading,
                        isSaveButtonEnabled = false
                    )
                ))
                val record = editData.attendanceRecord
                val attendanceStatusDbValue = editData.selectedFilter!!.toDbAttendanceStatus().dataBaseValue
                val insertResult = useCases.addAttendanceRecord(
                    attendanceRecord = DomainAttendanceRecord(
                        day = record.date.day,
                        databaseMonthValue = record.date.month.number,
                        year = record.date.year,
                        dataBaseAttendanceStatusValue = attendanceStatusDbValue
                    )
                )
                if (insertResult > NO_RECORDS_UPDATED) {
                    handleSaveButtonSuccessEvent(data, editData)
                } else {
                    val updateResult = useCases.updateAttendanceStatusByDate(
                        day = record.date.day,
                        month = record.date.month.number,
                        year = record.date.year,
                        status = attendanceStatusDbValue,
                    )
                    if (updateResult > NO_RECORDS_UPDATED) {
                        handleSaveButtonSuccessEvent(data, editData)
                    } else {
                        handleSaveButtonFailureEvent(data, editData)
                    }
                }
            }
        }
    }

    private suspend fun handleSaveButtonSuccessEvent(data: HistoryScreenUIStateV2.Data, editData: HistoryScreenUIStateV2.EditAttendanceModalUIStateV2) {
        val updatedData = fetchDataForYear(data.currentYear, data.currentFilter)
        val genericEmptyState = getGenericEmptyState()
        val emptyState = getEmptyStateFromGivenData(
            data = updatedData,
            customIconType = genericEmptyState.customIconType,
            mainTitle = genericEmptyState.mainTitle,
            tipText = stringResolver.getString(R.string.empty_state_filter_no_data_tip)
        )
        updateUIState(
            data.copy(
                editAttendanceModalUIState = editData.copy(
                    updateAttendanceOperationState = UpdateAttendanceOperationState.Success,
                    modalVisibility = false
                ),
                associatedMonthlyAttendanceDataList = updatedData,
                emptyState = emptyState
            )
        )
    }

    private fun handleSaveButtonFailureEvent(data: HistoryScreenUIStateV2.Data, editData: HistoryScreenUIStateV2.EditAttendanceModalUIStateV2) {
        updateUIState(
            data.copy(
                editAttendanceModalUIState = editData.copy(
                    updateAttendanceOperationState = UpdateAttendanceOperationState.Error(
                        stringResolver.getString(R.string.edit_modal_update_error_msg)
                    ),
                    isSaveButtonEnabled = true
                )
            )
        )
    }

    private fun handleEditModalDismissedAction() {
        withEditDataState { data, editData ->
            updateUIState(
                data.copy(
                    editAttendanceModalUIState = editData.copy(
                        modalVisibility = false
                    )
                )
            )
        }
    }

    private fun handleAttendanceFilterUpdateAction(
        newFilter: AttendanceFilter.EditSectionType
    ) {
        withEditDataState { data, editData ->
            updateUIState(
                data.copy(
                    editAttendanceModalUIState = editData.copy(
                        selectedFilter = newFilter,
                        isSaveButtonEnabled = checkIfSaveButtonShouldBeEnabled(
                            editData.attendanceRecord, newFilter
                        )
                    )
                )
            )
        }
    }

    private fun updateUIStateToShowEditModal(
        attendanceRecord: PresentationAttendanceRecord
    ) {
        CoroutineSupervisor.launch(viewModelScope) {
            withDataState { data ->
                val selectedFilter = getAttendanceFilterFromStatus(attendanceRecord.attendanceStatus)
                updateUIState(
                    data.copy(
                        editAttendanceModalUIState = HistoryScreenUIStateV2.EditAttendanceModalUIStateV2(
                            modalVisibility = true,
                            title = stringResolver.getString(
                                R.string.edit_modal_title,
                                attendanceRecord.date.day,
                                attendanceRecord.date.month.name.titleCase(),
                                attendanceRecord.date.year
                            ),
                            isSaveButtonEnabled = checkIfSaveButtonShouldBeEnabled(attendanceRecord, selectedFilter),
                            selectedFilter = selectedFilter,
                            attendanceRecord = attendanceRecord,
                            updateAttendanceOperationState = UpdateAttendanceOperationState.Init
                        )
                    )
                )
            }
        }
    }

    private fun updateDataWithFilter(newFilter: AttendanceFilter.FilterSectionType) {
        CoroutineSupervisor.launch(viewModelScope) {
            withDataState { data ->
                val newDataList = fetchDataForYear(data.currentYear)
                    .asSequence()
                    .map { (header, records) ->
                        val updatedData = updateRecordsWithFilterIfAny(
                            existingRecords = records,
                            filter = newFilter
                        )
                        MonthlyAttendanceData(header, updatedData)
                    }
                    .toList()

                val genericEmptyState = getGenericEmptyState()
                val emptyState = getEmptyStateFromGivenData(
                    data = newDataList,
                    customIconType = genericEmptyState.customIconType,
                    mainTitle = genericEmptyState.mainTitle,
                    tipText = stringResolver.getString(R.string.empty_state_filter_no_data_tip)
                )

                // Only update UI if the data actually changed
                if (newDataList != data.associatedMonthlyAttendanceDataList || newFilter != data.currentFilter) {
                    updateUIState(
                        data.copy(
                            currentFilter = newFilter,
                            associatedMonthlyAttendanceDataList = newDataList,
                            emptyState = emptyState
                        )
                    )
                }
            }
        }
    }

    private fun getGenericEmptyState(): HistoryScreenUIStateV2.EmptyState {
        return HistoryScreenUIStateV2.EmptyState(
            customIconType = CustomIconType.DrawableResourceIcon(
                drawableRes = R.drawable.no_data_found,
                contentDescriptionResource = R.string.generic_no_data_icon_desc
            ),
            mainTitle = stringResolver.getString(R.string.empty_state_no_data),
            tipText = null
        )
    }

    private fun getLastYearDataIfAny() {
        withDataState { data ->
            updateYearWithData(
                newYear = data.currentYear - 1
            )
        }
    }

    private fun getNextYearDataIfAny() {
        withDataState { data ->
            updateYearWithData(
                newYear = data.currentYear + 1
            )
        }
    }


    private fun updateYearWithData(newYear: Int) {
        CoroutineSupervisor.launch(viewModelScope, onException = {
            onLoadError()
            return@launch
        }) {
            withDataState { data ->
                if (data.currentYear == newYear) return@withDataState
                updateUIState(HistoryScreenUIStateV2.Loading)
                val updatedData = fetchDataForYear(newYear, data.currentFilter)

                val genericEmptyState = getGenericEmptyState()
                val emptyState = getEmptyStateFromGivenData(
                    data = updatedData,
                    customIconType = genericEmptyState.customIconType,
                    mainTitle = genericEmptyState.mainTitle,
                    tipText = stringResolver.getString(R.string.empty_state_year_no_data_tip)
                )

                updateUIState(
                    data.copy(
                        currentYear = newYear,
                        associatedMonthlyAttendanceDataList = updatedData,
                        navData = getUpdatedNavDataForYear(newYear),
                        emptyState = emptyState
                    )
                )
            }
        }
    }

    private suspend fun getUpdatedNavDataForYear(year: Int): HistoryScreenUIStateV2.Data.NavData {
        val yearsList = listOfYearsDataAvailable.await()
        return HistoryScreenUIStateV2.Data.NavData(
            isPreviousButtonEnabled = yearsList.contains(year - 1),
            isNextButtonEnabled = yearsList.contains(year + 1)
        )
    }

    private fun updateRecordsWithFilterIfAny(
        existingRecords: List<PresentationAttendanceRecord>,
        filter: AttendanceFilter?
    ): List<PresentationAttendanceRecord> {
        return when (filter) {
            AttendanceFilter.FilterSectionType.All -> existingRecords
            AttendanceFilter.FilterSectionType.Present -> existingRecords.filter { it.attendanceStatus == PresentationAttendanceStatus.PRESENT }
            AttendanceFilter.FilterSectionType.WFH -> existingRecords.filter { it.attendanceStatus == PresentationAttendanceStatus.WFH }
            else -> existingRecords
        }
    }

    private suspend fun fetchDataForYear(year: Int, currentFilter: AttendanceFilter? = null): List<MonthlyAttendanceData> {
        val monthsList = if (year == currentDate.year) {
            Month.entries.filter { it.number <= currentDate.month.number }
        } else {
            Month.entries
        }

        // Launch all month computations in parallel
        val monthlyDataDeferred = monthsList.map { month ->
            CoroutineSupervisor.asyncDeferred(viewModelScope, onException = {
                onLoadError()
                return@asyncDeferred
            }) {
                val recordsForMonth = useCases.getRecordsByMonth(year, month.number).first()
                if (recordsForMonth.isEmpty()) return@asyncDeferred null

                val generatedAttendanceRecords =
                    attendanceDateUtil.padAndFillAttendanceRecordsForTheGivenMonthToMap(
                        month = month,
                        year = year,
                        shouldIncludeWeekends = false,
                        isAttendanceEditable = checkIfGivenMonthIsCurrentOrPreviousMonth(
                            givenMonth = month.number,
                            givenYear = year
                        ),
                        shouldIncludePadding = false,
                        daysInMonthToConsider = if (month == currentDate.month) currentDate.day else null,
                    )

                val actualAttendanceRecords =
                    attendanceDateUtil.diffAndMapAttendanceDays(
                        domainRecords = recordsForMonth,
                        lastAttendanceDaysMap = generatedAttendanceRecords,
                        areRecordsEditable = checkIfGivenMonthIsCurrentOrPreviousMonth(
                            givenMonth = month.number,
                            givenYear = year
                        )
                    ).values.toList()

                val filteredAttendanceRecords = updateRecordsWithFilterIfAny(actualAttendanceRecords, currentFilter)

                MonthlyAttendanceData(
                    header = stringResolver.getString(R.string.sticky_monthly_header, month.name.titleCase(), year),
                    data = filteredAttendanceRecords
                )
            }
        }

        // Await all results in parallel
        return monthlyDataDeferred.mapNotNull { it.await() }
    }

    private fun getEmptyStateFromGivenData(
        data: List<MonthlyAttendanceData>,
        customIconType: CustomIconType,
        mainTitle: String,
        tipText: String?
    ): HistoryScreenUIStateV2.EmptyState? {
        var emptyState: HistoryScreenUIStateV2.EmptyState? = null
        processDataWhenEmpty(data) {
            emptyState = HistoryScreenUIStateV2.EmptyState(
                customIconType = customIconType,
                mainTitle = mainTitle,
                tipText = tipText
            )
        }
        // case - new installed app and current month alone exists but no records after filtering
        if (data.size == 1 && data[0].data.isEmpty()) {
            emptyState = HistoryScreenUIStateV2.EmptyState(
                customIconType = customIconType,
                mainTitle = mainTitle,
                tipText = tipText
            )
        }
        return emptyState
    }

    /**
     * checks if the given month is the current month
     * or the previous month of the current month
     *
     * Attendance can only be edited for the current month
     * and the previous month in the current year
     */
    private fun checkIfGivenMonthIsCurrentOrPreviousMonth(
        givenMonth: Int,
        givenYear: Int
    ): Boolean {
        return (currentDate.year == givenYear &&
                (currentDate.month.number == givenMonth || currentDate.month.number - 1 == givenMonth)
                )
    }

    private fun updateUIState(newState: HistoryScreenUIStateV2) {
        _uiState.value = newState
    }

    private fun onLoadError() {
        updateUIState(HistoryScreenUIStateV2.Error(stringResolver.getString(R.string.generic_error_msg)))
    }

    private inline fun withDataState(block: (HistoryScreenUIStateV2.Data) -> Unit) {
        (_uiState.value as? HistoryScreenUIStateV2.Data)?.let(block)
    }

    private inline fun withEditDataState(block: (HistoryScreenUIStateV2.Data, HistoryScreenUIStateV2.EditAttendanceModalUIStateV2) -> Unit) {
        val data = _uiState.value as? HistoryScreenUIStateV2.Data ?: return
        val editData = data.editAttendanceModalUIState ?: return
        block(data, editData)
    }

    private fun checkIfSaveButtonShouldBeEnabled(
        attendanceRecord: PresentationAttendanceRecord,
        selectedFilter: AttendanceFilter.EditSectionType?
    ): Boolean {
        return attendanceRecord.attendanceStatus.let {
                getAttendanceFilterFromStatus(it) != selectedFilter
            }
    }

    private fun getAttendanceFilterFromStatus(
        status: PresentationAttendanceStatus
    ): AttendanceFilter.EditSectionType? {
        return when(status) {
            PresentationAttendanceStatus.PRESENT -> AttendanceFilter.EditSectionType.Office
            PresentationAttendanceStatus.WFH -> AttendanceFilter.EditSectionType.WFH
            PresentationAttendanceStatus.LEAVE -> AttendanceFilter.EditSectionType.Leave
            else -> null
        }
    }

    private fun <T> processDataWhenEmpty(data: List<T>, processDataIfEmpty: () -> Unit) {
        if (data.isEmpty()) {
            processDataIfEmpty()
        }
    }


    sealed interface HistoryScreenUIStateV2 {
        data object Loading:
            HistoryScreenUIStateV2
        data class Data(
            val currentYear: Int,
            val associatedMonthlyAttendanceDataList: List<MonthlyAttendanceData>,
            val numberOfYearsOfDataAvailable: Int,
            val navData: NavData,
            val todayDate: LocalDate,
            val currentFilter: AttendanceFilter.FilterSectionType?,
            val editAttendanceModalUIState: EditAttendanceModalUIStateV2?,
            val emptyState: EmptyState?
        ): HistoryScreenUIStateV2 {
            val defaultFilter: AttendanceFilter.FilterSectionType = AttendanceFilter.FilterSectionType.All

            data class NavData(
                val isPreviousButtonEnabled: Boolean,
                val isNextButtonEnabled: Boolean
            )
        }

        data class Error(val message: String):
            HistoryScreenUIStateV2

        data class EditAttendanceModalUIStateV2(
            val modalVisibility: Boolean,
            val title: String,
            val isSaveButtonEnabled: Boolean,
            val selectedFilter: AttendanceFilter.EditSectionType?,
            val attendanceRecord: PresentationAttendanceRecord,
            val updateAttendanceOperationState: UpdateAttendanceOperationState = UpdateAttendanceOperationState.Init
        )

        data class EmptyState(
            val customIconType: CustomIconType,
            val mainTitle: String,
            val tipText: String?
        )
    }

    sealed interface UpdateAttendanceOperationState {
        data object Init:
            UpdateAttendanceOperationState
        data object Loading:
            UpdateAttendanceOperationState
        data object Success:
            UpdateAttendanceOperationState
        data class Error(val message: String):
            UpdateAttendanceOperationState
    }

    sealed interface HistoryScreenUserAction {
        data class OnAttendanceFilterSelected(
            val selectedFilter: AttendanceFilter.FilterSectionType
        ) : HistoryScreenUserAction

        data class OnAttendanceRecordSwipedToEdit(
            val attendanceRecord: AttendanceRecord
        ) : HistoryScreenUserAction

        data object OnGoToPreviousYearButtonClick:
            HistoryScreenUserAction

        data object OnGoToNextYearButtonClick:
            HistoryScreenUserAction
    }

    sealed interface EditModalUserAction {
        data class OnAttendanceFilterUpdated(
            val updatedFilter: AttendanceFilter.EditSectionType
        ) : EditModalUserAction

        data object OnSaveButtonClicked :
            EditModalUserAction

        data object OnEditModalDismissed :
            EditModalUserAction
    }
}