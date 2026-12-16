package com.rene.costup.ui.profiles

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.ExtendedFloatingActionButton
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
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.rene.costup.AppContainer
import com.rene.costup.data.ProfileEntity
import com.rene.costup.pattern.MeasurementKey
import com.rene.costup.pattern.MeasurementValidator
import com.rene.costup.pattern.MeasurementValidator.FieldResult
import com.rene.costup.ui.common.CostupTopBar
import com.rene.costup.ui.measure.GuideText
import com.rene.costup.ui.measure.MeasureFigure
import com.rene.costup.ui.measure.MeasureGuideScreen
import com.rene.costup.ui.measure.MeasureRoute
import com.rene.costup.pattern.Gender
import com.rene.costup.pattern.MeasurementGroup
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.snapshots.SnapshotStateMap
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.input.ImeAction
import kotlinx.coroutines.launch

@Composable
fun ProfilesScreen(app: AppContainer, onOpen: (Long) -> Unit) {
    val profiles by app.db.profiles().all().collectAsState(initial = emptyList())
    var toDelete by remember { mutableStateOf<ProfileEntity?>(null) }
    val scope = rememberCoroutineScope()

    Box(Modifier.fillMaxSize()) {
        Column(Modifier.fillMaxSize()) {
            CostupTopBar("Perfiles de medidas")
            if (profiles.isEmpty()) {
                Column(Modifier.padding(24.dp)) {
                    Text("Aún no hay perfiles.", style = MaterialTheme.typography.titleMedium)
                    Text("Crea uno con tus medidas (o las de otra persona) para trazar moldes a su medida.")
                }
            }
            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                items(profiles, key = { it.id }) { p ->
                    Card(Modifier.fillMaxWidth().clickable { onOpen(p.id) }) {
                        Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f)) {
                                Text(p.name, style = MaterialTheme.typography.titleMedium)
                                val n = p.measurements().size
                                Text("$n de ${MeasurementKey.entries.size} medidas", style = MaterialTheme.typography.bodySmall)
                            }
                            IconButton(onClick = { toDelete = p }) {
                                Icon(Icons.Filled.Delete, contentDescription = "Borrar ${p.name}")
                            }
                        }
                    }
                }
            }
        }
        ExtendedFloatingActionButton(
            onClick = { onOpen(0L) },
            icon = { Icon(Icons.Filled.Add, contentDescription = "Nuevo perfil") },
            text = { Text("Nuevo perfil") },
            modifier = Modifier.align(Alignment.BottomEnd).padding(16.dp),
        )
    }

    toDelete?.let { p ->
        AlertDialog(
            onDismissRequest = { toDelete = null },
            title = { Text("¿Borrar el perfil \"${p.name}\"?") },
            text = { Text("Se borrarán sus medidas. Esta acción no se puede deshacer.") },
            confirmButton = {
                TextButton(onClick = {
                    scope.launch { app.db.profiles().delete(p) }
                    toDelete = null
                }) { Text("Borrar \"${p.name}\"") }
            },
            dismissButton = { TextButton(onClick = { toDelete = null }) { Text("Conservar") } },
        )
    }
}

private val textsSaver = listSaver<SnapshotStateMap<MeasurementKey, String>, String>(
    save = { m -> m.flatMap { listOf(it.key.name, it.value) } },
    restore = { l -> mutableStateMapOf<MeasurementKey, String>().apply { l.chunked(2).forEach { (k, v) -> put(MeasurementKey.valueOf(k), v) } } },
)

