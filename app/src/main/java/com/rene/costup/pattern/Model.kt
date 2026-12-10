package com.rene.costup.pattern

/**
 * Medidas corporales que maneja la app (todas en cm).
 * Los rangos son límites "razonables" para detectar errores de captura (por ejemplo, escribir
 * pulgadas en lugar de cm o un cero de más). No son tallas ni normas.
 */
enum class MeasurementKey(val id: String, val label: String, val min: Double, val max: Double) {
    WAIST("cintura", "Cintura", 40.0, 200.0),
    HIP("cadera", "Cadera", 50.0, 220.0),
    WAIST_TO_HIP("altura_cadera", "Altura de cadera (cintura a cadera)", 10.0, 35.0),
    BODY_RISE("tiro", "Tiro (altura de asiento)", 15.0, 45.0),
    OUTSIDE_LEG("largo_exterior", "Largo de pierna exterior", 50.0, 135.0),
    INSIDE_LEG("entrepierna", "Entrepierna", 40.0, 100.0),
    THIGH("muslo", "Muslo", 30.0, 100.0),
    KNEE("rodilla", "Rodilla", 25.0, 70.0),
    HEM("bajo", "Bajo (contorno del bajo deseado)", 20.0, 80.0);

    companion object {
        fun byId(id: String) = entries.firstOrNull { it.id == id }
    }
}

typealias Measurements = Map<MeasurementKey, Double>

/** Pinza: dos piernas en la línea de costura y un vértice. */
data class Dart(val legA: Pt, val apex: Pt, val legB: Pt)

/** Piquete sobre la línea de costura. count = 1 (delantero) o 2 (trasero), por convención. */
data class Notch(val at: Pt, val count: Int = 1)

/** Pieza de molde trazada SIN margen de costura (línea de costura). */
data class Piece(
    val name: String,
    val cutInstruction: String,
    val outline: List<Seg>,
    val darts: List<Dart>,
    val grainStart: Pt,
    val grainEnd: Pt,
    val notches: List<Notch>,
    val labelAt: Pt,
    /** Puntos de trazado con su número del método, útiles para pruebas y depuración. */
    val points: Map<String, Pt>,
)

data class DraftResult(
    val pieces: List<Piece>,
    /** Avisos para la persona usuaria (medidas incoherentes, holguras, etc.). */
    val warnings: List<String>,
)

/**
 * Contrato para cualquier molde. Para agregar una falda o camisa basta con implementar esta
 * interfaz y registrarla en [PatternRegistry]; la vista previa, el margen de costura, el PDF
 * y la calculadora de tela trabajan con [Piece] y no dependen del molde concreto.
 */
interface PatternBlock {
    val id: String
    val name: String
    /** Método de trazado y fuente. */
    val method: String
    val required: List<MeasurementKey>
    /** Medidas que no entran en las fórmulas pero se usan para revisar el resultado. */
    val checks: List<MeasurementKey>

    /** Cuántas veces se corta cada pieza (para la calculadora de tela). */
    fun copiesOf(piece: Piece): Int

    fun draft(m: Measurements): DraftResult
}

class MissingMeasurementException(val missing: List<MeasurementKey>) :
    IllegalArgumentException("Faltan medidas: " + missing.joinToString { it.label })

object PatternRegistry {
    val all: List<PatternBlock> = listOf(AldrichTrouserBlock)
    fun byId(id: String): PatternBlock? = all.firstOrNull { it.id == id }
}
