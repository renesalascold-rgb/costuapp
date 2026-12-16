package com.rene.costup.pattern

import kotlin.math.abs
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.min

/**
 * Geometría básica del motor de moldes.
 * Unidades: centímetros. Eje X a la derecha, eje Y hacia ABAJO (como el papel al trazar).
 */
data class Pt(val x: Double, val y: Double) {
    operator fun plus(o: Pt) = Pt(x + o.x, y + o.y)
    operator fun minus(o: Pt) = Pt(x - o.x, y - o.y)
    operator fun times(k: Double) = Pt(x * k, y * k)
    fun len(): Double = hypot(x, y)
    fun dist(o: Pt): Double = (this - o).len()
    fun dot(o: Pt): Double = x * o.x + y * o.y
    fun norm(): Pt {
        val l = len()
        return if (l == 0.0) this else Pt(x / l, y / l)
    }
}

fun lerp(a: Pt, b: Pt, t: Double): Pt = Pt(a.x + (b.x - a.x) * t, a.y + (b.y - a.y) * t)

data class Bounds(val minX: Double, val minY: Double, val maxX: Double, val maxY: Double) {
    val width get() = maxX - minX
    val height get() = maxY - minY

    companion object {
        fun of(points: List<Pt>): Bounds {
            var a = Double.MAX_VALUE; var b = Double.MAX_VALUE
            var c = -Double.MAX_VALUE; var d = -Double.MAX_VALUE
            for (p in points) {
                a = min(a, p.x); b = min(b, p.y); c = max(c, p.x); d = max(d, p.y)
            }
            return Bounds(a, b, c, d)
        }
    }
}

/** Segmento de contorno: recta o curva Bézier cúbica. */
sealed interface Seg {
    val start: Pt
    val end: Pt

    /** Puntos del segmento, incluyendo el inicio y el final. */
    fun flatten(steps: Int = 24): List<Pt>
    fun length(): Double = flatten().zipWithNext { a, b -> a.dist(b) }.sum()
}

data class LineSeg(override val start: Pt, override val end: Pt) : Seg {
    override fun flatten(steps: Int) = listOf(start, end)
}

data class CubicSeg(override val start: Pt, val c1: Pt, val c2: Pt, override val end: Pt) : Seg {
    fun at(t: Double): Pt {
        val u = 1 - t
        val a = u * u * u
        val b = 3 * u * u * t
        val c = 3 * u * t * t
        val d = t * t * t
        return Pt(
            a * start.x + b * c1.x + c * c2.x + d * end.x,
            a * start.y + b * c1.y + c * c2.y + d * end.y,
        )
    }

    /** Parte la curva en dos en el parámetro [t] (De Casteljau). */
    fun split(t: Double): Pair<CubicSeg, CubicSeg> {
        val a = lerp(start, c1, t); val b = lerp(c1, c2, t); val c = lerp(c2, end, t)
        val d = lerp(a, b, t); val e = lerp(b, c, t)
        val p = lerp(d, e, t)
        return CubicSeg(start, a, d, p) to CubicSeg(p, e, c, end)
    }

    override fun flatten(steps: Int) = (0..steps).map { at(it.toDouble() / steps) }
}

object Curves {
    /**
     * Curva de a hacia b que se separa de la recta a–b una distancia máxima [bulge] (en el punto medio),
     * hacia el lado indicado por [toward]. Es la forma habitual de los métodos de trazado:
     * "curvar hacia afuera 0.5 cm".
     * Se construye como Bézier cuadrática (desviación máxima = mitad del desplazamiento del punto de control)
     * convertida a cúbica.
     */
    fun bulge(a: Pt, b: Pt, bulge: Double, toward: Pt): Seg {
        if (bulge == 0.0) return LineSeg(a, b)
        val chord = b - a
        var n = Pt(-chord.y, chord.x).norm()
        if (n.dot(toward) < 0) n = n * -1.0
        val mid = lerp(a, b, 0.5)
        val q = mid + n * (2 * bulge)
        return CubicSeg(a, a + (q - a) * (2.0 / 3.0), b + (q - b) * (2.0 / 3.0), b)
    }

    /**
     * Curva suave de [a] a [b] que pasa por [p]. Las tangentes se dan como direcciones:
     * [ta] dirección de salida en a, [tp] dirección en p (sentido a→b), [tb] dirección de llegada a b.
     * Se usa para las curvas de tiro ("unir con una curva que toca un punto a X cm de la esquina").
     */
    fun through(a: Pt, ta: Pt, p: Pt, tp: Pt, b: Pt, tb: Pt): List<Seg> {
        val k1 = a.dist(p) / 3
        val k2 = p.dist(b) / 3
        val first = CubicSeg(a, a + ta.norm() * k1, p - tp.norm() * k1, p)
        val second = CubicSeg(p, p + tp.norm() * k2, b - tb.norm() * k2, b)
        return listOf(first, second)
    }
}

