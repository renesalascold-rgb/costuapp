package com.rene.costup.pattern

import kotlin.math.cos
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin

/**
 * PRENDAS SUELTAS DE MUJER, sin pinzas: blusa y vestido campesinos, blusa kimono y kimono abierto.
 * Trazado PROPIO de Costup. Son las más fáciles para empezar.
 */

/**
 * CAMPESINA: manga raglán y resorte en el escote, para usarla sobre los hombros o descubierta.
 *
 * Coordenadas en cm: y = 0 es el doblez del túnel del escote, unos 6 cm abajo de la nuca. La curva del
 * raglán es la misma en el cuerpo y en la manga, así que siempre casan.
 */
sealed class PeasantBlock(
    final override val id: String,
    final override val name: String,
    final override val summary: String,
    final override val type: GarmentType,
) : PatternBlock {

    data object Blouse : PeasantBlock("blusa_campesina", "Blusa campesina", "Resorte en el escote y manga recogida. Lista para bordar.", GarmentType.TOPS)
    data object Dress : PeasantBlock("vestido_campesino", "Vestido campesino", "Hombros descubiertos y resorte en la cintura. Sin cierre.", GarmentType.DRESSES)

    private val dress get() = type == GarmentType.DRESSES
    final override val gender = Gender.WOMEN
    override val method = Bodice.METHOD
    override val required get() = listOf(MeasurementKey.CHEST, MeasurementKey.HIP, MeasurementKey.BACK_LENGTH) +
        if (dress) listOf(MeasurementKey.WAIST, MeasurementKey.SKIRT_LENGTH) else emptyList()
    override val checks = listOf(MeasurementKey.ARM, MeasurementKey.WAIST_TO_HIP)

    override fun draft(m: Measurements): DraftResult {
        require(m)
        val bust = m.getValue(MeasurementKey.CHEST)
        val hip = m.getValue(MeasurementKey.HIP)
        val talle = m.getValue(MeasurementKey.BACK_LENGTH)
        val arm = m[MeasurementKey.ARM] ?: (bust * 0.31)
        val toHip = m[MeasurementKey.WAIST_TO_HIP] ?: (hip * 0.2)
        val w = max((bust + EASE) / 4, (hip + 12.0) / 4)
        val yUnder = bust / 8 + 6.5
        val shift = bust * 0.1                                     // cuánto entra el raglán
        val yWaist = talle - DROP + if (dress) 3.0 else 0.0        // el vestido ablusa un poco sobre el resorte
        val yHem = if (dress) yWaist + m.getValue(MeasurementKey.SKIRT_LENGTH) else yWaist + toHip * 0.85
        val flare = if (dress) (yHem - yUnder) * 0.07 else 1.5
        val lift = flare * 0.25

        /** Raglán desde el escote en (x, 0) hasta la axila en (x + shift, yUnder). */
        fun raglan(x: Double) = CubicSeg(Pt(x, 0.0), Pt(x + 0.4, yUnder * 0.5), Pt(x + shift * 0.35, yUnder * 0.96), Pt(x + shift, yUnder))

        fun body(name: String, dip: Double, notches: Int): Piece {
            val r = raglan(w - shift)
            val hem = Pt(w + flare, yHem - lift); val c = Pt(0.0, dip)
            return Piece(
                name = name, cutInstruction = "Cortar 1 al doblez",
                outline = listOf(
                    CubicSeg(c, Pt((w - shift) * 0.45, dip), Pt((w - shift) * 0.8, dip * 0.25), r.start), r, LineSeg(r.end, hem),
                    CubicSeg(hem, hem + Pt(-hem.x * 0.35, lift * 0.7), Pt(hem.x * 0.4, yHem), Pt(0.0, yHem)), LineSeg(Pt(0.0, yHem), c),
                ),
                darts = emptyList(), grainStart = Pt(4.0, yUnder), grainEnd = Pt(4.0, yHem - 6.0),
                notches = listOf(Notch(r.at(0.5), notches)), labelAt = Pt(6.5, yUnder + 3.0), points = mapOf("under" to r.end, "top" to r.start),
                guides = listOfNotNull(Guide(listOf(c, Pt(0.0, yHem)), "Doblez"), if (dress) Guide(listOf(Pt(0.0, yWaist), Pt(w + flare * 0.3, yWaist)), "Resorte de cintura") else null),
                cuts = mapOf(Fabric.MAIN to 1), allowances = mapOf(0 to CASING, 3 to if (dress) 3.0 else 2.5, 4 to 0.0), onFold = true,
            )
        }
        val t = max((arm + 14.0) / 2 - shift, 8.0)
        val rs = raglan(t)
        val mouth = Pt(rs.end.x - 0.4, yUnder + 13.0)
        val sleeve = Piece(
            name = "Manga", cutInstruction = "Cortar 2 al doblez",
            outline = listOf(LineSeg(Pt(0.0, 0.0), rs.start), rs, LineSeg(rs.end, mouth), LineSeg(mouth, Pt(0.0, mouth.y)), LineSeg(Pt(0.0, mouth.y), Pt(0.0, 0.0))),
            darts = emptyList(), grainStart = Pt(2.5, 4.0), grainEnd = Pt(2.5, mouth.y - 4.0), notches = listOf(Notch(rs.at(0.5))), labelAt = Pt(4.0, yUnder * 0.6),
            points = mapOf("under" to rs.end, "top" to rs.start), guides = listOf(Guide(listOf(Pt(0.0, 0.0), Pt(0.0, mouth.y)), "Doblez")),
            cuts = mapOf(Fabric.MAIN to 2), allowances = mapOf(0 to CASING, 3 to 2.5, 4 to 0.0), onFold = true,
        )
        val pieces = mutableListOf(body("Delantero", 2.2, 1), body("Espalda", 0.6, 2), sleeve)
        if (dress) pieces += Parts.strip("Túnel de cintura", "Cortar 2. Se cose por el revés sobre la línea", 3.0, 2 * (w + flare * 0.3), mapOf(Fabric.MAIN to 2))
        val open = 4 * (w - shift) + 4 * t
        val warnings = mutableListOf(
            "Corta el resorte del escote de %.0f cm y cada uno de las mangas de %.0f cm, de 1 cm de ancho. Pruébatelos antes de cerrarlos: deben quedar firmes sin apretar.".format(bust * 0.74, arm + 1.0),
            "Si la vas a bordar, borda el delantero antes de armarla. Abierto mide %.0f cm en el escote y recogido queda en la mitad.".format(open),
        )
        if (dress) warnings += "Para la cintura corta un resorte de %.0f cm.".format(m.getValue(MeasurementKey.WAIST) * 0.92)
        if (2 * (w + flare) + 3 > 148) warnings += "Abierta, cada pieza mide más de 148 cm. Usa tela de 160 cm o corta con costura en el centro."
        return DraftResult(pieces, warnings)
    }

    private companion object {
        const val EASE = 26.0
        /** Del nivel de la nuca al escote. */
        const val DROP = 6.0
        const val CASING = 3.0
    }
}

