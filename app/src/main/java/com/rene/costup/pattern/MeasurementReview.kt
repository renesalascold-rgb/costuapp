package com.rene.costup.pattern

import kotlin.math.abs

/** Compara unas medidas con otras para detectar tomas equivocadas. No bloquea: solo avisa. */
object MeasurementReview {
    data class Note(val ok: Boolean, val text: String)

    private fun cm(v: Double) = String.format(java.util.Locale.US, "%.1f", v).removeSuffix(".0")

    fun review(m: Measurements): List<Note> = buildList {
        val outside = m[MeasurementKey.OUTSIDE_LEG]; val inside = m[MeasurementKey.INSIDE_LEG]; val rise = m[MeasurementKey.BODY_RISE]
        val waist = m[MeasurementKey.WAIST]; val hip = m[MeasurementKey.HIP]; val thigh = m[MeasurementKey.THIGH]
        val chest = m[MeasurementKey.CHEST]; val shoulders = m[MeasurementKey.SHOULDERS]; val neck = m[MeasurementKey.NECK]
        val toHip = m[MeasurementKey.WAIST_TO_HIP]
        if (outside != null && inside != null && rise != null) {
            val d = outside - inside
            add(
                if (abs(d - rise) <= 3) Note(true, "Largo exterior menos entrepierna da ${cm(d)} cm y tu tiro es ${cm(rise)} cm.")
                else Note(false, "Largo exterior menos entrepierna da ${cm(d)} cm, pero tu tiro es ${cm(rise)} cm. Repite esas tres: deberían diferir 3 cm o menos."),
            )
        }
        if (toHip != null && rise != null && toHip >= rise) add(Note(false, "La altura de cadera debe ser menor que el tiro."))
        if (waist != null && hip != null && waist > hip + 5) add(Note(false, "La cintura salió bastante mayor que la cadera. Puede ser correcto; confirma ambas."))
        if (thigh != null && hip != null) {
            add(if (thigh / hip in 0.45..0.72) Note(true, "El muslo es proporcional a la cadera.") else Note(false, "El muslo no parece proporcional a la cadera. Mide los dos otra vez."))
        }
        if (chest != null && shoulders != null) {
            add(if (shoulders / chest in 0.36..0.58) Note(true, "La espalda es proporcional al pecho.") else Note(false, "La espalda no parece proporcional al pecho. Repite ambas."))
        }
        if (chest != null && neck != null && neck / chest !in 0.30..0.50) add(Note(false, "El cuello se ve raro para tu pecho. Mídelo en la base."))
    }
}
