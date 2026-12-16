package com.rene.costup.pattern

import kotlin.math.abs
import kotlin.math.sqrt

/**
 * PANTALÓN BÁSICO (delantero y trasero)
 *
 * Método: "The trouser block" de Winifred Aldrich, *Metric Pattern Cutting for Women's Wear*
 * (bloque de pantalón básico). Los pasos y fórmulas se tomaron de la descripción del bloque
 * en esa obra (tal como la reproduce el libro de texto 服装英语实用教材, 3.ª ed., cap. 17, parte 3).
 * Talla de ejemplo del método: 12 (cintura 68, cadera 94, tiro 28, cintura-cadera 20.6,
 * largo 104, ancho de bajo 22).
 *
 * IMPORTANTE: es un bloque de pantalón de MUJER. Para un cuerpo de hombre se recomienda el bloque
 * de *Metric Pattern Cutting for Menswear* (Aldrich), que tiene otras fórmulas y aquí no está.
 * Para hombre, la app ofrece [PleatedTrouserBlock], que es un trazado propio.
 *
 * Correspondencia de medidas de la app con las del método:
 *  - waist            = Cintura
 *  - hips             = Cadera
 *  - body rise        = Tiro (altura de asiento)
 *  - waist to hip     = Altura de cadera
 *  - waist to floor   = Largo de pierna exterior (se toma hasta donde quieres el bajo)
 *  - trouser bottom width = Bajo / 2.  El método da el "ancho del bajo" de la pierna plana
 *    (22 cm en la talla 12); con este trazado el contorno total del bajo resulta 2 × ancho,
 *    por eso se pide el contorno deseado y se divide entre 2.
 *  - Entrepierna, Muslo y Rodilla NO aparecen en las fórmulas del método; se usan solo para avisos.
 *
 * Coordenadas: cm, origen en el punto 0 (cintura sobre la línea de raya/hilo), Y hacia abajo.
 * La línea 0–3 es la línea de raya (hilo de la tela). El centro delantero/trasero queda a la
 * izquierda (X negativa) y el costado a la derecha (X positiva).
 */
object AldrichTrouserBlock : PatternBlock {
    override val id = "pantalon_basico"
    override val name = "Pantalón básico (mujer)"
    override val summary = "Recto, con pinzas cosidas. Solo el bloque base."
    override val garment = Garment.BASIC
    override val method = "Winifred Aldrich – bloque de pantalón básico (Metric Pattern Cutting for Women's Wear)"
    override val required = listOf(
        MeasurementKey.WAIST,
        MeasurementKey.HIP,
        MeasurementKey.BODY_RISE,
        MeasurementKey.WAIST_TO_HIP,
        MeasurementKey.OUTSIDE_LEG,
        MeasurementKey.HEM,
    )
    override val checks = listOf(MeasurementKey.INSIDE_LEG, MeasurementKey.THIGH, MeasurementKey.KNEE)

    const val FRONT = "Delantero"
    const val BACK = "Trasero"

    /**
     * Constantes que el método cambia según la talla (grupos 8–14, 16–22, 24–30).
     * TODO [verificar]: el método las agrupa por TALLA, no por medida. Aquí se asigna el grupo
     * por la cadera suponiendo talla 14 ≈ cadera 98 cm y talla 22 ≈ cadera 117 cm según la tabla
     * de tallas de Aldrich. Confirmar esos límites con la tabla del libro.
     */
    data class SizeGroup(val frontCrotchTouch: Double, val backCrotchTouch: Double, val kneeExtra: Double)

    fun sizeGroup(hip: Double): SizeGroup = when {
        hip <= 98.0 -> SizeGroup(3.0, 4.25, 1.3)   // tallas 8–14
        hip <= 117.0 -> SizeGroup(3.25, 4.5, 1.5)  // tallas 16–22
        else -> SizeGroup(3.5, 4.75, 1.7)          // tallas 24–30
    }

