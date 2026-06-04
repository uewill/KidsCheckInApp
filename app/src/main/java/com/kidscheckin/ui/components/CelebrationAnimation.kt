package com.kidscheckin.ui.components

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kidscheckin.ui.theme.*
import kotlinx.coroutines.delay

/**
 * 打卡完成庆祝动画组件
 * 包含彩带效果、星星爆发、文字动画
 */
@Composable
fun CelebrationAnimation(
    show: Boolean,
    message: String = "太棒了！",
    subMessage: String = "打卡成功",
    onAnimationComplete: () -> Unit = {}
) {
    var visible by remember { mutableStateOf(false) }

    LaunchedEffect(show) {
        if (show) {
            visible = true
            delay(3000)
            visible = false
            delay(500)
            onAnimationComplete()
        }
    }

    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(animationSpec = tween(300)),
        exit = fadeOut(animationSpec = tween(500))
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.3f)),
            contentAlignment = Alignment.Center
        ) {
            // 彩带粒子效果 - 使用Compose原生实现
            ConfettiParticles()

            // 中心庆祝内容
            CelebrationContent(
                message = message,
                subMessage = subMessage
            )
        }
    }
}

/**
 * 使用Compose原生实现的彩带粒子效果
 */
@Composable
private fun ConfettiParticles() {
    val particles = remember { List(50) { index ->
        ParticleData(
            id = index,
            x = (0..1000).random() / 1000f,
            y = (-0.5f..0f).random(),
            size = (8..20).random().dp,
            color = listOf(
                Primary, Secondary, Tertiary, AccentBlue, AccentPurple, AccentOrange, Gold
            ).random(),
            speed = (2..8).random().toFloat(),
            angle = (0..360).random().toFloat()
        )
    }}

    val infiniteTransition = rememberInfiniteTransition(label = "confetti")
    val progress by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(3000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "confettiProgress"
    )

    Box(modifier = Modifier.fillMaxSize()) {
        particles.forEach { particle ->
            val animatedY = (particle.y + progress * particle.speed) % 1.5f
            val animatedX = particle.x + kotlin.math.sin(progress * 2 * Math.PI.toFloat() + particle.angle) * 0.05f
            val rotation = progress * 360f + particle.angle

            Box(
                modifier = Modifier
                    .size(particle.size)
                    .offset(
                        x = (animatedX * 1000).dp,
                        y = (animatedY * 1000).dp
                    )
                    .alpha(1f - (animatedY / 1.5f))
                    .background(particle.color, CircleShape)
            )
        }
    }
}

private data class ParticleData(
    val id: Int,
    val x: Float,
    val y: Float,
    val size: androidx.compose.ui.unit.Dp,
    val color: Color,
    val speed: Float,
    val angle: Float
)

@Composable
private fun CelebrationContent(
    message: String,
    subMessage: String
) {
    // 星星缩放动画
    val infiniteTransition = rememberInfiniteTransition(label = "star")
    val starScale by infiniteTransition.animateFloat(
        initialValue = 0.8f,
        targetValue = 1.2f,
        animationSpec = infiniteRepeatable(
            animation = tween(600, easing = EaseInOutQuad),
            repeatMode = RepeatMode.Reverse
        ),
        label = "starScale"
    )

    // 文字淡入动画
    val textAlpha by animateFloatAsState(
        targetValue = 1f,
        animationSpec = tween(500, delayMillis = 200),
        label = "textAlpha"
    )

    Column(
        modifier = Modifier
            .padding(32.dp)
            .alpha(textAlpha),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // 大星星
        Box(
            modifier = Modifier
                .size(120.dp)
                .scale(starScale)
                .background(Gold, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "⭐",
                fontSize = 64.sp
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        // 主标题
        Text(
            text = message,
            style = MaterialTheme.typography.displayMedium.copy(
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
        )

        Spacer(modifier = Modifier.height(8.dp))

        // 副标题
        Text(
            text = subMessage,
            style = MaterialTheme.typography.headlineMedium.copy(
                color = Color.White.copy(alpha = 0.9f)
            )
        )

        Spacer(modifier = Modifier.height(32.dp))

        // 装饰性小星星
        Row(
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            repeat(3) { index ->
                val delay = index * 200
                val smallStarScale by infiniteTransition.animateFloat(
                    initialValue = 0.6f,
                    targetValue = 1f,
                    animationSpec = infiniteRepeatable(
                        animation = tween(400, delayMillis = delay, easing = EaseInOutQuad),
                        repeatMode = RepeatMode.Reverse
                    ),
                    label = "smallStar$index"
                )
                Text(
                    text = "✨",
                    fontSize = 24.sp,
                    modifier = Modifier.scale(smallStarScale)
                )
            }
        }
    }
}

/**
 * 获得奖章时的特殊庆祝动画
 */
@Composable
fun BadgeUnlockAnimation(
    badgeName: String,
    badgeIcon: String,
    show: Boolean,
    onComplete: () -> Unit = {}
) {
    var visible by remember { mutableStateOf(false) }

    LaunchedEffect(show) {
        if (show) {
            visible = true
            delay(4000)
            visible = false
            delay(500)
            onComplete()
        }
    }

    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(animationSpec = tween(300)),
        exit = fadeOut(animationSpec = tween(500))
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.5f)),
            contentAlignment = Alignment.Center
        ) {
            // 金色彩带粒子
            GoldenConfettiParticles()

            // 奖章展示
            BadgeUnlockContent(
                badgeName = badgeName,
                badgeIcon = badgeIcon
            )
        }
    }
}

