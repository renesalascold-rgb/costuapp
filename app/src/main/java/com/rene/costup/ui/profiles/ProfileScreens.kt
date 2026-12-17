package com.rene.costup.ui.profiles

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshots.SnapshotStateMap
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.rene.costup.AppContainer
import com.rene.costup.data.ProfileEntity
import com.rene.costup.pattern.Gender
import com.rene.costup.pattern.MeasurementGroup
import com.rene.costup.pattern.MeasurementKey
import com.rene.costup.pattern.MeasurementValidator
import com.rene.costup.pattern.MeasurementValidator.FieldResult
import com.rene.costup.pattern.PatternRegistry
import com.rene.costup.ui.common.ActionBar
import com.rene.costup.ui.common.BigButton
import com.rene.costup.ui.common.BigTitle
import com.rene.costup.ui.common.CostupTopBar
import com.rene.costup.ui.common.StitchProgress
import com.rene.costup.ui.common.listed
import com.rene.costup.ui.common.tapeTicks
import com.rene.costup.ui.measure.GuideText
import com.rene.costup.ui.measure.MeasureFigure
import com.rene.costup.ui.measure.MeasureGuideScreen
import com.rene.costup.ui.measure.MeasureRoute
import com.rene.costup.ui.theme.Taller
import kotlinx.coroutines.launch

