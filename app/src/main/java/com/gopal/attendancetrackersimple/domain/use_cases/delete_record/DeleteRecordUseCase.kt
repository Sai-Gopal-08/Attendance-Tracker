package com.gopal.attendancetrackersimple.domain.use_cases.delete_record

import com.gopal.attendancetrackersimple.data.repository.Repository
import com.gopal.attendancetrackersimple.domain.model.db.AttendanceRecord

class DeleteRecordUseCase(
    private val repository: Repository
) {
    suspend operator fun invoke(attendanceRecord: AttendanceRecord): Int {
        return repository.deleteRecord(attendanceRecord)
    }
}