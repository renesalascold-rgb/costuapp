package com.rene.costup.pattern

import com.rene.costup.pattern.MeasurementKey.*

/**
 * Cuerpo de talla mediana. Da una idea de las piezas y de la tela antes de tomar medidas;
 * nunca se usa para el PDF.
 */
object SampleBody {
    private val woman = mapOf(
        CHEST to 92.0, WAIST to 74.0, HIP to 98.0, BACK_LENGTH to 41.0, SHOULDERS to 38.0, SLEEVE to 58.0, SKIRT_LENGTH to 62.0,
        BODY_RISE to 27.0, WAIST_TO_HIP to 20.0, OUTSIDE_LEG to 100.0, INSIDE_LEG to 74.0, THIGH to 58.0, KNEE to 38.0, HEM to 42.0,
    )
    private val man = mapOf(
        CHEST to 98.0, WAIST to 84.0, HIP to 100.0, BACK_LENGTH to 44.0, SHOULDERS to 45.0, SLEEVE to 62.0, SHIRT_LENGTH to 72.0,
        BODY_RISE to 27.0, WAIST_TO_HIP to 20.0, OUTSIDE_LEG to 104.0, INSIDE_LEG to 78.0, THIGH to 58.0, KNEE to 40.0, HEM to 42.0,
    )

    fun of(g: Gender): Measurements = if (g == Gender.WOMEN) woman else man
}
