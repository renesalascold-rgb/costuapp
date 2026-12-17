package com.rene.costup.pattern

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File
import kotlin.math.PI

/** Moldes nuevos de mujer y de hombre: cada costura debe medir lo mismo en las dos piezas que une. */
class CatalogoTest {

    private fun woman(bust: Double, waist: Double, hip: Double, talle: Double, shoulders: Double, length: Double = 62.0) = mapOf(
        MeasurementKey.CHEST to bust, MeasurementKey.WAIST to waist, MeasurementKey.HIP to hip, MeasurementKey.BACK_LENGTH to talle,
        MeasurementKey.SHOULDERS to shoulders, MeasurementKey.SKIRT_LENGTH to length, MeasurementKey.SLEEVE to 58.0,
    )

    private val women = listOf(
        woman(92.0, 72.0, 98.0, 41.0, 38.0),
        woman(100.0, 66.0, 104.0, 41.0, 39.0) + mapOf(MeasurementKey.FRONT_LENGTH to 46.5, MeasurementKey.BUST_HEIGHT to 29.0, MeasurementKey.BUST_SPAN to 20.0),
        woman(118.0, 104.0, 120.0, 43.0, 42.0, 70.0),
        woman(80.0, 62.0, 86.0, 38.5, 35.0, 45.0),
        woman(96.0, 98.0, 96.0, 40.0, 38.0) + mapOf(MeasurementKey.NECK to 37.0, MeasurementKey.ARM to 31.0, MeasurementKey.WAIST_TO_HIP to 21.0),
    )
    private val men = listOf(
        mapOf(MeasurementKey.CHEST to 96.0, MeasurementKey.SHOULDERS to 45.0, MeasurementKey.SHIRT_LENGTH to 72.0, MeasurementKey.SLEEVE to 62.0),
        mapOf(MeasurementKey.CHEST to 116.0, MeasurementKey.SHOULDERS to 48.0, MeasurementKey.SHIRT_LENGTH to 74.0, MeasurementKey.SLEEVE to 63.0, MeasurementKey.WAIST to 112.0, MeasurementKey.HIP to 110.0),
        mapOf(MeasurementKey.CHEST to 82.0, MeasurementKey.SHOULDERS to 39.0, MeasurementKey.SHIRT_LENGTH to 66.0, MeasurementKey.SLEEVE to 58.0, MeasurementKey.ARM to 26.0, MeasurementKey.NECK to 35.0),
    )

    private val waisted = listOf(WaistBlock.Wrap, WaistBlock.Flare, WaistBlock.Puff, WaistBlock.WrapTop, WaistBlock.Peplum)

    private fun Piece.len(r: IntRange) = r.sumOf { outline[it].length() }
    private fun DraftResult.piece(name: String) = pieces.first { it.name == name }
    private fun DraftResult.starting(name: String) = pieces.first { it.name.startsWith(name) }
    private val Dart.width get() = legA.dist(legB)
    private fun Measurements.waist() = getValue(MeasurementKey.WAIST)
    private fun Measurements.hip() = getValue(MeasurementKey.HIP)
    private fun Measurements.bust() = getValue(MeasurementKey.CHEST)

    /** Costado del delantero con la pinza de busto cerrada: del 3 en adelante, sin la boca de la pinza (4). */
    private fun frontSide(p: Piece, last: Int) = p.len(3..3) + p.len(5..last)

    @Test
    fun corteEnLaCintura_cuerpoYFaldaMidenLoMismo() {
        for (m in women) for (b in waisted) {
            val r = b.draft(m)
            val f = r.piece("Delantero"); val e = r.piece("Espalda")
            // delantero: hombro, sisa ×2, tramo, pinza, costado, cintura, cruce o doblez
            assertEquals("${b.name}: hombro", f.len(0..0), e.len(0..0), 0.01)
            assertEquals("${b.name}: costado", e.len(3..3), frontSide(f, 5), 0.1)
            val waistF = f.len(6..6) - (f.darts.getOrNull(1)?.width ?: 0.0) + if (b.wrap) f.len(7..7) else 0.0
            val waistB = e.len(4..4) - (e.darts.firstOrNull()?.width ?: 0.0)
            val cross = if (b.wrap) -f.points.getValue("edge").x else 0.0
            assertEquals("${b.name}: cintura", m.waist() + WaistBlock.WAIST_EASE, 2 * (waistF - cross + waistB), 0.25)
            val down = r.pieces.filter { it.name.endsWith("delantera") || it.name.endsWith("delantero") || it.name.endsWith("trasera") || it.name.endsWith("trasero") }
            assertEquals(2, down.size)
            fun top(p: Piece, cross: Double) = p.len(0..0) - p.darts.sumOf { it.width } + if (p.outline.size > 5) cross else 0.0
            if (b == WaistBlock.Puff) {
                assertTrue("fruncido", down[0].len(0..0) > waistF * 1.6 && 4 * down[1].len(0..0) > m.hip())
            } else {
                assertEquals("${b.name}: falda delantera", waistF, top(down[0], cross), 0.15)
                assertEquals("${b.name}: falda trasera", waistB, top(down[1], 0.0), 0.15)
            }
        }
    }

