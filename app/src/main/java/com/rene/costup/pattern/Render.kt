package com.rene.costup.pattern

import kotlin.math.ceil
import kotlin.math.max

/**
 * Pieza lista para dibujar (pantalla o PDF): todo en polilíneas, en cm.
 * Así los dos dibujantes (Compose y PDF) no repiten cálculos.
 */
data class RenderPiece(
    val name: String,
    val cutInstruction: String,
    val sewLine: List<Pt>,
    val cutLine: List<Pt>,
    val darts: List<List<Pt>>,
    val grain: Pair<Pt, Pt>,
    val notches: List<Pair<Pt, Pt>>,
    val labelAt: Pt,
    val bounds: Bounds,
    val pleats: List<Pleat> = emptyList(),
    val guides: List<Guide> = emptyList(),
    val marks: List<Mark> = emptyList(),
    val cuts: Map<Fabric, Int> = mapOf(Fabric.MAIN to 2),
    val onFold: Boolean = false,
    val strip: Boolean = false,
    val bias: Boolean = false,
) {
    /** Medida de corte de una tira, con margen y ya abierta si va al doblez: ancho × largo en cm. */
    val stripSize: Pair<Double, Double> get() = bounds.width * (if (onFold) 2 else 1) to bounds.height

    fun translate(dx: Double, dy: Double): RenderPiece {
        val d = Pt(dx, dy)
        fun List<Pt>.t() = map { it + d }
        return copy(
            sewLine = sewLine.t(),
            cutLine = cutLine.t(),
            darts = darts.map { it.t() },
            grain = (grain.first + d) to (grain.second + d),
            notches = notches.map { (a, b) -> (a + d) to (b + d) },
            labelAt = labelAt + d,
            bounds = Bounds(bounds.minX + dx, bounds.minY + dy, bounds.maxX + dx, bounds.maxY + dy),
            pleats = pleats.map { it.copy(from = it.from + d, to = it.to + d) },
            guides = guides.map { it.copy(points = it.points.t()) },
            marks = marks.map { it.copy(at = it.at + d) },
        )
    }
}

object RenderPrep {
    /** Convierte una pieza en polilíneas agregando el margen de costura [seamAllowance] (cm). */
    fun prepare(piece: Piece, seamAllowance: Double): RenderPiece {
        val sew = ArrayList<Pt>()
        val sides = ArrayList<Double>()
        piece.outline.forEachIndexed { i, seg ->
            val d = if (seamAllowance <= 0.0) 0.0 else piece.allowances[i] ?: seamAllowance
            seg.flatten().zipWithNext { a, b -> if (a.dist(b) > 1e-6) { sew += a; sides += d } }
        }
        val cut = Polyline.offset(sew, sides)
        val notchLen = max(seamAllowance, 0.6)
        val notches = mutableListOf<Pair<Pt, Pt>>()
        for (n in piece.notches) {
            val normal = Polyline.outwardNormalNear(sew, n.at)
            val tangent = Pt(-normal.y, normal.x)
            val offsets = if (n.count == 1) listOf(0.0) else listOf(-0.4, 0.4)
            for (o in offsets) {
                val base = n.at + tangent * o
                notches += base to (base + normal * notchLen)
            }
        }
        val darts = piece.darts.map { listOf(it.legA, it.apex, it.legB) }
        val all = cut + sew
        return RenderPiece(
            name = piece.name,
            cutInstruction = piece.cutInstruction,
            sewLine = sew,
            cutLine = cut,
            darts = darts,
            grain = piece.grainStart to piece.grainEnd,
            notches = notches,
            labelAt = piece.labelAt,
            bounds = Bounds.of(all),
            pleats = piece.pleats,
            guides = piece.guides,
            marks = piece.marks,
            cuts = piece.cuts,
            onFold = piece.onFold,
            strip = piece.strip,
            bias = piece.bias,
        )
    }

    /** Lo que sí se imprime. Si el diseño es puro rectángulo, no hay nada que imprimir. */
    fun printable(pieces: List<RenderPiece>) = pieces.filter { !it.strip }

