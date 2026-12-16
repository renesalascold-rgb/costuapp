package com.rene.costup.pattern

import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin
import kotlin.math.tan

/**
 * CHALECOS DE HOMBRE: clásico (5 botones y picos), cruzado (6 botones, bajo recto) y de trabajo
 * (holgado, sin pinzas, con bolsillos de parche).
 *
 * Trazado PROPIO de Costup, con proporciones habituales (cuartos de pecho, sisa según el pecho,
 * cuello entre 5). No reproduce ningún libro. Hay que probarlo en manta.
 *
 * Coordenadas en cm, y = 0 en la nuca. En la espalda x = 0 es el centro trasero y en el delantero
 * x = 0 es el centro delantero; en ambas el costado queda a la derecha.
 */
sealed class VestBlock(
    final override val id: String,
    final override val name: String,
    final override val summary: String,
    final override val garment: Garment,
    /** Holgura total en el pecho y mínima en la cintura. */
    val chestEase: Double,
    val waistEase: Double,
    /** Del centro a la orilla. */
    private val overlap: Double,
    private val rows: Int,
    private val double: Boolean = false,
    /** Entallado con pinzas, forro atrás y cinta ajustadora. */
    val fitted: Boolean = true,
    private val points: Boolean = false,
    /** Dónde cierra el escote, respecto a la sisa. */
    private val breakDy: Double = 1.0,
    private val extraLength: Double = 0.0,
) : PatternBlock {

    data object Classic : VestBlock(
        "chaleco_clasico", "Chaleco clásico", "Escote en V, cinco botones y picos al frente.", Garment.VEST,
        chestEase = 8.0, waistEase = 7.0, overlap = 1.8, rows = 5, points = true,
    )

    data object DoubleBreasted : VestBlock(
        "chaleco_cruzado", "Chaleco cruzado", "Seis botones en dos filas y bajo recto.", Garment.VEST_DOUBLE,
        chestEase = 8.0, waistEase = 7.0, overlap = 6.5, rows = 3, double = true, breakDy = 2.0,
    )

    data object Work : VestBlock(
        "chaleco_trabajo", "Chaleco de trabajo", "Holgado, con bolsillos de parche. Sin pinzas.", Garment.VEST_WORK,
        chestEase = 14.0, waistEase = 12.0, overlap = 2.0, rows = 5, fitted = false, breakDy = -7.0, extraLength = 6.0,
    )

    override val method = "Trazado propio de Costup con proporciones de sastrería. Cose primero una prueba en manta."
    override val required = listOf(
        MeasurementKey.CHEST, MeasurementKey.WAIST, MeasurementKey.BACK_LENGTH, MeasurementKey.SHOULDERS,
    )
    override val checks = listOf(MeasurementKey.NECK)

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
        val ySideHem = talle + 6.0 + extraLength
        val cbIn = if (fitted) 1.8 else 0.0                                        // entalle del centro trasero
        val backW = chest / 4 + chestEase / 8
        val frontW = chest / 4 + chestEase / 2 - chestEase / 8
        val neckW = neck / 5 + 0.5

        // Cuánto hay que entallar en la cintura (medio cuerpo) y cómo se reparte.
        val reduce = (backW - cbIn + frontW) - (waist / 2 + waistEase / 2)
        var backDart = if (reduce > 0) min(reduce * 0.25, 3.0) else 0.0
        var frontDart = if (reduce > 0) min(reduce * 0.19, 2.2) else 0.0
        if (backDart < 0.8 || !fitted) backDart = 0.0
        if (frontDart < 0.8 || !fitted) frontDart = 0.0
        val sideIn = if (fitted) (reduce - backDart - frontDart) / 2 else min(reduce / 2, 0.8)      // negativo = el costado abre
        if (sideIn > 4.0) warnings += "Hay mucha diferencia entre pecho y cintura. El costado queda muy curvo; pruébalo en manta."
        if (reduce < 0) warnings += "Tu cintura pide más tela que el pecho, así que el chaleco abre en el costado."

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
        val cbHem = Pt(max(cbIn - 0.2, 0.0), yWaist + 7.5 + extraLength)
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
            cutInstruction = if (fitted) "Cortar 4 en forro: 2 de fuera, 2 de dentro" else "Cortar 2 en tela y 2 en forro",
            outline = backOutline,
            darts = diamond(backW * 0.48, yScye + 4.0, yWaist, yWaist + 6.0, backDart),
            grainStart = Pt(5.0, yScye * 0.5), grainEnd = Pt(5.0, yWaist - 4.0),
            notches = listOf(Notch(midB, 2), Notch(sideWaistB), Notch(cbWaist)),
            labelAt = Pt(6.5, yScye * 0.55),
            points = mapOf(
                "nape" to nape, "snp" to snpB, "tip" to tipB, "side" to sideB, "sideWaist" to sideWaistB,
                "sideHem" to sideHemB, "cbWaist" to cbWaist,
            ),
            guides = if (fitted) listOf(Guide(listOf(Pt(backW * 0.5, yWaist - 1.0), Pt(sideWaistB.x + 0.1, yWaist - 1.0)), "Cinta")) else emptyList(),
            cuts = if (fitted) mapOf(Fabric.LINING to 4) else mapOf(Fabric.MAIN to 2, Fabric.LINING to 2),
        )

        // ---------- Delantero ----------
        val slope = Math.toRadians(22.0)
        val snpF = Pt(neckW, -1.0)
        val tipF = snpF + Pt(cos(slope), sin(slope)) * shoulderLen
        val sideF = Pt(frontW, yScye)
        val midF = Pt(min(min(tipF.x - 1.8, shoulders / 2 - 4.6), frontW - 5.0), yScye * 0.66)
        val sideWaistF = Pt(frontW - sideIn, yWaist)
        val sideHemF = Pt(sideWaistF.x + 0.9, ySideHem)
        val breakPt = Pt(-overlap, yScye + breakDy)
        // Con picos la orilla se abre hacia abajo; sin ellos, la esquina solo va redondeada.
        val edgeEnd = Pt(-overlap, yWaist + (if (points) 6.0 else 6.5) + extraLength)
        val point = if (points) Pt(5.0, yWaist + 12.5) else Pt(-overlap + 1.5, yWaist + 8.0 + extraLength)

        val armF = armhole(tipF, Pt(-sin(slope), cos(slope)), midF, sideF)
        val neckSeg = Curves.bulge(breakPt, snpF, if (double) 1.2 else 0.6, Pt(1.0, 0.3))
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
        val first = breakPt.y + if (double) 2.5 else 1.5
        val last = yWaist + (if (double) 3.0 else 4.5) + extraLength * 0.5
        val columns = if (double) listOf(-(overlap - 1.8), overlap - 1.8) else listOf(0.0)
        val buttons = (0 until rows).flatMap { r -> columns.map { Pt(it, first + (last - first) * r / (rows - 1)) } }
            .mapIndexed { i, p -> Mark(p, "${i + 1}") }
        val dartX = frontW * 0.44
        val welt = listOf(Pt(dartX - 4.0, yWaist + 1.2), Pt(dartX + 7.0, yWaist - 0.3))
        val breast = listOf(Pt(dartX - 3.0, yScye + 2.6), Pt(dartX + 5.5, yScye + 1.2))
        val px = dartX - 4.0
        val py = ySideHem - PATCH_H - 2.5
        val patch = listOf(Pt(px, py), Pt(px + PATCH_W, py), Pt(px + PATCH_W, py + PATCH_H), Pt(px, py + PATCH_H), Pt(px, py))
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
            ) + if (fitted) listOf(Guide(welt, "Bolsillo"), Guide(breast, "Bolsillo de pecho (opcional)"))
            else listOf(Guide(patch, "Bolsillo de parche")),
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
            labelAt = Pt(min(1.2, 1.2 - overlap + 1.8), yScye + 9.0), points = emptyMap(),
            cuts = mapOf(Fabric.MAIN to 2, Fabric.INTERFACING to 2),
        )

        val pieces = listOf(
            front, back, facing,
        ) + if (!fitted) listOf(
            strip("Bolsillo de parche", "Cortar 2. Margen de 3 cm arriba", PATCH_W, PATCH_H, mapOf(Fabric.MAIN to 2), fold = false, top = 3.0),
        ) else listOf(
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

    private fun strip(name: String, cut: String, w: Double, h: Double, cuts: Map<Fabric, Int>, fold: Boolean = true, top: Double? = null): Piece {
        val a = Pt(0.0, 0.0); val b = Pt(w, 0.0); val c = Pt(w, h); val d = Pt(0.0, h)
        return Piece(
            name = name, cutInstruction = cut,
            outline = listOf(LineSeg(a, b), LineSeg(b, c), LineSeg(c, d), LineSeg(d, a)),
            darts = emptyList(), grainStart = Pt(0.7, 1.5), grainEnd = Pt(0.7, h - 1.5), notches = emptyList(),
            labelAt = Pt(1.2, 3.5), points = emptyMap(),
            guides = if (fold) listOf(Guide(listOf(Pt(w / 2, 0.0), Pt(w / 2, h)), "Doblez")) else emptyList(), cuts = cuts,
            allowances = top?.let { mapOf(0 to it) } ?: emptyMap(),
        )
    }

    private companion object {
        const val PATCH_W = 14.0
        const val PATCH_H = 15.0
    }
}
