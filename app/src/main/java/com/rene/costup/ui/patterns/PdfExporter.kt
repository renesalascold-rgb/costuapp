package com.rene.costup.ui.patterns

import android.content.Context
import android.graphics.Canvas
import android.graphics.DashPathEffect
import android.graphics.Paint
import android.graphics.Path
import android.graphics.pdf.PdfDocument
import android.net.Uri
import com.rene.costup.pattern.PdfLayout
import com.rene.costup.pattern.PrintPacking
import com.rene.costup.pattern.Pt
import com.rene.costup.pattern.RenderPiece
import com.rene.costup.pattern.RenderPrep
import com.rene.costup.ui.measure.oneDecimal
import kotlin.math.ceil
import kotlin.math.hypot
import kotlin.math.min

/** Cómo sale el PDF: hojas Carta para pegar en casa, o un solo pliego para plóter. */
enum class PaperMode(val label: String) { LETTER("Hojas carta"), PLOTTER("Plóter, un pliego") }

/**
 * Exporta el molde a PDF a escala 1:1.
 * Las unidades de PdfDocument son puntos PostScript (1/72 in), así que 1 cm = 72 / 2.54 pt.
 * La geometría de las hojas viene de [PdfLayout] (probada en pruebas unitarias).
 */
object PdfExporter {

    /** Cuántas hojas Carta ocupan las piezas de papel. Prueba varios acomodos: mejor fuera del hilo principal. */
    fun letterPages(pieces: List<RenderPiece>): Int = if (pieces.isEmpty()) 0 else PrintPacking.pages(PrintPacking.forLetter(pieces)).pages.size

    /** Ancho del rollo y largo que se imprime en plóter, en cm. */
    fun rollSize(pieces: List<RenderPiece>): Pair<Double, Double> = PrintPacking.forRoll(pieces).let { (a, roll) -> roll to RenderPrep.boundsOf(a).maxY + 1.0 }

    /** Las tiras no se imprimen: van en el encabezado con su medida, para trazarlas con regla. */
    fun stripLines(strips: List<RenderPiece>): List<String> =
        if (strips.isEmpty()) emptyList()
        else listOf("", "Con regla, directo en la tela (cm):") + strips.map { "${it.name}: ${sizeOf(it)} (${it.cuts.values.max()})" }

    fun sizeOf(p: RenderPiece): String = p.stripSize.let { (w, h) -> "${oneDecimal(w)} × ${oneDecimal(h)}" }

    fun export(context: Context, uri: Uri, pieces: List<RenderPiece>, title: String, subtitle: String, mode: PaperMode) {
        val arranged = if (mode == PaperMode.LETTER) PrintPacking.forLetter(pieces) else PrintPacking.forRoll(pieces).first
        val doc = PdfDocument()
        try {
            if (mode == PaperMode.LETTER) {
                val plan = PrintPacking.pages(arranged)
                for (page in plan.pages) {
                    val info = PdfDocument.PageInfo.Builder(PdfLayout.PAGE_W_PT.toInt(), PdfLayout.PAGE_H_PT.toInt(), page.index + 1).create()
                    val p = doc.startPage(info)
                    drawLetter(p.canvas, page, plan, arranged, title, subtitle)
                    doc.finishPage(p)
                }
            } else {
                val b = RenderPrep.boundsOf(arranged)
                val w = ceil((b.maxX + 1.0) * PdfLayout.PT_PER_CM).toInt()
                val h = ceil((b.maxY + 1.0) * PdfLayout.PT_PER_CM).toInt()
                val p = doc.startPage(PdfDocument.PageInfo.Builder(w, h, 1).create())
                val at = { q: Pt -> q * PdfLayout.PT_PER_CM }
                header(p.canvas, at, title, subtitle)
                arranged.forEach { drawPiece(p.canvas, at, it) }
                doc.finishPage(p)
            }
            context.contentResolver.openOutputStream(uri, "wt")?.use { doc.writeTo(it) }
                ?: error("No se pudo abrir el archivo para escribir")
        } finally {
            doc.close()
        }
    }

