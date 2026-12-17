package com.rene.costup.ui.tutorials

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.rene.costup.AppContainer
import com.rene.costup.content.Tutorial
import com.rene.costup.data.TutorialProgressEntity
import com.rene.costup.pattern.Gender
import com.rene.costup.pattern.PatternBlock
import com.rene.costup.pattern.PatternRegistry
import com.rene.costup.ui.common.ActionBar
import com.rene.costup.ui.common.BigButton
import com.rene.costup.ui.common.BigTitle
import com.rene.costup.ui.common.Choice
import com.rene.costup.ui.common.CostupTopBar
import com.rene.costup.ui.common.GarmentArt
import com.rene.costup.ui.common.Illustration
import com.rene.costup.ui.common.QuietButton
import com.rene.costup.ui.common.StitchProgress
import com.rene.costup.ui.common.duration
import com.rene.costup.ui.common.fieldOf
import com.rene.costup.ui.common.routeField
import com.rene.costup.ui.designs.progressKey
import kotlinx.coroutines.launch

/** Avance a medias de un tutorial, con el diseño que se estaba cosiendo (si se abrió desde uno). */
private class Started(val tutorial: Tutorial, val design: PatternBlock?, val progress: TutorialProgressEntity)

@Composable
fun TutorialsScreen(app: AppContainer, onOpen: (String, String?) -> Unit) {
    // Hasta saber qué hay a medias no se arma la lista: si no, «Sigue donde te quedaste» nacería escondido arriba.
    val progress = app.progress.collectAsState().value ?: return
    val content = app.content
    val byId = remember(progress) { progress.associateBy { it.tutorialId } }
    val started = remember(progress) {
        progress.filter { !it.completed && it.stepSet().isNotEmpty() }.mapNotNull { p ->
            val t = content.tutorial(p.tutorialId.substringBefore('@')) ?: return@mapNotNull null
            Started(t, PatternRegistry.byId(p.tutorialId.substringAfter('@', "")), p)
        }
    }
    val routes = content.routes
    /** Cada tutorial de armado se reconoce por el primer diseño que lo usa. */
    val garment = remember {
        content.tutorials.associate { t ->
            val uses = PatternRegistry.all.filter { content.designs[it.id]?.tutorial == t.id }
            t.id to (uses.firstOrNull { t.route != "mujer" && it.gender == Gender.MEN } ?: uses.firstOrNull())
        }
    }
    val lists = remember { routes.map { r -> r to content.tutorials.filter { it.route == r.id } } }
    val scroll = rememberLazyListState()
    val scope = rememberCoroutineScope()
    // Renglón en el que empieza cada ruta, para saltar a ella y saber cuál se está viendo.
    val starts = remember(started.size) {
        var at = if (started.isEmpty()) 0 else started.size + 1
        lists.map { (_, l) -> at.also { at += l.size + 1 } }
    }
    val current by remember(starts) { derivedStateOf { starts.indexOfLast { it <= scroll.firstVisibleItemIndex }.coerceAtLeast(0) } }

    Column(Modifier.fillMaxSize()) {
        BigTitle("Tutoriales")
        Row(Modifier.horizontalScroll(rememberScrollState()).padding(horizontal = 16.dp, vertical = 8.dp), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            routes.forEachIndexed { i, r -> Choice(r.short, i == current, { scope.launch { scroll.animateScrollToItem(starts[i]) } }) }
        }
        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
        LazyColumn(Modifier.fillMaxSize(), state = scroll, contentPadding = PaddingValues(bottom = 24.dp)) {
            if (started.isNotEmpty()) {
                item(key = "seguir") { Header("Sigue donde te quedaste") }
                items(started, key = { "s_" + it.progress.tutorialId }) { s ->
                    TutorialRow(s.tutorial, s.design ?: garment[s.tutorial.id], s.progress, title = s.design?.name ?: s.tutorial.title) { onOpen(s.tutorial.id, s.design?.id) }
                }
            }
            for ((route, list) in lists) {
                item(key = "r_" + route.id) { Header(route.name, route.description) }
                items(list, key = { it.id }) { t -> TutorialRow(t, garment[t.id], byId[t.id]) { onOpen(t.id, null) } }
            }
        }
    }
}

