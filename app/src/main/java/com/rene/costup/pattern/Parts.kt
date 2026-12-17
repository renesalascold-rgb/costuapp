package com.rene.costup.pattern

import kotlin.math.cos
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin

/** Curvas, mangas, cuellos y piezas chicas que comparten varios moldes. Trazado propio de Costup. */
internal object Parts {

    // ---------- Formas ----------

    fun rect(w: Double, h: Double): List<Seg> {
        val a = Pt(0.0, 0.0); val b = Pt(w, 0.0); val c = Pt(w, h); val d = Pt(0.0, h)
        return listOf(LineSeg(a, b), LineSeg(b, c), LineSeg(c, d), LineSeg(d, a))
    }

    fun reversed(s: Seg): Seg = when (s) {
        is LineSeg -> LineSeg(s.end, s.start)
        is CubicSeg -> CubicSeg(s.end, s.c2, s.c1, s.start)
    }

    /** Arco de círculo con centro en (0,0): del eje vertical hacia el costado, [angle] en radianes. */
    fun arc(radius: Double, angle: Double, from: Double = 0.0): CubicSeg {
        val k = 4.0 / 3 * kotlin.math.tan(angle / 4) * radius
        fun at(a: Double) = Pt(sin(a), cos(a)) * radius
        fun dir(a: Double) = Pt(cos(a), -sin(a))
        return CubicSeg(at(from), at(from) + dir(from) * k, at(from + angle) - dir(from + angle) * k, at(from + angle))
    }

    /** Sisa: sale perpendicular al hombro y llega horizontal al costado. [hollow] la mete más al cuerpo. */
    fun armhole(tip: Pt, slope: Double, mid: Pt, side: Pt, hollow: Double): List<CubicSeg> {
        val dir = Pt(-sin(slope), cos(slope))
        val h1 = mid.y - tip.y
        val h2 = side.y - mid.y
        return listOf(
            CubicSeg(tip, tip + dir * (h1 * 0.35), mid - Pt(0.0, h1 * 0.4), mid),
            CubicSeg(mid, mid + Pt(0.0, h2 * hollow), side - Pt((side.x - mid.x) * 0.65, 0.0), side),
        )
    }

    /** Quita los primeros [d] cm de una costura. */
    fun cutFrom(segs: List<Seg>, d: Double): List<Seg> {
        val first = segs.first()
        val rest = if (first is CubicSeg) {
            first.split(TrouserBlock.bisect(0.0, 1.0) { first.split(max(it, 1e-6)).first.length() - d }).second
        } else LineSeg(lerp(first.start, first.end, d / first.length()), first.end)
        return listOf<Seg>(rest) + segs.drop(1)
    }

    /** Pinza de rombo: dos puntas y ancho máximo en la cintura. */
    fun diamond(x: Double, top: Double, waist: Double, bottom: Double, w: Double): List<Dart> {
        if (w <= 0.0) return emptyList()
        val a = Pt(x - w / 2, waist); val b = Pt(x + w / 2, waist)
        return listOf(Dart(a, Pt(x, top), b), Dart(a, Pt(x, bottom), b))
    }

    /** Pinza que nace en la costura [seam] a la altura de [x] y sube o baja [len] cm (positivo = hacia abajo). */
    fun seamDart(seam: Seg, x: Double, w: Double, len: Double): Dart? {
        if (w <= 0.0) return null
        val (c, t) = when (seam) {
            is LineSeg -> lerp(seam.start, seam.end, (x - seam.start.x) / (seam.end.x - seam.start.x)) to (seam.end - seam.start).norm()
            is CubicSeg -> {
                val u = TrouserBlock.bisect(0.0, 1.0) { seam.at(it).x - x }
                seam.at(u) to (seam.at(min(u + 0.02, 1.0)) - seam.at(max(u - 0.02, 0.0))).norm()
            }
        }
        val dir = if (t.x < 0) t * -1.0 else t
        val down = Pt(-dir.y, dir.x)
        return Dart(c - dir * (w / 2), c + down * len, c + dir * (w / 2))
    }

