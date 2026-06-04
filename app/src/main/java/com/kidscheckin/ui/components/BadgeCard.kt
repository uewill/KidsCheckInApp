package com.kidscheckin.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kidscheckin.data.model.Badge
import com.kidscheckin.data.model.BadgeTier
import com.kidscheckin.data.model.BadgeType
import com.kidscheckin.data.model.BadgeRequirement
import com.kidscheckin.ui.theme.*

/**
 * 精致奖章卡片组件
 */
@Composable
fun BadgeCard(
    badge: Badge,
    modifier: Modifier = Modifier,
    onClick: () -> Unit = {}
) {
    val isUnlocked = badge.isUnlocked

    // 未解锁时的灰度效果
    val alpha = if (isUnlocked) 1f else 0.5f

    // 解锁时的脉冲动画
    val infiniteTransition = rememberInfiniteTransition(label = "pulse")
    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = if (isUnlocked) 1.05f else 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(2000, easing = EaseInOutSine),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse"
    )

    Card(
        onClick = onClick,
        modifier = modifier
            .scale(pulseScale)
            .alpha(alpha)
            .aspectRatio(0.85f),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isUnlocked) {
                badge.getTierGradient()[1].copy(alpha = 0.15f)
            } else SurfaceVariant
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = if (isUnlocked) 8.dp else 2.dp
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // 奖章图标容器
            Box(
                modifier = Modifier
                    .size(72.dp)
                    .background(
                        brush = if (isUnlocked) {
                            Brush.radialGradient(badge.getTierGradient())
                        } else {
                            Brush.radialGradient(listOf(CheckInPending, CheckInPending))
                        },
                        shape = CircleShape
                    )
                    .border(
                        width = if (isUnlocked) 3.dp else 1.dp,
                        color = if (isUnlocked) badge.getTierColor() else CheckInPending,
                        shape = CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = badge.icon,
                    fontSize = 36.sp
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            // 奖章名称
            Text(
                text = badge.name,
                style = MaterialTheme.typography.titleSmall.copy(
                    fontWeight = FontWeight.Bold,
                    color = if (isUnlocked) TextPrimary else TextSecondary
                ),
                textAlign = TextAlign.Center,
                maxLines = 1
            )

            Spacer(modifier = Modifier.height(4.dp))

            // 奖章描述
            Text(
                text = badge.description,
                style = MaterialTheme.typography.bodySmall.copy(
                    color = if (isUnlocked) TextSecondary else TextSecondary.copy(alpha = 0.6f)
                ),
                textAlign = TextAlign.Center,
                maxLines = 2
            )

            Spacer(modifier = Modifier.height(4.dp))

            // 等级标识
            BadgeTierIndicator(tier = badge.tier, isUnlocked = isUnlocked)
        }
    }
}

/**
 * 奖章等级指示器
 */
@Composable
private fun BadgeTierIndicator(
    tier: BadgeTier,
    isUnlocked: Boolean
) {
    val (text, color) = when (tier) {
        BadgeTier.BRONZE -> "铜" to Bronze
        BadgeTier.SILVER -> "银" to Silver
        BadgeTier.GOLD -> "金" to Gold
        BadgeTier.DIAMOND -> "钻" to AccentBlue
    }

    Box(
        modifier = Modifier
            .background(
                color = if (isUnlocked) color.copy(alpha = 0.2f) else CheckInPending.copy(alpha = 0.3f),
                shape = RoundedCornerShape(12.dp)
            )
            .padding(horizontal = 8.dp, vertical = 2.dp)
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall.copy(
                color = if (isUnlocked) color else TextSecondary,
                fontWeight = FontWeight.Bold
            )
        )
    }
}

/**
 * 奖章统计概览卡片
 */
@Composable
fun BadgeStatsCard(
    totalBadges: Int,
    unlockedBadges: Int,
    modifier: Modifier = Modifier
) {
    val progress = if (totalBadges > 0) unlockedBadges.toFloat() / totalBadges.toFloat() else 0f

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = GoldLight.copy(alpha = 0.5f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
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
                    text = "我的奖章",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "$unlockedBadges / $totalBadges",
                    style = MaterialTheme.typography.headlineMedium.copy(
                        fontWeight = FontWeight.Bold,
                        color = GoldDark
                    )
                )
            }

            // 圆形进度
            Box(
                modifier = Modifier.size(60.dp),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(
                    progress = { progress },
                    modifier = Modifier.fillMaxSize(),
                    color = Gold,
                    trackColor = Gold.copy(alpha = 0.2f),
                    strokeWidth = 6.dp
                )
                Text(
                    text = "${(progress * 100).toInt()}%",
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontWeight = FontWeight.Bold,
                        color = GoldDark
                    )
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun BadgeCardPreview() {
    KidsCheckInTheme {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // 已解锁奖章
            BadgeCard(
                badge = Badge(
                    name = "坚持不懈",
                    description = "连续打卡7天",
                    icon = "🌿",
                    tier = BadgeTier.SILVER,
                    type = BadgeType.STREAK,
                    requirement = BadgeRequirement.StreakDays(7),
                    isUnlocked = true
                ),
                modifier = Modifier.size(160.dp)
            )

            // 未解锁奖章
            BadgeCard(
                badge = Badge(
                    name = "习惯达人",
                    description = "连续打卡21天",
                    icon = "🌳",
                    tier = BadgeTier.GOLD,
                    type = BadgeType.STREAK,
                    requirement = BadgeRequirement.StreakDays(21),
                    isUnlocked = false
                ),
                modifier = Modifier.size(160.dp)
            )

            BadgeStatsCard(
                totalBadges = 15,
                unlockedBadges = 7
            )
        }
    }
}