@Composable
private fun Header(title: String, description: String = "") {
    Column(Modifier.padding(start = 16.dp, end = 16.dp, top = 26.dp, bottom = 6.dp)) {
        Text(title, Modifier.semantics { heading() }, style = MaterialTheme.typography.headlineSmall)
        if (description.isNotBlank()) Text(description, Modifier.padding(top = 2.dp), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun TutorialRow(t: Tutorial, garment: PatternBlock?, p: TutorialProgressEntity?, title: String = t.title, onClick: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().clickable(role = Role.Button, onClick = onClick).padding(horizontal = 16.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(14.dp), verticalAlignment = Alignment.CenterVertically,
    ) {
        if (garment != null) Box(Modifier.width(72.dp).height(88.dp).clip(MaterialTheme.shapes.small).background(fieldOf(garment.id)), contentAlignment = Alignment.BottomCenter) {
            GarmentArt(garment.id, Modifier.fillMaxSize().padding(top = 6.dp))
        } else Illustration(t.cover, routeField(t.route), Modifier.width(100.dp).clip(MaterialTheme.shapes.small))
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleMedium)
            Text("${t.level}, ${duration(t.minutes)}", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            val done = p?.stepSet()?.size ?: 0
            if (done > 0 && p?.completed != true) StitchProgress(done, t.steps.size, Modifier.padding(top = 8.dp))
        }
        if (p?.completed == true) Icon(Icons.Filled.CheckCircle, contentDescription = "Terminado", tint = MaterialTheme.colorScheme.primary)
    }
}

/**
 * Un tutorial, paso por paso: un dibujo grande y una instrucción por página.
 * La pantalla no se apaga mientras se cose. [design] es la prenda desde la que se abrió.
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun TutorialDetailScreen(app: AppContainer, id: String, design: String?, onBack: () -> Unit) {
    val t = app.content.tutorial(id)
    val all by app.progress.collectAsState()
    val view = LocalView.current
    DisposableEffect(Unit) { view.keepScreenOn = true; onDispose { view.keepScreenOn = false } }
    val garment = PatternRegistry.byId(design.orEmpty())

    Column(Modifier.fillMaxSize()) {
        CostupTopBar(garment?.name ?: t?.title ?: "Tutorial", onBack = onBack)
        val list = all ?: return@Column
        if (t == null) {
            Text("No se encontró este tutorial.", Modifier.padding(16.dp))
            return@Column
        }
        val key = progressKey(id, design)
        val p = list.firstOrNull { it.tutorialId == key } ?: TutorialProgressEntity(key)
        val done = p.stepSet()
        val scope = rememberCoroutineScope()
        // Abre en el primer paso pendiente; si es la primera vez o ya se terminó, en la portada.
        val first = remember { if (done.isEmpty() || p.completed) 0 else (t.steps.indices.firstOrNull { it !in done } ?: 0) + 1 }
        val pager = rememberPagerState(initialPage = first) { t.steps.size + 1 }
        val page = pager.currentPage
        val field = if (garment != null) fieldOf(garment.id) else routeField(t.route)

        StitchProgress(if (p.completed) t.steps.size else done.size, t.steps.size, Modifier.padding(horizontal = 16.dp, vertical = 6.dp), height = 5.dp)
        HorizontalPager(pager, Modifier.weight(1f)) { n -> if (n == 0) Intro(t) else StepPage(t, n - 1, n - 1 in done, field) }
        ActionBar {
            if (page > 0) QuietButton("Anterior", { scope.launch { pager.animateScrollToPage(page - 1) } }, Modifier.weight(1f))
            BigButton(
                when (page) { 0 -> if (first > 0) "Seguir" else "Empezar"; t.steps.size -> "Terminé"; else -> "Listo, siguiente" },
                {
                    val last = page == t.steps.size
                    scope.launch {
                        if (page > 0) app.db.progress().upsert(TutorialProgressEntity(key, (done + (page - 1)).sorted().joinToString(","), p.completed || last))
                        if (last) onBack() else pager.animateScrollToPage(page + 1)
                    }
                },
                Modifier.weight(1.7f),
            )
        }
    }
}

/** Portada: qué tener a la mano y cómo leer los dibujos. */
@Composable
private fun Intro(t: Tutorial) {
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 20.dp, vertical = 12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(t.title, Modifier.semantics { heading() }, style = MaterialTheme.typography.displaySmall)
        Text("Nivel ${t.level.lowercase()}. ${t.steps.size} pasos, ${duration(t.minutes)}.", style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text("Ten a la mano", Modifier.padding(top = 18.dp, bottom = 2.dp).semantics { heading() }, style = MaterialTheme.typography.titleLarge)
        t.materials.forEach { m ->
            Text(m, style = MaterialTheme.typography.bodyLarge)
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
        }
        Text("Cómo leer los dibujos", Modifier.padding(top = 18.dp, bottom = 2.dp).semantics { heading() }, style = MaterialTheme.typography.titleLarge)
        Legend("Con puntitos: el derecho de la tela, la cara bonita.") {
            drawRect(Coral); val s = 7.dp.toPx(); var y = s / 2; var j = 0
            while (y < size.height) { var x = if (j % 2 == 0) s / 2 else s; while (x < size.width) { drawCircle(CoralDot, 1.2.dp.toPx(), Offset(x, y)); x += s }; y += s / 2; j++ }
        }
        Legend("Liso: el revés.") { drawRect(CoralBack) }
        Legend("Hilo amarillo: por dónde se cose.") {
            drawRect(CoralBack); val y = size.height / 2
            for (i in 0..3) { val x = size.width * (0.1f + i * 0.22f); val e = x + size.width * 0.14f
                drawLine(LegendInk, Offset(x, y), Offset(e, y), 5.dp.toPx(), StrokeCap.Round); drawLine(LegendThread, Offset(x, y), Offset(e, y), 3.dp.toPx(), StrokeCap.Round) }
        }
    }
}

private val Coral = Color(0xFFF2635A)
private val CoralDot = Color(0xFFFFC2B5)
private val CoralBack = Color(0xFFFFE4DB)
private val LegendInk = Color(0xFF241314)
private val LegendThread = Color(0xFFFFD32E)

@Composable
private fun Legend(text: String, swatch: DrawScope.() -> Unit) {
    Row(Modifier.padding(vertical = 4.dp), horizontalArrangement = Arrangement.spacedBy(14.dp), verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(width = 52.dp, height = 32.dp).drawBehind { swatch(); drawRect(Color(0xFF953F3A), style = Stroke(1.2.dp.toPx())) })
        Text(text, Modifier.weight(1f), style = MaterialTheme.typography.bodyLarge)
    }
}

@Composable
private fun StepPage(t: Tutorial, i: Int, done: Boolean, field: Color) {
    val step = t.steps[i]
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        Illustration(step.illustration, field, Modifier.fillMaxWidth())
        Column(Modifier.padding(horizontal = 20.dp, vertical = 18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("Paso ${i + 1} de ${t.steps.size}", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary)
                if (done) Icon(Icons.Filled.CheckCircle, contentDescription = "Hecho", Modifier.size(20.dp), tint = MaterialTheme.colorScheme.primary)
            }
            Text(step.text, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Medium)
        }
    }
}