    /**
     * Sector de una falda circular: la orilla de arriba mide [radius] × [angle] y la pieza baja [length].
     * El centro queda en el eje vertical.
     */
    fun sector(
        name: String, cut: String, radius: Double, length: Double, angle: Double, onFold: Boolean, cuts: Map<Fabric, Int>,
        centre: Double, hem: Double = 1.5, notches: List<Notch> = emptyList(), guides: List<Guide> = emptyList(),
    ): Piece {
        val top = arc(radius, angle); val low = arc(radius + length, angle)
        val m = min(length * 0.16, 6.0)
        return Piece(
            name = name, cutInstruction = cut,
            outline = listOf(top, LineSeg(top.end, low.end), reversed(low), LineSeg(low.start, top.start)),
            darts = emptyList(), grainStart = Pt(min(4.0, length * 0.2), radius + m), grainEnd = Pt(min(4.0, length * 0.2), radius + length - m),
            notches = notches, labelAt = Pt(min(7.0, length * 0.35), radius + length * 0.5),
            points = mapOf("waist" to top.end, "hem" to low.end),
            guides = guides + if (onFold) listOf(Guide(listOf(top.start, low.start), "Doblez")) else emptyList(),
            cuts = cuts, allowances = mapOf(2 to hem, 3 to if (onFold) 0.0 else centre), onFold = onFold,
        )
    }

    // ---------- Tiras y piezas chicas ----------

    /** Tira o rectángulo que se traza con regla en la tela. [w] × [h] sin margen. */
    fun strip(
        name: String, cut: String, w: Double, h: Double, cuts: Map<Fabric, Int>,
        fold: Boolean = false, notches: List<Notch> = emptyList(), allowances: Map<Int, Double> = emptyMap(), onFold: Boolean = false,
    ) = Piece(
        name = name, cutInstruction = cut, outline = rect(w, h), darts = emptyList(),
        grainStart = Pt(w * 0.2, h * 0.2), grainEnd = Pt(w * 0.2, h * 0.8), notches = notches, labelAt = Pt(w * 0.3, h * 0.3), points = emptyMap(),
        guides = if (fold) listOf(Guide(listOf(Pt(w / 2, 0.0), Pt(w / 2, h)), "Doblez")) else emptyList(),
        cuts = cuts, allowances = allowances, onFold = onFold, strip = true,
    )

    /** Tiras al sesgo para rematar escote y sisas. El margen ya va incluido. */
    fun bias(n: Int): Piece = strip(
        "Bies", "Cortar $n al sesgo (a 45° del orillo)", 3.5, 60.0, mapOf(Fabric.MAIN to n),
        allowances = mapOf(0 to 0.5, 1 to 0.0, 2 to 0.5, 3 to 0.0),
    )

    fun small(
        name: String, cut: String, w: Double, h: Double, cuts: Map<Fabric, Int>, outline: List<Seg> = rect(w, h),
        fold: Boolean = true, all: Map<Int, Double> = emptyMap(), notches: List<Notch> = emptyList(), guides: List<Guide> = emptyList(),
    ) = Piece(
        name = name, cutInstruction = cut, outline = outline, darts = emptyList(),
        grainStart = Pt(0.8, 2.0), grainEnd = Pt(0.8, h - 2.5), notches = notches, labelAt = Pt(1.4, 4.0), points = emptyMap(),
        guides = guides + if (fold) listOf(Guide(listOf(Pt(w / 2, 0.0), Pt(w / 2, h)), "Doblez")) else emptyList(), cuts = cuts, allowances = all,
    )

