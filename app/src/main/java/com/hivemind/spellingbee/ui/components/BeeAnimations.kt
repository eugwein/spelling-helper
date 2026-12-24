package com.hivemind.spellingbee.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

@Composable
fun AnimatedBeeMascot(
    cheering: Boolean,
    modifier: Modifier = Modifier
) {
    val infinite = rememberInfiniteTransition(label = "beeFloat")
    val floatY by infinite.animateFloat(
        initialValue = -3f,
        targetValue = 3f,
        animationSpec = infiniteRepeatable(
            animation = tween(if (cheering) 260 else 1500, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "floatY"
    )
    val tilt by infinite.animateFloat(
        initialValue = if (cheering) -10f else -3f,
        targetValue = if (cheering) 10f else 3f,
        animationSpec = infiniteRepeatable(
            animation = tween(if (cheering) 240 else 1700, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "tilt"
    )

    Canvas(
        modifier = modifier
            .size(48.dp)
            .graphicsLayer {
                translationY = floatY
                rotationZ = tilt
                if (cheering) {
                    scaleX = 1.12f
                    scaleY = 1.12f
                }
            }
    ) {
        val w = size.width
        val h = size.height

        // Left & right wings
        rotate(-22f, pivot = Offset(w * 0.38f, h * 0.34f)) {
            drawOval(
                color = Color(0xCCBAE6FD),
                topLeft = Offset(w * 0.22f, h * 0.14f),
                size = Size(w * 0.28f, h * 0.36f)
            )
        }
        rotate(22f, pivot = Offset(w * 0.62f, h * 0.34f)) {
            drawOval(
                color = Color(0xCCBAE6FD),
                topLeft = Offset(w * 0.50f, h * 0.14f),
                size = Size(w * 0.28f, h * 0.36f)
            )
        }

        // Bee body
        drawOval(
            color = Color(0xFFFBBF24),
            topLeft = Offset(w * 0.18f, h * 0.36f),
            size = Size(w * 0.64f, h * 0.48f)
        )
        drawOval(
            color = Color(0xFF92400E),
            topLeft = Offset(w * 0.18f, h * 0.36f),
            size = Size(w * 0.64f, h * 0.48f),
            style = Stroke(width = w * 0.045f)
        )

        // Stripes
        drawLine(
            color = Color(0xFF292524),
            start = Offset(w * 0.44f, h * 0.39f),
            end = Offset(w * 0.44f, h * 0.81f),
            strokeWidth = w * 0.085f,
            cap = StrokeCap.Round
        )
        drawLine(
            color = Color(0xFF292524),
            start = Offset(w * 0.62f, h * 0.39f),
            end = Offset(w * 0.62f, h * 0.81f),
            strokeWidth = w * 0.085f,
            cap = StrokeCap.Round
        )

        // Stinger
        val stinger = Path().apply {
            moveTo(w * 0.81f, h * 0.56f)
            lineTo(w * 0.94f, h * 0.60f)
            lineTo(w * 0.81f, h * 0.66f)
            close()
        }
        drawPath(stinger, color = Color(0xFF292524))

        // Eye & smile
        drawCircle(
            color = Color(0xFF1C1917),
            radius = w * 0.042f,
            center = Offset(w * 0.30f, h * 0.55f)
        )
        val smile = Path().apply {
            moveTo(w * 0.24f, h * 0.64f)
            quadraticTo(w * 0.30f, h * 0.72f, w * 0.36f, h * 0.64f)
        }
        drawPath(
            path = smile,
            color = Color(0xFF1C1917),
            style = Stroke(width = w * 0.036f, cap = StrokeCap.Round)
        )
    }
}

@Composable
fun SoundWaveIndicator(
    isSpeaking: Boolean,
    modifier: Modifier = Modifier
) {
    val infinite = rememberInfiniteTransition(label = "wave")
    val barCount = 7
    val phases = listOf(0, 120, 240, 320, 180, 280, 80)

    Row(
        modifier = modifier.height(26.dp),
        horizontalArrangement = Arrangement.spacedBy(5.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        for (i in 0 until barCount) {
            val fraction by infinite.animateFloat(
                initialValue = 0.28f,
                targetValue = 1.0f,
                animationSpec = infiniteRepeatable(
                    animation = tween(durationMillis = 480 + (i % 3) * 90, delayMillis = phases[i]),
                    repeatMode = RepeatMode.Reverse
                ),
                label = "bar$i"
            )
            val heightFrac = if (isSpeaking) fraction else 0.25f
            Canvas(
                modifier = Modifier
                    .width(4.dp)
                    .height(22.dp)
            ) {
                val barH = size.height * heightFrac
                val top = (size.height - barH) / 2f
                drawRoundRect(
                    color = Color(0xFFF59E0B).copy(alpha = if (isSpeaking) 0.95f else 0.35f),
                    topLeft = Offset(0f, top),
                    size = Size(size.width, barH),
                    cornerRadius = CornerRadius(6f, 6f)
                )
            }
        }
    }
}

private data class ConfettiParticle(
    var x: Float,
    var y: Float,
    var vx: Float,
    var vy: Float,
    val size: Float,
    val color: Color,
    var rotation: Float,
    val vRot: Float,
    var alpha: Float
)

@Composable
fun ConfettiOverlay(
    triggerId: Int,
    modifier: Modifier = Modifier
) {
    val particles = remember { mutableListOf<ConfettiParticle>() }
    var frameTick by remember { mutableLongStateOf(0L) }

    val palette = remember {
        listOf(
            Color(0xFFF59E0B),
            Color(0xFFFBBF24),
            Color(0xFF10B981),
            Color(0xFF38BDF8),
            Color(0xFFFB7185),
            Color(0xFFA78BFA)
        )
    }

    LaunchedEffect(triggerId) {
        if (triggerId <= 0) return@LaunchedEffect
        particles.clear()
        val rng = Random(System.nanoTime())
        repeat(60) {
            val angle = rng.nextDouble(0.0, 2.0 * PI)
            val speed = rng.nextDouble(5.0, 14.0).toFloat()
            particles.add(
                ConfettiParticle(
                    x = 0.5f + rng.nextFloat() * 0.1f - 0.05f,
                    y = 0.30f + rng.nextFloat() * 0.06f - 0.03f,
                    vx = (cos(angle) * speed).toFloat(),
                    vy = (sin(angle) * speed - 6f).toFloat(),
                    size = rng.nextFloat() * 10f + 8f,
                    color = palette[rng.nextInt(palette.size)],
                    rotation = rng.nextFloat() * 360f,
                    vRot = rng.nextFloat() * 16f - 8f,
                    alpha = 1f
                )
            )
        }

        var lastTime = 0L
        while (particles.any { it.alpha > 0.02f }) {
            withFrameNanos { now ->
                if (lastTime == 0L) lastTime = now
                val dt = ((now - lastTime) / 16_000_000f).coerceIn(0.1f, 2.5f)
                lastTime = now

                val iter = particles.iterator()
                while (iter.hasNext()) {
                    val p = iter.next()
                    p.x += (p.vx * dt) / 1000f
                    p.y += (p.vy * dt) / 1000f
                    p.vy += 0.38f * dt
                    p.vx *= 0.99f
                    p.rotation += p.vRot * dt
                    p.alpha -= 0.014f * dt
                    if (p.alpha <= 0.02f || p.y > 1.2f) {
                        iter.remove()
                    }
                }
                frameTick = now
            }
        }
        frameTick = 0L
    }

    if (particles.isNotEmpty() || frameTick != 0L) {
        Box(modifier = modifier.fillMaxSize()) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                @Suppress("UNUSED_EXPRESSION")
                frameTick
                for (p in particles) {
                    val px = p.x * size.width
                    val py = p.y * size.height
                    rotate(p.rotation, pivot = Offset(px, py)) {
                        drawRect(
                            color = p.color.copy(alpha = p.alpha.coerceIn(0f, 1f)),
                            topLeft = Offset(px - p.size / 2f, py - p.size / 3f),
                            size = Size(p.size, p.size * 0.65f)
                        )
                    }
                }
            }
        }
    }
}
