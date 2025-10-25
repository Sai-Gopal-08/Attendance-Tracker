package com.gopal.attendancetrackersimple.domain.model.db

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import com.gopal.attendancetrackersimple.util.ATTENDANCE_TRACKER_DATABASE_TABLE_NAME
import kotlinx.serialization.Serializable

@Serializable
@Entity(
    tableName = ATTENDANCE_TRACKER_DATABASE_TABLE_NAME,
    indices = [Index(value = ["day", "databaseMonthValue", "year"], unique = true)]
)
data class AttendanceRecord(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val day: Int,
    val databaseMonthValue: Int,
    val year: Int,
    val dataBaseAttendanceStatusValue: Int
)