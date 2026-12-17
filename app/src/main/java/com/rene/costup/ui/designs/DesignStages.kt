package com.rene.costup.ui.designs

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Checkbox
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import com.rene.costup.AppContainer
import com.rene.costup.content.DesignSheet
import com.rene.costup.content.Tutorial
import com.rene.costup.pattern.Fabric
import com.rene.costup.pattern.FabricCalculator
import com.rene.costup.pattern.GarmentType
import com.rene.costup.pattern.PatternBlock
import com.rene.costup.pattern.RenderPiece
import com.rene.costup.ui.common.Choice
import com.rene.costup.ui.common.Illustration
import com.rene.costup.ui.common.duration
import com.rene.costup.ui.common.listed
import com.rene.costup.ui.common.routeField
import com.rene.costup.ui.patterns.DraftState
import com.rene.costup.ui.patterns.PaperMode
import com.rene.costup.ui.patterns.PatternPreview
import com.rene.costup.ui.patterns.PdfExporter
import com.rene.costup.ui.theme.Taller
import kotlin.math.ceil
import kotlin.math.roundToInt

/** Renglón de la lista de compras. */
class ShopItem(val id: String, val title: String, val detail: String? = null, val problem: Boolean = false)

/** Las tiendas cortan de 10 en 10 cm: siempre se redondea hacia arriba. */
fun metres(lengthCm: Double): String {
    val tenths = ceil(lengthCm / 10.0 - 1e-6).toInt()
    return if (tenths < 10) "${tenths * 10} cm" else "${tenths / 10}" + (if (tenths % 10 == 0) "" else ".${tenths % 10}") + " m"
}

fun shoppingFor(block: PatternBlock, sheet: DesignSheet, amounts: Map<Fabric, FabricCalculator.Result>, width: Int, exact: Boolean): List<ShopItem> {
    val cloth = amounts.map { (f, r) ->
        val what = when (f) {
            Fabric.MAIN -> "tela"
            Fabric.LINING -> if (block.type == GarmentType.TROUSERS) "popelina" else "forro"
            Fabric.INTERFACING -> "entretela"
            Fabric.RIB -> "rib o cárdigan"
        }
        val detail = when (f) {
            Fabric.MAIN -> listed(sheet.fabrics.mapIndexed { i, s -> if (i == 0) s else s.replaceFirstChar { it.lowercase() } }, "o")
            Fabric.LINING -> if (block.type == GarmentType.TROUSERS) "Para las bolsas de los bolsillos" else "Tafeta, satín delgado o popelina ligera"
            Fabric.INTERFACING -> "Ligera, de la que se pega con plancha"
            Fabric.RIB -> "Del mismo color o que combine"
        }
        if (r.fits) ShopItem(f.name, (if (exact) "" else "Cerca de ") + "${metres(r.lengthCm)} de $what", detail)
        else ShopItem(f.name, what.replaceFirstChar { it.uppercase() }, "En $width cm de ancho no cabe. Busca una más ancha.", problem = true)
    }
    return cloth + sheet.notions.map { ShopItem(it, it) } + ShopItem("aguja", "Aguja ${sheet.needle}")
}

@Composable
internal fun SectionTitle(text: String, modifier: Modifier = Modifier) {
    Text(text, modifier.padding(start = 20.dp, end = 20.dp, top = 24.dp, bottom = 4.dp).semantics { heading() }, style = MaterialTheme.typography.titleLarge)
}