    /**
     * Coloca las piezas una al lado de otra (en horizontal) separadas [gapCm], empezando en (left, top).
     */
    fun arrange(pieces: List<RenderPiece>, gapCm: Double = 2.0, left: Double = 0.0, top: Double = 0.0): List<RenderPiece> {
        var x = left
        return pieces.map { p ->
            val moved = p.translate(x - p.bounds.minX, top - p.bounds.minY)
            x = moved.bounds.maxX + gapCm
            moved
        }
    }

    /**
     * Pone las piezas en columnas y apila las chicas mientras no rebasen la altura de la más alta.
     * Es uno de los acomodos que prueba [PrintPacking].
     */
    fun arrangeColumns(pieces: List<RenderPiece>, gapCm: Double = 2.0, left: Double = 0.0, top: Double = 0.0): List<RenderPiece> {
        val maxH = pieces.maxOf { it.bounds.height }
        class Column(val items: MutableList<RenderPiece>) {
            val h get() = items.sumOf { it.bounds.height } + gapCm * (items.size - 1)
            val w get() = items.maxOf { it.bounds.width }
        }
        val cols = mutableListOf<Column>()
        for (p in pieces.sortedByDescending { it.bounds.height }) {
            val c = cols.firstOrNull { it.h + gapCm + p.bounds.height <= maxH + 0.01 }
            if (c != null) c.items += p else cols += Column(mutableListOf(p))
        }
        val out = ArrayList<RenderPiece>()
        var x = left
        for (c in cols) {
            var y = top
            for (p in c.items) {
                out += p.translate(x - p.bounds.minX, y - p.bounds.minY)
                y += p.bounds.height + gapCm
            }
            x += c.w + gapCm
        }
        return out
    }

    /**
     * Acomodo para la vista previa: filas que llenan lo mejor posible un cuadro de proporción [aspect]
     * (ancho entre alto). Las piezas chicas se apilan donde sobra altura.
     */
    fun arrangeFor(pieces: List<RenderPiece>, aspect: Double, gapCm: Double = 4.0): List<RenderPiece> {
        class Col(val w: Double) {
            val items = mutableListOf<RenderPiece>()
            val h get() = items.sumOf { it.bounds.height } + gapCm * (items.size - 1)
        }
        class Row(val h: Double) {
            val cols = mutableListOf<Col>()
            val w get() = cols.sumOf { it.w } + gapCm * (cols.size - 1)
        }
        val sorted = pieces.sortedByDescending { it.bounds.height }
        fun rows(max: Double): List<Row> {
            val rows = mutableListOf<Row>()
            for (p in sorted) {
                val w = p.bounds.width; val h = p.bounds.height
                val col = rows.firstNotNullOfOrNull { r -> r.cols.firstOrNull { c -> w <= c.w + 0.01 && c.h + gapCm + h <= r.h + 0.01 } }
                if (col != null) { col.items += p; continue }
                val row = rows.firstOrNull { r -> r.w + gapCm + w <= max + 0.01 } ?: Row(h).also { rows += it }
                row.cols += Col(w).also { it.items += p }
            }
            return rows
        }
        val widest = sorted.maxOf { it.bounds.width }
        var sum = -gapCm
        val best = sorted.map { p -> sum += p.bounds.width + gapCm; rows(max(sum, widest)) }
            .maxBy { r -> minOf(aspect / r.maxOf { it.w }, 1 / (r.sumOf { it.h } + gapCm * (r.size - 1))) }
        val out = ArrayList<RenderPiece>()
        var top = 0.0
        for (r in best) {
            var x = 0.0
            for (c in r.cols) {
                var y = top
                for (p in c.items) { out += p.translate(x - p.bounds.minX, y - p.bounds.minY); y += p.bounds.height + gapCm }
                x += c.w + gapCm
            }
            top += r.h + gapCm
        }
        return out
    }

    fun boundsOf(pieces: List<RenderPiece>): Bounds =
        Bounds.of(pieces.flatMap { listOf(Pt(it.bounds.minX, it.bounds.minY), Pt(it.bounds.maxX, it.bounds.maxY)) })
}

/**
 * Plan de impresión del PDF a escala 1:1 en hojas tamaño Carta (8.5 × 11 in = 612 × 792 pt).
 * Es Kotlin puro para poder probar la escala sin Android.
 *
 * El contenido se organiza en cm así:
 *  - Cuadro de prueba de 10 × 10 cm en (1, 1)–(11, 11).
 *  - Las piezas empiezan en y = [PIECES_TOP_CM].
 * Cada hoja muestra una "ventana" del contenido del tamaño del área imprimible.
 */
