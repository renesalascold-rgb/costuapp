package com.rene.costup.pattern

import kotlin.math.max
import kotlin.math.min

/**
 * CAMISA DE MUJER Y VESTIDO CAMISERO: abotonados al frente, con pinza de busto, cuello y tirilla. Usa
 * el [Bodice] base y los cuellos de [Parts].
 */
sealed class ButtonBlock(
    final override val id: String,
    final override val name: String,
    final override val summary: String,
    final override val type: GarmentType,
    val ease: Double,
) : PatternBlock {

    data object Shirt : ButtonBlock(
        "camisa_mujer", "Camisa de mujer", "Cuello con tirilla, manga larga con puño y bajo curvo.", GarmentType.TOPS, ease = 12.0,
    )

    data object ShirtDress : ButtonBlock(
        "vestido_camisero", "Vestido camisero", "Abotonado de arriba abajo, con cinturón y manga corta.", GarmentType.DRESSES, ease = 11.0,
    )

    private val dress get() = type == GarmentType.DRESSES
    final override val gender = Gender.WOMEN
    override val method = Bodice.METHOD
    override val required get() = Bodice.REQUIRED + if (dress) MeasurementKey.SKIRT_LENGTH else MeasurementKey.SLEEVE
    override val checks = Bodice.CHECKS + MeasurementKey.ARM
    val capEase = 1.5

    override fun draft(m: Measurements): DraftResult {
        require(m)
        val b = Bodice(m, ease, wide = 0.3, inset = 0.3)
        val warnings = b.warnings
        if (m[MeasurementKey.NECK] == null) warnings += "Sin la medida de cuello se usó una estimada (%.0f cm).".format(b.neck)
        val yHem = if (dress) max(b.yWaist + m.getValue(MeasurementKey.SKIRT_LENGTH), b.yHip + 8.0) else b.yHip + 7.0
        val aHip = max((b.hip + 8.0) / 4, b.aBust)
        val slope = max(0.07, (aHip - b.aBust) / (b.yHip - b.yScye))
        val aHem = if (dress) b.aBust + slope * (yHem - b.yScye) else aHip
        val lift = if (dress) slope * (aHem - 1.0) * 0.55 else TAIL
        val sideIn = min(1.6, max(b.aBust - (b.waist + 10.0) / 4, 0.0))
        fun side(dx: Double): List<Seg> {
            val e = Pt(aHem + dx, yHem - lift)
            return if (dress) listOf(LineSeg(Pt(b.aBust + dx, b.yScye), e)) else b.shapedSide(dx, b.aBust - sideIn, aHip, e)
        }
        fun hem(end: Pt, centre: Pt): Seg =
            if (dress) CubicSeg(end, end + Pt(-end.x * 0.35, end.x * 0.35 * slope), Pt(end.x * 0.4, centre.y), centre)
            else CubicSeg(end, end + Pt(-end.x * 0.35, 0.3), centre + Pt(end.x * 0.45, 0.0), centre)
        val hemAllow = if (dress) 3.0 else 1.0

        // ---------- Espalda ----------
        val sb = side(-1.0)
        val cb = Pt(0.0, yHem)
        val back = Piece(
            name = "Espalda", cutInstruction = "Cortar 1 al doblez",
            outline = listOf<Seg>(LineSeg(b.snpB, b.tipB)) + b.armB + sb + hem(sb.last().end, cb) + LineSeg(cb, b.cbNeck) + b.neckB,
            darts = emptyList(), grainStart = Pt(4.0, b.yScye + 4.0), grainEnd = Pt(4.0, yHem - 10.0),
            notches = listOf(Notch(b.midB, 2)), labelAt = Pt(6.0, b.yScye + 3.0),
            points = mapOf("side" to b.sideTopB, "snp" to b.snpB, "tip" to b.tipB),
            guides = listOf(Guide(listOf(b.cbNeck, cb), "Doblez")), cuts = mapOf(Fabric.MAIN to 1),
            allowances = mapOf(3 + sb.size to hemAllow, 4 + sb.size to 0.0), onFold = true,
        )

        // ---------- Delantero: la orilla se dobla sobre sí misma para formar la aletilla ----------
        val cf = b.frontNeck(0.6)
        val neckF = b.roundNeck(cf)
        val fs = b.frontSide(side(1.0))
        val edge = -(Parts.STAND + FOLD)
        val cfHem = Pt(0.0, yHem); val edgeHem = Pt(edge, yHem); val edgeTop = Pt(edge, cf.y)
        val n = 3 + fs.segs.size
        // Espacio parejo, calculado para que un botón caiga justo a la altura del busto: ahí es donde se abre.
        val first = cf.y + 6.5
        val last = if (dress) yHem - 16.0 else yHem - 13.0
        val gap = (b.bp.y - first) / max(Math.round((b.bp.y - first) / 8.0).toInt(), 1)
        val marks = generateSequence(first) { it + gap }.takeWhile { it <= last + gap * 0.4 }.mapIndexed { i, y -> Mark(Pt(0.0, y), "${i + 1}") }.toList()
        val px = b.span / 2 - 5.5
        val front = Piece(
            name = "Delantero", cutInstruction = "Cortar 2 en espejo",
            outline = listOf<Seg>(LineSeg(b.snpF, b.tipF)) + b.armF + fs.segs + hem(fs.segs.last().end, cfHem) +
                LineSeg(cfHem, edgeHem) + LineSeg(edgeHem, edgeTop) + LineSeg(edgeTop, cf) + neckF,
            darts = listOf(fs.dart), grainStart = Pt(4.0, b.yScye + 8.0), grainEnd = Pt(4.0, yHem - 10.0),
            notches = listOf(Notch(b.midF), Notch(cf)), labelAt = Pt(5.0, b.bp.y + 6.0),
            points = mapOf("side" to b.sideTopF, "snp" to b.snpF, "bust" to b.bp, "cfNeck" to cf),
            guides = listOfNotNull(
                Guide(listOf(cf, cfHem), "Centro"), Guide(listOf(Pt(-Parts.STAND, cf.y), Pt(-Parts.STAND, yHem)), "Doblez"),
                if (dress) Guide(listOf(Pt(px, b.bp.y - 4.0), Pt(px + POCKET, b.bp.y - 4.0)), "Bolsillo") else null,
            ),
            marks = marks + Mark(b.bp, "Busto"), cuts = mapOf(Fabric.MAIN to 2), allowances = mapOf(n to hemAllow, n + 1 to hemAllow, n + 2 to 0.0),
        )

        // ---------- Manga y cuello ----------
        if (m[MeasurementKey.ARM] == null) warnings += "Sin la medida de brazo se usó una estimada (%.0f cm).".format(b.arm)
        val sleeve = if (dress) Parts.sleeve(b.sleeveBase.copy(below = 10.0, armEase = 5.0, hem = 4.0), warnings).piece
        else Parts.longSleeve(b.sleeveBase.copy(armEase = 5.0), m.getValue(MeasurementKey.SLEEVE) + 1.5 - Parts.CUFF, warnings).piece
        val stand = Parts.collarStand(b.neckB.length() + neckF.sumOf { it.length() }, 3.0)
        val pieces = mutableListOf(front, back, sleeve, stand, Parts.collar(stand.points.getValue("topLength").x, 1.2, 4.2, 1.8, 6.6))
        if (dress) {
            pieces += Parts.pocket(2, POCKET, 12.5)
            pieces += Parts.strip("Cinturón", "Cortar 2. Se unen en un extremo y se doblan a lo largo", 8.0, b.waist / 2 + 22.0, mapOf(Fabric.MAIN to 2, Fabric.INTERFACING to 2), fold = true)
        } else {
            pieces += Parts.cuff(b.arm)
            warnings += "El puño sale de %.0f cm, estimado con tu brazo. Mide tu muñeca y ajústalo si hace falta.".format(Parts.cuffLength(b.arm))
        }
        warnings += "Un botón queda a la altura del busto. No lo muevas: ahí es donde una camisa se abre."
        warnings += Bodice.FOLD_DART
        return DraftResult(pieces, warnings)
    }

    private companion object {
        const val FOLD = 3.5
        const val TAIL = 4.5
        const val POCKET = 11.0
    }
}

