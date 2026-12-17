package com.rene.costup.pattern

/**
 * Acomoda las piezas en el papel. Prueba varios órdenes y se queda con el que gasta menos:
 * hojas carta al imprimir en casa, o largo de rollo en un plóter.
 *
 * El encabezado (cuadro de prueba y datos) ocupa la esquina de la primera hoja y también se respeta.
 */
object PrintPacking {
    private const val GAP = 1.0
    private const val FREE = 1000.0

    /** Rollos de plóter más comunes, de 36 y 42 pulgadas, en cm. */
    val ROLLS = listOf(91.4, 106.7)

    private class Box(val x0: Double, val y0: Double, val x1: Double, val y1: Double) {
        fun touches(x: Double, y: Double, w: Double, h: Double) = x < x1 + GAP - 1e-9 && x + w + GAP - 1e-9 > x0 && y < y1 + GAP - 1e-9 && y + h + GAP - 1e-9 > y0
    }

    /** Acomodo para hojas carta. */
    fun forLetter(pieces: List<RenderPiece>): List<RenderPiece> {
        val tries = orders(pieces).flatMap { o ->
            (2..6).mapNotNull { pack(o, FREE, it * PdfLayout.printableHcm, columns = true) } + (2..8).mapNotNull { pack(o, it * PdfLayout.printableWcm, FREE, columns = false) }
        } + listOf(RenderPrep.arrangeColumns(pieces, gapCm = GAP, left = GAP, top = PdfLayout.PIECES_TOP_CM))
        return tries.minBy { pages(it).pages.size }
    }

    fun pages(arranged: List<RenderPiece>): PdfLayout.Plan {
        val b = RenderPrep.boundsOf(arranged)
        return PdfLayout.withoutBlankPages(PdfLayout.plan(b.maxX + GAP / 2, b.maxY + GAP / 2), arranged)
    }

    /** Acomodo para un rollo: el más angosto en el que cabe la pieza más ancha. Devuelve también el ancho del rollo. */
    fun forRoll(pieces: List<RenderPiece>): Pair<List<RenderPiece>, Double> {
        val widest = pieces.maxOf { it.bounds.width } + 2 * GAP
        val roll = ROLLS.firstOrNull { widest <= it - EDGE } ?: (widest + EDGE)
        val best = orders(pieces).mapNotNull { pack(it, roll - EDGE, FREE, columns = false) }.minBy { RenderPrep.boundsOf(it).maxY }
        return best to roll
    }

    /** Lo que el plóter no alcanza a imprimir en las orillas. */
    private const val EDGE = 3.0

    private fun orders(pieces: List<RenderPiece>) = listOf(
        pieces.sortedByDescending { it.bounds.height },
        pieces.sortedByDescending { it.bounds.width },
        pieces.sortedByDescending { it.bounds.width * it.bounds.height },
    )

    /** Pone cada pieza en el primer hueco donde cabe, llenando por columnas o por filas. */
    private fun pack(order: List<RenderPiece>, maxW: Double, maxH: Double, columns: Boolean): List<RenderPiece>? {
        val placed = mutableListOf(Box(0.0, 0.0, PdfLayout.printableWcm, PdfLayout.PIECES_TOP_CM - GAP))
        return order.map { p ->
            val w = p.bounds.width; val h = p.bounds.height
            val xs = placed.map { it.x1 + GAP } + GAP
            val ys = placed.map { it.y1 + GAP } + GAP
            val spots = xs.distinct().flatMap { x -> ys.distinct().map { y -> Pt(x, y) } }
                .filter { s -> s.x + w <= maxW && s.y + h <= maxH && placed.none { it.touches(s.x, s.y, w, h) } }
            val at = spots.minWithOrNull(if (columns) compareBy({ it.x }, { it.y }) else compareBy({ it.y }, { it.x })) ?: return null
            placed += Box(at.x, at.y, at.x + w, at.y + h)
            p.translate(at.x - p.bounds.minX, at.y - p.bounds.minY)
        }
    }
}
