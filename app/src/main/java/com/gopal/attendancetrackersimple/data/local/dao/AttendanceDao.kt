package com.gopal.attendancetrackersimple.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.gopal.attendancetrackersimple.domain.model.db.AttendanceRecord
import com.gopal.attendancetrackersimple.util.ATTENDANCE_TRACKER_DATABASE_TABLE_NAME
import kotlinx.coroutines.flow.Flow

@Dao
interface AttendanceDao {

    @Query("SELECT * FROM $ATTENDANCE_TRACKER_DATABASE_TABLE_NAME")
    fun getAllAttendanceRecords(): Flow<List<AttendanceRecord>>

    @Query("SELECT * FROM $ATTENDANCE_TRACKER_DATABASE_TABLE_NAME WHERE year = :year")
    fun getRecordsForYear(year: Int): Flow<List<AttendanceRecord>>

    @Query("SELECT * FROM $ATTENDANCE_TRACKER_DATABASE_TABLE_NAME WHERE year = :year AND databaseMonthValue = :month")
    fun getRecordsForMonth(year: Int, month: Int): Flow<List<AttendanceRecord>>

    @Query("SELECT * FROM $ATTENDANCE_TRACKER_DATABASE_TABLE_NAME WHERE year = :year AND databaseMonthValue = :month AND day = :day")
    suspend fun getRecordForExactDate(year: Int, month: Int, day: Int): AttendanceRecord?

    @Query("SELECT COUNT(DISTINCT year) FROM $ATTENDANCE_TRACKER_DATABASE_TABLE_NAME")
    suspend fun getYearCount(): Int

    @Query("SELECT DISTINCT year FROM $ATTENDANCE_TRACKER_DATABASE_TABLE_NAME ORDER BY year")
    suspend fun getAllYears(): List<Int>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun addAttendanceRecord(attendanceRecord: AttendanceRecord): Long

    @Update(onConflict = OnConflictStrategy.REPLACE)
    suspend fun updateAttendanceRecord(attendanceRecord: AttendanceRecord)

    @Query("""
    UPDATE $ATTENDANCE_TRACKER_DATABASE_TABLE_NAME 
    SET dataBaseAttendanceStatusValue = :status 
    WHERE day = :day AND databaseMonthValue = :month AND year = :year
""")
    suspend fun updateStatusByDate(day: Int, month: Int, year: Int, status: Int): Int

    @Query("DELETE FROM $ATTENDANCE_TRACKER_DATABASE_TABLE_NAME")
    suspend fun deleteAllAttendanceRecords()

    @Query("DELETE FROM $ATTENDANCE_TRACKER_DATABASE_TABLE_NAME WHERE year = :year")
    suspend fun deleteRecordsByYear(year: Int)

    @Delete
    suspend fun deleteRecord(attendanceRecord: AttendanceRecord): Int

}