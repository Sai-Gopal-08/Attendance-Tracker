package com.gopal.attendancetrackersimple.domain.model.db

import com.gopal.attendancetrackersimple.util.LEAVE_DATABASE_VALUE
import com.gopal.attendancetrackersimple.util.PRESENT_DATABASE_VALUE
import com.gopal.attendancetrackersimple.util.UNMARKED_DATABASE_VALUE
import com.gopal.attendancetrackersimple.util.WFH_DATABASE_VALUE

sealed interface AttendanceStatus {
    val dataBaseValue: Int
    object Present : AttendanceStatus {
        override val dataBaseValue = PRESENT_DATABASE_VALUE
    }
    object Leave : AttendanceStatus {
        override val dataBaseValue = LEAVE_DATABASE_VALUE
    }
    object WFH : AttendanceStatus {
        override val dataBaseValue = WFH_DATABASE_VALUE
    }
    object UnMarked : AttendanceStatus {
        override val dataBaseValue = UNMARKED_DATABASE_VALUE
    }
}