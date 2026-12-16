package com.rene.costup.ui.tutorials

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.rene.costup.AppContainer
import com.rene.costup.data.TutorialProgressEntity
import com.rene.costup.ui.common.CostupTopBar
import com.rene.costup.ui.common.Illustration
import kotlinx.coroutines.launch

@Composable
fun TutorialsScreen(app: AppContainer, onOpen: (String) -> Unit) {
    val progress by app.db.progress().all().collectAsState(initial = emptyList())
    val byId = progress.associateBy { it.tutorialId }
    val content = app.content
    Column(Modifier.fillMaxSize()) {
        CostupTopBar("Tutoriales")
        LazyColumn(
            Modifier.fillMaxSize(),
            contentPadding = androidx.compose.foundation.layout.PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            for (route in content.routes) {
                val list = content.tutorials.filter { it.route == route.id }
                if (list.isEmpty()) continue
                item(key = "r_" + route.id) {
                    val done = list.count { byId[it.id]?.completed == true }
                    Column(Modifier.padding(top = 8.dp)) {
                        Text(route.name, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                        if (route.description.isNotBlank()) Text(route.description, style = MaterialTheme.typography.bodyMedium)
                        Text("$done de ${list.size} completados", style = MaterialTheme.typography.labelMedium)
                        LinearProgressIndicator(
                            progress = { if (list.isEmpty()) 0f else done / list.size.toFloat() },
                            modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
                            trackColor = MaterialTheme.colorScheme.outlineVariant,
                            drawStopIndicator = {},
                        )
                    }
                }
                items(list, key = { it.id }) { t ->
                    val p = byId[t.id]
                    Card(
                        Modifier.fillMaxWidth().clickable { onOpen(t.id) },
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
                    ) {
                        Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f)) {
                                Text(t.title, style = MaterialTheme.typography.titleMedium)
                                val steps = p?.stepSet()?.size ?: 0
                                Text(
                                    "${t.level}, ${duration(t.minutes)}. $steps de ${t.steps.size} pasos",
                                    style = MaterialTheme.typography.bodySmall,
                                )
                            }
                            if (p?.completed == true) {
                                Icon(Icons.Filled.CheckCircle, contentDescription = "Completado", tint = MaterialTheme.colorScheme.primary)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun TutorialDetailScreen(app: AppContainer, id: String, onBack: () -> Unit) {
    val t = app.content.tutorials.firstOrNull { it.id == id }
    val all by app.db.progress().all().collectAsState(initial = emptyList())
    val p = all.firstOrNull { it.tutorialId == id } ?: TutorialProgressEntity(id)
    val scope = rememberCoroutineScope()

    fun save(steps: Set<Int>, completed: Boolean) {
        scope.launch {
            app.db.progress().upsert(TutorialProgressEntity(id, steps.sorted().joinToString(","), completed))
        }
    }

    Column(Modifier.fillMaxSize()) {
        CostupTopBar(t?.title ?: "Tutorial", onBack = onBack)
        if (t == null) {
            Text("No se encontró este tutorial.", Modifier.padding(16.dp))
            return@Column
        }
        val done = p.stepSet()
        LazyColumn(
            Modifier.fillMaxSize(),
            contentPadding = androidx.compose.foundation.layout.PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item {
                Text("Nivel ${t.level.lowercase()}. Tiempo estimado: ${duration(t.minutes)}.", style = MaterialTheme.typography.bodyMedium)
                if (t.materials.isNotEmpty()) {
                    Spacer(Modifier.height(8.dp))
                    Text("Materiales", style = MaterialTheme.typography.titleMedium)
                    t.materials.forEach { Text("• $it", style = MaterialTheme.typography.bodyMedium) }
                }
            }
            items(t.steps.size) { i ->
                val step = t.steps[i]
                Card(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(12.dp)) {
                        Illustration(step.illustration, description = "Ilustración del paso ${i + 1}")
                        Row(verticalAlignment = Alignment.Top, modifier = Modifier.padding(top = 8.dp)) {
                            Checkbox(
                                checked = i in done,
                                onCheckedChange = { c -> save(if (c) done + i else done - i, p.completed) },
                            )
                            Column(Modifier.weight(1f).padding(top = 12.dp)) {
                                Text("Paso ${i + 1}", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                                Text(step.text, style = MaterialTheme.typography.bodyLarge)
                            }
                        }
                    }
                }
            }
            item {
                HorizontalDivider()
                Row(
                    Modifier.fillMaxWidth().clickable { save(done, !p.completed) }.padding(vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Checkbox(checked = p.completed, onCheckedChange = { save(done, it) })
                    Text("Tutorial completado", style = MaterialTheme.typography.titleMedium)
                }
            }
        }
    }
}

private fun duration(min: Int): String = when {
    min < 90 -> "$min min"
    min % 60 == 0 -> "${min / 60} h"
    else -> "${min / 60} h ${min % 60} min"
}
