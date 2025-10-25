package com.gopal.attendancetrackersimple.data.repository

import com.gopal.attendancetrackersimple.domain.model.db.AttendanceRecord
import com.gopal.attendancetrackersimple.domain.repository.LocalDataSource
import com.gopal.attendancetrackersimple.domain.repository.LocalDateTimeSource
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class Repository @Inject constructor(
    private val localDataSource: LocalDataSource,
    private val localDateTimeSource: LocalDateTimeSource
) {

    val currentDay: Int get() = localDateTimeSource.currentDay
    val currentMonth: Int get() = localDateTimeSource.currentMonth
    val currentYear: Int get() = localDateTimeSource.currentYear

    fun getAllAttendanceRecords(): Flow<List<AttendanceRecord>> {
        return localDataSource.getAllAttendanceRecords()
    }

    fun getRecordsForYear(year: Int): Flow<List<AttendanceRecord>> {
        return localDataSource.getRecordsForYear(year)
    }

    fun getRecordsForMonth(year: Int, month: Int): Flow<List<AttendanceRecord>> {
        return localDataSource.getRecordsForMonth(year, month)
    }

    suspend fun getRecordForExactDate(year: Int, month: Int, day: Int): AttendanceRecord? {
        return localDataSource.getRecordForExactDate(year, month, day)
    }

    suspend fun getYearCount(): Int {
        return localDataSource.getYearCount()
    }

    suspend fun getAllYears(): List<Int> {
        return localDataSource.getAllYears()
    }

    suspend fun addAttendanceRecord(attendanceRecord: AttendanceRecord): Long {
        return localDataSource.addAttendanceRecord(attendanceRecord)
    }

    suspend fun updateAttendanceRecord(attendanceRecord: AttendanceRecord) {
        localDataSource.updateAttendanceRecord(attendanceRecord)
    }

    suspend fun updateStatusByDate(day: Int, month: Int, year: Int, status: Int): Int {
        return localDataSource.updateStatusByDate(day, month, year, status)
    }

    suspend fun deleteAllAttendanceRecords() {
        localDataSource.deleteAllAttendanceRecords()
    }

    suspend fun deleteRecordsByYear(year: Int) {
        localDataSource.deleteRecordsByYear(year)
    }

    suspend fun deleteRecord(attendanceRecord: AttendanceRecord): Int {
        return localDataSource.deleteRecord(attendanceRecord)
    }
}
