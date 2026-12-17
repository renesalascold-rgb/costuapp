package com.rene.costup.pattern

import kotlin.math.max
import kotlin.math.min

/**
 * BLUSAS Y VESTIDOS de una pieza, con pinza de busto: blusa sin manga, de manga corta y de manga
 * globo, vestido línea A y vestido entallado. Usa el [Bodice] base.
 */
sealed class BodiceBlock(
    final override val id: String,
    final override val name: String,
    final override val summary: String,
    /** Holgura total en el pecho. */
    val ease: Double,
    private val dress: Boolean = false,
    /** Entallado con pinzas en la cintura, cierre atrás y forro. */
    private val fitted: Boolean = false,
    val arm: Arm = Arm.NONE,
    /** Cuánto baja el escote delantero. */
    private val scoop: Double = 3.0,
) : PatternBlock {

    enum class Arm { NONE, SHORT, PUFF }

    data object Shell : BodiceBlock(
        "blusa_sin_manga", "Blusa sin manga", "Suelta, cuello redondo y pinza de busto.", ease = 10.0,
    )

    data object ShortSleeve : BodiceBlock(
        "blusa_manga_corta", "Blusa de manga corta", "Recta, con pinza de busto y manga corta.", ease = 11.0, arm = Arm.SHORT, scoop = 2.0,
    )

    data object PuffSleeve : BodiceBlock(
        "blusa_manga_globo", "Blusa de manga globo", "Cuello redondo y manga fruncida hasta el codo.", ease = 11.0, arm = Arm.PUFF, scoop = 3.0,
    )

    data object DressA : BodiceBlock(
        "vestido_linea_a", "Vestido línea A", "Sin manga, abre desde la sisa. Sin cierre.", ease = 9.0, dress = true, scoop = 4.0,
    )

    data object DressFitted : BodiceBlock(
        "vestido_entallado", "Vestido entallado", "Pinzas, forro, cierre atrás y abertura.", ease = 6.0, dress = true, fitted = true, scoop = 3.0,
    )

    final override val type = if (dress) GarmentType.DRESSES else GarmentType.TOPS
    final override val gender = Gender.WOMEN
    override val method = Bodice.METHOD
    override val required = Bodice.REQUIRED + listOfNotNull(MeasurementKey.SKIRT_LENGTH.takeIf { dress })
    override val checks = Bodice.CHECKS + listOfNotNull(MeasurementKey.ARM.takeIf { arm != Arm.NONE })

    /** Embebido total de la copa de la manga. */
    val capEase get() = if (arm == Arm.SHORT) 1.5 else 0.0

    override fun draft(m: Measurements): DraftResult {
        require(m)
        val sleeves = arm != Arm.NONE
        val b = Bodice(m, ease, wide = if (sleeves) 0.8 else 1.8, inset = if (sleeves) 0.3 else 2.2, lower = if (sleeves) 0.0 else -1.0)
        val warnings = b.warnings
        val aBust = b.aBust; val yScye = b.yScye; val yWaist = b.yWaist; val yHip = b.yHip
        val yHem = if (dress) max(yWaist + m.getValue(MeasurementKey.SKIRT_LENGTH), yHip + 8.0) else yHip + 3.0

        // ---------- Anchos (promedio de delantero y espalda) ----------
        val aHip = max((b.hip + if (fitted) 5.0 else 6.0) / 4, if (fitted) 0.0 else aBust)
        val reduce = aBust - (b.waist + WAIST_EASE) / 4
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

        fun side(dx: Double): List<Seg> {
            val e = Pt(aHem + dx, yHem - lift)
            return if (flared) listOf(LineSeg(Pt(aBust + dx, yScye), e)) else b.shapedSide(dx, aWaist, aHip, e)
        }
        fun hem(end: Pt, centre: Pt): Seg =
            if (lift == 0.0) LineSeg(end, centre) else CubicSeg(end, end + Pt(-end.x * 0.35, end.x * 0.35 * slope), Pt(end.x * 0.4, centre.y), centre)
        fun hipAt(dx: Double) = Pt((if (flared) aBust + slope * (yHip - yScye) else aHip) + dx, yHip)

        // ---------- Espalda ----------
        val sideB = side(-1.0)
        val cbHem = Pt(0.0, yHem)
        val hemAllow = if (dress) 4.0 else 2.5
        val backN = 4 + sideB.size
        val back = Piece(
            name = "Espalda", cutInstruction = if (fitted) "Cortar 2 en espejo" else "Cortar 1 al doblez",
            outline = listOf<Seg>(LineSeg(b.snpB, b.tipB)) + b.armB + sideB + hem(sideB.last().end, cbHem) + LineSeg(cbHem, b.cbNeck) + b.neckB,
            darts = Parts.diamond((aWaist - 1.0) * 0.48, yScye + 2.0, yWaist, yWaist + 13.0, waistDart),
            grainStart = Pt(3.5, yScye), grainEnd = Pt(3.5, yHem - 8.0),
            notches = listOfNotNull(Notch(b.midB, 2), if (flared) null else Notch(Pt(aWaist - 1.0, yWaist), 2)),
            labelAt = Pt(5.0, yScye + 1.0),
            points = mapOf("side" to b.sideTopB, "waist" to Pt(aWaist - 1.0, yWaist), "hip" to hipAt(-1.0), "snp" to b.snpB, "tip" to b.tipB),
            guides = if (fitted) listOfNotNull(
                Guide(listOf(Pt(0.3, b.cbNeck.y), Pt(0.3, yHip - 2.0)), "Cierre"),
                Guide(listOf(Pt(0.3, yHem - min((yHem - yHip) * 0.5, 20.0)), Pt(0.3, yHem)), "Abertura"),
            ) else listOf(Guide(listOf(b.cbNeck, cbHem), "Doblez"), Guide(listOf(Pt(0.4, b.cbNeck.y), Pt(0.4, b.cbNeck.y + 12.0)), "Abertura del cuello")),
            cuts = if (fitted) mapOf(Fabric.MAIN to 2, Fabric.LINING to 2) else mapOf(Fabric.MAIN to 1),
            allowances = mapOf(backN - 1 to hemAllow, backN to if (fitted) 2.0 else 0.0), onFold = !fitted,
        )

        // ---------- Delantero ----------
        val cf = b.frontNeck(scoop)
        val neckF = b.roundNeck(cf)
        val fs = b.frontSide(side(1.0))
        val cfHem = Pt(0.0, yHem)
        val n = 3 + fs.segs.size
        val front = Piece(
            name = "Delantero", cutInstruction = "Cortar 1 al doblez",
            outline = listOf<Seg>(LineSeg(b.snpF, b.tipF)) + b.armF + fs.segs + hem(fs.segs.last().end, cfHem) + LineSeg(cfHem, cf) + neckF,
            darts = listOf(fs.dart) + Parts.diamond(b.span / 2, max(b.bp.y + 3.0, yWaist - 14.0), yWaist, yWaist + 10.0, waistDart),
            grainStart = Pt(3.5, yScye + 3.0), grainEnd = Pt(3.5, yHem - 8.0),
            notches = listOfNotNull(Notch(b.midF), if (flared) null else Notch(Pt(aWaist + 1.0, yWaist))),
            labelAt = Pt(5.0, cf.y + 5.0),
            points = mapOf("side" to b.sideTopF, "waist" to Pt(aWaist + 1.0, yWaist), "hip" to hipAt(1.0), "snp" to b.snpF, "bust" to b.bp),
            guides = listOf(Guide(listOf(cf, cfHem), "Doblez")), marks = listOf(Mark(b.bp, "Busto")),
            cuts = if (fitted) mapOf(Fabric.MAIN to 1, Fabric.LINING to 1) else mapOf(Fabric.MAIN to 1),
            allowances = mapOf(n to hemAllow, n + 1 to 0.0), onFold = true,
        )

        val pieces = mutableListOf(front, back)
        if (sleeves && m[MeasurementKey.ARM] == null) warnings += "Sin la medida de brazo se usó una estimada (%.0f cm).".format(b.arm)
        when (arm) {
            Arm.SHORT -> pieces += Parts.sleeve(b.sleeveBase, warnings).piece
            Arm.PUFF -> {
                pieces += Parts.sleeve(b.sleeveBase.copy(capEase = 0.0, below = 24.0, puff = 1.4, lift = 3.0, taper = 0.95, hem = 1.5), warnings).piece
                pieces += Parts.strip("Puño de la manga", "Cortar 2. Doblar a lo largo", 7.0, b.arm + 1.0, mapOf(Fabric.MAIN to 2, Fabric.INTERFACING to 2), fold = true)
            }
            Arm.NONE -> {}
        }
        if (!fitted) {
            pieces += Parts.bias(if (sleeves) 1 else 3)
            val opening = 2 * (neckF.sumOf { it.length() } + b.neckB.length())
            warnings += "El escote mide %.0f cm. Con la abertura de atrás y un botón pasa la cabeza.".format(opening)
        }
        warnings += Bodice.FOLD_DART
        return DraftResult(pieces, warnings)
    }

    companion object {
        const val WAIST_EASE = 5.0
    }
}

