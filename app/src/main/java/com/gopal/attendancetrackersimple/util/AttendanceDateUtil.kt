package com.gopal.attendancetrackersimple.util

import com.gopal.attendancetrackersimple.presentation.model.AttendanceStatus
import kotlinx.datetime.DatePeriod
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.DayOfWeek
import kotlinx.datetime.LocalDate
import kotlinx.datetime.Month
import kotlinx.datetime.minus
import kotlinx.datetime.plus

private typealias DomainAttendanceRecord = com.gopal.attendancetrackersimple.domain.model.db.AttendanceRecord
private typealias PresentationAttendanceRecord = com.gopal.attendancetrackersimple.presentation.model.AttendanceRecord
private typealias DomainAttendanceStatus = com.gopal.attendancetrackersimple.domain.model.db.AttendanceStatus

class AttendanceDateUtil {

    /**
     * Overlays domain attendance records onto an existing map of presentation attendance records.
     *
     * For each domain record, this function:
     * 1. Converts the record's year, month, and day into a LocalDate.
     * 2. Checks if the date exists in the provided map. If not, skips the record.
     * 3. Converts the domain attendance status to a presentation status.
     * 4. If the status in the domain record is the same as the current presentation status, skips updating.
     * 5. Otherwise, updates the map entry for that date with a new PresentationAttendanceRecord (isEditable = false).
     *
     * This ensures only existing dates in the map are updated, and only if the status has changed.
     *
     * @param domainRecords List of domain attendance records to overlay.
     * @param lastAttendanceDaysMap Map of LocalDate to PresentationAttendanceRecord to update.
     * @return Updated map with domain records applied, only for dates that exist and have a changed status.
     *
     * @see [getDomainAttendanceStatusFromDatabaseValue]
     *
     * @see [checkIfDomainStatusIsSameAsPresentationStatus]
     */
    fun diffAndMapAttendanceDays(
        domainRecords: List<DomainAttendanceRecord>,
        lastAttendanceDaysMap: Map<LocalDate, PresentationAttendanceRecord>,
        areRecordsEditable: Boolean = false
        ): Map<LocalDate, PresentationAttendanceRecord> {
        val givenMap = lastAttendanceDaysMap.toMutableMap()
        // Overlay real records
        for (record in domainRecords) {
            val date = LocalDate(record.year, record.databaseMonthValue, record.day)
            val domainStatus = getDomainAttendanceStatusFromDatabaseValue(record.dataBaseAttendanceStatusValue)
            val existingRecord = givenMap[date]
            // Only date doesn't exist in the map, skip it
            if (existingRecord == null ||
                checkIfDomainStatusIsSameAsPresentationStatus(
                    domainStatus = domainStatus,
                    presentationStatus = existingRecord.attendanceStatus
                )
            ) {
                continue
            }
            givenMap[date] = PresentationAttendanceRecord(
                date = date,
                attendanceStatus = domainStatus.toPresentationAttendanceStatus,
                isEditable = areRecordsEditable
            )
        }
        return givenMap
    }

    /**
     * Compares a domain attendance status with a presentation attendance status for equality.
     *
     * Converts the given domain status to its corresponding presentation status and checks if it matches
     * the provided presentation status.
     *
     * @param domainStatus The domain attendance status to compare (nullable).
     * @param presentationStatus The presentation attendance status to compare against.
     * @return true if the converted domain status matches the presentation status, false otherwise.
     *
     * @see toPresentationAttendanceStatus
     */
    private fun checkIfDomainStatusIsSameAsPresentationStatus(
        domainStatus: DomainAttendanceStatus?,
        presentationStatus: AttendanceStatus
    ): Boolean {
        return domainStatus.toPresentationAttendanceStatus == presentationStatus
    }

    /**
     * Calculates the number of working days (Monday to Friday) in the given month and year.
     *
     * @param month The month for which to count working days.
     * @param year The year for which to count working days.
     * @return The number of working days in the month.
     */
    fun getNumberOfWorkingDaysInTheGivenMonth(month: Month, year: Int): Int {
        val startDate = LocalDate(year, month, 1)
        val endDate = startDate.plus(DatePeriod(months = 1)).minus(1, DateTimeUnit.DAY)

        return generateSequence(startDate) { current ->
            val next = current.plus(1, DateTimeUnit.DAY)
            if (next > endDate) null else next
        }.count { it.dayOfWeek in DayOfWeek.MONDAY..DayOfWeek.FRIDAY }
    }

