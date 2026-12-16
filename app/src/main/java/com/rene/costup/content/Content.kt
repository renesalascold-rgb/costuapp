package com.rene.costup.content

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

/*
 * Contenido editable sin tocar código: todo vive en los archivos .json de app/src/main/assets
 *  - tutoriales.json  rutas y tutoriales paso a paso
 *  - medidas.json     cómo tomar cada medida
 *  - glosario.json    glosario de costura
 *  - trucos.json      trucos por categoría
 * Se lee con org.json (incluido en Android, sin dependencias extra).
 */

data class Route(val id: String, val name: String, val description: String)

data class Step(val text: String, val illustration: String)

data class Tutorial(
    val id: String,
    val route: String,
    val title: String,
    val level: String,
    val minutes: Int,
    val materials: List<String>,
    val steps: List<Step>,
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

    val routes: List<Route> by lazy {
        read("tutoriales.json").getJSONArray("rutas").objects().map {
            Route(it.getString("id"), it.getString("nombre"), it.optString("descripcion"))
        }
    }

    val tutorials: List<Tutorial> by lazy {
        read("tutoriales.json").getJSONArray("tutoriales").objects().map { t ->
            Tutorial(
                id = t.getString("id"),
                route = t.getString("ruta"),
                title = t.getString("titulo"),
                level = t.getString("nivel"),
                minutes = t.optInt("tiempo_min", 0),
                materials = t.optJSONArray("materiales")?.strings() ?: emptyList(),
                steps = t.getJSONArray("pasos").objects().map {
                    Step(it.getString("texto"), it.optString("ilustracion", ""))
                },
            )
        }
    }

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