    @Test
    fun cruzados_elEscoteTapaElBusto() {
        for (m in women) for (b in listOf(WaistBlock.Wrap, WaistBlock.WrapTop)) {
            val f = b.draft(m).piece("Delantero")
            val edge = f.outline.last().flatten(60)
            val y = edge.zipWithNext().first { (p, q) -> p.x <= 0 && q.x > 0 }.first.y
            assertTrue("${b.name}: el cruce baja a $y y el busto está en ${f.points.getValue("bust").y}", y < f.points.getValue("bust").y - 3.0)
        }
    }

    @Test
    fun mangas_losPiquetesQuedanALaMismaDistanciaDeLaAxila() {
        val withSleeves = listOf(BodiceBlock.ShortSleeve, BodiceBlock.PuffSleeve, WaistBlock.Wrap, WaistBlock.Puff, ButtonBlock.Shirt, ButtonBlock.ShirtDress, TierBlock)
        for (m in women) for (b in withSleeves) check(b, b.draft(m))
        for (m in men) for (b in PatternRegistry.of(Gender.MEN).filterIsInstance<ShirtBlock>()) if (b != ShirtBlock.Tank) check(b, b.draft(m))
    }

    private fun check(b: PatternBlock, r: DraftResult) {
        val s = r.piece("Manga"); val f = r.piece("Delantero"); val e = r.piece("Espalda")
        fun fromArm(cap: Seg, notch: Pt): Double {
            val pts = cap.flatten(200)
            val i = pts.indices.minBy { pts[it].dist(notch) }
            return pts.take(i + 1).zipWithNext { p, q -> p.dist(q) }.sum()
        }
        val capB = s.outline[0]; val capF = Parts.reversed(s.outline[1])
        assertEquals("${b.name}: piquete delantero", f.outline[2].length(), fromArm(capF, s.points.getValue("notchF")), 0.15)
        assertEquals("${b.name}: piquete trasero", e.outline[2].length(), fromArm(capB, s.points.getValue("notchB")), 0.15)
    }

    @Test
    fun mangaGlobo_seFrunceArribaYCabeElBrazo() {
        for (m in women) for (b in listOf(BodiceBlock.PuffSleeve, WaistBlock.Puff, TierBlock)) {
            val r = b.draft(m)
            val cap = r.piece("Manga").len(0..1)
            val hole = r.piece("Delantero").len(1..2) + r.piece("Espalda").len(1..2)
            assertTrue("${b.name}: ${cap / hole}", cap / hole in 1.18..1.7)
        }
    }

    @Test
    fun camisasDeMujer_casanYUnBotonQuedaEnElBusto() {
        for (m in women) for (b in listOf(ButtonBlock.Shirt, ButtonBlock.ShirtDress)) {
            val r = b.draft(m)
            val f = r.piece("Delantero"); val e = r.piece("Espalda")
            val sides = if (b == ButtonBlock.Shirt) 3 else 1
            assertEquals("${b.name}: hombro", f.len(0..0), e.len(0..0), 0.01)
            assertEquals("${b.name}: costado", e.len(3..2 + sides), frontSide(f, 4 + sides), 0.1)
            assertEquals("${b.name}: copa", f.len(1..2) + e.len(1..2) + b.capEase, r.piece("Manga").len(0..1), 0.1)
            val neck = f.outline.last().length() + e.outline.last().length()
            val stand = r.piece("Tirilla")
            assertEquals("${b.name}: tirilla", neck + Parts.STAND, stand.len(0..0), 0.05)
            assertEquals("${b.name}: cuello", stand.len(2..2), r.piece("Cuello").len(0..0), 0.05)
            val bust = f.points.getValue("bust").y
            val buttons = f.marks.filter { it.label != "Busto" }.map { it.at.y }
            assertTrue("${b.name}: botón en el busto", buttons.any { kotlin.math.abs(it - bust) < 0.01 })
            assertTrue("${b.name}: botones parejos", buttons.zipWithNext { p, q -> q - p }.let { it.max() - it.min() < 0.01 && it.first() in 5.0..12.5 })
        }
    }

