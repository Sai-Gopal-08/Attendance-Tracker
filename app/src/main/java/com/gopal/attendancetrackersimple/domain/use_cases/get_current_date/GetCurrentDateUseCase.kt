package com.gopal.attendancetrackersimple.domain.use_cases.get_current_date

import com.gopal.attendancetrackersimple.data.repository.Repository
import com.gopal.attendancetrackersimple.domain.model.MyDate

class GetCurrentDateUseCase(
    private val repository: Repository
) {
    operator fun invoke(): MyDate {
        val day = repository.currentDay
        val month = repository.currentMonth
        val year = repository.currentYear
        return MyDate(year = year, monthNumber = month, dayOfMonth = day)
    }
}