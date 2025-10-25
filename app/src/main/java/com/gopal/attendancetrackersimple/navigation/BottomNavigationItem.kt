package com.gopal.attendancetrackersimple.navigation

import androidx.annotation.StringRes
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.outlined.Home
import com.gopal.attendancetrackersimple.R
import com.gopal.attendancetrackersimple.presentation.model.CustomIconType

data class BottomNavigationItem(
    @param:StringRes val labelStringRes: Int,
    val route: String,
    val selectedIcon: CustomIconType,
    val unSelectedIcon: CustomIconType,
) {
    companion object {
        val navigationItems = listOf<BottomNavigationItem>(
            BottomNavigationItem(
                labelStringRes = Screen.Home.label,
                route = Screen.Home.route,
                selectedIcon = CustomIconType.VectorIcon(Icons.Filled.Home, Screen.Home.label),
                unSelectedIcon = CustomIconType.VectorIcon(Icons.Outlined.Home, Screen.Home.label)
            ),
            BottomNavigationItem(
                labelStringRes = Screen.AttendanceHistory.label,
                route = Screen.AttendanceHistory.route,
                selectedIcon = CustomIconType.DrawableResourceIcon(
                    R.drawable.history_round_filled,
                    Screen.AttendanceHistory.label
                ),
                unSelectedIcon = CustomIconType.DrawableResourceIcon(
                    R.drawable.history_round_outlined,
                    Screen.AttendanceHistory.label
                )
            )
        )
    }
}
