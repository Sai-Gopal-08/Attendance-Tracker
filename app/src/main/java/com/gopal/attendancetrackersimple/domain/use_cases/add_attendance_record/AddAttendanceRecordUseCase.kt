package com.gopal.attendancetrackersimple.domain.use_cases.add_attendance_record

import com.gopal.attendancetrackersimple.data.repository.Repository
import com.gopal.attendancetrackersimple.domain.model.db.AttendanceRecord

class AddAttendanceRecordUseCase(
    private val repository: Repository
) {
    suspend operator fun invoke(attendanceRecord: AttendanceRecord): Long {
        return repository.addAttendanceRecord(attendanceRecord)
    }
}