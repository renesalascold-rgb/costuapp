package com.rene.costup.pattern

import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin
import kotlin.math.tan

/**
 * CHALECO CLÁSICO DE HOMBRE: una fila de 5 botones, escote en V, picos al frente y espalda de forro
 * con cinta ajustadora.
 *
 * Trazado PROPIO de Costup, con proporciones habituales (cuartos de pecho, sisa según el pecho,
 * cuello entre 5). No reproduce ningún libro. Hay que probarlo en manta.
 *
 * Coordenadas en cm, y = 0 en la nuca. En la espalda x = 0 es el centro trasero y en el delantero
 * x = 0 es el centro delantero; en ambas el costado queda a la derecha.
 */
object VestBlock : PatternBlock {
    override val id = "chaleco_clasico"
    override val name = "Chaleco clásico"
    override val summary = "Escote en V, cinco botones y picos al frente."
    override val garment = Garment.VEST
    override val method = "Trazado propio de Costup con proporciones de sastrería. Cose primero una prueba en manta."
    override val required = listOf(
        MeasurementKey.CHEST, MeasurementKey.WAIST, MeasurementKey.BACK_LENGTH, MeasurementKey.SHOULDERS,
    )
    override val checks = listOf(MeasurementKey.NECK)

    /** Holgura total en el pecho y en la cintura. */
    const val CHEST_EASE = 8.0
    const val WAIST_EASE = 7.0
    const val OVERLAP = 1.8
    const val BUTTONS = 5

