package com.gopal.attendancetrackersimple

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.gopal.attendancetrackersimple.domain.use_cases.UseCases
import com.gopal.attendancetrackersimple.presentation.attendance_history_screen.HistoryViewModel
import com.gopal.attendancetrackersimple.presentation.home_screen.HomeViewModel
import com.gopal.attendancetrackersimple.util.AttendanceDateUtil
import com.gopal.attendancetrackersimple.util.StringResolver
import javax.inject.Inject

@Suppress("UNCHECKED_CAST")
class MyViewModelFactory @Inject constructor(
    private val useCases: UseCases,
    private val stringResolver: StringResolver,
    private val attendanceDateUtil: AttendanceDateUtil
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(HomeViewModel::class.java)) {
            return HomeViewModel(useCases, stringResolver, attendanceDateUtil) as T
        } else if (modelClass.isAssignableFrom(HistoryViewModel::class.java)) {
            return HistoryViewModel(useCases, stringResolver, attendanceDateUtil) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}