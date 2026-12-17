package com.rene.costup.ui.common

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import com.rene.costup.R

/*
 * Ilustraciones de los tutoriales. Son vectores de 200 × 140 sin fondo, hechos con arte/pasos.py.
 * assets/tutoriales.json elige cada una con el campo "ilustracion".
 * Claves del dibujo: con puntitos = derecho de la tela, liso = revés, hilo amarillo = por dónde se cose.
 */
private val drawings = mapOf(
    "maquina" to R.drawable.t_maquina,
    "carrete" to R.drawable.t_carrete,
    "enhebrado" to R.drawable.t_enhebrado,
    "aguja_enhebrar" to R.drawable.t_aguja_enhebrar,
    "canilla_devanar" to R.drawable.t_canilla_devanar,
    "canilla_colocar" to R.drawable.t_canilla_colocar,
    "subir_hilo_canilla" to R.drawable.t_subir_hilo_canilla,
    "tension" to R.drawable.t_tension,
    "nudo" to R.drawable.t_nudo,
    "hilvan" to R.drawable.t_hilvan,
    "punto_atras" to R.drawable.t_punto_atras,
    "punto_escondido" to R.drawable.t_punto_escondido,
    "alfileres" to R.drawable.t_alfileres,
    "costura_recta" to R.drawable.t_costura_recta,
    "remate" to R.drawable.t_remate,
    "zigzag" to R.drawable.t_zigzag,
    "sobrehilado" to R.drawable.t_sobrehilado,
    "costura_francesa_1" to R.drawable.t_costura_francesa_1,
    "costura_francesa_2" to R.drawable.t_costura_francesa_2,
    "planchar" to R.drawable.t_planchar,
    "dobladillo" to R.drawable.t_dobladillo,
    "fruncir_lineas" to R.drawable.t_fruncir_lineas,
    "fruncir" to R.drawable.t_fruncir,
    "bies" to R.drawable.t_bies,
    "bies_unir" to R.drawable.t_bies_unir,
    "piquetes" to R.drawable.t_piquetes,
    "sesgo" to R.drawable.t_sesgo,
    "resorte" to R.drawable.t_resorte,
    "resorte_unir" to R.drawable.t_resorte_unir,
    "rib" to R.drawable.t_rib,
    "cierre" to R.drawable.t_cierre,
    "cierre_separable" to R.drawable.t_cierre_separable,
    "boton" to R.drawable.t_boton,
    "ojal" to R.drawable.t_ojal,
    "pinza" to R.drawable.t_pinza,
    "bolsillo_parche" to R.drawable.t_bolsillo_parche,
    "tapa" to R.drawable.t_tapa,
    "medir" to R.drawable.t_medir,
    "molde_tela" to R.drawable.t_molde_tela,
    "corte" to R.drawable.t_corte,
    "marcar" to R.drawable.t_marcar,
    "prueba_manta" to R.drawable.t_prueba_manta,
    "descosedor" to R.drawable.t_descosedor,
    "pantalon_piezas" to R.drawable.t_pantalon_piezas,
    "pantalon_entrepierna" to R.drawable.t_pantalon_entrepierna,
    "pretina" to R.drawable.t_pretina,
    "hombros" to R.drawable.t_hombros,
    "manga" to R.drawable.t_manga,
    "costados" to R.drawable.t_costados,
    "escote" to R.drawable.t_escote,
    "cuello" to R.drawable.t_cuello,
    "aletilla" to R.drawable.t_aletilla,
    "alforzas" to R.drawable.t_alforzas,
    "cinta" to R.drawable.t_cinta,
    "cintura" to R.drawable.t_cintura,
    "cruce" to R.drawable.t_cruce,
    "forro" to R.drawable.t_forro,
    "gajos" to R.drawable.t_gajos,
    "manga_globo" to R.drawable.t_manga_globo,
    "olanes" to R.drawable.t_olanes,
    "raglan" to R.drawable.t_raglan,
    "tablas" to R.drawable.t_tablas,
    "bolsa_canguro" to R.drawable.t_bolsa_canguro,
    "capucha" to R.drawable.t_capucha,
    "bordado" to R.drawable.t_bordado,
    "colgar" to R.drawable.t_colgar,
)

/** Color de fondo de los dibujos de cada ruta. */
fun routeField(route: String): Color = when (route) {
    "maquina" -> Color(0xFFBCD3F2)
    "mano" -> Color(0xFFFBC0D2)
    "costuras" -> Color(0xFFBFE3D3)
    "detalles" -> Color(0xFFD6C8F5)
    "pantalon" -> Color(0xFFFFCFB3)
    else -> Color(0xFFBCD3F2)
}

@Composable
fun Illustration(id: String, field: Color, modifier: Modifier = Modifier, description: String? = null) {
    Box(modifier.background(field), contentAlignment = Alignment.Center) {
        Image(painterResource(drawings[id] ?: R.drawable.t_costura_recta), description, Modifier.fillMaxWidth().aspectRatio(200f / 140f))
    }
}