@Composable
private fun Muted(text: String, modifier: Modifier = Modifier) {
    Text(text, modifier.padding(horizontal = 20.dp, vertical = 4.dp), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
}

@Composable
private fun Line() = HorizontalDivider(Modifier.padding(horizontal = 20.dp), color = MaterialTheme.colorScheme.outlineVariant)

// ---------- Comprar ----------

fun LazyListScope.buy(items: List<ShopItem>, sheet: DesignSheet, width: Int, bought: Set<String>, onWidth: (Int) -> Unit, onToggle: (String) -> Unit) {
    item(key = "ancho") {
        SectionTitle("Ancho de tu tela, en centímetros")
        Row(Modifier.horizontalScroll(rememberScrollState()).padding(horizontal = 20.dp, vertical = 8.dp), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            listOf(90, 115, 140, 150, 180).forEach { w -> Choice("$w", w == width, { onWidth(w) }) }
        }
    }
    items(items, key = { "compra_" + it.id }) { i ->
        val on = i.id in bought
        Row(
            Modifier.fillMaxWidth().toggleable(on, role = Role.Checkbox) { onToggle(i.id) }.heightIn(min = 56.dp).padding(horizontal = 20.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(14.dp), verticalAlignment = Alignment.CenterVertically,
        ) {
            Checkbox(on, onCheckedChange = null)
            Column(Modifier.weight(1f)) {
                Text(i.title, style = MaterialTheme.typography.titleMedium, color = if (on) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface)
                i.detail?.let {
                    Text(it, style = MaterialTheme.typography.bodyMedium, color = if (i.problem) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
        Line()
    }
    item(key = "evita") {
        Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(
                buildAnnotatedString {
                    withStyle(SpanStyle(fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)) { append("Mejor evita: ") }
                    append(sheet.avoid.replaceFirstChar { it.lowercase() })
                },
                style = MaterialTheme.typography.bodyLarge,
            )
            Text(
                "La cantidad ya trae 10 % de más por si encoge. Si la tela tiene cuadros, rayas o un dibujo con un solo sentido, compra medio metro extra.",
                style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

// ---------- Cortar ----------

fun LazyListScope.cut(
    block: PatternBlock, shown: DraftState.Ready, sample: Boolean, margin: String, marginError: Boolean, paper: PaperMode,
    roll: Pair<Double, Double>?, onMargin: (String) -> Unit, onPaper: (PaperMode) -> Unit,
) {
    if (shown.paper.isNotEmpty()) item(key = "vista") {
        PatternPreview(shown.paper, Modifier.fillMaxWidth().padding(start = 20.dp, end = 20.dp, top = 18.dp, bottom = 6.dp))
        Muted("Pellizca para acercar. Cada cuadro mide 10 cm. La línea continua es el corte; la punteada, la costura.")
    }
    if (!sample && shown.warnings.isNotEmpty()) item(key = "avisos") {
        SectionTitle("Antes de cortar")
        shown.warnings.forEach { w ->
            Row(Modifier.padding(horizontal = 20.dp, vertical = 6.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Box(Modifier.padding(top = 10.dp).width(12.dp).height(3.dp).background(MaterialTheme.colorScheme.primary))
                Text(w, Modifier.weight(1f), style = MaterialTheme.typography.bodyLarge)
            }
        }
    }
    if (shown.paper.isNotEmpty()) {
        item(key = "piezas") { SectionTitle("Qué cortar") }
        itemsIndexed(shown.paper, key = { _, p -> "pieza_" + p.name }) { i, p -> PieceRow(i + 1, p) }
    }
    if (shown.ruler.isNotEmpty()) {
        item(key = "regla") {
            SectionTitle("Con regla, directo en la tela")
            Muted("Son tiras y rectángulos, así que no gastan papel. La medida ya trae su margen.")
        }
        items(shown.ruler, key = { "tira_" + it.name }) { p -> StripRow(p) }
    }
    if (shown.paper.isNotEmpty() && !sample) item(key = "imprimir") {
        SectionTitle("Cómo lo vas a imprimir")
        Row(Modifier.padding(horizontal = 20.dp, vertical = 8.dp), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            PaperMode.entries.forEach { m -> Choice(m.label, paper == m, { onPaper(m) }) }
        }
        Muted(
            if (paper == PaperMode.LETTER) "En tu impresora, para pegar. Cada hoja dice con cuál se une."
            else "Un solo archivo a tamaño real, para una copistería con plóter" +
                (roll?.let { (w, l) -> ". Pídelo en rollo de ${w.roundToInt()} cm: salen ${metres(l)} de largo." } ?: "."),
        )
        OutlinedTextField(
            margin, onMargin, Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 8.dp),
            label = { Text("Margen de costura") }, suffix = { Text("cm") }, isError = marginError, singleLine = true,
            supportingText = { Text(if (marginError) "Escribe un valor entre 0 y 5" else "Los bajos traen su propio margen para el dobladillo") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
        )
    }
    item(key = "metodo") { Muted(block.method, Modifier.padding(top = 16.dp, bottom = 20.dp)) }
}

/** Qué cortar y en qué material. El número es el mismo que en la vista previa. */
@Composable
private fun PieceRow(n: Int, p: RenderPiece) {
    Row(Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 10.dp), horizontalArrangement = Arrangement.spacedBy(14.dp)) {
        Box(Modifier.size(28.dp).clip(CircleShape).background(Taller.Tape), contentAlignment = Alignment.Center) {
            Text("$n", color = Taller.Ink, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
        }
        Column(Modifier.weight(1f)) {
            Text(p.name, style = MaterialTheme.typography.titleMedium)
            Text(
                p.cuts.entries.joinToString(", ") { (f, c) -> "$c en ${f.label.lowercase()}" } + (if (p.onFold) ", al doblez" else "") + (if (p.bias) ", al sesgo" else ""),
                style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
    Line()
}

@Composable
private fun StripRow(p: RenderPiece) {
    Row(Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 10.dp), horizontalArrangement = Arrangement.spacedBy(14.dp)) {
        Column(Modifier.weight(1f)) {
            Text(p.name, style = MaterialTheme.typography.titleMedium)
            Text(p.cutInstruction.replace(" al doblez", ""), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Text(PdfExporter.sizeOf(p) + " cm", style = MaterialTheme.typography.titleMedium)
    }
    Line()
}

// ---------- Coser ----------

fun LazyListScope.sew(app: AppContainer, sheet: DesignSheet, tutorial: Tutorial?, done: Set<Int>, onTechnique: (String) -> Unit) {
    item(key = "repasa") { SectionTitle("Repasa antes") }
    items(sheet.techniques.mapNotNull { app.content.tutorial(it) }, key = { "tecnica_" + it.id }) { t ->
        Row(
            Modifier.fillMaxWidth().clickable(role = Role.Button) { onTechnique(t.id) }.padding(horizontal = 20.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(14.dp), verticalAlignment = Alignment.CenterVertically,
        ) {
            Illustration(t.cover, routeField(t.route), Modifier.width(88.dp).clip(MaterialTheme.shapes.small))
            Column(Modifier.weight(1f)) {
                Text(t.title, style = MaterialTheme.typography.titleMedium)
                Text(duration(t.minutes), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
    if (tutorial != null) {
        item(key = "armar") { SectionTitle("Cómo se arma") }
        itemsIndexed(tutorial.steps, key = { i, _ -> "paso_$i" }) { i, s ->
            Row(Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 10.dp), horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                Box(Modifier.width(28.dp), contentAlignment = Alignment.Center) {
                    if (i in done) Icon(Icons.Filled.Check, contentDescription = "Hecho", Modifier.size(24.dp), tint = MaterialTheme.colorScheme.primary)
                    else Text("${i + 1}", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
                }
                Text(
                    s.text, Modifier.weight(1f), style = MaterialTheme.typography.bodyLarge,
                    color = if (i in done) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface,
                )
            }
        }
        item(key = "fin") { Box(Modifier.height(16.dp)) }
    }
}
