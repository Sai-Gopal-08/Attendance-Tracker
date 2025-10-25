package com.gopal.attendancetrackersimple.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import com.gopal.attendancetrackersimple.data.local.dao.AttendanceDao
import com.gopal.attendancetrackersimple.domain.model.db.AttendanceRecord

@Database(entities = [AttendanceRecord::class], version = 1, exportSchema = false)
abstract class AttendanceDatabase: RoomDatabase() {
    abstract fun attendanceDao(): AttendanceDao
}