    /** Bolsillo de parche con punta. Lleva 3 cm de margen arriba para la vista. */
    fun pocket(n: Int, w: Double = 12.0, h: Double = 14.0, name: String = "Bolsillo"): Piece {
        val a = Pt(0.0, 0.0); val b = Pt(w, 0.0); val c = Pt(w, h - 2.0); val d = Pt(w / 2, h); val e = Pt(0.0, h - 2.0)
        return small(
            name, "Cortar $n. Margen de 3 cm arriba", w, h - 2.0, mapOf(Fabric.MAIN to n),
            listOf(LineSeg(a, b), LineSeg(b, c), LineSeg(c, d), LineSeg(d, e), LineSeg(e, a)), fold = false, all = mapOf(0 to 3.0),
        )
    }

    /** Tapa de bolsillo con punta. */
    fun flap(n: Int, w: Double, h: Double = 5.0): Piece {
        val a = Pt(0.0, 0.0); val b = Pt(w, 0.0); val c = Pt(w, h - 1.5); val d = Pt(w / 2, h); val e = Pt(0.0, h - 1.5)
        return small(
            "Tapa del bolsillo", "Cortar ${2 * n}", w, h, mapOf(Fabric.MAIN to 2 * n, Fabric.INTERFACING to n),
            listOf(LineSeg(a, b), LineSeg(b, c), LineSeg(c, d), LineSeg(d, e), LineSeg(e, a)), fold = false,
        ).copy(grainStart = Pt(0.8, 0.8), grainEnd = Pt(0.8, h - 2.0), labelAt = Pt(1.6, h * 0.55))
    }

    // ---------- Cuellos ----------

    /** Del centro a la orilla en las camisas (mitad del botón y aire). */
    const val STAND = 1.75
    const val CUFF = 6.5

