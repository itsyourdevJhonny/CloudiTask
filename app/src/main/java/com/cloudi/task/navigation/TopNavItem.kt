package com.cloudi.task.navigation

import androidx.annotation.DrawableRes
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.ui.graphics.vector.ImageVector
import com.cloudi.task.R

data class TopNavItem(
    val route: String,
    val label: String,
    @DrawableRes val icon: Int
)

val topNavItems = listOf(
    TopNavItem("calendar_tab", "Calendar", R.drawable.calendar),
    TopNavItem("home_tab", "Home", R.drawable.home),
    TopNavItem("profile_tab", "Profile", R.drawable.profile_nav),
//    TopNavItem("pending_tab", "Pending", R.drawable.pending),
)