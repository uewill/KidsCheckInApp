package com.kidscheckin.data.model

import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.UUID

enum class CheckInCategory {
    DAILY_HABIT,    // 日常习惯
    STUDY,          // 学习
    EXERCISE,       // 运动
    CREATIVE,       // 创意
    CHORE           // 家务
}

data class CheckInItem(
    val id: String = UUID.randomUUID().toString(),
    val title: String,
    val category: CheckInCategory,
    val icon: String, // emoji or icon name
    val color: Int,   // color int
    val targetDurationMinutes: Int = 0, // 0 means no timer
    val records: List<CheckInRecord> = emptyList(),
    val createdAt: Long = System.currentTimeMillis()
) {
    fun getRecentRecords(days: Int = 7): List<CheckInRecord> {
        val cutoff = LocalDate.now().minusDays(days.toLong())
        return records.filter { it.date >= cutoff }.sortedBy { it.date }
    }

    fun isCheckedToday(): Boolean {
        val today = LocalDate.now()
        return records.any { it.date == today }
    }

    fun getConsecutiveDays(): Int {
        if (records.isEmpty()) return 0
        val sortedDates = records.map { it.date }.distinct().sortedDescending()
        var consecutive = 0
        var current = LocalDate.now()
        
        for (date in sortedDates) {
            if (date == current || date == current.minusDays(1)) {
                if (date == current) {
                    consecutive++
                    current = current.minusDays(1)
                } else if (date == current) {
                    consecutive++
                    current = current.minusDays(1)
                }
            } else {
                break
            }
        }
        return consecutive
    }

    fun getTotalCount(): Int = records.size
}

data class CheckInRecord(
    val id: String = UUID.randomUUID().toString(),
    val date: LocalDate,
    val completed: Boolean = true,
    val durationSeconds: Int = 0,
    val note: String = "",
    val timestamp: Long = System.currentTimeMillis()
) {
    companion object {
        fun today(): CheckInRecord = CheckInRecord(
            date = LocalDate.now(),
            completed = true
        )
    }
}

// 预设打卡项
val DefaultCheckInItems = listOf(
    CheckInItem(
        title = "刷牙",
        category = CheckInCategory.DAILY_HABIT,
        icon = "🪥",
        color = 0xFFB5E6D6.toInt(),
        targetDurationMinutes = 2
    ),
    CheckInItem(
        title = "喝水",
        category = CheckInCategory.DAILY_HABIT,
        icon = "💧",
        color = 0xFF8ECAE6.toInt(),
        targetDurationMinutes = 0
    ),
    CheckInItem(
        title = "阅读",
        category = CheckInCategory.STUDY,
        icon = "📚",
        color = 0xFFCDB4DB.toInt(),
        targetDurationMinutes = 20
    ),
    CheckInItem(
        title = "运动",
        category = CheckInCategory.EXERCISE,
        icon = "🏃",
        color = 0xFFFFB4A2.toInt(),
        targetDurationMinutes = 15
    ),
    CheckInItem(
        title = "练琴",
        category = CheckInCategory.STUDY,
        icon = "🎹",
        color = 0xFFFFE066.toInt(),
        targetDurationMinutes = 30
    ),
    CheckInItem(
        title = "练字",
        category = CheckInCategory.CREATIVE,
        icon = "✏️",
        color = 0xFFB7E4C7.toInt(),
        targetDurationMinutes = 15
    ),
    CheckInItem(
        title = "整理房间",
        category = CheckInCategory.CHORE,
        icon = "🧹",
        color = 0xFFD4A574.toInt(),
        targetDurationMinutes = 10
    ),
    CheckInItem(
        title = "画画",
        category = CheckInCategory.CREATIVE,
        icon = "🎨",
        color = 0xFFFFB7C5.toInt(),
        targetDurationMinutes = 20
    )
)