    private fun stroke(w: Float, c: Long, dash: FloatArray? = null) = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE; strokeWidth = w; color = c.toInt()
        if (dash != null) pathEffect = DashPathEffect(dash, 0f)
    }

    private fun type(size: Float, bold: Boolean = false, c: Long = 0xFF000000) =
        Paint(Paint.ANTI_ALIAS_FLAG).apply { textSize = size; isFakeBoldText = bold; color = c.toInt() }

    private val ink = stroke(1.2f, 0xFF000000)
    private val thin = stroke(0.5f, 0xFF555555)
    private val dashed = stroke(0.8f, 0xFF333333, floatArrayOf(6f, 4f))
    private val guide = stroke(0.6f, 0xFF555555, floatArrayOf(14f, 3f, 2f, 3f))
    private val text = type(10f)
    private val bigText = type(16f, bold = true)
    private val pageLabel = type(28f, c = 0x55000000)

    private fun drawLetter(c: Canvas, page: PdfLayout.Page, plan: PdfLayout.Plan, pieces: List<RenderPiece>, title: String, subtitle: String) {
        val m = PdfLayout.MARGIN_PT.toFloat()
        val w = PdfLayout.PAGE_W_PT.toFloat()
        val h = PdfLayout.PAGE_H_PT.toFloat()

        // Contorno del área imprimible: por aquí se recorta o se empalma con la hoja vecina.
        c.drawRect(m, m, w - m, h - m, thin)
        for ((x, y) in listOf(m to m, w - m to m, m to h - m, w - m to h - m)) {
            c.drawLine(x - 10f, y, x + 10f, y, ink)
            c.drawLine(x, y - 10f, x, y + 10f, ink)
        }
        c.drawLine(w / 2, m - 8f, w / 2, m + 8f, ink)
        c.drawLine(w / 2, h - m - 8f, w / 2, h - m + 8f, ink)
        c.drawLine(m - 8f, h / 2, m + 8f, h / 2, ink)
        c.drawLine(w - m - 8f, h / 2, w - m + 8f, h / 2, ink)

        fun has(r: Int, k: Int) = plan.pages.any { it.row == r && it.col == k }
        c.drawText("Hoja ${page.label}  (${page.index + 1} de ${plan.pages.size}). Letra = fila, número = columna.", m, m - 10f, text)
        if (has(page.row, page.col + 1)) c.drawText("une con ${'A' + page.row}${page.col + 2} →", w - m - 70f, h / 2 - 12f, text)
        if (has(page.row + 1, page.col)) c.drawText("↓ une con ${'A' + page.row + 1}${page.col + 1}", w / 2 + 12f, h - m - 6f, text)
        c.drawText(page.label, w / 2 - 20f, h / 2, pageLabel)

        c.save()
        c.clipRect(m, m, w - m, h - m)
        val at = { q: Pt -> PdfLayout.toPagePt(page, q) }
        // Las hojas vecinas también lo reciben: el recorte deja ver solo la parte que toca.
        header(c, at, title, subtitle)
        pieces.forEach { drawPiece(c, at, it) }
        c.restore()
    }

    private fun poly(c: Canvas, at: (Pt) -> Pt, points: List<Pt>, paint: Paint, close: Boolean) {
        if (points.size < 2) return
        val path = Path()
        points.forEachIndexed { i, q ->
            val p = at(q)
            if (i == 0) path.moveTo(p.x.toFloat(), p.y.toFloat()) else path.lineTo(p.x.toFloat(), p.y.toFloat())
        }
        if (close) path.close()
        c.drawPath(path, paint)
    }

    /** Cuadro de prueba de 10 × 10 cm y título. */
    private fun header(c: Canvas, at: (Pt) -> Pt, title: String, subtitle: String) {
        val s0 = PdfLayout.TEST_SQUARE_POS_CM
        val s1 = s0 + PdfLayout.TEST_SQUARE_CM
        poly(c, at, listOf(Pt(s0, s0), Pt(s1, s0), Pt(s1, s1), Pt(s0, s1)), ink, true)
        val t = at(Pt(s0 + 0.5, s0 + 1.0))
        val x = t.x.toFloat(); val y = t.y.toFloat()
        c.drawText("Cuadro de prueba 10 × 10 cm", x, y, text)
        c.drawText("Mídelo con una regla antes de cortar.", x, y + 14f, text)
        c.drawText("Imprime al 100 %, sin «ajustar a la página».", x, y + 28f, text)
        c.drawText("Línea continua: corte. Punteada: costura.", x, y + 52f, text)
        c.drawText("Línea larga y punto: referencia.", x, y + 66f, text)
        val h = at(Pt(s1 + 1.0, s0 + 1.0))
        c.drawText(title, h.x.toFloat(), h.y.toFloat(), bigText)
        subtitle.split('\n').forEachIndexed { i, l -> c.drawText(l, h.x.toFloat(), h.y.toFloat() + 18f + i * 14f, text) }
    }

    private fun drawPiece(c: Canvas, at: (Pt) -> Pt, p: RenderPiece) {
        poly(c, at, p.cutLine, ink, true)
        poly(c, at, p.sewLine, dashed, true)
        p.darts.forEach { poly(c, at, it, ink, false) }
        p.notches.forEach { (a, b) -> poly(c, at, listOf(a, b), ink, false) }
        for (g in p.guides) {
            poly(c, at, g.points, guide, false)
            if (g.label.isNotBlank()) {
                val (a, b) = g.points.first() to g.points.last()
                val q = at(lerp2(a, b, if (a.x == b.x) 0.8 else 0.1))
                c.drawText(g.label, q.x.toFloat() + 4f, q.y.toFloat() - 4f, text)
            }
        }
        for (f in p.pleats) {
            poly(c, at, listOf(f.from, f.from + Pt(0.0, f.length)), ink, false)
            poly(c, at, listOf(f.to, f.to + Pt(0.0, f.length)), ink, false)
            arrow(c, at(f.from + Pt(0.2, f.length * 0.5)), at(f.to + Pt(-0.2, f.length * 0.5)))
            val q = at(f.from + Pt(0.3, f.length * 0.5 - 0.3))
            c.drawText("dobla", q.x.toFloat(), q.y.toFloat(), text)
        }
        for (k in p.marks) {
            val q = at(k.at)
            c.drawCircle(q.x.toFloat(), q.y.toFloat(), 6f, ink)
            c.drawLine(q.x.toFloat() - 9f, q.y.toFloat(), q.x.toFloat() + 9f, q.y.toFloat(), thin)
        }
        val (g1, g2) = p.grain
        arrow(c, at(g1), at(g2)); arrow(c, at(g2), at(g1))

        val l = at(p.labelAt)
        val room = ((p.bounds.maxX - p.labelAt.x - 1.6) * PdfLayout.PT_PER_CM).toFloat()
        fun label(s: String, size: Float, bold: Boolean, dy: Float) {
            val paint = type(size, bold)
            paint.textSize = min(size, size * room / paint.measureText(s)).coerceAtLeast(5f)
            c.drawText(s, l.x.toFloat(), l.y.toFloat() + dy, paint)
        }
        label(p.name.uppercase(), 16f, true, 0f)
        label(p.cutInstruction, 10f, false, 14f)
    }

    private fun lerp2(a: Pt, b: Pt, t: Double) = a + (b - a) * t

    private fun arrow(c: Canvas, from: Pt, to: Pt) {
        val x = to.x.toFloat(); val y = to.y.toFloat()
        val dx = (to.x - from.x).toFloat(); val dy = (to.y - from.y).toFloat()
        val len = hypot(dx, dy)
        if (len == 0f) return
        val ux = dx / len; val uy = dy / len
        val s = 8f
        c.drawLine(from.x.toFloat(), from.y.toFloat(), x, y, ink)
        c.drawLine(x, y, x - s * (ux - uy * 0.5f), y - s * (uy + ux * 0.5f), ink)
        c.drawLine(x, y, x - s * (ux + uy * 0.5f), y - s * (uy - ux * 0.5f), ink)
    }
}
