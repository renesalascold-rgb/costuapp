package com.rene.costup.pattern

import kotlin.math.cos
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin
import kotlin.math.tan

/**
 * ROPA DE HOMBRE PARA EL TORSO: playeras, polo, camisas, guayabera, sobrecamisa, sudaderas y chamarra.
 *
 * Trazado PROPIO de Costup. Cuerpo por cuartos de pecho con holgura repartida; la copa de la manga se
 * calcula para que mida lo mismo que la sisa más su embebido. No reproduce ningún libro. Hay que
 * probarlo en manta.
 *
 * Coordenadas en cm, y = 0 en la nuca, x = 0 en el centro (trasero o delantero), costado a la derecha.
 */
sealed class ShirtBlock(
    final override val id: String,
    final override val name: String,
    final override val summary: String,
    /** Holgura total en el pecho. */
    val ease: Double,
    /** Cuánto baja la costura del hombro por el brazo. Negativo = hombro más angosto. */
    private val drop: Double,
    private val front: Front,
    private val arm: Arm,
    private val neckStyle: Neck,
    private val hemStyle: Hem,
    /** Tela de punto: sin abertura, entra por la cabeza. */
    private val knit: Boolean = false,
    final override val type: GarmentType = GarmentType.TOPS,
) : PatternBlock {

    /** Cómo cierra el frente: pieza entera, orilla doblada con botones, vista aparte con botones, o cierre. */
    enum class Front { WHOLE, PLACKET, FACING, ZIP }
    enum class Arm { NONE, SHORT, CUFF, RIB }
    enum class Neck { RIB, BOUND, CUBAN, STAND, BAND, POLO, HOOD, RIB_COLLAR }
    enum class Hem { STRAIGHT, TAIL, RIB }

    data object Tee : ShirtBlock(
        "playera_basica", "Playera básica", "Cuello redondo y manga corta, en tela de punto.",
        ease = 10.0, drop = 1.0, Front.WHOLE, Arm.SHORT, Neck.RIB, Hem.STRAIGHT, knit = true,
    )

    data object Polo : ShirtBlock(
        "playera_polo", "Playera polo", "Cuello tejido y aletilla de dos botones.",
        ease = 9.0, drop = 0.5, Front.WHOLE, Arm.SHORT, Neck.POLO, Hem.STRAIGHT, knit = true,
    )

    data object Tank : ShirtBlock(
        "playera_sin_manga", "Playera sin manga", "Escote amplio y orillas con vivo. La más rápida.",
        ease = 8.0, drop = -5.5, Front.WHOLE, Arm.NONE, Neck.BOUND, Hem.STRAIGHT, knit = true,
    )

    data object Cuban : ShirtBlock(
        "camisa_cubana", "Camisa cubana", "Holgada, cuello abierto y manga corta.",
        ease = 20.0, drop = 2.5, Front.FACING, Arm.SHORT, Neck.CUBAN, Hem.STRAIGHT,
    )

    data object Guayabera : ShirtBlock(
        "guayabera", "Guayabera", "Cuatro bolsillos y alforzas al frente. Para usar por fuera.",
        ease = 18.0, drop = 1.5, Front.FACING, Arm.SHORT, Neck.CUBAN, Hem.STRAIGHT,
    )

    data object Band : ShirtBlock(
        "camisa_cuello_mao", "Camisa de cuello mao", "Cuello de tira, holgada y con puño. Va bien en lino.",
        ease = 18.0, drop = 1.0, Front.PLACKET, Arm.CUFF, Neck.BAND, Hem.TAIL,
    )

    data object LongSleeve : ShirtBlock(
        "camisa_manga_larga", "Camisa de manga larga", "Cuello con tirilla, canesú, tabla atrás y puños.",
        ease = 14.0, drop = 0.5, Front.PLACKET, Arm.CUFF, Neck.STAND, Hem.TAIL,
    )

    data object Overshirt : ShirtBlock(
        "sobrecamisa", "Sobrecamisa", "Gruesa y holgada, con dos bolsillos de tapa.",
        ease = 24.0, drop = 2.5, Front.FACING, Arm.CUFF, Neck.CUBAN, Hem.STRAIGHT,
    )

    data object Sweatshirt : ShirtBlock(
        "sudadera", "Sudadera", "Cuello redondo, puños y cintura de rib.",
        ease = 20.0, drop = 2.5, Front.WHOLE, Arm.RIB, Neck.RIB, Hem.RIB, knit = true, type = GarmentType.OUTER,
    )

    data object Hoodie : ShirtBlock(
        "sudadera_capucha", "Sudadera con capucha", "Capucha de dos piezas y bolsa al frente.",
        ease = 22.0, drop = 2.5, Front.WHOLE, Arm.RIB, Neck.HOOD, Hem.RIB, knit = true, type = GarmentType.OUTER,
    )

    data object Bomber : ShirtBlock(
        "chamarra_bomber", "Chamarra bomber", "Con cierre, forro, y cuello y puños de rib.",
        ease = 24.0, drop = 2.0, Front.ZIP, Arm.RIB, Neck.RIB_COLLAR, Hem.RIB, type = GarmentType.OUTER,
    )

    override val method = "Trazado propio de Costup con proporciones de sastrería. Cose primero una prueba en manta."
    override val required get() = listOfNotNull(
        MeasurementKey.CHEST, MeasurementKey.SHOULDERS, MeasurementKey.SHIRT_LENGTH,
        MeasurementKey.SLEEVE.takeIf { arm == Arm.CUFF || arm == Arm.RIB },
    )
    override val checks = listOf(MeasurementKey.NECK, MeasurementKey.ARM, MeasurementKey.WAIST, MeasurementKey.HIP)

    /** Embebido total de la copa: lo que la manga mide de más que la sisa. */
    val capEase: Double get() = if (knit) 0.0 else 1.0
    private val buttons get() = front == Front.PLACKET || front == Front.FACING
    private val yoke get() = buttons

    override fun draft(m: Measurements): DraftResult {
        require(m)
        val warnings = mutableListOf<String>()
        val chest = m.getValue(MeasurementKey.CHEST)
        val shoulders = m.getValue(MeasurementKey.SHOULDERS)
        val neck = m[MeasurementKey.NECK] ?: (chest / 4 + 14.0)
        val armW = m[MeasurementKey.ARM] ?: (chest / 3)
        if (m[MeasurementKey.NECK] == null) warnings += "Sin la medida de cuello se usó una estimada (%.0f cm).".format(neck)
        if (m[MeasurementKey.ARM] == null && arm != Arm.NONE) warnings += "Sin la medida de brazo se usó una estimada (%.0f cm).".format(armW)
        if (knit) warnings += if (arm == Arm.RIB) "Usa felpa o french terry. Cose con aguja de punta de bola y puntada zigzag angosta."
        else "Usa tela de punto (jersey de algodón). En tela plana no pasa por la cabeza."

        // ---------- Niveles y anchos ----------
        val yScye = chest / 8 + 10.5 + ease * 0.1
        val full = m.getValue(MeasurementKey.SHIRT_LENGTH)
        val yHem = max(full - 1.0 - if (hemStyle == Hem.RIB) RIB_BAND + 2.0 else 0.0, yScye + 20.0)
        val backW = (chest + ease) / 4 + 0.5
        val frontW = (chest + ease) / 4 - 0.5
        // Si la cadera o la panza piden más que el pecho, el costado abre hacia abajo.
        val below = max((m[MeasurementKey.HIP] ?: 0.0) / 4 + 1.5, (m[MeasurementKey.WAIST] ?: 0.0) / 4 + 2.5)
        val flare = max(0.0, below - (chest + ease) / 4)
        val base = neck / 5 + 0.3
        // Al abrir el escote, la punta del hombro baja por la línea del hombro.
        val open = when (neckStyle) { Neck.RIB -> if (arm == Arm.RIB) 0.9 else 0.5; Neck.BOUND -> 3.4; Neck.HOOD, Neck.RIB_COLLAR -> 0.9; else -> 0.0 }
        val neckW = base + open
        val tail = if (hemStyle == Hem.TAIL) 5.0 else 0.0

        // ---------- Espalda ----------
        val slopeB = Math.toRadians(18.0)
        val snpB = Pt(neckW, -2.2 + open * tan(slopeB))
        val shoulderLen = max((shoulders / 2 + drop - neckW) / cos(slopeB), if (arm == Arm.NONE) 4.5 else 9.0)
        val tipB = snpB + Pt(cos(slopeB), sin(slopeB)) * shoulderLen
        val sideB = Pt(backW, yScye)
        val midB = Pt(min(tipB.x - 0.8, backW - 2.0), yScye * 0.6)
        val sideHemB = Pt(backW + flare, yHem - tail)
        val nape = Pt(0.0, if (neckStyle == Neck.BOUND) 2.5 else 0.0)
        val backNeck = CubicSeg(nape, Pt(neckW * 0.5, nape.y), Pt(neckW * 0.82, snpB.y + (nape.y - snpB.y) * 0.54), snpB)
        val armB = Parts.armhole(tipB, slopeB, midB, sideB, 0.6)

        // ---------- Delantero ----------
        val slopeF = Math.toRadians(20.0)
        val snpF = Pt(neckW, -1.5 + open * tan(slopeF))
        val tipF = snpF + Pt(cos(slopeF), sin(slopeF)) * shoulderLen
        val sideF = Pt(frontW, yScye)
        val midF = Pt(min(tipF.x - 2.0, frontW - 3.0), yScye * 0.66)
        val sideHemF = Pt(frontW + flare, yHem - tail)
        val cfNeck = Pt(0.0, -1.5 + neck / 5 + when (neckStyle) {
            Neck.RIB -> 2.0; Neck.BOUND -> 7.5; Neck.CUBAN -> 2.0; Neck.STAND, Neck.BAND -> 0.8; Neck.POLO -> 1.2; Neck.HOOD -> 2.4; Neck.RIB_COLLAR -> 1.6
        })
        val drop0 = cfNeck.y - snpF.y
        val frontNeck = CubicSeg(cfNeck, Pt(neckW * 0.6, cfNeck.y), Pt(neckW * 0.98, snpF.y + drop0 * 0.5), snpF)
        val armF = Parts.armhole(tipF, slopeF, midF, sideF, 0.75)

        val hemAllowance = when (hemStyle) { Hem.TAIL -> 1.0; Hem.RIB -> 1.0; Hem.STRAIGHT -> if (knit) 2.5 else 3.0 }
        fun hem(side: Pt, end: Pt): Seg =
            if (tail == 0.0) LineSeg(side, end)
            else CubicSeg(side, side + Pt(-side.x * 0.35, 0.3), end + Pt(side.x * 0.45, 0.0), end)

        // ---------- Piezas del cuerpo ----------
        // Orilla doblada sobre sí misma, o lo justo para el cruce cuando la vista va aparte.
        val edge = when (front) { Front.PLACKET -> -(Parts.STAND + 3.5); Front.FACING -> -Parts.STAND; else -> 0.0 }
        val topEdge = Pt(edge, cfNeck.y)
        val hemEdge = Pt(edge, yHem)
        val cfHem = Pt(0.0, yHem)
        val frontOutline = buildList<Seg> {
            add(LineSeg(snpF, tipF))                                  // 0 hombro
            addAll(armF)                                              // 1–2 sisa
            add(LineSeg(sideF, sideHemF))                             // 3 costado
            add(hem(sideHemF, cfHem))                                 // 4 bajo
            if (buttons) add(LineSeg(cfHem, hemEdge))                 // 5 (camisas) bajo del cruce
            add(LineSeg(if (buttons) hemEdge else cfHem, if (buttons) topEdge else cfNeck)) // centro u orilla
            if (buttons) add(LineSeg(topEdge, cfNeck))                // cuello del cruce
            add(frontNeck)                                            // último: escote
        }
        val marks = if (!buttons) emptyList() else {
            val first = if (front == Front.PLACKET) cfNeck.y + 6.5 else cfNeck.y + 1.5
            val last = yHem - if (hemStyle == Hem.TAIL) 15.0 else 11.0
            val rows = if (front == Front.PLACKET) 6 else 5
            (0 until rows).map { Mark(Pt(0.0, first + (last - first) * it / (rows - 1)), "${it + 1}") }
        }
        val px = max(frontW * 0.28, 5.0)
        val py = yScye - 3.0
        val whole = front == Front.WHOLE
        val frontPiece = Piece(
            name = "Delantero",
            cutInstruction = if (whole) "Cortar 1 al doblez" else if (front == Front.ZIP) "Cortar 2 en tela y 2 en forro" else "Cortar 2 en espejo",
            outline = frontOutline, darts = emptyList(),
            grainStart = Pt(4.0, yScye + 14.0), grainEnd = Pt(4.0, yHem - 8.0),
            notches = listOfNotNull(Notch(midF), if (front == Front.ZIP) Notch(cfNeck) else null), labelAt = Pt(6.5, yScye + 16.0),
            points = mapOf("snp" to snpF, "tip" to tipF, "side" to sideF, "sideHem" to sideHemF, "cfNeck" to cfNeck),
            guides = buildList {
                if (whole) add(Guide(listOf(cfNeck, cfHem), "Doblez"))
                if (buttons) add(Guide(listOf(cfNeck, cfHem), "Centro"))
                if (front == Front.PLACKET) add(Guide(listOf(Pt(-Parts.STAND, cfNeck.y), Pt(-Parts.STAND, yHem)), "Doblez"))
                when (this@ShirtBlock) {
                    Guayabera -> {
                        add(Guide(listOf(Pt(px, py), Pt(px + POCKET_W, py)), "Bolsillo"))
                        add(Guide(listOf(Pt(px - 1.0, yHem - 24.0), Pt(px + 14.0, yHem - 24.0)), "Bolsillo grande"))
                        for (i in 0 until TUCKS) add(Guide(listOf(Pt(px + 2.0 + i * 2.0, tuckTop(snpF, tipF, px + 2.0 + i * 2.0)), Pt(px + 2.0 + i * 2.0, yHem)), if (i == 0) "Alforzas" else ""))
                    }
                    Polo -> add(Guide(listOf(cfNeck, cfNeck + Pt(0.0, POLO_SLIT)), "Abertura"))
                    Bomber -> add(Guide(listOf(Pt(px + 3.0, yHem - 5.0), Pt(px + 9.0, yHem - 20.0)), "Bolsillo"))
                    Hoodie -> add(Guide(listOf(Pt(0.0, yHem - KANGAROO_H - 1.0), Pt(10.0, yHem - KANGAROO_H - 1.0)), "Bolsa"))
                    else -> if (buttons && this@ShirtBlock != Band) add(Guide(listOf(Pt(px, py), Pt(px + POCKET_W, py)), "Bolsillo"))
                }
            },
            marks = marks,
            cuts = if (whole) mapOf(Fabric.MAIN to 1) else if (front == Front.ZIP) mapOf(Fabric.MAIN to 2, Fabric.LINING to 2) else mapOf(Fabric.MAIN to 2),
            allowances = when { buttons -> mapOf(4 to hemAllowance, 5 to hemAllowance, 6 to if (front == Front.PLACKET) 0.0 else 1.5); whole -> mapOf(4 to hemAllowance, 5 to 0.0); else -> mapOf(4 to hemAllowance) },
            onFold = whole,
        )

        val pieces = mutableListOf(frontPiece)
        val pleat = if (front == Front.PLACKET) BACK_PLEAT else 0.0
        if (!yoke) {
            pieces += Piece(
                name = "Espalda", cutInstruction = if (front == Front.ZIP) "Cortar 1 al doblez en tela y 1 en forro" else "Cortar 1 al doblez",
                outline = buildList {
                    add(LineSeg(snpB, tipB)); addAll(armB); add(LineSeg(sideB, sideHemB))
                    add(LineSeg(sideHemB, cfHem)); add(LineSeg(cfHem, nape)); add(backNeck)
                },
                darts = emptyList(), grainStart = Pt(4.0, yScye + 14.0), grainEnd = Pt(4.0, yHem - 8.0),
                notches = listOf(Notch(midB, 2)), labelAt = Pt(6.5, yScye + 16.0),
                points = mapOf("snp" to snpB, "tip" to tipB, "side" to sideB, "sideHem" to sideHemB),
                guides = listOf(Guide(listOf(nape, cfHem), "Doblez")),
                cuts = if (front == Front.ZIP) mapOf(Fabric.MAIN to 1, Fabric.LINING to 1) else mapOf(Fabric.MAIN to 1),
                allowances = mapOf(4 to hemAllowance, 5 to 0.0), onFold = true,
            )
        } else {
            // El canesú corta la espalda a la altura yYoke; la sisa se parte ahí mismo.
            val yYoke = max(yScye * 0.4, tipB.y + 4.0)
            val top = armB[0]
            val t = TrouserBlock.bisect(0.0, 1.0) { top.at(it).y - yYoke }
            val (armYoke, armRest) = top.split(t)
            val cut = armYoke.end
            val cbYoke = Pt(0.0, cut.y)
            val foldTop = Pt(-pleat, cut.y)
            val foldHem = Pt(-pleat, yHem)
            pieces += Piece(
                name = "Espalda", cutInstruction = "Cortar 1 al doblez",
                outline = buildList {
                    add(LineSeg(foldTop, cut)); add(armRest); add(armB[1]); add(LineSeg(sideB, sideHemB))
                    add(hem(sideHemB, cfHem))
                    if (pleat > 0) add(LineSeg(cfHem, foldHem))
                    add(LineSeg(foldHem, foldTop))
                },
                darts = emptyList(), grainStart = Pt(4.0, yScye + 14.0), grainEnd = Pt(4.0, yHem - 8.0),
                notches = listOf(Notch(midB, 2)), labelAt = Pt(6.5, yScye + 16.0),
                points = mapOf("side" to sideB, "sideHem" to sideHemB),
                guides = listOfNotNull(
                    Guide(listOf(foldTop, foldHem), "Doblez"),
                    if (pleat > 0) Guide(listOf(cbYoke, cbYoke + Pt(0.0, 8.0)), "Tabla") else null,
                ),
                cuts = mapOf(Fabric.MAIN to 1),
                allowances = if (pleat > 0) mapOf(4 to hemAllowance, 5 to hemAllowance, 6 to 0.0) else mapOf(4 to hemAllowance, 5 to 0.0),
                onFold = true,
            )
            pieces += Piece(
                name = "Canesú", cutInstruction = "Cortar 2 al doblez",
                outline = listOf(LineSeg(snpB, tipB), armYoke, LineSeg(cut, cbYoke), LineSeg(cbYoke, nape), backNeck),
                darts = emptyList(), grainStart = Pt(1.2, 1.5), grainEnd = Pt(1.2, cut.y - 1.5),
                notches = emptyList(), labelAt = Pt(4.0, 4.0),
                points = mapOf("snp" to snpB, "tip" to tipB), guides = listOf(Guide(listOf(nape, cbYoke), "Doblez")),
                cuts = mapOf(Fabric.MAIN to 2), allowances = mapOf(3 to 0.0), onFold = true,
            )
        }

        // ---------- Manga ----------
        val reach = m[MeasurementKey.SLEEVE] ?: 62.0
        val ribCuff = armW * 0.56 + 3.5
        val spec = Parts.Sleeve(
            armF, armB, armW, capEase, capRatio = when { arm == Arm.RIB -> 0.24; knit -> 0.29; else -> 0.26 },
            armEase = when { arm == Arm.RIB -> 9.0; knit -> 4.0; else -> 6.0 }, end = 0.0,
        )
        when (arm) {
            Arm.SHORT -> pieces += Parts.sleeve(spec.copy(end = reach * 0.38 - drop, hem = 3.0), warnings).piece
            Arm.CUFF -> pieces += Parts.longSleeve(spec, reach + 2.0 - drop - Parts.CUFF, warnings).piece
            Arm.RIB -> {
                val width = Parts.sleeve(spec.copy(end = reach), mutableListOf()).width
                val s = Parts.sleeve(spec.copy(end = reach + 1.0 - drop - RIB_CUFF, taper = min(ribCuff * 1.4 / width, 0.9), hem = 1.0), warnings).piece
                pieces += if (front == Front.ZIP) s.copy(cutInstruction = "Cortar 2 en tela y 2 en forro", cuts = mapOf(Fabric.MAIN to 2, Fabric.LINING to 2)) else s
            }
            Arm.NONE -> {}
        }

        // ---------- Cuello, puños y bolsillos ----------
        val neckHalf = backNeck.length() + frontNeck.length()
        fun rib(name: String, w: Double, len: Double, n: Int = 1) =
            Parts.strip(name, "Cortar $n en rib. Doblar a lo largo", w, len, mapOf(Fabric.RIB to n), fold = true)
        when (neckStyle) {
            // El rib mide menos que el escote para que no se abra.
            Neck.RIB -> pieces += rib("Cuello de rib", 5.0, 2 * neckHalf * 0.87)
            Neck.BOUND -> {
                val armhole = armF.sumOf { it.length() } + armB.sumOf { it.length() }
                pieces += rib("Vivo del escote", 4.0, 2 * neckHalf * 0.9)
                pieces += rib("Vivo de las sisas", 4.0, armhole * 0.9, 2)
            }
            Neck.CUBAN -> {
                pieces += Parts.collar(neckHalf, 1.5, 7.0, 2.2, 7.5)
                pieces += facing(snpF, slopeF, cfNeck, frontNeck, yHem)
            }
            Neck.STAND -> {
                val band = Parts.collarStand(neckHalf)
                pieces += band
                pieces += Parts.collar(band.points.getValue("topLength").x, 1.2, 4.6, 1.8, 7.2)
            }
            Neck.BAND -> pieces += Parts.collarStand(neckHalf, 3.4).copy(name = "Cuello mao")
            Neck.POLO -> {
                pieces += Parts.strip("Cuello tejido", "Cortar 1 en rib, o usa un cuello de polo ya hecho", 8.0, 2 * neckHalf * 0.96, mapOf(Fabric.RIB to 1))
                pieces += Parts.strip("Aletilla", "Cortar 2. Doblar a lo largo", 6.5, POLO_SLIT + 2.0, mapOf(Fabric.MAIN to 2, Fabric.INTERFACING to 2), fold = true)
            }
            Neck.HOOD -> {
                pieces += hood(neckHalf)
                pieces += kangaroo()
            }
            Neck.RIB_COLLAR -> pieces += rib("Cuello de rib", 10.0, 2 * neckHalf * 0.82)
        }
        if (arm == Arm.CUFF) {
            pieces += Parts.cuff(armW)
            warnings += "El puño sale de %.0f cm, estimado con tu brazo. Mide tu muñeca y ajusta el largo del puño si hace falta.".format(Parts.cuffLength(armW))
        }
        if (arm == Arm.RIB) pieces += rib("Puño de rib", 2 * RIB_CUFF, ribCuff, 2)
        if (hemStyle == Hem.RIB) pieces += rib("Cintura de rib", 2 * RIB_BAND, 2 * (sideHemF.x + sideHemB.x) * 0.82)
        when (this) {
            Cuban, LongSleeve -> pieces += Parts.pocket(1, POCKET_W)
            Guayabera -> {
                pieces += Parts.pocket(2, POCKET_W, 14.0)
                pieces += Parts.pocket(2, 15.0, 18.0, "Bolsillo grande")
                warnings += "Cose las alforzas en la tela antes de cortar el delantero: %d por lado, de 3 mm, sobre las líneas marcadas. Cada una come 0.6 cm.".format(TUCKS)
                warnings += "Deja 8 cm abiertos abajo en cada costado."
            }
            Overshirt -> {
                pieces += Parts.pocket(2, 13.5, 15.5)
                pieces += Parts.flap(2, 13.9)
            }
            Bomber -> {
                pieces += Parts.strip("Cartera del bolsillo", "Cortar 2. Doblar a lo largo", 5.0, 16.5, mapOf(Fabric.MAIN to 2, Fabric.INTERFACING to 2), fold = true)
                pieces += Parts.strip("Bolsa de bolsillo", "Cortar 4 en forro", 17.0, 22.0, mapOf(Fabric.LINING to 4))
                warnings += "Compra un cierre separable de %.0f cm: llega del escote a la cintura de rib.".format(yHem - cfNeck.y + RIB_BAND)
            }
            else -> {}
        }
        return DraftResult(pieces, warnings)
    }

    /** Altura de la línea del hombro en [x]. */
    private fun tuckTop(snp: Pt, tip: Pt, x: Double) = if (x <= snp.x) snp.y + 2.0 else lerp(snp, tip, ((x - snp.x) / (tip.x - snp.x)).coerceIn(0.0, 1.0)).y

    private fun facing(snp: Pt, slope: Double, cf: Pt, neckSeg: CubicSeg, yHem: Double): Piece {
        val shoulderIn = snp + Pt(cos(slope), sin(slope)) * 3.5
        val bend = Pt(6.0, cf.y + 14.0)
        val edgeTop = Pt(-Parts.STAND, cf.y); val edgeHem = Pt(-Parts.STAND, yHem); val inHem = Pt(6.0, yHem)
        return Piece(
            name = "Vista delantera", cutInstruction = "Cortar 2 en tela y 2 en entretela",
            outline = listOf(
                LineSeg(snp, shoulderIn), CubicSeg(shoulderIn, shoulderIn + Pt(-0.8, 8.0), bend - Pt(0.0, 8.0), bend),
                LineSeg(bend, inHem), LineSeg(inHem, edgeHem), LineSeg(edgeHem, edgeTop), LineSeg(edgeTop, cf), neckSeg,
            ),
            darts = emptyList(), grainStart = Pt(0.4, cf.y + 12.0), grainEnd = Pt(0.4, yHem - 8.0),
            notches = listOf(Notch(cf)), labelAt = Pt(1.2, cf.y + 18.0), points = emptyMap(),
            cuts = mapOf(Fabric.MAIN to 2, Fabric.INTERFACING to 2), allowances = mapOf(3 to 3.0),
        )
    }

    /** Capucha de dos piezas: la orilla de abajo mide medio escote. El frente queda a la izquierda. */
    private fun hood(neckHalf: Double): Piece {
        val h = 36.0; val d = 26.0
        val cf = Pt(0.0, h)
        fun bottom(x: Double) = CubicSeg(cf, Pt(x * 0.35, h + 1.2), Pt(x * 0.7, h + 0.6), Pt(x, h - 2.2))
        val b = bottom(TrouserBlock.bisect(neckHalf * 0.8, neckHalf * 1.05) { bottom(it).length() - neckHalf })
        val back = Pt(d, h * 0.42); val crown = Pt(d * 0.42, 0.0); val front = Pt(0.0, 0.8)
        return Piece(
            name = "Capucha", cutInstruction = "Cortar 2 en espejo",
            outline = listOf(
                b, CubicSeg(b.end, b.end + Pt((d - b.end.x) * 0.5, -h * 0.14), Pt(d, h * 0.64), back),
                CubicSeg(back, Pt(d, h * 0.12), Pt(d * 0.72, 0.0), crown), LineSeg(crown, front), LineSeg(front, cf),
            ),
            darts = emptyList(), grainStart = Pt(6.0, 6.0), grainEnd = Pt(6.0, h - 6.0), notches = listOf(Notch(b.at(0.45))), labelAt = Pt(8.0, h * 0.5),
            points = mapOf("neck" to b.end), guides = listOf(Guide(listOf(Pt(2.0, 0.8), Pt(2.0, h)), "Túnel del cordón")), marks = listOf(Mark(Pt(1.6, h - 3.0), "Ojillo")),
            cuts = mapOf(Fabric.MAIN to 2), allowances = mapOf(4 to 3.5),
        )
    }

    /** Media bolsa canguro al doblez. */
    private fun kangaroo(): Piece {
        val a = Pt(0.0, 0.0); val b = Pt(10.0, 0.0); val c = Pt(16.0, 11.0); val d = Pt(16.0, KANGAROO_H); val e = Pt(0.0, KANGAROO_H)
        return Piece(
            name = "Bolsa canguro", cutInstruction = "Cortar 1 al doblez",
            outline = listOf(LineSeg(a, b), LineSeg(b, c), LineSeg(c, d), LineSeg(d, e), LineSeg(e, a)), darts = emptyList(),
            grainStart = Pt(2.0, 4.0), grainEnd = Pt(2.0, KANGAROO_H - 3.0), notches = emptyList(), labelAt = Pt(3.5, 9.0), points = emptyMap(),
            guides = listOf(Guide(listOf(a, e), "Doblez")), cuts = mapOf(Fabric.MAIN to 1), allowances = mapOf(1 to 2.5, 4 to 0.0), onFold = true,
        )
    }

    private companion object {
        const val BACK_PLEAT = 3.0
        const val POCKET_W = 12.0
        const val RIB_CUFF = 6.0
        const val RIB_BAND = 6.0
        const val POLO_SLIT = 15.0
        const val KANGAROO_H = 19.0
        const val TUCKS = 5
    }
}
