package com.kidscheckin.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kidscheckin.data.model.*
import com.kidscheckin.ui.components.*
import com.kidscheckin.ui.theme.*
import java.time.LocalDate

/**
 * 首页 - 打卡事项列表
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    checkInItems: List<CheckInItem>,
    badges: List<Badge>,
    onCheckIn: (CheckInItem) -> Unit,
    onNavigateToTimer: (CheckInItem) -> Unit,
    onNavigateToBadges: () -> Unit,
    modifier: Modifier = Modifier
) {
    val todayCheckedCount = checkInItems.count { it.isCheckedToday() }
    val totalCount = checkInItems.size
    val todayProgress = if (totalCount > 0) todayCheckedCount.toFloat() / totalCount.toFloat() else 0f

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "小朋友打卡",
                            style = MaterialTheme.typography.headlineMedium.copy(
                                fontWeight = FontWeight.Bold
                            )
                        )
                        Text(
                            text = "今天也要加油哦！",
                            style = MaterialTheme.typography.bodyMedium.copy(
                                color = TextSecondary
                            )
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Background
                ),
                actions = {
                    // 奖章墙入口
                    BadgesQuickAccess(
                        unlockedCount = badges.count { it.isUnlocked },
                        totalCount = badges.size,
                        onClick = onNavigateToBadges
                    )
                }
            )
        },
        containerColor = Background
    ) { paddingValues ->
        LazyColumn(
            modifier = modifier
                .fillMaxSize()
                .padding(paddingValues),
            contentPadding = PaddingValues(vertical = 8.dp)
        ) {
            // 今日进度概览
            item {
                TodayProgressCard(
                    checkedCount = todayCheckedCount,
                    totalCount = totalCount,
                    progress = todayProgress
                )
            }

            // 打卡事项列表
            items(checkInItems) { item ->
                CheckInItemCard(
                    item = item,
                    onCheckIn = { onCheckIn(item) },
                    onTimerClick = { onNavigateToTimer(item) }
                )
            }

            // 底部间距
            item {
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}

/**
 * 今日进度卡片
 */
@Composable
private fun TodayProgressCard(
    checkedCount: Int,
    totalCount: Int,
    progress: Float
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = PrimaryLight.copy(alpha = 0.3f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "今日进度",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "$checkedCount / $totalCount 项完成",
                    style = MaterialTheme.typography.bodyLarge.copy(
                        color = TextSecondary
                    )
                )
            }

            // 圆形进度
            Box(
                modifier = Modifier.size(64.dp),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(
                    progress = { progress },
                    modifier = Modifier.fillMaxSize(),
                    color = Primary,
                    trackColor = Primary.copy(alpha = 0.2f),
                    strokeWidth = 8.dp
                )
                Text(
                    text = "${(progress * 100).toInt()}%",
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontWeight = FontWeight.Bold,
                        color = PrimaryDark
                    )
                )
            }
        }
    }
}

/**
 * 奖章快速入口
 */
@Composable
private fun BadgesQuickAccess(
    unlockedCount: Int,
    totalCount: Int,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .padding(end = 16.dp)
            .clip(RoundedCornerShape(20.dp))
            .background(GoldLight.copy(alpha = 0.5f))
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Text("🏅", fontSize = 20.sp)
        Text(
            text = "$unlockedCount/$totalCount",
            style = MaterialTheme.typography.labelLarge.copy(
                fontWeight = FontWeight.Bold,
                color = GoldDark
            )
        )
    }
}

@Preview(showBackground = true)
@Composable
fun HomeScreenPreview() {
    KidsCheckInTheme {
        HomeScreen(
            checkInItems = listOf(
                CheckInItem(
                    title = "刷牙",
                    category = CheckInCategory.DAILY_HABIT,
                    icon = "🪥",
                    color = 0xFFB5E6D6.toInt(),
                    targetDurationMinutes = 2,
                    records = listOf(
                        CheckInRecord(date = LocalDate.now()),
                        CheckInRecord(date = LocalDate.now().minusDays(1)),
                        CheckInRecord(date = LocalDate.now().minusDays(2))
                    )
                ),
                CheckInItem(
                    title = "阅读",
                    category = CheckInCategory.STUDY,
                    icon = "📚",
                    color = 0xFFCDB4DB.toInt(),
                    targetDurationMinutes = 20,
                    records = listOf(
                        CheckInRecord(date = LocalDate.now().minusDays(1))
                    )
                ),
                CheckInItem(
                    title = "运动",
                    category = CheckInCategory.EXERCISE,
                    icon = "🏃",
                    color = 0xFFFFB4A2.toInt(),
                    targetDurationMinutes = 15,
                    records = emptyList()
                )
            ),
            badges = DefaultBadges,
            onCheckIn = {},
            onNavigateToTimer = {},
            onNavigateToBadges = {}
        )
    }
}
