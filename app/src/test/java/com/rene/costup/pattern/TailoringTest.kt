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
        MeasurementKey.SHIRT_LENGTH to 72.0, MeasurementKey.SLEEVE to 62.0, MeasurementKey.SKIRT_LENGTH to 60.0,
    )

    private val bodies = listOf(
        body(80.0, 98.0, 27.0, 106.0, 96.0, 44.0, 45.0),   // regular
        body(72.0, 102.0, 26.0, 104.0, 108.0, 44.0, 50.0), // atlético
        body(112.0, 110.0, 30.0, 104.0, 116.0, 47.0, 48.0),// robusto
        body(66.0, 86.0, 24.0, 96.0, 82.0, 40.0, 39.0),    // delgado
    )
    private val trousers = listOf(TrouserBlock.TwoPleats, TrouserBlock.OnePleat, TrouserBlock.Barrel)

    // Busto, cintura, cadera, tiro, largo, talle y hombros de mujer: regular, cuerpo de reloj, curvy y delgada.
    private val women = listOf(
        body(72.0, 98.0, 27.0, 104.0, 92.0, 41.0, 38.0),
        body(66.0, 104.0, 28.0, 102.0, 100.0, 41.0, 39.0) + mapOf(MeasurementKey.FRONT_LENGTH to 46.5, MeasurementKey.BUST_HEIGHT to 29.0, MeasurementKey.BUST_SPAN to 20.0),
        body(104.0, 120.0, 31.0, 104.0, 118.0, 43.0, 42.0),
        body(62.0, 86.0, 25.0, 98.0, 80.0, 38.5, 35.0),
    )
    private val womenTrousers = listOf(TrouserBlock.HighWaist, TrouserBlock.Palazzo, TrouserBlock.ShortWomen, TrouserBlock.Flared, TrouserBlock.Culotte)
    private val bodices = listOf(BodiceBlock.Shell, BodiceBlock.ShortSleeve, BodiceBlock.PuffSleeve, BodiceBlock.DressA, BodiceBlock.DressFitted)

    private val allTrousers = trousers + listOf(
        TrouserBlock.Straight, TrouserBlock.Elastic, TrouserBlock.Bermuda, TrouserBlock.ShortMen, TrouserBlock.Cargo, TrouserBlock.Jogger, TrouserBlock.Boxer,
    )
    private val vests = listOf(VestBlock.Classic, VestBlock.DoubleBreasted, VestBlock.Work)
    private val shirts = listOf(
        ShirtBlock.Tee, ShirtBlock.Polo, ShirtBlock.Cuban, ShirtBlock.Guayabera, ShirtBlock.Band, ShirtBlock.LongSleeve, ShirtBlock.Overshirt,
        ShirtBlock.Sweatshirt, ShirtBlock.Hoodie, ShirtBlock.Bomber,
    )

    private fun Piece.len(r: IntRange) = r.sumOf { outline[it].length() }

    @Test
    fun pantalon_costurasCasan() {
        for (m in bodies) for (b in allTrousers) {
            val (f, t) = b.draft(m).pieces
            assertEquals("${b.name}: costado", f.len(1..3), t.len(1..3), 0.05)
            assertEquals("${b.name}: entrepierna", f.len(5..6) - 0.5, t.len(5..6), 0.05)
        }
    }

    @Test
    fun pantalon_cinturaCerradaMideCinturaMasHolgura() {
        for (m in bodies) for (b in trousers + TrouserBlock.Straight + TrouserBlock.Bermuda + TrouserBlock.Cargo) {
            val (f, t, band) = b.draft(m).pieces
            val front = f.len(0..0) - f.pleats.sumOf { it.from.dist(it.to) }
            val back = t.len(0..0) - t.darts.sumOf { it.legA.dist(it.legB) }
            val w = m.getValue(MeasurementKey.WAIST) + TrouserBlock.WAIST_EASE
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
        for (m in bodies) for (v in vests) {
            val (f, e) = v.draft(m).pieces
            assertEquals("hombro", f.len(0..0), e.len(1..1), 0.01)
            assertEquals("costado", f.len(3..4), e.len(4..5), 0.05)
        }
    }

    @Test
    fun chaleco_holguraEnPechoYCintura() {
        for (m in bodies) for (v in vests) {
            val (f, e) = v.draft(m).pieces
            val chest = 2 * (f.points.getValue("side").x + e.points.getValue("side").x)
            assertEquals(m.getValue(MeasurementKey.CHEST) + v.chestEase, chest, 0.01)
            fun darts(p: Piece) = p.darts.firstOrNull()?.let { it.legA.dist(it.legB) } ?: 0.0
            val waist = 2 * (f.points.getValue("sideWaist").x - darts(f) + e.points.getValue("sideWaist").x - e.points.getValue("cbWaist").x - darts(e))
            val target = m.getValue(MeasurementKey.WAIST) + v.waistEase
            if (v.fitted) assertEquals(target, waist, 0.01) else assertTrue("${v.name}: cintura $waist", waist >= target - 0.01)
        }
    }

    @Test
    fun todasLasPiezas_cerradasYSinCruzarse() {
        for (g in Gender.entries) for (m in if (g == Gender.MEN) bodies else women) for (b in PatternRegistry.of(g).filter { it !== AldrichTrouserBlock }) for (p in b.draft(m).pieces) {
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
    fun lineaDeCorte_noSeCruzaAlAgregarMargen() {
        for (g in Gender.entries) for (m in if (g == Gender.MEN) bodies else women) for (b in PatternRegistry.of(g).filter { it !== AldrichTrouserBlock }) for (p in b.draft(m).pieces) {
            val poly = RenderPrep.prepare(p, 1.5).cutLine
            for (i in poly.indices) for (j in i + 2 until poly.size) {
                if (i == 0 && j == poly.size - 1) continue
                assertTrue("${b.name}/${p.name}: el corte se cruza en ${poly[i]}", !cross(poly[i], poly[i + 1], poly[j], poly[(j + 1) % poly.size]))
            }
        }
    }

    @Test
    fun bajo_llevaCuatroCentimetrosDeMargen() {
        val p = TrouserBlock.TwoPleats.draft(bodies[0]).pieces[0]
        val r = RenderPrep.prepare(p, 1.5)
        assertEquals(4.0, Bounds.of(r.cutLine).maxY - Bounds.of(r.sewLine).maxY, 0.01)
        assertEquals(1.5, Bounds.of(r.sewLine).minY - Bounds.of(r.cutLine).minY, 0.01)
    }

    @Test
    fun acomodoEnColumnas_noEncimaPiezas() {
        for (b in PatternRegistry.all.filter { it !== AldrichTrouserBlock }) {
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

    @Test
    fun resorte_pasaPorLaCaderaYCasaConLaPretina() {
        for (m in bodies) {
            val (f, t, band) = TrouserBlock.Elastic.draft(m).pieces
            val open = 2 * (f.len(0..0) + t.len(0..0))
            assertTrue("abertura $open", open >= m.getValue(MeasurementKey.HIP))
            assertEquals(open / 2, band.len(1..1), 0.05)
        }
    }

    @Test
    fun bermuda_terminaArribaDeLaRodillaYNoPideBajo() {
        for (m in bodies) {
            val (f, _) = TrouserBlock.Bermuda.draft(m - MeasurementKey.HEM).pieces
            val knee = TrouserBlock.TwoPleats.draft(m).pieces[0].points.getValue("kneeIn").y
            assertEquals(knee - 4.0, f.points.getValue("hemIn").y, 0.01)
        }
    }

    @Test
    fun camisas_laMangaCasaConLaSisa() {
        for (m in bodies) for (b in shirts) {
            val p = b.draft(m).pieces
            val front = p.first { it.name == "Delantero" }.len(1..2)
            val back = p.first { it.name == "Espalda" }.len(1..2) + (p.firstOrNull { it.name == "Canesú" }?.len(1..1) ?: 0.0)
            val sleeve = p.first { it.name == "Manga" }
            assertEquals("${b.name}: copa", front + back + b.capEase, sleeve.len(0..1), 0.1)
            assertEquals("${b.name}: costura de manga", sleeve.len(2..2), sleeve.len(4..4), 0.2)
            assertTrue("${b.name}: ancho de manga", sleeve.len(0..1) > 0 && sleeve.points.getValue("under").x - sleeve.points.getValue("underB").x >= m.getValue(MeasurementKey.CHEST) / 3 + 4.0 - 0.01)
        }
    }

    @Test
    fun camisas_hombrosCostadosYPechoCasan() {
        for (m in bodies) for (b in shirts) {
            val p = b.draft(m).pieces
            val f = p.first { it.name == "Delantero" }
            val e = p.first { it.name == "Espalda" }
            val shoulder = (p.firstOrNull { it.name == "Canesú" } ?: e).len(0..0)
            assertEquals("${b.name}: hombro", f.len(0..0), shoulder, 0.01)
            assertEquals("${b.name}: costado", f.len(3..3), e.len(3..3), 0.01)
            assertEquals(m.getValue(MeasurementKey.CHEST) + b.ease, 2 * (f.points.getValue("side").x + e.points.getValue("side").x), 0.01)
        }
    }

    @Test
    fun camisas_elCuelloCasaConElEscote() {
        for (m in bodies) for (b in listOf(ShirtBlock.Cuban, ShirtBlock.LongSleeve)) {
            val p = b.draft(m).pieces
            val neck = p.first { it.name == "Delantero" }.outline.last().length() + p.first { it.name == "Canesú" }.outline.last().length()
            if (b == ShirtBlock.Cuban) assertEquals(neck, p.first { it.name == "Cuello" }.len(0..0), 0.05)
            else {
                val stand = p.first { it.name == "Tirilla" }
                assertEquals(neck + 1.75, stand.len(0..0), 0.05)
                assertEquals(stand.len(2..2), p.first { it.name == "Cuello" }.len(0..0), 0.05)
            }
        }
    }

    @Test
    fun orillaAlDoblez_noLlevaMargen() {
        for (b in shirts) for (p in b.draft(bodies[0]).pieces.filter { it.onFold }) {
            val r = RenderPrep.prepare(p, 1.5)
            assertEquals("${b.name}/${p.name}", Bounds.of(r.sewLine).minX, Bounds.of(r.cutLine).minX, 0.01)
        }
    }

    @Test
    fun galeria_tieneSeccionesSinRepetidos() {
        assertEquals(PatternRegistry.all.size, PatternRegistry.all.map { it.id }.toSet().size)
        for (g in Gender.entries) {
            assertTrue(PatternRegistry.of(g).size >= 10)
            assertEquals(PatternRegistry.of(g).size, PatternRegistry.of(g).map { it.name }.toSet().size)
        }
        assertTrue(PatternRegistry.types(Gender.MEN).none { it == GarmentType.SKIRTS || it == GarmentType.DRESSES })
    }

    @Test
    fun mujer_pantalonesCasan() {
        for (m in women) for (b in womenTrousers) {
            val (f, t, band) = b.draft(m).pieces
            assertEquals("${b.name}: costado", f.len(1..3), t.len(1..3), 0.05)
            assertEquals("${b.name}: entrepierna", f.len(5..6) - 0.5, t.len(5..6), 0.05)
            val open = f.len(0..0) - f.pleats.sumOf { it.from.dist(it.to) } + t.len(0..0) - (f.darts + t.darts).sumOf { it.legA.dist(it.legB) }
            assertEquals("${b.name}: pretina", open, band.points.getValue("cb").y - band.points.getValue("cf").y, 0.05)
            if (b in listOf(TrouserBlock.HighWaist, TrouserBlock.Flared, TrouserBlock.Culotte)) assertEquals(m.getValue(MeasurementKey.WAIST) + 2.0, 2 * open, 0.05)
        }
    }

    @Test
    fun faldas_cinturaCaderaYCostadosCasan() {
        for (m in women) for (b in listOf(SkirtBlock.ALine, SkirtBlock.Pencil)) {
            val (f, t, band) = b.draft(m).pieces
            val closed = 2 * (f.len(0..0) + t.len(0..0) - (f.darts + t.darts).sumOf { it.legA.dist(it.legB) })
            assertEquals("${b.name}: cintura", m.getValue(MeasurementKey.WAIST) + SkirtBlock.WAIST_EASE, closed, 0.05)
            assertEquals("${b.name}: pretina", closed / 2, band.points.getValue("cb").y, 0.05)
            assertEquals("${b.name}: cadera", m.getValue(MeasurementKey.HIP) + SkirtBlock.HIP_EASE, 2 * (f.points.getValue("hip").x + t.points.getValue("hip").x), 0.01)
            assertEquals("${b.name}: costado", f.len(1..2), t.len(1..2), 0.25)
        }
    }

    @Test
    fun mediaCampana_laCinturaMideLoQueLaPretina() {
        for (m in women) {
            val (p, band) = SkirtBlock.Circle.draft(m).pieces
            assertEquals(band.points.getValue("cb").y, 2 * p.len(0..0), 0.1)
            assertEquals(60.0 - SkirtBlock.BAND, p.len(1..1), 0.01)
        }
    }

    @Test
    fun olanes_cadaUnoEsMasAnchoYSumanElLargo() {
        for (m in women) {
            val p = SkirtBlock.Tiered.draft(m).pieces
            assertTrue(p.zipWithNext().all { (a, b) -> b.len(0..0) > a.len(0..0) * 1.3 })
            assertTrue(4 * p[0].len(0..0) >= m.getValue(MeasurementKey.HIP) + 8)
            assertEquals(60.0, p.sumOf { it.len(1..1) }, 0.01)
        }
    }

    @Test
    fun blusasYVestidos_costurasCasanConLaPinzaCerrada() {
        for (m in women) for (b in bodices) {
            val p = b.draft(m).pieces
            val f = p.first { it.name == "Delantero" }; val e = p.first { it.name == "Espalda" }
            assertEquals("${b.name}: hombro", f.len(0..0), e.len(0..0), 0.01)
            val n = f.outline.size; val k = e.outline.size
            // delantero: hombro, sisa ×2, tramo, pinza, costado…, bajo, centro, escote
            assertEquals("${b.name}: costado", e.len(3..k - 4), f.len(3..3) + f.len(5..n - 4), 0.1)
            assertEquals("${b.name}: busto", m.getValue(MeasurementKey.CHEST) + b.ease, 2 * (f.points.getValue("side").x + e.points.getValue("side").x), 0.01)
            assertTrue("${b.name}: cadera", 2 * (f.points.getValue("hip").x + e.points.getValue("hip").x) >= m.getValue(MeasurementKey.HIP) + 4.99)
            p.firstOrNull { it.name == "Manga" }?.takeIf { b.arm == BodiceBlock.Arm.SHORT }?.let { s ->
                assertEquals("${b.name}: copa", f.len(1..2) + e.len(1..2) + b.capEase, s.len(0..1), 0.1)
            }
        }
    }

    @Test
    fun vestidoEntallado_cinturaConHolguraDeclarada() {
        for (m in women) {
            val (f, e) = BodiceBlock.DressFitted.draft(m).pieces
            fun dart(p: Piece, i: Int) = p.darts.getOrNull(i)?.let { it.legA.dist(it.legB) } ?: 0.0
            val w = 2 * (f.points.getValue("waist").x + e.points.getValue("waist").x - dart(f, 1) - dart(e, 0))
            assertEquals(m.getValue(MeasurementKey.WAIST) + BodiceBlock.WAIST_EASE, w, 0.01)
        }
    }

    @Test
    fun pinzaDeBusto_apuntaAlBustoSinLlegar() {
        for (m in women) for (b in bodices) {
            val f = b.draft(m).pieces.first()
            val d = f.darts.first(); val bp = f.points.getValue("bust")
            assertEquals(2.5, d.apex.dist(bp), 0.01)
            assertTrue("${b.name}: pinza corta", d.legA.x - d.apex.x > 4.0)
        }
    }

    @Test
    fun kimono_delanteroYEspaldaCasan() {
        for (m in women) {
            val (f, e) = KimonoBlock.draft(m).pieces
            assertEquals(f.len(0..3), e.len(0..3), 0.001)
            val neck = 2 * (f.outline.last().length() + e.outline.last().length())
            assertTrue("escote $neck", neck >= 58.0)
        }
    }
}
