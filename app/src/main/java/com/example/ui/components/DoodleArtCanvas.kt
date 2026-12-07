package com.example.ui.components

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Undo
import androidx.compose.material.icons.rounded.Brush
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.AnimalBuddy
import com.example.data.AppLanguage
import com.example.ui.theme.ForestInk
import com.example.ui.theme.ForestMutedInk
import com.example.ui.theme.JungleBackground
import com.example.ui.theme.JungleEmerald
import com.example.ui.theme.JungleSandBorder
import com.example.ui.theme.JungleSurface
import com.example.ui.theme.LagoonTeal
import com.example.ui.theme.MangoSunshine
import com.example.ui.theme.ToucanCoral
import com.example.ui.theme.VinePurple
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun StorybookDoodleOverlay(
    modifier: Modifier = Modifier
) {
    val transition = rememberInfiniteTransition(label = "doodles")
    val floatY by transition.animateFloat(
        initialValue = -6f,
        targetValue = 6f,
        animationSpec = infiniteRepeatable(
            animation = tween(2600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "doodleFloat"
    )
    val wobble by transition.animateFloat(
        initialValue = -5f,
        targetValue = 5f,
        animationSpec = infiniteRepeatable(
            animation = tween(3200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "doodleWobble"
    )

    Canvas(modifier = modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        val dashEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 10f), 0f)

        // Sketchy star doodles
        drawDoodleStar(
            center = Offset(w * 0.10f, h * 0.14f + floatY),
            outerR = 16f,
            color = MangoSunshine.copy(alpha = 0.35f)
        )
        drawDoodleStar(
            center = Offset(w * 0.88f, h * 0.44f - floatY),
            outerR = 14f,
            color = ToucanCoral.copy(alpha = 0.30f)
        )
        drawDoodleStar(
            center = Offset(w * 0.14f, h * 0.72f + floatY),
            outerR = 13f,
            color = LagoonTeal.copy(alpha = 0.32f)
        )

        // Sketchy curly vine doodle loop
        val loopPath = Path().apply {
            moveTo(w * 0.04f, h * 0.42f)
            cubicTo(w * 0.10f, h * 0.38f, w * 0.13f, h * 0.45f, w * 0.08f, h * 0.47f)
            cubicTo(w * 0.03f, h * 0.49f, w * 0.07f, h * 0.54f, w * 0.14f, h * 0.52f)
        }
        drawPath(
            path = loopPath,
            color = JungleEmerald.copy(alpha = 0.22f),
            style = Stroke(width = 4f, cap = StrokeCap.Round, pathEffect = dashEffect)
        )

        // Sketchy math + and × doodles
        rotate(degrees = wobble, pivot = Offset(w * 0.90f, h * 0.78f)) {
            val cx = w * 0.90f
            val cy = h * 0.78f
            drawLine(
                color = VinePurple.copy(alpha = 0.26f),
                start = Offset(cx - 12f, cy - 12f),
                end = Offset(cx + 12f, cy + 12f),
                strokeWidth = 4.5f,
                cap = StrokeCap.Round
            )
            drawLine(
                color = VinePurple.copy(alpha = 0.26f),
                start = Offset(cx + 12f, cy - 12f),
                end = Offset(cx - 12f, cy + 12f),
                strokeWidth = 4.5f,
                cap = StrokeCap.Round
            )
        }

        // Smiling doodle cloud bottom-left
        val cloudX = w * 0.84f
        val cloudY = h * 0.23f + floatY * 0.7f
        drawCircle(color = LagoonTeal.copy(alpha = 0.14f), radius = 16f, center = Offset(cloudX, cloudY))
        drawCircle(color = LagoonTeal.copy(alpha = 0.14f), radius = 20f, center = Offset(cloudX + 18f, cloudY - 5f))
        drawCircle(color = LagoonTeal.copy(alpha = 0.14f), radius = 15f, center = Offset(cloudX + 34f, cloudY))
    }
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawDoodleStar(
    center: Offset,
    outerR: Float,
    color: Color
) {
    val innerR = outerR * 0.46f
    val path = Path()
    for (i in 0 until 10) {
        val r = if (i % 2 == 0) outerR else innerR
        val angle = (i * 36.0 - 90.0) * PI / 180.0
        val x = center.x + (r * cos(angle)).toFloat()
        val y = center.y + (r * sin(angle)).toFloat()
        if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
    }
    path.close()
    drawPath(
        path = path,
        color = color,
        style = Stroke(width = 3.5f, cap = StrokeCap.Round, join = StrokeJoin.Round)
    )
}

private data class DoodleStroke(
    val points: List<Offset>,
    val color: Color,
    val width: Float
)

@Composable
fun InteractiveDoodlePadScreen(
    explorerName: String,
    language: AppLanguage,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)

    val crayonColors = listOf(
        JungleEmerald,
        ToucanCoral,
        MangoSunshine,
        LagoonTeal,
        VinePurple,
        ForestInk
    )
    var selectedColor by remember { mutableStateOf(JungleEmerald) }
    var brushWidth by remember { mutableStateOf(12f) }
    val completedStrokes = remember { mutableStateListOf<DoodleStroke>() }
    val activePoints = remember { mutableStateListOf<Offset>() }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(
                androidx.compose.ui.graphics.Brush.verticalGradient(
                    0.0f to com.example.ui.theme.SafariLimeSoft,
                    0.30f to com.example.ui.theme.SafariCanvasMint,
                    1.0f to com.example.ui.theme.SafariCanvasMint
                )
            )
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    modifier = Modifier
                        .size(46.dp)
                        .testTag("doodle_back_button"),
                    shape = CircleShape,
                    color = JungleSurface,
                    border = BorderStroke(1.5.dp, JungleSandBorder)
                ) {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "Back",
                            tint = ForestInk
                        )
                    }
                }
                BuddyAvatar(buddy = AnimalBuddy.AARAV, size = 44.dp, animateBob = true)
                Column {
                    Text(
                        text = if (language == AppLanguage.NEPALI) "आरवको चित्रकला बोर्ड" else "$explorerName's Doodle Pad",
                        style = MaterialTheme.typography.titleLarge,
                        color = ForestInk
                    )
                    Text(
                        text = if (language == AppLanguage.NEPALI) "औँलाले मनपर्ने रङ कोर्नुहोस्!" else "Draw stars, numbers & cartoons!",
                        style = MaterialTheme.typography.bodyMedium,
                        color = ForestMutedInk
                    )
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Surface(
                    modifier = Modifier
                        .size(44.dp)
                        .testTag("doodle_undo_button"),
                    shape = CircleShape,
                    color = JungleSurface,
                    border = BorderStroke(1.5.dp, JungleSandBorder)
                ) {
                    IconButton(
                        onClick = {
                            if (completedStrokes.isNotEmpty()) {
                                completedStrokes.removeAt(completedStrokes.lastIndex)
                            }
                        }
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.Undo,
                            contentDescription = "Undo stroke",
                            tint = ForestInk
                        )
                    }
                }
                Surface(
                    modifier = Modifier
                        .size(44.dp)
                        .testTag("doodle_clear_button"),
                    shape = CircleShape,
                    color = JungleSurface,
                    border = BorderStroke(1.5.dp, JungleSandBorder)
                ) {
                    IconButton(onClick = { completedStrokes.clear() }) {
                        Icon(
                            imageVector = Icons.Rounded.DeleteSweep,
                            contentDescription = "Clear doodle pad",
                            tint = ToucanCoral
                        )
                    }
                }
            }
        }

        // Drawing Paper Card
        Surface(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .testTag("doodle_canvas_surface"),
            shape = RoundedCornerShape(28.dp),
            color = Color.White,
            border = BorderStroke(2.5.dp, JungleSandBorder),
            shadowElevation = 3.dp
        ) {
            Box(modifier = Modifier.fillMaxSize()) {
                StorybookDoodleOverlay()
                Canvas(
                    modifier = Modifier
                        .fillMaxSize()
                        .pointerInput(selectedColor, brushWidth) {
                            detectDragGestures(
                                onDragStart = { start ->
                                    activePoints.clear()
                                    activePoints.add(start)
                                },
                                onDrag = { change, _ ->
                                    change.consume()
                                    activePoints.add(change.position)
                                },
                                onDragEnd = {
                                    if (activePoints.isNotEmpty()) {
                                        completedStrokes.add(
                                            DoodleStroke(
                                                points = activePoints.toList(),
                                                color = selectedColor,
                                                width = brushWidth
                                            )
                                        )
                                        activePoints.clear()
                                    }
                                },
                                onDragCancel = { activePoints.clear() }
                            )
                        }
                ) {
                    completedStrokes.forEach { stroke ->
                        drawSmoothStroke(stroke.points, stroke.color, stroke.width)
                    }
                    if (activePoints.isNotEmpty()) {
                        drawSmoothStroke(activePoints, selectedColor, brushWidth)
                    }
                }

                if (completedStrokes.isEmpty() && activePoints.isEmpty()) {
                    Text(
                        text = if (language == AppLanguage.NEPALI) "यहाँ चित्र कोर्नुहोस्..." else "Draw here with your finger!",
                        style = MaterialTheme.typography.titleLarge,
                        color = ForestMutedInk.copy(alpha = 0.45f),
                        modifier = Modifier.align(Alignment.Center)
                    )
                }
            }
        }

        // Crayon Palette & Brush Size Bar
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            color = JungleSurface,
            border = BorderStroke(1.5.dp, JungleSandBorder)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    crayonColors.forEach { color ->
                        val isSelected = color == selectedColor
                        Box(
                            modifier = Modifier
                                .size(if (isSelected) 38.dp else 32.dp)
                                .clip(CircleShape)
                                .background(color)
                                .border(
                                    width = if (isSelected) 3.dp else 1.5.dp,
                                    color = if (isSelected) ForestInk else Color.White,
                                    shape = CircleShape
                                )
                                .minimumInteractiveComponentSize()
                                .clickable { selectedColor = color }
                        )
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    listOf(8f, 16f, 24f).forEach { w ->
                        val active = brushWidth == w
                        Surface(
                            modifier = Modifier
                                .clip(CircleShape)
                                .minimumInteractiveComponentSize()
                                .clickable { brushWidth = w },
                            shape = CircleShape,
                            color = if (active) MangoSunshine else JungleBackground,
                            border = BorderStroke(1.dp, JungleSandBorder)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Brush,
                                    contentDescription = "Brush thickness",
                                    tint = if (active) Color.White else ForestInk,
                                    modifier = Modifier.size((12 + w / 4).dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawSmoothStroke(
    points: List<Offset>,
    color: Color,
    width: Float
) {
    if (points.size == 1) {
        drawCircle(color = color, radius = width / 2f, center = points.first())
        return
    }
    val path = Path().apply {
        moveTo(points.first().x, points.first().y)
        for (i in 1 until points.size) {
            lineTo(points[i].x, points[i].y)
        }
    }
    drawPath(
        path = path,
        color = color,
        style = Stroke(width = width, cap = StrokeCap.Round, join = StrokeJoin.Round)
    )
}
