package com.rene.costup.ui.measure

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import com.rene.costup.content.MeasureGuide
import com.rene.costup.pattern.Gender
import com.rene.costup.pattern.MeasurementKey
import com.rene.costup.pattern.MeasurementKey.*
import com.rene.costup.pattern.MeasurementReview
import com.rene.costup.pattern.MeasurementValidator
import com.rene.costup.pattern.MeasurementValidator.FieldResult
import com.rene.costup.pattern.Measurements
import com.rene.costup.ui.common.CostupTopBar
import com.rene.costup.ui.theme.Taller
import kotlin.math.abs

/** Recorridos de medición: cada prenda pide solo lo que usa. */
enum class MeasureRoute(val id: String, val label: String, val gender: Gender, val keys: List<MeasurementKey>) {
    TROUSERS("pantalon", "Pantalón", Gender.MEN, listOf(WAIST, HIP, WAIST_TO_HIP, THIGH, KNEE, OUTSIDE_LEG, INSIDE_LEG, BODY_RISE, HEM)),
    VEST("chaleco", "Chaleco", Gender.MEN, listOf(CHEST, WAIST, BACK_LENGTH, SHOULDERS, NECK)),
    SHIRT("camisa", "Camisa", Gender.MEN, listOf(NECK, SHOULDERS, CHEST, WAIST, HIP, SLEEVE, ARM, SHIRT_LENGTH)),
    DRESS("vestido", "Vestido y blusa", Gender.WOMEN, listOf(CHEST, WAIST, HIP, WAIST_TO_HIP, SHOULDERS, BACK_LENGTH, FRONT_LENGTH, BUST_HEIGHT, BUST_SPAN, NECK, ARM, SKIRT_LENGTH)),
    SKIRT("falda", "Falda", Gender.WOMEN, listOf(WAIST, HIP, WAIST_TO_HIP, SKIRT_LENGTH)),
    TROUSERS_W("pantalon_mujer", "Pantalón", Gender.WOMEN, listOf(WAIST, HIP, WAIST_TO_HIP, THIGH, KNEE, OUTSIDE_LEG, INSIDE_LEG, BODY_RISE, HEM));

    companion object { fun byId(id: String?) = entries.firstOrNull { it.id == id } }
}

fun oneDecimal(v: Double): String {
    val r = Math.round(v * 10) / 10.0
    return if (r % 1.0 == 0.0) r.toInt().toString() else r.toString()
}

private fun number(s: String): Double? = s.trim().replace(',', '.').toDoubleOrNull()?.takeIf { it > 0 }

/**
 * Guía paso a paso: preparación → una medida por pantalla → resumen.
 * No guarda nada por su cuenta: avisa cada cambio con [onValue] y termina con [onFinish].
 */
