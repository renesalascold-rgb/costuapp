package com.rene.costup.pattern

import kotlin.math.PI
import kotlin.math.max
import kotlin.math.min

/**
 * VESTIDOS Y BLUSAS CON CORTE EN LA CINTURA: cuerpo entallado con pinzas y, de la cintura para abajo,
 * media campana, falda fruncida, falda cruzada o peplum. Usa el [Bodice] base.
 *
 * La cintura del cuerpo y la de la falda miden lo mismo en cada pieza, así que se cosen derecho.
 */
sealed class WaistBlock(
    final override val id: String,
    final override val name: String,
    final override val summary: String,
    final override val type: GarmentType,
    private val neckline: Neckline,
    val arm: BodiceBlock.Arm,
    private val lower: Lower,
) : PatternBlock {

    enum class Neckline { BOAT, SQUARE, SURPLICE }
    enum class Lower { HALF_CIRCLE, GATHERED, WRAP_SKIRT, PEPLUM, WRAP_PEPLUM }

    data object Wrap : WaistBlock(
        "vestido_cruzado", "Vestido cruzado", "Escote en V que se cruza y se amarra. Sin cierre.", GarmentType.DRESSES,
        Neckline.SURPLICE, BodiceBlock.Arm.SHORT, Lower.WRAP_SKIRT,
    )

    data object Flare : WaistBlock(
        "vestido_vuelo", "Vestido con vuelo", "Cuerpo ceñido, escote barco y falda de media campana.", GarmentType.DRESSES,
        Neckline.BOAT, BodiceBlock.Arm.NONE, Lower.HALF_CIRCLE,
    )

    data object Puff : WaistBlock(
        "vestido_globo", "Vestido de manga globo", "Escote cuadrado, manga fruncida y falda con recogido.", GarmentType.DRESSES,
        Neckline.SQUARE, BodiceBlock.Arm.PUFF, Lower.GATHERED,
    )

    data object WrapTop : WaistBlock(
        "blusa_cruzada", "Blusa cruzada", "Se amarra a un lado y abre un poco en la cadera.", GarmentType.TOPS,
        Neckline.SURPLICE, BodiceBlock.Arm.SHORT, Lower.WRAP_PEPLUM,
    )

    data object Peplum : WaistBlock(
        "blusa_peplum", "Blusa peplum", "Entallada, escote cuadrado y un olán en la cintura.", GarmentType.TOPS,
        Neckline.SQUARE, BodiceBlock.Arm.NONE, Lower.PEPLUM,
    )

    /** Delantero cruzado que se amarra. Sin él, lleva cierre en el centro de atrás. */
    val wrap get() = neckline == Neckline.SURPLICE
    private val dress get() = type == GarmentType.DRESSES

    final override val gender = Gender.WOMEN
    override val method = Bodice.METHOD
    override val required get() = Bodice.REQUIRED + listOfNotNull(MeasurementKey.SKIRT_LENGTH.takeIf { dress })
    override val checks get() = Bodice.CHECKS + listOfNotNull(MeasurementKey.ARM.takeIf { arm != BodiceBlock.Arm.NONE })
    val capEase get() = if (arm == BodiceBlock.Arm.SHORT) 1.5 else 0.0

    override fun draft(m: Measurements): DraftResult {
        require(m)
        val sleeves = arm != BodiceBlock.Arm.NONE
        val b = Bodice(
            m, BUST_EASE,
            wide = when (neckline) { Neckline.BOAT -> 4.6; Neckline.SQUARE -> 3.4; Neckline.SURPLICE -> 1.2 },
            inset = if (sleeves) 0.3 else 2.0, lower = if (sleeves) 0.0 else -1.0,
        )
        val warnings = b.warnings

        // ---------- Cintura ----------
        val quarter = (b.waist + WAIST_EASE) / 4
        val reduce = b.aBust - quarter
        val dart = if (reduce > 1.6) min(reduce * 0.62, 4.5) else 0.0
        if (reduce - dart > 4.0) warnings += "Hay mucha diferencia entre busto y cintura. El costado queda muy curvo; pruébalo en manta."
        val finF = quarter + 1.0                     // cintura terminada de medio delantero
        val finB = quarter - 1.0                     // y de media espalda
        val cross = if (wrap) finF * 0.65 else 0.0   // lo que el delantero pasa del centro
        val yW = b.yWaist
        fun side(dx: Double): List<Seg> {
            val a = Pt(b.aBust + dx, b.yScye); val w = Pt(quarter + dart + dx, yW - SIDE_RISE)
            return listOf(CubicSeg(a, a + Pt((w.x - a.x) * 0.4, (w.y - a.y) * 0.4), w - Pt(0.0, (w.y - a.y) * 0.3), w))
        }
        fun seam(from: Pt) = CubicSeg(from, from + Pt(-from.x * 0.35, SIDE_RISE * 0.6), Pt(from.x * 0.4, yW), Pt(0.0, yW))

        // ---------- Espalda ----------
        val sb = side(-1.0)
        val seamB = seam(sb.last().end)
        val back = Piece(
            name = "Espalda", cutInstruction = if (wrap) "Cortar 1 al doblez" else "Cortar 2 en espejo",
            outline = listOf<Seg>(LineSeg(b.snpB, b.tipB)) + b.armB + sb + seamB + LineSeg(seamB.end, b.cbNeck) + b.neckB,
            darts = listOfNotNull(Parts.seamDart(seamB, (finB + dart) * 0.48, dart, -(yW - b.yScye - 2.0))),
            grainStart = Pt(3.0, b.yScye - 4.0), grainEnd = Pt(3.0, yW - 3.0),
            notches = listOf(Notch(b.midB, 2)), labelAt = Pt(4.6, b.yScye - 3.0),
            points = mapOf("side" to b.sideTopB, "waist" to seamB.start, "snp" to b.snpB, "tip" to b.tipB),
            guides = listOf(if (wrap) Guide(listOf(b.cbNeck, seamB.end), "Doblez") else Guide(listOf(Pt(0.3, b.cbNeck.y), Pt(0.3, yW)), "Cierre")),
            cuts = if (wrap) mapOf(Fabric.MAIN to 1) else mapOf(Fabric.MAIN to 2, Fabric.LINING to 2),
            allowances = mapOf(5 to if (wrap) 0.0 else 2.0), onFold = wrap,
        )

        // ---------- Delantero ----------
        val fs = b.frontSide(side(1.0))
        val seamF = seam(fs.segs.last().end)
        val edge = Pt(-cross, yW)
        val cf = b.frontNeck(if (neckline == Neckline.SQUARE) 4.0 else -1.0)
        val corner = Pt(b.snpF.x - 0.8, cf.y)
        val neck: List<Seg> = when (neckline) {
            Neckline.BOAT -> b.roundNeck(cf)
            Neckline.SQUARE -> listOf(LineSeg(cf, corner), LineSeg(corner, b.snpF))
            Neckline.SURPLICE -> listOf(Curves.bulge(edge, b.snpF, 0.5, Pt(1.0, 0.3)))
        }
        val n = 3 + fs.segs.size          // costura de cintura
        val front = Piece(
            name = "Delantero", cutInstruction = if (wrap) "Cortar 2 en espejo" else "Cortar 1 al doblez",
            outline = listOf<Seg>(LineSeg(b.snpF, b.tipF)) + b.armF + fs.segs + seamF + LineSeg(seamF.end, if (wrap) edge else cf) + neck,
            darts = listOfNotNull(fs.dart, Parts.seamDart(seamF, b.span / 2, dart, -(yW - max(b.bp.y + 3.0, yW - 14.0)))),
            grainStart = Pt(3.0, b.bp.y + 2.0), grainEnd = Pt(3.0, yW - 2.5),
            notches = listOfNotNull(Notch(b.midF), if (wrap) Notch(Pt(0.0, yW)) else null), labelAt = Pt(if (wrap) 2.0 else 4.6, b.bp.y - 4.0),
            points = mapOf("side" to b.sideTopF, "waist" to seamF.start, "bust" to b.bp, "snp" to b.snpF, "edge" to edge),
            guides = listOf(if (wrap) Guide(listOf(Pt(0.0, b.bp.y - 6.0), Pt(0.0, yW)), "Centro") else Guide(listOf(cf, seamF.end), "Doblez")),
            marks = listOf(Mark(b.bp, "Busto")),
            cuts = if (wrap) mapOf(Fabric.MAIN to 2) else mapOf(Fabric.MAIN to 1, Fabric.LINING to 1),
            allowances = if (wrap) emptyMap() else mapOf(n + 1 to 0.0), onFold = !wrap,
        )

        val pieces = mutableListOf(front, back)
        if (sleeves && m[MeasurementKey.ARM] == null) warnings += "Sin la medida de brazo se usó una estimada (%.0f cm).".format(b.arm)
        if (arm == BodiceBlock.Arm.SHORT) pieces += Parts.sleeve(b.sleeveBase, warnings).piece
        if (arm == BodiceBlock.Arm.PUFF) {
            pieces += Parts.sleeve(b.sleeveBase.copy(capEase = 0.0, below = 13.0, puff = 1.4, lift = 3.5, taper = 0.95, hem = 1.5), warnings).piece
            pieces += Parts.strip("Puño de la manga", "Cortar 2. Doblar a lo largo", 5.0, b.arm + 2.5, mapOf(Fabric.MAIN to 2, Fabric.INTERFACING to 2), fold = true)
        }

        // ---------- De la cintura para abajo ----------
        val length = m[MeasurementKey.SKIRT_LENGTH] ?: 0.0
        val half = finF + finB
        val zip = listOf(Guide(listOf(Pt(0.3, 0.0), Pt(0.3, ZIP)), "Cierre"))
        fun down(g: List<Guide>, r: Double) = g.map { it.copy(points = it.points.map { p -> p + Pt(0.0, r) }) }
        when (lower) {
            Lower.HALF_CIRCLE -> {
                val r = half / (PI / 2)
                pieces += Parts.sector("Falda delantera", "Cortar 1 al doblez", r, length, finF / r, true, mapOf(Fabric.MAIN to 1), 0.0)
                pieces += Parts.sector("Falda trasera", "Cortar 2 en espejo", r, length, finB / r, false, mapOf(Fabric.MAIN to 2), 2.0, guides = down(zip, r))
                warnings += "Cuelga el vestido un día antes de hacer el dobladillo: el sesgo cede."
            }
            Lower.PEPLUM -> {
                val r = half / PI
                pieces += Parts.sector("Peplum delantero", "Cortar 1 al doblez", r, PEPLUM, finF / r, true, mapOf(Fabric.MAIN to 1), 0.0)
                pieces += Parts.sector("Peplum trasero", "Cortar 2 en espejo", r, PEPLUM, finB / r, false, mapOf(Fabric.MAIN to 2), 2.0)
            }
            Lower.WRAP_PEPLUM -> {
                val r = half / (PI / 2)
                pieces += Parts.sector(
                    "Vuelo delantero", "Cortar 2 en espejo", r, PEPLUM, (finF + cross) / r, false, mapOf(Fabric.MAIN to 2), 1.5,
                    notches = listOf(Notch(Parts.arc(r, cross / r).end)),
                )
                pieces += Parts.sector("Vuelo trasero", "Cortar 1 al doblez", r, PEPLUM, finB / r, true, mapOf(Fabric.MAIN to 1), 0.0)
            }
            Lower.GATHERED -> {
                fun skirt(name: String, fin: Double, fold: Boolean) = Parts.strip(
                    name, if (fold) "Cortar 1 al doblez" else "Cortar 2", fin * GATHER, length, mapOf(Fabric.MAIN to if (fold) 1 else 2),
                    notches = listOf(Notch(Pt(fin * GATHER / 2, 0.0))), allowances = mapOf(2 to 4.0, 3 to if (fold) 0.0 else 2.0), onFold = fold,
                )
                pieces += skirt("Falda delantera", finF, true)
                pieces += skirt("Falda trasera", finB, false)
            }
            Lower.WRAP_SKIRT -> {
                val yHip = min(b.yHip - yW, length - 8.0)
                val hipW = (b.hip + SkirtBlock.HIP_EASE) / 4
                val (_, darts) = SkirtBlock.split(hipW - quarter)
                fun panel(name: String, back: Boolean) = SkirtBlock.panel(
                    SkirtBlock.Panel(
                        name, waist = if (back) finB else finF, darts = darts, hipW = hipW + if (back) -1.0 else 1.0, y0 = 1.0, yHip = yHip + 1.0,
                        length = length + 1.0, flare = (length - yHip) * 0.16, back = back, fold = back, cross = if (back) 0.0 else cross,
                    ),
                )
                pieces += panel("Falda delantera", false)
                pieces += panel("Falda trasera", true)
            }
        }
        if (wrap) {
            pieces += Parts.strip("Cinta corta", "Cortar 1. Doblar a lo largo", 7.0, 70.0, mapOf(Fabric.MAIN to 1), fold = true)
            pieces += Parts.strip("Cinta larga", "Cortar 1. Doblar a lo largo", 7.0, b.waist / 2 + 75.0, mapOf(Fabric.MAIN to 1), fold = true)
            val open = 2 * (neck.sumOf { it.length() } + b.neckB.length())
            pieces += Parts.bias(kotlin.math.ceil((open + 6.0) / 60.0).toInt())
            warnings += "El escote mide %.0f cm. Corta el bies 2 cm más corto y estíralo al coser: así abraza y no se abre.".format(open)
        }
        warnings += Bodice.FOLD_DART
        return DraftResult(pieces, warnings)
    }

    companion object {
        const val BUST_EASE = 6.0
        const val WAIST_EASE = 4.0
        /** Cuánto sube la cintura en el costado, para que caiga pareja con las pinzas cerradas. */
        private const val SIDE_RISE = 0.8
        private const val PEPLUM = 18.0
        private const val GATHER = 1.75
        private const val ZIP = 16.0
    }
}
