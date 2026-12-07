package com.example.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ui.theme.ForestInk
import com.example.ui.theme.JungleEmerald
import com.example.ui.theme.LagoonTeal
import com.example.ui.theme.MangoSunshine
import com.example.ui.theme.ToucanCoral
import com.example.ui.theme.VinePurple
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun AnimatedJungleSkyOverlay(
    modifier: Modifier = Modifier
) {
    val transition = rememberInfiniteTransition(label = "jungleSky")
    val butterflyProgress by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(9000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "butterflyFlight"
    )
    val wingFlap by transition.animateFloat(
        initialValue = 0.35f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(320, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "wingFlap"
    )
    val sunPulse by transition.animateFloat(
        initialValue = 0.92f,
        targetValue = 1.08f,
        animationSpec = infiniteRepeatable(
            animation = tween(2200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "sunPulse"
    )

    Canvas(modifier = modifier.fillMaxSize()) {
        // Gentle sunlit glow top-right
        val sunCenter = Offset(size.width * 0.90f, size.height * 0.08f)
        drawCircle(
            color = MangoSunshine.copy(alpha = 0.14f),
            radius = 68f * sunPulse,
            center = sunCenter
        )
        drawCircle(
            color = MangoSunshine.copy(alpha = 0.24f),
            radius = 38f * sunPulse,
            center = sunCenter
        )

        // Drifting cartoon butterfly 1
        val bx = size.width * butterflyProgress
        val by = size.height * 0.16f + sin(butterflyProgress * 4f * PI).toFloat() * 24f
        drawCartoonButterfly(
            center = Offset(bx, by),
            wingScale = wingFlap,
            wingColor = ToucanCoral.copy(alpha = 0.72f)
        )

        // Drifting cartoon butterfly 2
        val b2x = size.width * ((butterflyProgress + 0.52f) % 1f)
        val b2y = size.height * 0.30f + cos(butterflyProgress * 3f * PI).toFloat() * 18f
        drawCartoonButterfly(
            center = Offset(b2x, b2y),
            wingScale = wingFlap,
            wingColor = LagoonTeal.copy(alpha = 0.65f)
        )
    }
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawCartoonButterfly(
    center: Offset,
    wingScale: Float,
    wingColor: Color
) {
    val w = 16f * wingScale
    drawOval(
        color = wingColor,
        topLeft = Offset(center.x - w - 2f, center.y - 10f),
        size = Size(w, 16f)
    )
    drawOval(
        color = wingColor,
        topLeft = Offset(center.x + 2f, center.y - 10f),
        size = Size(w, 16f)
    )
    drawLine(
        color = ForestInk.copy(alpha = 0.55f),
        start = Offset(center.x, center.y - 8f),
        end = Offset(center.x, center.y + 8f),
        strokeWidth = 3f,
        cap = StrokeCap.Round
    )
}

@Composable
fun CartoonMonkeyMascot(
    excited: Boolean = false,
    size: Dp = 88.dp,
    modifier: Modifier = Modifier
) {
    val transition = rememberInfiniteTransition(label = "monkeySwing")
    val sway by transition.animateFloat(
        initialValue = -7f,
        targetValue = 7f,
        animationSpec = infiniteRepeatable(
            animation = tween(if (excited) 420 else 1500, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "sway"
    )
    val hop by transition.animateFloat(
        initialValue = 0f,
        targetValue = if (excited) -12f else -4f,
        animationSpec = infiniteRepeatable(
            animation = tween(if (excited) 320 else 1100, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "hop"
    )

    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        // Vine behind monkey
        drawLine(
            color = JungleEmerald,
            start = Offset(w * 0.5f, 0f),
            end = Offset(w * 0.5f + sway, h * 0.35f),
            strokeWidth = w * 0.06f,
            cap = StrokeCap.Round
        )
        translate(top = hop) {
            rotate(degrees = sway, pivot = Offset(w * 0.5f, h * 0.5f)) {
                val brown = Color(0xFF8D5524)
                val tan = Color(0xFFF1C27D)
                // Ears
                drawCircle(color = brown, radius = w * 0.14f, center = Offset(w * 0.22f, h * 0.44f))
                drawCircle(color = tan, radius = w * 0.08f, center = Offset(w * 0.22f, h * 0.44f))
                drawCircle(color = brown, radius = w * 0.14f, center = Offset(w * 0.78f, h * 0.44f))
                drawCircle(color = tan, radius = w * 0.08f, center = Offset(w * 0.78f, h * 0.44f))
                // Head
                drawCircle(color = brown, radius = w * 0.28f, center = Offset(w * 0.5f, h * 0.46f))
                drawOval(
                    color = tan,
                    topLeft = Offset(w * 0.28f, h * 0.38f),
                    size = Size(w * 0.44f, h * 0.30f)
                )
                // Eyes
                drawCircle(color = Color.White, radius = w * 0.06f, center = Offset(w * 0.40f, h * 0.42f))
                drawCircle(color = Color.White, radius = w * 0.06f, center = Offset(w * 0.60f, h * 0.42f))
                drawCircle(color = ForestInk, radius = w * 0.032f, center = Offset(w * 0.41f, h * 0.42f))
                drawCircle(color = ForestInk, radius = w * 0.032f, center = Offset(w * 0.59f, h * 0.42f))
                // Smile
                drawArc(
                    color = ForestInk,
                    startAngle = 20f,
                    sweepAngle = 140f,
                    useCenter = false,
                    topLeft = Offset(w * 0.38f, h * 0.47f),
                    size = Size(w * 0.24f, h * 0.14f),
                    style = Stroke(width = w * 0.04f, cap = StrokeCap.Round)
                )
                // Rosy cheeks
                drawCircle(color = ToucanCoral.copy(alpha = 0.45f), radius = w * 0.05f, center = Offset(w * 0.32f, h * 0.52f))
                drawCircle(color = ToucanCoral.copy(alpha = 0.45f), radius = w * 0.05f, center = Offset(w * 0.68f, h * 0.52f))
            }
        }
    }
}

@Composable
fun CartoonParrotMascot(
    excited: Boolean = false,
    size: Dp = 84.dp,
    modifier: Modifier = Modifier
) {
    val transition = rememberInfiniteTransition(label = "parrotBob")
    val bob by transition.animateFloat(
        initialValue = 0f,
        targetValue = if (excited) -11f else -5f,
        animationSpec = infiniteRepeatable(
            animation = tween(if (excited) 300 else 950, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "bob"
    )
    val wingAngle by transition.animateFloat(
        initialValue = -6f,
        targetValue = if (excited) 24f else 10f,
        animationSpec = infiniteRepeatable(
            animation = tween(if (excited) 250 else 800, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "wingAngle"
    )

    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        translate(top = bob) {
            // Body
            drawOval(
                color = JungleEmerald,
                topLeft = Offset(w * 0.24f, h * 0.24f),
                size = Size(w * 0.52f, h * 0.62f)
            )
            // Belly
            drawOval(
                color = MangoSunshine,
                topLeft = Offset(w * 0.34f, h * 0.44f),
                size = Size(w * 0.32f, h * 0.34f)
            )
            // Animated Wing
            rotate(degrees = wingAngle, pivot = Offset(w * 0.30f, h * 0.50f)) {
                drawOval(
                    color = LagoonTeal,
                    topLeft = Offset(w * 0.16f, h * 0.42f),
                    size = Size(w * 0.24f, h * 0.34f)
                )
            }
            // Crest feather
            drawOval(
                color = ToucanCoral,
                topLeft = Offset(w * 0.42f, h * 0.12f),
                size = Size(w * 0.16f, h * 0.18f)
            )
            // Eye patch & eye
            drawCircle(color = Color.White, radius = w * 0.11f, center = Offset(w * 0.54f, h * 0.36f))
            drawCircle(color = ForestInk, radius = w * 0.055f, center = Offset(w * 0.56f, h * 0.36f))
            // Beak
            val beak = Path().apply {
                moveTo(w * 0.68f, h * 0.34f)
                lineTo(w * 0.90f, h * 0.42f)
                lineTo(w * 0.68f, h * 0.49f)
                close()
            }
            drawPath(beak, color = ToucanCoral)
        }
    }
}

@Composable
fun CartoonTigerMultiplyMascot(
    excited: Boolean = false,
    size: Dp = 84.dp,
    modifier: Modifier = Modifier
) {
    val transition = rememberInfiniteTransition(label = "tigerBounce")
    val bounce by transition.animateFloat(
        initialValue = 0f,
        targetValue = if (excited) -12f else -5f,
        animationSpec = infiniteRepeatable(
            animation = tween(if (excited) 300 else 1000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "bounce"
    )

    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        translate(top = bounce) {
            // Ears
            drawCircle(color = MangoSunshine, radius = w * 0.12f, center = Offset(w * 0.26f, h * 0.24f))
            drawCircle(color = ToucanCoral, radius = w * 0.065f, center = Offset(w * 0.26f, h * 0.24f))
            drawCircle(color = MangoSunshine, radius = w * 0.12f, center = Offset(w * 0.74f, h * 0.24f))
            drawCircle(color = ToucanCoral, radius = w * 0.065f, center = Offset(w * 0.74f, h * 0.24f))

            // Head
            drawCircle(color = MangoSunshine, radius = w * 0.32f, center = Offset(w * 0.5f, h * 0.50f))
            // Stripes
            drawLine(ForestInk, Offset(w * 0.50f, h * 0.20f), Offset(w * 0.50f, h * 0.30f), strokeWidth = w * 0.045f, cap = StrokeCap.Round)
            drawLine(ForestInk, Offset(w * 0.22f, h * 0.45f), Offset(w * 0.30f, h * 0.47f), strokeWidth = w * 0.045f, cap = StrokeCap.Round)
            drawLine(ForestInk, Offset(w * 0.78f, h * 0.45f), Offset(w * 0.70f, h * 0.47f), strokeWidth = w * 0.045f, cap = StrokeCap.Round)
            // Muzzle
            drawOval(color = Color.White, topLeft = Offset(w * 0.33f, h * 0.50f), size = Size(w * 0.34f, h * 0.24f))
            // Eyes
            drawCircle(color = ForestInk, radius = w * 0.045f, center = Offset(w * 0.38f, h * 0.44f))
            drawCircle(color = ForestInk, radius = w * 0.045f, center = Offset(w * 0.62f, h * 0.44f))
            // Nose
            drawRoundRect(
                color = ToucanCoral,
                topLeft = Offset(w * 0.45f, h * 0.52f),
                size = Size(w * 0.10f, h * 0.07f),
                cornerRadius = CornerRadius(6f, 6f)
            )
            // Smile
            drawArc(
                color = ForestInk,
                startAngle = 20f,
                sweepAngle = 140f,
                useCenter = false,
                topLeft = Offset(w * 0.40f, h * 0.56f),
                size = Size(w * 0.20f, h * 0.12f),
                style = Stroke(width = w * 0.038f, cap = StrokeCap.Round)
            )
        }
    }
}

@Composable
fun ConfettiStarBurst(
    triggerKey: Any?,
    modifier: Modifier = Modifier
) {
    val progress = remember(triggerKey) { Animatable(0f) }

    LaunchedEffect(triggerKey) {
        if (triggerKey != null && triggerKey != false) {
            progress.snapTo(0f)
            progress.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 950, easing = FastOutSlowInEasing)
            )
        }
    }

    if (progress.value > 0f && progress.value < 1f) {
        val colors = listOf(MangoSunshine, JungleEmerald, ToucanCoral, LagoonTeal, VinePurple)
        Box(modifier = modifier.fillMaxSize()) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val cx = size.width * 0.5f
                val cy = size.height * 0.36f
                val t = progress.value
                val alpha = (1f - t).coerceIn(0f, 1f)

                for (i in 0 until 18) {
                    val angle = (i * 20.0) * PI / 180.0
                    val dist = (60f + (i % 3) * 45f) * t * 3.2f
                    val px = cx + cos(angle).toFloat() * dist
                    val py = cy + sin(angle).toFloat() * dist + (t * t * 140f)
                    val r = (10f - 4f * t).coerceAtLeast(3f)
                    drawCircle(
                        color = colors[i % colors.size].copy(alpha = alpha),
                        radius = r,
                        center = Offset(px, py)
                    )
                }
            }
        }
    }
}

@Composable
fun CartoonMangoMascot(
    excited: Boolean = false,
    size: Dp = 84.dp,
    modifier: Modifier = Modifier
) {
    val transition = rememberInfiniteTransition(label = "mangoBounce")
    val bob by transition.animateFloat(
        initialValue = 0f,
        targetValue = if (excited) -11f else -5f,
        animationSpec = infiniteRepeatable(
            animation = tween(if (excited) 300 else 1050, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "bob"
    )
    val tilt by transition.animateFloat(
        initialValue = -5f,
        targetValue = 5f,
        animationSpec = infiniteRepeatable(
            animation = tween(1400, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "tilt"
    )

    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        translate(top = bob) {
            rotate(degrees = tilt, pivot = Offset(w * 0.5f, h * 0.55f)) {
                // Leaf on top
                rotate(degrees = -22f, pivot = Offset(w * 0.56f, h * 0.20f)) {
                    drawOval(
                        color = JungleEmerald,
                        topLeft = Offset(w * 0.48f, h * 0.10f),
                        size = Size(w * 0.24f, h * 0.13f)
                    )
                }
                // Stem
                drawLine(
                    color = Color(0xFF6B4423),
                    start = Offset(w * 0.50f, h * 0.16f),
                    end = Offset(w * 0.50f, h * 0.28f),
                    strokeWidth = w * 0.055f,
                    cap = StrokeCap.Round
                )
                // Plump golden-coral mango body
                drawOval(
                    color = MangoSunshine,
                    topLeft = Offset(w * 0.23f, h * 0.23f),
                    size = Size(w * 0.54f, h * 0.64f)
                )
                drawOval(
                    color = ToucanCoral.copy(alpha = 0.28f),
                    topLeft = Offset(w * 0.46f, h * 0.26f),
                    size = Size(w * 0.27f, h * 0.45f)
                )
                // Cute eyes
                drawCircle(color = Color.White, radius = w * 0.07f, center = Offset(w * 0.41f, h * 0.48f))
                drawCircle(color = Color.White, radius = w * 0.07f, center = Offset(w * 0.59f, h * 0.48f))
                drawCircle(color = ForestInk, radius = w * 0.04f, center = Offset(w * 0.42f, h * 0.48f))
                drawCircle(color = ForestInk, radius = w * 0.04f, center = Offset(w * 0.60f, h * 0.48f))
                // Smile
                drawArc(
                    color = ForestInk,
                    startAngle = 15f,
                    sweepAngle = 150f,
                    useCenter = false,
                    topLeft = Offset(w * 0.41f, h * 0.55f),
                    size = Size(w * 0.18f, h * 0.11f),
                    style = Stroke(width = w * 0.04f, cap = StrokeCap.Round)
                )
                // Rosy cheeks
                drawCircle(color = ToucanCoral.copy(alpha = 0.5f), radius = w * 0.045f, center = Offset(w * 0.34f, h * 0.57f))
                drawCircle(color = ToucanCoral.copy(alpha = 0.5f), radius = w * 0.045f, center = Offset(w * 0.66f, h * 0.57f))
            }
        }
    }
}

@Composable
fun CartoonFrogHopMascot(
    excited: Boolean = false,
    size: Dp = 84.dp,
    modifier: Modifier = Modifier
) {
    val transition = rememberInfiniteTransition(label = "frogHop")
    val hop by transition.animateFloat(
        initialValue = 0f,
        targetValue = if (excited) -14f else -7f,
        animationSpec = infiniteRepeatable(
            animation = tween(if (excited) 320 else 920, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "hopY"
    )

    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        // Lily pad underneath
        drawOval(
            color = LagoonTeal.copy(alpha = 0.32f),
            topLeft = Offset(w * 0.14f, h * 0.74f),
            size = Size(w * 0.72f, h * 0.18f)
        )
        translate(top = hop) {
            // Eye bumps
            drawCircle(color = JungleEmerald, radius = w * 0.12f, center = Offset(w * 0.35f, h * 0.31f))
            drawCircle(color = JungleEmerald, radius = w * 0.12f, center = Offset(w * 0.65f, h * 0.31f))
            // Frog body/head
            drawOval(
                color = JungleEmerald,
                topLeft = Offset(w * 0.21f, h * 0.32f),
                size = Size(w * 0.58f, h * 0.44f)
            )
            // Belly
            drawOval(
                color = Color(0xFFD9FF7A),
                topLeft = Offset(w * 0.32f, h * 0.52f),
                size = Size(w * 0.36f, h * 0.20f)
            )
            // Big friendly eyes
            drawCircle(color = Color.White, radius = w * 0.085f, center = Offset(w * 0.35f, h * 0.31f))
            drawCircle(color = Color.White, radius = w * 0.085f, center = Offset(w * 0.65f, h * 0.31f))
            drawCircle(color = ForestInk, radius = w * 0.045f, center = Offset(w * 0.36f, h * 0.31f))
            drawCircle(color = ForestInk, radius = w * 0.045f, center = Offset(w * 0.64f, h * 0.31f))
            // Big happy smile
            drawArc(
                color = ForestInk,
                startAngle = 15f,
                sweepAngle = 150f,
                useCenter = false,
                topLeft = Offset(w * 0.36f, h * 0.40f),
                size = Size(w * 0.28f, h * 0.14f),
                style = Stroke(width = w * 0.042f, cap = StrokeCap.Round)
            )
            // Cheeks
            drawCircle(color = ToucanCoral.copy(alpha = 0.55f), radius = w * 0.048f, center = Offset(w * 0.29f, h * 0.48f))
            drawCircle(color = ToucanCoral.copy(alpha = 0.55f), radius = w * 0.048f, center = Offset(w * 0.71f, h * 0.48f))
        }
    }
}