object PdfLayout {
    const val PT_PER_INCH = 72.0
    const val CM_PER_INCH = 2.54
    const val PT_PER_CM = PT_PER_INCH / CM_PER_INCH
    const val PAGE_W_PT = 612.0
    const val PAGE_H_PT = 792.0
    const val MARGIN_PT = 36.0 // 0.5 in: margen que casi todas las impresoras pueden imprimir
    const val TEST_SQUARE_CM = 10.0
    const val TEST_SQUARE_POS_CM = 1.0
    const val PIECES_TOP_CM = 13.0

    val printableWcm get() = (PAGE_W_PT - 2 * MARGIN_PT) / PT_PER_CM
    val printableHcm get() = (PAGE_H_PT - 2 * MARGIN_PT) / PT_PER_CM

    data class Page(val index: Int, val row: Int, val col: Int, val originXcm: Double, val originYcm: Double) {
        /** Etiqueta tipo "A1": letra = fila, número = columna. */
        val label: String get() = "${'A' + row}${col + 1}"
    }

    data class Plan(val rows: Int, val cols: Int, val pages: List<Page>)

    fun plan(contentWcm: Double, contentHcm: Double): Plan {
        val cols = max(1, ceil(contentWcm / printableWcm).toInt())
        val rows = max(1, ceil(contentHcm / printableHcm).toInt())
        val pages = ArrayList<Page>()
        var i = 0
        for (r in 0 until rows) for (c in 0 until cols) {
            pages += Page(i++, r, c, c * printableWcm, r * printableHcm)
        }
        return Plan(rows, cols, pages)
    }

    /** Quita las hojas por las que no pasa ninguna pieza (la primera siempre queda: trae el cuadro de prueba). */
    fun withoutBlankPages(plan: Plan, pieces: List<RenderPiece>): Plan {
        fun touches(page: Page): Boolean {
            val x0 = page.originXcm; val x1 = x0 + printableWcm
            val y0 = page.originYcm; val y1 = y0 + printableHcm
            return pieces.any { p ->
                if (p.bounds.maxX < x0 || p.bounds.minX > x1 || p.bounds.maxY < y0 || p.bounds.minY > y1) return@any false
                val poly = p.cutLine
                // Basta con que el contorno cruce la hoja, o que la hoja quede por completo dentro de la pieza.
                poly.indices.any { i ->
                    val a = poly[i]; val b = poly[(i + 1) % poly.size]
                    val n = max(1, ceil(a.dist(b)).toInt() * 2)
                    (0..n).any { k -> lerp(a, b, k.toDouble() / n).let { it.x in x0..x1 && it.y in y0..y1 } }
                } || inside(poly, Pt((x0 + x1) / 2, (y0 + y1) / 2))
            }
        }
        val kept = plan.pages.filter { it.index == 0 || touches(it) }
        return plan.copy(pages = kept.mapIndexed { i, p -> p.copy(index = i) })
    }

    private fun inside(poly: List<Pt>, p: Pt): Boolean {
        var c = false
        var j = poly.size - 1
        for (i in poly.indices) {
            val a = poly[i]; val b = poly[j]
            if ((a.y > p.y) != (b.y > p.y) && p.x < (b.x - a.x) * (p.y - a.y) / (b.y - a.y) + a.x) c = !c
            j = i
        }
        return c
    }

    /** Convierte un punto del contenido (cm) a coordenadas de la hoja (pt). */
    fun toPagePt(page: Page, p: Pt): Pt =
        Pt(MARGIN_PT + (p.x - page.originXcm) * PT_PER_CM, MARGIN_PT + (p.y - page.originYcm) * PT_PER_CM)

    /** Rectángulo del cuadro de prueba en la primera hoja, en pt: (izq, arriba, der, abajo). */
    fun testSquareOnFirstPagePt(): Bounds {
        val first = Page(0, 0, 0, 0.0, 0.0)
        val a = toPagePt(first, Pt(TEST_SQUARE_POS_CM, TEST_SQUARE_POS_CM))
        val b = toPagePt(first, Pt(TEST_SQUARE_POS_CM + TEST_SQUARE_CM, TEST_SQUARE_POS_CM + TEST_SQUARE_CM))
        return Bounds(a.x, a.y, b.x, b.y)
    }
}

