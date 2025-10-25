package com.gopal.attendancetrackersimple.domain.use_cases.get_all_records

import com.gopal.attendancetrackersimple.data.repository.Repository
import com.gopal.attendancetrackersimple.domain.model.db.AttendanceRecord
import kotlinx.coroutines.flow.Flow

class GetAllAttendanceRecordsUseCase(
    private val repository: Repository
) {
    operator fun invoke(): Flow<List<AttendanceRecord>> {
        return repository.getAllAttendanceRecords()
    }
}