    @Test
    fun tirantes_costadosCasanYPasaElBusto() {
        for (m in women) for (b in listOf(SlipBlock.Top, SlipBlock.Dress)) {
            val (f, e) = b.draft(m).pieces
            // delantero: sisa, tramo, pinza, costado ×3, bajo…
            assertEquals("${b.name}: costado", e.len(1..3), f.len(1..1) + f.len(3..5), 0.1)
            val waist = 2 * (f.points.getValue("waist").x + e.points.getValue("waist").x)
            assertTrue("${b.name}: cintura $waist", waist >= m.waist() + 13.9 && waist >= m.bust() - 5.01)
            assertTrue("${b.name}: cadera", 2 * (f.points.getValue("hip").x + e.points.getValue("hip").x) >= m.hip() + 4.99)
            assertTrue("${b.name}: el tirante sale arriba del busto", f.points.getValue("strap").y < f.points.getValue("bust").y - 9.0)
        }
    }

    @Test
    fun chalecoDeMujer_costurasYHolgura() {
        for (m in women) {
            val (f, e) = WomenVestBlock.draft(m).pieces
            assertEquals("hombro", f.len(0..0), e.len(0..0), 0.01)
            assertEquals("costado", e.len(3..4), frontSide(f, 6), 0.1)
            fun dart(p: Piece, i: Int) = p.darts.getOrNull(i)?.width ?: 0.0
            val waist = 2 * (f.points.getValue("waist").x + e.points.getValue("waist").x - dart(f, 1) - dart(e, 0))
            assertEquals(m.waist() + WomenVestBlock.WAIST_EASE, waist, 0.01)
            assertTrue("el escote no baja del busto", f.points.getValue("break").y < f.points.getValue("bust").y)
        }
    }

    @Test
    fun campesina_elRaglanCasaConLaManga() {
        for (m in women) for (b in listOf(PeasantBlock.Blouse, PeasantBlock.Dress)) {
            val (f, e, s) = b.draft(m).pieces
            assertEquals(f.len(1..1), s.len(1..1), 0.001); assertEquals(e.len(1..1), s.len(1..1), 0.001)
            assertEquals("${b.name}: costado", f.len(2..2), e.len(2..2), 0.001)
            assertTrue("${b.name}: cadera", 4 * f.points.getValue("under").x >= m.hip() + 11.9)
            assertTrue("${b.name}: manga", 2 * s.points.getValue("under").x >= m.bust() * 0.31 + 13.9 || m.containsKey(MeasurementKey.ARM))
        }
    }

    @Test
    fun vestidoDeOlanes_casaYCadaOlanEsMasAncho() {
        for (m in women) {
            val r = TierBlock.draft(m)
            val f = r.piece("Delantero"); val e = r.piece("Espalda")
            assertEquals("costado", e.len(3..3), frontSide(f, 5), 0.1)
            val tiers = r.pieces.filter { it.name.startsWith("Olán") }
            assertEquals(3, tiers.size)
            assertTrue(tiers.zipWithNext().all { (a, b) -> b.len(0..0) > a.len(0..0) * 1.1 })
            assertTrue("cabe en tela de 150", tiers.all { it.len(0..0) <= 70.01 })
            assertTrue("frunce", 2 * tiers[0].len(0..0) > 1.4 * (f.points.getValue("cut").x + e.points.getValue("cut").x))
        }
    }

