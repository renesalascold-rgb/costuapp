package com.rene.costup.ui.tricks

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.rene.costup.AppContainer
import com.rene.costup.pattern.PatternRegistry
import com.rene.costup.ui.common.BigTitle
import com.rene.costup.ui.common.Choice
import com.rene.costup.ui.common.Picker
import com.rene.costup.ui.common.listed
import com.rene.costup.ui.designs.metres
import com.rene.costup.ui.patterns.DEFAULT_EXTRA_PERCENT
import com.rene.costup.ui.patterns.DEFAULT_SEAM_ALLOWANCE_CM
import com.rene.costup.ui.patterns.DraftState
import com.rene.costup.ui.patterns.draftFor
import com.rene.costup.ui.patterns.fabricFor

private val sections = listOf("Tela", "Convertir", "Glosario", "Consejos")

@Composable
fun TricksScreen(app: AppContainer) {
    var tab by rememberSaveable { mutableIntStateOf(0) }
    Column(Modifier.fillMaxSize()) {
        BigTitle("Trucos")
        Row(Modifier.horizontalScroll(rememberScrollState()).padding(horizontal = 16.dp, vertical = 8.dp), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            sections.forEachIndexed { i, t -> Choice(t, tab == i, { tab = i }) }
        }
        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
        when (tab) {
            0 -> FabricTab(app)
            1 -> ConverterTab()
            2 -> GlossaryTab(app)
            else -> TipsTab(app)
        }
    }
}

@Composable
private fun FabricTab(app: AppContainer) {
    val profiles by app.db.profiles().all().collectAsState(initial = emptyList())
    var blockId by rememberSaveable { mutableStateOf(PatternRegistry.of(app.prefs.gender).first().id) }
    var widthText by rememberSaveable { mutableStateOf(app.prefs.fabricWidth.toString()) }
    var extraText by rememberSaveable { mutableStateOf(trim(DEFAULT_EXTRA_PERCENT)) }
    val block = PatternRegistry.byId(blockId) ?: PatternRegistry.all.first()
    val person = profiles.firstOrNull { it.id == app.prefs.profileId } ?: profiles.firstOrNull()
    val width = parse(widthText)?.takeIf { it in 50.0..330.0 }
    val extra = parse(extraText)?.takeIf { it in 0.0..50.0 }
    val state = remember(block, person) { draftFor(block, person, DEFAULT_SEAM_ALLOWANCE_CM) }

    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text("¿Encontraste una tela de otro ancho, o una que encoge mucho? Aquí sale cuánta comprar.", style = MaterialTheme.typography.bodyLarge)
        Picker("Diseño", PatternRegistry.all, block, { "${it.name} (${it.gender.label.lowercase()})" }) { blockId = it.id }
        if (profiles.isNotEmpty()) Picker("Con las medidas de", profiles, person, { it.name }) { app.prefs.profileId = it.id }
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            val keys = KeyboardOptions(keyboardType = KeyboardType.Decimal)
            OutlinedTextField(
                widthText, { widthText = it }, Modifier.weight(1f), label = { Text("Ancho de la tela") }, suffix = { Text("cm") },
                isError = width == null, supportingText = { Text(if (width == null) "Entre 50 y 330" else "De orillo a orillo") }, keyboardOptions = keys, singleLine = true,
            )
            OutlinedTextField(
                extraText, { extraText = it }, Modifier.weight(1f), label = { Text("Tela de más") }, suffix = { Text("%") },
                isError = extra == null, supportingText = { Text(if (extra == null) "Entre 0 y 50" else "Por si encoge") }, keyboardOptions = keys, singleLine = true,
            )
        }
        when {
            width == null || extra == null -> {}
            state is DraftState.NoProfile -> Text("Primero toma tus medidas en la sección Medidas.", style = MaterialTheme.typography.bodyLarge)
            state is DraftState.Missing -> Text(
                "A ${person?.name} le falta: ${listed(state.labels.map { it.substringBefore(" (").lowercase() })}.",
                color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodyLarge,
            )
            state is DraftState.Ready -> {
                val amounts = remember(state, width, extra) { fabricFor(state.pieces, width, extra) }
                amounts.forEach { (f, r) ->
                    Column {
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                        Row(Modifier.padding(top = 12.dp, bottom = 2.dp)) {
                            Text(f.label, Modifier.weight(1f), style = MaterialTheme.typography.titleMedium)
                            if (r.fits) Text(metres(r.lengthCm), style = MaterialTheme.typography.headlineSmall)
                        }
                        Text(r.note, style = MaterialTheme.typography.bodyMedium, color = if (r.fits) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.error)
                    }
                }
                Text(
                    "Es un acomodo sencillo con todas las piezas a hilo. Si la tela tiene pelo, un solo sentido o rayas que casar, compra más.",
                    style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
private fun GlossaryTab(app: AppContainer) {
    var q by rememberSaveable { mutableStateOf("") }
    val list = remember(q) {
        app.content.glossary.filter { q.isBlank() || it.term.contains(q.trim(), true) || (it.mexico?.contains(q.trim(), true) == true) || it.definition.contains(q.trim(), true) }
    }
    Column(Modifier.fillMaxSize()) {
        OutlinedTextField(q, { q = it }, Modifier.fillMaxWidth().padding(16.dp, 12.dp), label = { Text("Buscar una palabra") }, singleLine = true)
        LazyColumn(contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 24.dp)) {
            if (list.isEmpty()) item { Text("No está «${q.trim()}». Prueba con otra palabra o búscala más corta.", style = MaterialTheme.typography.bodyLarge) }
            items(list, key = { it.term }) { t ->
                Column(Modifier.padding(vertical = 12.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(t.term, style = MaterialTheme.typography.titleMedium)
                    Text(t.definition, style = MaterialTheme.typography.bodyLarge)
                    t.mexico?.let { Text("En México: $it", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant) }
                }
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            }
        }
    }
}

@Composable
private fun TipsTab(app: AppContainer) {
    LazyColumn(contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 24.dp)) {
        for (cat in app.content.tips) {
            item(key = cat.name) {
                Text(cat.name, Modifier.padding(top = 24.dp, bottom = 4.dp).semantics { heading() }, style = MaterialTheme.typography.headlineSmall)
            }
            items(cat.tips) { tip ->
                Row(Modifier.padding(vertical = 8.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Box(Modifier.padding(top = 10.dp).width(12.dp).height(3.dp).background(MaterialTheme.colorScheme.primary))
                    Text(tip, Modifier.weight(1f), style = MaterialTheme.typography.bodyLarge)
                }
            }
        }
    }
}