@Composable
fun MeasureGuideScreen(
    route: MeasureRoute,
    guides: Map<String, MeasureGuide>,
    texts: Map<MeasurementKey, String>,
    /** Nombre de la persona; null cuando el perfil ya existe y no hay que pedirlo. */
    name: String?,
    onName: (String) -> Unit,
    onValue: (MeasurementKey, String) -> Unit,
    onClose: () -> Unit,
    onFinish: () -> Unit,
) {
    var step by rememberSaveable { mutableIntStateOf(0) }
    val last = route.keys.size + 1
    val scroll = rememberScrollState()
    val focus = LocalFocusManager.current
    // Al cambiar de medida se cierra el teclado para que se vea la figura.
    LaunchedEffect(step) { focus.clearFocus(); scroll.scrollTo(0) }
    val key = route.keys.getOrNull(step - 1)
    BackHandler { if (step > 0) step-- else onClose() }

    Column(Modifier.fillMaxSize().imePadding()) {
        CostupTopBar("Medidas para ${route.label.lowercase()}", onBack = onClose)
        LinearProgressIndicator(
            progress = { step / last.toFloat() },
            modifier = Modifier.fillMaxWidth().height(6.dp).semantics { contentDescription = "Paso ${step + 1} de ${last + 1}" },
            color = Taller.Tape, trackColor = MaterialTheme.colorScheme.surfaceContainer,
            gapSize = 0.dp, drawStopIndicator = {},
        )
        Column(Modifier.weight(1f).verticalScroll(scroll)) {
            if (step == last) {
                Summary(route, texts) { step = route.keys.indexOf(it) + 1 }
            } else {
                guides[key?.id ?: "preparacion"]?.let { g ->
                    MeasureFigure(g.id, "${g.title}: dónde va la cinta. ${g.view}", g.view, Modifier.fillMaxWidth().height(260.dp), woman = route.gender == Gender.WOMEN)
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        GuideText(g, big = true)
                        if (step == 0 && name != null) OutlinedTextField(
                            name, onName, Modifier.fillMaxWidth(),
                            label = { Text("¿De quién son las medidas?") }, singleLine = true,
                            keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words, imeAction = ImeAction.Done),
                        )
                    }
                }
            }
        }
        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
        // Los campos quedan fijos aquí abajo: siempre a la vista, también con el teclado abierto.
        if (key != null) Column(Modifier.padding(start = 16.dp, end = 16.dp, top = 10.dp)) {
            androidx.compose.runtime.key(key) { Takes(key, texts[key].orEmpty(), onNext = { step++ }) { onValue(key, it) } }
        }
        Row(Modifier.fillMaxWidth().padding(16.dp, 8.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            if (step > 0) OutlinedButton(onClick = { step-- }, Modifier.weight(1f).heightIn(min = 52.dp)) { Text("Anterior") }
            Button(
                onClick = { if (step == last) onFinish() else step++ },
                Modifier.weight(2f).heightIn(min = 52.dp),
                colors = ButtonDefaults.buttonColors(MaterialTheme.colorScheme.onSurface, MaterialTheme.colorScheme.surface),
            ) {
                Text(when (step) { 0 -> "Empezar a medir"; last -> "Guardar medidas"; last - 1 -> "Ver resumen"; else -> "Siguiente" })
            }
        }
    }
}

/** Explicación de una medida: para qué sirve, pasos y nota. */
@Composable
fun GuideText(g: MeasureGuide, big: Boolean = false) {
    val accent = MaterialTheme.colorScheme.primary
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        if (big) Text(g.title, style = MaterialTheme.typography.displaySmall)
        Text(g.why, color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodyLarge)
        g.steps.forEachIndexed { i, s ->
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("${i + 1}.", color = accent, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Bold)
                Text(s, style = MaterialTheme.typography.bodyLarge)
            }
        }
        Text(
            buildAnnotatedString {
                withStyle(SpanStyle(color = accent, fontWeight = FontWeight.Bold)) { append(g.tipTitle + ": ") }
                append(g.tip)
            },
            Modifier.fillMaxWidth().clip(MaterialTheme.shapes.small).background(MaterialTheme.colorScheme.surfaceContainer).padding(12.dp),
            style = MaterialTheme.typography.bodyMedium,
        )
    }
}

/** Dos tomas de la misma medida; se guarda el promedio. El bajo se toma extendido y se multiplica por 2. */
@Composable
private fun Takes(key: MeasurementKey, current: String, onNext: () -> Unit, onValue: (String) -> Unit) {
    val factor = if (key == HEM) 2 else 1
    var a by rememberSaveable(key) { mutableStateOf(number(current)?.let { oneDecimal(it / factor) } ?: current) }
    var b by rememberSaveable(key) { mutableStateOf("") }

    fun push() {
        val t = listOfNotNull(number(a), number(b))
        onValue(if (t.isEmpty()) a.trim() else oneDecimal(t.average() * factor))
    }
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            TapeField(if (factor == 2) "Ancho extendido" else "Primera toma", a, KeyboardActions.Default, Modifier.weight(1f)) { a = it; push() }
            TapeField("Segunda toma", b, KeyboardActions(onNext = { onNext() }), Modifier.weight(1f)) { b = it; push() }
        }
        val na = number(a); val nb = number(b)
        val values = listOfNotNull(na, nb)
        val out = values.firstOrNull { it * factor < key.min || it * factor > key.max }
        val contour = if (factor == 2 && values.isNotEmpty()) " Contorno: ${oneDecimal(values.average() * 2)} cm." else ""
        val (text, bad) = when {
            out != null -> "${oneDecimal(out)} cm se sale de lo usual (${oneDecimal(key.min / factor)} a ${oneDecimal(key.max / factor)}). Revisa que sean centímetros." to true
            na != null && nb != null && abs(na - nb) > 1.0 -> "Tus tomas difieren ${oneDecimal(abs(na - nb))} cm. Mide otra vez y cambia la que esté mal." to true
            na != null && nb != null -> "Coinciden. Se guarda ${oneDecimal(values.average())} cm.$contour" to false
            values.isNotEmpty() -> "Mide una segunda vez para confirmar.$contour" to false
            else -> "Anota el número tal cual, sin sumar holgura." to false
        }
        Text(text, color = if (bad) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface, fontWeight = if (bad) FontWeight.Bold else null, style = MaterialTheme.typography.bodyMedium)
    }
}

