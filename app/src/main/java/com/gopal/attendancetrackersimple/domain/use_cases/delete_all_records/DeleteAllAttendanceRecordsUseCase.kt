package com.gopal.attendancetrackersimple.domain.use_cases.delete_all_records

import com.gopal.attendancetrackersimple.data.repository.Repository

class DeleteAllAttendanceRecordsUseCase(
    private val repository: Repository
) {
    suspend operator fun invoke() {
        repository.deleteAllAttendanceRecords()
    }
}