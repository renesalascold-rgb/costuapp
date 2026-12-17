package com.rene.costup.pattern

import org.junit.Assert.assertEquals
import org.junit.Test

class UnitsTest {
    @Test
    fun pulgadasComoEnLaCinta() {
        assertEquals("0", inchFraction(0.0))
        assertEquals("5/8", inchFraction(0.625))
        assertEquals("1 5/8", inchFraction(1.625))
        assertEquals("1/2", inchFraction(1.27 / CM_PER_INCH))
        assertEquals("3/16", inchFraction(0.19))
        assertEquals("10", inchFraction(25.4 / CM_PER_INCH))
        assertEquals("2", inchFraction(1.99))
    }
}