    /**
     * Generates a map of LocalDate to AttendanceRecord for all days in the specified month and year.
     * Applies attendance logic and uses the generic generateAttendanceListForMonth function.
     *
     * @param month The month for which to generate the map.
     * @param year The year for which to generate the map.
     * @param shouldIncludeWeekends Whether to include weekends in the result.
     * @param isAttendanceEditable Whether the records should be marked as editable.
     * @param shouldIncludePadding Whether padding is requested.
     * @param daysInMonthToConsider If provided and shouldIncludePadding is false,
     * only this many days are included from the start of the month.
     * @return Map of LocalDate to AttendanceRecord for the month.
     */
    fun padAndFillAttendanceRecordsForTheGivenMonthToMap(
        month: Month,
        year: Int,
        shouldIncludeWeekends: Boolean = true,
        isAttendanceEditable: Boolean = false,
        shouldIncludePadding: Boolean = true,
        daysInMonthToConsider: Int? = null
    ): Map<LocalDate, PresentationAttendanceRecord> {
        return generateAttendanceListForMonth(
            month = month,
            year = year,
            shouldIncludeWeekends = shouldIncludeWeekends,
            isAttendanceEditable = isAttendanceEditable,
            shouldIncludePadding = shouldIncludePadding,
            daysInMonthToConsider = daysInMonthToConsider
        ) { date, status, isEditable ->
            date to PresentationAttendanceRecord(
                date = date,
                attendanceStatus = status,
                isEditable = isEditable
            )
        }.toMap()
    }

    /**
     * Generic function to generate a list of type T for all calendar dates in a month,
     * applying the attendance logic and mapping each date to T using the provided mapper.
     *
     * @param month The month for which to generate the list.
     * @param year The year for which to generate the list.
     * @param shouldIncludeWeekends Whether to include weekends in the result.
     * @param isAttendanceEditable Whether the records should be marked as editable.
     * @param shouldIncludePadding Whether padding is needed to fill weeks.
     * @param daysInMonthToConsider If provided and shouldIncludePadding is false, only this many days are included from the start of the month.
     * @param mapper Lambda to map each date, status, and editability to type T.
     * @return List of type T for the month.
     */
    private fun <T> generateAttendanceListForMonth(
        month: Month,
        year: Int,
        shouldIncludeWeekends: Boolean = true,
        isAttendanceEditable: Boolean = false,
        shouldIncludePadding: Boolean = false,
        daysInMonthToConsider: Int? = null,
        mapper: (date: LocalDate, status: AttendanceStatus, isEditable: Boolean) -> T
    ): List<T> {
        val allCalendarDates = getAllCalendarDates(
            month = month,
            year = year,
            shouldIncludePadding = shouldIncludePadding,
            daysInMonthToConsider = daysInMonthToConsider
        )
        val result = mutableListOf<T>()
        for (date in allCalendarDates) {
            val status = when (date.dayOfWeek) {
                DayOfWeek.SATURDAY, DayOfWeek.SUNDAY -> AttendanceStatus.WEEKEND
                else -> AttendanceStatus.UNMARKED
            }
            if (shouldIncludeWeekends || !date.isWeekend()) {
                result.add(mapper(date, status, isAttendanceEditable))
            }
        }
        return result
    }

    /**
     * Generates all calendar dates for the given month and year, with optional padding to fill weeks.
     * If shouldIncludePadding is false and daysInMonthToConsider is provided, only the first daysInMonthToConsider days are included.
     *
     * @param month The month for which to generate dates.
     * @param year The year for which to generate dates.
     * @param shouldIncludePadding Whether to pad the dates to fill weeks.
     * @param daysInMonthToConsider If provided and shouldIncludePadding is false, only this many days are included from the start of the month.
     * @return List of LocalDate representing all (and possibly padded) dates for the month.
     */
    private fun getAllCalendarDates(
        month: Month,
        year: Int,
        shouldIncludePadding: Boolean,
        daysInMonthToConsider: Int? = null
    ): List<LocalDate> {
        val daysInMonth = getDaysInMonth(month, year)
        val effectiveDays = if (!shouldIncludePadding && daysInMonthToConsider != null) daysInMonthToConsider else daysInMonth
        val allDates = (1..effectiveDays).map { day -> LocalDate(year, month, day) }

        if (!shouldIncludePadding) {
            return allDates
        }

        // Pad start of first week
        val firstDayOfWeek = allDates.first().dayOfWeek.ordinal // 0 = Monday, 6 = Sunday
        val paddedStart = mutableListOf<LocalDate>()
        var padDate = allDates.first()
        repeat(firstDayOfWeek) {
            padDate = padDate.minus(1, DateTimeUnit.DAY)
            paddedStart.add(padDate)
        }
        paddedStart.reverse()

        // Pad end of last week
        val paddedEnd = mutableListOf<LocalDate>()
        padDate = allDates.last()
        while ((paddedStart.size + allDates.size + paddedEnd.size) % 7 != 0) {
            padDate = padDate.plus(1, DateTimeUnit.DAY)
            paddedEnd.add(padDate)
        }

        return paddedStart + allDates + paddedEnd
    }

