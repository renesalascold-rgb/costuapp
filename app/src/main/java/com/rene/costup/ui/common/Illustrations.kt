package com.rene.costup.ui.common

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

/*
 * Ilustraciones vectoriales dibujadas a mano en código (sin fotos ni recursos externos).
 * Cada ilustración se dibuja en un lienzo lógico de 200 × 140 unidades y se escala.
 * Los tutoriales en assets/tutoriales.json eligen la ilustración con el campo "ilustracion".
 */

private val Ink = Color(0xFF3E2723)
private val Fabric = Color(0xFFE8D5C4)
private val Fabric2 = Color(0xFFD7B99F)
private val Thread = Color(0xFFC0392B)
private val Metal = Color(0xFF90A4AE)
private val Paper = Color(0xFFFFF8E1)

private class Pen(val scope: DrawScope, val k: Float, val ox: Float, val oy: Float) {
    fun o(x: Float, y: Float) = Offset(ox + x * k, oy + y * k)

    fun line(x1: Float, y1: Float, x2: Float, y2: Float, c: Color = Ink, w: Float = 2f, dash: Boolean = false) {
        scope.drawLine(
            c, o(x1, y1), o(x2, y2), strokeWidth = w * k, cap = StrokeCap.Round,
            pathEffect = if (dash) PathEffect.dashPathEffect(floatArrayOf(6 * k, 4 * k)) else null,
        )
    }

    fun rect(x: Float, y: Float, w: Float, h: Float, fill: Color? = null, stroke: Color? = Ink, sw: Float = 2f) {
        if (fill != null) scope.drawRect(fill, o(x, y), Size(w * k, h * k))
        if (stroke != null) scope.drawRect(stroke, o(x, y), Size(w * k, h * k), style = Stroke(sw * k))
    }

    fun circle(x: Float, y: Float, r: Float, fill: Color? = null, stroke: Color? = Ink, sw: Float = 2f) {
        if (fill != null) scope.drawCircle(fill, r * k, o(x, y))
        if (stroke != null) scope.drawCircle(stroke, r * k, o(x, y), style = Stroke(sw * k))
    }

    fun poly(vararg xy: Float, fill: Color? = null, stroke: Color? = Ink, sw: Float = 2f, close: Boolean = true, dash: Boolean = false) {
        val p = Path()
        p.moveTo(o(xy[0], xy[1]).x, o(xy[0], xy[1]).y)
        var i = 2
        while (i < xy.size) { val q = o(xy[i], xy[i + 1]); p.lineTo(q.x, q.y); i += 2 }
        if (close) p.close()
        if (fill != null) scope.drawPath(p, fill)
        if (stroke != null) scope.drawPath(
            p, stroke,
            style = Stroke(sw * k, cap = StrokeCap.Round, pathEffect = if (dash) PathEffect.dashPathEffect(floatArrayOf(6 * k, 4 * k)) else null),
        )
    }

    fun curve(x1: Float, y1: Float, cx: Float, cy: Float, x2: Float, y2: Float, c: Color = Thread, w: Float = 2f) {
        val p = Path()
        val a = o(x1, y1); val q = o(cx, cy); val b = o(x2, y2)
        p.moveTo(a.x, a.y); p.quadraticBezierTo(q.x, q.y, b.x, b.y)
        scope.drawPath(p, c, style = Stroke(w * k, cap = StrokeCap.Round))
    }

    fun arrow(x1: Float, y1: Float, x2: Float, y2: Float, c: Color = Thread, w: Float = 2f) {
        line(x1, y1, x2, y2, c, w)
        val ang = kotlin.math.atan2(y2 - y1, x2 - x1)
        val s = 7f
        line(x2, y2, x2 - s * cos(ang - 0.5f), y2 - s * sin(ang - 0.5f), c, w)
        line(x2, y2, x2 - s * cos(ang + 0.5f), y2 - s * sin(ang + 0.5f), c, w)
    }

    /** Tela: rectángulo con borde. */
    fun fabric(x: Float, y: Float, w: Float, h: Float, c: Color = Fabric) = rect(x, y, w, h, fill = c, stroke = Ink, sw = 1.5f)

