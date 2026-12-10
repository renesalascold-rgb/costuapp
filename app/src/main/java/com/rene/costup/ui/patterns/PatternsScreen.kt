package com.rene.costup.ui.patterns

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.rene.costup.AppContainer
import com.rene.costup.data.ProfileEntity
import com.rene.costup.pattern.MissingMeasurementException
import com.rene.costup.pattern.PatternBlock
import com.rene.costup.pattern.PatternRegistry
import com.rene.costup.pattern.Pt
import com.rene.costup.pattern.RenderPiece
import com.rene.costup.pattern.RenderPrep
import com.rene.costup.ui.common.CostupTopBar
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

const val DEFAULT_SEAM_ALLOWANCE_CM = 1.5

/** Resultado de trazar un molde para un perfil. */
sealed interface DraftState {
    data object NoProfile : DraftState
    data class Missing(val labels: List<String>) : DraftState
    data class Ready(val pieces: List<RenderPiece>, val warnings: List<String>) : DraftState
}

fun draftFor(block: PatternBlock, profile: ProfileEntity?, seamAllowance: Double): DraftState {
    if (profile == null) return DraftState.NoProfile
    return try {
        val r = block.draft(profile.measurements())
        DraftState.Ready(r.pieces.map { RenderPrep.prepare(it, seamAllowance) }, r.warnings)
    } catch (e: MissingMeasurementException) {
        DraftState.Missing(e.missing.map { it.label })
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun <T> Picker(label: String, options: List<T>, selected: T?, text: (T) -> String, onSelect: (T) -> Unit) {
    var open by remember { mutableStateOf(false) }
    ExposedDropdownMenuBox(expanded = open, onExpandedChange = { open = it }) {
        OutlinedTextField(
            value = selected?.let(text) ?: "Elige…",
            onValueChange = {},
            readOnly = true,
            label = { Text(label) },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = open) },
            modifier = Modifier.menuAnchor(MenuAnchorType.PrimaryNotEditable).fillMaxWidth(),
        )
        ExposedDropdownMenu(expanded = open, onDismissRequest = { open = false }) {
            options.forEach { o ->
                DropdownMenuItem(text = { Text(text(o)) }, onClick = { onSelect(o); open = false })
            }
        }
    }
}

@Composable
fun PatternsScreen(app: AppContainer) {
    val profiles by app.db.profiles().all().collectAsState(initial = emptyList())
    var blockId by remember { mutableStateOf(PatternRegistry.all.first().id) }
    var profileId by remember { mutableStateOf<Long?>(null) }
    var saText by remember { mutableStateOf(DEFAULT_SEAM_ALLOWANCE_CM.toString()) }
    var message by remember { mutableStateOf<String?>(null) }
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    val block = PatternRegistry.byId(blockId) ?: PatternRegistry.all.first()
    val profile = profiles.firstOrNull { it.id == profileId } ?: profiles.firstOrNull()
    val sa = saText.replace(',', '.').toDoubleOrNull()
    val saError = sa == null || sa < 0.0 || sa > 5.0
    val state = remember(block, profile, sa) { draftFor(block, profile, if (saError) DEFAULT_SEAM_ALLOWANCE_CM else sa!!) }

    val exporter = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/pdf")) { uri ->
        val ready = state as? DraftState.Ready
        if (uri != null && ready != null && profile != null) {
            scope.launch {
                message = try {
                    withContext(Dispatchers.IO) {
                        PdfExporter.export(
                            context, uri, ready.pieces,
                            title = "${block.name} – ${profile.name}",
                            subtitle = "Margen de costura: ${saText} cm · Método: ${block.method}",
                        )
                    }
                    "PDF guardado. Imprime al 100 % y revisa el cuadro de 10 × 10 cm."
                } catch (e: Exception) {
                    "No se pudo guardar el PDF: ${e.message}"
                }
            }
        }
    }

    Column(Modifier.fillMaxSize()) {
        CostupTopBar("Moldes")
        Column(
            Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Picker("Molde", PatternRegistry.all, block, { it.name }) { blockId = it.id }
            Picker("Perfil de medidas", profiles, profile, { it.name }) { profileId = it.id }
            OutlinedTextField(
                value = saText,
                onValueChange = { saText = it },
                label = { Text("Margen de costura (cm)") },
                isError = saError,
                supportingText = { Text(if (saError) "Escribe un valor entre 0 y 5 cm" else "Por defecto 1.5 cm") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
            )
            Text("Método: ${block.method}", style = MaterialTheme.typography.bodySmall)

            when (state) {
                DraftState.NoProfile -> Text("Primero crea un perfil en la sección Medidas.")
                is DraftState.Missing -> Text(
                    "A este perfil le faltan medidas para este molde: " + state.labels.joinToString(", "),
                    color = MaterialTheme.colorScheme.error,
                )
                is DraftState.Ready -> {
                    PatternPreview(state.pieces, Modifier.fillMaxWidth().height(460.dp))
                    Text(
                        "Pellizca para hacer zoom y arrastra para moverte. Línea continua = corte; punteada = costura.",
                        style = MaterialTheme.typography.bodySmall,
                    )
                    state.warnings.forEach {
                        Text("⚠ $it", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.secondary)
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = { exporter.launch("${block.id}_${profile?.name ?: "perfil"}.pdf".replace(' ', '_')) },
                            enabled = !saError,
                        ) { Text("Exportar PDF 1:1") }
                    }
                    message?.let { Text(it) }
                }
            }
        }
    }
}