object Polyline {
    /** Convierte un contorno cerrado en una lista de puntos sin duplicados consecutivos. */
    fun closed(segs: List<Seg>, steps: Int = 24): List<Pt> {
        val out = ArrayList<Pt>()
        for (s in segs) {
            for (p in s.flatten(steps)) {
                if (out.isEmpty() || out.last().dist(p) > 1e-6) out.add(p)
            }
        }
        if (out.size > 1 && out.first().dist(out.last()) < 1e-6) out.removeAt(out.size - 1)
        return out
    }

    fun length(points: List<Pt>): Double = points.zipWithNext { a, b -> a.dist(b) }.sum()

    /** Área con signo (fórmula del polígono). Positiva = orientación "antihoraria" matemática. */
    fun signedArea(poly: List<Pt>): Double {
        var s = 0.0
        for (i in poly.indices) {
            val a = poly[i]
            val b = poly[(i + 1) % poly.size]
            s += a.x * b.y - b.x * a.y
        }
        return s / 2
    }

    /** Normal exterior unitaria del polígono en el vértice i. */
    fun outwardNormalAt(poly: List<Pt>, i: Int): Pt {
        val sign = if (signedArea(poly) > 0) 1.0 else -1.0
        val prev = poly[(i - 1 + poly.size) % poly.size]
        val next = poly[(i + 1) % poly.size]
        val e = (next - prev).norm()
        return Pt(e.y, -e.x) * sign
    }

    /** Normal exterior del lado más cercano a [p]. Sirve para marcar piquetes a media costura. */
    fun outwardNormalNear(poly: List<Pt>, p: Pt): Pt {
        val sign = if (signedArea(poly) > 0) 1.0 else -1.0
        var best = Pt(1.0, 0.0)
        var bd = Double.MAX_VALUE
        for (i in poly.indices) {
            val a = poly[i]
            val ab = poly[(i + 1) % poly.size] - a
            val t = ((p - a).dot(ab) / ab.dot(ab)).coerceIn(0.0, 1.0)
            val d = p.dist(a + ab * t)
            if (d < bd - 1e-9) { bd = d; val e = ab.norm(); best = Pt(e.y, -e.x) * sign }
        }
        return best
    }

    fun nearestIndex(poly: List<Pt>, p: Pt): Int {
        var best = 0
        var bd = Double.MAX_VALUE
        for (i in poly.indices) {
            val d = poly[i].dist(p)
            if (d < bd) { bd = d; best = i }
        }
        return best
    }

    /**
     * Desplaza un polígono cerrado hacia afuera una distancia [d] (margen de costura).
     * Uniones en inglete; si el inglete es muy largo (esquinas agudas) se corta en bisel.
     */
    fun offset(poly: List<Pt>, d: Double): List<Pt> {
        if (d <= 0.0) return poly
        return offset(poly, List(poly.size) { d })
    }

    /** Igual que el anterior, con un margen distinto por lado: [d] en i es el del lado i → i+1. */
    fun offset(poly: List<Pt>, d: List<Double>): List<Pt> {
        if (poly.size < 3 || d.all { it <= 0.0 }) return poly
        val sign = if (signedArea(poly) > 0) 1.0 else -1.0
        val n = poly.size
        val out = ArrayList<Pt>()
        for (i in 0 until n) {
            val p0 = poly[(i - 1 + n) % n]
            val p1 = poly[i]
            val p2 = poly[(i + 1) % n]
            val e1 = (p1 - p0).norm()
            val e2 = (p2 - p1).norm()
            val n1 = Pt(e1.y, -e1.x) * sign
            val n2 = Pt(e2.y, -e2.x) * sign
            val d1 = d[(i - 1 + n) % n]
            val d2 = d[i]
            val a1 = p0 + n1 * d1
            val b1 = p1 + n1 * d1
            val a2 = p1 + n2 * d2
            val b2 = p2 + n2 * d2
            val hit = intersect(a1, b1, a2, b2)
            if (hit == null) {
                out.add(b1)
                if (d1 != d2) out.add(a2)
            } else if (hit.dist(p1) > 3 * max(d1, d2)) {
                out.add(b1); out.add(a2)
            } else {
                out.add(hit)
            }
        }
        return out
    }

    /** Intersección de las rectas (infinitas) a1-b1 y a2-b2, o null si son paralelas. */
    fun intersect(a1: Pt, b1: Pt, a2: Pt, b2: Pt): Pt? {
        val d1 = b1 - a1
        val d2 = b2 - a2
        val den = d1.x * d2.y - d1.y * d2.x
        if (abs(den) < 1e-9) return null
        val t = ((a2.x - a1.x) * d2.y - (a2.y - a1.y) * d2.x) / den
        return a1 + d1 * t
    }
}
