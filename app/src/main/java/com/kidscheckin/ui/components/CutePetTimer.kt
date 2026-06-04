package com.kidscheckin.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kidscheckin.ui.theme.*
import kotlinx.coroutines.delay
import kotlin.math.*

/**
 * 萌宠计时器组件
 * 背景是可爱的萌宠，上面覆盖圆盘式进度条（类似贪吃豆）
 */
@Composable
fun CutePetTimer(
    totalSeconds: Int,
    remainingSeconds: Int,
    isRunning: Boolean,
    onComplete: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val progress = if (totalSeconds > 0) {
        1f - (remainingSeconds.toFloat() / totalSeconds.toFloat())
    } else 0f

    // 动画效果 - 萌宠呼吸动画
    val infiniteTransition = rememberInfiniteTransition(label = "breathing")
    val scale by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.05f,
        animationSpec = infiniteRepeatable(
            animation = tween(2000, easing = EaseInOutSine),
            repeatMode = RepeatMode.Reverse
        ),
        label = "scale"
    )

    // 眨眼动画
    val blinkTransition = rememberInfiniteTransition(label = "blink")
    val blinkProgress by blinkTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = keyframes {
                durationMillis = 4000
                0f at 0
                0f at 3800
                1f at 3900
                0f at 4000
            }
        ),
        label = "blink"
    )

    // 计时完成回调
    LaunchedEffect(remainingSeconds) {
        if (remainingSeconds <= 0 && isRunning) {
            onComplete()
        }
    }

    Box(
        modifier = modifier
            .size(320.dp)
            .padding(16.dp),
        contentAlignment = Alignment.Center
    ) {
        // 绘制萌宠和圆盘进度
        Canvas(modifier = Modifier.fillMaxSize()) {
            val centerX = size.width / 2
            val centerY = size.height / 2
            val radius = minOf(size.width, size.height) / 2 - 20.dp.toPx()

            // 绘制萌宠背景（在进度条下方）
            drawCutePet(
                center = Offset(centerX, centerY),
                baseRadius = radius * 0.75f,
                scale = scale,
                blinkProgress = blinkProgress
            )

            // 绘制圆盘式进度条（贪吃豆样式）
            drawPacmanProgress(
                center = Offset(centerX, centerY),
                radius = radius,
                progress = progress,
                isRunning = isRunning
            )
        }
    }
}

/**
 * 绘制萌宠 - 可爱的小熊/猫混合形象
 */
