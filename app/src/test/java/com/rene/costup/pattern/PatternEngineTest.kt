package com.rene.costup.pattern

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.abs

/**
 * Pruebas del motor de moldes con el perfil de ejemplo del método (Aldrich, talla 12).
 *
 * Tolerancias documentadas:
 *  - Medidas que salen directo de fórmulas (rectas): ±0.01 cm.
 *  - Medidas que pasan por curvas aproximadas con polilíneas: ±0.5 cm.
 */
class PatternEngineTest {

    private val size12: Measurements = mapOf(
        MeasurementKey.WAIST to 68.0,
        MeasurementKey.HIP to 94.0,
        MeasurementKey.BODY_RISE to 28.0,
        MeasurementKey.WAIST_TO_HIP to 20.6,
        MeasurementKey.OUTSIDE_LEG to 104.0,
        MeasurementKey.HEM to 44.0, // ancho de bajo 22 cm × 2
        MeasurementKey.INSIDE_LEG to 76.0,
        MeasurementKey.THIGH to 56.0,
        MeasurementKey.KNEE to 37.0,
    )

    private val exact = 0.01
    private val curve = 0.5

    private fun draft() = AldrichTrouserBlock.draft(size12)
    private fun front() = draft().pieces.first { it.name == AldrichTrouserBlock.FRONT }
    private fun back() = draft().pieces.first { it.name == AldrichTrouserBlock.BACK }

    @Test
    fun cinturaDelMolde_esCinturaMasUnCentimetroDeHolgura() {
        val f = front().points
        val b = back().points
        val frontWaist = f.getValue("11").x - f.getValue("10").x - 2.0 // menos pinza delantera
        val backWaist = b.getValue("21").dist(b.getValue("22")) - 2 * 2.0 // menos dos pinzas
        val total = 2 * (frontWaist + backWaist)
        // El método indica 1 cm de holgura en la cintura del pantalón.
        assertEquals(68.0 + 1.0, total, exact)
    }

    @Test
    fun caderaDelMolde_esCaderaMasCuatroCentimetros() {
        val f = front().points
        val b = back().points
        val frontHip = f.getValue("8").x - f.getValue("6").x      // 1/4 cadera + 0.5
        val backHip = b.getValue("25").x - b.getValue("17").x      // 1/4 cadera + 1.5
        assertEquals(94.0 + 4.0, 2 * (frontHip + backHip), exact)
    }

    @Test
    fun largo_coincideConLargoExterior() {
        val f = front().points
        assertEquals(104.0, f.getValue("3").y - f.getValue("0").y, exact)
        // El bajo trasero baja 1 cm en la raya
        assertEquals(105.0, back().points.getValue("3b").y, exact)
    }

    @Test
    fun puntosClave_coincidenConFormulas() {
        val f = front().points
        assertEquals(-(94.0 / 12 + 1.5), f.getValue("5").x, exact)
        assertEquals(28.0, f.getValue("1").y, exact)
        assertEquals(28.0 + (104.0 - 28.0) / 2 - 5.0, f.getValue("4").y, exact)
        assertEquals(10.5, f.getValue("12").x, exact) // 22/2 − 0.5
        assertEquals(10.5 + 1.3, f.getValue("13").x, exact)
    }

    @Test
    fun contornos_cerradosYConArea() {
        for (p in draft().pieces) {
            val poly = Polyline.closed(p.outline)
            assertTrue("${p.name} necesita puntos", poly.size > 10)
            assertTrue("${p.name} debe tener área", abs(Polyline.signedArea(poly)) > 500)
            for (i in 0 until p.outline.size) {
                val a = p.outline[i].end
                val b = p.outline[(i + 1) % p.outline.size].start
                assertTrue("${p.name}: segmento $i no está unido", a.dist(b) < 1e-9)
            }
        }
    }

    @Test
    fun ladoDeCostura_largoAproximadoDelDelantero() {
        val f = front()
        // costado 11→8→13→12 ≈ largo total (con la curva de cadera)
        val side = f.outline.subList(1, 4).sumOf { it.length() }
        assertEquals(104.0, side, 1.5)
        val widthAtHip = AldrichTrouserBlock.widthAtY(Polyline.closed(f.outline), 20.6)
        assertEquals(94.0 / 4 + 0.5, widthAtHip, curve)
    }

    @Test
    fun margenDeCostura_agrandaLaPieza() {
        val p = front()
        val r = RenderPrep.prepare(p, 1.5)
        val sewB = Bounds.of(r.sewLine)
        val cutB = Bounds.of(r.cutLine)
        assertEquals(sewB.width + 3.0, cutB.width, curve)
        assertEquals(sewB.height + 3.0, cutB.height, curve)
    }

    @Test(expected = MissingMeasurementException::class)
    fun faltanMedidas_lanzaError() {
        AldrichTrouserBlock.draft(mapOf(MeasurementKey.WAIST to 70.0))
    }

    @Test
    fun validador_rechazaFueraDeRango() {
        assertTrue(MeasurementValidator.checkField(MeasurementKey.WAIST, "8") is MeasurementValidator.FieldResult.Error)
        assertTrue(MeasurementValidator.checkField(MeasurementKey.WAIST, "abc") is MeasurementValidator.FieldResult.Error)
        assertEquals(
            MeasurementValidator.FieldResult.Ok(72.5),
            MeasurementValidator.checkField(MeasurementKey.WAIST, "72,5"),
        )
        val cross = MeasurementValidator.crossCheck(
            mapOf(MeasurementKey.INSIDE_LEG to 110.0, MeasurementKey.OUTSIDE_LEG to 100.0)
        )
        assertTrue(cross.containsKey(MeasurementKey.INSIDE_LEG))
    }

    @Test
    fun calculadoraDeTela_daUnLargoRazonable() {
        val pieces = draft().pieces.map { RenderPrep.prepare(it, 1.5) to 2 }
        val r = FabricCalculator.estimate(pieces, 150.0, 10.0)
        assertTrue(r.fits)
        // Un pantalón largo suele pedir entre 1 y 3 m de tela.
        assertTrue("largo ${r.lengthCm}", r.lengthCm in 100.0..300.0)
    }
}
