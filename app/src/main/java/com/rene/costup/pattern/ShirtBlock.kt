package com.rene.costup.pattern

import kotlin.math.cos
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin

/**
 * CAMISAS Y PLAYERA DE HOMBRE: playera de cuello redondo, camisa cubana de manga corta y camisa de
 * manga larga con cuello de tirilla y puño.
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
    final override val garment: Garment,
    /** Holgura total en el pecho. */
    val ease: Double,
    /** Cuánto baja la costura del hombro por el brazo. */
    private val drop: Double,
    private val style: Style,
) : PatternBlock {

    enum class Style { TEE, CUBAN, LONG }

    data object Tee : ShirtBlock(
        "playera_basica", "Playera básica", "Cuello redondo y manga corta, en tela de punto.", Garment.TEE,
        ease = 10.0, drop = 1.0, style = Style.TEE,
    )

    data object Cuban : ShirtBlock(
        "camisa_cubana", "Camisa cubana", "Holgada, cuello abierto y manga corta.", Garment.CUBAN,
        ease = 20.0, drop = 2.5, style = Style.CUBAN,
    )

    data object LongSleeve : ShirtBlock(
        "camisa_manga_larga", "Camisa de manga larga", "Cuello con tirilla, canesú, tabla atrás y puños.", Garment.SHIRT,
        ease = 14.0, drop = 0.5, style = Style.LONG,
    )

    override val method = "Trazado propio de Costup con proporciones de sastrería. Cose primero una prueba en manta."
    override val required = listOfNotNull(
        MeasurementKey.CHEST, MeasurementKey.SHOULDERS, MeasurementKey.SHIRT_LENGTH,
        MeasurementKey.SLEEVE.takeIf { style == Style.LONG },
    )
    override val checks = listOf(MeasurementKey.NECK, MeasurementKey.ARM, MeasurementKey.WAIST, MeasurementKey.HIP)

    /** Embebido total de la copa: lo que la manga mide de más que la sisa. */
    val capEase: Double get() = if (style == Style.TEE) 0.0 else 1.0

    override fun draft(m: Measurements): DraftResult {
        val missing = required.filter { m[it] == null }
        if (missing.isNotEmpty()) throw MissingMeasurementException(missing)
        val warnings = mutableListOf<String>()
        val chest = m.getValue(MeasurementKey.CHEST)
        val shoulders = m.getValue(MeasurementKey.SHOULDERS)
        val neck = m[MeasurementKey.NECK] ?: (chest / 4 + 14.0)
        val arm = m[MeasurementKey.ARM] ?: (chest / 3)
        if (m[MeasurementKey.NECK] == null) warnings += "Sin la medida de cuello se usó una estimada (%.0f cm).".format(neck)
        if (m[MeasurementKey.ARM] == null) warnings += "Sin la medida de brazo se usó una estimada (%.0f cm).".format(arm)
        if (style == Style.TEE) warnings += "Usa tela de punto (jersey de algodón). En tela plana no pasa por la cabeza."

        // ---------- Niveles y anchos ----------
        val yScye = chest / 8 + 10.5 + ease * 0.1
        val yHem = max(m.getValue(MeasurementKey.SHIRT_LENGTH) - 1.0, yScye + 20.0)
        val backW = (chest + ease) / 4 + 0.5
        val frontW = (chest + ease) / 4 - 0.5
        // Si la cadera o la panza piden más que el pecho, el costado abre hacia abajo.
        val below = max((m[MeasurementKey.HIP] ?: 0.0) / 4 + 1.5, (m[MeasurementKey.WAIST] ?: 0.0) / 4 + 2.5)
        val flare = max(0.0, below - (chest + ease) / 4)
        val neckW = neck / 5 + if (style == Style.TEE) 0.8 else 0.3
        val tail = if (style == Style.LONG) 5.0 else 0.0      // bajo curvo

        // ---------- Espalda ----------
        val slopeB = Math.toRadians(18.0)
        val snpB = Pt(neckW, -2.2)
        val shoulderLen = max((shoulders / 2 + drop - neckW) / cos(slopeB), 9.0)
        val tipB = snpB + Pt(cos(slopeB), sin(slopeB)) * shoulderLen
        val sideB = Pt(backW, yScye)
        val midB = Pt(min(tipB.x - 0.8, backW - 2.0), yScye * 0.6)
        val sideHemB = Pt(backW + flare, yHem - tail)
        val nape = Pt(0.0, 0.0)
        val backNeck = CubicSeg(nape, Pt(neckW * 0.55, 0.0), Pt(neckW * 0.95, -0.7), snpB)
        val armB = armhole(tipB, slopeB, midB, sideB, 0.6)

        // ---------- Delantero ----------
        val slopeF = Math.toRadians(20.0)
        val snpF = Pt(neckW, -1.5)
        val tipF = snpF + Pt(cos(slopeF), sin(slopeF)) * shoulderLen
        val sideF = Pt(frontW, yScye)
        val midF = Pt(min(tipF.x - 2.0, frontW - 3.0), yScye * 0.66)
        val sideHemF = Pt(frontW + flare, yHem - tail)
        val cfNeck = Pt(0.0, snpF.y + neck / 5 + when (style) { Style.TEE -> 2.0; Style.CUBAN -> 2.0; Style.LONG -> 0.8 })
        val drop0 = cfNeck.y - snpF.y
        val frontNeck = CubicSeg(cfNeck, Pt(neckW * 0.6, cfNeck.y), Pt(neckW * 0.98, snpF.y + drop0 * 0.5), snpF)
        val armF = armhole(tipF, slopeF, midF, sideF, 0.75)

        val hemAllowance = when (style) { Style.TEE -> 2.5; Style.CUBAN -> 3.0; Style.LONG -> 1.0 }
        fun hem(side: Pt, end: Pt): Seg =
            if (tail == 0.0) LineSeg(side, end)
            else CubicSeg(side, side + Pt(-side.x * 0.35, 0.3), end + Pt(side.x * 0.45, 0.0), end)

        // ---------- Piezas del cuerpo ----------
        val stand = if (style == Style.TEE) 0.0 else STAND
        // Manga larga: la orilla se dobla sobre sí misma. Cubana: lleva vista aparte.
        val edge = if (style == Style.LONG) -(STAND + 3.5) else -stand
        val topEdge = Pt(edge, cfNeck.y)
        val hemEdge = Pt(edge, yHem)
        val frontOutline = buildList<Seg> {
            add(LineSeg(snpF, tipF))                                  // 0 hombro
            addAll(armF)                                              // 1–2 sisa
            add(LineSeg(sideF, sideHemF))                             // 3 costado
            add(hem(sideHemF, Pt(0.0, yHem)))                         // 4 bajo
            if (stand > 0) add(LineSeg(Pt(0.0, yHem), hemEdge))       // 5 (camisas) bajo del cruce
            add(LineSeg(if (stand > 0) hemEdge else Pt(0.0, yHem), if (stand > 0) topEdge else cfNeck)) // centro u orilla
            if (stand > 0) add(LineSeg(topEdge, cfNeck))              // cuello del cruce
            add(frontNeck)                                            // último: escote
        }
        val buttonTop = if (style == Style.LONG) cfNeck.y + 6.5 else cfNeck.y + 1.5
        val buttonEnd = yHem - if (style == Style.LONG) 15.0 else 11.0
        val rows = if (style == Style.LONG) 6 else 5
        val marks = if (stand == 0.0) emptyList() else
            (0 until rows).map { Mark(Pt(0.0, buttonTop + (buttonEnd - buttonTop) * it / (rows - 1)), "${it + 1}") }
        val px = max(frontW * 0.28, 5.0)
        val py = yScye - 3.0
        val front = Piece(
            name = "Delantero",
            cutInstruction = if (stand > 0) "Cortar 2 en espejo" else "Cortar 1 al doblez",
            outline = frontOutline, darts = emptyList(),
            grainStart = Pt(4.0, yScye + 14.0), grainEnd = Pt(4.0, yHem - 8.0),
            notches = listOf(Notch(midF)), labelAt = Pt(6.5, yScye + 16.0),
            points = mapOf("snp" to snpF, "tip" to tipF, "side" to sideF, "sideHem" to sideHemF, "cfNeck" to cfNeck),
            guides = buildList {
                if (stand == 0.0) add(Guide(listOf(cfNeck, Pt(0.0, yHem)), "Doblez"))
                else {
                    add(Guide(listOf(cfNeck, Pt(0.0, yHem)), "Centro"))
                    if (style == Style.LONG) add(Guide(listOf(Pt(-STAND, cfNeck.y), Pt(-STAND, yHem)), "Doblez"))
                    add(Guide(listOf(Pt(px, py), Pt(px + POCKET_W, py)), "Bolsillo"))
                }
            },
            marks = marks,
            cuts = mapOf(Fabric.MAIN to if (stand > 0) 2 else 1),
            allowances = if (stand > 0) mapOf(4 to hemAllowance, 5 to hemAllowance) else mapOf(4 to hemAllowance, 5 to 0.0),
            onFold = stand == 0.0,
        )

        val pieces = mutableListOf(front)
        val pleat = if (style == Style.LONG) BACK_PLEAT else 0.0
        if (style == Style.TEE) {
            pieces += Piece(
                name = "Espalda", cutInstruction = "Cortar 1 al doblez",
                outline = buildList {
                    add(LineSeg(snpB, tipB)); addAll(armB); add(LineSeg(sideB, sideHemB))
                    add(LineSeg(sideHemB, Pt(0.0, yHem))); add(LineSeg(Pt(0.0, yHem), nape)); add(backNeck)
                },
                darts = emptyList(), grainStart = Pt(4.0, yScye + 14.0), grainEnd = Pt(4.0, yHem - 8.0),
                notches = listOf(Notch(midB, 2)), labelAt = Pt(6.5, yScye + 16.0),
                points = mapOf("snp" to snpB, "tip" to tipB, "side" to sideB, "sideHem" to sideHemB),
                guides = listOf(Guide(listOf(nape, Pt(0.0, yHem)), "Doblez")),
                cuts = mapOf(Fabric.MAIN to 1), allowances = mapOf(4 to hemAllowance, 5 to 0.0), onFold = true,
            )
        } else {
            // El canesú corta la espalda a la altura yYoke; la sisa se parte ahí mismo.
            val yYoke = max(yScye * 0.4, tipB.y + 4.0)
            val top = armB[0] as CubicSeg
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
                    add(hem(sideHemB, Pt(0.0, yHem)))
                    if (pleat > 0) add(LineSeg(Pt(0.0, yHem), foldHem))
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
        val lenF = armF.sumOf { it.length() }
        val lenB = armB.sumOf { it.length() }
        pieces += sleeve(m, lenF, lenB, arm, warnings)

        // ---------- Cuello ----------
        val neckHalf = backNeck.length() + frontNeck.length()
        when (style) {
            Style.TEE -> pieces += rib(neckHalf)
            Style.CUBAN -> {
                pieces += collar("Cuello", neckHalf, 1.5, 7.0, 2.2, 7.5)
                pieces += facing(snpF, slopeF, cfNeck, frontNeck, yHem)
                pieces += pocket()
            }
            Style.LONG -> {
                val band = collarStand(neckHalf)
                pieces += band
                pieces += collar("Cuello", band.points.getValue("topLength").x, 1.2, 4.6, 1.8, 7.2)
                pieces += cuff(cuffLength(arm))
                pieces += pocket()
                warnings += "El puño sale de %.0f cm, estimado con tu brazo. Mide tu muñeca y ajusta el largo del puño si hace falta.".format(cuffLength(arm))
            }
        }
        return DraftResult(pieces, warnings)
    }

    private fun cuffLength(arm: Double) = arm * 0.56 + 6.5

    /** Sisa: sale perpendicular al hombro y llega horizontal al costado. [hollow] la mete más al cuerpo. */
    private fun armhole(tip: Pt, slope: Double, mid: Pt, side: Pt, hollow: Double): List<Seg> {
        val dir = Pt(-sin(slope), cos(slope))
        val h1 = mid.y - tip.y
        val h2 = side.y - mid.y
        return listOf(
            CubicSeg(tip, tip + dir * (h1 * 0.35), mid - Pt(0.0, h1 * 0.4), mid),
            CubicSeg(mid, mid + Pt(0.0, h2 * hollow), side - Pt((side.x - mid.x) * 0.65, 0.0), side),
        )
    }

    /** Media copa, del costado a la cima en (0,0). [dir] es -1 para el lado de la espalda y 1 para el frente. */
    private fun cap(w: Double, h: Double, dir: Int, hollow: Double) =
        CubicSeg(Pt(dir * w, h), Pt(dir * w * hollow, h), Pt(dir * w * 0.5, 0.0), Pt(0.0, 0.0))

    private fun sleeve(m: Measurements, lenF: Double, lenB: Double, arm: Double, warnings: MutableList<String>): Piece {
        fun widths(h: Double): Pair<Double, Double> {
            val f = TrouserBlock.bisect(4.0, 45.0) { cap(it, h, 1, 0.52).length() - (lenF + capEase / 2) }
            val b = TrouserBlock.bisect(4.0, 45.0) { cap(it, h, -1, 0.62).length() - (lenB + capEase / 2) }
            return f to b
        }
        // La copa baja hasta que el brazo quepa con holgura.
        var h = (lenF + lenB) * if (style == Style.TEE) 0.29 else 0.26
        val needed = arm + if (style == Style.TEE) 4.0 else 6.0
        while (h > 6.0 && widths(h).let { it.first + it.second } < needed) h -= 0.5
        val (wf, wb) = widths(h)
        if (wf + wb < needed) warnings += "La manga queda justa para tu brazo (%.0f cm de molde). Revisa la medida de brazo.".format(wf + wb)

        val long = style == Style.LONG
        val full = m[MeasurementKey.SLEEVE] ?: 62.0
        val end = if (long) full + 2.0 - drop - CUFF else max(full * 0.38 - drop, h + 7.0)
        // Manga larga: la boca lleva dos pliegues de 2.5 cm que se cierran en el puño.
        val k = if (long) min((cuffLength(arm) + 5.0) / (wf + wb), 0.95) else 0.93
        val hf = Pt(wf * k, end); val hb = Pt(-wb * k, end)
        val capB = cap(wb, h, -1, 0.62)
        val f = cap(wf, h, 1, 0.52)
        val capF = CubicSeg(f.end, f.c2, f.c1, f.start)
        val slit = hb.x * 0.5
        return Piece(
            name = "Manga", cutInstruction = "Cortar 2 en espejo",
            outline = listOf(capB, capF, LineSeg(capF.end, hf), LineSeg(hf, hb), LineSeg(hb, capB.start)),
            darts = emptyList(),
            grainStart = Pt(0.0, h * 0.7), grainEnd = Pt(0.0, end - 3.0),
            notches = listOf(Notch(Pt(0.0, 0.0)), Notch(capF.at(0.6)), Notch(capB.at(0.4), 2)),
            labelAt = Pt(2.0, h * 0.75),
            points = mapOf("hemF" to hf, "hemB" to hb, "under" to Pt(wf, h), "underB" to Pt(-wb, h)),
            guides = if (!long) emptyList() else listOf(
                Guide(listOf(Pt(slit, end - 14.0), Pt(slit, end)), "Abertura"),
                Guide(listOf(Pt(slit + 3.0, end - 5.0), Pt(slit + 3.0, end)), "Pliegue"),
                Guide(listOf(Pt(slit + 5.5, end - 5.0), Pt(slit + 5.5, end))),
                Guide(listOf(Pt(slit + 7.0, end - 5.0), Pt(slit + 7.0, end)), "Pliegue"),
                Guide(listOf(Pt(slit + 9.5, end - 5.0), Pt(slit + 9.5, end))),
            ),
            allowances = if (long) emptyMap() else mapOf(3 to 3.0),
        )
    }

    // ---------- Cuellos y piezas chicas ----------

    /** Medio cuello: la orilla de abajo mide [len]; sube [rise] hacia la punta. */
    private fun collar(name: String, len: Double, rise: Double, back: Double, out: Double, tip: Double): Piece {
        fun bottom(x: Double) = CubicSeg(Pt(0.0, 0.0), Pt(x * 0.4, 0.0), Pt(x * 0.75, -rise * 0.4), Pt(x, -rise))
        val b = bottom(TrouserBlock.bisect(len * 0.7, len * 1.1) { bottom(it).length() - len })
        val p = b.end + Pt(out, -tip)
        val top = Pt(0.0, -back)
        return Piece(
            name = name, cutInstruction = "Cortar 2 al doblez",
            outline = listOf(b, LineSeg(b.end, p), CubicSeg(p, lerp(p, top, 0.3) + Pt(0.0, 0.6), Pt(len * 0.35, -back), top), LineSeg(top, Pt(0.0, 0.0))),
            darts = emptyList(), grainStart = Pt(1.0, -back + 0.8), grainEnd = Pt(1.0, -0.8),
            notches = listOf(Notch(b.at(0.42))), labelAt = Pt(3.0, -back * 0.45), points = emptyMap(),
            guides = listOf(Guide(listOf(top, Pt(0.0, 0.0)), "Doblez")),
            cuts = mapOf(Fabric.MAIN to 2, Fabric.INTERFACING to 1), allowances = mapOf(3 to 0.0), onFold = true,
        )
    }

    /** Media tirilla: abajo mide el escote más el cruce; arriba, hasta el centro, recibe el cuello. */
    private fun collarStand(neckHalf: Double): Piece {
        val rise = 1.4; val h = 3.2
        val total = neckHalf + STAND
        fun bottom(x: Double) = CubicSeg(Pt(0.0, 0.0), Pt(x * 0.4, 0.0), Pt(x * 0.75, -rise * 0.4), Pt(x, -rise))
        val b = bottom(TrouserBlock.bisect(total * 0.7, total * 1.1) { bottom(it).length() - total })
        val topCf = b.end + Pt(-STAND - 0.1, -h + 0.4)
        val top = CubicSeg(topCf, Pt(b.end.x * 0.72, -h - rise * 0.4), Pt(b.end.x * 0.38, -h), Pt(0.0, -h))
        return Piece(
            name = "Tirilla", cutInstruction = "Cortar 2 al doblez",
            outline = listOf(b, CubicSeg(b.end, b.end + Pt(0.3, -h * 0.6), topCf + Pt(STAND * 0.7, -0.1), topCf), top, LineSeg(top.end, Pt(0.0, 0.0))),
            darts = emptyList(), grainStart = Pt(0.8, -h + 0.5), grainEnd = Pt(0.8, -0.5),
            notches = listOf(Notch(b.at(0.4)), Notch(topCf)), labelAt = Pt(2.5, -h * 0.4),
            points = mapOf("topLength" to Pt(top.length(), 0.0)),
            guides = listOf(Guide(listOf(top.end, Pt(0.0, 0.0)), "Doblez")), marks = listOf(Mark(b.end + Pt(-STAND, -h * 0.45), "Botón")),
            cuts = mapOf(Fabric.MAIN to 2, Fabric.INTERFACING to 1), allowances = mapOf(3 to 0.0), onFold = true,
        )
    }

    private fun facing(snp: Pt, slope: Double, cf: Pt, neckSeg: CubicSeg, yHem: Double): Piece {
        val shoulderIn = snp + Pt(cos(slope), sin(slope)) * 3.5
        val bend = Pt(6.0, cf.y + 14.0)
        val edgeTop = Pt(-STAND, cf.y); val edgeHem = Pt(-STAND, yHem); val inHem = Pt(6.0, yHem)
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

    private fun rect(w: Double, h: Double): List<Seg> {
        val a = Pt(0.0, 0.0); val b = Pt(w, 0.0); val c = Pt(w, h); val d = Pt(0.0, h)
        return listOf(LineSeg(a, b), LineSeg(b, c), LineSeg(c, d), LineSeg(d, a))
    }

    private fun small(name: String, cut: String, w: Double, h: Double, cuts: Map<Fabric, Int>, outline: List<Seg> = rect(w, h), fold: Boolean = true, all: Map<Int, Double> = emptyMap()) = Piece(
        name = name, cutInstruction = cut, outline = outline, darts = emptyList(),
        grainStart = Pt(0.8, 2.0), grainEnd = Pt(0.8, h - 2.5), notches = emptyList(), labelAt = Pt(1.4, 4.0), points = emptyMap(),
        guides = if (fold) listOf(Guide(listOf(Pt(w / 2, 0.0), Pt(w / 2, h)), "Doblez")) else emptyList(), cuts = cuts, allowances = all,
    )

    /** El cuello de rib mide 13 % menos que el escote para que no se abra. */
    private fun rib(neckHalf: Double) =
        small("Cuello de rib", "Cortar 1. Doblar a lo largo", 5.0, 2 * neckHalf * 0.87, mapOf(Fabric.RIB to 1))

    private fun cuff(len: Double) =
        small("Puño", "Cortar 2. Doblar a lo largo", 2 * CUFF, len, mapOf(Fabric.MAIN to 2, Fabric.INTERFACING to 2))

    private fun pocket(): Piece {
        val a = Pt(0.0, 0.0); val b = Pt(POCKET_W, 0.0); val c = Pt(POCKET_W, 12.0); val d = Pt(POCKET_W / 2, 14.0); val e = Pt(0.0, 12.0)
        return small(
            "Bolsillo", "Cortar 1. Margen de 3 cm arriba", POCKET_W, 12.0, mapOf(Fabric.MAIN to 1),
            listOf(LineSeg(a, b), LineSeg(b, c), LineSeg(c, d), LineSeg(d, e), LineSeg(e, a)), fold = false, all = mapOf(0 to 3.0),
        )
    }

    private companion object {
        /** Del centro a la orilla (mitad del botón y aire). */
        const val STAND = 1.75
        const val CUFF = 6.5
        const val BACK_PLEAT = 3.0
        const val POCKET_W = 12.0
    }
}
