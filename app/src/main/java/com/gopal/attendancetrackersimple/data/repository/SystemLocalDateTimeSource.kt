package com.gopal.attendancetrackersimple.data.repository

import com.gopal.attendancetrackersimple.domain.repository.LocalDateTimeSource
import kotlinx.datetime.TimeZone
import kotlinx.datetime.number
import kotlinx.datetime.toLocalDateTime
import kotlin.time.Clock
import kotlin.time.ExperimentalTime

class SystemLocalDateTimeSource : LocalDateTimeSource {
    @OptIn(ExperimentalTime::class)
    private val now = Clock.System.now().toLocalDateTime(TimeZone.currentSystemDefault())

    override val currentDay: Int get() = now.day
    override val currentMonth: Int get() = now.month.number
    override val currentYear: Int get() = now.year
}