    /**
     * Converts a database integer value to its corresponding domain AttendanceStatus.
     *
     * Maps the provided integer value from the database to the appropriate AttendanceStatus enum
     * in the domain model. Returns null if the value does not match any known status.
     *
     * @param databaseValue The integer value representing attendance status in the database.
     * @return The corresponding domain AttendanceStatus, or null if the value is unrecognized.
     */
    private fun getDomainAttendanceStatusFromDatabaseValue(databaseValue: Int): DomainAttendanceStatus? {
        return when(databaseValue) {
            PRESENT_DATABASE_VALUE -> com.gopal.attendancetrackersimple.domain.model.db.AttendanceStatus.Present
            LEAVE_DATABASE_VALUE -> com.gopal.attendancetrackersimple.domain.model.db.AttendanceStatus.Leave
            WFH_DATABASE_VALUE -> com.gopal.attendancetrackersimple.domain.model.db.AttendanceStatus.WFH
            else -> null
        }
    }

    /**
     * Extension property to convert a domain attendance status to its corresponding presentation attendance status.
     *
     * Maps the domain model's AttendanceStatus to the appropriate AttendanceStatus used in the presentation layer.
     * If the domain status is null or unrecognized, returns AttendanceStatus.UNMARKED.
     *
     * @receiver The domain attendance status (nullable).
     * @return The corresponding presentation AttendanceStatus.
     */
    private val DomainAttendanceStatus?.toPresentationAttendanceStatus: AttendanceStatus
        get() = when (this) {
            com.gopal.attendancetrackersimple.domain.model.db.AttendanceStatus.Present -> AttendanceStatus.PRESENT
            com.gopal.attendancetrackersimple.domain.model.db.AttendanceStatus.Leave -> AttendanceStatus.LEAVE
            com.gopal.attendancetrackersimple.domain.model.db.AttendanceStatus.WFH -> AttendanceStatus.WFH
            com.gopal.attendancetrackersimple.domain.model.db.AttendanceStatus.UnMarked -> AttendanceStatus.UNMARKED
            else -> AttendanceStatus.UNMARKED
        }

    /**
     * Checks if the LocalDate is a weekend (Saturday or Sunday).
     *
     * @return true if the date is a weekend, false otherwise.
     */
    private fun LocalDate.isWeekend(): Boolean {
        return this.dayOfWeek == DayOfWeek.SATURDAY || this.dayOfWeek == DayOfWeek.SUNDAY
    }

    /**
     * Returns the number of days in the given month and year, accounting for leap years.
     *
     * @param month The month.
     * @param year The year.
     * @return The number of days in the month.
     */
    private fun getDaysInMonth(month: Month, year: Int): Int {
        return when (month) {
            Month.JANUARY -> 31
            Month.FEBRUARY -> if (checkIfLeapYear(year)) 29 else 28
            Month.MARCH -> 31
            Month.APRIL -> 30
            Month.MAY -> 31
            Month.JUNE -> 30
            Month.JULY -> 31
            Month.AUGUST -> 31
            Month.SEPTEMBER -> 30
            Month.OCTOBER -> 31
            Month.NOVEMBER -> 30
            Month.DECEMBER -> 31
        }
    }

    /**
     * Checks if the given year is a leap year.
     *
     * @param year The year to check.
     * @return true if the year is a leap year, false otherwise.
     */
    private fun checkIfLeapYear(year: Int): Boolean {
        return (year % 4 == 0 && year % 100 != 0) || (year % 400 == 0)
    }
}