    @Test
    fun faldasNuevas_laCinturaCasaConLaPretina() {
        for (m in women) {
            val total = m.waist() + SkirtBlock.WAIST_EASE
            val (wf, wb, band) = SkirtBlock.Wrap.draft(m).pieces
            val cross = -wf.outline[4].end.x
            assertEquals("cruzada", total, 2 * (wf.len(0..0) + wb.len(0..0) - (wf.darts + wb.darts).sumOf { it.width }), 0.1)
            assertEquals("pretina cruzada", total + 2 * cross, 2 * band.points.getValue("cf").y, 0.1)
            assertTrue("cruza bastante", cross > total / 4 * 0.7)

            val (full, fullBand) = SkirtBlock.FullCircle.draft(m).pieces
            assertEquals("campana", fullBand.points.getValue("cb").y, 2 * full.len(0..0), 0.1)
            assertEquals("campana: cuarto de círculo", PI / 2, kotlin.math.atan2(full.points.getValue("waist").x, full.points.getValue("waist").y), 1e-6)

            val (pl, plBand) = SkirtBlock.Pleated.draft(m).pieces
            assertEquals("tableada", plBand.points.getValue("cb").y / 2, pl.len(0..0) - pl.pleats.sumOf { it.from.dist(it.to) }, 0.05)
            assertTrue("tableada: cadera", 4 * pl.points.getValue("hip").x >= m.hip() + 3.99)
            assertTrue("tableada: cabe en 150", 2 * pl.len(0..0) < 148)

            val (g, gBand) = SkirtBlock.Gored.draft(m).pieces
            assertEquals("sirena: cintura", 2 * gBand.points.getValue("cb").y, 6 * g.len(0..0), 0.4)
            assertEquals("sirena: cadera", m.hip() + SkirtBlock.HIP_EASE, 12 * g.points.getValue("hip").x, 0.01)
            assertEquals("sirena: lados iguales", g.len(1..3), g.len(5..7), 1e-6)

            val bias = SkirtBlock.Bias.draft(m).pieces.single()
            assertTrue("satinada: pasa la cadera", 4 * bias.points.getValue("waist").x >= m.hip() - 1.0)
            assertTrue(bias.bias && bias.onFold)
        }
    }

    @Test
    fun kimonoAbierto_costadosYBandaCasan() {
        for (m in women) {
            val (f, e, band) = RobeBlock.draft(m).pieces
            assertEquals(f.len(0..3), e.len(0..3), 0.001)
            assertEquals("banda", f.outline.last().length() + e.outline.last().length(), band.len(1..1), 0.01)
        }
    }

    @Test
    fun hombre_cuellosYCapuchaCasanConElEscote() {
        for (m in men) {
            fun neck(r: DraftResult) = r.piece("Delantero").outline.last().length() + (r.pieces.firstOrNull { it.name == "Canesú" } ?: r.piece("Espalda")).outline.last().length()
            val hood = ShirtBlock.Hoodie.draft(m)
            assertEquals("capucha", neck(hood), hood.piece("Capucha").len(0..0), 0.05)
            for (b in listOf(ShirtBlock.Cuban, ShirtBlock.Guayabera, ShirtBlock.Overshirt)) b.draft(m).let { assertEquals(b.name, neck(it), it.piece("Cuello").len(0..0), 0.05) }
            ShirtBlock.Band.draft(m).let { assertEquals("mao", neck(it) + Parts.STAND, it.piece("Cuello mao").len(0..0), 0.05) }
            for (b in listOf(ShirtBlock.Tee, ShirtBlock.Sweatshirt, ShirtBlock.Bomber)) b.draft(m).let {
                assertTrue("${b.name}: el rib estira", it.starting("Cuello de rib").len(1..1) / (2 * neck(it)) in 0.8..0.9)
            }
            ShirtBlock.Tank.draft(m).let { r ->
                assertEquals("hombro", r.piece("Delantero").len(0..0), r.piece("Espalda").len(0..0), 0.01)
                assertTrue("la cabeza pasa", 2 * neck(r) > 55)
                assertTrue(r.pieces.none { it.name == "Manga" })
            }
        }
    }

    @Test
    fun tiras_noSeImprimenPeroSiCuentanEnLaTela() {
        for (b in PatternRegistry.all) {
            val m = if (b.gender == Gender.WOMEN) women[0] + trouserExtras else men[0] + trouserExtras
            val all = b.draft(m).pieces.map { RenderPrep.prepare(it, 1.5) }
            val print = RenderPrep.printable(all)
            if (b != SkirtBlock.Tiered) assertTrue("${b.name}: debe haber algo que imprimir", print.isNotEmpty())
            for (p in all.filter { it.strip }) assertTrue("${b.name}/${p.name}", p.stripSize.first > 2.0 && p.stripSize.second > 2.0 && p !in print)
            for (f in Fabric.entries) {
                val pairs = all.mapNotNull { p -> p.cuts[f]?.let { p to if (p.onFold) it * 2 else it } }
                if (pairs.isEmpty()) continue
                val r = FabricCalculator.estimate(pairs, 150.0, 10.0)
                assertTrue("${b.name}/${f.label}: ${r.lengthCm}", r.fits && r.lengthCm in 15.0..420.0)
            }
        }
    }

    @Test
    fun cuerpoDeEjemplo_trazaTodosLosDisenos() {
        for (b in PatternRegistry.all) {
            val r = b.draft(SampleBody.of(b.gender))
            assertTrue(b.name, r.pieces.isNotEmpty())
            // Las tiras al doblez se anuncian ya abiertas: es lo que se mide con la regla.
            for (p in r.pieces.filter { it.strip && it.onFold }.map { RenderPrep.prepare(it, 1.5) }) assertEquals(2 * p.bounds.width, p.stripSize.first, 1e-9)
        }
    }

