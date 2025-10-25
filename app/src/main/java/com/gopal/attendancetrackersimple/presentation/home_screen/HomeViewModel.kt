package com.gopal.attendancetrackersimple.presentation.home_screen

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.gopal.attendancetrackersimple.R
import com.gopal.attendancetrackersimple.domain.model.db.AttendanceRecord
import com.gopal.attendancetrackersimple.domain.model.db.AttendanceStatus
import com.gopal.attendancetrackersimple.domain.use_cases.UseCases
import com.gopal.attendancetrackersimple.presentation.common.SnackBarController
import com.gopal.attendancetrackersimple.presentation.home_screen.components.generateSampleAttendance
import com.gopal.attendancetrackersimple.presentation.model.SnackBarAction
import com.gopal.attendancetrackersimple.presentation.model.SnackBarEvent
import com.gopal.attendancetrackersimple.util.CONFLICT_INSERT_RESULT
import com.gopal.attendancetrackersimple.util.CoroutineSupervisor
import com.gopal.attendancetrackersimple.util.AttendanceDateUtil
import com.gopal.attendancetrackersimple.util.NO_RECORDS_UPDATED
import com.gopal.attendancetrackersimple.util.StringResolver
import com.gopal.attendancetrackersimple.util.titleCase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.datetime.LocalDate
import kotlinx.datetime.Month
import kotlinx.datetime.number

private typealias DomainAttendanceRecord = AttendanceRecord
private typealias PresentationAttendanceRecord = com.gopal.attendancetrackersimple.presentation.model.AttendanceRecord

private typealias PresentationAttendanceStatus = com.gopal.attendancetrackersimple.presentation.model.AttendanceStatus