/**
 * CHALECO DE MUJER: escote en V, cuatro botones, picos al frente y pinzas en busto y cintura. Va
 * forrado completo. Usa el [Bodice] base.
 */
data object WomenVestBlock : PatternBlock {
    override val id = "chaleco_mujer"
    override val name = "Chaleco sastre"
    override val summary = "Entallado, escote en V, cuatro botones y picos."
    override val type = GarmentType.VESTS
    override val gender = Gender.WOMEN
    override val method = Bodice.METHOD
    override val required = Bodice.REQUIRED
    override val checks = Bodice.CHECKS
    const val BUST_EASE = 7.0
    const val WAIST_EASE = 7.0
    private const val OVERLAP = 1.8

    override fun draft(m: Measurements): DraftResult {
        require(m)
        val b = Bodice(m, BUST_EASE, wide = 1.4, inset = 2.4, lower = 1.2)
        val warnings = b.warnings
        val quarter = (b.waist + WAIST_EASE) / 4
        val reduce = b.aBust - quarter
        val dart = if (reduce > 1.6) min(reduce * 0.6, 4.0) else 0.0
        if (reduce - dart > 4.0) warnings += "Hay mucha diferencia entre busto y cintura. El costado queda muy curvo; pruébalo en manta."
        val yHem = b.yWaist + 8.0
        val w = quarter + dart
        // A la altura del bajo ya se siente la cadera: se abre en proporción.
        val hipHere = w + ((b.hip + 6.0) / 4 + dart - w) * (8.0 / (b.yHip - b.yWaist)).coerceIn(0.2, 1.0) * 0.9
        fun side(dx: Double): List<Seg> {
            val a = Pt(b.aBust + dx, b.yScye); val c = Pt(w + dx, b.yWaist); val e = Pt(hipHere + dx, yHem)
            return listOf(
                CubicSeg(a, a + Pt((c.x - a.x) * 0.4, (c.y - a.y) * 0.4), c - Pt(0.0, (c.y - a.y) * 0.3), c),
                CubicSeg(c, c + Pt(0.0, 3.0), e - Pt((e.x - c.x) * 0.4, 3.0), e),
            )
        }
        val sb = side(-1.0)
        val back = Piece(
            name = "Espalda", cutInstruction = "Cortar 1 al doblez en tela y 1 en forro",
            outline = listOf<Seg>(LineSeg(b.snpB, b.tipB)) + b.armB + sb + LineSeg(sb.last().end, Pt(0.0, yHem)) + LineSeg(Pt(0.0, yHem), b.cbNeck) + b.neckB,
            darts = Parts.diamond((w - 1.0) * 0.48, b.yScye + 3.0, b.yWaist, yHem, dart).map { d ->
                // La pinza sale por el bajo: abajo no termina en punta.
                if (d.apex.y > b.yWaist) Dart(d.legA, Pt(d.apex.x, yHem), d.legB) else d
            },
            grainStart = Pt(3.0, b.yScye), grainEnd = Pt(3.0, yHem - 3.0), notches = listOf(Notch(b.midB, 2), Notch(Pt(w - 1.0, b.yWaist), 2)),
            labelAt = Pt(5.0, b.yScye + 0.5), points = mapOf("side" to b.sideTopB, "waist" to Pt(w - 1.0, b.yWaist)),
            guides = listOf(Guide(listOf(b.cbNeck, Pt(0.0, yHem)), "Doblez")), cuts = mapOf(Fabric.MAIN to 1, Fabric.LINING to 1),
            allowances = mapOf(6 to 0.0), onFold = true,
        )
        val fs = b.frontSide(side(1.0))
        val breakPt = Pt(-OVERLAP, b.bp.y - 2.0)
        val edgeEnd = Pt(-OVERLAP, b.yWaist + 5.0)
        val point = Pt(5.5, b.yWaist + 13.0)
        val dartX = max(b.span / 2, 8.0)
        val rows = 4
        val first = breakPt.y + 1.5; val last = b.yWaist + 3.0
        val welt = listOf(Pt(dartX - 3.0, b.yWaist + 3.4), Pt(dartX + 7.0, b.yWaist + 2.0))
        val front = Piece(
            name = "Delantero", cutInstruction = "Cortar 2 en tela y 2 en forro",
            outline = listOf<Seg>(LineSeg(b.snpF, b.tipF)) + b.armF + fs.segs + LineSeg(fs.segs.last().end, point) + Curves.bulge(point, edgeEnd, 0.4, Pt(-1.0, 1.0)) +
                LineSeg(edgeEnd, breakPt) + Curves.bulge(breakPt, b.snpF, 0.6, Pt(1.0, 0.3)),
            darts = listOf(fs.dart) + Parts.diamond(dartX, max(b.bp.y + 3.0, b.yWaist - 14.0), b.yWaist, b.yWaist + 9.0, dart),
            grainStart = Pt(3.0, b.bp.y + 2.0), grainEnd = Pt(3.0, b.yWaist + 4.0),
            notches = listOf(Notch(b.midF), Notch(Pt(w + 1.0, b.yWaist)), Notch(breakPt)), labelAt = Pt(4.0, b.bp.y + 5.0),
            points = mapOf("side" to b.sideTopF, "waist" to Pt(w + 1.0, b.yWaist), "bust" to b.bp, "break" to breakPt),
            guides = listOf(Guide(listOf(Pt(0.0, breakPt.y), Pt(0.0, edgeEnd.y + 1.0)), "Centro"), Guide(welt, "Cartera")),
            marks = (0 until rows).map { Mark(Pt(0.0, first + (last - first) * it / (rows - 1)), "${it + 1}") } + Mark(b.bp, "Busto"),
            cuts = mapOf(Fabric.MAIN to 2, Fabric.LINING to 2),
        )
        val pieces = listOf(
            front, back,
            Parts.strip("Cartera", "Cortar 2. Doblar a lo largo", 5.0, 11.5, mapOf(Fabric.MAIN to 2, Fabric.INTERFACING to 2), fold = true),
        )
        warnings += "Pega una tira de entretela de 6 cm a lo largo del escote y la orilla de los botones, por el revés."
        warnings += Bodice.FOLD_DART
        return DraftResult(pieces, warnings)
    }
}
