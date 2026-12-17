package com.rene.costup.pattern

import kotlin.math.max

/**
 * TOP DE TIRANTES Y VESTIDO LENCERO: escote en V, tirantes delgados y pinza de busto. El vestido va al
 * sesgo para que caiga pegado sin cierre. Usa el [Bodice] base.
 */
sealed class SlipBlock(
    final override val id: String,
    final override val name: String,
    final override val summary: String,
    final override val type: GarmentType,
    val ease: Double,
) : PatternBlock {

    data object Top : SlipBlock("top_tirantes", "Top de tirantes", "Escote en V, suelto y con pinza de busto.", GarmentType.TOPS, ease = 8.0)
    data object Dress : SlipBlock("vestido_lencero", "Vestido lencero", "De tirantes, cortado al sesgo. Cae pegado y sin cierre.", GarmentType.DRESSES, ease = 6.0)

    private val dress get() = type == GarmentType.DRESSES
    final override val gender = Gender.WOMEN
    override val method = Bodice.METHOD
    override val required get() = Bodice.REQUIRED + listOfNotNull(MeasurementKey.SKIRT_LENGTH.takeIf { dress })
    override val checks = Bodice.CHECKS

    override fun draft(m: Measurements): DraftResult {
        require(m)
        val b = Bodice(m, ease, wide = 1.8, inset = 2.2, lower = -1.0)
        val warnings = b.warnings
        val yHem = if (dress) max(b.yWaist + m.getValue(MeasurementKey.SKIRT_LENGTH), b.yHip + 8.0) else b.yHip + 1.0
        // Entra por la cabeza: la cintura nunca queda más angosta que el busto menos lo que cede la tela.
        val aWaist = max(max((b.waist + 14.0) / 4, (b.bust - if (dress) 5.0 else 0.0) / 4), b.aBust - 2.4)
        val aHip = max((b.hip + if (dress) 5.0 else 7.0) / 4, aWaist)
        val aHem = if (dress) aHip + (yHem - b.yHip) * 0.06 else aHip
        fun side(dx: Double): List<Seg> = b.shapedSide(dx, aWaist, aHip, Pt(aHem + dx, yHem - if (dress) 0.6 else 0.0))
        fun hem(end: Pt): Seg = if (dress) CubicSeg(end, end + Pt(-end.x * 0.35, 0.4), Pt(end.x * 0.4, yHem), Pt(0.0, yHem)) else LineSeg(end, Pt(0.0, yHem))

        // ---------- Delantero ----------
        val strap = Pt(b.span / 2 + 0.6, b.bp.y - 10.0)
        val under = b.sideTopF
        val cf = Pt(0.0, b.bp.y - 5.5)
        val fs = b.frontSide(side(1.0))
        val armCurve = CubicSeg(strap, strap + Pt(1.6, (under.y - strap.y) * 0.75 + 0.8), under - Pt((under.x - strap.x) * 0.5, 0.0), under)
        val n = 1 + fs.segs.size
        val front = piece(
            "Delantero", listOf<Seg>(armCurve) + fs.segs + hem(fs.segs.last().end) + LineSeg(Pt(0.0, yHem), cf) + Curves.bulge(cf, strap, 0.5, Pt(0.3, 1.0)),
            listOf(fs.dart), n, b.yScye + 8.0, yHem, listOf(Notch(Pt(aWaist + 1.0, b.yWaist)), Notch(strap)), cf,
        ).copy(
            points = mapOf("side" to under, "strap" to strap, "bust" to b.bp, "waist" to Pt(aWaist + 1.0, b.yWaist), "hip" to Pt(aHip + 1.0, b.yHip)),
            marks = listOf(Mark(b.bp, "Busto")),
        )

        // ---------- Espalda ----------
        val strapB = Pt(8.0, b.yScye - 2.0)
        val cb = Pt(0.0, b.yScye + 0.5)
        val sb = side(-1.0)
        val back = piece(
            "Espalda", listOf<Seg>(Curves.bulge(strapB, b.sideTopB, 0.5, Pt(0.0, 1.0))) + sb + hem(sb.last().end) + LineSeg(Pt(0.0, yHem), cb) + Curves.bulge(cb, strapB, 0.3, Pt(0.0, 1.0)),
            emptyList(), 1 + sb.size, b.yScye + 8.0, yHem, listOf(Notch(Pt(aWaist - 1.0, b.yWaist), 2), Notch(strapB)), cb,
        ).copy(points = mapOf("side" to b.sideTopB, "strap" to strapB, "waist" to Pt(aWaist - 1.0, b.yWaist), "hip" to Pt(aHip - 1.0, b.yHip)))

        val strapLength = (strap.y - b.snpF.y) + (strapB.y - b.snpB.y) + 8.0
        val pieces = listOf(
            front, back,
            Parts.strip("Tirante", "Cortar 2. Doblar a lo largo", 2.0, strapLength, mapOf(Fabric.MAIN to 2), fold = true, allowances = mapOf(1 to 0.75, 3 to 0.75)),
            Parts.bias(3),
        )
        warnings += "Los tirantes salen de %.0f cm, con 8 de más. Préndelos con alfileres, pruébate y corta lo que sobre.".format(strapLength)
        if (dress) warnings += "Calca el molde, voltéalo sobre el centro y calca la otra mitad. Al sesgo no se dobla la tela."
        warnings += Bodice.FOLD_DART
        return DraftResult(pieces, warnings)
    }

    private fun piece(name: String, outline: List<Seg>, darts: List<Dart>, hem: Int, y: Double, yHem: Double, notches: List<Notch>, centre: Pt) = Piece(
        name = name, cutInstruction = if (dress) "Cortar 1 completo al sesgo, sin doblar la tela" else "Cortar 1 al doblez",
        outline = outline, darts = darts, grainStart = if (dress) Pt(4.0, y + 8.0) else Pt(4.0, y), grainEnd = if (dress) Pt(14.0, y + 18.0) else Pt(4.0, yHem - 5.0),
        notches = notches, labelAt = Pt(5.0, y), points = emptyMap(),
        guides = listOf(Guide(listOf(centre, Pt(0.0, yHem)), if (dress) "Centro: aquí se voltea el molde" else "Doblez")),
        cuts = mapOf(Fabric.MAIN to 1), allowances = mapOf(hem to if (dress) 2.0 else 2.5, hem + 1 to 0.0), onFold = true, bias = dress,
    )
}
