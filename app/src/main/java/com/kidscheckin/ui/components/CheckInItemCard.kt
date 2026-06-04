package com.kidscheckin.ui.components

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kidscheckin.data.model.*
import com.kidscheckin.ui.theme.*
import java.time.LocalDate

/**
 * 打卡事项卡片组件
 * 显示标题 + 7天点阵打卡记录
 */
@Composable
fun CheckInItemCard(
    item: CheckInItem,
    onCheckIn: () -> Unit,
    onTimerClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isCheckedToday = item.isCheckedToday()
    val recentRecords = item.getRecentRecords(7)
    val last7Days = (6 downTo 0).map { LocalDate.now().minusDays(it.toLong()) }

    // 打卡动画
    var showCheckAnimation by remember { mutableStateOf(false) }
    val checkScale by animateFloatAsState(
        targetValue = if (showCheckAnimation) 1.3f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "checkScale"
    )

    LaunchedEffect(isCheckedToday) {
        if (isCheckedToday) {
            showCheckAnimation = true
            kotlinx.coroutines.delay(300)
            showCheckAnimation = false
        }
    }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color(item.color).copy(alpha = 0.12f)
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            // 顶部行：图标 + 标题 + 操作按钮
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // 图标
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .background(
                                color = Color(item.color).copy(alpha = 0.3f),
                                shape = CircleShape
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = item.icon,
                            fontSize = 24.sp
                        )
                    }

                    // 标题和连续天数
                    Column {
                        Text(
                            text = item.title,
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Bold,
                                color = TextPrimary
                            )
                        )
                        if (item.getConsecutiveDays() > 0) {
                            Text(
                                text = "🔥 连续 ${item.getConsecutiveDays()} 天",
                                style = MaterialTheme.typography.bodySmall.copy(
                                    color = AccentOrange
                                )
                            )
                        }
                    }
                }

                // 右侧操作区
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // 计时按钮（如果有目标时长）
                    if (item.targetDurationMinutes > 0) {
                        FilledTonalIconButton(
                            onClick = onTimerClick,
                            modifier = Modifier.size(40.dp),
                            colors = IconButtonDefaults.filledTonalIconButtonColors(
                                containerColor = Color(item.color).copy(alpha = 0.3f)
                            )
                        ) {
                            Text("⏱", fontSize = 18.sp)
                        }
                    }

                    // 打卡按钮
                    CheckInButton(
                        isChecked = isCheckedToday,
                        color = Color(item.color),
                        onClick = {
                            if (!isCheckedToday) {
                                onCheckIn()
                            }
                        }
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // 7天点阵打卡记录
            DotMatrixCalendar(
                days = last7Days,
                records = recentRecords,
                accentColor = Color(item.color)
            )
        }
    }
}

/**
 * 打卡按钮
 */
@Composable
private fun CheckInButton(
    isChecked: Boolean,
    color: Color,
    onClick: () -> Unit
) {
    val scale by animateFloatAsState(
        targetValue = if (isChecked) 1.1f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "buttonScale"
    )

    Box(
        modifier = Modifier
            .size(48.dp)
            .scale(scale)
            .background(
                color = if (isChecked) Tertiary else color.copy(alpha = 0.2f),
                shape = CircleShape
            )
            .border(
                width = if (isChecked) 0.dp else 2.dp,
                color = if (isChecked) Color.Transparent else color,
                shape = CircleShape
            )
            .clickable(enabled = !isChecked, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        if (isChecked) {
            Icon(
                imageVector = Icons.Default.Check,
                contentDescription = "已打卡",
                tint = Color.White,
                modifier = Modifier.size(24.dp)
            )
        } else {
            Text(
                text = "✓",
                fontSize = 20.sp,
                color = color,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

/**
 * 点阵日历 - 显示最近7天的打卡状态
 */
@Composable
fun DotMatrixCalendar(
    days: List<LocalDate>,
    records: List<CheckInRecord>,
    accentColor: Color,
    modifier: Modifier = Modifier
) {
    val recordDates = records.filter { it.completed }.map { it.date }.toSet()

    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        days.forEachIndexed { index, date ->
            val isChecked = recordDates.contains(date)
            val isToday = date == LocalDate.now()

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                // 星期文字
                val dayOfWeek = when (date.dayOfWeek.value) {
                    1 -> "一"
                    2 -> "二"
                    3 -> "三"
                    4 -> "四"
                    5 -> "五"
                    6 -> "六"
                    7 -> "日"
                    else -> ""
                }
                Text(
                    text = dayOfWeek,
                    style = MaterialTheme.typography.labelSmall.copy(
                        color = if (isToday) accentColor else TextSecondary
                    )
                )

                // 点阵状态
                val dotScale by animateFloatAsState(
                    targetValue = if (isChecked) 1f else 0.8f,
                    animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
                    label = "dotScale$index"
                )

                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .scale(dotScale)
                        .background(
                            color = when {
                                isChecked -> accentColor
                                isToday -> accentColor.copy(alpha = 0.2f)
                                else -> CheckInPending
                            },
                            shape = CircleShape
                        )
                        .border(
                            width = if (isToday && !isChecked) 2.dp else 0.dp,
                            color = if (isToday && !isChecked) accentColor else Color.Transparent,
                            shape = CircleShape
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    if (isChecked) {
                        Icon(
                            imageVector = Icons.Default.Check,
                            contentDescription = "已打卡",
                            tint = Color.White,
                            modifier = Modifier.size(16.dp)
                        )
                    } else if (isToday) {
                        Text(
                            text = "今",
                            fontSize = 10.sp,
                            color = accentColor,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                // 日期数字
                Text(
                    text = "${date.dayOfMonth}",
                    style = MaterialTheme.typography.labelSmall.copy(
                        color = if (isToday) accentColor else TextSecondary
                    )
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun CheckInItemCardPreview() {
    KidsCheckInTheme {
        Column {
            CheckInItemCard(
                item = CheckInItem(
                    title = "阅读",
                    category = CheckInCategory.STUDY,
                    icon = "📚",
                    color = 0xFFCDB4DB.toInt(),
                    targetDurationMinutes = 20,
                    records = listOf(
                        CheckInRecord(date = LocalDate.now().minusDays(1)),
                        CheckInRecord(date = LocalDate.now().minusDays(2)),
                        CheckInRecord(date = LocalDate.now().minusDays(4))
                    )
                ),
                onCheckIn = {},
                onTimerClick = {}
            )

            CheckInItemCard(
                item = CheckInItem(
                    title = "刷牙",
                    category = CheckInCategory.DAILY_HABIT,
                    icon = "🪥",
                    color = 0xFFB5E6D6.toInt(),
                    targetDurationMinutes = 2,
                    records = listOf(
                        CheckInRecord(date = LocalDate.now()),
                        CheckInRecord(date = LocalDate.now().minusDays(1)),
                        CheckInRecord(date = LocalDate.now().minusDays(2)),
                        CheckInRecord(date = LocalDate.now().minusDays(3)),
                        CheckInRecord(date = LocalDate.now().minusDays(5))
                    )
                ),
                onCheckIn = {},
                onTimerClick = {}
            )
        }
    }
}
