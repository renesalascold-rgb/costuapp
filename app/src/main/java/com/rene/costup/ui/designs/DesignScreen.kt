package com.rene.costup.ui.designs

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import com.rene.costup.AppContainer
import com.rene.costup.content.DesignSheet
import com.rene.costup.pattern.Fabric
import com.rene.costup.pattern.GarmentType
import com.rene.costup.pattern.Gender
import com.rene.costup.pattern.PatternBlock
import com.rene.costup.pattern.PatternRegistry
import com.rene.costup.pattern.RenderPrep
import com.rene.costup.pattern.SampleBody
import com.rene.costup.ui.common.ActionBar
import com.rene.costup.ui.common.BackButton
import com.rene.costup.ui.common.BigButton
import com.rene.costup.ui.common.GarmentArt
import com.rene.costup.ui.common.StatusBarIcons
import com.rene.costup.ui.common.StitchedTab
import com.rene.costup.ui.common.duration
import com.rene.costup.ui.common.fieldOf
import com.rene.costup.ui.common.listed
import com.rene.costup.ui.common.stitchLine
import com.rene.costup.ui.common.tapeTicks
import com.rene.costup.ui.measure.MeasureRoute
import com.rene.costup.ui.patterns.DEFAULT_SEAM_ALLOWANCE_CM
import com.rene.costup.ui.patterns.DraftState
import com.rene.costup.ui.patterns.PaperMode
import com.rene.costup.ui.patterns.PdfExporter
import com.rene.costup.ui.patterns.draftFor
import com.rene.costup.ui.patterns.fabricFor
import com.rene.costup.ui.theme.Taller
import com.rene.costup.ui.theme.onField
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/** Los tres momentos de hacer una prenda, en orden. */
private enum class Stage(val label: String) { BUY("Comprar"), CUT("Cortar"), SEW("Coser") }

/** Clave del avance de un tutorial cuando se abre desde un diseño: cada prenda lleva su propia cuenta. */
fun progressKey(tutorial: String, design: String?) = if (design == null) tutorial else "$tutorial@$design"