    override fun draft(m: Measurements): DraftResult {
        val missing = required.filter { m[it] == null }
        if (missing.isNotEmpty()) throw MissingMeasurementException(missing)

        val waist = m.getValue(MeasurementKey.WAIST)
        val hip = m.getValue(MeasurementKey.HIP)
        val rise = m.getValue(MeasurementKey.BODY_RISE)
        val waistToHip = m.getValue(MeasurementKey.WAIST_TO_HIP)
        val length = m.getValue(MeasurementKey.OUTSIDE_LEG)
        val bottomWidth = m.getValue(MeasurementKey.HEM) / 2.0
        val g = sizeGroup(hip)

        // ---------------- DELANTERO ----------------
        // "Escuadrar en ambos sentidos desde 0."
        val p0 = Pt(0.0, 0.0)
        // 0–1 = tiro (body rise); escuadrar. → línea de tiro (crotch line)
        val p1 = Pt(0.0, rise)
        // 0–2 = cintura a cadera; escuadrar. → línea de cadera
        val p2 = Pt(0.0, waistToHip)
        // 0–3 = cintura al suelo (largo); escuadrar. → línea del bajo
        val p3 = Pt(0.0, length)
        // 1–4 = mitad de 1–3 menos 5 cm; escuadrar. → línea de rodilla
        val p4 = Pt(0.0, rise + (length - rise) / 2.0 - 5.0)
        // 1–5 = 1/12 cadera + 1.5 cm; escuadrar hacia arriba hasta 6 (cadera) y 7 (cintura). → centro delantero
        val d15 = hip / 12.0 + 1.5
        val p5 = Pt(-d15, rise)
        val p6 = Pt(-d15, waistToHip)
        val p7 = Pt(-d15, 0.0)
        // 6–8 = 1/4 cadera + 0.5 cm (sobre la línea de cadera, hacia el costado).
        val p8 = Pt(p6.x + hip / 4.0 + 0.5, waistToHip)
        // 5–9 = 1/16 cadera + 0.5 cm (extensión de tiro delantera, hacia afuera del centro).
        val d59 = hip / 16.0 + 0.5
        val p9 = Pt(p5.x - d59, rise)
        // 7–10 = 1 cm (hacia el costado, sobre la cintura).
        val p10 = Pt(p7.x + 1.0, 0.0)
        // 10–11 = 1/4 cintura + 2.25 cm (incluye la pinza de 2 cm y ~0.25 cm de holgura).
        val p11 = Pt(p10.x + waist / 4.0 + 2.25, 0.0)
        // 3–12 = mitad del ancho de bajo menos 0.5 cm (hacia el costado).
        val d312 = bottomWidth / 2.0 - 0.5
        val p12 = Pt(d312, length)
        // 4–13 = 3–12 + 1.3 cm (1.5 en tallas 16–22; 1.7 en 24–30).
        val p13 = Pt(d312 + g.kneeExtra, p4.y)
        // 3–14 = mitad del ancho de bajo menos 0.5 cm (hacia la entrepierna).
        val p14 = Pt(-d312, length)
        // 4–15 = 4–13.
        val p15 = Pt(-(d312 + g.kneeExtra), p4.y)
        // Curva de tiro: unir 10–6 recto y 6–9 con curva que toca un punto a 3 cm de 5
        // (3.25 en 16–22; 3.5 en 24–30). El punto se toma sobre la bisectriz del ángulo en 5.
        val bis = Pt(-1.0, -1.0).norm()
        val frontTouch = p5 + bis * g.frontCrotchTouch

        // Pinza delantera: desde 0, largo 10 cm, ancho 2 cm (centrada en la raya).
        val frontDart = Dart(Pt(-1.0, 0.0), Pt(0.0, 10.0), Pt(1.0, 0.0))

        val frontOutline = buildList<Seg> {
            add(LineSeg(p10, p11))                                   // cintura
            add(Curves.bulge(p11, p8, 0.5, Pt(1.0, 0.0)))            // costado 11–8 curvado 0.5 cm hacia afuera
            // TODO [verificar]: el método traza el costado "por 11, 8, 13, 12"; solo especifica la curva 11–8.
            // De 8 a 13 y de 13 a 12 se trazan rectas.
            add(LineSeg(p8, p13))
            add(LineSeg(p13, p12))
            add(LineSeg(p12, p14))                                   // bajo
            add(LineSeg(p14, p15))                                   // entrepierna 14–15 recta
            add(Curves.bulge(p15, p9, 0.75, Pt(1.0, 0.0)))           // entrepierna 15–9 curvada 0.75 cm hacia adentro
            addAll(
                Curves.through(
                    p9, Pt(1.0, 0.0),                                // sale de 9 en horizontal
                    frontTouch, Pt(1.0, -1.0),                       // perpendicular a la bisectriz
                    p6, Pt(0.0, -1.0),                               // llega a 6 en vertical
                )
            )
            add(LineSeg(p6, p10))                                    // centro delantero 6–10
        }

        val front = Piece(
            name = FRONT,
            cutInstruction = "Cortar 2 (en espejo)",
            outline = frontOutline,
            darts = listOf(frontDart),
            grainStart = Pt(0.0, rise + 6.0),
            grainEnd = Pt(0.0, length - 8.0),
            notches = listOf(Notch(p8, 1), Notch(p13, 1), Notch(p15, 1)),
            labelAt = Pt(1.5, rise + 2.0),
            points = mapOf(
                "0" to p0, "1" to p1, "2" to p2, "3" to p3, "4" to p4, "5" to p5, "6" to p6,
                "7" to p7, "8" to p8, "9" to p9, "10" to p10, "11" to p11, "12" to p12,
                "13" to p13, "14" to p14, "15" to p15,
            ),
        )

        // ---------------- TRASERO ----------------
        // (Se traza sobre el mismo armazón del delantero.)
        // 5–16 = 1/4 de 1–5 (hacia la raya); escuadrar hacia arriba hasta 17 (cadera) y 18 (cintura).
        val p16 = Pt(p5.x + d15 / 4.0, rise)
        val p17 = Pt(p16.x, waistToHip)
        val p18 = Pt(p16.x, 0.0)
        // 16–19 = mitad de 16–18.
        val p19 = Pt(p16.x, rise / 2.0)
        // 18–20 = 2 cm (hacia la raya); 20–21 = 2 cm (hacia arriba: centro trasero elevado).
        val p20 = Pt(p18.x + 2.0, 0.0)
        val p21 = Pt(p20.x, -2.0)
        // 21–22 = 1/4 cintura + 4.25 cm, tocando la línea de cintura.
        val d2122 = waist / 4.0 + 4.25
        val p22 = Pt(p21.x + sqrt(d2122 * d2122 - 2.0 * 2.0), 0.0)
        // 9–23 = mitad de 5–9 (prolongando la extensión de tiro).
        val p23 = Pt(p9.x - d59 / 2.0, rise)
        // 23–24 = 0.5 cm (hacia abajo).
        val p24 = Pt(p23.x, rise + 0.5)
        // 17–25 = 1/4 cadera + 1.5 cm.
        // TODO [verificar]: se mide desde 17 (sobre la vertical de 16), tal como lo indica el paso.
        val p25 = Pt(p17.x + hip / 4.0 + 1.5, waistToHip)
        // 12–26 = 1 cm y 13–27 = 1 cm (hacia el costado).
        val p26 = Pt(p12.x + 1.0, length)
        val p27 = Pt(p13.x + 1.0, p4.y)
        // 14–28 = 1 cm y 15–29 = 1 cm (hacia la entrepierna).
        val p28 = Pt(p14.x - 1.0, length)
        val p29 = Pt(p15.x - 1.0, p4.y)
        // Curva de tiro trasera: 21–19 recta y 19–24 curva que toca un punto a 4.25 cm de 16
        // (4.5 en 16–22; 4.75 en 24–30), sobre la bisectriz del ángulo en 16.
        val backTouch = p16 + bis * g.backCrotchTouch
        // Bajo trasero: curvar 1 cm hacia abajo en el punto 3.
        val p3b = Pt(0.0, length + 1.0)

        // Pinzas traseras: dividir 21–22 en tres (puntos 30 y 31); escuadrar hacia abajo.
        // Pinzas de 2 cm de ancho: 12 cm de largo desde 30 y 10 cm desde 31.
        val p30 = lerp(p21, p22, 1.0 / 3.0)
        val p31 = lerp(p21, p22, 2.0 / 3.0)
        val waistDir = (p22 - p21).norm()
        var down = Pt(-waistDir.y, waistDir.x)
        if (down.y < 0) down = down * -1.0
        fun dartAt(c: Pt, len: Double) = Dart(c - waistDir * 1.0, c + down * len, c + waistDir * 1.0)
        val backDarts = listOf(dartAt(p30, 12.0), dartAt(p31, 10.0))

        val backCbDir = (p19 - p21).norm()
        val backOutline = buildList<Seg> {
            add(LineSeg(p21, p22))                                   // cintura
            add(Curves.bulge(p22, p25, 0.5, Pt(1.0, 0.0)))           // costado 22–25, 0.5 cm hacia afuera
            add(Curves.bulge(p25, p27, 0.5, Pt(-1.0, 0.0)))          // costado 25–27, 0.5 cm hacia adentro
            add(LineSeg(p27, p26))
            // Bajo 26 → 3' → 28 (baja 1 cm en la raya)
            add(Curves.bulge(p26, p28, 1.0, Pt(0.0, 1.0)))
            add(LineSeg(p28, p29))
            add(Curves.bulge(p29, p24, 1.25, Pt(1.0, 0.0)))          // entrepierna 29–24, 1.25 cm hacia adentro
            addAll(
                Curves.through(
                    p24, Pt(1.0, 0.0),
                    backTouch, Pt(1.0, -1.0),
                    p19, backCbDir * -1.0,                           // llega a 19 alineada con 21–19
                )
            )
            add(LineSeg(p19, p21))                                   // centro trasero
        }

        val back = Piece(
            name = BACK,
            cutInstruction = "Cortar 2 (en espejo)",
            outline = backOutline,
            darts = backDarts,
            grainStart = Pt(0.0, rise + 6.0),
            grainEnd = Pt(0.0, length - 8.0),
            notches = listOf(Notch(p25, 2), Notch(p27, 2), Notch(p29, 2)),
            labelAt = Pt(1.5, rise + 2.0),
            points = mapOf(
                "16" to p16, "17" to p17, "18" to p18, "19" to p19, "20" to p20, "21" to p21,
                "22" to p22, "23" to p23, "24" to p24, "25" to p25, "26" to p26, "27" to p27,
                "28" to p28, "29" to p29, "30" to p30, "31" to p31, "3b" to p3b,
                "12" to p12, "13" to p13, "14" to p14, "15" to p15, "9" to p9, "5" to p5,
            ),
        )

        return DraftResult(listOf(front, back), warnings(m, front, back))
    }

