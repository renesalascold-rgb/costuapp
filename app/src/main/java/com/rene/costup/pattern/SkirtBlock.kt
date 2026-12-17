package com.rene.costup.pattern

import kotlin.math.PI
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sqrt

/**
 * FALDAS: línea A, recta con abertura, cruzada, media campana, campana completa, tableada, sirena de
 * seis gajos, satinada al sesgo y de olanes con resorte.
 *
 * Trazado PROPIO de Costup con proporciones habituales (cuartos de cadera y de cintura, diferencia
 * repartida entre costado y pinzas; las campanas salen del radio de la cintura). No reproduce ningún
 * libro. Hay que probarlo en manta.
 *
 * Coordenadas en cm: x = 0 es el centro, costado a la derecha; y = 0 es el borde de arriba de la pretina.
 */
sealed class SkirtBlock(
    final override val id: String,
    final override val name: String,
    final override val summary: String,
) : PatternBlock {

    data object ALine : SkirtBlock("falda_linea_a", "Falda línea A", "Ajusta en la cintura y abre hacia abajo. Fácil de coser.")
    data object Pencil : SkirtBlock("falda_recta", "Falda recta", "Ceñida, con pinzas, cierre y abertura atrás.")
    data object Wrap : SkirtBlock("falda_cruzada", "Falda cruzada", "Se enreda y se amarra a un lado. Sin cierre.")
    data object Circle : SkirtBlock("falda_media_campana", "Falda media campana", "Buen vuelo y solo dos costuras.")
    data object FullCircle : SkirtBlock("falda_campana", "Falda campana completa", "El vuelo más amplio: un círculo entero.")
    data object Pleated : SkirtBlock("falda_tableada", "Falda tableada", "Tablas parejas, cosidas hasta la cadera.")
    data object Gored : SkirtBlock("falda_sirena", "Falda sirena", "Seis gajos iguales que abren desde la rodilla.")
    data object Bias : SkirtBlock("falda_satinada", "Falda satinada", "Al sesgo y con resorte. Dos piezas iguales.")
    data object Tiered : SkirtBlock("falda_olanes", "Falda de olanes", "Tres niveles fruncidos y resorte. Sin cierre.")

    final override val type = GarmentType.SKIRTS
    final override val gender = Gender.WOMEN
    override val method = Bodice.METHOD
    override val required = listOf(MeasurementKey.WAIST, MeasurementKey.HIP, MeasurementKey.SKIRT_LENGTH)
    override val checks = listOf(MeasurementKey.WAIST_TO_HIP)

    override fun draft(m: Measurements): DraftResult {
        require(m)
        val waist = m.getValue(MeasurementKey.WAIST)
        val hip = m.getValue(MeasurementKey.HIP)
        val length = m.getValue(MeasurementKey.SKIRT_LENGTH)
        val toHip = m[MeasurementKey.WAIST_TO_HIP] ?: (hip * 0.2)
        return when (this) {
            Circle -> circle(waist, hip, length, full = false)
            FullCircle -> circle(waist, hip, length, full = true)
            Tiered -> tiered(waist, hip, length)
            Wrap -> wrap(waist, hip, length, toHip)
            Pleated -> pleated(waist, hip, length, toHip)
            Gored -> gored(waist, hip, length, toHip)
            Bias -> bias(waist, hip, length, toHip)
            ALine, Pencil -> fitted(waist, hip, length, toHip)
        }
    }

    // ---------- Recta y línea A ----------

    private fun fitted(waist: Double, hip: Double, length: Double, toHip: Double): DraftResult {
        val warnings = mutableListOf<String>()
        val aLine = this == ALine
        val yHip = toHip.coerceIn(BAND + 8.0, max(length - 8.0, BAND + 9.0))
        val hipW = (hip + HIP_EASE) / 4
        val waistW = (waist + WAIST_EASE) / 4
        // Delantero y trasero sobran lo mismo, así los dos costados quedan iguales.
        val (side, darts) = split(hipW - waistW)
        if (side > 4.5) warnings += "Hay mucha diferencia entre cintura y cadera. El costado queda muy curvo; pruébalo en manta."
        if (hipW < waistW) warnings += "Tu cintura es mayor que tu cadera, así que la falda no lleva pinzas."
        fun piece(back: Boolean) = panel(
            Panel(
                if (back) "Trasero" else "Delantero", waist = waistW + if (back) -0.5 else 0.5, darts = darts, hipW = hipW + if (back) -0.5 else 0.5,
                y0 = BAND, yHip = yHip, length = length, flare = if (aLine) (length - yHip) * 0.16 else 0.0, back = back, fold = !back,
                zip = back, slit = if (back && !aLine) min(length * 0.28, 20.0) else null, lined = !aLine,
            ),
        )
        if (!aLine && length > 75) warnings += "En una falda recta larga, sube la abertura hasta poder dar un paso cómodo."
        return DraftResult(listOf(piece(false), piece(true), band(waist + WAIST_EASE)), warnings)
    }

    /** Media pretina al doblez (centro delantero); trae cruce en la punta, que se recorta de un lado. */
    private fun band(total: Double): Piece {
        val len = total / 2 + LAP
        val w = 2 * BAND
        return Piece(
            name = "Pretina", cutInstruction = "Cortar 1 al doblez. Quita el cruce de una punta",
            outline = Parts.rect(w, len), darts = emptyList(),
            grainStart = Pt(w * 0.25, 4.0), grainEnd = Pt(w * 0.25, len - 6.0),
            notches = listOf(Notch(Pt(0.0, total / 4 + 0.5)), Notch(Pt(0.0, total / 2))), labelAt = Pt(w * 0.32, len * 0.4),
            points = mapOf("cb" to Pt(0.0, total / 2)),
            guides = listOf(Guide(listOf(Pt(w / 2, 0.0), Pt(w / 2, len)), "Doblez"), Guide(listOf(Pt(0.0, total / 2), Pt(w, total / 2)), "Cruce")),
            cuts = mapOf(Fabric.MAIN to 1, Fabric.INTERFACING to 1), allowances = mapOf(0 to 0.0), onFold = true,
        )
    }

    // ---------- Cruzada ----------

    private fun wrap(waist: Double, hip: Double, length: Double, toHip: Double): DraftResult {
        val yHip = toHip.coerceIn(BAND + 8.0, max(length - 8.0, BAND + 9.0))
        val hipW = (hip + HIP_EASE) / 4
        val waistW = (waist + WAIST_EASE) / 4
        val (_, darts) = split(hipW - waistW)
        val cross = (waistW + 0.5) * 0.75
        fun piece(back: Boolean) = panel(
            Panel(
                if (back) "Trasero" else "Delantero", waist = waistW + if (back) -0.5 else 0.5, darts = darts, hipW = hipW + if (back) -0.5 else 0.5,
                y0 = BAND, yHip = yHip, length = length, flare = (length - yHip) * 0.16, back = back, fold = back, cross = if (back) 0.0 else cross,
            ),
        )
        val total = 4 * waistW + 2 * cross
        val bandPiece = Parts.strip(
            "Pretina", "Cortar 2. Se unen atrás", 2 * BAND, total / 2, mapOf(Fabric.MAIN to 2, Fabric.INTERFACING to 2), fold = true,
            notches = listOf(Notch(Pt(0.0, waistW - 0.5))),
        ).copy(points = mapOf("cf" to Pt(0.0, total / 2)))
        return DraftResult(
            listOf(
                piece(false), piece(true), bandPiece,
                Parts.strip("Cinta corta", "Cortar 1. Doblar a lo largo", 6.0, 65.0, mapOf(Fabric.MAIN to 1), fold = true),
                Parts.strip("Cinta larga", "Cortar 1. Doblar a lo largo", 6.0, waist / 2 + 70.0, mapOf(Fabric.MAIN to 1), fold = true),
            ),
            listOf("Deja un ojal de 4 cm en la pretina, en el costado derecho. Por ahí sale la cinta larga para rodear la cintura."),
        )
    }

    // ---------- Campanas ----------

    private fun circle(waist: Double, hip: Double, length: Double, full: Boolean): DraftResult {
        val warnings = mutableListOf<String>()
        val total = waist + WAIST_EASE
        val turn = if (full) 2 * PI else PI               // media campana = medio círculo
        val r = total / turn
        val a = turn / 4                                  // cada pieza al doblez es la mitad de su lado
        val u = Pt(kotlin.math.sin(a), kotlin.math.cos(a))
        val piece = Parts.sector(
            "Delantero y trasero", "Cortar 2 al doblez", r, length - BAND, a, true, mapOf(Fabric.MAIN to 2), 0.0, notches = listOf(Notch(u * (r + ZIP))),
        )
        warnings += "El cierre va en el costado izquierdo, hasta el piquete. Cuelga la falda un día antes de hacer el dobladillo: el sesgo cede."
        if (!full && PI * (r + hip * 0.2) < hip + 4) warnings += "La falda queda justa en la cadera. Usa la falda línea A."
        if (full && r + length - BAND > 71.0) warnings += "Con este largo no cabe al doblez en tela de 150 cm. Corta cuatro cuartos con margen en el centro y únelos."
        return DraftResult(listOf(piece, band(total)), warnings)
    }

    // ---------- Tableada ----------

    /**
     * Cada lado es un rectángulo con tablas. En la cadera todas miden lo mismo; hacia la cintura el
     * doblez se hace más hondo y así la falda entalla sin pinzas.
     */
    private fun pleated(waist: Double, hip: Double, length: Double, toHip: Double): DraftResult {
        val yHip = toHip.coerceIn(BAND + 8.0, max(length - 8.0, BAND + 9.0))
        val hipW = max(hip + HIP_EASE, waist + WAIST_EASE + 2.0) / 4
        val waistW = (waist + WAIST_EASE) / 4
        val n = if (hipW > 27.0) 4 else 3                 // tablas por cuarto
        val deep = if (4 * (hipW + n * PLEAT) > 290.0) PLEAT * 0.75 else PLEAT
        val extra = (hipW - waistW) / n                   // lo que cada tabla esconde de más en la cintura
        val w = hipW + n * deep
        val step = w / n
        val pleats = mutableListOf<Pleat>(); val guides = mutableListOf<Guide>()
        for (i in 0 until n) {
            val x0 = i * step + (step - deep) / 2; val x1 = x0 + deep
            val t0 = x0 - extra / 2; val t1 = x1 + extra / 2
            pleats += Pleat(Pt(t0, BAND), Pt(t1, BAND), 6.0)
            guides += Guide(listOf(Pt(t0, BAND), Pt(x0, yHip), Pt(x0, length)), "Doblez de tabla")
            guides += Guide(listOf(Pt(t1, BAND), Pt(x1, yHip), Pt(x1, length)))
        }
        val a = Pt(0.0, BAND); val b = Pt(w, BAND); val c = Pt(w, length); val d = Pt(0.0, length)
        val piece = Piece(
            name = "Delantero y trasero", cutInstruction = "Cortar 2 al doblez",
            outline = listOf(LineSeg(a, b), LineSeg(b, c), LineSeg(c, d), LineSeg(d, a)), darts = emptyList(),
            grainStart = Pt(1.2, yHip + 2.0), grainEnd = Pt(1.2, length - 4.0), notches = listOf(Notch(Pt(w, BAND + ZIP))),
            labelAt = Pt(step * 0.9 + 1.0, yHip + 6.0), points = mapOf("hip" to Pt(hipW, yHip), "waist" to b),
            pleats = pleats, guides = guides + Guide(listOf(a, d), "Doblez"),
            cuts = mapOf(Fabric.MAIN to 2), allowances = mapOf(2 to HEM, 3 to 0.0), onFold = true,
        )
        return DraftResult(
            listOf(piece, band(waist + WAIST_EASE)),
            listOf(
                "Lleva doblez contra doblez en cada par de líneas y cose las tablas de la cintura a unos 12 cm.",
                "Haz el dobladillo antes de planchar las tablas. El cierre va en el costado izquierdo.",
            ),
        )
    }

    // ---------- Sirena de seis gajos ----------

    private fun gored(waist: Double, hip: Double, length: Double, toHip: Double): DraftResult {
        val warnings = mutableListOf<String>()
        val yHip = toHip.coerceIn(BAND + 8.0, max(length * 0.45, BAND + 9.0))
        val w = (waist + WAIST_EASE) / 12
        val h = (hip + HIP_EASE) / 12
        val yKnee = yHip + (length - yHip) * 0.5
        val k = h * 0.94
        val hemW = k + max((length - yKnee) * 0.34, 5.0)
        if (length < 55.0) warnings += "La sirena luce más larga. Prueba un largo de falda de 70 cm o más."
        val top = Pt(w, BAND - 0.4); val hipP = Pt(h, yHip); val knee = Pt(k, yKnee)
        // El costado del gajo es más largo que su centro: se sube el bajo para que caiga parejo.
        val lift = (hemW - k) * 0.28
        val hem = Pt(hemW, length - lift)
        val dh = yHip - BAND; val dk = yKnee - yHip; val dl = hem.y - yKnee
        val right = listOf<Seg>(
            CubicSeg(top, top + Pt((h - w) * 0.45, dh * 0.35), hipP - Pt(0.0, dh * 0.35), hipP),
            CubicSeg(hipP, hipP + Pt(0.0, dk * 0.35), knee - Pt(0.0, dk * 0.35), knee),
            CubicSeg(knee, knee + Pt(0.0, dl * 0.4), hem - Pt((hemW - k) * 0.42, dl * 0.42), hem),
        )
        fun mirror(p: Pt) = Pt(-p.x, p.y)
        fun mirror(s: Seg): Seg = (s as CubicSeg).let { CubicSeg(mirror(it.end), mirror(it.c2), mirror(it.c1), mirror(it.start)) }
        val left = right.reversed().map { mirror(it) }
        val piece = Piece(
            name = "Gajo", cutInstruction = "Cortar 6",
            outline = listOf<Seg>(CubicSeg(mirror(top), Pt(-w * 0.3, BAND + 0.1), Pt(w * 0.3, BAND + 0.1), top)) + right +
                CubicSeg(hem, Pt(hemW * 0.4, length + lift * 0.28), Pt(-hemW * 0.4, length + lift * 0.28), mirror(hem)) + left,
            darts = emptyList(), grainStart = Pt(0.0, yHip + 8.0), grainEnd = Pt(0.0, length - 8.0),
            notches = listOf(Notch(hipP), Notch(knee)), labelAt = Pt(1.2, yHip + 4.0),
            points = mapOf("waist" to top, "hip" to hipP, "knee" to knee, "hem" to hem),
            cuts = mapOf(Fabric.MAIN to 6), allowances = mapOf(4 to 2.0),
        )
        warnings += "Van tres gajos al frente y tres atrás. El cierre va en el costado izquierdo."
        return DraftResult(listOf(piece, band(waist + WAIST_EASE)), warnings)
    }

    // ---------- Satinada al sesgo ----------

    private fun bias(waist: Double, hip: Double, length: Double, toHip: Double): DraftResult {
        val yHip = toHip.coerceIn(8.0, max(length - 8.0, 9.0))
        val hipW = max(hip + HIP_EASE, waist + 6.0) / 4
        val topW = hipW - 1.2                              // el sesgo cede lo justo para que pase la cadera
        val hemW = hipW + (length - yHip) * 0.07
        val lift = (hemW - hipW) * 0.12
        val top = Pt(topW, 0.0); val h = Pt(hipW, yHip); val hem = Pt(hemW, length - lift)
        val dir = (hem - h).norm()
        val piece = Piece(
            name = "Delantero y trasero", cutInstruction = "Cortar 2 completos al sesgo, sin doblar la tela",
            outline = listOf(
                LineSeg(Pt(0.0, 0.0), top), CubicSeg(top, top + Pt(0.4, yHip * 0.35), h - dir * (yHip * 0.35), h), LineSeg(h, hem),
                CubicSeg(hem, hem + Pt(-hemW * 0.35, lift * 0.6), Pt(hemW * 0.4, length), Pt(0.0, length)), LineSeg(Pt(0.0, length), Pt(0.0, 0.0)),
            ),
            darts = emptyList(), grainStart = Pt(5.0, yHip + 8.0), grainEnd = Pt(15.0, yHip + 18.0),
            notches = listOf(Notch(h)), labelAt = Pt(5.0, yHip + 2.0), points = mapOf("waist" to top, "hip" to h, "hem" to hem),
            guides = listOf(Guide(listOf(Pt(0.0, 0.0), Pt(0.0, length)), "Centro: aquí se voltea el molde")),
            cuts = mapOf(Fabric.MAIN to 2), allowances = mapOf(0 to 4.0, 3 to 1.5, 4 to 0.0), onFold = true, bias = true,
        )
        return DraftResult(
            listOf(piece),
            listOf(
                "Corta un resorte de 3 cm de ancho y %.0f cm de largo. El túnel de arriba ya trae su margen.".format(waist * 0.92),
                "Calca el molde, voltéalo sobre el centro y calca la otra mitad. Cuelga la falda un día antes de hacer el dobladillo.",
            ),
        )
    }

    // ---------- Olanes ----------

    private fun tiered(waist: Double, hip: Double, length: Double): DraftResult {
        val first = max(hip, waist) + 10.0
        // Arriba menos alto, abajo más alto: se ve equilibrado.
        val heights = listOf(0.27, 0.33, 0.40).map { it * length }
        val pieces = heights.mapIndexed { i, h ->
            val w = first * listOf(1.0, 1.45, 2.1)[i] / 4
            Parts.strip(
                listOf("Olán de arriba", "Olán de en medio", "Olán de abajo")[i], "Cortar 2 al doblez", w, h, mapOf(Fabric.MAIN to 2),
                notches = listOf(Notch(Pt(w / 2, 0.0)), Notch(Pt(w / 2, h))), onFold = true,
                allowances = when (i) { 0 -> mapOf(0 to 4.5, 3 to 0.0); 2 -> mapOf(2 to 2.5, 3 to 0.0); else -> mapOf(3 to 0.0) },
            )
        }
        return DraftResult(
            pieces,
            listOf(
                "Corta un resorte de 3 cm de ancho y %.0f cm de largo. Pasa por el túnel de arriba, que ya trae su margen.".format(waist * 0.92),
                "Cada olán se frunce hasta medir lo mismo que el de arriba.",
            ),
        )
    }

    /** Medidas de medio panel ajustado a la cadera. */
    internal data class Panel(
        val name: String,
        /** Cintura ya terminada, sin pinzas. */
        val waist: Double,
        val darts: Double,
        val hipW: Double,
        /** Altura de la cintura, de la cadera y del bajo. */
        val y0: Double, val yHip: Double, val length: Double,
        val flare: Double,
        val back: Boolean,
        val fold: Boolean,
        /** Lo que el delantero cruza más allá del centro. */
        val cross: Double = 0.0,
        val zip: Boolean = false,
        val slit: Double? = null,
        val lined: Boolean = false,
    )

    companion object {
        const val BAND = 3.0
        const val HIP_EASE = 4.0
        const val WAIST_EASE = 2.0
        private const val MAX_DART = 3.0
        private const val LAP = 3.0
        private const val ZIP = 18.0
        private const val HEM = 4.0
        private const val PLEAT = 9.0

        /** Reparte lo que sobra entre cadera y cintura: (costado, pinzas). */
        internal fun split(excess: Double): Pair<Double, Double> {
            val side = if (excess <= 0) excess else max(min(excess * 0.45, 3.2), excess - 2 * MAX_DART)
            return side to excess - side
        }

        internal fun panel(p: Panel): Piece {
            val dip = if (p.back) 0.7 else 0.0
            val top = Pt(0.0, p.y0 + dip)
            // La línea de cintura (curva) mide exactamente la cintura terminada más las pinzas.
            fun waistSeg(x: Double): CubicSeg {
                val e = Pt(x, p.y0 - 1.0)
                return CubicSeg(top, Pt(x * 0.4, top.y), Pt(x * 0.75, p.y0 - 0.5), e)
            }
            val need = p.waist + p.darts
            val seg = waistSeg(TrouserBlock.bisect(p.waist * 0.7, need * 1.2) { waistSeg(it).length() - need })
            val sw = seg.end
            val h = Pt(p.hipW, p.yHip)
            // El costado inclinado es más largo que el centro: se sube el bajo para que caiga parejo.
            val down = p.length - p.yHip
            val lift = if (p.flare > 0) sqrt(down * down + p.flare * p.flare) - down + p.flare * 0.16 else 0.0
            val end = Pt(p.hipW + p.flare, p.length - lift)
            val dir = (end - h).norm()
            val sideSegs = listOf(
                CubicSeg(sw, lerp(sw, Pt(h.x, sw.y + (h.y - sw.y) * 0.55), 0.6), h - dir * ((h.y - sw.y) * 0.35), h),
                LineSeg(h, end),
            )
            val centre = Pt(0.0, p.length)
            val hem: Seg = if (lift == 0.0) LineSeg(end, centre)
            else CubicSeg(end, end + Pt(-dir.y, dir.x) * (end.x * 0.35), Pt(end.x * 0.4, p.length), centre)
            val n = if (p.darts < 0.8) 0 else if (p.darts > 2.6) 2 else 1
            val len = if (p.back) 12.0 else 9.0
            val placed = (1..n).map { i ->
                val c = seg.at(if (n == 1) 0.5 else if (i == 1) 0.4 else 0.72)
                val t = (seg.at(0.55) - seg.at(0.45)).norm()
                val half = p.darts / n / 2
                Dart(c - t * half, c + Pt(-t.y, t.x) * (if (i == 2) len - 1.5 else len), c + t * half)
            }
            val edgeTop = Pt(-p.cross, top.y); val edgeHem = Pt(-p.cross, p.length)
            val outline = listOf<Seg>(seg) + sideSegs + hem +
                if (p.cross == 0.0) listOf(LineSeg(centre, top)) else listOf(LineSeg(centre, edgeHem), LineSeg(edgeHem, edgeTop), LineSeg(edgeTop, top))
            val copies = if (p.fold) 1 else 2
            return Piece(
                name = p.name, cutInstruction = if (p.fold) "Cortar 1 al doblez" else "Cortar 2 en espejo",
                outline = outline, darts = placed, grainStart = Pt(4.0, p.yHip + 2.0), grainEnd = Pt(4.0, p.length - 6.0),
                notches = listOfNotNull(Notch(h, if (p.back) 2 else 1), if (p.zip) Notch(Pt(0.0, p.y0 + ZIP)) else null, if (p.cross > 0) Notch(top) else null),
                labelAt = Pt(6.5, p.yHip + 4.0), points = mapOf("hip" to h, "waist" to sw, "hem" to end),
                guides = listOfNotNull(
                    if (p.fold) Guide(listOf(top, centre), "Doblez") else null,
                    if (p.zip) Guide(listOf(Pt(0.3, top.y), Pt(0.3, p.y0 + ZIP)), "Cierre") else null,
                    p.slit?.let { Guide(listOf(Pt(0.3, p.length - it), Pt(0.3, p.length)), "Abertura") },
                    if (p.cross > 0) Guide(listOf(top, centre), "Centro") else null,
                ),
                cuts = if (p.lined) mapOf(Fabric.MAIN to copies, Fabric.LINING to copies) else mapOf(Fabric.MAIN to copies),
                allowances = when {
                    p.cross > 0 -> mapOf(3 to HEM, 4 to HEM, 5 to 3.0)
                    p.fold -> mapOf(3 to HEM, 4 to 0.0)
                    else -> mapOf(3 to HEM, 4 to 2.5)
                },
                onFold = p.fold,
            )
        }
    }
}
