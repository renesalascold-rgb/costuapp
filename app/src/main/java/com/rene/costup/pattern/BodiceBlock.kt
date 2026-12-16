package com.rene.costup.pattern

import kotlin.math.cos
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin

/**
 * BLUSAS Y VESTIDOS con pinza de busto: blusa sin manga, blusa de manga corta, vestido línea A y
 * vestido entallado.
 *
 * Trazado PROPIO de Costup. La pinza de busto sale de comparar el talle delantero con el de espalda:
 * el costado del delantero es más largo justo lo que se come la pinza. No reproduce ningún libro. Hay
 * que probarlo en manta.
 *
 * Coordenadas en cm, y = 0 en la nuca, x = 0 en el centro, costado a la derecha. El delantero mide
 * 2 cm más que la espalda a cualquier altura, así los dos costados tienen la misma forma.
 */
sealed class BodiceBlock(
    final override val id: String,
    final override val name: String,
    final override val summary: String,
    final override val garment: Garment,
    /** Holgura total en el pecho. */
    val ease: Double,
    private val dress: Boolean = false,
    /** Entallado con pinzas en la cintura, cierre atrás y forro. */
    private val fitted: Boolean = false,
    private val sleeves: Boolean = false,
    /** Cuánto baja el escote delantero. */
    private val scoop: Double = 3.0,
) : PatternBlock {

    data object Shell : BodiceBlock(
        "blusa_sin_manga", "Blusa sin manga", "Suelta, cuello redondo y pinza de busto.", Garment.SHELL, ease = 10.0,
    )

    data object ShortSleeve : BodiceBlock(
        "blusa_manga_corta", "Blusa de manga corta", "Recta, con pinza de busto y manga corta.", Garment.BLOUSE, ease = 11.0, sleeves = true, scoop = 2.0,
    )

    data object DressA : BodiceBlock(
        "vestido_linea_a", "Vestido línea A", "Sin manga, abre desde la sisa. Sin cierre.", Garment.DRESS_A, ease = 9.0, dress = true, scoop = 4.0,
    )

    data object DressFitted : BodiceBlock(
        "vestido_entallado", "Vestido entallado", "Pinzas, forro, cierre atrás y abertura.", Garment.DRESS_FITTED, ease = 6.0, dress = true, fitted = true, scoop = 3.0,
    )

    final override val gender = Gender.WOMEN
    override val method = "Trazado propio de Costup con proporciones de costura. Cose primero una prueba en manta."
    override val required = listOfNotNull(
        MeasurementKey.CHEST, MeasurementKey.WAIST, MeasurementKey.HIP, MeasurementKey.BACK_LENGTH, MeasurementKey.SHOULDERS,
        MeasurementKey.SKIRT_LENGTH.takeIf { dress },
    )
    override val checks = listOfNotNull(
        MeasurementKey.FRONT_LENGTH, MeasurementKey.BUST_HEIGHT, MeasurementKey.BUST_SPAN, MeasurementKey.WAIST_TO_HIP,
        MeasurementKey.NECK, MeasurementKey.ARM.takeIf { sleeves },
    )

    /** Embebido total de la copa de la manga. */
    val capEase get() = if (sleeves) 1.5 else 0.0

    override fun draft(m: Measurements): DraftResult {
        val missing = required.filter { m[it] == null }
        if (missing.isNotEmpty()) throw MissingMeasurementException(missing)
        val warnings = mutableListOf<String>()
        val bust = m.getValue(MeasurementKey.CHEST)
        val waist = m.getValue(MeasurementKey.WAIST)
        val hip = m.getValue(MeasurementKey.HIP)
        val talle = m.getValue(MeasurementKey.BACK_LENGTH)
        val shoulders = m.getValue(MeasurementKey.SHOULDERS)
        val neck = m[MeasurementKey.NECK] ?: (bust / 4 + 13.0)
        val front0 = m[MeasurementKey.FRONT_LENGTH]
        val bustHeight = m[MeasurementKey.BUST_HEIGHT] ?: (bust * 0.2 + 9.0)
        val span = m[MeasurementKey.BUST_SPAN] ?: (bust * 0.2)
        if (front0 == null || m[MeasurementKey.BUST_HEIGHT] == null || m[MeasurementKey.BUST_SPAN] == null)
            warnings += "Faltan medidas de busto y se usaron estimadas. Con talle delantero, altura y separación de busto, la pinza queda en su lugar."

        // ---------- Niveles ----------
        val yScye = min(bust / 8 + 9.8 + ease * 0.1 - if (sleeves) 0.0 else 1.0, talle - 11.0)
        val yWaist = talle
        val yHip = talle + (m[MeasurementKey.WAIST_TO_HIP] ?: (hip * 0.2))
        val yHem = if (dress) max(talle + m.getValue(MeasurementKey.SKIRT_LENGTH), yHip + 8.0) else yHip + 3.0
        // Pinza de busto
        val intakeWanted = (front0 ?: (talle + 3.0)) - talle
        val bustDart = intakeWanted.coerceIn(1.5, 7.0)
        if (front0 != null && intakeWanted !in 0.0..8.0) warnings += "Tu talle delantero y el de espalda difieren %.1f cm. Vuelve a tomar los dos.".format(intakeWanted)

        // ---------- Anchos (promedio de delantero y espalda) ----------
        val aBust = (bust + ease) / 4
        val aHip = max((hip + if (fitted) 5.0 else 6.0) / 4, if (fitted) 0.0 else aBust)
        val reduce = aBust - (waist + WAIST_EASE) / 4
        var waistDart = 0.0
        val sideIn: Double
        if (fitted) {
            if (reduce > 0) {
                waistDart = min(reduce * 0.62, 4.5)
                if (waistDart < 1.0) waistDart = 0.0
            }
            sideIn = reduce - waistDart
            if (sideIn > 4.0) warnings += "Hay mucha diferencia entre busto y cintura. El costado queda muy curvo; pruébalo en manta."
        } else sideIn = if (dress) 0.0 else min(1.2, max(reduce, -50.0))
        val aWaist = aBust - sideIn
        // Línea A: una sola recta de la sisa al bajo, que libra la cadera.
        val slope = max(0.10, (aHip - aBust) / (yHip - yScye))
        val flared = dress && !fitted
        val aHem = when { flared -> aBust + slope * (yHem - yScye); fitted -> aHip - 1.0; else -> aHip }
        val lift = if (flared) slope * (aHem - 1.0) * 0.55 else 0.0

        /** Costado desde la altura [y0] (sisa) hasta el bajo, corrido [dx]. */
        fun side(y0: Double, dx: Double): List<Seg> {
            val a = Pt(aBust + dx, yScye)
            val h = Pt(aHip + dx, yHip)
            val e = Pt(aHem + dx, yHem - lift)
            if (flared) return listOf(LineSeg(Pt(a.x, y0), e))
            val w = Pt(aWaist + dx, yWaist)
            return listOf(
                CubicSeg(Pt(a.x, y0), Pt(a.x, y0) + Pt((w.x - a.x) * 0.4, (w.y - y0) * 0.4), w - Pt(0.0, (w.y - y0) * 0.3), w),
                CubicSeg(w, w + Pt(0.0, (h.y - w.y) * 0.35), h - Pt(0.0, (h.y - w.y) * 0.4), h),
                LineSeg(h, e),
            )
        }
        fun hem(end: Pt, centre: Pt): Seg =
            if (lift == 0.0) LineSeg(end, centre) else CubicSeg(end, end + Pt(-end.x * 0.35, end.x * 0.35 * slope), Pt(end.x * 0.4, centre.y), centre)

        // ---------- Espalda ----------
        val wide = if (sleeves) 0.8 else 1.8                         // escote más abierto que el cuello
        val sB = Math.toRadians(18.0)
        val dirB = Pt(cos(sB), sin(sB))
        val snpB = Pt(neck / 5 + 0.2, -2.1) + dirB * wide
        val shoulderLen = max((shoulders / 2 - (if (sleeves) 0.3 else 2.2) - snpB.x) / cos(sB), 4.0)
        val tipB = snpB + dirB * shoulderLen
        val cbNeck = Pt(0.0, 1.0)
        val sideTopB = Pt(aBust - 1.0, yScye)
        val midB = Pt(min(tipB.x - 0.7, sideTopB.x - 2.0), yScye * 0.58)
        val armB = armhole(tipB, sB, midB, sideTopB, 0.65)
        val sideB = side(yScye, -1.0)
        val neckB = CubicSeg(cbNeck, Pt(snpB.x * 0.5, cbNeck.y), Pt(snpB.x * 0.84, snpB.y + 1.3), snpB)
        val cbHem = Pt(0.0, yHem)
        val hemAllow = if (dress) 4.0 else 2.5
        val backN = 4 + sideB.size
        val xDartB = (aWaist - 1.0) * 0.48
        val back = Piece(
            name = "Espalda", cutInstruction = if (fitted) "Cortar 2 en espejo" else "Cortar 1 al doblez",
            outline = listOf<Seg>(LineSeg(snpB, tipB)) + armB + sideB + hem(sideB.last().end, cbHem) + LineSeg(cbHem, cbNeck) + neckB,
            darts = diamond(xDartB, yScye + 2.0, yWaist, yWaist + 13.0, waistDart),
            grainStart = Pt(3.5, yScye), grainEnd = Pt(3.5, yHem - 8.0),
            notches = listOfNotNull(Notch(midB, 2), if (flared) null else Notch(Pt(aWaist - 1.0, yWaist), 2)),
            labelAt = Pt(5.0, yScye + 1.0),
            points = mapOf("side" to sideTopB, "waist" to Pt(aWaist - 1.0, yWaist), "hip" to Pt((if (flared) aBust + slope * (yHip - yScye) else aHip) - 1.0, yHip), "snp" to snpB, "tip" to tipB),
            guides = if (fitted) listOfNotNull(
                Guide(listOf(Pt(0.3, cbNeck.y), Pt(0.3, yHip - 2.0)), "Cierre"),
                Guide(listOf(Pt(0.3, yHem - min((yHem - yHip) * 0.5, 20.0)), Pt(0.3, yHem)), "Abertura"),
            ) else listOf(Guide(listOf(cbNeck, cbHem), "Doblez"), Guide(listOf(Pt(0.4, cbNeck.y), Pt(0.4, cbNeck.y + 12.0)), "Abertura del cuello")),
            cuts = if (fitted) mapOf(Fabric.MAIN to 2, Fabric.LINING to 2) else mapOf(Fabric.MAIN to 1),
            allowances = mapOf(backN - 1 to hemAllow, backN to if (fitted) 2.0 else 0.0), onFold = !fitted,
        )

        // ---------- Delantero ----------
        // Todo lo que queda arriba del busto sube lo que mide la pinza.
        val yScyeF = yScye - bustDart
        val sF = Math.toRadians(21.0)
        val dirF = Pt(cos(sF), sin(sF))
        val snpBase = Pt(neck / 5 + 0.2, -0.5 - bustDart)
        val snpF = snpBase + dirF * wide
        val tipF = snpF + dirF * shoulderLen
        val sideTopF = Pt(aBust + 1.0, yScyeF)
        val midF = Pt(min(tipF.x - 1.8, sideTopF.x - 3.0), tipF.y + (yScyeF - tipF.y) * 0.58)
        val armF = armhole(tipF, sF, midF, sideTopF, 0.75)
        val cfNeck = Pt(0.0, snpBase.y + neck / 5 + scoop)
        val neckF = CubicSeg(cfNeck, Pt(snpF.x * 0.62, cfNeck.y), Pt(snpF.x * 0.97, snpF.y + (cfNeck.y - snpF.y) * 0.45), snpF)
        val bp = Pt(span / 2, snpBase.y + bustHeight)
        // Costado: un tramo recto corto, la pinza, y de ahí en adelante la misma curva que la espalda.
        val below = 5.0
        val upper = Pt(sideTopF.x, yScyeF)
        val sideF = side(yScye, 1.0)
        val joined = cutFrom(sideF, below)                           // el costado sin sus primeros 5 cm
        val legLow = joined.first().start
        val legUp = Pt(legLow.x, legLow.y - bustDart)
        val top = CubicSeg(upper, lerp(upper, legUp, 1.0 / 3), lerp(upper, legUp, 2.0 / 3), legUp)
        val mid = lerp(legUp, legLow, 0.5)
        val apex = bp + (mid - bp).norm() * 2.5
        val frontOutline = listOf<Seg>(LineSeg(snpF, tipF)) + armF + top + LineSeg(legUp, legLow) + joined +
            hem(joined.last().end, Pt(0.0, yHem)) + LineSeg(Pt(0.0, yHem), cfNeck) + neckF
        val n = 5 + joined.size
        val front = Piece(
            name = "Delantero", cutInstruction = "Cortar 1 al doblez",
            outline = frontOutline,
            darts = listOf(Dart(legUp, apex, legLow)) + diamond(span / 2, max(bp.y + 3.0, yWaist - 14.0), yWaist, yWaist + 10.0, waistDart),
            grainStart = Pt(3.5, yScye + 3.0), grainEnd = Pt(3.5, yHem - 8.0),
            notches = listOfNotNull(Notch(midF), if (flared) null else Notch(Pt(aWaist + 1.0, yWaist))),
            labelAt = Pt(5.0, cfNeck.y + 5.0),
            points = mapOf("side" to sideTopF, "waist" to Pt(aWaist + 1.0, yWaist), "hip" to Pt((if (flared) aBust + slope * (yHip - yScye) else aHip) + 1.0, yHip), "snp" to snpF, "bust" to bp),
            guides = listOf(Guide(listOf(cfNeck, Pt(0.0, yHem)), "Doblez")), marks = listOf(Mark(bp, "Busto")),
            cuts = if (fitted) mapOf(Fabric.MAIN to 1, Fabric.LINING to 1) else mapOf(Fabric.MAIN to 1),
            allowances = mapOf(n to hemAllow, n + 1 to 0.0), onFold = true,
        )

        val pieces = mutableListOf(front, back)
        if (sleeves) pieces += sleeve(m, armF.sumOf { it.length() }, armB.sumOf { it.length() }, bust, warnings)
        if (!fitted) {
            pieces += bias(if (sleeves) 1 else 3)
            val opening = 2 * (neckF.length() + neckB.length())
            warnings += "El escote mide %.0f cm. Con la abertura de atrás y un botón pasa la cabeza.".format(opening)
        }
        warnings += "Dobla la pinza de busto hacia abajo en el papel antes de recortar el costado, para que la orilla quede pareja."
        return DraftResult(pieces, warnings)
    }

    private fun armhole(tip: Pt, slope: Double, mid: Pt, side: Pt, hollow: Double): List<Seg> {
        val dir = Pt(-sin(slope), cos(slope))
        val h1 = mid.y - tip.y
        val h2 = side.y - mid.y
        return listOf(
            CubicSeg(tip, tip + dir * (h1 * 0.35), mid - Pt(0.0, h1 * 0.4), mid),
            CubicSeg(mid, mid + Pt(0.0, h2 * hollow), side - Pt((side.x - mid.x) * 0.65, 0.0), side),
        )
    }

    /** Quita los primeros [d] cm de un costado. */
    private fun cutFrom(segs: List<Seg>, d: Double): List<Seg> {
        val first = segs.first()
        val rest = if (first is CubicSeg) {
            first.split(TrouserBlock.bisect(0.0, 1.0) { first.split(max(it, 1e-6)).first.length() - d }).second
        } else LineSeg(lerp(first.start, first.end, d / first.length()), first.end)
        return listOf<Seg>(rest) + segs.drop(1)
    }

    private fun diamond(x: Double, top: Double, waist: Double, bottom: Double, w: Double): List<Dart> {
        if (w <= 0.0) return emptyList()
        val a = Pt(x - w / 2, waist); val b = Pt(x + w / 2, waist)
        return listOf(Dart(a, Pt(x, top), b), Dart(a, Pt(x, bottom), b))
    }

    private fun sleeve(m: Measurements, lenF: Double, lenB: Double, bust: Double, warnings: MutableList<String>): Piece {
        val arm = m[MeasurementKey.ARM] ?: (bust * 0.31)
        if (m[MeasurementKey.ARM] == null) warnings += "Sin la medida de brazo se usó una estimada (%.0f cm).".format(arm)
        fun cap(w: Double, h: Double, dir: Int, hollow: Double) =
            CubicSeg(Pt(dir * w, h), Pt(dir * w * hollow, h), Pt(dir * w * 0.5, 0.0), Pt(0.0, 0.0))
        fun widths(h: Double) =
            TrouserBlock.bisect(3.0, 45.0) { cap(it, h, 1, 0.52).length() - (lenF + capEase / 2) } to
                TrouserBlock.bisect(3.0, 45.0) { cap(it, h, -1, 0.62).length() - (lenB + capEase / 2) }
        var h = (lenF + lenB) * 0.32
        val needed = arm + 4.0
        while (h > 6.0 && widths(h).let { it.first + it.second } < needed) h -= 0.5
        val (wf, wb) = widths(h)
        if (wf + wb < needed) warnings += "La manga queda justa para tu brazo (%.0f cm de molde).".format(wf + wb)
        val end = h + 9.0
        val f = cap(wf, h, 1, 0.52); val b = cap(wb, h, -1, 0.62)
        val fr = CubicSeg(f.end, f.c2, f.c1, f.start)
        val hf = Pt(wf * 0.93, end); val hb = Pt(-wb * 0.93, end)
        return Piece(
            name = "Manga", cutInstruction = "Cortar 2 en espejo",
            outline = listOf(b, fr, LineSeg(fr.end, hf), LineSeg(hf, hb), LineSeg(hb, b.start)), darts = emptyList(),
            grainStart = Pt(0.0, h * 0.6), grainEnd = Pt(0.0, end - 2.0),
            notches = listOf(Notch(Pt(0.0, 0.0)), Notch(fr.at(0.6)), Notch(b.at(0.4), 2)), labelAt = Pt(2.0, h * 0.75),
            points = mapOf("under" to Pt(wf, h), "underB" to Pt(-wb, h)), allowances = mapOf(3 to 2.5),
        )
    }

    /** Tira al sesgo para rematar escote (y sisas, si no hay manga). */
    private fun bias(n: Int): Piece {
        val w = 3.5; val h = 60.0
        val a = Pt(0.0, 0.0); val b = Pt(w, 0.0); val c = Pt(w, h); val d = Pt(0.0, h)
        return Piece(
            name = "Bies", cutInstruction = "Cortar $n al sesgo (a 45° del orillo)",
            outline = listOf(LineSeg(a, b), LineSeg(b, c), LineSeg(c, d), LineSeg(d, a)), darts = emptyList(),
            grainStart = Pt(0.6, 18.0), grainEnd = Pt(2.9, 20.3), notches = emptyList(), labelAt = Pt(0.5, 6.0), points = emptyMap(),
            cuts = mapOf(Fabric.MAIN to n), allowances = mapOf(0 to 0.5, 1 to 0.0, 2 to 0.5, 3 to 0.0),
        )
    }

    companion object {
        const val WAIST_EASE = 5.0
    }
}