private fun DrawScope.drawCutePet(
    center: Offset,
    baseRadius: Float,
    scale: Float,
    blinkProgress: Float
) {
    val scaledRadius = baseRadius * scale

    // 耳朵（左）
    drawCircle(
        color = Primary,
        radius = scaledRadius * 0.35f,
        center = Offset(
            center.x - scaledRadius * 0.55f,
            center.y - scaledRadius * 0.55f
        )
    )
    // 耳朵内部（左）
    drawCircle(
        color = PrimaryLight,
        radius = scaledRadius * 0.2f,
        center = Offset(
            center.x - scaledRadius * 0.55f,
            center.y - scaledRadius * 0.55f
        )
    )

    // 耳朵（右）
    drawCircle(
        color = Primary,
        radius = scaledRadius * 0.35f,
        center = Offset(
            center.x + scaledRadius * 0.55f,
            center.y - scaledRadius * 0.55f
        )
    )
    // 耳朵内部（右）
    drawCircle(
        color = PrimaryLight,
        radius = scaledRadius * 0.2f,
        center = Offset(
            center.x + scaledRadius * 0.55f,
            center.y - scaledRadius * 0.55f
        )
    )

    // 头部
    drawCircle(
        color = Primary,
        radius = scaledRadius,
        center = center
    )

    // 脸部浅色区域
    drawCircle(
        color = PrimaryLight,
        radius = scaledRadius * 0.7f,
        center = Offset(center.x, center.y + scaledRadius * 0.1f)
    )

    // 眼睛（左）- 带眨眼动画
    val eyeRadius = scaledRadius * 0.12f
    val eyeY = center.y - scaledRadius * 0.15f
    val leftEyeX = center.x - scaledRadius * 0.3f
    val rightEyeX = center.x + scaledRadius * 0.3f

    if (blinkProgress < 0.5f) {
        // 睁眼
        drawCircle(
            color = TextPrimary,
            radius = eyeRadius,
            center = Offset(leftEyeX, eyeY)
        )
        drawCircle(
            color = TextPrimary,
            radius = eyeRadius,
            center = Offset(rightEyeX, eyeY)
        )
        // 眼神高光
        drawCircle(
            color = Color.White,
            radius = eyeRadius * 0.3f,
            center = Offset(leftEyeX - eyeRadius * 0.3f, eyeY - eyeRadius * 0.3f)
        )
        drawCircle(
            color = Color.White,
            radius = eyeRadius * 0.3f,
            center = Offset(rightEyeX - eyeRadius * 0.3f, eyeY - eyeRadius * 0.3f)
        )
    } else {
        // 闭眼 - 画弧线
        drawArc(
            color = TextPrimary,
            startAngle = 0f,
            sweepAngle = 180f,
            useCenter = false,
            topLeft = Offset(leftEyeX - eyeRadius, eyeY - eyeRadius * 0.3f),
            size = Size(eyeRadius * 2, eyeRadius * 0.6f),
            style = Stroke(width = 4f)
        )
        drawArc(
            color = TextPrimary,
            startAngle = 0f,
            sweepAngle = 180f,
            useCenter = false,
            topLeft = Offset(rightEyeX - eyeRadius, eyeY - eyeRadius * 0.3f),
            size = Size(eyeRadius * 2, eyeRadius * 0.6f),
            style = Stroke(width = 4f)
        )
    }

    // 鼻子
    drawCircle(
        color = PrimaryDark,
        radius = scaledRadius * 0.08f,
        center = Offset(center.x, center.y + scaledRadius * 0.05f)
    )

    // 嘴巴
    drawArc(
        color = PrimaryDark,
        startAngle = 30f,
        sweepAngle = 120f,
        useCenter = false,
        topLeft = Offset(
            center.x - scaledRadius * 0.25f,
            center.y + scaledRadius * 0.05f
        ),
        size = Size(scaledRadius * 0.5f, scaledRadius * 0.3f),
        style = Stroke(width = 5f, cap = StrokeCap.Round)
    )

    // 腮红（左）
    drawCircle(
        color = AccentOrange.copy(alpha = 0.4f),
        radius = scaledRadius * 0.15f,
        center = Offset(
            center.x - scaledRadius * 0.5f,
            center.y + scaledRadius * 0.1f
        )
    )
    // 腮红（右）
    drawCircle(
        color = AccentOrange.copy(alpha = 0.4f),
        radius = scaledRadius * 0.15f,
        center = Offset(
            center.x + scaledRadius * 0.5f,
            center.y + scaledRadius * 0.1f
        )
    )
}

/**
 * 绘制贪吃豆式进度条
 */
