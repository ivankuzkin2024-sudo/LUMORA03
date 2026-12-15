package com.lumora.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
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
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.MoreHoriz
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Widgets
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lumora.app.ui.AuroraBackground
import com.lumora.app.ui.LocalMotion
import com.lumora.app.ui.LumoraBlue
import com.lumora.app.ui.LumoraMuted
import com.lumora.app.ui.LumoraNight
import com.lumora.app.ui.LumoraPanel
import com.lumora.app.ui.LumoraSplash
import com.lumora.app.ui.LumoraViolet
import com.lumora.app.ui.LumoraWhite
import com.lumora.app.ui.OrbitRing
import com.lumora.app.ui.WaveLayer
import com.lumora.app.ui.bouncyClick
import com.lumora.app.ui.staggerIn
import kotlinx.coroutines.delay
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale

private val Night = LumoraNight
private val Panel = LumoraPanel
private val Muted = LumoraMuted
private val Violet = LumoraViolet
private val White = LumoraWhite

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { LumoraRoot() }
    }
}

data class Lesson(val subject: String, val start: String, val end: String, val room: String = "")

/** Заставка поверх приложения; приложение появляется в момент раскрытия «диафрагмы». */
@Composable
fun LumoraRoot() {
    var splashDone by rememberSaveable { mutableStateOf(false) }
    var appVisible by rememberSaveable { mutableStateOf(false) }
    Box(Modifier.fillMaxSize().background(Night)) {
        if (appVisible) LumoraApp()
        if (!splashDone) LumoraSplash(onReveal = { appVisible = true }, onFinished = { splashDone = true })
    }
}