/** Campo con aspecto de cinta métrica. */
@Composable
private fun TapeField(label: String, value: String, actions: KeyboardActions, modifier: Modifier, onChange: (String) -> Unit) {
    Column(modifier, verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(label, style = MaterialTheme.typography.bodySmall)
        Row(
            Modifier.fillMaxWidth().height(62.dp).clip(RoundedCornerShape(8.dp)).background(Taller.Tape)
                .drawBehind {
                    val gap = 9.dp.toPx()
                    var x = gap / 2; var i = 0
                    while (x < size.width) {
                        drawLine(Taller.Ink, Offset(x, 0f), Offset(x, (if (i % 5 == 0) 12 else 7).dp.toPx()), 1.5.dp.toPx())
                        x += gap; i++
                    }
                }.padding(horizontal = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            BasicTextField(
                value, { v -> if (v.length <= 6) onChange(v) },
                Modifier.weight(1f).padding(top = 10.dp).semantics { contentDescription = "$label en centímetros" },
                textStyle = MaterialTheme.typography.headlineLarge.copy(color = Taller.Ink),
                singleLine = true, cursorBrush = SolidColor(Taller.Ink),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal, imeAction = ImeAction.Next),
                keyboardActions = actions,
            )
            Text("cm", Modifier.padding(top = 10.dp), color = Taller.Ink, style = MaterialTheme.typography.bodyMedium)
        }
    }
}

@Composable
private fun Summary(route: MeasureRoute, texts: Map<MeasurementKey, String>, onEdit: (MeasurementKey) -> Unit) {
    val values: Measurements = route.keys.mapNotNull { k ->
        (MeasurementValidator.checkField(k, texts[k].orEmpty()) as? FieldResult.Ok)?.let { k to it.value }
    }.toMap()
    Column(Modifier.padding(16.dp)) {
        Text("Resumen", style = MaterialTheme.typography.displaySmall)
        Text("Toca una medida para corregirla.", color = MaterialTheme.colorScheme.onSurfaceVariant)
        for (k in route.keys) {
            Row(
                Modifier.fillMaxWidth().clickable { onEdit(k) }.heightIn(min = 54.dp),
                horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(k.label, Modifier.weight(1f), style = MaterialTheme.typography.bodyLarge)
                val v = values[k]
                val typed = texts[k].orEmpty().isNotBlank()
                Text(
                    if (v != null) "${oneDecimal(v)} cm" else if (typed) "Revisar" else "Falta medir",
                    style = MaterialTheme.typography.titleLarge,
                    color = if (v != null) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.error,
                )
            }
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
        }
        Column(Modifier.padding(top = 16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            MeasurementReview.review(values).forEach { r ->
                Text(
                    buildAnnotatedString {
                        withStyle(SpanStyle(color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)) { append(if (r.ok) "Correcto: " else "Revisa: ") }
                        append(r.text)
                    },
                    Modifier.fillMaxWidth().clip(MaterialTheme.shapes.small).background(MaterialTheme.colorScheme.surfaceContainer).padding(12.dp),
                )
            }
        }
    }
}
