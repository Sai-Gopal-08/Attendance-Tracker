package com.gopal.attendancetrackersimple.domain.repository

interface LocalDateTimeSource {
    val currentDay: Int
    val currentMonth: Int
    val currentYear: Int
}