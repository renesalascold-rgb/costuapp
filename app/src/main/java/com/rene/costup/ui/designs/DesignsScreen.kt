package com.rene.costup.ui.designs

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.staggeredgrid.LazyVerticalStaggeredGrid
import androidx.compose.foundation.lazy.staggeredgrid.StaggeredGridCells
import androidx.compose.foundation.lazy.staggeredgrid.StaggeredGridItemSpan
import androidx.compose.foundation.lazy.staggeredgrid.items
import androidx.compose.foundation.lazy.staggeredgrid.rememberLazyStaggeredGridState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.rene.costup.AppContainer
import com.rene.costup.content.DesignSheet
import com.rene.costup.data.ProfileEntity
import com.rene.costup.pattern.GarmentType
import com.rene.costup.pattern.Gender
import com.rene.costup.pattern.PatternBlock
import com.rene.costup.pattern.PatternRegistry
import com.rene.costup.ui.common.Choice
import com.rene.costup.ui.common.GarmentArt
import com.rene.costup.ui.common.StitchedTab
import com.rene.costup.ui.common.fieldOf
import com.rene.costup.ui.common.tapeTicks
import com.rene.costup.ui.common.topstitch
import com.rene.costup.ui.theme.Taller
import com.rene.costup.ui.theme.onField

private const val ALL = "todos"
private const val EASY = "faciles"

/** Catálogo: una colcha de parches, uno por diseño. */
@Composable
fun DesignsScreen(app: AppContainer, onOpen: (String) -> Unit, onNewProfile: () -> Unit) {
    val gender = app.prefs.gender
    var filter by rememberSaveable { mutableStateOf(ALL) }
    var picking by rememberSaveable { mutableStateOf(false) }
    val profiles by app.db.profiles().all().collectAsState(initial = null)
    val sheets = app.content.designs
    val types = remember(gender) { PatternRegistry.types(gender) }
    val shown = remember(gender, filter) {
        PatternRegistry.of(gender).filter {
            when (filter) {
                ALL -> true
                EASY -> sheets[it.id]?.easy == true
                else -> it.type.name == filter
            }
        }
    }

    Column(Modifier.fillMaxSize()) {
        Row(
            Modifier.statusBarsPadding().padding(start = 16.dp, end = 16.dp, top = 4.dp).semantics { heading() },
            horizontalArrangement = Arrangement.spacedBy(22.dp),
        ) {
            Gender.entries.forEach { g ->
                StitchedTab(g.label, g == gender, MaterialTheme.typography.headlineLarge) {
                    app.prefs.gender = g
                    if (filter != ALL && filter != EASY && PatternRegistry.types(g).none { it.name == filter }) filter = ALL
                }
            }
        }
        key(gender) {
            Row(
                Modifier.horizontalScroll(rememberScrollState()).padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Choice("Todos", filter == ALL, { filter = ALL })
                Choice("Fáciles", filter == EASY, { filter = EASY })
                types.forEach { t -> Choice(t.labelFor(gender), filter == t.name, { filter = t.name }) }
            }
        }
        key(gender, filter) {
            LazyVerticalStaggeredGrid(
                columns = StaggeredGridCells.Adaptive(156.dp),
                state = rememberLazyStaggeredGridState(),
                modifier = Modifier.fillMaxSize(),
            ) {
                val list = profiles
                if (list != null) item(key = "medidas") {
                    val active = list.firstOrNull { it.id == app.prefs.profileId } ?: list.firstOrNull()
                    ProfilePatch(active) { if (list.isEmpty()) onNewProfile() else picking = true }
                }
                items(shown, key = { it.id }) { b -> DesignPatch(b, sheets[b.id]) { onOpen(b.id) } }
                item(key = "fin", span = StaggeredGridItemSpan.FullLine) {
                    Text(
                        "${shown.size} diseños. Cada uno se traza con tus medidas.",
                        Modifier.padding(16.dp, 20.dp), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
    }

    if (picking) ProfileSheet(app, profiles.orEmpty(), onNew = { picking = false; onNewProfile() }) { picking = false }
}

/** Parche de cinta métrica: de quién son las medidas, o la invitación a tomarlas. */
@Composable
private fun ProfilePatch(profile: ProfileEntity?, onClick: () -> Unit) {
    Column(
        Modifier.fillMaxWidth().background(Taller.Tape).tapeTicks()
            .clickable(role = Role.Button, onClick = onClick).padding(start = 14.dp, end = 12.dp, top = 24.dp, bottom = 16.dp),
    ) {
        if (profile == null) {
            Text("Toma tus medidas", color = Taller.Ink, style = MaterialTheme.typography.titleLarge)
            Text("Así cada molde sale a tu talla.", Modifier.padding(top = 4.dp), color = Taller.Ink, style = MaterialTheme.typography.bodyMedium)
        } else {
            Text("Con las medidas de", color = Taller.Ink, style = MaterialTheme.typography.bodyMedium)
            Text(profile.name, color = Taller.Ink, style = MaterialTheme.typography.headlineSmall, maxLines = 2, overflow = TextOverflow.Ellipsis)
            Text("Cambiar", Modifier.padding(top = 8.dp), color = Taller.Ink, style = MaterialTheme.typography.labelLarge, textDecoration = TextDecoration.Underline)
        }
    }
}

@Composable
private fun DesignPatch(block: PatternBlock, sheet: DesignSheet?, onClick: () -> Unit) {
    val field = fieldOf(block.id)
    val ink = onField(field)
    // Las prendas de arriba se dibujan de la cadera para arriba y piden un parche más bajo.
    val short = block.type == GarmentType.TOPS || block.type == GarmentType.VESTS || block.type == GarmentType.OUTER
    Box(Modifier.fillMaxWidth().aspectRatio(if (short) 0.74f else 0.62f).background(field).topstitch(ink.copy(alpha = .3f)).clickable(role = Role.Button, onClick = onClick)) {
        Column(Modifier.fillMaxSize().padding(top = 15.dp)) {
            Text(block.name, Modifier.padding(start = 15.dp, end = 12.dp), color = ink, style = MaterialTheme.typography.titleMedium)
            if (sheet != null) Text(sheet.level, Modifier.padding(start = 15.dp, end = 12.dp), color = ink, style = MaterialTheme.typography.bodySmall)
            GarmentArt(block.id, Modifier.weight(1f).fillMaxWidth().padding(top = 4.dp, bottom = if (short) 0.dp else 7.dp))
        }
    }
}
