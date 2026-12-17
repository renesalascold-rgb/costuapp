package com.rene.costup.pattern

import kotlin.math.cos
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin

/**
 * CORPIÑO BASE DE MUJER: niveles, hombros, sisas, escotes y pinza de busto. De aquí salen las blusas,
 * camisas, vestidos y chalecos.
 *
 * Trazado PROPIO de Costup. La pinza de busto sale de comparar el talle delantero con el de espalda:
 * el costado del delantero es más largo justo lo que se come la pinza. No reproduce ningún libro. Hay
 * que probarlo en manta.
 *
 * Coordenadas en cm, y = 0 en la nuca, x = 0 en el centro, costado a la derecha. El delantero mide
 * 2 cm más que la espalda a cualquier altura, así los dos costados tienen la misma forma.
 */
internal class Bodice(
    m: Measurements,
    /** Holgura total en el pecho. */
    ease: Double,
    /** Cuánto se abre el escote sobre la línea del hombro. */
    wide: Double,
    /** Cuánto se mete el hombro hacia el cuello. Sin manga va más adentro. */
    inset: Double,
    /** Cuánto baja la sisa. Negativo = más alta, para prendas sin manga. */
    lower: Double = 0.0,
) {
    val warnings = mutableListOf<String>()
    val bust = m.getValue(MeasurementKey.CHEST)
    val waist = m.getValue(MeasurementKey.WAIST)
    val hip = m.getValue(MeasurementKey.HIP)
    val neck = m[MeasurementKey.NECK] ?: (bust / 4 + 13.0)
    val arm = m[MeasurementKey.ARM] ?: (bust * 0.31)
    private val talle = m.getValue(MeasurementKey.BACK_LENGTH)
    private val frontLength = m[MeasurementKey.FRONT_LENGTH]
    private val bustHeight = m[MeasurementKey.BUST_HEIGHT] ?: (bust * 0.2 + 9.0)
    val span = m[MeasurementKey.BUST_SPAN] ?: (bust * 0.2)

    // ---------- Niveles ----------
    val yScye = min(bust / 8 + 9.8 + ease * 0.1 + lower, talle - 11.0 + max(lower, 0.0))
    val yWaist = talle
    val yHip = talle + (m[MeasurementKey.WAIST_TO_HIP] ?: (hip * 0.2))
    val bustDart: Double
    val aBust = (bust + ease) / 4

    init {
        if (frontLength == null || m[MeasurementKey.BUST_HEIGHT] == null || m[MeasurementKey.BUST_SPAN] == null)
            warnings += "Faltan medidas de busto y se usaron estimadas. Con talle delantero, altura y separación de busto, la pinza queda en su lugar."
        val wanted = (frontLength ?: (talle + 3.0)) - talle
        bustDart = wanted.coerceIn(1.5, 7.0)
        if (frontLength != null && wanted !in 0.0..8.0) warnings += "Tu talle delantero y el de espalda difieren %.1f cm. Vuelve a tomar los dos.".format(wanted)
    }

    // ---------- Espalda ----------
    private val sB = Math.toRadians(18.0)
    private val dirB = Pt(cos(sB), sin(sB))
    val snpB = Pt(neck / 5 + 0.2, -2.1) + dirB * wide
    val shoulderLen = max((m.getValue(MeasurementKey.SHOULDERS) / 2 - inset - snpB.x) / cos(sB), 4.0)
    val tipB = snpB + dirB * shoulderLen
    val cbNeck = Pt(0.0, 1.0)
    val sideTopB = Pt(aBust - 1.0, yScye)
    val midB = Pt(min(tipB.x - 0.7, sideTopB.x - 2.0), yScye * 0.58)
    val armB = Parts.armhole(tipB, sB, midB, sideTopB, 0.65)
    val neckB = CubicSeg(cbNeck, Pt(snpB.x * 0.5, cbNeck.y), Pt(snpB.x * 0.84, snpB.y + 1.3), snpB)

    // ---------- Delantero: todo lo que queda arriba del busto sube lo que mide la pinza ----------
    private val sF = Math.toRadians(21.0)
    val dirF = Pt(cos(sF), sin(sF))
    private val snpBase = Pt(neck / 5 + 0.2, -0.5 - bustDart)
    val snpF = snpBase + dirF * wide
    val tipF = snpF + dirF * shoulderLen
    val sideTopF = Pt(aBust + 1.0, yScye - bustDart)
    val midF = Pt(min(tipF.x - 1.8, sideTopF.x - 3.0), tipF.y + (sideTopF.y - tipF.y) * 0.58)
    val armF = Parts.armhole(tipF, sF, midF, sideTopF, 0.75)
    /** Punta del busto. */
    val bp = Pt(span / 2, snpBase.y + bustHeight)

    /** Centro delantero del escote, [scoop] cm más abajo que la base del cuello. */
    fun frontNeck(scoop: Double) = Pt(0.0, snpBase.y + neck / 5 + scoop)

    fun roundNeck(cf: Pt): List<Seg> =
        listOf(CubicSeg(cf, Pt(snpF.x * 0.62, cf.y), Pt(snpF.x * 0.97, snpF.y + (cf.y - snpF.y) * 0.45), snpF))

    class FrontSide(val segs: List<Seg>, val dart: Dart)

    /**
     * Costado del delantero: un tramo corto bajo la sisa, la pinza de busto y, de ahí en adelante, la
     * misma curva que la espalda. [side] empieza a la altura de la sisa trasera.
     */
    fun frontSide(side: List<Seg>): FrontSide {
        val joined = Parts.cutFrom(side, BELOW_ARM)
        val legLow = joined.first().start
        val legUp = Pt(legLow.x, legLow.y - bustDart)
        val top = CubicSeg(sideTopF, lerp(sideTopF, legUp, 1.0 / 3), lerp(sideTopF, legUp, 2.0 / 3), legUp)
        val mid = lerp(legUp, legLow, 0.5)
        val apex = bp + (mid - bp).norm() * 2.5
        return FrontSide(listOf<Seg>(top, LineSeg(legUp, legLow)) + joined, Dart(legUp, apex, legLow))
    }

    /** Costado entallado: de la sisa a la cintura y de ahí a la cadera. [dx] corre la pieza: -1 espalda, +1 delantero. */
    fun shapedSide(dx: Double, waistW: Double, hipW: Double, end: Pt): List<Seg> {
        val a = Pt(aBust + dx, yScye); val w = Pt(waistW + dx, yWaist); val h = Pt(hipW + dx, yHip)
        return listOf(
            CubicSeg(a, a + Pt((w.x - a.x) * 0.4, (w.y - a.y) * 0.4), w - Pt(0.0, (w.y - a.y) * 0.3), w),
            CubicSeg(w, w + Pt(0.0, (h.y - w.y) * 0.35), h - Pt(0.0, (h.y - w.y) * 0.4), h),
            LineSeg(h, end),
        )
    }

    val sleeveBase get() = Parts.Sleeve(armF, armB, arm, capEase = 1.5, capRatio = 0.32, armEase = 4.0, end = 0.0, below = 9.0)

    companion object {
        const val BELOW_ARM = 5.0
        const val FOLD_DART = "Dobla la pinza de busto hacia abajo en el papel antes de recortar el costado, para que la orilla quede pareja."
        const val METHOD = "Trazado propio de Costup con proporciones de costura. Cose primero una prueba en manta."
        val REQUIRED = listOf(MeasurementKey.CHEST, MeasurementKey.WAIST, MeasurementKey.HIP, MeasurementKey.BACK_LENGTH, MeasurementKey.SHOULDERS)
        val CHECKS = listOf(MeasurementKey.FRONT_LENGTH, MeasurementKey.BUST_HEIGHT, MeasurementKey.BUST_SPAN, MeasurementKey.WAIST_TO_HIP, MeasurementKey.NECK)
    }
}

internal fun PatternBlock.require(m: Measurements) {
    val missing = required.filter { m[it] == null }
    if (missing.isNotEmpty()) throw MissingMeasurementException(missing)
}