@Composable
fun LumoraApp() {
    var page by remember { mutableIntStateOf(0) }
    var lightMode by remember { mutableStateOf(false) }
    var accentTarget by remember { mutableStateOf(Violet) }
    var corner by remember { mutableFloatStateOf(30f) }
    var widgetStyle by remember { mutableStateOf("Midnight") }
    var animations by remember { mutableStateOf(true) }

    // Смена темы/акцента перетекает плавно, а не щёлкает
    val colorSpec = tween<Color>(450)
    val accent by animateColorAsState(accentTarget, colorSpec, label = "accent")
    val bg by animateColorAsState(if (lightMode) Color(0xFFF4F5FA) else Night, colorSpec, label = "bg")
    val panel by animateColorAsState(if (lightMode) Color.White else Panel, colorSpec, label = "panel")
    val text by animateColorAsState(if (lightMode) Color(0xFF171B2C) else White, colorSpec, label = "text")
    val muted by animateColorAsState(if (lightMode) Color(0xFF727A91) else Muted, colorSpec, label = "muted")
    val shape = RoundedCornerShape(corner.dp)

    CompositionLocalProvider(LocalMotion provides animations) {
        MaterialTheme(colorScheme = if (lightMode) lightColorScheme(primary = accent) else darkColorScheme(primary = accent, background = bg, surface = panel, onSurface = text)) {
            Box(Modifier.fillMaxSize().background(bg)) {
                AuroraBackground(accent, !lightMode)
                Scaffold(
                    containerColor = Color.Transparent,
                    bottomBar = {
                        NavigationBar(containerColor = panel, contentColor = text, tonalElevation = 0.dp) {
                            val items = listOf("Главная", "Расписание", "Виджеты", "Темы", "Ещё")
                            val icons = listOf(Icons.Default.Home, Icons.Default.CalendarMonth, Icons.Default.Widgets, Icons.Default.Palette, Icons.Default.MoreHoriz)
                            items.forEachIndexed { index, label ->
                                val selected = page == index
                                val iconScale by animateFloatAsState(
                                    targetValue = if (selected && animations) 1.28f else 1f,
                                    animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium),
                                    label = "navIcon"
                                )
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = { page = index },
                                    icon = { Icon(icons[index], contentDescription = label, modifier = Modifier.graphicsLayer { scaleX = iconScale; scaleY = iconScale }) },
                                    label = { Text(label, fontSize = 10.sp, fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium) },
                                    colors = NavigationBarItemDefaults.colors(selectedIconColor = Color.White, selectedTextColor = text, indicatorColor = accent.copy(alpha = 0.30f), unselectedIconColor = muted, unselectedTextColor = muted)
                                )
                            }
                        }
                    }
                ) { padding ->
                    AnimatedContent(
                        targetState = page,
                        modifier = Modifier.padding(padding),
                        transitionSpec = {
                            if (!animations) {
                                EnterTransition.None togetherWith ExitTransition.None
                            } else {
                                val dir = if (targetState > initialState) 1 else -1
                                (fadeIn(tween(380, delayMillis = 90)) +
                                    slideInHorizontally(tween(460, easing = FastOutSlowInEasing)) { dir * it / 5 } +
                                    scaleIn(tween(460), initialScale = 0.93f)) togetherWith
                                    (fadeOut(tween(160)) + slideOutHorizontally(tween(300)) { -dir * it / 6 })
                            }
                        },
                        label = "page"
                    ) { selected ->
                        when (selected) {
                            0 -> HomeScreen(panel, panel.copy(alpha = .72f), text, muted, accent, shape)
                            1 -> ScheduleScreen(panel, text, muted, accent, shape)
                            2 -> WidgetsScreen(panel, text, muted, accent, shape, widgetStyle) { widgetStyle = it }
                            3 -> ThemesScreen(panel, text, muted, accent, accentTarget, shape, lightMode, { lightMode = it }, { accentTarget = it }, corner, { corner = it }, animations, { animations = it })
                            else -> MoreScreen(panel, text, muted, accent, shape, { page = 3 })
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ScreenColumn(content: @Composable ColumnScope.() -> Unit) {
    Column(Modifier.fillMaxSize().background(Color.Transparent).verticalScroll(rememberScrollState()).padding(horizontal = 20.dp, vertical = 22.dp), content = content)
}

@Composable
fun BrandHeader(title: String, subtitle: String? = null, text: Color, muted: Color) {
    Column(Modifier.staggerIn(0)) {
        Text(title, color = text, fontSize = 30.sp, fontWeight = FontWeight.Bold)
        if (subtitle != null) Text(subtitle, color = muted, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(top = 5.dp))
    }
}

@Composable
fun PanelCard(panel: Color, shape: RoundedCornerShape, modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) {
    Column(modifier.fillMaxWidth().clip(shape).background(panel).padding(20.dp), content = content)
}

@Composable
private fun rememberNow(): LocalDateTime {
    var now by remember { mutableStateOf(LocalDateTime.now()) }
    LaunchedEffect(Unit) {
        while (true) {
            delay(1000)
            now = LocalDateTime.now()
        }
    }
    return now
}

@Composable
private fun ClockPart(value: String, color: Color) {
    val motion = LocalMotion.current
    AnimatedContent(
        targetState = value,
        transitionSpec = {
            if (!motion) {
                EnterTransition.None togetherWith ExitTransition.None
            } else {
                (slideInVertically(tween(350)) { it / 2 } + fadeIn(tween(350))) togetherWith
                    (slideOutVertically(tween(350)) { -it / 2 } + fadeOut(tween(250)))
            }
        },
        label = "clockPart"
    ) { v -> Text(v, color = color, fontSize = 62.sp, fontWeight = FontWeight.Bold) }
}

/** Живые часы и дата: цифры «перекатываются», двоеточие мигает. */
@Composable
private fun ClockBlock(text: Color, muted: Color, modifier: Modifier = Modifier) {
    val now = rememberNow()
    val motion = LocalMotion.current
    val hh = now.hour.toString().padStart(2, '0')
    val mm = now.minute.toString().padStart(2, '0')
    val blink by rememberInfiniteTransition(label = "colon").animateFloat(
        initialValue = 1f,
        targetValue = 0.25f,
        animationSpec = infiniteRepeatable(tween(900, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "blink"
    )
    val date = now.format(DateTimeFormatter.ofPattern("EEEE, d MMMM", Locale.forLanguageTag("ru")))
        .replaceFirstChar { it.uppercase() }
    Column(modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            ClockPart(hh, text)
            Text(":", color = text.copy(alpha = if (motion) blink else 1f), fontSize = 62.sp, fontWeight = FontWeight.Bold)
            ClockPart(mm, text)
        }
        Text(date, color = muted, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
fun HomeScreen(panel: Color, secondary: Color, text: Color, muted: Color, accent: Color, shape: RoundedCornerShape) {
    ScreenColumn {
        Text("L U M O R A", color = accent, fontSize = 13.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = 3.sp, modifier = Modifier.align(Alignment.CenterHorizontally).staggerIn(0))
        Spacer(Modifier.height(18.dp))
        ClockBlock(text, muted, Modifier.align(Alignment.CenterHorizontally).staggerIn(1))
        Spacer(Modifier.height(28.dp))
        Box(Modifier.fillMaxWidth().height(440.dp).staggerIn(2).clip(RoundedCornerShape(38.dp)).background(secondary)) {
            WaveLayer(accent, Modifier.fillMaxSize())
            Column(Modifier.fillMaxSize().padding(20.dp)) {
                Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                    Surface(color = Color.White.copy(alpha = .13f), shape = CircleShape) { Text("СВОБОДНО", color = text, fontWeight = FontWeight.Bold, fontSize = 12.sp, modifier = Modifier.padding(horizontal = 18.dp, vertical = 9.dp)) }
                }
                Spacer(Modifier.height(22.dp))
                Text("Сегодня уроков нет", color = text, fontSize = 27.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
                Spacer(Modifier.weight(1f))
                Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                    OrbitRing(accent = accent, disc = panel, modifier = Modifier.size(205.dp)) {
                        Text("—", color = text, fontSize = 42.sp, fontWeight = FontWeight.Light)
                    }
                }
                Spacer(Modifier.weight(1f))
                Text("Сегодня уроков нет", color = text, fontSize = 19.sp, fontWeight = FontWeight.Bold, modifier = Modifier.align(Alignment.CenterHorizontally))
                Text("Следующий учебный день — завтра", color = muted, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.align(Alignment.CenterHorizontally).padding(top = 8.dp))
            }
        }
        Spacer(Modifier.height(18.dp))
        PanelCard(panel, shape, Modifier.staggerIn(3)) {
            Text("Следующий урок", color = muted, fontWeight = FontWeight.SemiBold)
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("Математика", color = text, fontSize = 23.sp, fontWeight = FontWeight.Bold)
                    Text("Завтра · 08:00–08:45", color = muted, fontSize = 13.sp)
                }
                Text("08:00", color = accent, fontSize = 28.sp, fontWeight = FontWeight.Bold)
            }
        }
        Spacer(Modifier.height(28.dp))
        Text("Расписание на сегодня", color = text, fontSize = 21.sp, fontWeight = FontWeight.Bold, modifier = Modifier.staggerIn(4))
        Spacer(Modifier.height(12.dp))
        PanelCard(panel, shape, Modifier.staggerIn(5)) { Text("Пока свободный день", color = muted, fontSize = 15.sp) }
    }
}

@Composable
private fun DayChip(day: String, sub: String, selected: Boolean, accent: Color, panel: Color, text: Color, muted: Color, onClick: () -> Unit) {
    val bg by animateColorAsState(if (selected) accent else panel, tween(300), label = "chipBg")
    val lift by animateFloatAsState(
        targetValue = if (selected) 1.06f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium),
        label = "chipLift"
    )
    Column(
        Modifier.graphicsLayer { scaleX = lift; scaleY = lift }.width(68.dp).bouncyClick(onClick).clip(CircleShape).background(bg).padding(vertical = 14.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(day, color = if (selected) Color.White else text, fontWeight = FontWeight.Bold)
        Text(sub, color = if (selected) Color.White.copy(alpha = .8f) else muted, fontSize = 11.sp)
    }
}

@Composable
fun ScheduleScreen(panel: Color, text: Color, muted: Color, accent: Color, shape: RoundedCornerShape) {
    val days = listOf("Пн", "Вт", "Ср", "Чт", "Пт", "Сб")
    var selected by remember { mutableIntStateOf(1) }
    var start by remember { mutableStateOf("09:20") }
    var count by remember { mutableIntStateOf(0) }
    val lessons = remember { mutableStateListOf<Lesson>() }
    var showAdd by remember { mutableStateOf(false) }
    var subject by remember { mutableStateOf("") }
    var time by remember { mutableStateOf("09:20") }
    ScreenColumn {
        BrandHeader("Расписание", "Изменения сохраняются в приложении", text, muted)
        Spacer(Modifier.height(22.dp))
        OutlinedButton(onClick = { showAdd = true }, modifier = Modifier.fillMaxWidth().staggerIn(1), shape = CircleShape, colors = ButtonDefaults.outlinedButtonColors(contentColor = accent)) { Text("＋  Добавить урок", fontWeight = FontWeight.Bold) }
        Spacer(Modifier.height(20.dp))
        Row(Modifier.fillMaxWidth().staggerIn(2).horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(9.dp)) {
            days.forEachIndexed { index, day ->
                val sub = if (index == selected) "${lessons.size} ур." else if (index == 1 || index == 5) "0 ур." else "6 ур."
                DayChip(day, sub, selected == index, accent, panel, text, muted) { selected = index }
            }
        }
        Spacer(Modifier.height(18.dp))
        PanelCard(panel, shape, Modifier.staggerIn(3).animateContentSize()) {
            Text(listOf("Понедельник", "Вторник", "Среда", "Четверг", "Пятница", "Суббота")[selected], color = text, fontSize = 23.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(18.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Начало первого урока", color = text, modifier = Modifier.weight(1f), fontWeight = FontWeight.SemiBold)
                Text(start, color = accent, fontWeight = FontWeight.Bold, modifier = Modifier.bouncyClick { start = if (start == "09:20") "08:00" else "09:20" }.clip(CircleShape).background(accent.copy(alpha = .13f)).padding(horizontal = 17.dp, vertical = 10.dp))
            }
            Spacer(Modifier.height(18.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Количество уроков", color = text, modifier = Modifier.weight(1f), fontWeight = FontWeight.SemiBold)
                RoundAction("−", panel, text) { if (count > 0) count-- }
                AnimatedContent(
                    targetState = count,
                    modifier = Modifier.padding(horizontal = 18.dp),
                    transitionSpec = {
                        val up = targetState > initialState
                        (slideInVertically(tween(260)) { if (up) it else -it } + fadeIn(tween(260))) togetherWith
                            (slideOutVertically(tween(260)) { if (up) -it else it } + fadeOut(tween(180)))
                    },
                    label = "count"
                ) { c -> Text("$c", color = text, fontWeight = FontWeight.Bold) }
                RoundAction("+", accent, Color.White) { count++; showAdd = true }
            }
        }
        Spacer(Modifier.height(18.dp))
        if (lessons.isEmpty()) PanelCard(panel, shape, Modifier.staggerIn(4)) {
            Text("На этот день уроков пока нет", color = text, fontWeight = FontWeight.Bold, fontSize = 17.sp)
            Text("Добавь первый урок, чтобы расписание появилось здесь.", color = muted, modifier = Modifier.padding(top = 8.dp))
        } else lessons.forEachIndexed { i, lesson ->
            PanelCard(panel, shape, Modifier.padding(bottom = 10.dp).staggerIn(0)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("${i + 1}", color = accent, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                    Column(Modifier.weight(1f).padding(start = 14.dp)) {
                        Text(lesson.subject, color = text, fontWeight = FontWeight.Bold, fontSize = 17.sp)
                        Text("${lesson.start}–${lesson.end}  ${lesson.room}", color = muted, fontSize = 13.sp)
                    }
                    Text("×", color = muted, modifier = Modifier.clickable { lessons.remove(lesson) }.padding(8.dp))
                }
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            OutlinedButton(onClick = { count = lessons.size; }, modifier = Modifier.weight(1f), shape = CircleShape) { Text("Копировать") }
            OutlinedButton(onClick = { lessons.clear(); count = 0 }, modifier = Modifier.weight(1f), shape = CircleShape, colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFFFF777F))) { Text("Очистить день") }
        }
    }
    if (showAdd) AlertDialog(onDismissRequest = { showAdd = false }, containerColor = panel, title = { Text("Новый урок", color = text) }, text = {
        Column {
            OutlinedTextField(value = subject, onValueChange = { subject = it }, label = { Text("Предмет") }, singleLine = true)
            Spacer(Modifier.height(8.dp))
            OutlinedTextField(value = time, onValueChange = { time = it }, label = { Text("Начало, например 09:20") }, singleLine = true)
        }
    }, confirmButton = { TextButton(onClick = { if (subject.isNotBlank()) { lessons.add(Lesson(subject.trim(), time, "10:05")); count = lessons.size; subject = ""; showAdd = false } }) { Text("Добавить", color = accent) } }, dismissButton = { TextButton(onClick = { showAdd = false }) { Text("Отмена", color = muted) } })
}

@Composable
fun RoundAction(label: String, color: Color, content: Color, onClick: () -> Unit) {
    Box(Modifier.bouncyClick(onClick).size(44.dp).clip(CircleShape).background(color), contentAlignment = Alignment.Center) { Text(label, color = content, fontSize = 23.sp, fontWeight = FontWeight.Bold) }
}

private fun styleColors(style: String, accent: Color): List<Color> = when (style) {
    "Minimal" -> listOf(Color.White, Color(0xFFE9EAF0))
    "Nature" -> listOf(Color(0xFF208B4C), Color(0xFF76B82A))
    "Neon" -> listOf(Color(0xFF9B28D7), Color(0xFFEC35B5))
    "Cyber" -> listOf(Color(0xFF00A88C), Color(0xFF2878F6))
    "Liquid" -> listOf(Color(0xFF1BA6C8), Color(0xFF8057F5))
    else -> listOf(accent, Color(0xFF2878F6))
}

@Composable
private fun StyleChip(style: String, selectedStyle: String, accent: Color, panel: Color, text: Color, modifier: Modifier, onStyle: (String) -> Unit) {
    val chipBg by animateColorAsState(if (selectedStyle == style) accent.copy(alpha = .24f) else panel, tween(300), label = "styleBg")
    Column(modifier.bouncyClick { onStyle(style) }.clip(RoundedCornerShape(22.dp)).background(chipBg).padding(14.dp)) {
        Box(Modifier.fillMaxWidth().height(54.dp).clip(RoundedCornerShape(14.dp)).background(Brush.horizontalGradient(styleColors(style, accent))))
        Text(style, color = text, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 10.dp))
        AnimatedVisibility(visible = selectedStyle == style) { Text("Выбрана", color = accent, fontSize = 11.sp) }
    }
}

@Composable
fun WidgetsScreen(panel: Color, text: Color, muted: Color, accent: Color, shape: RoundedCornerShape, selectedStyle: String, onStyle: (String) -> Unit) {
    val styles = listOf("Midnight", "Glass", "Neon", "Cyber", "Minimal", "Liquid", "Nature", "Custom")
    val target = styleColors(selectedStyle, accent)
    val c1 by animateColorAsState(target[0], tween(500), label = "previewA")
    val c2 by animateColorAsState(target[1], tween(500), label = "previewB")
    val onPreview = if (selectedStyle == "Minimal") Color(0xFF171B2C) else Color.White
    val motion = LocalMotion.current
    val shift by rememberInfiniteTransition(label = "previewShift").animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(5000, easing = LinearEasing), RepeatMode.Reverse),
        label = "shift"
    )
    ScreenColumn {
        BrandHeader("Виджеты", "Настрой внешний вид виджетов LUMORA", text, muted)
        Spacer(Modifier.height(22.dp))
        Text("Предпросмотр", color = text, fontWeight = FontWeight.Bold, fontSize = 18.sp, modifier = Modifier.staggerIn(1))
        Spacer(Modifier.height(12.dp))
        Column(
            Modifier.fillMaxWidth().staggerIn(2).clip(RoundedCornerShape(28.dp)).drawBehind {
                val w = size.width
                val s = if (motion) shift else 0.5f
                drawRect(Brush.linearGradient(listOf(c1, c2, c1), start = Offset(-w + s * w * 1.5f, 0f), end = Offset(s * w * 1.5f + w * 0.2f, size.height)))
            }.padding(22.dp)
        ) {
            Text("УРОК 3 · СЕЙЧАС", color = onPreview.copy(alpha = .8f), fontSize = 11.sp, fontWeight = FontWeight.Bold)
            Text("Математика", color = onPreview, fontSize = 23.sp, fontWeight = FontWeight.Bold)
            Text("12:34", color = onPreview, fontSize = 38.sp, fontWeight = FontWeight.Bold)
            Text("до конца урока", color = onPreview.copy(alpha = .8f), fontSize = 12.sp)
        }
        Spacer(Modifier.height(24.dp))
        Text("Стиль виджета", color = text, fontWeight = FontWeight.Bold, fontSize = 18.sp, modifier = Modifier.staggerIn(3))
        Text("Выбор стиля меняет предпросмотр.", color = muted, fontSize = 13.sp, modifier = Modifier.padding(top = 4.dp, bottom = 12.dp))
        styles.chunked(2).forEachIndexed { rowIndex, row ->
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.padding(bottom = 12.dp).staggerIn(4 + rowIndex)) {
                row.forEach { style ->
                    StyleChip(style, selectedStyle, accent, panel, text, Modifier.weight(1f), onStyle)
                }
                if (row.size == 1) Spacer(Modifier.weight(1f))
            }
        }
        Spacer(Modifier.height(12.dp))
        listOf("2×2 Компактный" to "Текущий предмет и отсчёт до звонка", "4×2 Средний" to "Предмет, прогресс и следующий урок", "4×4 Большой" to "Расписание дня и ближайшие события").forEach { (title, desc) ->
            PanelCard(panel, shape, Modifier.padding(bottom = 12.dp)) {
                Text(title, color = text, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                Text(desc, color = muted, modifier = Modifier.padding(top = 6.dp, bottom = 14.dp))
                Button(onClick = { }, shape = CircleShape, colors = ButtonDefaults.buttonColors(containerColor = accent)) { Text("Как добавить на рабочий стол") }
            }
        }
    }
}

@Composable
private fun AccentDot(color: Color, selected: Boolean, onClick: () -> Unit) {
    val s by animateFloatAsState(
        targetValue = if (selected) 1.2f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium),
        label = "dot"
    )
    Box(Modifier.graphicsLayer { scaleX = s; scaleY = s }.bouncyClick(onClick).size(38.dp).clip(CircleShape).background(color).padding(4.dp), contentAlignment = Alignment.Center) {
        AnimatedVisibility(visible = selected, enter = scaleIn(spring(dampingRatio = Spring.DampingRatioMediumBouncy)) + fadeIn(), exit = scaleOut() + fadeOut()) {
            Icon(Icons.Default.CheckCircle, contentDescription = "Выбран", tint = Color.White)
        }
    }
}

@Composable
fun ThemesScreen(
    panel: Color, text: Color, muted: Color, accent: Color, selectedAccent: Color, shape: RoundedCornerShape,
    lightMode: Boolean, onLight: (Boolean) -> Unit, onAccent: (Color) -> Unit,
    corner: Float, onCorner: (Float) -> Unit,
    animations: Boolean, onAnimations: (Boolean) -> Unit
) {
    val colors = listOf(Violet, Color(0xFF3984F7), Color(0xFF20A878), Color(0xFFEA70A9), Color(0xFF00AFC4), Color(0xFFFFA640))
    ScreenColumn {
        BrandHeader("Оформление", "Настрой LUMORA под себя", text, muted)
        Spacer(Modifier.height(20.dp))
        PanelCard(panel, shape, Modifier.staggerIn(1)) {
            Text("Тема приложения", color = text, fontSize = 18.sp, fontWeight = FontWeight.Bold)
            Row(Modifier.fillMaxWidth().padding(top = 14.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                listOf("Тёмная" to false, "Светлая" to true).forEach { (label, value) ->
                    val chipBg by animateColorAsState(if (lightMode == value) accent else panel.copy(alpha = .8f), tween(300), label = "themeChip")
                    Box(Modifier.weight(1f).bouncyClick { onLight(value) }.clip(CircleShape).background(chipBg).padding(vertical = 13.dp), contentAlignment = Alignment.Center) { Text(label, color = if (lightMode == value) Color.White else text, fontWeight = FontWeight.Bold) }
                }
            }
        }
        Spacer(Modifier.height(14.dp))
        PanelCard(panel, shape, Modifier.staggerIn(2)) {
            Text("Акцентный цвет", color = text, fontSize = 18.sp, fontWeight = FontWeight.Bold)
            Row(Modifier.fillMaxWidth().padding(top = 18.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                colors.forEach { color -> AccentDot(color, selectedAccent == color) { onAccent(color) } }
            }
            Text("Выбери цвет интерфейса", color = muted, fontSize = 12.sp, modifier = Modifier.padding(top = 12.dp))
        }
        Spacer(Modifier.height(14.dp))
        PanelCard(panel, shape, Modifier.staggerIn(3)) {
            Text("Форма карточек", color = text, fontSize = 18.sp, fontWeight = FontWeight.Bold)
            Text("Острее  ←   →  Круглее", color = muted, modifier = Modifier.padding(top = 10.dp))
            Slider(value = corner, onValueChange = onCorner, valueRange = 12f..38f, colors = SliderDefaults.colors(thumbColor = accent, activeTrackColor = accent))
            Text("${corner.toInt()} dp", color = accent, fontWeight = FontWeight.Bold)
        }
        Spacer(Modifier.height(14.dp))
        PanelCard(panel, shape, Modifier.staggerIn(4)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("Анимации", color = text, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    Text(if (animations) "Эффекты и плавные переходы включены" else "Эффекты выключены", color = muted, modifier = Modifier.padding(top = 8.dp))
                }
                Switch(checked = animations, onCheckedChange = onAnimations, colors = SwitchDefaults.colors(checkedTrackColor = accent))
            }
        }
    }
}

@Composable
fun MoreScreen(panel: Color, text: Color, muted: Color, accent: Color, shape: RoundedCornerShape, openThemes: () -> Unit) {
    ScreenColumn {
        BrandHeader("Ещё", "Всё необходимое в одном месте", text, muted)
        Spacer(Modifier.height(20.dp))
        listOf("Заметки" to "Быстрые записи и идеи", "Рюкзак" to "Что взять с собой завтра", "Календарь" to "Контрольные и важные события", "Импорт расписания" to "Фото, PDF и таблицы", "Уведомления" to "Звонки и напоминания", "Оформление" to "Темы, цвета и скругления", "О приложении" to "LUMORA · версия 0.1.0").forEachIndexed { index, (title, subtitle) ->
            PanelCard(panel, shape, Modifier.staggerIn(index + 1).bouncyClick { if (title == "Оформление") openThemes() }.padding(bottom = 10.dp)) {
                Text(title, color = text, fontWeight = FontWeight.Bold, fontSize = 17.sp)
                Text(subtitle, color = muted, fontSize = 13.sp, modifier = Modifier.padding(top = 4.dp))
            }
        }
    }
}