    /** Puntadas rectas discontinuas a lo largo de una línea. */
    fun stitches(x1: Float, y1: Float, x2: Float, y2: Float, n: Int = 8, c: Color = Thread) {
        for (i in 0 until n) {
            val t1 = i / n.toFloat(); val t2 = (i + 0.6f) / n
            line(x1 + (x2 - x1) * t1, y1 + (y2 - y1) * t1, x1 + (x2 - x1) * t2, y1 + (y2 - y1) * t2, c, 2.5f)
        }
    }

    fun needle(x: Float, y: Float, len: Float = 40f) {
        line(x, y, x, y + len, Metal, 3f)
        circle(x, y + 6, 1.5f, fill = Color.White, stroke = Ink, sw = 1f)
    }

    fun iron(x: Float, y: Float) {
        poly(x, y + 30, x + 70, y + 30, x + 60, y + 10, x + 20, y + 5, fill = Metal)
        poly(x + 25, y + 5, x + 30, y - 10, x + 60, y - 10, x + 58, y + 8, fill = null)
    }
}

@Composable
fun Illustration(id: String, modifier: Modifier = Modifier, description: String = "Ilustración del paso") {
    Canvas(
        modifier
            .fillMaxWidth()
            .aspectRatio(200f / 140f)
            .semantics { contentDescription = description },
    ) {
        val k = min(size.width / 200f, size.height / 140f)
        val pen = Pen(this, k, (size.width - 200f * k) / 2, (size.height - 140f * k) / 2)
        drawRect(Paper)
        pen.drawIllustration(id)
    }
}

