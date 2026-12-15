package com.lumora.app.ui

import android.provider.Settings
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.ClipOp
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.min
import kotlin.math.pow
import kotlin.math.sin

/*
 * Заставка LUMORA в духе моушн-графики (Alight Motion): все движение собрано
 * на одной «таймлинии» в миллисекундах, как ключевые кадры в видеоредакторе.
 *
 *    0 –  780  цветные полосы-«шторки» пролетают по экрану
 *  250 – 1000  кольцо логотипа прорисовывается, затем орбита
 *  600 – 1150  звезда «выскакивает» с перелётом, вспышка и ударная волна
 *  700 – 1500  разлёт искр
 * 1150 – 2000  буквы LUMORA выпрыгивают по очереди
 * 1850 – 2400  подзаголовок и линия
 * 2000 – 2500  блик по логотипу
 * 2690 – 3500  выход: круглая «диафрагма» раскрывает приложение
 * Тап по экрану — пропустить к выходу.
 */

private const val TOTAL = 3500f
private const val EXIT_START = 2750f
private const val LOGO_Y = 0.38f
private const val LETTERS = "LUMORA"

private fun seg(t: Float, from: Float, to: Float): Float = ((t - from) / (to - from)).coerceIn(0f, 1f)
private fun easeOutCubic(x: Float): Float = 1f - (1f - x).pow(3)
private fun easeInCubic(x: Float): Float = x * x * x
private fun easeInOutCubic(x: Float): Float = if (x < 0.5f) 4f * x * x * x else 1f - (-2f * x + 2f).pow(3) / 2f
private fun easeOutExpo(x: Float): Float = if (x >= 1f) 1f else 1f - 2f.pow(-10f * x)
private fun easeOutBack(x: Float): Float {
    val c1 = 1.70158f
    val c3 = c1 + 1f
    return 1f + c3 * (x - 1f).pow(3) + c1 * (x - 1f).pow(2)
}

@Composable
fun LumoraSplash(onReveal: () -> Unit, onFinished: () -> Unit) {
    val context = LocalContext.current
    // Уважаем системную настройку «убрать анимацию»
    val allowed = remember {
        Settings.Global.getFloat(context.contentResolver, Settings.Global.ANIMATOR_DURATION_SCALE, 1f) > 0f
    }
    var clock by remember { mutableFloatStateOf(0f) }
    val reveal by rememberUpdatedState(onReveal)
    val finished by rememberUpdatedState(onFinished)

    LaunchedEffect(Unit) {
        if (!allowed) {
            reveal()
            finished()
            return@LaunchedEffect
        }
        var revealed = false
        var last = withFrameNanos { it }
        while (clock < TOTAL) {
            val now = withFrameNanos { it }
            val dt = ((now - last) / 1_000_000f).coerceAtMost(48f)
            last = now
            clock = (clock + dt).coerceAtMost(TOTAL)
            if (!revealed && clock >= EXIT_START - 60f) {
                revealed = true
                reveal()
            }
        }
        finished()
    }

    BoxWithConstraints(
        Modifier
            .fillMaxSize()
            .pointerInput(Unit) {
                detectTapGestures { if (clock < EXIT_START - 60f) clock = EXIT_START - 60f }
            }
    ) {
        val logoR = minOf(maxWidth, maxHeight) * 0.22f
        val textTop = maxHeight * LOGO_Y + logoR * 1.7f

        // Нижний слой: тёмная «шторка» с круглым отверстием, через которое видно приложение
        Canvas(Modifier.fillMaxSize()) { drawCover(clock) }

        // Верхний слой: логотип + надписи, на выходе увеличиваются и гаснут
        Box(
            Modifier
                .fillMaxSize()
                .graphicsLayer {
                    alpha = 1f - seg(clock, EXIT_START, EXIT_START + 400f)
                    val s = 1f + 0.35f * easeInCubic(seg(clock, EXIT_START, TOTAL))
                    scaleX = s
                    scaleY = s
                    transformOrigin = TransformOrigin(0.5f, LOGO_Y)
                }
        ) {
            Canvas(Modifier.fillMaxSize()) { drawLogo(clock) }

            Column(
                Modifier.fillMaxWidth().offset(y = textTop),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row {
                    LETTERS.forEachIndexed { i, ch ->
                        Text(
                            text = ch.toString(),
                            style = TextStyle(
                                brush = Brush.verticalGradient(listOf(Color.White, Color(0xFFBFA8FF))),
                                fontSize = 46.sp,
                                fontWeight = FontWeight.ExtraBold
                            ),
                            modifier = Modifier
                                .padding(horizontal = 3.dp)
                                .graphicsLayer {
                                    val from = 1150f + i * 80f
                                    val s = seg(clock, from, from + 520f)
                                    alpha = (s * 2.2f).coerceIn(0f, 1f)
                                    translationY = (1f - easeOutBack(s)) * 70.dp.toPx()
                                    val sc = 0.5f + 0.5f * easeOutBack(s)
                                    scaleX = sc
                                    scaleY = sc
                                    rotationZ = (1f - easeOutCubic(s)) * (if (i % 2 == 0) -14f else 14f)
                                }
                        )
                    }
                }
                Text(
                    text = "ШКОЛЬНЫЙ ПЛАНЕР",
                    style = TextStyle(color = LumoraMuted, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, letterSpacing = 5.sp),
                    modifier = Modifier
                        .padding(top = 12.dp)
                        .graphicsLayer {
                            val e = easeOutCubic(seg(clock, 1900f, 2400f))
                            alpha = e
                            scaleX = 1.25f - 0.25f * e
                            translationY = (1f - e) * 16.dp.toPx()
                        }
                )
                Box(
                    Modifier
                        .padding(top = 14.dp)
                        .width(120.dp)
                        .height(2.dp)
                        .graphicsLayer { scaleX = easeOutCubic(seg(clock, 1850f, 2450f)) }
                        .background(Brush.horizontalGradient(listOf(Color.Transparent, LumoraViolet, LumoraBlue, Color.Transparent)))
                )
            }
        }
    }
}

