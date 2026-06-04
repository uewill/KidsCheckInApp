package com.kidscheckin.data.model

import androidx.compose.ui.graphics.Color
import com.kidscheckin.ui.theme.*
import java.util.UUID

enum class BadgeTier {
    BRONZE,    // 铜
    SILVER,    // 银
    GOLD,      // 金
    DIAMOND    // 钻石
}

enum class BadgeType {
    STREAK,        // 连续打卡
    TOTAL,         // 累计打卡
    CATEGORY,      // 分类成就
    SPECIAL        // 特殊成就
}

data class Badge(
    val id: String = UUID.randomUUID().toString(),
    val name: String,
    val description: String,
    val icon: String, // emoji
    val tier: BadgeTier,
    val type: BadgeType,
    val requirement: BadgeRequirement,
    val isUnlocked: Boolean = false,
    val unlockedAt: Long? = null
) {
    fun getTierColor(): Color = when (tier) {
        BadgeTier.BRONZE -> Bronze
        BadgeTier.SILVER -> Silver
        BadgeTier.GOLD -> Gold
        BadgeTier.DIAMOND -> AccentBlue
    }

    fun getTierGradient(): List<Color> = when (tier) {
        BadgeTier.BRONZE -> listOf(Color(0xFFCD7F32), Color(0xFFD4A574), Color(0xFFCD7F32))
        BadgeTier.SILVER -> listOf(Color(0xFFC0C0C0), Color(0xFFE8E8E8), Color(0xFFC0C0C0))
        BadgeTier.GOLD -> listOf(Color(0xFFFFD700), Color(0xFFFFF8DC), Color(0xFFFFD700))
        BadgeTier.DIAMOND -> listOf(Color(0xFF00CED1), Color(0xFFE0FFFF), Color(0xFF00CED1))
    }
}

sealed class BadgeRequirement {
    data class StreakDays(val days: Int) : BadgeRequirement()
    data class TotalCheckIns(val count: Int) : BadgeRequirement()
    data class CategoryCheckIns(val category: CheckInCategory, val count: Int) : BadgeRequirement()
    data class SpecialCondition(val conditionName: String) : BadgeRequirement()
}

// 预设奖章
val DefaultBadges = listOf(
    // 连续打卡奖章
    Badge(
        name = "初出茅庐",
        description = "连续打卡3天",
        icon = "🌱",
        tier = BadgeTier.BRONZE,
        type = BadgeType.STREAK,
        requirement = BadgeRequirement.StreakDays(3)
    ),
    Badge(
        name = "坚持不懈",
        description = "连续打卡7天",
        icon = "🌿",
        tier = BadgeTier.SILVER,
        type = BadgeType.STREAK,
        requirement = BadgeRequirement.StreakDays(7)
    ),
    Badge(
        name = "习惯达人",
        description = "连续打卡21天",
        icon = "🌳",
        tier = BadgeTier.GOLD,
        type = BadgeType.STREAK,
        requirement = BadgeRequirement.StreakDays(21)
    ),
    Badge(
        name = "传奇之星",
        description = "连续打卡100天",
        icon = "⭐",
        tier = BadgeTier.DIAMOND,
        type = BadgeType.STREAK,
        requirement = BadgeRequirement.StreakDays(100)
    ),
    // 累计打卡奖章
    Badge(
        name = "小小尝试",
        description = "累计打卡10次",
        icon = "🥚",
        tier = BadgeTier.BRONZE,
        type = BadgeType.TOTAL,
        requirement = BadgeRequirement.TotalCheckIns(10)
    ),
    Badge(
        name = "稳步前行",
        description = "累计打卡50次",
        icon = "🐣",
        tier = BadgeTier.SILVER,
        type = BadgeType.TOTAL,
        requirement = BadgeRequirement.TotalCheckIns(50)
    ),
    Badge(
        name = "打卡大师",
        description = "累计打卡200次",
        icon = "🦅",
        tier = BadgeTier.GOLD,
        type = BadgeType.TOTAL,
        requirement = BadgeRequirement.TotalCheckIns(200)
    ),
    Badge(
        name = "无敌王者",
        description = "累计打卡500次",
        icon = "👑",
        tier = BadgeTier.DIAMOND,
        type = BadgeType.TOTAL,
        requirement = BadgeRequirement.TotalCheckIns(500)
    ),
    // 分类奖章
    Badge(
        name = "健康卫士",
        description = "日常习惯打卡30次",
        icon = "🛡️",
        tier = BadgeTier.SILVER,
        type = BadgeType.CATEGORY,
        requirement = BadgeRequirement.CategoryCheckIns(CheckInCategory.DAILY_HABIT, 30)
    ),
    Badge(
        name = "小学霸",
        description = "学习类打卡30次",
        icon = "🎓",
        tier = BadgeTier.SILVER,
        type = BadgeType.CATEGORY,
        requirement = BadgeRequirement.CategoryCheckIns(CheckInCategory.STUDY, 30)
    ),
    Badge(
        name = "运动健将",
        description = "运动打卡30次",
        icon = "🏆",
        tier = BadgeTier.SILVER,
        type = BadgeType.CATEGORY,
        requirement = BadgeRequirement.CategoryCheckIns(CheckInCategory.EXERCISE, 30)
    ),
    Badge(
        name = "创意天才",
        description = "创意类打卡30次",
        icon = "💡",
        tier = BadgeTier.SILVER,
        type = BadgeType.CATEGORY,
        requirement = BadgeRequirement.CategoryCheckIns(CheckInCategory.CREATIVE, 30)
    ),
    // 特殊奖章
    Badge(
        name = "完美一天",
        description = "一天内完成所有打卡",
        icon = "🌈",
        tier = BadgeTier.GOLD,
        type = BadgeType.SPECIAL,
        requirement = BadgeRequirement.SpecialCondition("all_completed_one_day")
    ),
    Badge(
        name = "早起鸟儿",
        description = "早上8点前完成打卡",
        icon = "🐦",
        tier = BadgeTier.BRONZE,
        type = BadgeType.SPECIAL,
        requirement = BadgeRequirement.SpecialCondition("early_bird")
    ),
    Badge(
        name = "周末战士",
        description = "周末连续两天都打卡",
        icon = "🎯",
        tier = BadgeTier.SILVER,
        type = BadgeType.SPECIAL,
        requirement = BadgeRequirement.SpecialCondition("weekend_warrior")
    )
)
