package com.gopal.attendancetrackersimple.domain.repository

import com.gopal.attendancetrackersimple.domain.model.db.AttendanceRecord
import kotlinx.coroutines.flow.Flow

interface LocalDataSource {

    fun getAllAttendanceRecords(): Flow<List<AttendanceRecord>>

    fun getRecordsForYear(year: Int): Flow<List<AttendanceRecord>>

    fun getRecordsForMonth(year: Int, month: Int): Flow<List<AttendanceRecord>>

    suspend fun getRecordForExactDate(year: Int, month: Int, day: Int): AttendanceRecord?

    suspend fun getYearCount(): Int

    suspend fun getAllYears(): List<Int>

    suspend fun addAttendanceRecord(attendanceRecord: AttendanceRecord): Long

    suspend fun updateAttendanceRecord(attendanceRecord: AttendanceRecord)

    suspend fun updateStatusByDate(day: Int, month: Int, year: Int, status: Int): Int

    suspend fun deleteAllAttendanceRecords()

    suspend fun deleteRecordsByYear(year: Int)

    suspend fun deleteRecord(attendanceRecord: AttendanceRecord): Int
}
