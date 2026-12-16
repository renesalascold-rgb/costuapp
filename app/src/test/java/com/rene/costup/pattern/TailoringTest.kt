package com.rene.costup.pattern

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** Pantalones con pinzas y chaleco: las costuras deben casar y la holgura ser la declarada. */
class TailoringTest {

    private fun body(waist: Double, hip: Double, rise: Double, out: Double, chest: Double, back: Double, sh: Double): Measurements = mapOf(
        MeasurementKey.WAIST to waist, MeasurementKey.HIP to hip, MeasurementKey.BODY_RISE to rise,
        MeasurementKey.OUTSIDE_LEG to out, MeasurementKey.HEM to 52.0,
        MeasurementKey.CHEST to chest, MeasurementKey.BACK_LENGTH to back, MeasurementKey.SHOULDERS to sh,
    )

    private val bodies = listOf(
        body(80.0, 98.0, 27.0, 106.0, 96.0, 44.0, 45.0),   // regular
        body(72.0, 102.0, 26.0, 104.0, 108.0, 44.0, 50.0), // atlético
        body(112.0, 110.0, 30.0, 104.0, 116.0, 47.0, 48.0),// robusto
        body(66.0, 86.0, 24.0, 96.0, 82.0, 40.0, 39.0),    // delgado
    )
    private val trousers = listOf(PleatedTrouserBlock.TwoPleats, PleatedTrouserBlock.OnePleat, PleatedTrouserBlock.Barrel)

    private fun Piece.len(r: IntRange) = r.sumOf { outline[it].length() }

    @Test
    fun pantalon_costurasCasan() {
        for (m in bodies) for (b in trousers) {
            val (f, t) = b.draft(m).pieces
            assertEquals("${b.name}: costado", f.len(1..3), t.len(1..3), 0.05)
            assertEquals("${b.name}: entrepierna", f.len(5..6) - 0.5, t.len(5..6), 0.05)
        }
    }

    @Test
    fun pantalon_cinturaCerradaMideCinturaMasHolgura() {
        for (m in bodies) for (b in trousers) {
            val (f, t, band) = b.draft(m).pieces
            val front = f.len(0..0) - f.pleats.sumOf { it.from.dist(it.to) }
            val back = t.len(0..0) - t.darts.sumOf { it.legA.dist(it.legB) }
            val w = m.getValue(MeasurementKey.WAIST) + PleatedTrouserBlock.WAIST_EASE
            assertEquals(b.name, w, 2 * (front + back), 0.05)
            assertEquals("pretina", w / 2, band.points.getValue("cb").y - band.points.getValue("cf").y, 0.01)
        }
    }

    @Test
    fun pantalon_bajoMideLoPedido() {
        for (m in bodies) for (b in trousers) {
            val (f, t) = b.draft(m).pieces
            assertEquals(52.0, f.len(4..4) + t.len(4..4), 0.01)
        }
    }

    @Test
    fun pantalon_caderaTieneHolguraRazonable() {
        for (m in bodies) for (b in trousers) {
            val (f, t) = b.draft(m).pieces
            val c = 2 * (f.points.getValue("sideHip").x - f.points.getValue("cfHip").x + t.points.getValue("sideHip").x - t.points.getValue("cbHip").x)
            val ease = c - m.getValue(MeasurementKey.HIP)
            assertTrue("${b.name}: holgura $ease", ease in 6.0..16.0)
        }
    }

    @Test
    fun chaleco_hombrosYCostadosCasan() {
        for (m in bodies) {
            val (f, e) = VestBlock.draft(m).pieces
            assertEquals("hombro", f.len(0..0), e.len(1..1), 0.01)
            assertEquals("costado", f.len(3..4), e.len(4..5), 0.05)
        }
    }

    @Test
    fun chaleco_holguraEnPechoYCintura() {
        for (m in bodies) {
            val (f, e) = VestBlock.draft(m).pieces
            val chest = 2 * (f.points.getValue("side").x + e.points.getValue("side").x)
            assertEquals(m.getValue(MeasurementKey.CHEST) + VestBlock.CHEST_EASE, chest, 0.01)
            fun darts(p: Piece) = p.darts.firstOrNull()?.let { it.legA.dist(it.legB) } ?: 0.0
            val waist = 2 * (f.points.getValue("sideWaist").x - darts(f) + e.points.getValue("sideWaist").x - e.points.getValue("cbWaist").x - darts(e))
            assertEquals(m.getValue(MeasurementKey.WAIST) + VestBlock.WAIST_EASE, waist, 0.01)
        }
    }

    @Test
    fun todasLasPiezas_cerradasYSinCruzarse() {
        for (m in bodies) for (b in trousers + VestBlock) for (p in b.draft(m).pieces) {
            for (i in p.outline.indices) {
                assertTrue("${b.name}/${p.name}: segmento $i abierto", p.outline[i].end.dist(p.outline[(i + 1) % p.outline.size].start) < 1e-6)
            }
            val poly = Polyline.closed(p.outline)
            for (i in poly.indices) for (j in i + 2 until poly.size) {
                if (i == 0 && j == poly.size - 1) continue
                assertTrue("${b.name}/${p.name}: el contorno se cruza", !cross(poly[i], poly[i + 1], poly[j], poly[(j + 1) % poly.size]))
            }
        }
    }

    private fun cross(a: Pt, b: Pt, c: Pt, d: Pt): Boolean {
        fun s(p: Pt, q: Pt, r: Pt) = (q.x - p.x) * (r.y - p.y) - (q.y - p.y) * (r.x - p.x)
        return s(a, b, c) * s(a, b, d) < -1e-9 && s(c, d, a) * s(c, d, b) < -1e-9
    }

    @Test
    fun bajo_llevaCuatroCentimetrosDeMargen() {
        val p = PleatedTrouserBlock.TwoPleats.draft(bodies[0]).pieces[0]
        val r = RenderPrep.prepare(p, 1.5)
        assertEquals(4.0, Bounds.of(r.cutLine).maxY - Bounds.of(r.sewLine).maxY, 0.01)
        assertEquals(1.5, Bounds.of(r.sewLine).minY - Bounds.of(r.cutLine).minY, 0.01)
    }

    @Test
    fun acomodoEnColumnas_noEncimaPiezas() {
        for (b in trousers + VestBlock) {
            val a = RenderPrep.arrangeColumns(b.draft(bodies[0]).pieces.map { RenderPrep.prepare(it, 1.5) })
            for (i in a.indices) for (j in i + 1 until a.size) {
                val p = a[i].bounds; val q = a[j].bounds
                assertTrue(p.maxX <= q.minX + 1e-6 || q.maxX <= p.minX + 1e-6 || p.maxY <= q.minY + 1e-6 || q.maxY <= p.minY + 1e-6)
            }
        }
    }

    @Test
    fun revision_detectaTiroQueNoCuadra() {
        val bad = mapOf(MeasurementKey.OUTSIDE_LEG to 106.0, MeasurementKey.INSIDE_LEG to 80.0, MeasurementKey.BODY_RISE to 35.0)
        assertTrue(MeasurementReview.review(bad).any { !it.ok })
        assertTrue(MeasurementReview.review(bad + (MeasurementKey.BODY_RISE to 27.0)).all { it.ok })
    }
}