/**
 * VESTIDO DE OLANES: corte arriba de la cintura, tres olanes fruncidos y manga corta con vuelo. Se
 * mete por la cabeza, con abertura en el cuello.
 */
data object TierBlock : PatternBlock {
    override val id = "vestido_olanes"
    override val name = "Vestido de olanes"
    override val summary = "Suelto, con tres olanes y manga con vuelo. Sin cierre."
    override val type = GarmentType.DRESSES
    override val gender = Gender.WOMEN
    override val method = Bodice.METHOD
    override val required = Bodice.REQUIRED + MeasurementKey.SKIRT_LENGTH
    override val checks = Bodice.CHECKS + MeasurementKey.ARM
    const val EASE = 10.0

    override fun draft(m: Measurements): DraftResult {
        require(m)
        val b = Bodice(m, EASE, wide = 1.2, inset = 0.3)
        val warnings = b.warnings
        // El corte queda bajo el busto y deja lugar para la pinza.
        val yCut = max(b.bp.y + 7.5, b.yScye + 10.0)
        val bottom = b.aBust - 0.4
        fun side(dx: Double) = listOf<Seg>(LineSeg(Pt(b.aBust + dx, b.yScye), Pt(bottom + dx, yCut)))
        val cf = b.frontNeck(3.5)
        val fs = b.frontSide(side(1.0))
        val front = Piece(
            name = "Delantero", cutInstruction = "Cortar 1 al doblez",
            outline = listOf<Seg>(LineSeg(b.snpF, b.tipF)) + b.armF + fs.segs + LineSeg(fs.segs.last().end, Pt(0.0, yCut)) + LineSeg(Pt(0.0, yCut), cf) + b.roundNeck(cf),
            darts = listOf(fs.dart), grainStart = Pt(3.0, cf.y + 4.0), grainEnd = Pt(3.0, yCut - 2.0),
            notches = listOf(Notch(b.midF), Notch(Pt((bottom + 1.0) / 2, yCut))), labelAt = Pt(5.0, cf.y + 5.0),
            points = mapOf("side" to b.sideTopF, "bust" to b.bp, "cut" to Pt(bottom + 1.0, yCut)),
            guides = listOf(Guide(listOf(cf, Pt(0.0, yCut)), "Doblez")), marks = listOf(Mark(b.bp, "Busto")),
            cuts = mapOf(Fabric.MAIN to 1), allowances = mapOf(3 + fs.segs.size + 1 to 0.0), onFold = true,
        )
        val sb = side(-1.0)
        val back = Piece(
            name = "Espalda", cutInstruction = "Cortar 1 al doblez",
            outline = listOf<Seg>(LineSeg(b.snpB, b.tipB)) + b.armB + sb + LineSeg(sb.last().end, Pt(0.0, yCut)) + LineSeg(Pt(0.0, yCut), b.cbNeck) + b.neckB,
            darts = emptyList(), grainStart = Pt(3.0, 6.0), grainEnd = Pt(3.0, yCut - 2.0),
            notches = listOf(Notch(b.midB, 2), Notch(Pt((bottom - 1.0) / 2, yCut), 2)), labelAt = Pt(5.0, b.yScye - 4.0),
            points = mapOf("side" to b.sideTopB, "cut" to Pt(bottom - 1.0, yCut)),
            guides = listOf(Guide(listOf(b.cbNeck, Pt(0.0, yCut)), "Doblez"), Guide(listOf(Pt(0.4, b.cbNeck.y), Pt(0.4, b.cbNeck.y + 12.0)), "Abertura del cuello")),
            cuts = mapOf(Fabric.MAIN to 1), allowances = mapOf(5 to 0.0), onFold = true,
        )
        val sleeve = Parts.sleeve(b.sleeveBase.copy(capEase = 0.0, below = 8.0, puff = 1.35, lift = 2.5, taper = 1.0, hem = 2.0), warnings).piece

        val total = max(b.yWaist + m.getValue(MeasurementKey.SKIRT_LENGTH) - yCut, 45.0)
        val widths = listOf(bottom * 1.45, bottom * 1.45 * 1.35, bottom * 1.45 * 1.35 * 1.3).map { min(it, MAX_HALF) }
        val tiers = listOf(0.28, 0.33, 0.39).mapIndexed { i, k ->
            val w = widths[i]; val h = total * k
            Parts.strip(
                listOf("Olán de arriba", "Olán de en medio", "Olán de abajo")[i], "Cortar 2 al doblez", w, h, mapOf(Fabric.MAIN to 2),
                notches = listOf(Notch(Pt(w / 2, 0.0)), Notch(Pt(w / 2, h))), onFold = true,
                allowances = if (i == 2) mapOf(2 to 2.5, 3 to 0.0) else mapOf(3 to 0.0),
            )
        }
        if (b.hip + 6 > 4 * widths[0]) warnings += "El primer olán queda justo en la cadera. Corta los olanes 5 cm más anchos."
        warnings += "Cada olán se frunce hasta medir lo mismo que la orilla donde se cose."
        warnings += Bodice.FOLD_DART
        return DraftResult(listOf(front, back, sleeve) + tiers + Parts.bias(1), warnings)
    }

    /** Medio olán al doblez que todavía cabe en tela de 150 cm. */
    private const val MAX_HALF = 70.0
}
