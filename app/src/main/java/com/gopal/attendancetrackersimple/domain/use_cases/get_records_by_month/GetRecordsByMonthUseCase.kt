package com.gopal.attendancetrackersimple.domain.use_cases.get_records_by_month

import com.gopal.attendancetrackersimple.data.repository.Repository

class GetRecordsByMonthUseCase(
    private val repository: Repository
) {
    operator fun invoke(year: Int, month: Int) = repository.getRecordsForMonth(year, month)
}