/** Vista previa con zoom (pellizcar) y desplazamiento (arrastrar). */
@Composable
fun PatternPreview(pieces: List<RenderPiece>, modifier: Modifier = Modifier) {
    val arranged = remember(pieces) { RenderPrep.arrange(pieces, gapCm = 4.0) }
    val bounds = remember(arranged) { RenderPrep.boundsOf(arranged) }
    var zoom by remember(pieces) { mutableFloatStateOf(1f) }
    var pan by remember(pieces) { mutableStateOf(Offset.Zero) }
    val measurer = rememberTextMeasurer()
    val cutColor = Color(0xFF3E2723)
    val sewColor = Color(0xFFC0392B)
    val labelStyle = TextStyle(fontSize = 13.sp, fontWeight = FontWeight.Bold, color = cutColor)
    val smallStyle = TextStyle(fontSize = 11.sp, color = cutColor)

    Box(
        modifier
            .border(1.dp, MaterialTheme.colorScheme.outline)
            .background(Color(0xFFFFFDF8))
            .pointerInput(pieces) {
                detectTransformGestures { _, panChange, zoomChange, _ ->
                    zoom = (zoom * zoomChange).coerceIn(0.5f, 12f)
                    pan += panChange
                }
            },
    ) {
        Canvas(Modifier.fillMaxSize()) {
            val margin = 16f
            val fit = minOf(
                (size.width - 2 * margin) / bounds.width.toFloat(),
                (size.height - 2 * margin) / bounds.height.toFloat(),
            )
            val k = fit * zoom
            fun o(p: Pt) = Offset(
                margin + ((p.x - bounds.minX).toFloat()) * k + pan.x,
                margin + ((p.y - bounds.minY).toFloat()) * k + pan.y,
            )
            fun path(points: List<Pt>, close: Boolean): Path = Path().apply {
                if (points.isEmpty()) return@apply
                val a = o(points[0]); moveTo(a.x, a.y)
                for (i in 1 until points.size) { val b = o(points[i]); lineTo(b.x, b.y) }
                if (close) close()
            }
            val dash = PathEffect.dashPathEffect(floatArrayOf(10f, 7f))
            for (p in arranged) {
                drawPath(path(p.cutLine, true), Color(0xFFF3E9DC))
                drawPath(path(p.cutLine, true), cutColor, style = Stroke(2.5f))
                drawPath(path(p.sewLine, true), sewColor, style = Stroke(1.8f, pathEffect = dash))
                p.darts.forEach { drawPath(path(it, false), cutColor, style = Stroke(1.8f)) }
                p.notches.forEach { (a, b) -> drawLine(cutColor, o(a), o(b), strokeWidth = 2.5f) }
                val g1 = o(p.grain.first); val g2 = o(p.grain.second)
                drawLine(cutColor, g1, g2, strokeWidth = 2f)
                drawCircle(cutColor, 4f, g1); drawCircle(cutColor, 4f, g2)
                val l = o(p.labelAt)
                // Se mide sin límite de ancho para que el texto pueda quedar fuera del lienzo al hacer zoom.
                drawText(measurer.measure(p.name.uppercase(), labelStyle), topLeft = l)
                drawText(measurer.measure(p.cutInstruction, smallStyle), topLeft = Offset(l.x, l.y + 20.dp.toPx()))
            }
        }
        OutlinedButton(
            onClick = { zoom = 1f; pan = Offset.Zero },
            modifier = Modifier.padding(4.dp),
        ) { Text("Ajustar") }
    }
}
