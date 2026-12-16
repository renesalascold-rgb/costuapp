package com.rene.costup.ui.tricks

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Tab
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.rene.costup.AppContainer
import com.rene.costup.pattern.Fabric
import com.rene.costup.pattern.FabricCalculator
import com.rene.costup.pattern.PatternRegistry
import com.rene.costup.ui.common.CostupTopBar
import com.rene.costup.ui.patterns.DEFAULT_SEAM_ALLOWANCE_CM
import com.rene.costup.ui.patterns.DraftState
import com.rene.costup.ui.patterns.Picker
import com.rene.costup.ui.patterns.draftFor
import java.util.Locale

private val tabTitles = listOf("Consumo de tela", "cm ↔ pulgadas", "Glosario", "Trucos")

@Composable
fun TricksScreen(app: AppContainer) {
    var tab by rememberSaveable { mutableIntStateOf(0) }
    Column(Modifier.fillMaxSize()) {
        CostupTopBar("Trucos y calculadoras")
        ScrollableTabRow(selectedTabIndex = tab, edgePadding = 8.dp) {
            tabTitles.forEachIndexed { i, t -> Tab(selected = tab == i, onClick = { tab = i }, text = { Text(t) }) }
        }
        when (tab) {
            0 -> FabricTab(app)
            1 -> ConverterTab()
            2 -> GlossaryTab(app)
            else -> TipsTab(app)
        }
    }
}

private fun parse(s: String): Double? = s.trim().replace(',', '.').toDoubleOrNull()
private fun fmt(v: Double, d: Int = 2) = String.format(Locale.US, "%.${d}f", v)

@Composable
private fun FabricTab(app: AppContainer) {
    val profiles by app.db.profiles().all().collectAsState(initial = emptyList())
    var blockId by remember { mutableStateOf(PatternRegistry.all.first().id) }
    var profileId by remember { mutableStateOf<Long?>(null) }
    var widthText by remember { mutableStateOf("150") }
    var extraText by remember { mutableStateOf("10") }
    val block = PatternRegistry.byId(blockId) ?: PatternRegistry.all.first()
    val profile = profiles.firstOrNull { it.id == profileId } ?: profiles.firstOrNull()
    val width = parse(widthText)
    val extra = parse(extraText)

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text(
            "Calcula la tela a partir de las piezas reales del molde trazado con tus medidas " +
                "(margen de costura de ${fmt(DEFAULT_SEAM_ALLOWANCE_CM, 1)} cm).",
            style = MaterialTheme.typography.bodyMedium,
        )
        Picker("Prenda", PatternRegistry.all, block, { "${it.name} (${it.gender.label.lowercase()})" }) { blockId = it.id }
        Picker("Perfil de medidas", profiles, profile, { it.name }) { profileId = it.id }
        OutlinedTextField(
            value = widthText, onValueChange = { widthText = it },
            label = { Text("Ancho de la tela (cm)") },
            isError = width == null || width < 50 || width > 330,
            supportingText = { Text("Lo común: 90, 115, 140, 150 cm") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            singleLine = true, modifier = Modifier.fillMaxWidth(),
        )
        OutlinedTextField(
            value = extraText, onValueChange = { extraText = it },
            label = { Text("Extra por encogimiento y enderezar (%)") },
            isError = extra == null || extra < 0 || extra > 50,
            supportingText = { Text("Sugerido: 10 %. Cambia según la tela.") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            singleLine = true, modifier = Modifier.fillMaxWidth(),
        )
        val state = remember(block, profile) { draftFor(block, profile, DEFAULT_SEAM_ALLOWANCE_CM) }
        when {
            width == null || width < 50 || width > 330 -> Text("Escribe un ancho de tela entre 50 y 330 cm.", color = MaterialTheme.colorScheme.error)
            extra == null || extra < 0 || extra > 50 -> Text("Escribe un extra entre 0 y 50 %.", color = MaterialTheme.colorScheme.error)
            state is DraftState.NoProfile -> Text("Primero crea un perfil en la sección Medidas.")
            state is DraftState.Missing -> Text("Faltan medidas: " + state.labels.joinToString(", "), color = MaterialTheme.colorScheme.error)
            state is DraftState.Ready -> {
                for (fabric in Fabric.entries) {
                    val pairs = state.pieces.mapNotNull { p -> // Una pieza al doblez son dos mitades de tela.
                        p.cuts[fabric]?.let { p to if (p.onFold) it * 2 else it } }
                    if (pairs.isEmpty()) continue
                    val r = FabricCalculator.estimate(pairs, width!!, extra!!)
                    Card(Modifier.fillMaxWidth()) {
                        Column(Modifier.padding(16.dp)) {
                            Text(fabric.label, style = MaterialTheme.typography.titleMedium)
                            if (r.fits) Text("${fmt(r.lengthCm / 100)} m", style = MaterialTheme.typography.displaySmall)
                            Text(r.note, style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
                Text(
                    "Es una estimación con acomodo simple, con el mismo ancho para todos los materiales. Si la tela tiene pelo, dirección o rayas que casar, compra más.",
                    style = MaterialTheme.typography.bodySmall,
                )
            }
        }
    }
}

@Composable
private fun ConverterTab() {
    var cm by remember { mutableStateOf("") }
    var inch by remember { mutableStateOf("") }
    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("1 pulgada = 2.54 cm (exacto)", style = MaterialTheme.typography.bodyMedium)
        OutlinedTextField(
            value = cm,
            onValueChange = { cm = it; inch = parse(it)?.let { v -> fmt(v / 2.54, 3) } ?: "" },
            label = { Text("Centímetros") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            singleLine = true, modifier = Modifier.fillMaxWidth(),
        )
        OutlinedTextField(
            value = inch,
            onValueChange = { inch = it; cm = parse(it)?.let { v -> fmt(v * 2.54, 2) } ?: "" },
            label = { Text("Pulgadas") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            singleLine = true, modifier = Modifier.fillMaxWidth(),
        )
        Text("Referencias rápidas", style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(top = 8.dp))
        listOf(0.125, 0.25, 0.375, 0.5, 0.625, 1.0).forEach { v ->
            Text("${fmt(v, 3)} in = ${fmt(v * 2.54, 2)} cm")
        }
    }
}

@Composable
private fun GlossaryTab(app: AppContainer) {
    var q by remember { mutableStateOf("") }
    val all = app.content.glossary
    val list = all.filter {
        q.isBlank() || it.term.contains(q, true) || (it.mexico?.contains(q, true) == true) || it.definition.contains(q, true)
    }
    Column(Modifier.fillMaxSize()) {
        OutlinedTextField(
            value = q, onValueChange = { q = it },
            label = { Text("Buscar término") }, singleLine = true,
            modifier = Modifier.fillMaxWidth().padding(16.dp),
        )
        LazyColumn(contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            if (list.isEmpty()) item { Text("Sin resultados para \"$q\".") }
            items(list, key = { it.term }) { t ->
                Column {
                    Text(t.term, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    t.mexico?.let { Text("En México: $it", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.secondary) }
                    Text(t.definition, style = MaterialTheme.typography.bodyMedium)
                }
            }
        }
    }
}

@Composable
private fun TipsTab(app: AppContainer) {
    LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        for (cat in app.content.tips) {
            item(key = cat.name) {
                Text(cat.name, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 8.dp))
            }
            items(cat.tips) { tip ->
                Card(Modifier.fillMaxWidth()) { Text(tip, Modifier.padding(12.dp), style = MaterialTheme.typography.bodyMedium) }
            }
        }
    }
}