/**
 * Calculadora de consumo de tela a partir de las piezas REALES del molde (con margen de costura).
 * Acomodo simple y conservador: piezas con el hilo paralelo al orillo (rectángulo envolvente),
 * en una sola capa o con la tela doblada a lo largo.
 */
object FabricCalculator {
    data class Result(val lengthCm: Double, val folded: Boolean, val fits: Boolean, val note: String)

    /**
     * @param pieces piezas preparadas (con margen), con el hilo vertical (eje Y = largo de la tela).
     * @param copies cuántas veces se corta cada pieza.
     * @param fabricWidthCm ancho de la tela de orillo a orillo.
     * @param extraPercent porcentaje extra por encogimiento y enderezar la tela.
     */
    fun estimate(pieces: List<Pair<RenderPiece, Int>>, fabricWidthCm: Double, extraPercent: Double): Result {
        val usable = fabricWidthCm - 2.0 // se descuenta 1 cm por cada orillo
        if (pieces.any { it.first.bias }) return bias(pieces, usable, extraPercent)
        val maxW = pieces.maxOf { it.first.bounds.width }
        // Opción A: tela doblada a lo largo (se cortan 2 piezas a la vez en espejo).
        val foldedW = usable / 2.0
        // Una pieza que se corta una sola vez ocupa la tela doblada igual que un par.
        val canFold = maxW <= foldedW
        val base: Double
        val folded: Boolean
        if (canFold) {
            folded = true
            base = shelfLength(pieces.map { it.first to (it.second + 1) / 2 }, foldedW)
        } else if (maxW <= usable) {
            folded = false
            base = shelfLength(pieces, usable)
        } else {
            return Result(0.0, false, false, "Alguna pieza es más ancha que la tela. Usa una tela más ancha.")
        }
        val total = base * (1 + extraPercent / 100.0)
        val how = if (folded) "con la tela doblada a lo largo" else "en una sola capa"
        return Result(total, folded, true, "Calculado $how, con las piezas a hilo y ${extraPercent.toInt()} % extra.")
    }

    /** Molde al sesgo: la tela va en una sola capa y cada pieza, ya abierta, se gira 45°. */
    private fun bias(pieces: List<Pair<RenderPiece, Int>>, usable: Double, extraPercent: Double): Result {
        val rects = pieces.flatMap { (p, n) ->
            if (!p.bias) List(n) { p.bounds.width to p.bounds.height }
            else {
                val whole = if (p.onFold) p.cutLine + p.cutLine.map { Pt(-it.x, it.y) } else p.cutLine
                val b = Bounds.of(whole.map { Pt((it.x - it.y) * DIAGONAL, (it.x + it.y) * DIAGONAL) })
                List(if (p.onFold) (n + 1) / 2 else n) { b.width to b.height }
            }
        }
        if (rects.any { it.first > usable }) return Result(0.0, false, false, "Al sesgo no cabe en este ancho. Usa una tela más ancha o corta al hilo.")
        val total = shelfLength(rects, usable) * (1 + extraPercent / 100.0)
        return Result(total, false, true, "Calculado en una sola capa, con las piezas al sesgo y ${extraPercent.toInt()} % extra.")
    }

    private const val DIAGONAL = 0.70710678118

    private fun shelfLength(items: List<Pair<RenderPiece, Int>>, width: Double): Double =
        shelfLength(items.flatMap { (p, n) -> List(n) { p.bounds.width to p.bounds.height } }, width)

    /** Acomoda rectángulos en "repisas": de izquierda a derecha y, si no caben, una fila nueva. */
    @JvmName("shelfOfRects")
    private fun shelfLength(items: List<Pair<Double, Double>>, width: Double): Double {
        val rects = items.sortedByDescending { it.second }
        var total = 0.0
        var rowW = 0.0
        var rowH = 0.0
        for ((w, h) in rects) {
            if (rowW + w > width && rowW > 0) {
                total += rowH; rowW = 0.0; rowH = 0.0
            }
            rowW += w + 1.0
            rowH = max(rowH, h)
        }
        return total + rowH
    }
}
