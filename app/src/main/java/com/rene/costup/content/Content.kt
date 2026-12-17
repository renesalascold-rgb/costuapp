package com.rene.costup.content

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

/*
 * Contenido editable sin tocar código: todo vive en los archivos .json de app/src/main/assets
 *  - disenos.json     ficha de cada diseño: nivel, tiempo, telas y mercería
 *  - tutoriales.json  rutas y tutoriales paso a paso
 *  - medidas.json     cómo tomar cada medida
 *  - glosario.json    glosario de costura
 *  - trucos.json      trucos por categoría
 * Se lee con org.json (incluido en Android, sin dependencias extra).
 */

/** Ficha de un diseño: qué tan difícil es, cuánto tarda y qué hay que comprar. */
data class DesignSheet(
    val level: String,
    val minutes: Int,
    val fabrics: List<String>,
    /** Qué telas no le van y por qué. */
    val avoid: String,
    val needle: String,
    val notions: List<String>,
    /** Tutorial que enseña a armarlo. */
    val tutorial: String,
    /** Tutoriales cortos con las técnicas que usa. */
    val techniques: List<String>,
) {
    val easy get() = level == "Básico"
}

data class Route(val id: String, val name: String, val short: String, val description: String)

data class Step(val text: String, val illustration: String)

data class Tutorial(
    val id: String,
    val route: String,
    val title: String,
    val level: String,
    val minutes: Int,
    val materials: List<String>,
    val steps: List<Step>,
    /** Ilustración que lo representa en la lista. */
    val cover: String,
)

data class MeasureGuide(
    val id: String,
    val title: String,
    val why: String,
    val view: String,
    val steps: List<String>,
    val tipTitle: String,
    val tip: String,
)

data class GlossaryTerm(val term: String, val mexico: String?, val definition: String)

data class TipCategory(val name: String, val tips: List<String>)

class ContentRepository(private val context: Context) {

    private fun read(name: String): JSONObject =
        JSONObject(context.assets.open(name).bufferedReader(Charsets.UTF_8).use { it.readText() })

    private fun JSONArray.objects(): List<JSONObject> = (0 until length()).map { getJSONObject(it) }
    private fun JSONArray.strings(): List<String> = (0 until length()).map { getString(it) }

    val designs: Map<String, DesignSheet> by lazy {
        val all = read("disenos.json").getJSONObject("disenos")
        all.keys().asSequence().associateWith { id ->
            all.getJSONObject(id).let { d ->
                DesignSheet(
                    level = d.getString("nivel"),
                    minutes = d.getInt("tiempo_min"),
                    fabrics = d.getJSONArray("telas").strings(),
                    avoid = d.getString("evita"),
                    needle = d.getString("aguja"),
                    notions = d.getJSONArray("merceria").strings(),
                    tutorial = d.getString("tutorial"),
                    techniques = d.getJSONArray("tecnicas").strings(),
                )
            }
        }
    }

    val routes: List<Route> by lazy {
        read("tutoriales.json").getJSONArray("rutas").objects().map {
            Route(it.getString("id"), it.getString("nombre"), it.getString("corto"), it.optString("descripcion"))
        }
    }

    val tutorials: List<Tutorial> by lazy {
        read("tutoriales.json").getJSONArray("tutoriales").objects().map { t ->
            val steps = t.getJSONArray("pasos").objects().map { Step(it.getString("texto"), it.optString("ilustracion", "")) }
            Tutorial(
                id = t.getString("id"),
                route = t.getString("ruta"),
                title = t.getString("titulo"),
                level = t.getString("nivel"),
                minutes = t.optInt("tiempo_min", 0),
                materials = t.optJSONArray("materiales")?.strings() ?: emptyList(),
                steps = steps,
                cover = t.optString("portada", steps.first().illustration),
            )
        }
    }

    fun tutorial(id: String?): Tutorial? = tutorials.firstOrNull { it.id == id }

    val measureGuides: Map<String, MeasureGuide> by lazy {
        read("medidas.json").getJSONArray("medidas").objects().associate {
            it.getString("id") to MeasureGuide(
                id = it.getString("id"),
                title = it.getString("titulo"),
                why = it.getString("para_que"),
                view = it.optString("vista"),
                steps = it.getJSONArray("pasos").strings(),
                tipTitle = it.getString("nota_titulo"),
                tip = it.getString("nota"),
            )
        }
    }

    val glossary: List<GlossaryTerm> by lazy {
        read("glosario.json").getJSONArray("terminos").objects().map {
            GlossaryTerm(
                it.getString("termino"),
                if (it.has("mexico")) it.getString("mexico") else null,
                it.getString("definicion"),
            )
        }.sortedBy { it.term.lowercase() }
    }

    val tips: List<TipCategory> by lazy {
        read("trucos.json").getJSONArray("categorias").objects().map {
            TipCategory(it.getString("nombre"), it.getJSONArray("trucos").strings())
        }
    }
}
