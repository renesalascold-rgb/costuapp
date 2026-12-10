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
import com.rene.costup.ui.common.BodyDiagram
import com.rene.costup.ui.common.CostupTopBar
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
            icon = { Icon(Icons.Filled.Add, contentDescription = null) },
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

@Composable
fun ProfileEditScreen(app: AppContainer, id: Long, onDone: () -> Unit) {
    var name by remember { mutableStateOf("") }
    val texts = remember { mutableStateMapOf<MeasurementKey, String>() }
    val errors = remember { mutableStateMapOf<MeasurementKey, String>() }
    var nameError by remember { mutableStateOf<String?>(null) }
    var formError by remember { mutableStateOf<String?>(null) }
    var openGuide by remember { mutableStateOf<MeasurementKey?>(null) }
    var loaded by remember { mutableStateOf(id == 0L) }
    val scope = rememberCoroutineScope()

    LaunchedEffect(id) {
        if (id != 0L) {
            app.db.profiles().get(id)?.let { p ->
                name = p.name
                p.measurements().forEach { (k, v) -> texts[k] = formatCm(v) }
            }
            loaded = true
        }
    }

    fun save() {
        errors.clear()
        nameError = if (name.isBlank()) "Escribe un nombre" else null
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
            formError = "No se guardó: revisa los campos marcados en rojo."
            return
        }
        formError = null
        scope.launch {
            val entity = ProfileEntity.from(id, name.trim(), values)
            if (id == 0L) app.db.profiles().insert(entity) else app.db.profiles().upsert(entity)
            onDone()
        }
    }

    Column(Modifier.fillMaxSize()) {
        CostupTopBar(if (id == 0L) "Nuevo perfil" else "Editar perfil", onBack = onDone)
        if (!loaded) return@Column
        Column(
            Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            val nErr = nameError
            OutlinedTextField(
                value = name,
                onValueChange = { name = it; nameError = null },
                label = { Text("Nombre") },
                isError = nameError != null,
                supportingText = if (nErr != null) { { Text(nErr) } } else null,
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
            )
            Text("Medidas en centímetros. Toca ⓘ para ver cómo tomar cada una.", style = MaterialTheme.typography.bodySmall)
            for (k in MeasurementKey.entries) {
                val err = errors[k]
                Row(verticalAlignment = Alignment.CenterVertically) {
                    OutlinedTextField(
                        value = texts[k].orEmpty(),
                        onValueChange = { texts[k] = it; errors.remove(k) },
                        label = { Text(k.label + " (cm)") },
                        isError = err != null,
                        supportingText = if (err != null) { { Text(err) } } else null,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier.weight(1f),
                    )
                    IconButton(onClick = { openGuide = if (openGuide == k) null else k }) {
                        Icon(Icons.Filled.Info, contentDescription = "Cómo medir ${k.label}")
                    }
                }
                if (openGuide == k) {
                    val guide = app.content.measureGuides[k.id]
                    Card(Modifier.fillMaxWidth()) {
                        Column(Modifier.padding(12.dp)) {
                            BodyDiagram(guide?.diagram ?: k.id)
                            Text(guide?.how ?: "Sin guía.", style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(top = 8.dp))
                        }
                    }
                }
            }
            formError?.let { Text(it, color = MaterialTheme.colorScheme.error) }
            Button(onClick = { save() }, modifier = Modifier.fillMaxWidth().padding(top = 8.dp)) {
                Text("Guardar perfil")
            }
        }
    }
}

internal fun formatCm(v: Double): String =
    if (v % 1.0 == 0.0) v.toInt().toString() else v.toString()