private fun DrawScope.drawCover(t: Float) {
    val c = Offset(size.width / 2f, size.height * LOGO_Y)
    val e = seg(t, EXIT_START, TOTAL)
    val holeR = hypot(size.width, size.height) * easeInOutCubic(e)
    if (holeR <= 0.5f) {
        drawRect(LumoraNight)
        return
    }
    val hole = Path().apply { addOval(Rect(center = c, radius = holeR)) }
    clipPath(hole, clipOp = ClipOp.Difference) { drawRect(LumoraNight) }
    if (e < 0.98f) {
        drawCircle(
            brush = Brush.sweepGradient(listOf(LumoraViolet, LumoraBlue, LumoraPink, LumoraViolet), center = c),
            radius = holeR,
            center = c,
            alpha = 1f - e,
            style = Stroke(width = size.minDimension * 0.03f * (1f - e))
        )
    }
}

private fun starPath(c: Offset, outer: Float, inner: Float, rotationDeg: Float): Path {
    val p = Path()
    val rot = Math.toRadians((rotationDeg - 90f).toDouble())
    for (i in 0 until 10) {
        val r = if (i % 2 == 0) outer else inner
        val a = rot + i * PI / 5.0
        val x = c.x + (r * cos(a)).toFloat()
        val y = c.y + (r * sin(a)).toFloat()
        if (i == 0) p.moveTo(x, y) else p.lineTo(x, y)
    }
    p.close()
    return p
}

