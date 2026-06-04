package com.kidscheckin.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.kidscheckin.data.model.*
import com.kidscheckin.ui.components.BadgeCard
import com.kidscheckin.ui.components.BadgeStatsCard
import com.kidscheckin.ui.theme.*

/**
 * 勋章墙页面
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BadgeWallScreen(
    badges: List<Badge>,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val unlockedCount = badges.count { it.isUnlocked }
    val totalCount = badges.size

    // 按类型分组
    val streakBadges = badges.filter { it.type == BadgeType.STREAK }
    val totalBadges = badges.filter { it.type == BadgeType.TOTAL }
    val categoryBadges = badges.filter { it.type == BadgeType.CATEGORY }
    val specialBadges = badges.filter { it.type == BadgeType.SPECIAL }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "我的勋章墙",
                        style = MaterialTheme.typography.headlineMedium.copy(
                            fontWeight = FontWeight.Bold
                        )
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "返回"
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Background
                )
            )
        },
        containerColor = Background
    ) { paddingValues ->
        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            modifier = modifier
                .fillMaxSize()
                .padding(paddingValues),
            contentPadding = PaddingValues(16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // 统计概览
            item(span = { androidx.compose.foundation.lazy.grid.GridItemSpan(2) }) {
                BadgeStatsCard(
                    totalBadges = totalCount,
                    unlockedBadges = unlockedCount
                )
            }

            // 连续打卡奖章
            if (streakBadges.isNotEmpty()) {
                item(span = { androidx.compose.foundation.lazy.grid.GridItemSpan(2) }) {
                    BadgeCategoryHeader(
                        title = "连续打卡",
                        icon = "🔥",
                        description = "坚持就是胜利"
                    )
                }
                items(streakBadges) { badge ->
                    BadgeCard(badge = badge)
                }
            }

            // 累计打卡奖章
            if (totalBadges.isNotEmpty()) {
                item(span = { androidx.compose.foundation.lazy.grid.GridItemSpan(2) }) {
                    BadgeCategoryHeader(
                        title = "累计成就",
                        icon = "📊",
                        description = "积少成多"
                    )
                }
                items(totalBadges) { badge ->
                    BadgeCard(badge = badge)
                }
            }

            // 分类奖章
            if (categoryBadges.isNotEmpty()) {
                item(span = { androidx.compose.foundation.lazy.grid.GridItemSpan(2) }) {
                    BadgeCategoryHeader(
                        title = "分类达人",
                        icon = "🎯",
                        description = "全面发展"
                    )
                }
                items(categoryBadges) { badge ->
                    BadgeCard(badge = badge)
                }
            }

            // 特殊奖章
            if (specialBadges.isNotEmpty()) {
                item(span = { androidx.compose.foundation.lazy.grid.GridItemSpan(2) }) {
                    BadgeCategoryHeader(
                        title = "特殊成就",
                        icon = "✨",
                        description = "独一无二"
                    )
                }
                items(specialBadges) { badge ->
                    BadgeCard(badge = badge)
                }
            }

            // 底部间距
            item(span = { androidx.compose.foundation.lazy.grid.GridItemSpan(2) }) {
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}

/**
 * 奖章分类标题
 */
@Composable
private fun BadgeCategoryHeader(
    title: String,
    icon: String,
    description: String
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 16.dp, bottom = 4.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(text = icon, fontSize = 20.sp)
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge.copy(
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )
            )
        }
        Text(
            text = description,
            style = MaterialTheme.typography.bodyMedium.copy(
                color = TextSecondary
            ),
            modifier = Modifier.padding(start = 28.dp)
        )
    }
}

@Preview(showBackground = true)
@Composable
fun BadgeWallScreenPreview() {
    KidsCheckInTheme {
        BadgeWallScreen(
            badges = DefaultBadges.mapIndexed { index, badge ->
                badge.copy(isUnlocked = index < 5)
            },
            onNavigateBack = {}
        )
    }
}
