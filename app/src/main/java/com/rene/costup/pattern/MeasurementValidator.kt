package com.rene.costup.pattern

/**
 * Valida medidas antes de guardarlas. Nunca guarda en silencio: devuelve los errores por campo
 * para mostrarlos al usuario.
 */
object MeasurementValidator {

    sealed interface FieldResult {
        data object Empty : FieldResult
        data class Ok(val value: Double) : FieldResult
        data class Error(val message: String) : FieldResult
    }

    /** Interpreta un texto (acepta coma o punto decimal) y revisa el rango de la medida. */
    fun checkField(key: MeasurementKey, text: String): FieldResult {
        val t = text.trim().replace(',', '.')
        if (t.isEmpty()) return FieldResult.Empty
        val v = t.toDoubleOrNull() ?: return FieldResult.Error("Escribe solo números (por ejemplo 82.5)")
        if (v < key.min || v > key.max) {
            return FieldResult.Error(
                "Fuera de rango (%.0f–%.0f cm). ¿La tomaste en pulgadas o falta un número?".format(key.min, key.max)
            )
        }
        return FieldResult.Ok(v)
    }

    /** Revisiones entre medidas. Devuelve mensajes de error ligados a la medida que conviene revisar. */
    fun crossCheck(m: Measurements): Map<MeasurementKey, String> {
        val out = mutableMapOf<MeasurementKey, String>()
        val rise = m[MeasurementKey.BODY_RISE]
        val outside = m[MeasurementKey.OUTSIDE_LEG]
        val inside = m[MeasurementKey.INSIDE_LEG]
        val wh = m[MeasurementKey.WAIST_TO_HIP]
        if (rise != null && outside != null && rise >= outside) {
            out[MeasurementKey.BODY_RISE] = "El tiro no puede ser mayor que el largo exterior."
        }
        if (inside != null && outside != null && inside >= outside) {
            out[MeasurementKey.INSIDE_LEG] = "La entrepierna debe ser menor que el largo exterior."
        }
        if (wh != null && rise != null && wh >= rise) {
            out[MeasurementKey.WAIST_TO_HIP] = "La altura de cadera debe ser menor que el tiro."
        }
        return out
    }
}