private fun DrawScope.drawLogo(t: Float) {
    val c = Offset(size.width / 2f, size.height * LOGO_Y)
    val r = min(size.width, size.height) * 0.22f
    val w = size.width
    val h = size.height

    // 1. Мягкое свечение за логотипом
    val glow = easeOutCubic(seg(t, 150f, 1100f))
    val gr = r * 3.2f * (1f + 0.10f * sin(t / 330f))
    drawCircle(
        brush = Brush.radialGradient(
            listOf(
                LumoraViolet.copy(alpha = 0.40f * glow),
                LumoraBlue.copy(alpha = 0.12f * glow),
                Color.Transparent
            ),
            center = c,
            radius = gr
        ),
        radius = gr,
        center = c
    )

    // 2. Цветные косые полосы-«шторки»
    val bandColors = listOf(LumoraViolet, LumoraBlue, LumoraPink)
    bandColors.forEachIndexed { i, col ->
        val p = easeInOutCubic(seg(t, 80f + i * 110f, 780f + i * 110f))
        if (p > 0.001f && p < 0.999f) {
            val x = -w * 0.4f + p * (w * 1.8f)
            val band = w * (0.16f - i * 0.03f)
            val slant = h * 0.25f
            val path = Path().apply {
                moveTo(x, 0f)
                lineTo(x + band, 0f)
                lineTo(x + band - slant, h)
                lineTo(x - slant, h)
                close()
            }
            drawPath(
                path,
                Brush.horizontalGradient(
                    listOf(Color.Transparent, col.copy(alpha = 0.55f), Color.Transparent),
                    startX = x - slant,
                    endX = x + band
                )
            )
        }
    }

    // 3. Кольцо логотипа (прорисовка по кругу)
    val ringP = easeOutCubic(seg(t, 250f, 1000f))
    if (ringP > 0f) {
        drawArc(
            brush = Brush.sweepGradient(listOf(LumoraViolet, LumoraBlue, LumoraPink, LumoraViolet), center = c),
            startAngle = -90f,
            sweepAngle = 360f * ringP,
            useCenter = false,
            topLeft = Offset(c.x - r, c.y - r),
            size = Size(r * 2f, r * 2f),
            style = Stroke(width = r * 0.085f, cap = StrokeCap.Round)
        )
    }
    val ring2P = easeOutCubic(seg(t, 400f, 1200f))
    if (ring2P > 0f) {
        drawArc(
            color = Color.White.copy(alpha = 0.25f),
            startAngle = -90f,
            sweepAngle = -360f * ring2P,
            useCenter = false,
            topLeft = Offset(c.x - r * 1.18f, c.y - r * 1.18f),
            size = Size(r * 2.36f, r * 2.36f),
            style = Stroke(width = r * 0.02f, cap = StrokeCap.Round)
        )
    }

    // 4. Наклонная орбита и планета на ней
    val orbP = easeOutCubic(seg(t, 500f, 1300f))
    val a = r * 1.38f
    val b = r * 0.50f
    val phiDeg = -28f + 50f * (1f - orbP)
    if (orbP > 0f) {
        rotate(phiDeg, pivot = c) {
            drawArc(
                brush = Brush.linearGradient(
                    listOf(LumoraBlue, LumoraPink),
                    start = Offset(c.x - a, c.y),
                    end = Offset(c.x + a, c.y)
                ),
                startAngle = 180f,
                sweepAngle = 360f * orbP,
                useCenter = false,
                topLeft = Offset(c.x - a, c.y - b),
                size = Size(a * 2f, b * 2f),
                style = Stroke(width = r * 0.04f, cap = StrokeCap.Round)
            )
        }
    }
    val ps = easeOutBack(seg(t, 900f, 1300f))
    if (ps > 0f) {
        val phi = Math.toRadians(phiDeg.toDouble()).toFloat()
        val theta = t * 0.0042f + 2.2f
        val px = a * cos(theta)
        val py = b * sin(theta)
        val pc = Offset(c.x + px * cos(phi) - py * sin(phi), c.y + px * sin(phi) + py * cos(phi))
        drawCircle(Color.White.copy(alpha = 0.22f), radius = r * 0.17f * ps, center = pc)
        drawCircle(Color.White, radius = r * 0.07f * ps, center = pc)
    }

    // 5. Звезда: выскакивает с перелётом и докручивается
    val starIn = easeOutBack(seg(t, 600f, 1150f))
    if (starIn > 0f) {
        val rot = -144f * (1f - easeOutCubic(seg(t, 600f, 1400f)))
        val idle = 1f + 0.03f * sin(t / 300f) * seg(t, 1500f, 1700f)
        val star = starPath(c, r * 0.56f, r * 0.24f, rot)
        val fill = Brush.linearGradient(
            listOf(Color.White, Color(0xFFCDBBFF)),
            start = Offset(c.x, c.y - r * 0.5f),
            end = Offset(c.x, c.y + r * 0.5f)
        )
        scale(starIn * idle, pivot = c) {
            drawPath(star, fill)
            drawPath(star, fill, style = Stroke(width = r * 0.06f, join = StrokeJoin.Round))
        }
    }

    // 6. Вспышка и ударная волна в момент появления звезды
    val flash = seg(t, 650f, 1050f)
    if (flash > 0f && flash < 1f) {
        val fr = r * (0.6f + 1.1f * easeOutCubic(flash))
        drawCircle(
            brush = Brush.radialGradient(
                listOf(Color.White.copy(alpha = 0.75f * (1f - flash)), Color.Transparent),
                center = c,
                radius = fr
            ),
            radius = fr,
            center = c
        )
    }
    val sw = seg(t, 620f, 1150f)
    if (sw > 0.001f && sw < 0.999f) {
        drawCircle(
            color = Color.White.copy(alpha = 0.6f * (1f - sw)),
            radius = r * (0.3f + 1.4f * easeOutCubic(sw)),
            center = c,
            style = Stroke(width = r * 0.03f)
        )
    }

    // 7. Искры
    val sp = seg(t, 700f, 1500f)
    if (sp > 0f && sp < 1f) {
        val e = easeOutExpo(sp)
        for (i in 0 until 20) {
            val ang = i * (2f * PI.toFloat() / 20f) + (i % 3) * 0.13f
            val speed = 0.8f + (i % 4) * 0.25f
            val dist = r * (1.1f + 2.2f * speed * e)
            val pos = Offset(c.x + cos(ang) * dist, c.y + sin(ang) * dist)
            val col = when (i % 3) {
                0 -> LumoraViolet
                1 -> LumoraBlue
                else -> LumoraPink
            }
            drawCircle(col.copy(alpha = 1f - sp), radius = r * 0.035f * (1f - sp) + 1.5f, center = pos)
        }
    }

    // 8. Блик, пробегающий по логотипу
    val g = seg(t, 2000f, 2500f)
    if (g > 0.001f && g < 0.999f) {
        val circle = Path().apply { addOval(Rect(center = c, radius = r * 1.1f)) }
        clipPath(circle) {
            val gx = c.x - r * 1.6f + g * r * 3.2f
            val gw = r * 0.35f
            val gp = Path().apply {
                moveTo(gx, c.y - r * 1.2f)
                lineTo(gx + gw, c.y - r * 1.2f)
                lineTo(gx + gw - r * 0.5f, c.y + r * 1.2f)
                lineTo(gx - r * 0.5f, c.y + r * 1.2f)
                close()
            }
            drawPath(
                gp,
                Brush.horizontalGradient(
                    listOf(Color.Transparent, Color.White.copy(alpha = 0.40f), Color.Transparent),
                    startX = gx - r * 0.5f,
                    endX = gx + gw
                )
            )
        }
    }
}