    override fun draft(m: Measurements): DraftResult {
        val missing = required.filter { m[it] == null }
        if (missing.isNotEmpty()) throw MissingMeasurementException(missing)
        val warnings = mutableListOf<String>()
        val chest = m.getValue(MeasurementKey.CHEST)
        val waist = m.getValue(MeasurementKey.WAIST)
        val talle = m.getValue(MeasurementKey.BACK_LENGTH)
        val shoulders = m.getValue(MeasurementKey.SHOULDERS)
        val neck = m[MeasurementKey.NECK] ?: (chest / 4 + 14.0)

        // ---------- Niveles y anchos ----------
        val yScye = min(chest / 8 + 12.5, talle - 12.0)      // sisa, ya bajada para chaleco
        val yWaist = talle
        val ySideHem = talle + 6.0
        val cbIn = 1.8                                        // entalle del centro trasero
        val backW = chest / 4 + CHEST_EASE / 8
        val frontW = chest / 4 + CHEST_EASE / 2 - CHEST_EASE / 8
        val neckW = neck / 5 + 0.5

        // Cuánto hay que entallar en la cintura (medio cuerpo) y cómo se reparte.
        val reduce = (backW - cbIn + frontW) - (waist / 2 + WAIST_EASE / 2)
        var backDart = if (reduce > 0) min(reduce * 0.25, 3.0) else 0.0
        var frontDart = if (reduce > 0) min(reduce * 0.19, 2.2) else 0.0
        if (backDart < 0.8) backDart = 0.0
        if (frontDart < 0.8) frontDart = 0.0
        val sideIn = (reduce - backDart - frontDart) / 2      // negativo = el costado abre
        if (sideIn > 4.0) warnings += "Hay mucha diferencia entre pecho y cintura. El costado queda muy curvo; pruébalo en manta."
        if (reduce < 0) warnings += "Tu cintura pide más tela que el pecho, así que el chaleco abre en el costado y no lleva pinzas."

        // ---------- Espalda ----------
        val nape = Pt(0.0, 0.0)
        val snpB = Pt(neckW, -2.2)
        val tipX = max(shoulders / 2 - 3.0, neckW + 7.0)
        val tipB = Pt(tipX, snpB.y + (tipX - neckW) * tan(Math.toRadians(20.0)))
        val shoulderLen = snpB.dist(tipB)
        val sideB = Pt(backW, yScye)
        val midB = Pt(min(tipX - 0.6, backW - 3.5), yScye * 0.6)
        val sideWaistB = Pt(backW - sideIn, yWaist)
        val sideHemB = Pt(sideWaistB.x + 0.9, ySideHem)
        val cbHem = Pt(cbIn - 0.2, yWaist + 7.5)
        val cbWaist = Pt(cbIn, yWaist)
        val cbTop = Pt(0.0, yScye * 0.45)

        val armB = armhole(tipB, Pt(-sin(Math.toRadians(20.0)), cos(Math.toRadians(20.0))), midB, sideB)
        val sideSegB = listOf(sideCurve(sideB, sideWaistB), LineSeg(sideWaistB, sideHemB))
        val backOutline = buildList<Seg> {
            add(CubicSeg(nape, Pt(neckW * 0.55, 0.0), Pt(neckW * 0.95, -0.7), snpB)) // 0 cuello
            add(LineSeg(snpB, tipB))                                                    // 1 hombro
            addAll(armB)                                                                // 2–3 sisa
            addAll(sideSegB)                                                            // 4–5 costado
            add(CubicSeg(sideHemB, Pt(backW * 0.6, ySideHem + 0.3), Pt(backW * 0.3, cbHem.y), cbHem)) // 6 bajo
            add(LineSeg(cbHem, cbWaist))                                                // 7–9 centro trasero
            add(CubicSeg(cbWaist, cbWaist - Pt(0.0, (yWaist - cbTop.y) * 0.35), cbTop + Pt(0.0, (yWaist - cbTop.y) * 0.35), cbTop))
            add(LineSeg(cbTop, nape))
        }
        val back = Piece(
            name = "Espalda",
            cutInstruction = "Cortar 4 en forro: 2 de fuera, 2 de dentro",
            outline = backOutline,
            darts = diamond(backW * 0.48, yScye + 4.0, yWaist, yWaist + 6.0, backDart),
            grainStart = Pt(5.0, yScye * 0.5), grainEnd = Pt(5.0, yWaist - 4.0),
            notches = listOf(Notch(midB, 2), Notch(sideWaistB), Notch(cbWaist)),
            labelAt = Pt(6.5, yScye * 0.55),
            points = mapOf(
                "nape" to nape, "snp" to snpB, "tip" to tipB, "side" to sideB, "sideWaist" to sideWaistB,
                "sideHem" to sideHemB, "cbWaist" to cbWaist,
            ),
            guides = listOf(Guide(listOf(Pt(backW * 0.5, yWaist - 1.0), Pt(sideWaistB.x + 0.1, yWaist - 1.0)), "Cinta")),
            cuts = mapOf(Fabric.LINING to 4),
        )

        // ---------- Delantero ----------
        val slope = Math.toRadians(22.0)
        val snpF = Pt(neckW, -1.0)
        val tipF = snpF + Pt(cos(slope), sin(slope)) * shoulderLen
        val sideF = Pt(frontW, yScye)
        val midF = Pt(min(min(tipF.x - 1.8, shoulders / 2 - 4.6), frontW - 5.0), yScye * 0.66)
        val sideWaistF = Pt(frontW - sideIn, yWaist)
        val sideHemF = Pt(sideWaistF.x + 0.9, ySideHem)
        val breakPt = Pt(-OVERLAP, yScye + 1.0)
        val edgeEnd = Pt(-OVERLAP, yWaist + 6.0)
        val point = Pt(5.0, yWaist + 12.5)

        val armF = armhole(tipF, Pt(-sin(slope), cos(slope)), midF, sideF)
        val neckSeg = Curves.bulge(breakPt, snpF, 0.6, Pt(1.0, 0.3))
        val frontOutline = buildList<Seg> {
            add(LineSeg(snpF, tipF))                                    // 0 hombro
            addAll(armF)                                                // 1–2 sisa
            add(sideCurve(sideF, sideWaistF))                           // 3–4 costado
            add(LineSeg(sideWaistF, sideHemF))
            add(LineSeg(sideHemF, point))                               // 5 bajo
            add(Curves.bulge(point, edgeEnd, 0.4, Pt(-1.0, 1.0)))       // 6 pico
            add(LineSeg(edgeEnd, breakPt))                              // 7 orilla
            add(neckSeg)                                                // 8 escote
        }
        val first = breakPt.y + 1.5
        val last = yWaist + 4.5
        val buttons = (0 until BUTTONS).map { Mark(Pt(0.0, first + (last - first) * it / (BUTTONS - 1)), "${it + 1}") }
        val dartX = frontW * 0.44
        val welt = listOf(Pt(dartX - 4.0, yWaist + 1.2), Pt(dartX + 7.0, yWaist - 0.3))
        val breast = listOf(Pt(dartX - 3.0, yScye + 2.6), Pt(dartX + 5.5, yScye + 1.2))
        val front = Piece(
            name = "Delantero",
            cutInstruction = "Cortar 2 en tela y 2 en forro",
            outline = frontOutline,
            darts = diamond(dartX, yScye + 6.0, yWaist, yWaist + 7.0, frontDart),
            grainStart = Pt(4.5, yScye + 2.0), grainEnd = Pt(4.5, yWaist + 4.0),
            notches = listOf(Notch(midF), Notch(sideWaistF), Notch(breakPt)),
            labelAt = Pt(neckW + 0.8, yScye * 0.5),
            points = mapOf(
                "snp" to snpF, "tip" to tipF, "side" to sideF, "sideWaist" to sideWaistF, "sideHem" to sideHemF,
                "break" to breakPt, "point" to point,
            ),
            guides = listOf(
                Guide(listOf(Pt(0.0, breakPt.y), Pt(0.0, edgeEnd.y + 0.8)), "Centro"),
                Guide(welt, "Bolsillo"), Guide(breast, "Bolsillo de pecho (opcional)"),
            ),
            marks = buttons,
            cuts = mapOf(Fabric.MAIN to 2, Fabric.LINING to 2),
        )

        // ---------- Vista del delantero ----------
        val shoulderIn = snpF + Pt(cos(slope), sin(slope)) * min(4.0, shoulderLen * 0.4)
        val fx = 7.5
        val facingHem = lerp(point, sideHemF, (fx - point.x) / (sideHemF.x - point.x))
        val bend = Pt(fx, yScye + 7.0)
        val facing = Piece(
            name = "Vista delantera",
            cutInstruction = "Cortar 2 en tela y 2 en entretela",
            outline = listOf(
                LineSeg(snpF, shoulderIn),
                CubicSeg(shoulderIn, shoulderIn + Pt(-1.8, 9.0), bend - Pt(0.0, 8.0), bend),
                LineSeg(bend, facingHem), LineSeg(facingHem, point),
                Curves.bulge(point, edgeEnd, 0.4, Pt(-1.0, 1.0)), LineSeg(edgeEnd, breakPt), neckSeg,
            ),
            darts = emptyList(),
            grainStart = Pt(0.6, yScye + 6.0), grainEnd = Pt(0.6, yWaist + 3.0),
            notches = listOf(Notch(breakPt)),
            labelAt = Pt(1.2, yScye + 9.0), points = emptyMap(),
            cuts = mapOf(Fabric.MAIN to 2, Fabric.INTERFACING to 2),
        )

        val pieces = listOf(
            front, back, facing,
            strip("Cartera de bolsillo", "Cortar 2. Doblar a lo largo", 6.0, 13.0, mapOf(Fabric.MAIN to 2, Fabric.INTERFACING to 2)),
            strip("Cinta ajustadora", "Cortar 2. Doblar a lo largo", 5.0, 30.0, mapOf(Fabric.LINING to 2)),
        )
        if (m[MeasurementKey.NECK] == null) warnings += "Sin la medida de cuello se usó una estimada (%.0f cm).".format(neck)
        if (abs(tipX - (shoulders / 2 - 3.0)) > 0.01) warnings += "La espalda es muy angosta para tu cuello. Revisa esas dos medidas."
        return DraftResult(pieces, warnings)
    }

