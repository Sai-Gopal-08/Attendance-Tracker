package com.gopal.attendancetrackersimple.data.repository

import com.gopal.attendancetrackersimple.data.local.AttendanceDatabase
import com.gopal.attendancetrackersimple.data.local.dao.AttendanceDao
import com.gopal.attendancetrackersimple.domain.model.db.AttendanceRecord
import com.gopal.attendancetrackersimple.domain.repository.LocalDataSource
import kotlinx.coroutines.flow.Flow

class LocalDataSourceImpl(
    attendanceDatabase: AttendanceDatabase
) : LocalDataSource {
    private val attendanceDao: AttendanceDao = attendanceDatabase.attendanceDao()

    override fun getAllAttendanceRecords(): Flow<List<AttendanceRecord>> {
        return attendanceDao.getAllAttendanceRecords()
    }

    override fun getRecordsForYear(year: Int): Flow<List<AttendanceRecord>> {
        return attendanceDao.getRecordsForYear(year)
    }

    override fun getRecordsForMonth(year: Int, month: Int): Flow<List<AttendanceRecord>> {
        return attendanceDao.getRecordsForMonth(year, month)
    }

    override suspend fun getRecordForExactDate(year: Int, month: Int, day: Int): AttendanceRecord? {
        return attendanceDao.getRecordForExactDate(year, month, day)
    }

    override suspend fun getYearCount(): Int {
        return attendanceDao.getYearCount()
    }

    override suspend fun getAllYears(): List<Int> {
        return attendanceDao.getAllYears()
    }

    override suspend fun addAttendanceRecord(attendanceRecord: AttendanceRecord): Long {
        return attendanceDao.addAttendanceRecord(attendanceRecord)
    }

    override suspend fun updateAttendanceRecord(attendanceRecord: AttendanceRecord) {
        attendanceDao.updateAttendanceRecord(attendanceRecord)
    }

    override suspend fun updateStatusByDate(day: Int, month: Int, year: Int, status: Int): Int {
        return attendanceDao.updateStatusByDate(day, month, year, status)
    }

    override suspend fun deleteAllAttendanceRecords() {
        attendanceDao.deleteAllAttendanceRecords()
    }

    override suspend fun deleteRecordsByYear(year: Int) {
        attendanceDao.deleteRecordsByYear(year)
    }

    override suspend fun deleteRecord(attendanceRecord: AttendanceRecord): Int {
        return attendanceDao.deleteRecord(attendanceRecord)
    }
}