/** Un diseño por dentro: qué comprar, qué cortar y cómo coserlo. */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun DesignScreen(
    app: AppContainer,
    id: String,
    onBack: () -> Unit,
    onMeasure: (Long, String) -> Unit,
    onTutorial: (String, String?) -> Unit,
) {
    val block = PatternRegistry.byId(id) ?: return
    val sheet = app.content.designs[id] ?: return
    val tutorial = app.content.tutorial(sheet.tutorial)
    val profiles by app.people.collectAsState()
    val progress by app.progress.collectAsState()
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var stage by rememberSaveable { mutableStateOf(Stage.BUY) }
    var picking by rememberSaveable { mutableStateOf(false) }
    var marginText by rememberSaveable { mutableStateOf(DEFAULT_SEAM_ALLOWANCE_CM.toString()) }
    var paper by rememberSaveable { mutableStateOf(PaperMode.LETTER) }
    var bought by remember(id) { mutableStateOf(app.prefs.bought(id)) }
    var saving by remember { mutableStateOf(false) }
    var saved by remember { mutableStateOf<Uri?>(null) }
    var message by remember { mutableStateOf<String?>(null) }

    val people = profiles
    val person = people?.firstOrNull { it.id == app.prefs.profileId } ?: people?.firstOrNull()
    val margin = marginText.replace(',', '.').toDoubleOrNull()?.takeIf { it in 0.0..5.0 }
    val state = remember(block, person, margin) { draftFor(block, person, margin ?: DEFAULT_SEAM_ALLOWANCE_CM) }
    val ready = state as? DraftState.Ready
    // Sin medidas completas se enseña un ejemplo en talla mediana, para poder curiosear antes de medir.
    val shown = ready ?: remember(block) {
        DraftState.Ready(block.draft(SampleBody.of(block.gender)).pieces.map { RenderPrep.prepare(it, DEFAULT_SEAM_ALLOWANCE_CM) }, emptyList())
    }
    // Acomodar las piezas en el papel prueba muchas opciones: se hace aparte para no trabar la pantalla.
    val sheets by produceState<Int?>(null, ready) { value = ready?.let { withContext(Dispatchers.Default) { PdfExporter.letterPages(it.paper) } } }
    val roll by produceState<Pair<Double, Double>?>(null, ready) {
        value = ready?.takeIf { it.paper.isNotEmpty() }?.let { withContext(Dispatchers.Default) { PdfExporter.rollSize(it.paper) } }
    }
    val width = app.prefs.fabricWidth
    val amounts = remember(shown, width) { fabricFor(shown.pieces, width.toDouble()) }
    val main = amounts[Fabric.MAIN]?.takeIf { it.fits }?.let { metres(it.lengthCm) }
    val guide = guideFor(block).id
    LaunchedEffect(person, margin, paper) { message = null; saved = null }

    val exporter = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/pdf")) { uri ->
        if (uri != null && ready != null && person != null) scope.launch {
            saving = true
            message = try {
                withContext(Dispatchers.IO) {
                    PdfExporter.export(
                        context, uri, ready.paper, title = block.name,
                        subtitle = (listOf("Medidas de ${person.name}", "Margen incluido: $marginText cm") + PdfExporter.stripLines(ready.ruler)).joinToString("\n"),
                        mode = paper,
                    )
                }
                saved = uri
                if (paper == PaperMode.LETTER) "PDF guardado. Imprime al 100 % y mide el cuadro de 10 × 10 cm antes de cortar."
                else "PDF guardado. Pide la impresión a tamaño real, sin ajustar."
            } catch (e: Exception) {
                "No se guardó el PDF (${e.message}). Elige otra carpeta e inténtalo de nuevo."
            }
            saving = false
        }
    }

    fun share(items: List<ShopItem>) {
        val who = person?.let { " para ${it.name}" }.orEmpty()
        val text = "${block.name}$who\n" + items.joinToString("\n") { i -> "- ${i.title}" + (i.detail?.let { ": $it" } ?: "") }
        context.startActivity(Intent.createChooser(Intent(Intent.ACTION_SEND).setType("text/plain").putExtra(Intent.EXTRA_TEXT, text), "Compartir lista"))
    }

    fun open(uri: Uri) {
        val view = Intent(Intent.ACTION_VIEW).setDataAndType(uri, "application/pdf").addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        runCatching { context.startActivity(view) }.onFailure { saved = null; message = "Este teléfono no tiene con qué abrir un PDF. El archivo quedó en la carpeta que elegiste." }
    }

    val field = fieldOf(id)
    val ink = onField(field)
    StatusBarIcons(dark = ink == Taller.Ink)
    val scroll = rememberLazyListState()
    val nameEnd = with(LocalDensity.current) { 84.dp.roundToPx() }
    val nameHidden by remember(nameEnd) { derivedStateOf { scroll.firstVisibleItemIndex > 0 || scroll.firstVisibleItemScrollOffset > nameEnd } }
    val shopping = remember(shown, width, ready != null) { shoppingFor(block, sheet, amounts, width, exact = ready != null) }
    val steps = progress?.firstOrNull { it.tutorialId == progressKey(sheet.tutorial, id) }

    Column(Modifier.fillMaxSize()) {
        // La barra y el dibujo comparten color: al bajar, el nombre sube a la barra.
        Row(
            Modifier.fillMaxWidth().background(field).statusBarsPadding().height(52.dp).padding(start = 4.dp, end = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            CompositionLocalProvider(LocalContentColor provides ink) { BackButton(onBack) }
            AnimatedVisibility(nameHidden, enter = fadeIn(), exit = fadeOut()) {
                Text(block.name, color = ink, style = MaterialTheme.typography.titleLarge, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }
        LazyColumn(Modifier.weight(1f), state = scroll) {
            item(key = "sobre") { Cover(block, sheet, main?.let { if (ready != null) "$it de tela" else "Cerca de $it de tela" }, field, ink) }
            item(key = "persona") {
                if (people != null) Column {
                    if (person != null) Row(Modifier.fillMaxWidth().padding(start = 20.dp, end = 8.dp, top = 6.dp, bottom = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            buildAnnotatedString { append("Con las medidas de "); withStyle(SpanStyle(fontWeight = FontWeight.Bold)) { append(person.name) } },
                            Modifier.weight(1f), style = MaterialTheme.typography.bodyLarge,
                        )
                        TextButton(onClick = { picking = true }) { Text("Cambiar") }
                    }
                    when (state) {
                        // En «Cortar» la acción ya está abajo, en el botón principal.
                        DraftState.NoProfile -> TapeNote("Mientras no haya medidas, esto es un ejemplo en talla mediana.", "Tomar medidas".takeIf { stage != Stage.CUT }) { onMeasure(0L, guide) }
                        is DraftState.Missing -> TapeNote(
                            "A ${person?.name} le falta: ${listed(state.labels.map { it.substringBefore(" (").lowercase() })}. Mientras, ves un ejemplo en talla mediana.",
                            "Medir lo que falta".takeIf { stage != Stage.CUT },
                        ) { onMeasure(person?.id ?: 0L, guide) }
                        is DraftState.Ready -> {}
                    }
                }
            }
            stickyHeader(key = "momentos") {
                Column(Modifier.background(MaterialTheme.colorScheme.surface)) {
                    Row(Modifier.fillMaxWidth().padding(horizontal = 20.dp), horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                        Stage.entries.forEach { s ->
                            StitchedTab(s.label, s == stage, MaterialTheme.typography.titleMedium, Modifier.weight(1f)) {
                                stage = s
                                if (scroll.firstVisibleItemIndex >= 2) scope.launch { scroll.scrollToItem(2) }
                            }
                        }
                    }
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                }
            }
            when (stage) {
                Stage.BUY -> buy(shopping, sheet, width, bought, onWidth = { app.prefs.fabricWidth = it }) { item ->
                    bought = if (item in bought) bought - item else bought + item
                    app.prefs.setBought(id, bought)
                }
                Stage.CUT -> cut(
                    block, shown, sample = ready == null, marginText, margin == null, paper, roll,
                    onMargin = { marginText = it }, onPaper = { paper = it },
                )
                Stage.SEW -> sew(app, sheet, tutorial, steps?.stepSet().orEmpty()) { onTutorial(it, null) }
            }
        }
        ActionBar(above = {
            val m = message
            if (stage == Stage.CUT && m != null) Row(Modifier.padding(start = 20.dp, end = 8.dp, top = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                Text(m, Modifier.weight(1f), style = MaterialTheme.typography.bodyMedium)
                saved?.let { uri -> TextButton(onClick = { open(uri) }) { Text("Abrir") } }
            }
        }) {
            val all = Modifier.weight(1f)
            when (stage) {
                Stage.BUY -> BigButton("Compartir lista", { share(shopping) }, all)
                Stage.CUT -> when {
                    ready == null -> BigButton(if (person == null) "Tomar medidas" else "Medir lo que falta", { onMeasure(person?.id ?: 0L, guide) }, all)
                    ready.paper.isEmpty() -> BigButton("Pasar a coser", { stage = Stage.SEW }, all)
                    else -> {
                        BigButton(
                            if (saving) "Guardando…" else if (paper == PaperMode.LETTER) "Guardar PDF" + (sheets?.let { " de $it hojas" } ?: "") else "Guardar PDF para plóter",
                            { exporter.launch("${block.id}_${person?.name ?: "perfil"}.pdf".replace(' ', '_')) }, all, enabled = !saving && margin != null,
                        )
                    }
                }
                Stage.SEW -> {
                    val done = steps?.stepSet()?.size ?: 0
                    val label = when {
                        steps?.completed == true -> "Volver a ver los pasos"
                        done > 0 -> "Seguir cosiendo"
                        else -> "Empezar a coser"
                    }
                    BigButton(label, { onTutorial(sheet.tutorial, id) }, all)
                }
            }
        }
    }

    if (picking) ProfileSheet(app, people.orEmpty(), onNew = { picking = false; onMeasure(0L, guide) }) { picking = false }
}

/** Qué recorrido de medidas pide cada prenda. */
fun guideFor(block: PatternBlock): MeasureRoute {
    val women = block.gender == Gender.WOMEN
    return when (block.type) {
        GarmentType.TROUSERS -> if (women) MeasureRoute.TROUSERS_W else MeasureRoute.TROUSERS
        GarmentType.SKIRTS -> MeasureRoute.SKIRT
        GarmentType.DRESSES -> MeasureRoute.DRESS
        GarmentType.VESTS -> if (women) MeasureRoute.DRESS else MeasureRoute.VEST
        GarmentType.TOPS, GarmentType.OUTER -> if (women) MeasureRoute.DRESS else MeasureRoute.SHIRT
    }
}

/** El frente del sobre: nombre, figurín y lo que hay que saber antes de elegirlo. */
@Composable
private fun Cover(block: PatternBlock, sheet: DesignSheet, fabric: String?, field: Color, ink: Color) {
    val short = block.type == GarmentType.TOPS || block.type == GarmentType.VESTS || block.type == GarmentType.OUTER
    Box(Modifier.fillMaxWidth().background(field).drawBehind { stitchLine(ink.copy(alpha = .35f), size.height - 5.dp.toPx(), 1.3.dp, 5.dp, 3.5.dp) }) {
        GarmentArt(
            block.id,
            Modifier.align(Alignment.BottomEnd).padding(end = if (short) 0.dp else 10.dp, bottom = if (short) 0.dp else 9.dp)
                .width(if (short) 206.dp else 190.dp).height(if (short) 298.dp else 326.dp),
        )
        Column(Modifier.fillMaxWidth(0.54f).heightIn(min = 346.dp).padding(start = 20.dp, top = 2.dp, bottom = 20.dp), verticalArrangement = Arrangement.SpaceBetween) {
            Column(Modifier.padding(bottom = 16.dp)) {
                val long = block.name.split(' ').maxOf { it.length } > 9
                Text(
                    block.name, Modifier.semantics { heading() }, color = ink,
                    style = if (long) MaterialTheme.typography.headlineMedium else MaterialTheme.typography.displaySmall,
                )
                Text(block.summary, Modifier.padding(top = 8.dp, end = 24.dp), color = ink, style = MaterialTheme.typography.bodyMedium)
            }
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text("Nivel ${sheet.level.lowercase()}", color = ink, style = MaterialTheme.typography.titleSmall)
                Text("${duration(sheet.minutes)} de trabajo", color = ink, style = MaterialTheme.typography.titleSmall)
                if (fabric != null) Text(fabric, color = ink, style = MaterialTheme.typography.titleSmall)
            }
        }
    }
}

/** Aviso sobre cinta métrica: falta medir algo. */
@Composable
fun TapeNote(text: String, action: String?, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Column(
        modifier.fillMaxWidth().background(Taller.Tape).tapeTicks().padding(start = 20.dp, end = 20.dp, top = 24.dp, bottom = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(text, color = Taller.Ink, style = MaterialTheme.typography.bodyLarge)
        if (action != null) Button(
            onClick, Modifier.heightIn(min = 48.dp), shape = MaterialTheme.shapes.medium,
            colors = ButtonDefaults.buttonColors(Taller.Ink, Color.White),
        ) { Text(action) }
    }
}
