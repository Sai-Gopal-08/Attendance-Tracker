package com.gopal.attendancetrackersimple.domain.use_cases.delete_records_by_year

import com.gopal.attendancetrackersimple.data.repository.Repository

class DeleteRecordsByYearUseCase(
    private val repository: Repository
) {
    suspend operator fun invoke(year: Int) {
        repository.deleteRecordsByYear(year)
    }
}