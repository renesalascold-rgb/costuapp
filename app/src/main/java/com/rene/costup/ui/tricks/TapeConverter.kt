package com.rene.costup.ui.tricks

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import com.rene.costup.pattern.CM_PER_INCH
import com.rene.costup.pattern.inchFraction
import com.rene.costup.ui.theme.Taller
import kotlin.math.ceil
import kotlin.math.floor

private const val MAX_CM = 300.0

/** Centímetros y pulgadas sobre la misma cinta: se arrastra, o se escribe el número. */
@Composable
fun ConverterTab() {
    var cm by rememberSaveable { mutableDoubleStateOf(CM_PER_INCH) }
    var cmText by rememberSaveable { mutableStateOf("2.54") }
    var inText by rememberSaveable { mutableStateOf("1") }
    fun set(v: Double) { cm = v; cmText = trim(v); inText = trim(v / CM_PER_INCH) }

    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(bottom = 24.dp)) {
        Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 14.dp), horizontalArrangement = Arrangement.SpaceBetween) {
            Text("${trim(cm)} cm", style = MaterialTheme.typography.displaySmall)
            Text("${inchFraction(cm / CM_PER_INCH)} in", style = MaterialTheme.typography.displaySmall)
        }
        Tape(cm) { set(Math.round(it * 20) / 20.0) } // se mueve de medio en medio milímetro
        Text(
            "Arriba, centímetros; abajo, pulgadas en octavos. Arrastra la cinta o escribe el número.",
            Modifier.padding(16.dp, 10.dp), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Row(Modifier.padding(horizontal = 16.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            val keys = KeyboardOptions(keyboardType = KeyboardType.Decimal)
            OutlinedTextField(
                cmText, { cmText = it; parse(it)?.takeIf { v -> v in 0.0..MAX_CM }?.let { v -> cm = v; inText = trim(v / CM_PER_INCH) } },
                Modifier.weight(1f), label = { Text("Centímetros") }, singleLine = true, keyboardOptions = keys,
            )
            OutlinedTextField(
                inText, { inText = it; parse(it)?.takeIf { v -> v in 0.0..MAX_CM / CM_PER_INCH }?.let { v -> cm = v * CM_PER_INCH; cmText = trim(v * CM_PER_INCH) } },
                Modifier.weight(1f), label = { Text("Pulgadas") }, singleLine = true, keyboardOptions = keys,
            )
        }
        Text("Las que más salen en los moldes", Modifier.padding(start = 16.dp, top = 26.dp, bottom = 4.dp), style = MaterialTheme.typography.titleLarge)
        listOf(0.25 to "Pespunte", 0.375 to "Margen de ropa comercial", 0.5 to "Margen angosto", 0.625 to "Margen de los moldes gringos", 1.0 to "Dobladillo").forEach { (v, use) ->
            Row(
                Modifier.fillMaxWidth().clickable(role = Role.Button) { set(v * CM_PER_INCH) }.heightIn(min = 54.dp).padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(14.dp), verticalAlignment = Alignment.CenterVertically,
            ) {
                Text("${inchFraction(v)} in", Modifier.weight(.6f), style = MaterialTheme.typography.titleMedium)
                Text("${trim(v * CM_PER_INCH)} cm", Modifier.weight(.8f), style = MaterialTheme.typography.titleMedium)
                Text(use, Modifier.weight(1.6f), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            HorizontalDivider(Modifier.padding(horizontal = 16.dp), color = MaterialTheme.colorScheme.outlineVariant)
        }
    }
}

@Composable
private fun Tape(cm: Double, onChange: (Double) -> Unit) {
    val measurer = rememberTextMeasurer()
    val style = MaterialTheme.typography.titleMedium.copy(color = Taller.Ink)
    val k = with(LocalDensity.current) { 34.dp.toPx() }
    val now by rememberUpdatedState(cm)
    val change by rememberUpdatedState(onChange)
    // El arrastre se acumula aparte: si no, el redondeo se comería los movimientos chicos.
    var exact by rememberSaveable { mutableDoubleStateOf(cm) }
    Canvas(
        Modifier.fillMaxWidth().height(120.dp).background(Taller.Tape)
            .draggable(
                rememberDraggableState { d -> exact = (exact - d / k).coerceIn(0.0, MAX_CM); change(exact) },
                Orientation.Horizontal, onDragStarted = { exact = now },
            )
            .clearAndSetSemantics { },
    ) {
        val c = size.width / 2
        val from = floor(cm - c / k).toInt().coerceAtLeast(0)
        val to = ceil(cm + c / k).toInt()
        val w = 1.5.dp.toPx()
        for (i in from * 2..to * 2) {
            val x = c + ((i / 2.0 - cm) * k).toFloat()
            val whole = i % 2 == 0
            drawLine(Taller.Ink, Offset(x, 0f), Offset(x, (if (whole) 20 else 12).dp.toPx()), w)
            if (whole) measurer.measure("${i / 2}", style).let { drawText(it, topLeft = Offset(x - it.size.width / 2f, 22.dp.toPx())) }
        }
        val ki = k * CM_PER_INCH.toFloat()
        val fromIn = floor((cm - c / k) / CM_PER_INCH).toInt().coerceAtLeast(0)
        val toIn = ceil((cm + c / k) / CM_PER_INCH).toInt()
        for (i in fromIn * 8..toIn * 8) {
            val x = c + ((i / 8.0 - cm / CM_PER_INCH) * ki).toFloat()
            val h = when { i % 8 == 0 -> 20; i % 4 == 0 -> 15; i % 2 == 0 -> 11; else -> 8 }
            drawLine(Taller.Ink, Offset(x, size.height), Offset(x, size.height - h.dp.toPx()), w)
            if (i % 8 == 0) measurer.measure("${i / 8}", style).let { drawText(it, topLeft = Offset(x - it.size.width / 2f, size.height - 22.dp.toPx() - it.size.height)) }
        }
        // La marca roja deja libres las dos franjas de números.
        val free = 46.dp.toPx()
        for ((a, b) in listOf(0f to 20.dp.toPx(), free to size.height - free, size.height - 20.dp.toPx() to size.height)) {
            drawLine(Taller.Red, Offset(c, a), Offset(c, b), 3.dp.toPx())
        }
    }
}

internal fun parse(s: String): Double? = s.trim().replace(',', '.').toDoubleOrNull()

/** Hasta dos decimales, sin ceros de sobra. */
internal fun trim(v: Double): String = String.format(java.util.Locale.US, "%.2f", v).trimEnd('0').trimEnd('.')