/** Formulario del perfil. Desde aquí se abre la guía; [startGuide] la abre de entrada. */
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
                (listOfNotNull(nameError?.let { "nombre" }) + MeasurementKey.entries.filter { it in errors }.map { it.label.substringBefore(" (").lowercase() }).joinToString(", ") + "."
            if (nameError != null) scope.launch { scroll.animateScrollTo(0) }
            return
        }
        formError = null
        scope.launch {
            val entity = ProfileEntity.from(id, name.trim(), values)
            if (id == 0L) app.db.profiles().insert(entity) else app.db.profiles().upsert(entity)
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
        CostupTopBar(if (id == 0L) "Nuevo perfil" else "Editar perfil", onBack = onDone)
        Column(
            Modifier.weight(1f).verticalScroll(scroll).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            formError?.let {
                Text(
                    it, Modifier.fillMaxWidth().clip(MaterialTheme.shapes.small)
                        .background(MaterialTheme.colorScheme.surfaceContainer).padding(12.dp),
                    color = MaterialTheme.colorScheme.error,
                )
            }
            val nErr = nameError
            OutlinedTextField(
                value = name,
                onValueChange = { name = it; nameError = null },
                label = { Text("Nombre") },
                isError = nErr != null,
                supportingText = if (nErr != null) { { Text(nErr) } } else null,
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
            )
            Text("Medir paso a paso", style = MaterialTheme.typography.titleLarge, modifier = Modifier.padding(top = 8.dp))
            Text("La guía te enseña dónde va la cinta y anota cada medida.", color = MaterialTheme.colorScheme.onSurfaceVariant)
            for (g in Gender.entries) {
                Text(g.label, style = MaterialTheme.typography.titleSmall)
                Row(Modifier.height(IntrinsicSize.Min), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    for (r in MeasureRoute.entries.filter { it.gender == g }) {
                        val done = r.keys.count { texts[it].orEmpty().isNotBlank() }
                        Column(
                            Modifier.weight(1f).fillMaxHeight().clip(MaterialTheme.shapes.medium).background(MaterialTheme.colorScheme.primaryContainer)
                                .clickable(role = Role.Button) { guideId = r.id }.padding(12.dp),
                            verticalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Text(r.label, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onPrimaryContainer)
                            Text("$done de ${r.keys.size}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onPrimaryContainer)
                        }
                    }
                }
            }
            for (group in MeasurementGroup.entries) {
                Text(group.label, style = MaterialTheme.typography.titleLarge, modifier = Modifier.padding(top = 12.dp))
                for (k in MeasurementKey.entries.filter { it.group == group }) {
                    val err = errors[k]
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        var touched by remember { mutableStateOf(false) }
                        OutlinedTextField(
                            value = texts[k].orEmpty(),
                            onValueChange = { texts[k] = it; errors.remove(k); formError = null },
                            label = { Text(k.label) },
                            suffix = { Text("cm") },
                            isError = err != null,
                            supportingText = if (err != null) { { Text(err) } } else null,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal, imeAction = ImeAction.Next),
                            singleLine = true,
                            modifier = Modifier.weight(1f).onFocusChanged {
                                if (it.isFocused) touched = true else if (touched) { touched = false; check(k) }
                            },
                        )
                        IconButton(onClick = { openGuide = if (openGuide == k) null else k }) {
                            Icon(Icons.Filled.Info, contentDescription = "Cómo medir ${k.label}", tint = MaterialTheme.colorScheme.primary)
                        }
                    }
                    if (openGuide == k) {
                        app.content.measureGuides[k.id]?.let { g ->
                            Column(Modifier.clip(MaterialTheme.shapes.medium)) {
                                MeasureFigure(g.id, "${g.title}: dónde va la cinta", g.view, Modifier.fillMaxWidth().height(240.dp))
                                Column(Modifier.padding(vertical = 12.dp)) { GuideText(g) }
                            }
                        }
                    }
                }
            }
        }
        Button(onClick = { save() }, modifier = Modifier.fillMaxWidth().padding(16.dp, 8.dp).heightIn(min = 52.dp)) {
            Text("Guardar perfil")
        }
    }
}

internal fun formatCm(v: Double): String =
    if (v % 1.0 == 0.0) v.toInt().toString() else v.toString()