/**
 * BLUSA KIMONO: dos piezas al doblez con la manga incluida. Trazado PROPIO de Costup.
 * No lleva pinzas ni sisas, así que sirve como primera blusa.
 */
object KimonoBlock : PatternBlock {
    override val id = "blusa_kimono"
    override val name = "Blusa kimono"
    override val summary = "Dos piezas, manga incluida. La más fácil."
    override val garment = Garment.KIMONO
    override val gender = Gender.WOMEN
    override val method = "Trazado propio de Costup con proporciones de costura. Cose primero una prueba en manta."
    override val required = listOf(MeasurementKey.CHEST, MeasurementKey.HIP, MeasurementKey.BACK_LENGTH, MeasurementKey.SHOULDERS)
    override val checks = listOf(MeasurementKey.ARM, MeasurementKey.NECK, MeasurementKey.WAIST_TO_HIP)
    const val EASE = 16.0

    override fun draft(m: Measurements): DraftResult {
        val missing = required.filter { m[it] == null }
        if (missing.isNotEmpty()) throw MissingMeasurementException(missing)
        val bust = m.getValue(MeasurementKey.CHEST)
        val hip = m.getValue(MeasurementKey.HIP)
        val talle = m.getValue(MeasurementKey.BACK_LENGTH)
        val arm = m[MeasurementKey.ARM] ?: (bust * 0.31)
        val neck = m[MeasurementKey.NECK] ?: (bust / 4 + 13.0)
        val w = max((bust + EASE) / 4, (hip + 8.0) / 4)
        val yHem = talle + (m[MeasurementKey.WAIST_TO_HIP] ?: (hip * 0.2)) * 0.8
        val s = Math.toRadians(14.0)
        val dir = Pt(cos(s), sin(s))
        val snp = Pt(neck / 5 + 4.0, -1.2)                        // escote amplio: pasa la cabeza sin abertura
        val out = max(m.getValue(MeasurementKey.SHOULDERS) / 2 + 14.0, w + 12.0)
        val end = snp + dir * ((out - snp.x) / cos(s))
        val open = max(arm / 2 + 4.0, 17.0)
        val low = end + Pt(-sin(s), cos(s)) * open
        val under = Pt(w, low.y + 8.0)
        fun piece(name: String, depth: Double): Piece {
            val c = Pt(0.0, snp.y + depth)
            val hem = Pt(0.0, yHem)
            return Piece(
                name = name, cutInstruction = "Cortar 1 al doblez",
                outline = listOf(
                    LineSeg(snp, end), LineSeg(end, low),
                    CubicSeg(low, low + Pt(-cos(s), -sin(s)) * ((low.x - w) * 0.6), under - Pt(0.0, 5.0), under),
                    LineSeg(under, Pt(w, yHem)), LineSeg(Pt(w, yHem), hem), LineSeg(hem, c),
                    if (depth < 6.0) CubicSeg(c, Pt(snp.x * 0.5, c.y), Pt(snp.x * 0.84, snp.y + depth * 0.45), snp)
                    else CubicSeg(c, Pt(snp.x * 0.6, c.y), Pt(snp.x * 0.97, snp.y + depth * 0.5), snp),
                ),
                darts = emptyList(), grainStart = Pt(4.0, 14.0), grainEnd = Pt(4.0, yHem - 6.0),
                notches = listOf(Notch(Pt(w, (under.y + yHem) / 2), if (name == "Espalda") 2 else 1)), labelAt = Pt(7.0, 24.0),
                points = mapOf("side" to under, "end" to end), guides = listOf(Guide(listOf(c, hem), "Doblez")),
                cuts = mapOf(Fabric.MAIN to 1), allowances = mapOf(1 to 2.5, 4 to 2.5, 5 to 0.0), onFold = true,
            )
        }
        return DraftResult(
            listOf(piece("Delantero", 12.0), piece("Espalda", 3.4)),
            listOf("Usa una tela con caída, como viscosa o popelina delgada. Haz cortes en la curva de la axila para que no jale."),
        )
    }
}