/** Las personas a las que se les cose. */
@Composable
fun ProfilesScreen(app: AppContainer, onOpen: (Long) -> Unit) {
    val profiles by app.db.profiles().all().collectAsState(initial = null)
    Column(Modifier.fillMaxSize()) {
        BigTitle("Medidas")
        val list = profiles ?: return@Column
        LazyColumn(Modifier.weight(1f), contentPadding = PaddingValues(bottom = 16.dp)) {
            if (list.isEmpty()) item {
                Column(
                    Modifier.padding(top = 12.dp).fillMaxWidth().background(Taller.Tape).tapeTicks().padding(start = 16.dp, end = 16.dp, top = 28.dp, bottom = 20.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Text("Mídete una vez", style = MaterialTheme.typography.headlineMedium, color = Taller.Ink)
                    Text(
                        "Con tus medidas guardadas, cualquier diseño sale a tu talla. La guía te enseña dónde va la cinta, una medida a la vez. Solo necesitas cinta métrica y un listón.",
                        style = MaterialTheme.typography.bodyLarge, color = Taller.Ink,
                    )
                }
            }
            items(list, key = { it.id }) { p -> PersonRow(p, app.prefs.gender) { onOpen(p.id) } }
        }
        Box(Modifier.padding(16.dp, 10.dp)) {
            BigButton(if (list.isEmpty()) "Empezar a medir" else "Medir a alguien más", { onOpen(0L) }, Modifier.fillMaxWidth())
        }
    }
}

@Composable
private fun PersonRow(p: ProfileEntity, section: Gender, onClick: () -> Unit) {
    val m = remember(p) { p.measurements() }
    // No se pregunta para quién es: se habla de la sección que más avanzada tiene con sus medidas.
    val (ready, pending) = remember(p, section) {
        val score = Gender.entries.associateWith { g -> PatternRegistry.of(g).count { b -> b.required.all { it in m } } }
        val g = if (score.values.distinct().size == 1) section else score.maxBy { it.value }.key
        val types = PatternRegistry.types(g).associateWith { t -> PatternRegistry.of(g, t).flatMap { it.required }.distinct().filter { it !in m } }
        types.filter { it.value.isEmpty() }.keys.flatMap { it.labelFor(g).lowercase().split(" y ") } to
            types.filter { it.value.isNotEmpty() }.map { (t, keys) -> "Para ${t.labelFor(g).lowercase()} falta medir: ${listed(keys.map { it.label.substringBefore(" (").lowercase() })}." }
    }
    Column(Modifier.fillMaxWidth().clickable(role = Role.Button, onClick = onClick).padding(horizontal = 16.dp, vertical = 14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Row(verticalAlignment = Alignment.Bottom) {
            Text(p.name, Modifier.weight(1f), style = MaterialTheme.typography.headlineSmall)
            Text("${m.size} de ${MeasurementKey.entries.size}", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        StitchProgress(m.size, MeasurementKey.entries.size, Modifier.padding(vertical = 4.dp))
        if (ready.isNotEmpty()) Text("Ya se le puede hacer: ${listed(ready)}.", style = MaterialTheme.typography.bodyLarge)
        pending.take(2).forEach { Text(it, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant) }
    }
    HorizontalDivider(Modifier.padding(horizontal = 16.dp), color = MaterialTheme.colorScheme.outlineVariant)
}

private val textsSaver = listSaver<SnapshotStateMap<MeasurementKey, String>, String>(
    save = { m -> m.flatMap { listOf(it.key.name, it.value) } },
    restore = { l -> mutableStateMapOf<MeasurementKey, String>().apply { l.chunked(2).forEach { (k, v) -> put(MeasurementKey.valueOf(k), v) } } },
)

/** Medidas de una persona. Desde aquí se abre la guía; [startGuide] la abre de entrada. */
@Composable
fun ProfileEditScreen(app: AppContainer, id: Long, startGuide: String? = null, onDone: () -> Unit) {
    var name by rememberSaveable { mutableStateOf("") }
    val texts = rememberSaveable(saver = textsSaver) { mutableStateMapOf() }
    val errors = remember { mutableStateMapOf<MeasurementKey, String>() }
    var nameError by remember { mutableStateOf<String?>(null) }
    var formError by remember { mutableStateOf<String?>(null) }
    var openGuide by rememberSaveable { mutableStateOf<MeasurementKey?>(null) }
    var loaded by rememberSaveable { mutableStateOf(id == 0L) }
    var guideId by rememberSaveable { mutableStateOf(startGuide) }
    var deleting by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    val scroll = rememberScrollState()

    LaunchedEffect(id) {
        if (!loaded) {
            app.db.profiles().get(id)?.let { p ->
                name = p.name
                p.measurements().forEach { (k, v) -> texts[k] = formatCm(v) }
            }
            loaded = true
        }
    }

    /** Revisa un campo al salir de él. */
    fun check(k: MeasurementKey) {
        when (val r = MeasurementValidator.checkField(k, texts[k].orEmpty())) {
            is FieldResult.Error -> errors[k] = r.message
            else -> errors.remove(k)
        }
    }

    fun save() {
        errors.clear()
        nameError = if (name.isBlank()) "Escribe de quién son las medidas" else null
        val values = mutableMapOf<MeasurementKey, Double>()
        for (k in MeasurementKey.entries) {
            when (val r = MeasurementValidator.checkField(k, texts[k].orEmpty())) {
                is FieldResult.Error -> errors[k] = r.message
                is FieldResult.Ok -> values[k] = r.value
                FieldResult.Empty -> {}
            }
        }
        MeasurementValidator.crossCheck(values).forEach { (k, msg) -> errors[k] = msg }
        if (errors.isNotEmpty() || nameError != null) {
            formError = "Aún no se guarda. Falta corregir: " +
                listed(listOfNotNull(nameError?.let { "nombre" }) + MeasurementKey.entries.filter { it in errors }.map { it.label.substringBefore(" (").lowercase() }) + "."
            if (nameError != null) scope.launch { scroll.animateScrollTo(0) }
            return
        }
        formError = null
        scope.launch {
            val entity = ProfileEntity.from(id, name.trim(), values)
            // Quien se acaba de medir queda como la persona con la que se trazan los moldes.
            if (id == 0L) app.prefs.profileId = app.db.profiles().insert(entity) else app.db.profiles().upsert(entity)
            onDone()
        }
    }

    if (!loaded) return
    val route = MeasureRoute.byId(guideId)
    if (route != null) {
        MeasureGuideScreen(
            route, app.content.measureGuides, texts,
            name = if (id == 0L) name else null,
            onName = { name = it; nameError = null },
            onValue = { k, v -> texts[k] = v; errors.remove(k) },
            onClose = { guideId = null },
            onFinish = { guideId = null; save() },
        )
        return
    }

    Column(Modifier.fillMaxSize().imePadding()) {
        CostupTopBar(if (id == 0L) "Medir a alguien" else name.ifBlank { "Medidas" }, onBack = onDone) {
            if (id != 0L) TextButton(onClick = { deleting = true }) { Text("Borrar") }
        }
        Column(Modifier.weight(1f).verticalScroll(scroll)) {
            formError?.let {
                Text(it, Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.surfaceContainer).padding(16.dp, 12.dp), color = MaterialTheme.colorScheme.error)
            }
            val nErr = nameError
            OutlinedTextField(
                value = name,
                onValueChange = { name = it; nameError = null },
                label = { Text("¿De quién son las medidas?") },
                isError = nErr != null,
                supportingText = if (nErr != null) { { Text(nErr) } } else null,
                singleLine = true,
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words, imeAction = ImeAction.Done),
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
            )
            Title("Medir paso a paso")
            Text(
                "Elige qué vas a hacer. La guía pide solo lo que esa prenda usa.",
                Modifier.padding(horizontal = 16.dp), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            for (g in Gender.entries) {
                Text(g.label, Modifier.padding(start = 16.dp, top = 14.dp, bottom = 6.dp), style = MaterialTheme.typography.titleSmall)
                Row(Modifier.height(IntrinsicSize.Min).padding(horizontal = 16.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    for (r in MeasureRoute.entries.filter { it.gender == g }) {
                        val done = r.keys.count { texts[it].orEmpty().isNotBlank() }
                        Column(
                            Modifier.weight(1f).fillMaxHeight().clip(MaterialTheme.shapes.small).background(Taller.Tape).tapeTicks()
                                .clickable(role = Role.Button) { guideId = r.id }.padding(start = 12.dp, end = 8.dp, top = 20.dp, bottom = 10.dp),
                            verticalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Text(r.label, style = MaterialTheme.typography.titleSmall, color = Taller.Ink)
                            Text(if (done == r.keys.size) "Completo" else "$done de ${r.keys.size}", style = MaterialTheme.typography.bodySmall, color = Taller.Ink)
                        }
                    }
                }
            }
            for (group in MeasurementGroup.entries) {
                Title(group.label)
                for (k in MeasurementKey.entries.filter { it.group == group }) {
                    MeasureRow(
                        k, texts[k].orEmpty(), errors[k], open = openGuide == k,
                        onValue = { texts[k] = it; errors.remove(k); formError = null },
                        onLeave = { check(k) },
                        onInfo = { openGuide = if (openGuide == k) null else k },
                    )
                    if (openGuide == k) app.content.measureGuides[k.id]?.let { g ->
                        MeasureFigure(g.id, "${g.title}: dónde va la cinta", g.view, Modifier.fillMaxWidth().height(240.dp))
                        Column(Modifier.padding(16.dp, 12.dp)) { GuideText(g) }
                    }
                    HorizontalDivider(Modifier.padding(horizontal = 16.dp), color = MaterialTheme.colorScheme.outlineVariant)
                }
            }
            Box(Modifier.height(20.dp))
        }
        ActionBar { BigButton("Guardar medidas", { save() }, Modifier.weight(1f)) }
    }

    if (deleting) AlertDialog(
        onDismissRequest = { deleting = false },
        title = { Text("¿Borrar las medidas de $name?") },
        text = { Text("Se borran sus ${texts.count { it.value.isNotBlank() }} medidas y no se pueden recuperar.") },
        confirmButton = {
            TextButton(onClick = {
                deleting = false
                scope.launch { app.db.profiles().get(id)?.let { app.db.profiles().delete(it) }; onDone() }
            }) { Text("Borrar medidas") }
        },
        dismissButton = { TextButton(onClick = { deleting = false }) { Text("Conservar") } },
    )
}

@Composable
private fun Title(text: String) {
    Text(text, Modifier.padding(start = 16.dp, end = 16.dp, top = 26.dp, bottom = 4.dp).semantics { heading() }, style = MaterialTheme.typography.titleLarge)
}

/** Una medida en un renglón: nombre, ayuda y el número. */
@Composable
private fun MeasureRow(k: MeasurementKey, value: String, error: String?, open: Boolean, onValue: (String) -> Unit, onLeave: () -> Unit, onInfo: () -> Unit) {
    var touched by remember { mutableStateOf(false) }
    Column(Modifier.padding(start = 16.dp, end = 16.dp, top = 6.dp, bottom = 6.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(k.label.substringBefore(" ("), style = MaterialTheme.typography.bodyLarge)
                k.label.substringAfter(" (", "").removeSuffix(")").takeIf { it.isNotBlank() }?.let {
                    Text(it.replaceFirstChar { c -> c.uppercase() }, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            IconButton(onClick = onInfo) {
                Icon(Icons.Filled.Info, contentDescription = (if (open) "Cerrar ayuda de " else "Cómo medir ") + k.label.substringBefore(" (").lowercase(), tint = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            OutlinedTextField(
                value = value, onValueChange = onValue, suffix = { Text("cm") }, isError = error != null, singleLine = true,
                textStyle = MaterialTheme.typography.titleMedium.copy(textAlign = TextAlign.End),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal, imeAction = ImeAction.Next),
                modifier = Modifier.width(118.dp).semantics { contentDescription = k.label + " en centímetros" }
                    .onFocusChanged { if (it.isFocused) touched = true else if (touched) { touched = false; onLeave() } },
            )
        }
        if (error != null) Text(error, Modifier.padding(top = 4.dp).heightIn(min = 20.dp), color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodyMedium)
    }
}

private fun formatCm(v: Double): String = if (v % 1.0 == 0.0) v.toInt().toString() else v.toString()
