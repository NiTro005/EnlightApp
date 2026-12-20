
package com.example.enlightapp.presentation.ui.screen

import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

private val BackgroundTop = Color(0xFF11101A)
private val BackgroundBottom = Color(0xFF08080D)
private val Accent = Color(0xFF9B6DFF)
private val AccentBright = Color(0xFFC5A8FF)

@Composable
fun LoadingScreen(
    modifier: Modifier = Modifier
) {
    val transition = rememberInfiniteTransition(label = "loading_animation")

    val rotation by transition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(14000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "sphere_rotation"
    )

    val pulse by transition.animateFloat(
        initialValue = 0.94f,
        targetValue = 1.06f,
        animationSpec = infiniteRepeatable(
            animation = tween(1900, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "sphere_pulse"
    )

    val orbit by transition.animateFloat(
        initialValue = 0f,
        targetValue = (2f * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(5200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "particle_orbit"
    )

    val progress by transition.animateFloat(
        initialValue = 0.08f,
        targetValue = 0.92f,
        animationSpec = infiniteRepeatable(
            animation = tween(1700, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "loading_progress"
    )

    val messages = remember {
        listOf(
            "Подготавливаем знания",
            "Настраиваем обучение",
            "Открываем новые возможности"
        )
    }

    var messageIndex by remember { mutableIntStateOf(0) }

    LaunchedEffect(Unit) {
        while (true) {
            delay(2100)
            messageIndex = (messageIndex + 1) % messages.size
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(BackgroundTop, BackgroundBottom)
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Canvas(
                modifier = Modifier.size(280.dp)
            ) {
                drawNeuralSphere(
                    rotation = rotation,
                    pulse = pulse,
                    orbit = orbit
                )
            }

            Spacer(modifier = Modifier.height(22.dp))

            Text(
                text = "ENLIGHT",
                color = Color.White,
                fontSize = 27.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 7.sp
            )

            Spacer(modifier = Modifier.height(12.dp))

            Box(
                modifier = Modifier.height(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Crossfade(
                    targetState = messages[messageIndex],
                    animationSpec = tween(450),
                    label = "loading_message"
                ) { message ->
                    Text(
                        text = message,
                        color = Color(0xFFAAA4B9),
                        fontSize = 14.sp,
                        letterSpacing = 0.3.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(28.dp))

            Canvas(
                modifier = Modifier
                    .width(184.dp)
                    .height(3.dp)
            ) {
                drawLine(
                    color = Color(0xFF30283F),
                    start = Offset.Zero,
                    end = Offset(size.width, 0f),
                    strokeWidth = size.height,
                    cap = StrokeCap.Round
                )

                drawLine(
                    brush = Brush.horizontalGradient(
                        listOf(
                            Accent.copy(alpha = 0.35f),
                            AccentBright,
                            Accent
                        )
                    ),
                    start = Offset(0f, 0f),
                    end = Offset(size.width * progress, 0f),
                    strokeWidth = size.height,
                    cap = StrokeCap.Round
                )
            }
        }
    }
}

private fun DrawScope.drawNeuralSphere(
    rotation: Float,
    pulse: Float,
    orbit: Float
) {
    val center = Offset(size.width / 2f, size.height / 2f)
    val baseRadius = min(size.width, size.height) * 0.285f
    val radius = baseRadius * pulse

    // Мягкое свечение за сферой.
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(
                Accent.copy(alpha = 0.24f),
                Accent.copy(alpha = 0.08f),
                Color.Transparent
            ),
            center = center,
            radius = radius * 2.25f
        ),
        radius = radius * 2.25f,
        center = center
    )

    // Внешние орбиты.
    drawCircle(
        color = Accent.copy(alpha = 0.18f),
        radius = radius * 1.48f,
        center = center,
        style = androidx.compose.ui.graphics.drawscope.Stroke(width = 1.dp.toPx())
    )

    drawCircle(
        color = AccentBright.copy(alpha = 0.12f),
        radius = radius * 1.72f,
        center = center,
        style = androidx.compose.ui.graphics.drawscope.Stroke(width = 1.dp.toPx())
    )

    // Светящееся ядро.
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(
                Color(0xFFB99AFF).copy(alpha = 0.72f),
                Color(0xFF8050D8).copy(alpha = 0.38f),
                Color(0xFF40266E).copy(alpha = 0.12f)
            ),
            center = Offset(
                center.x - radius * 0.25f,
                center.y - radius * 0.3f
            ),
            radius = radius * 1.35f
        ),
        radius = radius,
        center = center
    )

    val nodes = listOf(
        Offset(-0.72f, -0.12f),
        Offset(-0.48f, -0.62f),
        Offset(-0.05f, -0.78f),
        Offset(0.48f, -0.57f),
        Offset(0.78f, -0.08f),
        Offset(0.52f, 0.48f),
        Offset(0.05f, 0.76f),
        Offset(-0.48f, 0.55f),
        Offset(-0.12f, -0.12f),
        Offset(0.32f, 0.12f),
        Offset(-0.28f, 0.35f)
    )

    rotate(degrees = rotation, pivot = center) {
        val points = nodes.map { node ->
            Offset(
                x = center.x + node.x * radius,
                y = center.y + node.y * radius
            )
        }

        val connections = listOf(
            0 to 1, 1 to 2, 2 to 3, 3 to 4, 4 to 5,
            5 to 6, 6 to 7, 7 to 0, 0 to 8, 1 to 8,
            2 to 8, 8 to 9, 3 to 9, 4 to 9, 9 to 5,
            7 to 10, 10 to 8, 10 to 6, 8 to 10
        )

        connections.forEachIndexed { index, connection ->
            drawLine(
                color = AccentBright.copy(
                    alpha = if (index % 3 == 0) 0.72f else 0.38f
                ),
                start = points[connection.first],
                end = points[connection.second],
                strokeWidth = 1.35.dp.toPx(),
                cap = StrokeCap.Round
            )
        }

        points.forEachIndexed { index, point ->
            val nodeRadius = if (index >= 8) 4.2f else 3.2f

            drawCircle(
                color = Accent.copy(alpha = 0.28f),
                radius = nodeRadius * 2.7f,
                center = point
            )

            drawCircle(
                color = if (index % 2 == 0) {
                    Color(0xFFE0D0FF)
                } else {
                    AccentBright
                },
                radius = nodeRadius,
                center = point
            )
        }
    }

    // Движущиеся частицы на орбитах.
    repeat(7) { index ->
        val angle = orbit + index * (2f * PI.toFloat() / 7f)
        val orbitRadius = radius * (1.38f + (index % 2) * 0.25f)

        val particleCenter = Offset(
            x = center.x + cos(angle) * orbitRadius,
            y = center.y + sin(angle) * orbitRadius * 0.72f
        )

        drawCircle(
            color = Accent.copy(alpha = 0.22f),
            radius = 7.dp.toPx(),
            center = particleCenter
        )

        drawCircle(
            color = AccentBright.copy(alpha = 0.85f),
            radius = if (index % 3 == 0) {
                2.8.dp.toPx()
            } else {
                1.8.dp.toPx()
            },
            center = particleCenter
        )
    }

    // Дальние частицы.
    val stars = listOf(
        Offset(0.12f, 0.08f),
        Offset(0.88f, 0.22f),
        Offset(0.18f, 0.82f),
        Offset(0.82f, 0.78f),
        Offset(0.5f, 0.04f)
    )

    stars.forEachIndexed { index, star ->
        val alpha = 0.35f + 0.35f *
                sin(orbit + index).let { (it + 1f) / 2f }

        drawCircle(
            color = AccentBright.copy(alpha = alpha),
            radius = 1.5.dp.toPx(),
            center = Offset(
                size.width * star.x,
                size.height * star.y
            )
        )
    }
}
