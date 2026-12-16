package com.rene.costup.pattern

/**
 * Medidas corporales que maneja la app (todas en cm).
 * Los rangos son límites "razonables" para detectar errores de captura (por ejemplo, escribir
 * pulgadas en lugar de cm o un cero de más). No son tallas ni normas.
 */
enum class MeasurementKey(
    val id: String,
    val label: String,
    val min: Double,
    val max: Double,
    val group: MeasurementGroup = MeasurementGroup.LEGS,
) {
    WAIST("cintura", "Cintura", 40.0, 200.0),
    HIP("cadera", "Cadera", 50.0, 220.0),
    WAIST_TO_HIP("altura_cadera", "Altura de cadera (cintura a cadera)", 10.0, 35.0),
    BODY_RISE("tiro", "Tiro (altura de asiento)", 15.0, 45.0),
    OUTSIDE_LEG("largo_exterior", "Largo de pierna exterior", 50.0, 135.0),
    INSIDE_LEG("entrepierna", "Entrepierna", 40.0, 100.0),
    THIGH("muslo", "Muslo", 30.0, 100.0),
    KNEE("rodilla", "Rodilla", 25.0, 70.0),
    HEM("bajo", "Bajo (contorno del bajo deseado)", 20.0, 80.0),
    SKIRT_LENGTH("largo_falda", "Largo de falda (desde la cintura)", 25.0, 120.0),
    CHEST("pecho", "Pecho o busto", 65.0, 170.0, MeasurementGroup.TORSO),
    BACK_LENGTH("talle_espalda", "Talle de espalda (nuca a cintura)", 30.0, 62.0, MeasurementGroup.TORSO),
    FRONT_LENGTH("talle_delantero", "Talle delantero (hombro a cintura)", 32.0, 65.0, MeasurementGroup.TORSO),
    BUST_HEIGHT("altura_busto", "Altura de busto (hombro a punta)", 18.0, 45.0, MeasurementGroup.TORSO),
    BUST_SPAN("separacion_busto", "Separación de busto", 12.0, 35.0, MeasurementGroup.TORSO),
    SHOULDERS("hombros", "Espalda (hombro a hombro)", 30.0, 65.0, MeasurementGroup.TORSO),
    NECK("cuello", "Cuello", 28.0, 55.0, MeasurementGroup.TORSO),
    SLEEVE("manga", "Largo de manga", 45.0, 80.0, MeasurementGroup.TORSO),
    ARM("brazo", "Brazo", 20.0, 55.0, MeasurementGroup.TORSO),
    SHIRT_LENGTH("largo_camisa", "Largo de camisa", 50.0, 95.0, MeasurementGroup.TORSO),
    HEIGHT("estatura", "Estatura", 120.0, 215.0, MeasurementGroup.TORSO);

    companion object {
        fun byId(id: String) = entries.firstOrNull { it.id == id }
    }
}

/** Cómo se agrupan las medidas en el perfil. */
enum class MeasurementGroup(val label: String) { LEGS("Cintura y piernas"), TORSO("Torso y brazos") }

typealias Measurements = Map<MeasurementKey, Double>

/** Pinza: dos piernas en la línea de costura y un vértice. */
data class Dart(val legA: Pt, val apex: Pt, val legB: Pt)

/** Piquete sobre la línea de costura. count = 1 (delantero) o 2 (trasero), por convención. */
data class Notch(val at: Pt, val count: Int = 1)

/**
 * Pliegue (pinza de pantalón de vestir): no se cose como pinza, se dobla en la cintura llevando
 * [from] sobre [to]. [length] es lo que se marca hacia abajo como guía.
 */
data class Pleat(val from: Pt, val to: Pt, val length: Double)

/** Línea de referencia dentro de la pieza (raya, bolsillo, doblez…). */
data class Guide(val points: List<Pt>, val label: String = "")

/** Marca puntual: botón u ojal. */
data class Mark(val at: Pt, val label: String = "")

