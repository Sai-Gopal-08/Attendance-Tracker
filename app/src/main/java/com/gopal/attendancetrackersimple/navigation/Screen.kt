package com.gopal.attendancetrackersimple.navigation

import androidx.annotation.StringRes
import com.gopal.attendancetrackersimple.R

sealed interface Screen {
    val route: String
    @get:StringRes
    val label: Int
    data object Home: Screen {
        override val route: String
            get() = "home_screen"
        override val label: Int
            get() = R.string.bottomNav_home_title
    }
    data object AttendanceHistory: Screen {
        override val route: String
            get() = "attendance_history_screen"
        override val label: Int
            get() = R.string.bottomNav_history_title
    }

}