package com.kidscheckin.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.kidscheckin.data.model.*
import com.kidscheckin.ui.screens.BadgeWallScreen
import com.kidscheckin.ui.screens.HomeScreen
import com.kidscheckin.ui.screens.TimerScreen
import java.time.LocalDate

sealed class Screen(val route: String) {
    data object Home : Screen("home")
    data object Timer : Screen("timer/{itemId}") {
        fun createRoute(itemId: String) = "timer/$itemId"
    }
    data object BadgeWall : Screen("badge_wall")
}

@Composable
fun KidsNavHost(
    navController: NavHostController = rememberNavController()
) {
    // 应用状态 - 使用内存存储（实际项目中应使用DataStore）
    var checkInItems by remember { mutableStateOf(DefaultCheckInItems) }
    var badges by remember { mutableStateOf(DefaultBadges) }
    var selectedItem by remember { mutableStateOf<CheckInItem?>(null) }

    // 新解锁奖章（用于动画）
    var newlyUnlockedBadge by remember { mutableStateOf<Badge?>(null) }
    var showBadgeUnlock by remember { mutableStateOf(false) }

    NavHost(
        navController = navController,
        startDestination = Screen.Home.route
    ) {
        composable(Screen.Home.route) {
            HomeScreen(
                checkInItems = checkInItems,
                badges = badges,
                onCheckIn = { item ->
                    // 执行打卡
                    val updatedItem = item.copy(
                        records = item.records + CheckInRecord.today()
                    )
                    checkInItems = checkInItems.map {
                        if (it.id == item.id) updatedItem else it
                    }

                    // 检查奖章解锁
                    val newlyUnlocked = checkBadgeUnlocks(updatedItem, checkInItems, badges)
                    if (newlyUnlocked != null) {
                        badges = badges.map {
                            if (it.id == newlyUnlocked.id) it.copy(
                                isUnlocked = true,
                                unlockedAt = System.currentTimeMillis()
                            ) else it
                        }
                        newlyUnlockedBadge = newlyUnlocked.copy(isUnlocked = true)
                        showBadgeUnlock = true
                    }
                },
                onNavigateToTimer = { item ->
                    selectedItem = item
                    navController.navigate(Screen.Timer.createRoute(item.id))
                },
                onNavigateToBadges = {
                    navController.navigate(Screen.BadgeWall.route)
                }
            )
        }

        composable(Screen.Timer.route) { backStackEntry ->
            val itemId = backStackEntry.arguments?.getString("itemId")
            val item = checkInItems.find { it.id == itemId }
                ?: return@composable

            TimerScreen(
                item = item,
                onNavigateBack = {
                    navController.popBackStack()
                },
                onComplete = {
                    // 计时完成，执行打卡
                    val updatedItem = item.copy(
                        records = item.records + CheckInRecord.today()
                    )
                    checkInItems = checkInItems.map {
                        if (it.id == item.id) updatedItem else it
                    }

                    // 检查奖章解锁
                    val newlyUnlocked = checkBadgeUnlocks(updatedItem, checkInItems, badges)
                    if (newlyUnlocked != null) {
                        badges = badges.map {
                            if (it.id == newlyUnlocked.id) it.copy(
                                isUnlocked = true,
                                unlockedAt = System.currentTimeMillis()
                            ) else it
                        }
                        newlyUnlockedBadge = newlyUnlocked.copy(isUnlocked = true)
                        showBadgeUnlock = true
                    }

                    navController.popBackStack()
                }
            )
        }

        composable(Screen.BadgeWall.route) {
            BadgeWallScreen(
                badges = badges,
                onNavigateBack = {
                    navController.popBackStack()
                }
            )
        }
    }

    // 奖章解锁动画
    if (showBadgeUnlock && newlyUnlockedBadge != null) {
        com.kidscheckin.ui.components.BadgeUnlockAnimation(
            badgeName = newlyUnlockedBadge!!.name,
            badgeIcon = newlyUnlockedBadge!!.icon,
            show = true,
            onComplete = {
                showBadgeUnlock = false
                newlyUnlockedBadge = null
            }
        )
    }
}

/**
 * 检查是否有新奖章解锁
 */
private fun checkBadgeUnlocks(
    updatedItem: CheckInItem,
    allItems: List<CheckInItem>,
    currentBadges: List<Badge>
): Badge? {
    // 获取所有打卡记录
    val allRecords = allItems.flatMap { it.records }
    val today = LocalDate.now()

    // 检查每个未解锁的奖章
    for (badge in currentBadges.filter { !it.isUnlocked }) {
        val isUnlocked = when (val req = badge.requirement) {
            is BadgeRequirement.StreakDays -> {
                updatedItem.getConsecutiveDays() >= req.days
            }
            is BadgeRequirement.TotalCheckIns -> {
                allRecords.size >= req.count
            }
            is BadgeRequirement.CategoryCheckIns -> {
                val categoryRecords = allItems
                    .filter { it.category == req.category }
                    .flatMap { it.records }
                categoryRecords.size >= req.count
            }
            is BadgeRequirement.SpecialCondition -> {
                when (req.conditionName) {
                    "all_completed_one_day" -> {
                        allItems.all { it.isCheckedToday() }
                    }
                    "early_bird" -> {
                        val hour = java.time.LocalTime.now().hour
                        hour < 8 && allRecords.any { it.date == today }
                    }
                    "weekend_warrior" -> {
                        val isWeekend = today.dayOfWeek.value >= 6
                        if (isWeekend) {
                            val yesterday = today.minusDays(1)
                            val isYesterdayWeekend = yesterday.dayOfWeek.value >= 6
                            isYesterdayWeekend && allRecords.any { it.date == today } &&
                                    allRecords.any { it.date == yesterday }
                        } else false
                    }
                    else -> false
                }
            }
        }

        if (isUnlocked) {
            return badge
        }
    }
    return null
}