/**
 * 金色粒子效果
 */
@Composable
private fun GoldenConfettiParticles() {
    val particles = remember { List(80) { index ->
        ParticleData(
            id = index,
            x = (0..1000).random() / 1000f,
            y = (-0.5f..0f).random(),
            size = (6..24).random().dp,
            color = listOf(Gold, GoldLight, Secondary, Color(0xFFFFA500)).random(),
            speed = (3..10).random().toFloat(),
            angle = (0..360).random().toFloat()
        )
    }}

    val infiniteTransition = rememberInfiniteTransition(label = "goldenConfetti")
    val progress by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(4000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "goldenProgress"
    )

    Box(modifier = Modifier.fillMaxSize()) {
        particles.forEach { particle ->
            val animatedY = (particle.y + progress * particle.speed) % 1.5f
            val animatedX = particle.x + kotlin.math.sin(progress * 2 * Math.PI.toFloat() + particle.angle) * 0.08f

            Box(
                modifier = Modifier
                    .size(particle.size)
                    .offset(
                        x = (animatedX * 1000).dp,
                        y = (animatedY * 1000).dp
                    )
                    .alpha(1f - (animatedY / 1.5f))
                    .background(particle.color, CircleShape)
            )
        }
    }
}

@Composable
private fun BadgeUnlockContent(
    badgeName: String,
    badgeIcon: String
) {
    val infiniteTransition = rememberInfiniteTransition(label = "badge")

    // 奖章旋转发光效果
    val glowScale by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.3f,
        animationSpec = infiniteRepeatable(
            animation = tween(1000, easing = EaseInOutSine),
            repeatMode = RepeatMode.Reverse
        ),
        label = "glow"
    )

    // 奖章弹跳
    val badgeBounce by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = -15f,
        animationSpec = infiniteRepeatable(
            animation = tween(800, easing = EaseOutQuad),
            repeatMode = RepeatMode.Reverse
        ),
        label = "badgeBounce"
    )

    Column(
        modifier = Modifier.padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // 发光背景
        Box(
            modifier = Modifier
                .size(200.dp)
                .scale(glowScale)
                .background(Gold.copy(alpha = 0.3f), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            // 奖章
            Box(
                modifier = Modifier
                    .size(140.dp)
                    .offset(y = badgeBounce.dp)
                    .background(
                        brush = androidx.compose.ui.graphics.Brush.radialGradient(
                            colors = listOf(GoldLight, Gold, GoldDark)
                        ),
                        shape = CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = badgeIcon,
                    fontSize = 72.sp
                )
            }
        }

        Spacer(modifier = Modifier.height(32.dp))

        // 解锁文字
        Text(
            text = "🎉 解锁新奖章！",
            style = MaterialTheme.typography.headlineLarge.copy(
                color = Gold,
                fontWeight = FontWeight.Bold
            )
        )

        Spacer(modifier = Modifier.height(16.dp))

        // 奖章名称
        Text(
            text = badgeName,
            style = MaterialTheme.typography.displaySmall.copy(
                color = Color.White,
                fontWeight = FontWeight.Bold
            )
        )

        Spacer(modifier = Modifier.height(24.dp))

        // 提示继续
        Text(
            text = "继续加油，获得更多奖章吧！",
            style = MaterialTheme.typography.bodyLarge.copy(
                color = Color.White.copy(alpha = 0.8f)
            )
        )
    }
}

@Preview(showBackground = true)
@Composable
fun CelebrationAnimationPreview() {
    KidsCheckInTheme {
        CelebrationAnimation(
            show = true,
            message = "太棒了！",
            subMessage = "打卡成功"
        )
    }
}

@Preview(showBackground = true)
@Composable
fun BadgeUnlockAnimationPreview() {
    KidsCheckInTheme {
        BadgeUnlockAnimation(
            badgeName = "坚持不懈",
            badgeIcon = "🌿",
            show = true
        )
    }
}