enum class Fabric(val label: String) {
    MAIN("Tela principal"), LINING("Forro"), INTERFACING("Entretela"), RIB("Rib o cárdigan"),
}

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
    val pleats: List<Pleat> = emptyList(),
    val guides: List<Guide> = emptyList(),
    val marks: List<Mark> = emptyList(),
    /** Cuántas veces se corta en cada material. */
    val cuts: Map<Fabric, Int> = mapOf(Fabric.MAIN to 2),
    /** Margen propio (cm) de algunos segmentos del contorno, por índice. Ej.: 4 cm en el bajo. */
    val allowances: Map<Int, Double> = emptyMap(),
    /** La pieza es media prenda: se corta poniendo su orilla sobre el doblez de la tela. */
    val onFold: Boolean = false,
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
    /** Una línea que describe la prenda en la galería de moldes. */
    val summary: String
    /** Dibujo de la prenda en la galería. */
    val garment: Garment
    /** Método de trazado y fuente. */
    val method: String
    /** En qué sección de la galería aparece. */
    val gender: Gender get() = Gender.MEN
    val required: List<MeasurementKey>
    /** Medidas que no entran en las fórmulas pero se usan para revisar el resultado. */
    val checks: List<MeasurementKey>

    fun draft(m: Measurements): DraftResult
}

enum class Gender(val label: String) { WOMEN("Mujer"), MEN("Hombre") }

enum class GarmentType(val label: String) {
    DRESSES("Vestidos"), TOPS("Camisas"), SKIRTS("Faldas"), TROUSERS("Pantalones"), VESTS("Chalecos");

    fun labelFor(g: Gender) = if (this == TOPS && g == Gender.WOMEN) "Blusas" else label
}

enum class Garment(val type: GarmentType) {
    BASIC(GarmentType.TROUSERS), PLEATED_TWO(GarmentType.TROUSERS), PLEATED_ONE(GarmentType.TROUSERS),
    BARREL(GarmentType.TROUSERS), STRAIGHT(GarmentType.TROUSERS), ELASTIC(GarmentType.TROUSERS), BERMUDA(GarmentType.TROUSERS),
    SHORT_MEN(GarmentType.TROUSERS),
    VEST(GarmentType.VESTS), VEST_DOUBLE(GarmentType.VESTS), VEST_WORK(GarmentType.VESTS),
    TEE(GarmentType.TOPS), CUBAN(GarmentType.TOPS), SHIRT(GarmentType.TOPS),
    HIGH_WAIST(GarmentType.TROUSERS), PALAZZO(GarmentType.TROUSERS), SHORT_WOMEN(GarmentType.TROUSERS),
    PENCIL(GarmentType.SKIRTS), A_LINE(GarmentType.SKIRTS), CIRCLE(GarmentType.SKIRTS), TIERED(GarmentType.SKIRTS),
    SHELL(GarmentType.TOPS), BLOUSE(GarmentType.TOPS), KIMONO(GarmentType.TOPS),
    DRESS_A(GarmentType.DRESSES), DRESS_FITTED(GarmentType.DRESSES),
}

class MissingMeasurementException(val missing: List<MeasurementKey>) :
    IllegalArgumentException("Faltan medidas: " + missing.joinToString { it.label })

object PatternRegistry {
    val all: List<PatternBlock> = listOf(
        TrouserBlock.TwoPleats, TrouserBlock.OnePleat, TrouserBlock.Barrel, TrouserBlock.Straight,
        TrouserBlock.Elastic, TrouserBlock.Bermuda, TrouserBlock.ShortMen,
        VestBlock.Classic, VestBlock.DoubleBreasted, VestBlock.Work,
        ShirtBlock.Tee, ShirtBlock.Cuban, ShirtBlock.LongSleeve,
        BodiceBlock.DressA, BodiceBlock.DressFitted,
        BodiceBlock.Shell, BodiceBlock.ShortSleeve, KimonoBlock,
        SkirtBlock.ALine, SkirtBlock.Pencil, SkirtBlock.Circle, SkirtBlock.Tiered,
        TrouserBlock.HighWaist, TrouserBlock.Palazzo, TrouserBlock.ShortWomen, AldrichTrouserBlock,
    )
    fun byId(id: String): PatternBlock? = all.firstOrNull { it.id == id }
    fun of(g: Gender) = all.filter { it.gender == g }
    fun of(g: Gender, t: GarmentType) = of(g).filter { it.garment.type == t }
    fun types(g: Gender) = GarmentType.entries.filter { of(g, it).isNotEmpty() }
}