class HomeViewModel(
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
    private val fixedRequiredPercentage = 60

    private val _uiState = MutableStateFlow(HomeUIState.DEFAULT)
    val homeScreenUIState = _uiState.asStateFlow()

    private val numberOfWorkingDaysDeferred by lazy {
        CoroutineSupervisor.asyncDeferred(viewModelScope, dispatcher = Dispatchers.Default) {
            attendanceDateUtil.getNumberOfWorkingDaysInTheGivenMonth(
                month = currentDate.month,
                year = currentDate.year
            )
        }
    }

    // Cache for last attendanceDays by date
    private var lastAttendanceDaysMap: Map<LocalDate, PresentationAttendanceRecord> =
        attendanceDateUtil.padAndFillAttendanceRecordsForTheGivenMonthToMap(
            month = currentDate.month,
            year = currentDate.year,
            shouldIncludeWeekends = true,
            isAttendanceEditable = false,
            shouldIncludePadding = true
        )

    init {
        CoroutineSupervisor.launch(viewModelScope) {
            useCases.getRecordsByMonth(currentDate.year, currentDate.month.number).collect { records ->
                val numberOfWorkedDays = CoroutineSupervisor.asyncCompute(this) { records.count { it.isPresent() } }
                val numberOfDaysOnLeave = CoroutineSupervisor.asyncCompute(this) { records.count { it.isOnLeave() } }
                val numberOfWfhDays = CoroutineSupervisor.asyncCompute(this) { records.count { it.isOnWfh() } }
                val effectiveNumberOfWorkingDays = numberOfWorkingDaysDeferred.await() - numberOfDaysOnLeave
                val percentage = if (effectiveNumberOfWorkingDays == 0) 0f else (numberOfWorkedDays.toFloat() / effectiveNumberOfWorkingDays) * 100
                val isTodayPresent =
                    CoroutineSupervisor.asyncCompute(this) { records.any { it.day == currentDate.day && it.isPresent() } }
                val attendanceDays = CoroutineSupervisor.asyncCompute(this) {
                    val updatedMap = attendanceDateUtil.diffAndMapAttendanceDays(
                        domainRecords = records,
                        lastAttendanceDaysMap = lastAttendanceDaysMap
                    )
                    lastAttendanceDaysMap = updatedMap
                    updatedMap.values.toList()
                }
                updateUIState(
                    HomeUIState(
                        cardState = _uiState.value.cardState,
                        numberOfWorkedDays = numberOfWorkedDays,
                        effectiveNumberOfWorkingDays = effectiveNumberOfWorkingDays,
                        numberOfLeaveDays = numberOfDaysOnLeave,
                        numberOfWfhDays = numberOfWfhDays,
                        percentage = percentage,
                        statusMessage = getStatusMessage(percentage),
                        requiredPercentage = fixedRequiredPercentage,
                        isTodayPresent = isTodayPresent,
                        attendanceDays = attendanceDays,
                        monthHeader = "${currentDate.month.name.titleCase()} ${currentDate.year}",
                        todayDate = currentDate
                    )
                )
            }
        }
    }

    fun handleUserAction(userAction: HomeScreenUserAction) {
        when (userAction) {
            is HomeScreenUserAction.MarkAttendance -> {
                markOrUpdateAttendanceForToday()
            }
            is HomeScreenUserAction.UndoAttendance -> {
                undoAttendanceForToday()
            }
            is HomeScreenUserAction.OnCardStateChange -> {
                updateCardState(userAction.cardState)
            }
        }
    }

    private fun markOrUpdateAttendanceForToday() {
        CoroutineSupervisor.launch(viewModelScope) {
            val record = DomainAttendanceRecord(
                day = currentDate.day,
                databaseMonthValue = currentDate.month.number,
                year = currentDate.year,
                dataBaseAttendanceStatusValue = AttendanceStatus.Present.dataBaseValue
            )
            val insertResult = useCases.addAttendanceRecord(record)
            if (insertResult == CONFLICT_INSERT_RESULT) {
                val result = useCases.updateAttendanceStatusByDate(
                    day = currentDate.day,
                    month = currentDate.month.number,
                    year = currentDate.year,
                    status = AttendanceStatus.Present.dataBaseValue
                )
                if (result > NO_RECORDS_UPDATED) {
                    sendSnackBarEventWithMessage(
                        isSuccessEvent = true,
                        message = stringResolver.getString(
                            R.string.snackBar_message_attendance_updated,
                            stringResolver.getString(PresentationAttendanceStatus.PRESENT.label)
                        )
                    )
                } else {
                    sendSnackBarEventWithMessage(
                        isSuccessEvent = false,
                        message = stringResolver.getString(
                            R.string.snackBar_message_error_no_update
                        )
                    )
                }
            } else {
                sendSnackBarEventWithMessage(
                    isSuccessEvent = true,
                    message = stringResolver.getString(
                        R.string.snackBar_message_attendance_marked,
                        stringResolver.getString(PresentationAttendanceStatus.PRESENT.label)
                    )
                )
            }
        }
    }

    private fun undoAttendanceForToday() {
        CoroutineSupervisor.launch(viewModelScope) {
            val result = useCases.updateAttendanceStatusByDate(
                day = currentDate.day,
                month = currentDate.month.number,
                year = currentDate.year,
                status = AttendanceStatus.UnMarked.dataBaseValue
            )
            if (result > NO_RECORDS_UPDATED) {
                // Success: Optionally update UI or show a message
                sendSnackBarEventWithMessage(
                    isSuccessEvent = true,
                    message = stringResolver.getString(
                        R.string.snackBar_message_attendance_undo,
                    ),
                    successSnackBarAction = SnackBarAction.Ok(
                        stringResolver = stringResolver,
                        action = {}
                    )
                )
            } else {
                // Failure: Optionally handle error or show a message
                sendSnackBarEventWithMessage(
                    isSuccessEvent = false,
                    message = stringResolver.getString(
                        R.string.snackBar_message_error_no_undo
                    )
                )
            }
        }
    }

    private suspend fun sendSnackBarEventWithMessage(
        isSuccessEvent: Boolean,
        message: String,
        successSnackBarAction: SnackBarAction? = null,
        failureSnackBarAction: SnackBarAction? = null
    ) {
        SnackBarController.sendEvent(
            event = SnackBarEvent(
                message = message,
                snackBarAction = if (isSuccessEvent) successSnackBarAction
                    ?: SnackBarAction.Undo(
                        stringResolver = stringResolver,
                        action = { undoAttendanceForToday() }
                    ) else failureSnackBarAction
                    ?: SnackBarAction.Retry(
                        stringResolver = stringResolver,
                        action = { markOrUpdateAttendanceForToday() }
                    )
            )
        )
    }

    private fun updateCardState(cardState: HomeUIState.CardState) {
        updateUIState(_uiState.value.copy(cardState = cardState))
    }

    private fun getStatusMessage(percentage: Float, target: Int = fixedRequiredPercentage): String {
        return when {
            percentage >= 100f -> stringResolver.getString(R.string.message_attendance_full)
            percentage > target -> stringResolver.getString(R.string.message_attendance_above, percentage.toInt())
            percentage == target.toFloat() -> stringResolver.getString(R.string.message_attendance_meeting)
            else -> stringResolver.getString(R.string.message_attendance_below, percentage.toInt())
        }
    }

    private fun DomainAttendanceRecord.isPresent(): Boolean = this.dataBaseAttendanceStatusValue == AttendanceStatus.Present.dataBaseValue

    private fun DomainAttendanceRecord.isOnLeave(): Boolean = this.dataBaseAttendanceStatusValue == AttendanceStatus.Leave.dataBaseValue

    private fun DomainAttendanceRecord.isOnWfh(): Boolean = this.dataBaseAttendanceStatusValue == AttendanceStatus.WFH.dataBaseValue

    private fun updateUIState(newUIState: HomeUIState) {
        _uiState.value = newUIState
    }

    data class HomeUIState(
        val cardState: CardState,
        val numberOfWorkedDays: Int,
        val effectiveNumberOfWorkingDays: Int,
        val numberOfWfhDays: Int,
        val numberOfLeaveDays: Int,
        val percentage: Float,
        val statusMessage: String,
        val requiredPercentage: Int,
        val isTodayPresent: Boolean,
        val monthHeader: String,
        val todayDate: LocalDate,
        val attendanceDays: List<PresentationAttendanceRecord>
    ) {
        enum class CardState {
            MonthlyOverview,
            MonthlyDetails
        }

        companion object {
            val DEFAULT = HomeUIState(
                cardState = CardState.MonthlyOverview,
                numberOfWorkedDays = 17,
                effectiveNumberOfWorkingDays = 23,
                percentage = 73.9f,
                requiredPercentage = 60,
                isTodayPresent = true,
                statusMessage = "You've completed 74% of your required office attendance this month.",
                monthHeader = "August 2025",
                attendanceDays = generateSampleAttendance(Month.AUGUST, 2025),
                todayDate = LocalDate(2025, 8, 20),
                numberOfWfhDays = 2,
                numberOfLeaveDays = 1
            )
        }
    }

    sealed interface HomeScreenUserAction {
        data object MarkAttendance : HomeScreenUserAction
        data object UndoAttendance : HomeScreenUserAction
        data class OnCardStateChange(val cardState: HomeUIState.CardState) : HomeScreenUserAction
    }
}