package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.AppLanguage
import com.example.data.model.NetworkActivityState
import com.example.ui.theme.AppStrings
import com.example.ui.theme.CyberBlue
import com.example.ui.theme.NeonPurple
import com.example.ui.theme.StatusGreen
import com.example.ui.theme.StatusRed
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun NetworkStatusIllustration(
    state: NetworkActivityState,
    language: AppLanguage,
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "network_anim")

    // Rotation angle
    val rotation by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = if (state == NetworkActivityState.FETCHING || state == NetworkActivityState.TESTING) 2500 else 8000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "rotation"
    )

    // Pulse scale
    val pulse by infiniteTransition.animateFloat(
        initialValue = 0.85f,
        targetValue = 1.05f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1400, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse"
    )

    val primaryColor = when (state) {
        NetworkActivityState.IDLE -> CyberBlue
        NetworkActivityState.FETCHING -> NeonPurple
        NetworkActivityState.TESTING -> CyberBlue
        NetworkActivityState.COMPLETED -> StatusGreen
        NetworkActivityState.ERROR -> StatusRed
    }

    val secondaryColor = when (state) {
        NetworkActivityState.IDLE -> NeonPurple
        NetworkActivityState.FETCHING -> CyberBlue
        NetworkActivityState.TESTING -> NeonPurple
        NetworkActivityState.COMPLETED -> CyberBlue
        NetworkActivityState.ERROR -> Color(0xFFB91C1C)
    }

    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier.size(160.dp),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.size(150.dp)) {
                val center = Offset(size.width / 2, size.height / 2)
                val baseRadius = (size.minDimension / 2) - 16.dp.toPx()

                // Glow background aura
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            primaryColor.copy(alpha = if (state == NetworkActivityState.TESTING || state == NetworkActivityState.FETCHING) 0.35f else 0.15f),
                            Color.Transparent
                        ),
                        center = center,
                        radius = baseRadius * 1.3f * pulse
                    ),
                    radius = baseRadius * 1.3f * pulse,
                    center = center
                )

                // Outer decorative orbit
                drawCircle(
                    color = primaryColor.copy(alpha = 0.25f),
                    radius = baseRadius,
                    center = center,
                    style = Stroke(width = 1.5.dp.toPx())
                )

                // Rotating active arcs
                val sweepAngle = if (state == NetworkActivityState.FETCHING || state == NetworkActivityState.TESTING) 110f else 60f
                drawArc(
                    brush = Brush.sweepGradient(
                        colors = listOf(primaryColor, secondaryColor, primaryColor)
                    ),
                    startAngle = rotation,
                    sweepAngle = sweepAngle,
                    useCenter = false,
                    topLeft = Offset(center.x - baseRadius, center.y - baseRadius),
                    size = androidx.compose.ui.geometry.Size(baseRadius * 2, baseRadius * 2),
                    style = Stroke(width = 3.5.dp.toPx(), cap = StrokeCap.Round)
                )

                drawArc(
                    brush = Brush.sweepGradient(
                        colors = listOf(secondaryColor, primaryColor, secondaryColor)
                    ),
                    startAngle = -rotation + 180f,
                    sweepAngle = sweepAngle,
                    useCenter = false,
                    topLeft = Offset(center.x - baseRadius * 0.78f, center.y - baseRadius * 0.78f),
                    size = androidx.compose.ui.geometry.Size(baseRadius * 1.56f, baseRadius * 1.56f),
                    style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round)
                )

                // Core pulsing node
                val coreRadius = (baseRadius * 0.45f) * if (state == NetworkActivityState.TESTING) pulse else 1f
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(primaryColor.copy(alpha = 0.9f), secondaryColor.copy(alpha = 0.7f)),
                        center = center,
                        radius = coreRadius
                    ),
                    radius = coreRadius,
                    center = center
                )

                // Orbiting satellite dots
                val rad = Math.toRadians(rotation.toDouble())
                val dotX = (center.x + baseRadius * cos(rad)).toFloat()
                val dotY = (center.y + baseRadius * sin(rad)).toFloat()
                drawCircle(
                    color = Color.White,
                    radius = 3.5.dp.toPx(),
                    center = Offset(dotX, dotY)
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        val stateText = when (state) {
            NetworkActivityState.IDLE -> AppStrings.stateIdle(language)
            NetworkActivityState.FETCHING -> AppStrings.stateFetching(language)
            NetworkActivityState.TESTING -> AppStrings.stateTesting(language)
            NetworkActivityState.COMPLETED -> AppStrings.stateCompleted(language)
            NetworkActivityState.ERROR -> AppStrings.stateError(language)
        }

        Text(
            text = stateText,
            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold, fontSize = 13.sp),
            color = primaryColor
        )
    }
}
