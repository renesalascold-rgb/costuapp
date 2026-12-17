package com.rene.costup.ui.common

import android.app.Activity
import android.content.ContextWrapper
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.selection.selectable
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import com.rene.costup.ui.theme.Taller

/** Barra de las pantallas que se abren encima de otra. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CostupTopBar(title: String, onBack: (() -> Unit)? = null, actions: @Composable RowScope.() -> Unit = {}) {
    TopAppBar(
        title = { Text(title, maxLines = 1, overflow = TextOverflow.Ellipsis) },
        navigationIcon = { if (onBack != null) BackButton(onBack) },
        actions = actions,
        colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface),
    )
}

@Composable
fun BackButton(onBack: () -> Unit) {
    IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Regresar") }
}

/** Título grande de las cuatro secciones. */
@Composable
fun BigTitle(text: String, modifier: Modifier = Modifier) {
    Text(
        text, modifier.statusBarsPadding().padding(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 4.dp).semantics { heading() },
        style = MaterialTheme.typography.headlineLarge,
    )
}

/** La acción principal de una pantalla. */
@Composable
fun BigButton(text: String, onClick: () -> Unit, modifier: Modifier = Modifier, enabled: Boolean = true) {
    Button(onClick, modifier.heightIn(min = 54.dp), enabled = enabled, shape = MaterialTheme.shapes.medium) { Text(text) }
}

/** La acción que acompaña a la principal. */
@Composable
fun QuietButton(text: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    OutlinedButton(
        onClick, modifier.heightIn(min = 54.dp), shape = MaterialTheme.shapes.medium,
        colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.onSurface),
    ) { Text(text) }
}

/** Franja fija de abajo con la acción de la pantalla. */
@Composable
fun ActionBar(modifier: Modifier = Modifier, above: @Composable () -> Unit = {}, content: @Composable RowScope.() -> Unit) {
    Column(modifier.fillMaxWidth().background(MaterialTheme.colorScheme.surface)) {
        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
        Column(Modifier.navigationBarsPadding()) {
            above()
            Row(Modifier.fillMaxWidth().padding(16.dp, 10.dp), horizontalArrangement = Arrangement.spacedBy(10.dp), content = content)
        }
    }
}

/** Opción de una fila de filtros. */
@Composable
fun Choice(text: String, selected: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val c = MaterialTheme.colorScheme
    Box(
        modifier.heightIn(min = 44.dp).clip(MaterialTheme.shapes.small)
            .background(if (selected) c.onSurface else c.surfaceContainer)
            .selectable(selected, role = Role.RadioButton, onClick = onClick).padding(horizontal = 14.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center,
    ) { Text(text, style = MaterialTheme.typography.labelLarge, color = if (selected) c.surface else c.onSurface, maxLines = 1) }
}

/** Palabra que se elige y queda subrayada con puntadas: Mujer / Hombre, Comprar / Cortar / Coser. */
@Composable
fun StitchedTab(text: String, selected: Boolean, style: TextStyle, modifier: Modifier = Modifier, onClick: () -> Unit) {
    val c = MaterialTheme.colorScheme
    val thread = c.primary
    Box(
        modifier.heightIn(min = 48.dp).selectable(selected, role = Role.Tab, onClick = onClick)
            .drawBehind { if (selected) stitchLine(thread, size.height - 2.dp.toPx(), 3.dp) },
        contentAlignment = Alignment.Center,
    ) { Text(text, style = style, color = if (selected) c.onSurface else c.onSurfaceVariant, maxLines = 1) }
}

/** Línea de puntadas de lado a lado, a la altura [y]. */
fun DrawScope.stitchLine(color: Color, y: Float, width: Dp, stitch: Dp = 9.dp, gap: Dp = 5.dp) {
    val s = stitch.toPx(); val g = gap.toPx()
    // Las puntadas se ajustan para terminar justo en la orilla.
    val n = maxOf(1, Math.round((size.width + g) / (s + g)))
    val k = size.width / (n * s + (n - 1) * g)
    for (i in 0 until n) {
        val x = i * (s + g) * k
        drawLine(color, Offset(x, y), Offset(x + s * k, y), width.toPx())
    }
}

/** Pespunte alrededor, como el de un parche. */
fun Modifier.topstitch(color: Color, inset: Dp = 5.dp): Modifier = drawBehind {
    val i = inset.toPx()
    drawRect(
        color, Offset(i, i), Size(size.width - 2 * i, size.height - 2 * i),
        style = Stroke(1.3.dp.toPx(), pathEffect = PathEffect.dashPathEffect(floatArrayOf(5.dp.toPx(), 3.5.dp.toPx()))),
    )
}

/** Marcas de cinta métrica en la orilla de arriba. */
fun Modifier.tapeTicks(color: Color = Taller.Ink): Modifier = drawBehind {
    val gap = 9.dp.toPx()
    var x = gap / 2; var i = 0
    while (x < size.width) {
        drawLine(color, Offset(x, 0f), Offset(x, (if (i % 5 == 0) 13 else 8).dp.toPx()), 1.5.dp.toPx())
        x += gap; i++
    }
}

/** Avance en puntadas: una por paso; las hechas llevan hilo. */
@Composable
fun StitchProgress(done: Int, total: Int, modifier: Modifier = Modifier, height: Dp = 4.dp) {
    val on = MaterialTheme.colorScheme.primary
    val off = MaterialTheme.colorScheme.outlineVariant
    if (total <= 0) return
    Canvas(
        modifier.fillMaxWidth().height(height).semantics {
            contentDescription = "$done de $total"
            progressBarRangeInfo = ProgressBarRangeInfo(done.toFloat(), 0f..total.toFloat(), maxOf(0, total - 1))
        },
    ) {
        val gap = 5.dp.toPx(); val h = size.height
        val w = (size.width - gap * (total - 1)) / total
        for (i in 0 until total) {
            val x = i * (w + gap)
            drawLine(if (i < done) on else off, Offset(x + h / 2, h / 2), Offset(x + w - h / 2, h / 2), h, StrokeCap.Round)
        }
    }
}

/** Tiempo en palabras cortas: 45 min, 2 h, 4 h 30 min. */
fun duration(min: Int): String = when {
    min < 60 -> "$min min"
    min % 60 == 0 -> "${min / 60} h"
    else -> "${min / 60} h ${min % 60} min"
}

/** «a, b y c». */
fun listed(items: List<String>, last: String = "y"): String = when (items.size) {
    0 -> ""
    1 -> items[0]
    else -> items.dropLast(1).joinToString(", ") + " $last " + items.last()
}

/** Iconos de la barra de estado oscuros o claros mientras esta pantalla está abierta. */
@Composable
fun StatusBarIcons(dark: Boolean) {
    val view = LocalView.current
    val normal = !isSystemInDarkTheme()
    DisposableEffect(dark, normal) {
        var c = view.context
        while (c is ContextWrapper && c !is Activity) c = c.baseContext
        val bars = (c as? Activity)?.window?.let { WindowCompat.getInsetsController(it, view) }
        bars?.isAppearanceLightStatusBars = dark
        onDispose { bars?.isAppearanceLightStatusBars = normal }
    }
}