/** BLUSA KIMONO: dos piezas al doblez con la manga incluida. Sirve como primera blusa. */
data object KimonoBlock : PatternBlock {
    override val id = "blusa_kimono"
    override val name = "Blusa kimono"
    override val summary = "Dos piezas, manga incluida. La más fácil."
    override val type = GarmentType.TOPS
    override val gender = Gender.WOMEN
    override val method = Bodice.METHOD
    override val required = listOf(MeasurementKey.CHEST, MeasurementKey.HIP, MeasurementKey.BACK_LENGTH, MeasurementKey.SHOULDERS)
    override val checks = listOf(MeasurementKey.ARM, MeasurementKey.NECK, MeasurementKey.WAIST_TO_HIP)
    private const val EASE = 16.0

    override fun draft(m: Measurements): DraftResult {
        require(m)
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
            listOf(piece("Delantero", 12.0), piece("Espalda", 3.4), Parts.bias(2)),
            listOf("Usa una tela con caída, como viscosa o popelina delgada. Haz cortes en la curva de la axila para que no jale."),
        )
    }
}

/** KIMONO ABIERTO: para usar encima. Espalda al doblez, dos delanteros y una banda que remata todo el frente. */
data object RobeBlock : PatternBlock {
    override val id = "kimono_abierto"
    override val name = "Kimono abierto"
    override val summary = "Para usar encima: manga amplia y banda al frente."
    override val type = GarmentType.VESTS
    override val gender = Gender.WOMEN
    override val method = Bodice.METHOD
    override val required = listOf(MeasurementKey.CHEST, MeasurementKey.HIP, MeasurementKey.BACK_LENGTH, MeasurementKey.SHOULDERS)
    override val checks = listOf(MeasurementKey.SKIRT_LENGTH, MeasurementKey.ARM, MeasurementKey.NECK)
    private const val EASE = 24.0

