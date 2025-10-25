package com.gopal.attendancetrackersimple.navigation

import androidx.compose.foundation.layout.size
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.stringResource
import com.gopal.attendancetrackersimple.R
import com.gopal.attendancetrackersimple.presentation.common.CustomIcon
import com.gopal.attendancetrackersimple.util.BOTTOM_NAV_ICON_SIZE

@Composable
fun BottomNavigationBar(
    selectedItemIndex: Int,
    onBottomNavItemClick: (route: String) -> Unit,
    modifier: Modifier = Modifier,
    bottomNavigationItems: List<BottomNavigationItem> = BottomNavigationItem.navigationItems,
) {

    NavigationBar(
        modifier = modifier,
        containerColor = colorResource(R.color.screen_bg)
    ) {
        bottomNavigationItems.forEachIndexed { index, item ->
            val isSelected = selectedItemIndex == index
            NavigationBarItem(
                selected = isSelected,
                onClick = { onBottomNavItemClick(item.route) },
                icon = {
                    BottomNavigationIcon(item = item, isSelected = isSelected)
                },
                label = { Text(text = stringResource(id = item.labelStringRes)) },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = colorResource(R.color.bottom_nav_selected),
                    unselectedIconColor = colorResource(R.color.bottom_nav_unselected),
                    selectedTextColor = colorResource(R.color.bottom_nav_selected),
                    unselectedTextColor = colorResource(R.color.bottom_nav_unselected),
                    indicatorColor = colorResource(R.color.bottom_nav_selected)
                )
            )
        }
    }
}

@Composable
private fun BottomNavigationIcon(
    item: BottomNavigationItem,
    isSelected: Boolean
) {
    CustomIcon(
        customIconType = if (isSelected) item.selectedIcon else item.unSelectedIcon,
        modifier = Modifier.size(BOTTOM_NAV_ICON_SIZE),
        tint = if (isSelected) colorResource(R.color.bottom_nav_icon_selected_tint) else colorResource(R.color.bottom_nav_unselected)
    )
}