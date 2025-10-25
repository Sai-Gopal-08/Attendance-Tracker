package com.gopal.attendancetrackersimple.domain.use_cases.update_attendance_record

import com.gopal.attendancetrackersimple.data.repository.Repository

class UpdateAttendanceStatusByDate(
    private val repository: Repository
) {
    suspend operator fun invoke(day: Int, month: Int, year: Int, status: Int): Int {
        return repository.updateStatusByDate(day, month, year, status)
    }
}