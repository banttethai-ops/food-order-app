package com.foodorder.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.ui.graphics.vector.ImageVector

/**
 * 导航路由
 */
sealed class Screen(
    val route: String,
    val title: String,
    val icon: ImageVector
) {
    object Order : Screen(
        route = "order",
        title = "报餐",
        icon = Icons.Default.Restaurant
    )
    
    object Admin : Screen(
        route = "admin",
        title = "管理",
        icon = Icons.Default.ManageAccounts
    )
    
    object Window : Screen(
        route = "window",
        title = "窗口",
        icon = Icons.Default.Store
    )
    
    object Statistics : Screen(
        route = "statistics",
        title = "统计",
        icon = Icons.Default.BarChart
    )
}

/**
 * 底部导航项列表
 */
val bottomNavItems = listOf(
    Screen.Order,
    Screen.Admin,
    Screen.Window,
    Screen.Statistics
)