    @Test
    fun vistaPrevia_todasLasPiezasSinEncimarse() {
        for (b in PatternRegistry.all) {
            val paper = RenderPrep.printable(b.draft(SampleBody.of(b.gender)).pieces.map { RenderPrep.prepare(it, 1.5) })
            if (paper.isEmpty()) continue
            val out = RenderPrep.arrangeFor(paper, 1.0)
            assertEquals(paper.map { it.name }.sorted(), out.map { it.name }.sorted())
            for (i in out.indices) for (j in 0 until i) {
                val p = out[i].bounds; val q = out[j].bounds
                assertTrue("${b.name}: ${out[i].name} y ${out[j].name}", p.maxX <= q.minX + 0.01 || q.maxX <= p.minX + 0.01 || p.maxY <= q.minY + 0.01 || q.maxY <= p.minY + 0.01)
            }
            val all = RenderPrep.boundsOf(out)
            assertTrue("${b.name}: ${all.width} × ${all.height}", all.width / all.height in 0.4..2.4)
        }
    }

    @Test
    fun papel_sinEncimarYConMenosHojas() {
        var before = 0; var after = 0
        for (b in PatternRegistry.all) {
            val paper = RenderPrep.printable(b.draft(SampleBody.of(b.gender)).pieces.map { RenderPrep.prepare(it, 1.5) })
            if (paper.isEmpty()) continue
            val letter = PrintPacking.forLetter(paper)
            val (onRoll, roll) = PrintPacking.forRoll(paper)
            for (out in listOf(letter, onRoll)) {
                assertEquals(paper.map { it.name }.sorted(), out.map { it.name }.sorted())
                for (i in out.indices) {
                    val p = out[i].bounds
                    assertTrue("${b.name}: ${out[i].name} no tapa el encabezado", p.minX >= PdfLayout.printableWcm || p.minY >= PdfLayout.PIECES_TOP_CM - 1e-6)
                    for (j in 0 until i) {
                        val q = out[j].bounds
                        assertTrue("${b.name}: ${out[i].name} y ${out[j].name}", p.maxX < q.minX || q.maxX < p.minX || p.maxY < q.minY || q.maxY < p.minY)
                    }
                }
            }
            assertTrue("${b.name}: cabe en el rollo", RenderPrep.boundsOf(onRoll).maxX <= roll - 2)
            val old = PrintPacking.pages(RenderPrep.arrangeColumns(paper, 1.0, 1.0, PdfLayout.PIECES_TOP_CM)).pages.size
            val new = PrintPacking.pages(letter).pages.size
            assertTrue("${b.name}: $old → $new hojas", new <= old)
            before += old; after += new
        }
        assertTrue("$before → $after hojas", after < before * 0.88)
    }

    private val trouserExtras = mapOf(
        MeasurementKey.WAIST to 74.0, MeasurementKey.HIP to 98.0, MeasurementKey.BODY_RISE to 27.0, MeasurementKey.OUTSIDE_LEG to 104.0,
        MeasurementKey.HEM to 46.0, MeasurementKey.WAIST_TO_HIP to 20.0, MeasurementKey.BACK_LENGTH to 42.0,
    )

    // ---------- Catálogo ----------

    private fun file(path: String) = listOf(File(path), File("app/$path")).first { it.exists() }

    @Test
    fun catalogo_cadaDisenoTieneFigurinFichaYTutorial() {
        val info = file("src/main/assets/disenos.json").readText()
        val tutorials = file("src/main/assets/tutoriales.json").readText()
        for (b in PatternRegistry.all) {
            assertTrue("${b.id}: falta el figurín", File(file("src/main/res/drawable-nodpi"), "d_${b.id}.webp").exists())
            val entry = Regex("\"${b.id}\"\\s*:\\s*\\{(.*?)\\n    \\}", RegexOption.DOT_MATCHES_ALL).find(info)?.groupValues?.get(1)
            assertTrue("${b.id}: falta en disenos.json", entry != null)
            val t = Regex("\"tutorial\"\\s*:\\s*\"([^\"]+)\"").find(entry!!)?.groupValues?.get(1)
            assertTrue("${b.id}: el tutorial $t no existe", t != null && tutorials.contains("\"id\": \"$t\""))
        }
        assertTrue(PatternRegistry.of(Gender.WOMEN).size >= 30)
        assertTrue(PatternRegistry.of(Gender.MEN).size >= 20)
    }
}
