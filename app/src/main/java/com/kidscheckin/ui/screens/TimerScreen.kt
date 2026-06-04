package com.kidscheckin.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kidscheckin.data.model.*
import com.kidscheckin.ui.components.*
import com.kidscheckin.ui.theme.*
import kotlinx.coroutines.delay

/**
 * 计时器页面 - 萌宠计时
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TimerScreen(
    item: CheckInItem,
    onNavigateBack: () -> Unit,
    onComplete: () -> Unit,
    modifier: Modifier = Modifier
) {
    val totalSeconds = item.targetDurationMinutes * 60
    var remainingSeconds by remember { mutableIntStateOf(totalSeconds) }
    var isRunning by remember { mutableStateOf(false) }
    var isPaused by remember { mutableStateOf(false) }
    var showCelebration by remember { mutableStateOf(false) }

    // 计时器逻辑
    LaunchedEffect(isRunning, remainingSeconds) {
        if (isRunning && remainingSeconds > 0) {
            delay(1000)
            remainingSeconds--
        } else if (remainingSeconds <= 0 && isRunning) {
            isRunning = false
            showCelebration = true
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = item.title,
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
        Column(
            modifier = modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceEvenly
        ) {
            // 顶部信息
            TimerInfoCard(item = item)

            // 萌宠计时器
            CutePetTimer(
                totalSeconds = totalSeconds,
                remainingSeconds = remainingSeconds,
                isRunning = isRunning,
                onComplete = {
                    showCelebration = true
                }
            )

            // 时间显示
            Text(
                text = formatTime(remainingSeconds),
                style = MaterialTheme.typography.displayLarge.copy(
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )
            )

            // 控制按钮
            TimerControlButtons(
                isRunning = isRunning,
                onStart = { isRunning = true },
                onPause = {
                    isRunning = false
                    isPaused = true
                },
                onReset = {
                    isRunning = false
                    isPaused = false
                    remainingSeconds = totalSeconds
                },
                onComplete = {
                    isRunning = false
                    showCelebration = true
                }
            )

            // 提示文字
            Text(
                text = if (remainingSeconds <= 0) "计时完成！打卡成功！" 
                       else if (isRunning) "加油！坚持就是胜利！"
                       else if (isPaused) "已暂停，点击继续"
                       else "点击开始计时",
                style = MaterialTheme.typography.bodyLarge.copy(
                    color = if (remainingSeconds <= 0) Tertiary else TextSecondary
                )
            )
        }
    }

    // 庆祝动画
    CelebrationAnimation(
        show = showCelebration,
        message = "太棒了！",
        subMessage = "${item.title} 打卡成功",
        onAnimationComplete = {
            showCelebration = false
            onComplete()
        }
    )
}

/**
 * 计时器信息卡片
 */
@Composable
private fun TimerInfoCard(item: CheckInItem) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color(item.color).copy(alpha = 0.15f)
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceAround,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // 图标
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .background(
                        color = Color(item.color).copy(alpha = 0.3f),
                        shape = CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(text = item.icon, fontSize = 28.sp)
            }

            // 信息
            Column(
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "目标时长",
                    style = MaterialTheme.typography.bodyMedium.copy(
                        color = TextSecondary
                    )
                )
                Text(
                    text = "${item.targetDurationMinutes} 分钟",
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )
                )
            }

            // 连续天数
            if (item.getConsecutiveDays() > 0) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "连续打卡",
                        style = MaterialTheme.typography.bodyMedium.copy(
                            color = TextSecondary
                        )
                    )
                    Text(
                        text = "${item.getConsecutiveDays()} 天",
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.Bold,
                            color = AccentOrange
                        )
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun TimerScreenPreview() {
    KidsCheckInTheme {
        TimerScreen(
            item = CheckInItem(
                title = "阅读",
                category = CheckInCategory.STUDY,
                icon = "📚",
                color = 0xFFCDB4DB.toInt(),
                targetDurationMinutes = 1,
                records = listOf(
                    CheckInRecord(date = LocalDate.now().minusDays(1)),
                    CheckInRecord(date = LocalDate.now().minusDays(2))
                )
            ),
            onNavigateBack = {},
            onComplete = {}
        )
    }
}