private fun Pen.drawIllustration(id: String) {
    when (id) {
        "maquina" -> {
            rect(20f, 95f, 160f, 20f, fill = Fabric2)
            poly(30f, 95f, 30f, 35f, 150f, 35f, 150f, 55f, 60f, 55f, 60f, 95f, fill = Color.White)
            rect(140f, 55f, 12f, 30f, fill = Color.White)
            needle(146f, 85f, 12f)
            circle(170f, 45f, 12f, fill = Metal)
            line(60f, 25f, 60f, 35f); circle(60f, 22f, 4f, fill = Thread, stroke = Ink)
        }
        "carrete" -> {
            rect(30f, 60f, 140f, 50f, fill = Color.White)
            line(60f, 60f, 60f, 30f, Metal, 4f)
            rect(48f, 35f, 24f, 22f, fill = Thread, stroke = Ink)
            arrow(72f, 40f, 120f, 40f)
            arrow(120f, 40f, 120f, 80f)
            circle(120f, 40f, 4f, fill = Metal)
        }
        "enhebrado" -> {
            rect(30f, 30f, 130f, 30f, fill = Color.White)
            rect(130f, 60f, 20f, 45f, fill = Color.White)
            circle(55f, 25f, 4f, fill = Thread)
            // recorrido: guía → baja por el canal → tensión → sube al tira-hilo → baja a la aguja
            arrow(55f, 25f, 100f, 25f)
            arrow(100f, 25f, 100f, 90f)
            circle(100f, 90f, 6f, fill = Metal)
            arrow(108f, 90f, 115f, 40f)
            rect(110f, 32f, 12f, 8f, fill = Metal) // tira-hilo
            arrow(120f, 42f, 140f, 105f)
            needle(140f, 100f, 25f)
        }
        "aguja_enhebrar" -> {
            line(100f, 10f, 100f, 130f, Metal, 8f)
            poly(96f, 70f, 104f, 70f, 104f, 90f, 96f, 90f, fill = Color.White, stroke = Ink, sw = 1.5f)
            arrow(40f, 80f, 98f, 80f)
            line(104f, 80f, 160f, 80f, Thread, 2f)
            line(30f, 120f, 70f, 120f, Ink, 1.5f, dash = true)
        }
        "canilla_devanar" -> {
            rect(20f, 40f, 160f, 60f, fill = Color.White)
            line(140f, 40f, 140f, 20f, Metal, 4f)
            circle(140f, 30f, 10f, fill = Fabric2)
            circle(140f, 30f, 4f, fill = Thread, stroke = null)
            line(50f, 40f, 50f, 15f, Metal, 4f)
            rect(40f, 18f, 20f, 18f, fill = Thread)
            curve(60f, 25f, 100f, 5f, 130f, 30f)
            arrow(155f, 30f, 165f, 18f, Ink)
        }
        "canilla_colocar" -> {
            rect(30f, 30f, 140f, 80f, fill = Metal)
            circle(100f, 70f, 28f, fill = Color.White)
            circle(100f, 70f, 18f, fill = Thread, stroke = Ink)
            circle(100f, 70f, 5f, fill = Color.White)
            curve(100f, 52f, 140f, 40f, 150f, 70f)
            arrow(70f, 95f, 60f, 70f, Ink)
        }
        "subir_hilo_canilla" -> {
            rect(30f, 80f, 140f, 30f, fill = Metal)
            needle(100f, 30f, 50f)
            line(100f, 10f, 100f, 30f, Thread)
            curve(100f, 82f, 120f, 110f, 140f, 82f)
            line(140f, 82f, 170f, 60f, Thread)
            line(100f, 82f, 170f, 50f, Thread)
            circle(100f, 95f, 8f, fill = Fabric2)
        }
        "tension" -> {
            fabric(10f, 30f, 85f, 20f); fabric(10f, 50f, 85f, 20f, Fabric2)
            for (i in 0..3) { curve(15f + i * 20, 50f, 25f + i * 20, 40f, 35f + i * 20, 50f); curve(15f + i * 20, 50f, 25f + i * 20, 60f, 35f + i * 20, 50f, Ink) }
            fabric(105f, 30f, 85f, 20f); fabric(105f, 50f, 85f, 20f, Fabric2)
            line(110f, 30f, 185f, 30f, Thread, 3f)
            for (i in 0..3) line(115f + i * 20, 30f, 115f + i * 20, 70f, Ink, 1.5f)
            line(20f, 110f, 80f, 110f, Color(0xFF2E7D32), 4f)
            line(120f, 100f, 170f, 120f, Thread, 4f); line(120f, 120f, 170f, 100f, Thread, 4f)
        }
        "nudo" -> {
            line(30f, 70f, 120f, 70f, Thread, 3f)
            circle(130f, 70f, 10f, fill = null, stroke = Thread, sw = 3f)
            circle(130f, 70f, 4f, fill = Thread, stroke = null)
            needle(30f, 40f, 60f)
        }
        "hilvan" -> {
            fabric(15f, 40f, 170f, 60f)
            stitches(25f, 70f, 175f, 70f, 7)
            line(25f, 78f, 175f, 78f, Ink, 1f, dash = true)
        }
        "punto_atras" -> {
            fabric(15f, 40f, 170f, 60f)
            for (i in 0 until 6) line(25f + i * 25, 70f, 47f + i * 25, 70f, Thread, 3f)
            arrow(160f, 55f, 140f, 55f, Ink)
            arrow(140f, 55f, 175f, 55f, Ink)
        }
        "punto_escondido" -> {
            fabric(15f, 30f, 170f, 70f)
            rect(15f, 70f, 170f, 30f, fill = Fabric2, stroke = Ink, sw = 1.5f)
            for (i in 0 until 6) {
                curve(25f + i * 26, 70f, 35f + i * 26, 62f, 45f + i * 26, 70f)
                line(45f + i * 26, 70f, 51f + i * 26, 70f, Thread, 1f)
            }
        }
        "alfileres" -> {
            fabric(20f, 30f, 160f, 80f); fabric(20f, 45f, 160f, 65f, Fabric2)
            for (i in 0 until 5) {
                line(40f + i * 30, 35f, 40f + i * 30, 80f, Metal, 2f)
                circle(40f + i * 30, 35f, 4f, fill = Thread, stroke = null)
            }
            line(20f, 95f, 180f, 95f, Ink, 1.5f, dash = true)
        }
        "costura_recta" -> {
            fabric(20f, 30f, 160f, 80f); fabric(20f, 40f, 160f, 70f, Fabric2)
            stitches(30f, 95f, 170f, 95f, 10)
            line(20f, 110f, 180f, 110f, Ink, 1f)
            arrow(30f, 125f, 70f, 125f, Ink)
        }
        "remate" -> {
            fabric(20f, 40f, 160f, 60f)
            stitches(40f, 70f, 160f, 70f, 8)
            arrow(60f, 58f, 40f, 58f, Ink); arrow(40f, 82f, 70f, 82f, Ink)
            arrow(140f, 58f, 160f, 58f, Ink); arrow(160f, 82f, 130f, 82f, Ink)
        }
        "zigzag" -> {
            fabric(20f, 40f, 160f, 60f)
            poly(30f, 60f, 45f, 80f, 60f, 60f, 75f, 80f, 90f, 60f, 105f, 80f, 120f, 60f, 135f, 80f, 150f, 60f, 165f, 80f, fill = null, stroke = Thread, sw = 2.5f, close = false)
        }
        "sobrehilado" -> {
            fabric(20f, 40f, 150f, 60f)
            poly(30f, 85f, 45f, 100f, 60f, 85f, 75f, 100f, 90f, 85f, 105f, 100f, 120f, 85f, 135f, 100f, 150f, 85f, 165f, 100f, fill = null, stroke = Thread, sw = 2.5f, close = false)
            line(170f, 40f, 170f, 100f, Ink, 2f)
        }
        "costura_francesa_1" -> {
            // revés con revés, coser a poca distancia del borde
            fabric(20f, 40f, 160f, 30f); fabric(20f, 70f, 160f, 30f, Fabric2)
            stitches(30f, 75f, 170f, 75f, 10)
            line(20f, 70f, 180f, 70f, Ink, 1f)
        }
        "costura_francesa_2" -> {
            // derecho con derecho, encerrar el borde
            poly(30f, 60f, 170f, 60f, 170f, 80f, 30f, 80f, fill = Fabric)
            poly(40f, 64f, 160f, 64f, 160f, 72f, 40f, 72f, fill = Fabric2, stroke = Ink, sw = 1f)
            stitches(30f, 90f, 170f, 90f, 10)
            line(20f, 100f, 180f, 100f, Ink, 1f)
        }
        "planchar" -> {
            fabric(20f, 90f, 160f, 30f)
            iron(60f, 55f)
            arrow(50f, 40f, 150f, 40f, Ink)
        }
        "dobladillo" -> {
            fabric(20f, 30f, 160f, 70f)
            rect(20f, 80f, 160f, 12f, fill = Fabric2, stroke = Ink, sw = 1.5f)
            rect(20f, 92f, 160f, 8f, fill = Fabric, stroke = Ink, sw = 1f)
            stitches(30f, 84f, 170f, 84f, 10)
            arrow(185f, 115f, 185f, 95f, Ink)
        }
        "cierre" -> {
            rect(80f, 15f, 40f, 115f, fill = Fabric2)
            for (i in 0 until 14) {
                rect(94f, 20f + i * 7, 6f, 4f, fill = Metal, stroke = null)
                rect(100f, 23f + i * 7, 6f, 4f, fill = Metal, stroke = null)
            }
            rect(90f, 30f, 20f, 14f, fill = Metal)
            line(100f, 44f, 100f, 58f, Ink, 3f)
            stitches(84f, 20f, 84f, 125f, 10); stitches(116f, 20f, 116f, 125f, 10)
        }
        "boton" -> {
            fabric(20f, 30f, 160f, 80f)
            circle(100f, 70f, 25f, fill = Color.White)
            circle(92f, 62f, 3f, fill = Ink, stroke = null); circle(108f, 62f, 3f, fill = Ink, stroke = null)
            circle(92f, 78f, 3f, fill = Ink, stroke = null); circle(108f, 78f, 3f, fill = Ink, stroke = null)
            line(92f, 62f, 108f, 78f, Thread, 2f); line(108f, 62f, 92f, 78f, Thread, 2f)
            line(140f, 50f, 140f, 90f, Metal, 3f) // alfiler para dejar holgura (pie)
        }
        "ojal" -> {
            fabric(20f, 30f, 160f, 80f)
            rect(60f, 62f, 80f, 16f, fill = null, stroke = Thread, sw = 3f)
            line(64f, 70f, 136f, 70f, Ink, 1.5f, dash = true)
            line(60f, 58f, 60f, 82f, Thread, 4f); line(140f, 58f, 140f, 82f, Thread, 4f)
        }
        "pinza" -> {
            fabric(20f, 20f, 160f, 100f)
            poly(80f, 20f, 100f, 100f, 120f, 20f, fill = Fabric2, stroke = Ink, sw = 1.5f, close = false)
            line(100f, 20f, 100f, 100f, Ink, 1f, dash = true)
            stitches(80f, 20f, 100f, 100f, 8)
            circle(100f, 100f, 2.5f, fill = Ink, stroke = null)
        }
        "bolsillo_parche" -> {
            fabric(20f, 15f, 160f, 115f)
            poly(60f, 35f, 140f, 35f, 140f, 100f, 100f, 112f, 60f, 100f, fill = Fabric2)
            line(60f, 45f, 140f, 45f, Ink, 1f, dash = true)
            poly(64f, 45f, 64f, 98f, 100f, 108f, 136f, 98f, 136f, 45f, fill = null, stroke = Thread, sw = 2f, close = false, dash = true)
        }
        "molde_tela" -> {
            fabric(10f, 10f, 180f, 120f)
            line(10f, 10f, 190f, 10f, Ink, 3f) // doblez
            poly(40f, 30f, 90f, 30f, 95f, 120f, 70f, 120f, 55f, 60f, 35f, 62f, fill = Paper)
            arrow(65f, 110f, 65f, 40f, Ink)
            poly(110f, 30f, 170f, 30f, 175f, 120f, 145f, 120f, 128f, 62f, 105f, 66f, fill = Paper)
            arrow(150f, 110f, 150f, 40f, Ink)
        }
        "corte" -> {
            fabric(10f, 20f, 180f, 110f)
            poly(40f, 40f, 150f, 40f, 150f, 110f, 40f, 110f, fill = Paper, stroke = Ink, sw = 1.5f)
            line(30f, 30f, 160f, 30f, Ink, 1f, dash = true)
            circle(165f, 22f, 6f, fill = null, stroke = Ink); circle(175f, 32f, 6f, fill = null, stroke = Ink)
            line(160f, 28f, 130f, 34f, Metal, 3f); line(168f, 36f, 130f, 30f, Metal, 3f)
        }
        "marcar" -> {
            fabric(20f, 30f, 160f, 80f)
            poly(110f, 50f, 140f, 30f, 150f, 45f, 120f, 65f, fill = Color.White)
            line(40f, 85f, 110f, 60f, Color.White, 3f)
            circle(40f, 85f, 3f, fill = Ink, stroke = null)
        }
        "medir" -> {
            rect(10f, 60f, 180f, 18f, fill = Color(0xFFFFE082))
            for (i in 0..17) line(15f + i * 10, 60f, 15f + i * 10, if (i % 5 == 0) 72f else 66f, Ink, 1.2f)
            arrow(40f, 40f, 160f, 40f, Ink); arrow(160f, 40f, 40f, 40f, Ink)
        }
        "pantalon_piezas" -> {
            poly(20f, 15f, 80f, 15f, 88f, 60f, 80f, 130f, 50f, 130f, 45f, 60f, 15f, 55f, fill = Fabric)
            poly(110f, 10f, 180f, 15f, 188f, 60f, 180f, 130f, 145f, 130f, 140f, 62f, 102f, 62f, fill = Fabric2)
            line(52f, 25f, 52f, 120f, Ink, 1f, dash = true)
            line(160f, 25f, 160f, 120f, Ink, 1f, dash = true)
        }
        "pantalon_entrepierna" -> {
            poly(40f, 15f, 100f, 15f, 100f, 50f, 95f, 130f, 70f, 130f, 62f, 60f, 45f, 130f, 20f, 130f, 30f, 50f, fill = Fabric)
            poly(100f, 15f, 160f, 15f, 170f, 50f, 180f, 130f, 155f, 130f, 138f, 60f, 130f, 130f, 105f, 130f, 100f, 50f, fill = Fabric2)
            stitches(100f, 15f, 100f, 50f, 4)
        }
        "pretina" -> {
            poly(30f, 50f, 170f, 50f, 175f, 130f, 25f, 130f, fill = Fabric)
            rect(25f, 30f, 150f, 20f, fill = Fabric2)
            line(25f, 40f, 175f, 40f, Ink, 1f, dash = true)
            stitches(30f, 50f, 170f, 50f, 12)
            circle(165f, 40f, 4f, fill = Color.White)
        }
        else -> {
            // Ilustración genérica: tela con puntada
            fabric(20f, 40f, 160f, 60f)
            stitches(30f, 70f, 170f, 70f, 9)
            needle(170f, 30f, 40f)
        }
    }
}