    /** Sisa: sale perpendicular al hombro, baja vertical y llega horizontal al costado. */
    private fun armhole(tip: Pt, dir: Pt, mid: Pt, side: Pt): List<Seg> {
        val h1 = mid.y - tip.y
        val h2 = side.y - mid.y
        return listOf(
            CubicSeg(tip, tip + dir * (h1 * 0.35), mid - Pt(0.0, h1 * 0.4), mid),
            CubicSeg(mid, mid + Pt(0.0, h2 * 0.75), side - Pt((side.x - mid.x) * 0.6, 0.0), side),
        )
    }

    private fun sideCurve(a: Pt, b: Pt): Seg {
        val h = b.y - a.y
        return CubicSeg(a, a + Pt((b.x - a.x) * 0.3, h * 0.35), b - Pt(0.0, h * 0.3), b)
    }

    /** Pinza de rombo: dos puntas (arriba y abajo) y ancho máximo en la cintura. */
    private fun diamond(x: Double, top: Double, waist: Double, bottom: Double, w: Double): List<Dart> {
        if (w <= 0.0) return emptyList()
        val a = Pt(x - w / 2, waist); val b = Pt(x + w / 2, waist)
        return listOf(Dart(a, Pt(x, top), b), Dart(a, Pt(x, bottom), b))
    }

    private fun strip(name: String, cut: String, w: Double, h: Double, cuts: Map<Fabric, Int>): Piece {
        val a = Pt(0.0, 0.0); val b = Pt(w, 0.0); val c = Pt(w, h); val d = Pt(0.0, h)
        return Piece(
            name = name, cutInstruction = cut,
            outline = listOf(LineSeg(a, b), LineSeg(b, c), LineSeg(c, d), LineSeg(d, a)),
            darts = emptyList(), grainStart = Pt(0.7, 1.5), grainEnd = Pt(0.7, h - 1.5), notches = emptyList(),
            labelAt = Pt(1.2, 3.5), points = emptyMap(),
            guides = listOf(Guide(listOf(Pt(w / 2, 0.0), Pt(w / 2, h)), "Doblez")), cuts = cuts,
        )
    }
}