    override fun draft(m: Measurements): DraftResult {
        require(m)
        val bust = m.getValue(MeasurementKey.CHEST)
        val hip = m.getValue(MeasurementKey.HIP)
        val neck = m[MeasurementKey.NECK] ?: (bust / 4 + 13.0)
        val arm = m[MeasurementKey.ARM] ?: (bust * 0.31)
        val w = max((bust + EASE) / 4, (hip + 16.0) / 4)
        val yHem = m.getValue(MeasurementKey.BACK_LENGTH) + min(m[MeasurementKey.SKIRT_LENGTH] ?: 50.0, 75.0)
        val s = Math.toRadians(11.0)
        val dir = Pt(cos(s), sin(s))
        val snp = Pt(neck / 5 + 1.5, -1.4)
        val out = max(m.getValue(MeasurementKey.SHOULDERS) / 2 + 24.0, w + 18.0)
        val end = snp + dir * ((out - snp.x) / cos(s))
        val low = end + Pt(-sin(s), cos(s)) * max(arm / 2 + 8.0, 22.0)
        val under = Pt(w, low.y + 6.0)
        val hem = Pt(w + 2.0, yHem)
        val tail = listOf<Seg>(
            LineSeg(snp, end), LineSeg(end, low), CubicSeg(low, low + Pt(-cos(s), -sin(s)) * ((low.x - w) * 0.6), under - Pt(0.0, 5.0), under), LineSeg(under, hem),
        )
        val cb = Pt(0.0, 0.8); val cbHem = Pt(0.0, yHem)
        val backNeck = CubicSeg(cb, Pt(snp.x * 0.5, cb.y), Pt(snp.x * 0.84, snp.y + 1.0), snp)
        val back = Piece(
            name = "Espalda", cutInstruction = "Cortar 1 al doblez", outline = tail + LineSeg(hem, cbHem) + LineSeg(cbHem, cb) + backNeck,
            darts = emptyList(), grainStart = Pt(4.0, 14.0), grainEnd = Pt(4.0, yHem - 8.0), notches = listOf(Notch(Pt(w + 1.0, (under.y + yHem) / 2), 2)), labelAt = Pt(7.0, 24.0),
            points = mapOf("side" to under), guides = listOf(Guide(listOf(cb, cbHem), "Doblez")),
            cuts = mapOf(Fabric.MAIN to 1), allowances = mapOf(1 to 2.5, 4 to 2.5, 5 to 0.0), onFold = true,
        )
        // El frente no llega al centro: queda abierto.
        val edgeHem = Pt(snp.x * 0.75, yHem)
        val edge = CubicSeg(edgeHem, edgeHem - Pt(0.0, yHem * 0.4), Pt(snp.x * 0.8, yHem * 0.22), snp)
        val front = Piece(
            name = "Delantero", cutInstruction = "Cortar 2 en espejo", outline = tail + LineSeg(hem, edgeHem) + edge,
            darts = emptyList(), grainStart = Pt(snp.x + 3.0, 14.0), grainEnd = Pt(snp.x + 3.0, yHem - 8.0), notches = listOf(Notch(Pt(w + 1.0, (under.y + yHem) / 2))), labelAt = Pt(snp.x + 5.5, 24.0),
            points = mapOf("side" to under), cuts = mapOf(Fabric.MAIN to 2), allowances = mapOf(1 to 2.5, 4 to 2.5),
        )
        val half = edge.length() + backNeck.length()
        return DraftResult(
            listOf(front, back, Parts.strip("Banda del frente", "Cortar 2. Se unen atrás, en la nuca", 9.0, half, mapOf(Fabric.MAIN to 2), fold = true)),
            listOf("Queda hasta donde marque tu largo de falda. Para uno corto, sube el bajo de las dos piezas por igual."),
        )
    }
}
