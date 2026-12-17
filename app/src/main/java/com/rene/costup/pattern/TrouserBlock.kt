package com.rene.costup.pattern

import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min

/**
 * PANTALONES con pretina o resorte. Hombre: con pinzas (pliegues en la cintura), recto, cargo, de
 * resorte, jogger, bermuda, short y bóxer. Mujer: tiro alto, acampanado, culotte, palazzo y short.
 *
 * Trazado PROPIO de Costup. No reproduce ningún libro: usa las proporciones habituales de sastrería
 * (cuartos de cadera y de cintura, gancho delantero ≈ 1/16 de cadera, gancho trasero ≈ 1/8) y ajusta
 * los largos de costura para que las piezas casen. Hay que coser una prueba en manta antes de cortar
 * la tela buena.
 *
 * Coordenadas en cm: x = 0 es la raya (hilo), el tiro queda a la izquierda y el costado a la derecha;
 * y = 0 es el borde de ARRIBA de la pretina. El pantalón empieza en y = [BAND], porque la pretina
 * ocupa esos primeros centímetros.
 */
sealed class TrouserBlock(
    final override val id: String,
    final override val name: String,
    final override val summary: String,
    /** Profundidad de cada pliegue, del centro hacia el costado. */
    private val pleats: List<Double>,
    /** Distancia de la raya al primer pliegue. */
    private val firstPleatAt: Double,
    /** Cuánto del ancho del muslo conserva la rodilla, por dentro y por fuera. 0 = igual al bajo. */
    private val kneeIn: Double,
    private val kneeOut: Double,
    /** true = el costado se arquea en la rodilla y vuelve a cerrar en el bajo. */
    private val barrel: Boolean = false,
    /** Holgura del delantero en la cadera (por cuarto). */
    private val frontEase: Double = 2.0,
    private val cut: Cut = Cut.TAILORED,
    /** Termina arriba de la rodilla: cm de entrepierna, o 0 para 4 cm arriba de la rodilla. */
    private val shortLeg: Double? = null,
    /** Boca de la pierna como proporción de la cadera. null = se usa la medida de bajo. */
    private val hemOfHip: Double? = null,
    /** Rodilla como proporción de la cadera, para piernas que cierran ahí y luego abren. */
    private val kneeOfHip: Double? = null,
    /** Termina entre la rodilla y el tobillo: 0 = rodilla, 1 = largo completo. */
    private val crop: Double? = null,
    /** Los pliegues del delantero se cosen como pinza. */
    private val sewn: Boolean = false,
    final override val gender: Gender = Gender.MEN,
) : PatternBlock {

    final override val type = GarmentType.TROUSERS

    /** TAILORED: bragueta y pretina. ELASTIC: se jala, con resorte. */
    enum class Cut { TAILORED, ELASTIC }

    private val short get() = shortLeg != null


    data object TwoPleats : TrouserBlock(
        "pantalon_dos_pinzas", "Pantalón de dos pinzas",
        "Pierna ancha y recta, dos pinzas por lado.",
        pleats = listOf(4.0, 3.0), firstPleatAt = 0.0, kneeIn = 0.15, kneeOut = 0.15, barrel = false,
    )

    data object OnePleat : TrouserBlock(
        "pantalon_una_pinza", "Pantalón de una pinza",
        "Raya marcada y pierna que cierra un poco.",
        pleats = listOf(4.5), firstPleatAt = 0.0, kneeIn = 0.4, kneeOut = 0.4, barrel = false,
    )

    data object Barrel : TrouserBlock(
        "pantalon_barril", "Pantalón barril",
        "Pliegue profundo al costado y pierna curva.",
        pleats = listOf(8.0), firstPleatAt = 3.5, kneeIn = 0.4, kneeOut = 1.3, barrel = true,
    )

    data object Straight : TrouserBlock(
        "pantalon_recto", "Pantalón recto",
        "Frente liso, sin pinzas. Para vestir o diario.",
        pleats = emptyList(), firstPleatAt = 0.0, kneeIn = 0.25, kneeOut = 0.25, frontEase = 1.0,
    )

    data object Elastic : TrouserBlock(
        "pantalon_resorte", "Pantalón de resorte",
        "Sin cierre, con resorte y cordón. El más fácil.",
        pleats = emptyList(), firstPleatAt = 0.0, kneeIn = 0.35, kneeOut = 0.35, frontEase = 2.5, cut = Cut.ELASTIC,
    )

    data object Bermuda : TrouserBlock(
        "bermuda_pinza", "Bermuda con pinza",
        "Una pinza por lado, termina arriba de la rodilla.",
        pleats = listOf(4.0), firstPleatAt = 0.0, kneeIn = 0.45, kneeOut = 0.45, shortLeg = 0.0, hemOfHip = 0.62,
    )

    data object ShortMen : TrouserBlock(
        "short_resorte_hombre", "Short de resorte",
        "Sin cierre, con cordón. Para casa o deporte.",
        pleats = emptyList(), firstPleatAt = 0.0, kneeIn = 0.5, kneeOut = 0.5, frontEase = 2.5,
        cut = Cut.ELASTIC, shortLeg = 18.0, hemOfHip = 0.66,
    )

    data object Cargo : TrouserBlock(
        "pantalon_cargo", "Pantalón cargo",
        "Holgado, con bolsillos de tapa en las piernas.",
        pleats = emptyList(), firstPleatAt = 0.0, kneeIn = 0.35, kneeOut = 0.35, frontEase = 2.5,
    )

    data object Jogger : TrouserBlock(
        "jogger", "Jogger",
        "De resorte, cierra en el tobillo con puño de rib.",
        pleats = emptyList(), firstPleatAt = 0.0, kneeIn = 0.5, kneeOut = 0.5, frontEase = 2.5, cut = Cut.ELASTIC, hemOfHip = 0.36,
    )

    data object Boxer : TrouserBlock(
        "boxer_tela", "Bóxer de tela",
        "Corto, suelto y con resorte. Sale con poca tela.",
        pleats = emptyList(), firstPleatAt = 0.0, kneeIn = 0.5, kneeOut = 0.5, frontEase = 2.0,
        cut = Cut.ELASTIC, shortLeg = 6.0, hemOfHip = 0.64,
    )

    data object Flared : TrouserBlock(
        "pantalon_acampanado", "Pantalón acampanado",
        "Ceñido hasta la rodilla y abierto abajo.",
        pleats = listOf(2.5), firstPleatAt = 1.0, kneeIn = 0.0, kneeOut = 0.0, frontEase = 0.5,
        hemOfHip = 0.64, kneeOfHip = 0.44, sewn = true, gender = Gender.WOMEN,
    )

    data object Culotte : TrouserBlock(
        "pantalon_culotte", "Pantalón culotte",
        "Pierna amplia a media pantorrilla, con una pinza por lado.",
        pleats = listOf(4.0), firstPleatAt = 0.0, kneeIn = 0.5, kneeOut = 0.5, frontEase = 2.0,
        hemOfHip = 0.8, crop = 0.45, gender = Gender.WOMEN,
    )

    data object HighWaist : TrouserBlock(
        "pantalon_tiro_alto", "Pantalón de tiro alto",
        "Una pinza por lado, pierna recta y cintura ceñida.",
        pleats = listOf(3.5), firstPleatAt = 0.0, kneeIn = 0.3, kneeOut = 0.3, frontEase = 1.5, gender = Gender.WOMEN,
    )

    data object Palazzo : TrouserBlock(
        "palazzo_resorte", "Palazzo de resorte",
        "Pierna muy amplia, sin cierre.",
        pleats = emptyList(), firstPleatAt = 0.0, kneeIn = 0.5, kneeOut = 0.5, frontEase = 2.0,
        cut = Cut.ELASTIC, hemOfHip = 0.82, gender = Gender.WOMEN,
    )

    data object ShortWomen : TrouserBlock(
        "short_resorte_mujer", "Short de resorte",
        "Corto y suelto, sin cierre. Buen primer proyecto.",
        pleats = emptyList(), firstPleatAt = 0.0, kneeIn = 0.5, kneeOut = 0.5, frontEase = 2.0,
        cut = Cut.ELASTIC, shortLeg = 9.0, hemOfHip = 0.68, gender = Gender.WOMEN,
    )

    override val method = "Trazado propio de Costup con proporciones de sastrería. Cose primero una prueba en manta."

    override val required = listOfNotNull(
        MeasurementKey.WAIST, MeasurementKey.HIP, MeasurementKey.BODY_RISE,
        MeasurementKey.OUTSIDE_LEG, MeasurementKey.HEM.takeIf { hemOfHip == null },
    )
    override val checks = listOf(
        MeasurementKey.WAIST_TO_HIP, MeasurementKey.INSIDE_LEG, MeasurementKey.THIGH, MeasurementKey.KNEE,
    )

    override fun draft(m: Measurements): DraftResult {
        require(m)
        val warnings = mutableListOf<String>()

        val waist = m.getValue(MeasurementKey.WAIST)
        val hip = m.getValue(MeasurementKey.HIP)
        val rise = m.getValue(MeasurementKey.BODY_RISE)
        val fullLength = m.getValue(MeasurementKey.OUTSIDE_LEG)
        val elastic = cut == Cut.ELASTIC

        // ---------- Niveles ----------
        val yTop = BAND
        val yCrotch = rise + RISE_EASE
        val bodyKnee = yCrotch + (fullLength - yCrotch) / 2 - 5.0
        // La bermuda termina 4 cm arriba de la rodilla; los shorts, a los cm de entrepierna que diga el modelo.
        val length = when {
            crop != null -> bodyKnee + (fullLength - bodyKnee) * crop
            this == Jogger -> fullLength - ANKLE_RIB + 3.0        // el puño de rib completa el largo y ablusa un poco
            shortLeg == null -> fullLength
            shortLeg == 0.0 -> bodyKnee - 4.0
            else -> min(yCrotch + shortLeg, bodyKnee - 4.0)
        }
        val hem = hemOfHip?.let { hip * it } ?: m.getValue(MeasurementKey.HEM)
        // Sin la medida de altura de cadera se usa 3/4 del tiro.
        val yHip = (m[MeasurementKey.WAIST_TO_HIP] ?: (rise * 0.75)).coerceIn(yTop + 6.0, yCrotch - 4.0)
        val yKnee = if (short) yCrotch + (length - yCrotch) * 0.5 else if (kneeOfHip != null) bodyKnee - 3.0 else bodyKnee

        // ---------- Delantero ----------
        val quarterWaist = waist / 4 + WAIST_EASE / 4
        // El pliegue se recorta si con él la cadera quedaría exagerada (cintura parecida a la cadera).
        val wanted = pleats.sum()
        val room = hip / 4 + MAX_FRONT_HIP_EASE - 1.0 - quarterWaist
        val total = if (wanted == 0.0) 0.0 else min(wanted, max(room, pleats.size * 1.5))
        val scale = if (wanted == 0.0) 1.0 else total / wanted
        if (scale < 0.95) {
            warnings += "Con tu cintura y cadera, los pliegues se redujeron a %.1f cm por lado para que no sobre tela en la cadera.".format(total)
        }
        // Sin pliegues, el delantero toma hasta 2 cm de la cintura del trasero: así el costado queda menos curvo.
        val shift = if ((pleats.isEmpty() || gender == Gender.WOMEN) && !elastic)
            (hip / 4 + frontEase - 3.5 - quarterWaist - total).coerceIn(0.0, 2.0) else 0.0
        // Con resorte la cintura abierta tiene que pasar por la parte más ancha del cuerpo.
        val girth = if (elastic) max(hip, waist) else hip
        val frontHip = if (elastic) girth / 4 + frontEase else max(hip / 4 + frontEase, quarterWaist + shift + total + 1.0)
        val frontWaist = if (elastic) frontHip - 0.5 else quarterWaist + shift + total
        val frontFork = hip / 16
        val xCf = -(frontHip - frontFork) / 2          // así la raya cae al centro del muslo
        val xSide = xCf + frontHip
        val tip = Pt(xCf - frontFork, yCrotch)
        val cfWaist = Pt(if (elastic) xCf else xCf + 1.0, yTop)
        val sideWaist = Pt(cfWaist.x + frontWaist, yTop)
        val sideHip = Pt(xSide, yHip)

        val hemF = hem / 4 - 0.5
        val thighF = (frontHip + frontFork) / 2
        // Si el bajo es más ancho que el muslo, la pierna abre poco a poco.
        fun knee(half: Double, thigh: Double, k: Double) = if (half > thigh) thigh + (half - thigh) * 0.5 else half + (thigh - half) * k
        // En un short la entrepierna es casi recta: baja desde la punta del gancho sin entallar.
        val tiny = shortLeg != null && shortLeg > 0.0
        val lean = (shortLeg ?: 0.0) * 0.04
        // Rodilla fija: la trasera mide 2 cm más que la delantera.
        val fixed = kneeOfHip?.let { (max(hip * it, (m[MeasurementKey.KNEE] ?: 0.0) + 5.5) - 2.0) / 4 }
        val kneeInF = Pt(if (tiny) tip.x + 0.1 + lean / 2 else -(fixed ?: knee(hemF, thighF, kneeIn)), yKnee)
        val kneeOutF = Pt(fixed ?: knee(hemF, thighF, kneeOut), yKnee)
        val hemInF = Pt(if (tiny) tip.x + 0.2 + lean else -hemF, length)
        val hemOutF = Pt(hemF, length)
        val cfFork = Pt(xCf, yCrotch - frontFork * 1.15)

        val frontSide = listOf(
            hipCurve(sideWaist, sideHip),
            legCurve(sideHip, Pt(0.0, 1.0), kneeOutF, kneeDir(kneeOutF, hemOutF)),
            lowerLeg(kneeOutF, hemOutF),
        )
        val frontInseam = listOf(
            LineSeg(hemInF, kneeInF),
            inseamCurve(kneeInF, hemInF, tip),
        )
        val frontOutline = buildList<Seg> {
            add(LineSeg(cfWaist, sideWaist))                                          // 0 cintura
            addAll(frontSide)                                                         // 1–3 costado
            add(LineSeg(hemOutF, hemInF))                                             // 4 bajo
            addAll(frontInseam)                                                       // 5–6 entrepierna
            add(CubicSeg(tip, tip + Pt(frontFork * 0.62, 0.0), cfFork + Pt(0.0, frontFork * 0.62), cfFork)) // 7 tiro
            add(LineSeg(cfFork, cfWaist))                                             // 8 centro delantero
        }

        // Pliegues: se dobla hacia el costado. El primero arranca en la raya.
        val pleatMarks = mutableListOf<Pleat>()
        var x = firstPleatAt
        for (p in pleats) {
            val w = p * scale
            pleatMarks += Pleat(Pt(x, yTop), Pt(x + w, yTop), 8.0)
            x += w + 3.0
        }
        val sideRoom = pleatMarks.lastOrNull()?.let { sideWaist.x - it.to.x }
        if (sideRoom != null && sideRoom < 2.0) warnings += "Los pliegues quedan muy cerca del costado. Pon el bolsillo más abajo o usa el modelo de una pinza."

        val pocketTop = pointAlong(frontSide, 2.5)
        val pocketEnd = pointAlong(frontSide, 2.5 + POCKET_OPENING)
        val flyEnd = Pt(xCf, cfFork.y)

        val front = Piece(
            name = "Delantero",
            cutInstruction = "Cortar 2 en espejo",
            outline = frontOutline,
            darts = if (sewn) pleatMarks.map { Dart(it.from, lerp(it.from, it.to, 0.5) + Pt(0.0, 9.0), it.to) } else emptyList(),
            grainStart = Pt(-4.0, yCrotch + if (short) 2.0 else 12.0),
            grainEnd = Pt(-4.0, if (short) length - 1.5 else yKnee + 12.0),
            notches = listOfNotNull(
                Notch(pocketTop), Notch(pocketEnd), Notch(kneeOutF), Notch(kneeInF), if (elastic) null else Notch(flyEnd),
            ),
            labelAt = Pt(1.5, yCrotch + if (short) -3.0 else 4.0),
            points = mapOf(
                "cfWaist" to cfWaist, "sideWaist" to sideWaist, "sideHip" to sideHip, "tip" to tip,
                "cfHip" to Pt(xCf, yHip), "kneeIn" to kneeInF, "kneeOut" to kneeOutF, "hemIn" to hemInF, "hemOut" to hemOutF,
            ),
            pleats = if (sewn) emptyList() else pleatMarks,
            guides = (if (elastic) emptyList() else listOf(Guide(listOf(Pt(0.0, yTop + 9.0), Pt(0.0, length)), "Raya"))) + cargoGuide(frontSide, yCrotch),
            allowances = mapOf(4 to hemAllowance),
        )

        // ---------- Trasero ----------
        val xSeat = xCf + hip / 40
        val backFork = hip / 8
        val seatTop = Pt(xSeat, (yCrotch + yHip) / 2)
        val cbWaist = Pt(xSeat + 3.5, yTop - 2.5)
        val cbDir = (cbWaist - seatTop).norm()
        val cbHip = seatTop + (cbWaist - seatTop) * ((seatTop.y - yHip) / (seatTop.y - cbWaist.y))
        val backHip = girth / 4 + if (elastic) 2.0 else 1.5
        val sideHipB = Pt(cbHip.x + backHip, yHip)

        val hemB = hem / 4 + 0.5
        val kneeInB = Pt(if (tiny) xSeat - backFork + 0.4 + lean else kneeInF.x - 1.0, yKnee)
        val kneeOutB = Pt(kneeOutF.x + 1.0, yKnee)
        val hemInB = Pt(if (tiny) xSeat - backFork + 0.8 + 2 * lean else -hemB, length)
        val hemOutB = Pt(hemB, length)

        // Pinzas traseras: absorben lo que sobra entre cadera y cintura.
        val backFinished = if (elastic) cbWaist.dist(Pt(sideHipB.x - 0.5, yTop)) else quarterWaist - shift
        val spare = cbWaist.dist(Pt(sideHipB.x - 1.0, yTop)) - backFinished
        val dartTotal = if (elastic || spare < 1.0) 0.0 else min(spare, 4.5)
        val backWaist = backFinished + dartTotal

        // La costura del costado trasero debe medir lo mismo que la delantera: se corrige la altura de la cintura.
        val frontSideLen = frontSide.sumOf { it.length() }
        fun backSide(yw: Double): List<Seg> {
            val dy = yw - cbWaist.y
            val sw = Pt(cbWaist.x + kotlin.math.sqrt(max(backWaist * backWaist - dy * dy, 1.0)), yw)
            return listOf(
                hipCurve(sw, sideHipB),
                legCurve(sideHipB, Pt(0.0, 1.0), kneeOutB, kneeDir(kneeOutB, hemOutB)),
                lowerLeg(kneeOutB, hemOutB),
            )
        }
        val yw = bisect(yTop - 4.0, yTop + 4.0) { frontSideLen - backSide(it).sumOf { s -> s.length() } }
        val backSideSegs = backSide(yw)
        val sideWaistB = backSideSegs.first().start

        // Igual con la entrepierna: el trasero mide 0.5 cm menos y se estira al coser.
        val frontInseamLen = frontInseam.sumOf { it.length() }
        fun backInseam(yt: Double): List<Seg> =
            listOf(LineSeg(hemInB, kneeInB), inseamCurve(kneeInB, hemInB, Pt(xSeat - backFork, yt)))
        val yt = bisect(yCrotch - 1.0, yCrotch + 4.0) { (frontInseamLen - 0.5) - backInseam(it).sumOf { s -> s.length() } }
        val backInseamSegs = backInseam(yt)
        val tipB = Pt(xSeat - backFork, yt)

        val backOutline = buildList<Seg> {
            add(LineSeg(cbWaist, sideWaistB))
            addAll(backSideSegs)
            add(LineSeg(hemOutB, hemInB))
            addAll(backInseamSegs)
            add(CubicSeg(tipB, tipB + Pt(backFork * 0.6, 0.6), seatTop - cbDir * ((yt - seatTop.y) * 0.75), seatTop))
            add(LineSeg(seatTop, cbWaist))
        }

        val wDir = (sideWaistB - cbWaist).norm()
        var down = Pt(-wDir.y, wDir.x)
        if (down.y < 0) down = down * -1.0
        fun dart(t: Double, w: Double, len: Double): Dart {
            val c = lerp(cbWaist, sideWaistB, t)
            return Dart(c - wDir * (w / 2), c + down * len, c + wDir * (w / 2))
        }
        val darts = when {
            dartTotal == 0.0 -> emptyList()
            dartTotal <= 2.5 -> listOf(dart(0.5, dartTotal, 10.0))
            else -> listOf(dart(0.36, dartTotal * 0.55, 11.0), dart(0.7, dartTotal * 0.45, 9.0))
        }

        val back = Piece(
            name = "Trasero",
            cutInstruction = "Cortar 2 en espejo",
            outline = backOutline,
            darts = darts,
            grainStart = Pt(-4.0, yCrotch + if (short) 2.0 else 12.0),
            grainEnd = Pt(-4.0, if (short) length - 1.5 else yKnee + 12.0),
            notches = listOf(
                Notch(pointAlong(backSideSegs, 2.5)), Notch(pointAlong(backSideSegs, 2.5 + POCKET_OPENING)),
                Notch(kneeOutB, 2), Notch(kneeInB, 2),
            ),
            labelAt = Pt(1.5, yCrotch + if (short) -3.0 else 4.0),
            points = mapOf(
                "cbWaist" to cbWaist, "sideWaist" to sideWaistB, "cbHip" to cbHip, "sideHip" to sideHipB,
                "tip" to tipB, "kneeIn" to kneeInB, "kneeOut" to kneeOutB, "hemIn" to hemInB, "hemOut" to hemOutB,
            ),
            guides = (if (elastic) emptyList() else listOf(Guide(listOf(Pt(0.0, yCrotch + 4.0), Pt(0.0, length)), "Raya"))) + cargoGuide(backSideSegs, yCrotch),
            allowances = mapOf(4 to hemAllowance),
        )

        val flyLen = cfFork.y - yTop
        val band = waistband(frontWaist - total, backFinished, elastic)
        val pieces = mutableListOf(front, back, band)
        if (!elastic) { pieces += flyFacing(flyLen); pieces += flyShield(flyLen) }
        if (this != Boxer) pieces += pocketBag()
        if (this == Cargo) {
            pieces += Parts.pocket(2, CARGO_W, 21.0, "Bolsillo cargo")
            pieces += Parts.flap(2, CARGO_W + 0.6, 7.0)
            warnings += "Pega cada bolsillo cargo cuando ya esté cosido el costado: va centrado sobre esa costura, desde la línea marcada."
        }
        if (this == Jogger) pieces += Parts.strip("Puño de rib", "Cortar 2 en rib. Doblar a lo largo", 2 * ANKLE_RIB, hem * 0.7, mapOf(Fabric.RIB to 2), fold = true)
        if (elastic) warnings += "Corta el resorte de %.0f cm (tu cintura menos 10 %%) y pruébatelo antes de cerrarlo.".format(waist * 0.9)
        return DraftResult(pieces, warnings + checks(m, front, back, length))
    }

    private val hemAllowance get() = when (this) { Jogger -> 1.0; Boxer -> 2.5; else -> HEM_ALLOWANCE }

    /** Dónde va la orilla de arriba del bolsillo cargo. */
    private fun cargoGuide(side: List<Seg>, yCrotch: Double): List<Guide> {
        if (this != Cargo) return emptyList()
        val p = pointAlong(side, yCrotch + 13.0 - BAND)
        return listOf(Guide(listOf(Pt(p.x - CARGO_W / 2, p.y), p), "Bolsillo cargo"))
    }

    // ---------- Curvas ----------

    /** Costado de la cintura a la cadera: llega vertical a la cadera. */
    private fun hipCurve(a: Pt, b: Pt): Seg {
        val h = b.y - a.y
        return CubicSeg(a, lerp(a, Pt(b.x, a.y + h * 0.55), 0.6), b - Pt(0.0, h * 0.35), b)
    }

    private fun kneeDir(knee: Pt, hem: Pt): Pt = if (barrel && knee.x > 0) Pt(-0.12, 1.0).norm() else (hem - knee).norm()

    private fun legCurve(a: Pt, ta: Pt, b: Pt, tb: Pt): Seg {
        val h = (b.y - a.y) / 3
        return CubicSeg(a, a + ta * h, b - tb * h, b)
    }

    private fun lowerLeg(knee: Pt, hem: Pt): Seg {
        if (!barrel) return LineSeg(knee, hem)
        val h = (hem.y - knee.y) / 3
        val end = (hem - knee).norm()
        return CubicSeg(knee, knee + kneeDir(knee, hem) * h, hem - Pt(end.x * 1.3, end.y).norm() * h, hem)
    }

    /** Entrepierna, de la rodilla a la punta del gancho, metida hacia la pierna. */
    private fun inseamCurve(knee: Pt, hem: Pt, tip: Pt): Seg {
        val h = knee.y - tip.y
        val up = (knee - hem).norm()
        return CubicSeg(knee, knee + up * (h * 0.4), Pt(lerp(tip, knee, 0.5).x, tip.y + h * 0.28), tip)
    }

    // ---------- Piezas chicas ----------

    /** Media pretina: [front] + [back] es media cintura terminada. Con resorte no lleva cruce. */
    private fun waistband(front: Double, back: Double, elastic: Boolean): Piece {
        val half = front + back
        val lap = if (elastic) 0.0 else UNDERLAP
        val len = half + lap
        val w = 2 * BAND
        return Piece(
            name = "Pretina",
            cutInstruction = if (elastic) "Cortar 2. Se unen adelante y atrás" else "Cortar 2. Se une atrás",
            outline = Parts.rect(w, len),
            darts = emptyList(),
            grainStart = Pt(w * 0.25, 12.0), grainEnd = Pt(w * 0.25, len - 12.0),
            notches = listOfNotNull(if (elastic) null else Notch(Pt(0.0, lap)), Notch(Pt(0.0, lap + front))),
            labelAt = Pt(w * 0.32, len * 0.45),
            points = mapOf("cf" to Pt(0.0, lap), "cb" to Pt(0.0, len)),
            guides = listOfNotNull(
                Guide(listOf(Pt(w / 2, 0.0), Pt(w / 2, len)), "Doblez"),
                if (elastic) null else Guide(listOf(Pt(0.0, lap), Pt(w, lap)), "Centro"),
            ),
            marks = if (elastic && this != Boxer) listOf(Mark(Pt(w * 0.75, 2.5), "Ojal del cordón")) else emptyList(),
            cuts = if (elastic) mapOf(Fabric.MAIN to 2) else mapOf(Fabric.MAIN to 2, Fabric.INTERFACING to 2),
            allowances = if (elastic) emptyMap() else mapOf(2 to 3.0), // margen extra atrás para poder ajustar la cintura
        )
    }

    private fun flyFacing(len: Double): Piece {
        val w = 4.5
        val a = Pt(0.0, 0.0); val b = Pt(w, 0.0); val c = Pt(w, len - 5.0); val d = Pt(0.0, len + 1.0)
        return Piece(
            name = "Vista de bragueta",
            cutInstruction = "Cortar 1",
            outline = listOf(LineSeg(a, b), LineSeg(b, c), CubicSeg(c, c + Pt(0.0, 3.5), d + Pt(2.5, 0.0), d), LineSeg(d, a)),
            darts = emptyList(),
            grainStart = Pt(0.9, 2.0), grainEnd = Pt(0.9, len - 4.0),
            notches = emptyList(), labelAt = Pt(1.3, 4.0), points = emptyMap(),
            cuts = mapOf(Fabric.MAIN to 1, Fabric.INTERFACING to 1),
        )
    }

    private fun flyShield(len: Double): Piece {
        val w = 10.0
        return Piece(
            name = "Aletilla",
            cutInstruction = "Cortar 1. Doblar a lo largo",
            outline = Parts.rect(w, len + 1.0),
            darts = emptyList(),
            grainStart = Pt(1.2, 2.0), grainEnd = Pt(1.2, len - 2.0),
            notches = emptyList(), labelAt = Pt(1.8, 5.0), points = emptyMap(),
            guides = listOf(Guide(listOf(Pt(w / 2, 0.0), Pt(w / 2, len + 1.0)), "Doblez")),
            cuts = mapOf(Fabric.MAIN to 1),
        )
    }

    private fun pocketBag(): Piece {
        val w = 16.0; val h = 30.0
        val a = Pt(0.0, 0.0); val b = Pt(w, 0.0); val c = Pt(w, 2.5 + POCKET_OPENING + 1.0)
        val d = Pt(w - 5.0, h); val e = Pt(4.0, h); val f = Pt(0.0, h - 4.0)
        return Piece(
            name = "Bolsa de bolsillo",
            cutInstruction = "Cortar 4 en forro",
            outline = listOf(
                LineSeg(a, b), LineSeg(b, c), CubicSeg(c, c + Pt(0.0, 6.0), d + Pt(3.5, 0.0), d),
                LineSeg(d, e), CubicSeg(e, e - Pt(2.2, 0.0), f + Pt(0.0, 2.2), f), LineSeg(f, a),
            ),
            darts = emptyList(),
            grainStart = Pt(2.0, 6.0), grainEnd = Pt(2.0, h - 6.0),
            notches = listOf(Notch(Pt(w, 2.5)), Notch(Pt(w, 2.5 + POCKET_OPENING))),
            labelAt = Pt(3.5, 10.0), points = emptyMap(),
            cuts = mapOf(Fabric.LINING to 4),
        )
    }

    // ---------- Avisos ----------

    private fun checks(m: Measurements, front: Piece, back: Piece, hemY: Double): List<String> {
        val out = mutableListOf<String>()
        val rise = m.getValue(MeasurementKey.BODY_RISE)
        val length = m.getValue(MeasurementKey.OUTSIDE_LEG)
        m[MeasurementKey.INSIDE_LEG]?.let {
            val d = length - rise - it
            if (abs(d) > 3.0) out += "Largo exterior menos tiro da %.1f cm, pero tu entrepierna es %.1f cm. Vuelve a tomar esas tres medidas.".format(length - rise, it)
        }
        val f = Polyline.closed(front.outline)
        val b = Polyline.closed(back.outline)
        fun around(y: Double) = widthAtY(f, y) + widthAtY(b, y)
        m[MeasurementKey.THIGH]?.let {
            val c = around(min(rise + RISE_EASE + 4.0, hemY - 1.0))
            if (c < it + 5.0) out += "En el muslo el molde mide %.1f cm y tu muslo %.1f cm. Va a quedar justo.".format(c, it)
        }
        if (!short) m[MeasurementKey.KNEE]?.let {
            val c = around(front.points.getValue("kneeIn").y)
            if (c < it + 5.0) out += "En la rodilla el molde mide %.1f cm y tu rodilla %.1f cm. Usa un bajo más ancho.".format(c, it)
        }
        if (gender == Gender.MEN && pleats.isNotEmpty() && hemOfHip == null && m.getValue(MeasurementKey.HEM) < 40.0) out += "El bajo es angosto para este estilo. Las piernas anchas suelen llevar de 48 a 56 cm de contorno."
        if (cut != Cut.ELASTIC && m.getValue(MeasurementKey.WAIST) > m.getValue(MeasurementKey.HIP)) out += "Tu cintura es mayor que tu cadera. Prueba primero en manta: puede hacer falta abrir el centro delantero."
        return out
    }

    companion object {
        /** Alto de la pretina terminada. */
        const val BAND = 4.0
        const val WAIST_EASE = 2.0
        const val RISE_EASE = 1.5
        const val MAX_FRONT_HIP_EASE = 6.0
        const val UNDERLAP = 4.0
        const val POCKET_OPENING = 16.0
        const val HEM_ALLOWANCE = 4.0
        private const val CARGO_W = 18.0
        private const val ANKLE_RIB = 7.0

        /** Ancho de un contorno a la altura [y]. */
        fun widthAtY(poly: List<Pt>, y: Double): Double = AldrichTrouserBlock.widthAtY(poly, y)

        /** Punto a [d] cm del inicio, caminando sobre los segmentos. */
        fun pointAlong(segs: List<Seg>, d: Double): Pt {
            var left = d
            for (s in segs) {
                val pts = s.flatten(48)
                for (i in 1 until pts.size) {
                    val l = pts[i - 1].dist(pts[i])
                    if (left <= l) return lerp(pts[i - 1], pts[i], left / l)
                    left -= l
                }
            }
            return segs.last().end
        }

        /** Busca el cero de [f] entre [a] y [b]; si no lo hay, devuelve el extremo más cercano a cero. */
        fun bisect(a: Double, b: Double, f: (Double) -> Double): Double {
            var lo = a; var hi = b
            val fl = f(lo); val fh = f(hi)
            if (fl * fh > 0) return if (abs(fl) < abs(fh)) lo else hi
            repeat(50) {
                val mid = (lo + hi) / 2
                if (f(mid) * fl > 0) lo = mid else hi = mid
            }
            return (lo + hi) / 2
        }
    }
}