private fun DrawScope.drawPacmanProgress(
    center: Offset,
    radius: Float,
    progress: Float,
    isRunning: Boolean
) {
    val strokeWidth = 18.dp.toPx()
    val innerRadius = radius - strokeWidth / 2

    // 背景圆环
    drawCircle(
        color = CheckInPending,
        radius = innerRadius,
        center = center,
        style = Stroke(width = strokeWidth)
    )

    // 进度圆环 - 使用渐变色
    if (progress > 0f) {
        val sweepAngle = progress * 360f

        // 创建渐变画笔
        val gradientBrush = Brush.sweepGradient(
            colors = listOf(
                Tertiary,
                AccentBlue,
                TertiaryDark,
                Tertiary
            ),
            center = center
        )

        // 绘制进度弧
        drawArc(
            brush = gradientBrush,
            startAngle = -90f,
            sweepAngle = sweepAngle,
            useCenter = false,
            topLeft = Offset(
                center.x - innerRadius,
                center.y - innerRadius
            ),
            size = Size(innerRadius * 2, innerRadius * 2),
            style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
        )

        // 贪吃豆头部 - 在进度末端
        if (progress < 1f) {
            val angle = Math.toRadians((-90f + sweepAngle).toDouble())
            val pacmanX = center.x + innerRadius * cos(angle).toFloat()
            val pacmanY = center.y + innerRadius * sin(angle).toFloat()

            // 绘制"豆子"装饰
            drawCircle(
                color = TertiaryDark,
                radius = strokeWidth * 0.6f,
                center = Offset(pacmanX, pacmanY)
            )
            drawCircle(
                color = Color.White,
                radius = strokeWidth * 0.25f,
                center = Offset(
                    pacmanX - strokeWidth * 0.15f,
                    pacmanY - strokeWidth * 0.15f
                )
            )
        }
    }

    // 刻度标记（每10%一个点）
    for (i in 0..10) {
        val markAngle = Math.toRadians((-90f + i * 36f).toDouble())
        val markInnerRadius = radius - strokeWidth * 1.2f
        val markOuterRadius = radius - strokeWidth * 0.8f

        val startX = center.x + markInnerRadius * cos(markAngle).toFloat()
        val startY = center.y + markInnerRadius * sin(markAngle).toFloat()
        val endX = center.x + markOuterRadius * cos(markAngle).toFloat()
        val endY = center.y + markOuterRadius * sin(markAngle).toFloat()

        drawLine(
            color = if (i * 0.1f <= progress) TertiaryDark else CheckInPending,
            start = Offset(startX, startY),
            end = Offset(endX, endY),
            strokeWidth = 3f
        )
    }
}

/**
 * 计时器控制按钮
 */
@Composable
fun TimerControlButtons(
    isRunning: Boolean,
    onStart: () -> Unit,
    onPause: () -> Unit,
    onReset: () -> Unit,
    onComplete: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically
    ) {
        // 重置按钮
        FilledTonalButton(
            onClick = onReset,
            colors = ButtonDefaults.filledTonalButtonColors(
                containerColor = SurfaceVariant
            ),
            shape = CircleShape,
            modifier = Modifier.size(64.dp)
        ) {
            Text("↺", fontSize = 24.sp)
        }

        // 开始/暂停按钮
        Button(
            onClick = if (isRunning) onPause else onStart,
            colors = ButtonDefaults.buttonColors(
                containerColor = if (isRunning) AccentOrange else Tertiary
            ),
            shape = CircleShape,
            modifier = Modifier.size(80.dp)
        ) {
            Text(
                if (isRunning) "⏸" else "▶",
                fontSize = 28.sp,
                color = Color.White
            )
        }

        // 完成按钮
        Button(
            onClick = onComplete,
            colors = ButtonDefaults.buttonColors(
                containerColor = Primary
            ),
            shape = CircleShape,
            modifier = Modifier.size(64.dp)
        ) {
            Text("✓", fontSize = 24.sp)
        }
    }
}

/**
 * 格式化时间显示
 */
fun formatTime(seconds: Int): String {
    val minutes = seconds / 60
    val secs = seconds % 60
    return String.format("%02d:%02d", minutes, secs)
}

@Preview(showBackground = true)
@Composable
fun CutePetTimerPreview() {
    KidsCheckInTheme {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            CutePetTimer(
                totalSeconds = 120,
                remainingSeconds = 45,
                isRunning = true
            )

            Spacer(modifier = Modifier.height(32.dp))

            Text(
                text = "00:45",
                style = MaterialTheme.typography.displayLarge,
                color = TextPrimary
            )

            Spacer(modifier = Modifier.height(32.dp))

            TimerControlButtons(
                isRunning = true,
                onStart = {},
                onPause = {},
                onReset = {},
                onComplete = {}
            )
        }
    }
}