/**
 * Diagrama del cuerpo (vista frontal de la mitad inferior + perfil para el tiro) que resalta
 * dónde se toma cada medida. [highlight] es el id de la medida (ver MeasurementKey.id).
 */
@Composable
fun BodyDiagram(highlight: String, modifier: Modifier = Modifier) {
    Canvas(
        modifier
            .fillMaxWidth()
            .aspectRatio(200f / 140f)
            .semantics { contentDescription = "Diagrama del cuerpo: $highlight" },
    ) {
        val k = min(size.width / 200f, size.height / 140f)
        val pen = Pen(this, k, (size.width - 200f * k) / 2, (size.height - 140f * k) / 2)
        drawRect(Paper)
        pen.drawBody(highlight)
    }
}

private fun Pen.drawBody(h: String) {
    val skin = Color(0xFFF1D3BC)
    // Vista frontal: cintura y=10, cadera y=35, tiro/entrepierna y=55, rodilla y=90, tobillo y=128
    poly(
        55f, 10f, 95f, 10f, 100f, 35f, 100f, 55f, 96f, 90f, 92f, 128f, 80f, 128f, 78f, 90f, 75f, 57f,
        72f, 90f, 70f, 128f, 58f, 128f, 54f, 90f, 50f, 55f, 50f, 35f,
        fill = skin, stroke = Ink, sw = 1.5f,
    )
    // Vista de perfil (sentado) para el tiro
    poly(140f, 10f, 160f, 10f, 165f, 40f, 190f, 55f, 190f, 65f, 140f, 65f, 135f, 40f, fill = skin, stroke = Ink, sw = 1.5f)
    line(125f, 65f, 195f, 65f, Ink, 2f) // silla

    val hl = Thread
    when (h) {
        "cintura" -> line(50f, 10f, 100f, 10f, hl, 4f)
        "cadera" -> line(46f, 35f, 104f, 35f, hl, 4f)
        "altura_cadera" -> { line(42f, 10f, 42f, 35f, hl, 3f); line(38f, 10f, 46f, 10f, hl, 2f); line(38f, 35f, 46f, 35f, hl, 2f) }
        "tiro" -> { line(132f, 10f, 132f, 65f, hl, 3f); line(128f, 10f, 136f, 10f, hl, 2f); line(128f, 65f, 136f, 65f, hl, 2f) }
        "largo_exterior" -> { line(106f, 10f, 104f, 128f, hl, 3f); line(100f, 10f, 112f, 10f, hl, 2f) }
        "entrepierna" -> { line(76f, 58f, 74f, 128f, hl, 3f) }
        "muslo" -> line(50f, 62f, 76f, 62f, hl, 4f)
        "rodilla" -> line(54f, 90f, 72f, 90f, hl, 4f)
        "bajo" -> line(56f, 124f, 72f, 124f, hl, 4f)
        else -> {}
    }
}
