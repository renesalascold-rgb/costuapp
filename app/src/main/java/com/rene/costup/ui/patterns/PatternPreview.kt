package com.rene.costup.ui.patterns

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.calculateCentroid
import androidx.compose.foundation.gestures.calculatePan
import androidx.compose.foundation.gestures.calculateZoom
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.PointerInputScope
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChanged
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import com.rene.costup.pattern.Pt
import com.rene.costup.pattern.RenderPiece
import com.rene.costup.pattern.RenderPrep
import com.rene.costup.ui.theme.Taller

/** Vista previa con zoom (pellizcar) y desplazamiento (arrastrar). */
@Composable
fun PatternPreview(pieces: List<RenderPiece>, modifier: Modifier = Modifier) {
    val arranged = remember(pieces) { RenderPrep.arrangeColumns(pieces, gapCm = 4.0) }
    val bounds = remember(arranged) { RenderPrep.boundsOf(arranged) }
    var zoom by remember(pieces) { mutableFloatStateOf(1f) }
    var pan by remember(pieces) { mutableStateOf(Offset.Zero) }
    val measurer = rememberTextMeasurer()
    val base = MaterialTheme.typography.labelSmall
    val nameStyle = base.copy(fontWeight = FontWeight.Bold, color = Taller.Ink)
    val numberStyle = base.copy(fontWeight = FontWeight.Bold, color = Taller.Ink)

    Box(
        modifier
            // La altura sigue la proporción de las piezas, sin dejar huecos.
            .aspectRatio((bounds.width / bounds.height).toFloat().coerceIn(0.7f, 1.8f))
            .clip(MaterialTheme.shapes.medium)
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, MaterialTheme.shapes.medium)
            .background(Taller.Paper)
            .semantics { contentDescription = "Vista previa del molde: " + pieces.joinToString { it.name } }
            .pointerInput(pieces) { zoomAndPan(zoomed = { zoom > 1.01f }) { c, p, z ->
                val next = (zoom * z).coerceIn(1f, 14f)
                // El punto bajo los dedos se queda quieto al acercar.
                pan = if (next == 1f) Offset.Zero else c - (c - pan) * (next / zoom) + p
                zoom = next
            } },
    ) {
        Canvas(Modifier.fillMaxSize()) {
            val margin = 14.dp.toPx()
            val fit = minOf((size.width - 2 * margin) / bounds.width.toFloat(), (size.height - 2 * margin) / bounds.height.toFloat())
            val k = fit * zoom
            val x0 = (size.width - bounds.width.toFloat() * fit) / 2 * zoom + pan.x
            val y0 = (size.height - bounds.height.toFloat() * fit) / 2 * zoom + pan.y
            fun o(p: Pt) = Offset(x0 + (p.x - bounds.minX).toFloat() * k, y0 + (p.y - bounds.minY).toFloat() * k)
            fun path(points: List<Pt>, close: Boolean): Path = Path().apply {
                points.forEachIndexed { i, p -> o(p).let { if (i == 0) moveTo(it.x, it.y) else lineTo(it.x, it.y) } }
                if (close) close()
            }
            val px = 1.dp.toPx()
            // Papel cuadriculado: 10 cm por cuadro
            val grid = Color(0xFFEFE4E2)
            val step = 10f * k
            var gx = x0 % step
            while (gx < size.width) { drawLine(grid, Offset(gx, 0f), Offset(gx, size.height), px); gx += step }
            var gy = y0 % step
            while (gy < size.height) { drawLine(grid, Offset(0f, gy), Offset(size.width, gy), px); gy += step }

            val dash = PathEffect.dashPathEffect(floatArrayOf(5 * px, 3 * px))
            val ref = PathEffect.dashPathEffect(floatArrayOf(9 * px, 2 * px, px, 2 * px))
            for (p in arranged) {
                val cut = path(p.cutLine, true)
                drawPath(cut, Taller.PaperPiece)
                drawPath(cut, Taller.Ink, style = Stroke(1.4f * px))
                drawPath(path(p.sewLine, true), Taller.Red, style = Stroke(px, pathEffect = dash))
                p.guides.forEach { drawPath(path(it.points, false), Taller.Navy, style = Stroke(px, pathEffect = ref)) }
                p.darts.forEach { drawPath(path(it, false), Taller.Ink, style = Stroke(1.2f * px)) }
                for (f in p.pleats) {
                    val a = o(f.from); val b = o(f.to); val h = (f.length * k).toFloat()
                    drawRect(Taller.Tape.copy(alpha = .7f), a, Size(b.x - a.x, h))
                    drawLine(Taller.Ink, a, a + Offset(0f, h), 1.2f * px)
                    drawLine(Taller.Ink, b, b + Offset(0f, h), 1.2f * px)
                }
                p.notches.forEach { (a, b) -> drawLine(Taller.Ink, o(a), o(b), 1.6f * px) }
                p.marks.forEach { drawCircle(Taller.Ink, maxOf(0.7f * k, 1.5f * px), o(it.at), style = Stroke(1.2f * px)) }
                drawLine(Taller.Ink, o(p.grain.first), o(p.grain.second), px)
                drawCircle(Taller.Ink, 2 * px, o(p.grain.first)); drawCircle(Taller.Ink, 2 * px, o(p.grain.second))

                val l = o(p.labelAt)
                val n = measurer.measure("${pieces.indexOfFirst { it.name == p.name } + 1}", numberStyle)
                val rad = 10 * px
                val c = l + Offset(rad, -rad / 2)
                drawCircle(Taller.Tape, rad, c)
                drawText(n, topLeft = c - Offset(n.size.width / 2f, n.size.height / 2f))
                val name = measurer.measure(p.name, nameStyle)
                if (c.x + rad + 6 * px + name.size.width < o(Pt(p.bounds.maxX, 0.0)).x) {
                    drawText(name, topLeft = Offset(c.x + rad + 4 * px, c.y - name.size.height / 2f))
                }
            }
        }
        if (zoom > 1.01f) {
            Button(
                onClick = { zoom = 1f; pan = Offset.Zero },
                modifier = Modifier.align(Alignment.BottomEnd).padding(8.dp).heightIn(min = 48.dp),
                shape = MaterialTheme.shapes.medium, colors = ButtonDefaults.buttonColors(Taller.Ink, Color.White),
            ) { Text("Ver completo") }
        }
    }
}

/**
 * Pellizcar siempre acerca. Con un solo dedo se arrastra el molde únicamente si ya está acercado;
 * si no, el gesto se deja pasar para que la pantalla siga bajando.
 */
private suspend fun PointerInputScope.zoomAndPan(zoomed: () -> Boolean, onGesture: (Offset, Offset, Float) -> Unit) {
    awaitEachGesture {
        awaitFirstDown(requireUnconsumed = false)
        do {
            val e = awaitPointerEvent()
            if (e.changes.count { it.pressed } >= 2 || zoomed()) {
                val z = e.calculateZoom(); val p = e.calculatePan()
                if (z != 1f || p != Offset.Zero) {
                    onGesture(e.calculateCentroid(useCurrent = false), p, z)
                    e.changes.forEach { if (it.positionChanged()) it.consume() }
                }
            }
        } while (e.changes.any { it.pressed })
    }
}
