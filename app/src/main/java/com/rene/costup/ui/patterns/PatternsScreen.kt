package com.rene.costup.ui.patterns

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.aspectRatio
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
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import com.rene.costup.AppContainer
import com.rene.costup.data.ProfileEntity
import com.rene.costup.pattern.MissingMeasurementException
import com.rene.costup.pattern.PatternBlock
import com.rene.costup.pattern.PatternRegistry
import com.rene.costup.pattern.Pt
import com.rene.costup.pattern.RenderPiece
import com.rene.costup.pattern.RenderPrep
import com.rene.costup.ui.common.CostupTopBar
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.calculateCentroid
import androidx.compose.foundation.gestures.calculatePan
import androidx.compose.foundation.gestures.calculateZoom
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.key
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.input.pointer.PointerInputScope
import androidx.compose.ui.input.pointer.positionChanged
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import com.rene.costup.pattern.GarmentType
import com.rene.costup.pattern.Gender
import com.rene.costup.ui.common.GarmentArt
import com.rene.costup.ui.measure.MeasureRoute
import com.rene.costup.ui.theme.Taller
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

/** Pantalla de moldes: elegir prenda, elegir medidas, revisar y exportar. */
@Composable
fun PatternsScreen(app: AppContainer, onMeasure: (Long, String) -> Unit) {
    val profiles by app.db.profiles().all().collectAsState(initial = null)
    var blockId by rememberSaveable { mutableStateOf(PatternRegistry.all.first().id) }
    var profileId by rememberSaveable { mutableStateOf<Long?>(null) }
    var saText by rememberSaveable { mutableStateOf(DEFAULT_SEAM_ALLOWANCE_CM.toString()) }
    var paper by rememberSaveable { mutableStateOf(PaperMode.LETTER) }
    var message by remember { mutableStateOf<String?>(null) }
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    val block = PatternRegistry.byId(blockId) ?: PatternRegistry.all.first()
    val list = profiles ?: return
    val profile = list.firstOrNull { it.id == profileId } ?: list.firstOrNull()
    val sa = saText.replace(',', '.').toDoubleOrNull()
    val saError = sa == null || sa < 0.0 || sa > 5.0
    val state = remember(block, profile, sa) { draftFor(block, profile, if (saError) DEFAULT_SEAM_ALLOWANCE_CM else sa!!) }
    LaunchedEffect(block, profile) { message = null }

    val exporter = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/pdf")) { uri ->
        val ready = state as? DraftState.Ready
        if (uri != null && ready != null && profile != null) {
            scope.launch {
                message = try {
                    withContext(Dispatchers.IO) {
                        PdfExporter.export(
                            context, uri, ready.pieces,
                            title = block.name,
                            subtitle = "Medidas de ${profile.name}\nMargen incluido: $saText cm",
                            mode = paper,
                        )
                    }
                    if (paper == PaperMode.LETTER) "PDF guardado. Imprime al 100 % y mide el cuadro de 10 × 10 cm antes de cortar."
                    else "PDF guardado. Pide la impresión a tamaño real, sin ajustar."
                } catch (e: Exception) {
                    "No se guardó el PDF (${e.message}). Elige otra carpeta e inténtalo de nuevo."
                }
            }
        }
    }

    Column(Modifier.fillMaxSize()) {
        CostupTopBar("Moldes")
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(bottom = 24.dp)) {
            GenderSwitch(block.gender) { g ->
                // Conserva el tipo de prenda si existe en la otra sección.
                blockId = (PatternRegistry.of(g, block.garment.type).firstOrNull() ?: PatternRegistry.of(g, PatternRegistry.types(g).first()).first()).id
            }
            Row(
                Modifier.horizontalScroll(rememberScrollState()).padding(start = 16.dp, end = 16.dp, bottom = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                PatternRegistry.types(block.gender).forEach { t ->
                    FilterChip(
                        selected = t == block.garment.type,
                        onClick = { if (t != block.garment.type) blockId = PatternRegistry.of(block.gender, t).first().id },
                        label = { Text(t.labelFor(block.gender)) }, modifier = Modifier.heightIn(min = 44.dp),
                    )
                }
            }
            // Cada tipo guarda su propio desplazamiento: al cambiar, la galería empieza desde el principio.
            val cards = key(block.gender, block.garment.type) { rememberScrollState() }
            Row(
                Modifier.horizontalScroll(cards).padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                PatternRegistry.of(block.gender, block.garment.type).forEach { b -> GarmentCard(b, b.id == block.id) { blockId = b.id } }
            }
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(block.name, style = MaterialTheme.typography.headlineMedium)
                Text(block.summary, color = MaterialTheme.colorScheme.onSurfaceVariant)
                if (list.isNotEmpty()) Picker("Medidas de", list, profile, { it.name }) { profileId = it.id }

                val women = block.gender == Gender.WOMEN
                val guideId = when (block.garment.type) {
                    GarmentType.TROUSERS -> if (women) MeasureRoute.TROUSERS_W else MeasureRoute.TROUSERS
                    GarmentType.TOPS -> if (women) MeasureRoute.DRESS else MeasureRoute.SHIRT
                    GarmentType.DRESSES -> MeasureRoute.DRESS
                    GarmentType.SKIRTS -> MeasureRoute.SKIRT
                    GarmentType.VESTS -> MeasureRoute.VEST
                }.id
                when (state) {
                    DraftState.NoProfile -> Todo("El molde se traza con tus medidas. Tómalas con la guía y regresa aquí.", "Tomar medidas") { onMeasure(0L, guideId) }
                    is DraftState.Missing -> Todo(
                        "A ${profile?.name} le falta: " + state.labels.joinToString(", ") { it.substringBefore(" (") } + ".",
                        "Medir lo que falta",
                    ) { onMeasure(profile!!.id, guideId) }
                    is DraftState.Ready -> {
                        PatternPreview(state.pieces, Modifier.fillMaxWidth())
                        Text(
                            "Pellizca para acercar. Cada cuadro mide 10 cm. Línea continua: corte; punteada: costura.",
                            style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        state.warnings.forEach { Notice(it) }
                        CutList(state.pieces)

                        Text("Imprimir", style = MaterialTheme.typography.titleLarge, modifier = Modifier.padding(top = 8.dp))
                        OutlinedTextField(
                            value = saText,
                            onValueChange = { saText = it },
                            label = { Text("Margen de costura") }, suffix = { Text("cm") },
                            isError = saError,
                            supportingText = { Text(if (saError) "Escribe un valor entre 0 y 5" else "Los bajos ya traen su propio margen para el dobladillo") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            singleLine = true, modifier = Modifier.fillMaxWidth(),
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            PaperMode.entries.forEach { m ->
                                FilterChip(paper == m, { paper = m }, { Text(m.label) }, Modifier.heightIn(min = 44.dp))
                            }
                        }
                        val pages = remember(state) { PdfExporter.letterPages(state.pieces) }
                        Text(
                            if (paper == PaperMode.LETTER) "$pages hojas para pegar. Cada una dice con cuál se une."
                            else "Un solo archivo a tamaño real para una copistería con plóter.",
                            style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Button(
                            onClick = { if (!saError) exporter.launch("${block.id}_${profile?.name ?: "perfil"}.pdf".replace(' ', '_')) },
                            modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp),
                        ) { Text("Guardar PDF a tamaño real") }
                        message?.let { Text(it, style = MaterialTheme.typography.bodyLarge) }
                    }
                }
                Text(block.method, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

/** Mujer / Hombre: cambia toda la galería. */
@Composable
private fun GenderSwitch(current: Gender, onChange: (Gender) -> Unit) {
    Row(
        Modifier.padding(start = 16.dp, end = 16.dp, bottom = 12.dp).fillMaxWidth().clip(MaterialTheme.shapes.medium)
            .background(MaterialTheme.colorScheme.surfaceContainer).padding(4.dp),
    ) {
        Gender.entries.forEach { g ->
            val on = g == current
            Box(
                Modifier.weight(1f).heightIn(min = 44.dp).clip(MaterialTheme.shapes.small)
                    .background(if (on) MaterialTheme.colorScheme.onSurface else Color.Transparent)
                    .selectable(on, role = Role.Tab) { if (!on) onChange(g) },
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    g.label, style = MaterialTheme.typography.labelLarge,
                    color = if (on) MaterialTheme.colorScheme.surface else MaterialTheme.colorScheme.onSurface,
                )
            }
        }
    }
}

@Composable
private fun GarmentCard(block: PatternBlock, selected: Boolean, onClick: () -> Unit) {
    val bg = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainer
    val fg = if (selected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface
    Column(
        Modifier.width(132.dp).clip(MaterialTheme.shapes.medium).background(bg)
            .selectable(selected, role = Role.RadioButton, onClick = onClick).padding(10.dp),
    ) {
        GarmentArt(block.garment, Modifier.fillMaxWidth().height(150.dp))
        Text(block.name, Modifier.padding(top = 8.dp).heightIn(min = 40.dp), color = fg, style = MaterialTheme.typography.titleSmall)
    }
}

@Composable
private fun Todo(text: String, action: String, onClick: () -> Unit) {
    Column(
        Modifier.fillMaxWidth().clip(MaterialTheme.shapes.medium).background(MaterialTheme.colorScheme.surfaceContainer).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(text, style = MaterialTheme.typography.bodyLarge)
        Button(onClick, Modifier.heightIn(min = 48.dp)) { Text(action) }
    }
}

@Composable
private fun Notice(text: String) {
    Row(
        Modifier.fillMaxWidth().clip(MaterialTheme.shapes.small).background(MaterialTheme.colorScheme.surfaceContainer).padding(12.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Icon(Icons.Filled.Warning, contentDescription = "Aviso", tint = MaterialTheme.colorScheme.primary)
        Text(text, style = MaterialTheme.typography.bodyMedium)
    }
}

/** Qué cortar y en qué material. El número es el mismo que en la vista previa. */
@Composable
private fun CutList(pieces: List<RenderPiece>) {
    Column {
        Text("Qué cortar", style = MaterialTheme.typography.titleLarge, modifier = Modifier.padding(top = 8.dp, bottom = 4.dp))
        pieces.forEachIndexed { i, p ->
            Row(Modifier.fillMaxWidth().padding(vertical = 10.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Box(Modifier.size(26.dp).clip(CircleShape).background(Taller.Tape), contentAlignment = Alignment.Center) {
                    Text("${i + 1}", color = Taller.Ink, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                }
                Column(Modifier.weight(1f)) {
                    Text(p.name, style = MaterialTheme.typography.titleMedium)
                    Text(
                        p.cuts.entries.joinToString(", ") { (f, n) -> "$n en ${f.label.lowercase()}" } + if (p.onFold) ", al doblez" else "",
                        style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            if (i < pieces.lastIndex) HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
        }
    }
}

/** Vista previa con zoom (pellizcar) y desplazamiento (arrastrar). */
@Composable
fun PatternPreview(pieces: List<RenderPiece>, modifier: Modifier = Modifier) {
    val arranged = remember(pieces) { RenderPrep.arrangeColumns(pieces, gapCm = 4.0) }
    val bounds = remember(arranged) { RenderPrep.boundsOf(arranged) }
    var zoom by remember(pieces) { mutableFloatStateOf(1f) }
    var pan by remember(pieces) { mutableStateOf(Offset.Zero) }
    val measurer = rememberTextMeasurer()
    val base = MaterialTheme.typography.labelSmall
    val nameStyle = base.copy(fontWeight = FontWeight.Bold, color = Taller.Ink)
    val numberStyle = base.copy(fontWeight = FontWeight.Bold, color = Taller.Ink)

    Box(
        modifier
            // La altura sigue la proporción de las piezas, sin dejar huecos.
            .aspectRatio((bounds.width / bounds.height).toFloat().coerceIn(0.7f, 1.8f))
            .clip(MaterialTheme.shapes.medium)
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, MaterialTheme.shapes.medium)
            .background(Taller.Paper)
            .semantics { contentDescription = "Vista previa del molde: " + pieces.joinToString { it.name } }
            .pointerInput(pieces) { zoomAndPan(zoomed = { zoom > 1.01f }) { c, p, z ->
                val next = (zoom * z).coerceIn(1f, 14f)
                // El punto bajo los dedos se queda quieto al acercar.
                pan = if (next == 1f) Offset.Zero else c - (c - pan) * (next / zoom) + p
                zoom = next
            } },
    ) {
        Canvas(Modifier.fillMaxSize()) {
            val margin = 14.dp.toPx()
            val fit = minOf((size.width - 2 * margin) / bounds.width.toFloat(), (size.height - 2 * margin) / bounds.height.toFloat())
            val k = fit * zoom
            val x0 = (size.width - bounds.width.toFloat() * fit) / 2 * zoom + pan.x
            val y0 = (size.height - bounds.height.toFloat() * fit) / 2 * zoom + pan.y
            fun o(p: Pt) = Offset(x0 + (p.x - bounds.minX).toFloat() * k, y0 + (p.y - bounds.minY).toFloat() * k)
            fun path(points: List<Pt>, close: Boolean): Path = Path().apply {
                points.forEachIndexed { i, p -> o(p).let { if (i == 0) moveTo(it.x, it.y) else lineTo(it.x, it.y) } }
                if (close) close()
            }
            val px = 1.dp.toPx()
            // Papel cuadriculado: 10 cm por cuadro
            val grid = Color(0xFFEFE4E2)
            val step = 10f * k
            var gx = x0 % step
            while (gx < size.width) { drawLine(grid, Offset(gx, 0f), Offset(gx, size.height), px); gx += step }
            var gy = y0 % step
            while (gy < size.height) { drawLine(grid, Offset(0f, gy), Offset(size.width, gy), px); gy += step }

            val dash = PathEffect.dashPathEffect(floatArrayOf(5 * px, 3 * px))
            val ref = PathEffect.dashPathEffect(floatArrayOf(9 * px, 2 * px, px, 2 * px))
            for (p in arranged) {
                val cut = path(p.cutLine, true)
                drawPath(cut, Taller.PaperPiece)
                drawPath(cut, Taller.Ink, style = Stroke(1.4f * px))
                drawPath(path(p.sewLine, true), Taller.Red, style = Stroke(px, pathEffect = dash))
                p.guides.forEach { drawPath(path(it.points, false), GuideBlue, style = Stroke(px, pathEffect = ref)) }
                p.darts.forEach { drawPath(path(it, false), Taller.Ink, style = Stroke(1.2f * px)) }
                for (f in p.pleats) {
                    val a = o(f.from); val b = o(f.to); val h = (f.length * k).toFloat()
                    drawRect(Taller.Tape.copy(alpha = .7f), a, Size(b.x - a.x, h))
                    drawLine(Taller.Ink, a, a + Offset(0f, h), 1.2f * px)
                    drawLine(Taller.Ink, b, b + Offset(0f, h), 1.2f * px)
                }
                p.notches.forEach { (a, b) -> drawLine(Taller.Ink, o(a), o(b), 1.6f * px) }
                p.marks.forEach { drawCircle(Taller.Ink, maxOf(0.7f * k, 1.5f * px), o(it.at), style = Stroke(1.2f * px)) }
                drawLine(Taller.Ink, o(p.grain.first), o(p.grain.second), px)
                drawCircle(Taller.Ink, 2 * px, o(p.grain.first)); drawCircle(Taller.Ink, 2 * px, o(p.grain.second))

                val l = o(p.labelAt)
                val n = measurer.measure("${pieces.indexOfFirst { it.name == p.name } + 1}", numberStyle)
                val rad = 10 * px
                val c = l + Offset(rad, -rad / 2)
                drawCircle(Taller.Tape, rad, c)
                drawText(n, topLeft = c - Offset(n.size.width / 2f, n.size.height / 2f))
                val name = measurer.measure(p.name, nameStyle)
                if (c.x + rad + 6 * px + name.size.width < o(Pt(p.bounds.maxX, 0.0)).x) {
                    drawText(name, topLeft = Offset(c.x + rad + 4 * px, c.y - name.size.height / 2f))
                }
            }
        }
        if (zoom > 1.01f) {
            Button(
                onClick = { zoom = 1f; pan = Offset.Zero },
                modifier = Modifier.align(Alignment.BottomEnd).padding(8.dp),
                colors = ButtonDefaults.buttonColors(Taller.Ink, Color.White),
            ) { Text("Ver completo") }
        }
    }
}

private val GuideBlue = Color(0xFF33407A)

/**
 * Pellizcar siempre acerca. Con un solo dedo se arrastra el molde únicamente si ya está acercado;
 * si no, el gesto se deja pasar para que la pantalla siga bajando.
 */
private suspend fun PointerInputScope.zoomAndPan(zoomed: () -> Boolean, onGesture: (Offset, Offset, Float) -> Unit) {
    awaitEachGesture {
        awaitFirstDown(requireUnconsumed = false)
        do {
            val e = awaitPointerEvent()
            if (e.changes.count { it.pressed } >= 2 || zoomed()) {
                val z = e.calculateZoom(); val p = e.calculatePan()
                if (z != 1f || p != Offset.Zero) {
                    onGesture(e.calculateCentroid(useCurrent = false), p, z)
                    e.changes.forEach { if (it.positionChanged()) it.consume() }
                }
            }
        } while (e.changes.any { it.pressed })
    }
}
