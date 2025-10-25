package com.gopal.attendancetrackersimple.domain.use_cases.update_attendance_record

import com.gopal.attendancetrackersimple.data.repository.Repository
import com.gopal.attendancetrackersimple.domain.model.db.AttendanceRecord

class UpdateAttendanceRecordUseCase(
    private val repository: Repository
) {
    suspend operator fun invoke(attendanceRecord: AttendanceRecord) {
        repository.updateAttendanceRecord(attendanceRecord)
    }
}