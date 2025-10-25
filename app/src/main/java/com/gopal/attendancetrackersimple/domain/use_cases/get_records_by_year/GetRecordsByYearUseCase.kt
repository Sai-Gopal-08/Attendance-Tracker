package com.gopal.attendancetrackersimple.domain.use_cases.get_records_by_year

import com.gopal.attendancetrackersimple.data.repository.Repository

class GetRecordsByYearUseCase(
    private val repository: Repository
) {
    operator fun invoke(year: Int) = repository.getRecordsForYear(year)
}