package com.rene.costup.pattern

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PdfLayoutTest {

    @Test
    fun cuadroDePrueba_mideDiezPorDiezCentimetros() {
        val sq = PdfLayout.testSquareOnFirstPagePt()
        // 10 cm = 10 / 2.54 in = 283.4646 pt (1 pt = 1/72 in en PDF)
        val expected = 10.0 / 2.54 * 72.0
        assertEquals(expected, sq.width, 1e-9)
        assertEquals(expected, sq.height, 1e-9)
        assertEquals(283.4645669, sq.width, 1e-6)
    }

    @Test
    fun cuadroDePrueba_cabeEnLaPrimeraHoja() {
        val sq = PdfLayout.testSquareOnFirstPagePt()
        assertTrue(sq.minX >= PdfLayout.MARGIN_PT)
        assertTrue(sq.maxX <= PdfLayout.PAGE_W_PT - PdfLayout.MARGIN_PT)
        assertTrue(sq.maxY <= PdfLayout.PAGE_H_PT - PdfLayout.MARGIN_PT)
    }

    @Test
    fun hojaCarta_esOchoYMedioPorOncePulgadas() {
        assertEquals(8.5 * 72, PdfLayout.PAGE_W_PT, 1e-9)
        assertEquals(11.0 * 72, PdfLayout.PAGE_H_PT, 1e-9)
    }

    @Test
    fun plan_cubreTodoElContenido() {
        val plan = PdfLayout.plan(100.0, 130.0)
        assertTrue(plan.cols * PdfLayout.printableWcm >= 100.0)
        assertTrue(plan.rows * PdfLayout.printableHcm >= 130.0)
        assertEquals(plan.rows * plan.cols, plan.pages.size)
        assertEquals("A1", plan.pages.first().label)
    }

    @Test
    fun escala_unoAUno_entreHojas() {
        val plan = PdfLayout.plan(60.0, 30.0)
        val second = plan.pages[1]
        // Un punto en el borde izquierdo del área de la hoja 2 cae justo en el margen
        val p = PdfLayout.toPagePt(second, Pt(second.originXcm, 0.0))
        assertEquals(PdfLayout.MARGIN_PT, p.x, 1e-9)
        // 1 cm del contenido = 28.3465 pt en la hoja
        val q = PdfLayout.toPagePt(second, Pt(second.originXcm + 1.0, 0.0))
        assertEquals(72.0 / 2.54, q.x - p.x, 1e-9)
    }
}
