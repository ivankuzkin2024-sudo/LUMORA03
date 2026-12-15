package com.lumora.app.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/** Глобальный переключатель анимаций (настраивается на экране «Оформление»). */
val LocalMotion = compositionLocalOf { true }

/** Плавное появление блока: подъём + увеличение + проявление, с задержкой по номеру. */
fun Modifier.staggerIn(index: Int): Modifier = composed {
    val motion = LocalMotion.current
    val progress = remember { Animatable(if (motion) 0f else 1f) }
    LaunchedEffect(Unit) {
        if (motion) {
            delay(index * 65L)
            progress.animateTo(1f, spring(dampingRatio = 0.72f, stiffness = Spring.StiffnessLow))
        }
    }
    graphicsLayer {
        val p = progress.value
        alpha = p.coerceIn(0f, 1f)
        translationY = (1f - p) * 48.dp.toPx()
        val s = 0.94f + 0.06f * p
        scaleX = s
        scaleY = s
    }
}

/** Нажатие с упругим «вдавливанием». Ставь первым в цепочке модификаторов. */
fun Modifier.bouncyClick(onClick: () -> Unit): Modifier = composed {
    val motion = LocalMotion.current
    val source = remember { MutableInteractionSource() }
    val pressed by source.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed && motion) 0.94f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium),
        label = "press"
    )
    graphicsLayer { scaleX = scale; scaleY = scale }
        .clickable(interactionSource = source, indication = null, onClick = onClick)
}

/** Медленно плывущие цветные «туманности» на фоне приложения. */
@Composable
fun AuroraBackground(accent: Color, dark: Boolean, modifier: Modifier = Modifier) {
    val motion = LocalMotion.current
    val inf = rememberInfiniteTransition(label = "aurora")
    val loop by inf.animateFloat(
        initialValue = 0f,
        targetValue = (2 * PI).toFloat(),
        animationSpec = infiniteRepeatable(tween(16000, easing = LinearEasing)),
        label = "auroraLoop"
    )
    Canvas(modifier.fillMaxSize()) {
        val ph = if (motion) loop else 0f
        val k = if (dark) 1f else 0.55f
        val w = size.width
        val h = size.height
        fun orb(cx: Float, cy: Float, radius: Float, color: Color, alpha: Float) {
            drawCircle(
                brush = Brush.radialGradient(
                    listOf(color.copy(alpha = alpha * k), Color.Transparent),
                    center = Offset(cx, cy),
                    radius = radius
                ),
                radius = radius,
                center = Offset(cx, cy)
            )
        }
        orb(w * (0.15f + 0.12f * sin(ph)), h * (0.12f + 0.06f * cos(ph)), w * 0.85f, accent, 0.30f)
        orb(w * (0.90f - 0.12f * cos(ph)), h * (0.50f + 0.08f * sin(ph)), w * 0.80f, LumoraBlue, 0.20f)
        orb(w * (0.25f + 0.10f * cos(ph + 1f)), h * (0.92f - 0.05f * sin(ph)), w * 0.90f, LumoraPink, 0.14f)
    }
}

/** Три бегущие градиентные волны — как в цветном виджете «свободный день». */
@Composable
fun WaveLayer(accent: Color, modifier: Modifier = Modifier) {
    val motion = LocalMotion.current
    val inf = rememberInfiniteTransition(label = "waves")
    val loop by inf.animateFloat(
        initialValue = 0f,
        targetValue = (2 * PI).toFloat(),
        animationSpec = infiniteRepeatable(tween(7000, easing = LinearEasing)),
        label = "waveLoop"
    )
    Canvas(modifier) {
        val ph = if (motion) loop else 0f
        val twoPi = (2 * PI).toFloat()
        fun wave(base: Float, amp: Float, cycles: Float, phase: Float, color: Color) {
            val path = Path()
            path.moveTo(0f, size.height)
            var x = 0f
            while (x <= size.width) {
                path.lineTo(x, base + amp * sin(x / size.width * cycles * twoPi + phase))
                x += 10f
            }
            path.lineTo(size.width, size.height)
            path.close()
            drawPath(
                path,
                Brush.verticalGradient(
                    listOf(color.copy(alpha = 0.42f), color.copy(alpha = 0f)),
                    startY = base - amp,
                    endY = size.height
                )
            )
        }
        val h = size.height
        wave(h * 0.68f, h * 0.050f, 1.5f, ph, accent)
        wave(h * 0.76f, h * 0.045f, 2f, 1f - ph, LumoraBlue)
        wave(h * 0.84f, h * 0.040f, 1f, ph * 2f, LumoraPink)
    }
}

/** Вращающееся кольцо с «дыханием» — центральный элемент большой карточки. */
@Composable
fun OrbitRing(
    accent: Color,
    disc: Color,
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    val motion = LocalMotion.current
    val inf = rememberInfiniteTransition(label = "orbit")
    val rotation by inf.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(tween(4200, easing = LinearEasing)),
        label = "orbitRot"
    )
    val breathe by inf.animateFloat(
        initialValue = 0.97f,
        targetValue = 1.035f,
        animationSpec = infiniteRepeatable(tween(2400, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "orbitBreathe"
    )
    Box(
        modifier.graphicsLayer {
            val s = if (motion) breathe else 1f
            scaleX = s
            scaleY = s
        },
        contentAlignment = Alignment.Center
    ) {
        Canvas(Modifier.matchParentSize()) {
            val stroke = 12.dp.toPx()
            val d = size.minDimension - stroke
            val topLeft = Offset(stroke / 2f + (size.width - size.minDimension) / 2f, stroke / 2f + (size.height - size.minDimension) / 2f)
            drawCircle(Color.White.copy(alpha = 0.10f), radius = d / 2f, style = Stroke(stroke))
            rotate(if (motion) rotation else -50f) {
                drawArc(
                    brush = Brush.sweepGradient(
                        0f to accent.copy(alpha = 0f),
                        0.33f to LumoraBlue,
                        1f to accent.copy(alpha = 0f)
                    ),
                    startAngle = 0f,
                    sweepAngle = 120f,
                    useCenter = false,
                    topLeft = topLeft,
                    size = androidx.compose.ui.geometry.Size(d, d),
                    style = Stroke(stroke, cap = StrokeCap.Round)
                )
            }
            drawCircle(disc, radius = d / 2f - stroke * 0.9f)
        }
        content()
    }
}
