package com.rene.costup.ui.patterns

import android.content.Context
import android.graphics.Canvas
import android.graphics.DashPathEffect
import android.graphics.Paint
import android.graphics.Path
import android.graphics.pdf.PdfDocument
import android.net.Uri
import com.rene.costup.pattern.PdfLayout
import com.rene.costup.pattern.Pt
import com.rene.costup.pattern.RenderPiece
import com.rene.costup.pattern.RenderPrep

/**
 * Exporta el molde a PDF a escala 1:1 en hojas Carta.
 * Las unidades de PdfDocument son puntos PostScript (1/72 in), así que 1 cm = 72 / 2.54 pt.
 * Toda la geometría de páginas viene de [PdfLayout] (probada en pruebas unitarias).
 */
object PdfExporter {

    fun export(context: Context, uri: Uri, pieces: List<RenderPiece>, title: String, subtitle: String) {
        val arranged = RenderPrep.arrange(pieces, gapCm = 2.0, left = 1.0, top = PdfLayout.PIECES_TOP_CM)
        val b = RenderPrep.boundsOf(arranged)
        val plan = PdfLayout.plan(b.maxX + 1.0, b.maxY + 1.0)
        val doc = PdfDocument()
        try {
            for (page in plan.pages) {
                val info = PdfDocument.PageInfo.Builder(
                    PdfLayout.PAGE_W_PT.toInt(), PdfLayout.PAGE_H_PT.toInt(), page.index + 1,
                ).create()
                val pdfPage = doc.startPage(info)
                drawPage(pdfPage.canvas, page, plan, arranged, title, subtitle)
                doc.finishPage(pdfPage)
            }
            context.contentResolver.openOutputStream(uri)?.use { doc.writeTo(it) }
                ?: error("No se pudo abrir el archivo para escribir")
        } finally {
            doc.close()
        }
    }

    private val ink = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE; strokeWidth = 1.2f; color = 0xFF000000.toInt() }
    private val thin = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE; strokeWidth = 0.5f; color = 0xFF555555.toInt() }
    private val dashed = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE; strokeWidth = 0.8f; color = 0xFF333333.toInt()
        pathEffect = DashPathEffect(floatArrayOf(6f, 4f), 0f)
    }
    private val text = Paint(Paint.ANTI_ALIAS_FLAG).apply { textSize = 10f; color = 0xFF000000.toInt() }
    private val bigText = Paint(Paint.ANTI_ALIAS_FLAG).apply { textSize = 16f; isFakeBoldText = true; color = 0xFF000000.toInt() }
    private val pageLabel = Paint(Paint.ANTI_ALIAS_FLAG).apply { textSize = 28f; color = 0x55000000 }

    private fun drawPage(
        c: Canvas,
        page: PdfLayout.Page,
        plan: PdfLayout.Plan,
        pieces: List<RenderPiece>,
        title: String,
        subtitle: String,
    ) {
        val m = PdfLayout.MARGIN_PT.toFloat()
        val w = PdfLayout.PAGE_W_PT.toFloat()
        val h = PdfLayout.PAGE_H_PT.toFloat()

        // Contorno del área imprimible: por aquí se recorta o se empalma con la hoja vecina.
        c.drawRect(m, m, w - m, h - m, thin)
        // Marcas de empalme en las esquinas (cruces)
        for ((x, y) in listOf(m to m, w - m to m, m to h - m, w - m to h - m)) {
            c.drawLine(x - 10f, y, x + 10f, y, ink)
            c.drawLine(x, y - 10f, x, y + 10f, ink)
        }
        // Marcas a la mitad de cada lado
        c.drawLine(w / 2, m - 8f, w / 2, m + 8f, ink)
        c.drawLine(w / 2, h - m - 8f, w / 2, h - m + 8f, ink)
        c.drawLine(m - 8f, h / 2, m + 8f, h / 2, ink)
        c.drawLine(w - m - 8f, h / 2, w - m + 8f, h / 2, ink)

        // Etiquetas de la hoja y de sus vecinas
        c.drawText("Hoja ${page.label}  (${page.index + 1} de ${plan.pages.size}; ${plan.rows} filas × ${plan.cols} columnas)", m, m - 10f, text)
        if (page.col + 1 < plan.cols) c.drawText("une con ${'A' + page.row}${page.col + 2} →", w - m - 90f, h / 2 - 12f, text)
        if (page.row + 1 < plan.rows) c.drawText("↓ une con ${'A' + page.row + 1}${page.col + 1}", w / 2 + 12f, h - m - 6f, text)
        c.drawText(page.label, w / 2 - 20f, h / 2, pageLabel)

        c.save()
        c.clipRect(m, m, w - m, h - m)

        fun p(pt: Pt): Pair<Float, Float> {
            val q = PdfLayout.toPagePt(page, pt)
            return q.x.toFloat() to q.y.toFloat()
        }
        fun poly(points: List<Pt>, paint: Paint, close: Boolean) {
            if (points.isEmpty()) return
            val path = Path()
            val (x0, y0) = p(points[0])
            path.moveTo(x0, y0)
            for (i in 1 until points.size) { val (x, y) = p(points[i]); path.lineTo(x, y) }
            if (close) path.close()
            c.drawPath(path, paint)
        }

        // Cuadro de prueba de 10 × 10 cm (solo existe en la zona de la hoja A1)
        val s0 = PdfLayout.TEST_SQUARE_POS_CM
        val s1 = s0 + PdfLayout.TEST_SQUARE_CM
        poly(listOf(Pt(s0, s0), Pt(s1, s0), Pt(s1, s1), Pt(s0, s1)), ink, true)
        if (page.index == 0) {
            val (tx, ty) = p(Pt(s0 + 0.5, s0 + 1.0))
            c.drawText("Cuadro de prueba 10 × 10 cm", tx, ty, text)
            c.drawText("Mídelo con una regla antes de cortar.", tx, ty + 12f, text)
            c.drawText("Imprime al 100 % (sin \"ajustar a la página\").", tx, ty + 24f, text)
            val (hx, hy) = p(Pt(s1 + 1.0, s0 + 1.0))
            c.drawText(title, hx, hy, bigText)
            c.drawText(subtitle, hx, hy + 16f, text)
        }

        for (piece in pieces) {
            poly(piece.cutLine, ink, true)
            poly(piece.sewLine, dashed, true)
            piece.darts.forEach { poly(it, ink, false) }
            piece.notches.forEach { (a, b) -> poly(listOf(a, b), ink, false) }
            // Hilo de la tela: línea con flechas en los extremos
            val (g1, g2) = piece.grain
            poly(listOf(g1, g2), ink, false)
            arrowHead(c, p(g1), p(g2))
            arrowHead(c, p(g2), p(g1))
            val (lx, ly) = p(piece.labelAt)
            c.drawText(piece.name.uppercase(), lx, ly, bigText)
            c.drawText(piece.cutInstruction, lx, ly + 14f, text)
            c.drawText("Línea punteada = costura", lx, ly + 26f, text)
        }
        c.restore()
    }

    private fun arrowHead(c: Canvas, from: Pair<Float, Float>, to: Pair<Float, Float>) {
        val dx = to.first - from.first
        val dy = to.second - from.second
        val len = kotlin.math.hypot(dx, dy)
        if (len == 0f) return
        val ux = dx / len; val uy = dy / len
        val s = 8f
        c.drawLine(to.first, to.second, to.first - s * (ux - uy * 0.5f), to.second - s * (uy + ux * 0.5f), ink)
        c.drawLine(to.first, to.second, to.first - s * (ux + uy * 0.5f), to.second - s * (uy - ux * 0.5f), ink)
    }
}
