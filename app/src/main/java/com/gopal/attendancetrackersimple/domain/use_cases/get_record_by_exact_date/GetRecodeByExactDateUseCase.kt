package com.gopal.attendancetrackersimple.domain.use_cases.get_record_by_exact_date

import com.gopal.attendancetrackersimple.data.repository.Repository
import com.gopal.attendancetrackersimple.domain.model.db.AttendanceRecord

class GetRecodeByExactDateUseCase(
    private val repository: Repository
) {
    suspend operator fun invoke(day: Int, month: Int, year: Int): AttendanceRecord? {
        return repository.getRecordForExactDate(year, month, day)
    }
}