    // ---------- Avisos (no forman parte del método; solo comparan el resultado con el cuerpo) ----------

    private fun warnings(m: Measurements, front: Piece, back: Piece): List<String> {
        val out = mutableListOf<String>()
        out += "Este es el bloque de pantalón de MUJER de Aldrich. Para cuerpo de hombre usa uno de los pantalones con pinzas."
        val rise = m.getValue(MeasurementKey.BODY_RISE)
        val length = m.getValue(MeasurementKey.OUTSIDE_LEG)
        m[MeasurementKey.INSIDE_LEG]?.let { inside ->
            val diff = length - rise - inside
            if (abs(diff) > 4.0) {
                out += "Revisa tus medidas: largo exterior − tiro (%.1f) no se parece a la entrepierna (%.1f). Normalmente son cercanos."
                    .format(length - rise, inside)
            }
        }
        val frontPoly = Polyline.closed(front.outline)
        val backPoly = Polyline.closed(back.outline)
        m[MeasurementKey.THIGH]?.let { thigh ->
            val y = rise + 2.0 // un poco debajo de la línea de tiro
            val c = widthAtY(frontPoly, y) + widthAtY(backPoly, y)
            if (c < thigh) {
                out += "A la altura del muslo el molde mide %.1f cm y tu muslo %.1f cm: quedaría justo. Prueba primero en tela de prueba.".format(c, thigh)
            }
        }
        m[MeasurementKey.KNEE]?.let { knee ->
            val y = front.points.getValue("13").y
            val c = widthAtY(frontPoly, y) + widthAtY(backPoly, y)
            if (c < knee + 2.0) {
                out += "En la rodilla el molde mide %.1f cm y tu rodilla %.1f cm: casi sin holgura. Considera un bajo más ancho.".format(c, knee)
            }
        }
        return out
    }

    /** Ancho horizontal del polígono a la altura y (distancia entre el cruce más a la izquierda y el más a la derecha). */
    fun widthAtY(poly: List<Pt>, y: Double): Double {
        val xs = mutableListOf<Double>()
        for (i in poly.indices) {
            val a = poly[i]
            val b = poly[(i + 1) % poly.size]
            if ((a.y - y) * (b.y - y) <= 0 && a.y != b.y) {
                val t = (y - a.y) / (b.y - a.y)
                xs += a.x + (b.x - a.x) * t
            }
        }
        if (xs.size < 2) return 0.0
        return xs.max() - xs.min()
    }
}