    /** Medio cuello: la orilla de abajo mide [len]; sube [rise] hacia la punta. */
    fun collar(len: Double, rise: Double, back: Double, out: Double, tip: Double, name: String = "Cuello"): Piece {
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
    fun collarStand(neckHalf: Double, h: Double = 3.2): Piece {
        val rise = 1.4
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

    // ---------- Mangas ----------

    /** Media copa, del costado a la cima en (0,0). [dir] es -1 para el lado de la espalda y 1 para el frente. */
    fun cap(w: Double, h: Double, dir: Int, hollow: Double) =
        CubicSeg(Pt(dir * w, h), Pt(dir * w * hollow, h), Pt(dir * w * 0.5, 0.0), Pt(0.0, 0.0))

    private const val HOLLOW_F = 0.52
    private const val HOLLOW_B = 0.62

    /**
     * Manga montada. La copa mide la sisa más el embebido [capEase]; con [puff] mayor que 1 se abre para
     * fruncir arriba, y debajo de los piquetes sigue midiendo lo mismo que la sisa.
     *
     * @param front sisa del delantero y [back] de la espalda: [del hombro al piquete, del piquete al costado].
     * @param end largo de la cima a la boca. Si es menor que la copa se alarga.
     */
    data class Sleeve(
        val front: List<Seg>, val back: List<Seg>, val arm: Double, val capEase: Double, val capRatio: Double,
        val armEase: Double, val end: Double, val below: Double = 7.0, val taper: Double = 0.93,
        val puff: Double = 1.0, val lift: Double = 0.0, val hem: Double = 2.5,
    )

    data class SleeveResult(val piece: Piece, val width: Double, val capHeight: Double, val hemWidth: Double)

    fun sleeve(s: Sleeve, warnings: MutableList<String>, guides: (hemBack: Pt, end: Double) -> List<Guide> = { _, _ -> emptyList() }): SleeveResult {
        val lenF = s.front.sumOf { it.length() }
        val lenB = s.back.sumOf { it.length() }
        fun widths(h: Double): Pair<Double, Double> {
            val f = TrouserBlock.bisect(3.0, 45.0) { cap(it, h, 1, HOLLOW_F).length() - (lenF + s.capEase / 2) }
            val b = TrouserBlock.bisect(3.0, 45.0) { cap(it, h, -1, HOLLOW_B).length() - (lenB + s.capEase / 2) }
            return f to b
        }
        // La copa baja hasta que el brazo quepa con holgura.
        var h = (lenF + lenB) * s.capRatio
        val needed = s.arm + s.armEase
        while (h > 6.0 && widths(h).let { it.first + it.second } < needed) h -= 0.5
        val (wf0, wb0) = widths(h)
        if (wf0 + wb0 < needed) warnings += "La manga queda justa para tu brazo (%.0f cm de molde). Revisa la medida de brazo.".format(wf0 + wb0)
        val wf = wf0 * s.puff; val wb = wb0 * s.puff
        h += s.lift
        val end = max(s.end, h + s.below)
        val f = cap(wf, h, 1, HOLLOW_F); val capB = cap(wb, h, -1, HOLLOW_B)
        val capF = CubicSeg(f.end, f.c2, f.c1, f.start)
        val hf = Pt(wf * s.taper, end); val hb = Pt(-wb * s.taper, end)
        // Los piquetes quedan a la misma distancia de la axila que en el cuerpo.
        val nf = TrouserBlock.pointAlong(listOf(f), s.front.last().length())
        val nb = TrouserBlock.pointAlong(listOf(capB), s.back.last().length())
        val piece = Piece(
            name = "Manga", cutInstruction = "Cortar 2 en espejo",
            outline = listOf(capB, capF, LineSeg(capF.end, hf), LineSeg(hf, hb), LineSeg(hb, capB.start)), darts = emptyList(),
            grainStart = Pt(0.0, h * 0.6), grainEnd = Pt(0.0, end - 2.0),
            notches = listOf(Notch(Pt(0.0, 0.0)), Notch(nf), Notch(nb, 2)), labelAt = Pt(2.0, h * 0.75),
            points = mapOf("under" to Pt(wf, h), "underB" to Pt(-wb, h), "hemF" to hf, "hemB" to hb, "notchF" to nf, "notchB" to nb),
            guides = guides(hb, end) + if (s.puff > 1.0) listOf(Guide(listOf(nb, nf), "Frunce la copa entre los piquetes")) else emptyList(),
            allowances = mapOf(3 to s.hem),
        )
        return SleeveResult(piece, wf + wb, h, hf.x - hb.x)
    }

    /** Largo del puño de camisa según el brazo. */
    fun cuffLength(arm: Double) = arm * 0.56 + 6.5

    /** Manga larga con abertura y dos pliegues que se cierran en el puño. */
    fun longSleeve(s: Sleeve, full: Double, warnings: MutableList<String>): SleeveResult {
        val cuff = cuffLength(s.arm)
        val probe = sleeve(s.copy(end = full), mutableListOf())
        val k = min((cuff + 5.0) / probe.width, 0.95)
        return sleeve(s.copy(end = full, taper = k, hem = 1.5), warnings) { hb, end ->
            val slit = hb.x * 0.5
            listOf(
                Guide(listOf(Pt(slit, end - 14.0), Pt(slit, end)), "Abertura"),
                Guide(listOf(Pt(slit + 3.0, end - 5.0), Pt(slit + 3.0, end)), "Pliegue"),
                Guide(listOf(Pt(slit + 5.5, end - 5.0), Pt(slit + 5.5, end))),
                Guide(listOf(Pt(slit + 7.0, end - 5.0), Pt(slit + 7.0, end)), "Pliegue"),
                Guide(listOf(Pt(slit + 9.5, end - 5.0), Pt(slit + 9.5, end))),
            )
        }
    }

    fun cuff(arm: Double): Piece =
        small("Puño", "Cortar 2. Doblar a lo largo", 2 * CUFF, cuffLength(arm), mapOf(Fabric.MAIN to 2, Fabric.INTERFACING to 2))
}
