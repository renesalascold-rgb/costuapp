package com.rene.costup.pattern

import kotlin.math.PI
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sqrt
import kotlin.math.tan

/**
 * FALDAS: línea A, recta con abertura, media campana y de olanes con resorte.
 *
 * Trazado PROPIO de Costup con proporciones habituales (cuartos de cadera y de cintura, diferencia
 * repartida entre costado y pinzas; la media campana sale del radio cintura ÷ π). No reproduce ningún
 * libro. Hay que probarlo en manta.
 *
 * Coordenadas en cm: x = 0 es el centro, costado a la derecha; y = 0 es el borde de arriba de la pretina.
 */
sealed class SkirtBlock(
    final override val id: String,
    final override val name: String,
    final override val summary: String,
    final override val garment: Garment,
) : PatternBlock {

    data object ALine : SkirtBlock("falda_linea_a", "Falda línea A", "Ajusta en la cintura y abre hacia abajo. Fácil de coser.", Garment.A_LINE)
    data object Pencil : SkirtBlock("falda_recta", "Falda recta", "Ceñida, con pinzas, cierre y abertura atrás.", Garment.PENCIL)
    data object Circle : SkirtBlock("falda_media_campana", "Falda media campana", "Mucho vuelo y solo dos costuras.", Garment.CIRCLE)
    data object Tiered : SkirtBlock("falda_olanes", "Falda de olanes", "Tres niveles fruncidos y resorte. Sin cierre.", Garment.TIERED)

    final override val gender = Gender.WOMEN
    override val method = "Trazado propio de Costup con proporciones de costura. Cose primero una prueba en manta."
    override val required = listOf(MeasurementKey.WAIST, MeasurementKey.HIP, MeasurementKey.SKIRT_LENGTH)
    override val checks = listOf(MeasurementKey.WAIST_TO_HIP)

    override fun draft(m: Measurements): DraftResult {
        val missing = required.filter { m[it] == null }
        if (missing.isNotEmpty()) throw MissingMeasurementException(missing)
        val waist = m.getValue(MeasurementKey.WAIST)
        val hip = m.getValue(MeasurementKey.HIP)
        val length = m.getValue(MeasurementKey.SKIRT_LENGTH)
        return when (this) {
            Circle -> circle(waist, hip, length)
            Tiered -> tiered(waist, hip, length)
            else -> fitted(m, waist, hip, length)
        }
    }

    // ---------- Recta y línea A ----------

    private fun fitted(m: Measurements, waist: Double, hip: Double, length: Double): DraftResult {
        val warnings = mutableListOf<String>()
        val aLine = this == ALine
        val yHip = (m[MeasurementKey.WAIST_TO_HIP] ?: (hip * 0.2)).coerceIn(BAND + 8.0, max(length - 8.0, BAND + 9.0))
        val frontHip = (hip + HIP_EASE) / 4 + 0.5
        val backHip = (hip + HIP_EASE) / 4 - 0.5
        val frontWaist = (waist + WAIST_EASE) / 4 + 0.5
        val backWaist = (waist + WAIST_EASE) / 4 - 0.5
        // Delantero y trasero sobran lo mismo, así los dos costados quedan iguales.
        val excess = frontHip - frontWaist
        val side = if (excess <= 0) excess else max(min(excess * 0.45, 3.2), excess - 2 * MAX_DART)
        val darts = excess - side
        if (side > 4.5) warnings += "Hay mucha diferencia entre cintura y cadera. El costado queda muy curvo; pruébalo en manta."
        if (excess < 0) warnings += "Tu cintura es mayor que tu cadera, así que la falda no lleva pinzas."

        val flare = if (aLine) (length - yHip) * 0.16 else 0.0
        // El costado inclinado es más largo que el centro: se sube el bajo para que caiga parejo.
        val down = length - yHip
        val lift = if (flare > 0) sqrt(down * down + flare * flare) - down + flare * 0.16 else 0.0

        fun panel(name: String, w: Double, hipW: Double, back: Boolean): Piece {
            val dip = if (back) 0.7 else 0.0
            val top = Pt(0.0, BAND + dip)
            // La línea de cintura (curva) mide exactamente la cintura terminada más las pinzas.
            fun waistSeg(x: Double): CubicSeg {
                val e = Pt(x, BAND - 1.0)
                return CubicSeg(top, Pt(x * 0.4, top.y), Pt(x * 0.75, BAND - 0.5), e)
            }
            val seg = waistSeg(TrouserBlock.bisect(w * 0.7, (w + darts) * 1.2) { waistSeg(it).length() - (w + darts) })
            val sw = seg.end
            val h = Pt(hipW, yHip)
            val end = Pt(hipW + flare, length - lift)
            val dir = (end - h).norm()
            val sideSegs = listOf(
                CubicSeg(sw, lerp(sw, Pt(h.x, sw.y + (h.y - sw.y) * 0.55), 0.6), h - dir * ((h.y - sw.y) * 0.35), h),
                LineSeg(h, end),
            )
            val cbottom = Pt(0.0, length)
            val hem: Seg = if (lift == 0.0) LineSeg(end, cbottom)
            else CubicSeg(end, end + Pt(-dir.y, dir.x) * (end.x * 0.35), Pt(end.x * 0.4, length), cbottom)
            val n = if (darts < 0.8) 0 else if (darts > 2.6) 2 else 1
            val len = if (back) 12.0 else 9.0
            val placed = (1..n).map { i ->
                val c = seg.at(if (n == 1) 0.5 else if (i == 1) 0.4 else 0.72)
                val t = (seg.at(0.55) - seg.at(0.45)).norm()
                val half = darts / n / 2
                Dart(c - t * half, c + Pt(-t.y, t.x) * (if (i == 2) len - 1.5 else len), c + t * half)
            }
            val slit = if (aLine) null else min(length * 0.28, 20.0)
            return Piece(
                name = name, cutInstruction = if (back) "Cortar 2 en espejo" else "Cortar 1 al doblez",
                outline = listOf<Seg>(seg) + sideSegs + hem + LineSeg(cbottom, top),
                darts = placed, grainStart = Pt(4.0, yHip + 2.0), grainEnd = Pt(4.0, length - 6.0),
                notches = listOfNotNull(Notch(h, if (back) 2 else 1), if (back) Notch(Pt(0.0, BAND + ZIP)) else null),
                labelAt = Pt(6.5, yHip + 4.0),
                points = mapOf("hip" to h, "waist" to sw, "hem" to end),
                guides = if (!back) listOf(Guide(listOf(top, cbottom), "Doblez")) else listOfNotNull(
                    Guide(listOf(Pt(0.3, top.y), Pt(0.3, BAND + ZIP)), "Cierre"),
                    slit?.let { Guide(listOf(Pt(0.3, length - it), Pt(0.3, length)), "Abertura") },
                ),
                cuts = if (aLine) mapOf(Fabric.MAIN to if (back) 2 else 1) else (if (back) 2 else 1).let { mapOf(Fabric.MAIN to it, Fabric.LINING to it) },
                allowances = if (back) mapOf(3 to HEM, 4 to 2.5) else mapOf(3 to HEM, 4 to 0.0),
                onFold = !back,
            )
        }
        val front = panel("Delantero", frontWaist, frontHip, false)
        val back = panel("Trasero", backWaist, backHip, true)
        if (!aLine && length > 75) warnings += "En una falda recta larga, sube la abertura hasta poder dar un paso cómodo."
        return DraftResult(listOf(front, back, band(waist + WAIST_EASE)), warnings)
    }

    /** Media pretina al doblez (centro delantero); trae cruce en la punta, que se recorta de un lado. */
    private fun band(total: Double): Piece {
        val len = total / 2 + LAP
        val w = 2 * BAND
        return Piece(
            name = "Pretina", cutInstruction = "Cortar 1 al doblez. Quita el cruce de una punta",
            outline = rect(w, len), darts = emptyList(),
            grainStart = Pt(w * 0.25, 4.0), grainEnd = Pt(w * 0.25, len - 6.0),
            notches = listOf(Notch(Pt(0.0, total / 4 + 0.5)), Notch(Pt(0.0, total / 2))), labelAt = Pt(w * 0.32, len * 0.4),
            points = mapOf("cb" to Pt(0.0, total / 2)),
            guides = listOf(Guide(listOf(Pt(w / 2, 0.0), Pt(w / 2, len)), "Doblez"), Guide(listOf(Pt(0.0, total / 2), Pt(w, total / 2)), "Cruce")),
            cuts = mapOf(Fabric.MAIN to 1, Fabric.INTERFACING to 1), allowances = mapOf(0 to 0.0), onFold = true,
        )
    }

    // ---------- Media campana ----------

    private fun circle(waist: Double, hip: Double, length: Double): DraftResult {
        val warnings = mutableListOf<String>()
        val total = waist + WAIST_EASE
        val r = total / PI                       // medio círculo: la cintura es π · r
        val big = r + length - BAND
        val a = PI / 4                           // cada pieza es la mitad de un cuarto: 45° al doblez
        val k = 4.0 / 3 * tan(a / 4)
        val u = Pt(kotlin.math.sin(a), kotlin.math.cos(a))   // dirección del costado
        val t = Pt(u.y, -u.x)                                 // tangente en el costado
        fun arc(rad: Double) = CubicSeg(Pt(0.0, rad), Pt(rad * k, rad), u * rad - t * (rad * k), u * rad)
        val top = arc(r)
        val low = arc(big)
        val piece = Piece(
            name = "Delantero y trasero", cutInstruction = "Cortar 2 al doblez",
            outline = listOf(top, LineSeg(top.end, low.end), CubicSeg(low.end, low.c2, low.c1, low.start), LineSeg(low.start, top.start)),
            darts = emptyList(), grainStart = Pt(4.0, r + 6.0), grainEnd = Pt(4.0, big - 6.0),
            notches = listOf(Notch(u * (r + ZIP))), labelAt = Pt(7.0, r + (big - r) * 0.5),
            points = mapOf("waist" to top.end, "hem" to low.end),
            guides = listOf(Guide(listOf(top.start, low.start), "Doblez")),
            cuts = mapOf(Fabric.MAIN to 2), allowances = mapOf(2 to 1.5, 3 to 0.0), onFold = true,
        )
        warnings += "El cierre va en el costado izquierdo, hasta el piquete. Cuelga la falda un día antes de hacer el dobladillo: el sesgo cede."
        if (PI * (r + hip * 0.2) < hip + 4) warnings += "La falda queda justa en la cadera. Usa la falda línea A."
        return DraftResult(listOf(piece, band(total)), warnings)
    }

    // ---------- Olanes ----------

    private fun tiered(waist: Double, hip: Double, length: Double): DraftResult {
        val first = max(hip, waist) + 10.0
        // Arriba menos alto, abajo más alto: se ve equilibrado.
        val heights = listOf(0.27, 0.33, 0.40).map { it * length }
        val pieces = heights.mapIndexed { i, h ->
            val w = first * listOf(1.0, 1.45, 2.1)[i] / 4
            Piece(
                name = listOf("Olán de arriba", "Olán de en medio", "Olán de abajo")[i], cutInstruction = "Cortar 2 al doblez",
                outline = rect(w, h), darts = emptyList(),
                grainStart = Pt(3.0, 3.0), grainEnd = Pt(3.0, h - 3.0), notches = listOf(Notch(Pt(w / 2, 0.0)), Notch(Pt(w / 2, h))),
                labelAt = Pt(5.0, h * 0.5), points = mapOf("width" to Pt(w, 0.0)),
                guides = listOf(Guide(listOf(Pt(0.0, 0.0), Pt(0.0, h)), "Doblez")),
                cuts = mapOf(Fabric.MAIN to 2),
                allowances = when (i) { 0 -> mapOf(0 to 4.5, 3 to 0.0); 2 -> mapOf(2 to 2.5, 3 to 0.0); else -> mapOf(3 to 0.0) }, onFold = true,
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

    private fun rect(w: Double, h: Double): List<Seg> {
        val a = Pt(0.0, 0.0); val b = Pt(w, 0.0); val c = Pt(w, h); val d = Pt(0.0, h)
        return listOf(LineSeg(a, b), LineSeg(b, c), LineSeg(c, d), LineSeg(d, a))
    }

    companion object {
        const val BAND = 3.0
        const val HIP_EASE = 4.0
        const val WAIST_EASE = 2.0
        private const val MAX_DART = 3.0
        private const val LAP = 3.0
        private const val ZIP = 18.0
        private const val HEM = 4.0
    }
}
