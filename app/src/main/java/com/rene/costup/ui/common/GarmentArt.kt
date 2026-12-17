package com.rene.costup.ui.common

import android.content.res.Resources
import android.graphics.BitmapFactory
import android.util.LruCache
import androidx.annotation.DrawableRes
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Spacer
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import com.rene.costup.R
import com.rene.costup.ui.theme.Taller
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/** Figurín de un diseño y el color del parche donde se muestra. */
private class Figure(@DrawableRes val art: Int, field: Long) {
    val field = Color(field)
}

/* Los figurines se dibujan con arte/mujer.py y arte/hombre.py; su nombre es d_<id del diseño>. */
private val figures = mapOf(
    "vestido_linea_a" to Figure(R.drawable.d_vestido_linea_a, 0xFFFFCFB3),
    "vestido_entallado" to Figure(R.drawable.d_vestido_entallado, 0xFFBFE3D3),
    "vestido_cruzado" to Figure(R.drawable.d_vestido_cruzado, 0xFFFBC0D2),
    "vestido_vuelo" to Figure(R.drawable.d_vestido_vuelo, 0xFFBCD3F2),
    "vestido_globo" to Figure(R.drawable.d_vestido_globo, 0xFFBFE3D3),
    "vestido_camisero" to Figure(R.drawable.d_vestido_camisero, 0xFFF2635A),
    "vestido_lencero" to Figure(R.drawable.d_vestido_lencero, 0xFF33407A),
    "vestido_olanes" to Figure(R.drawable.d_vestido_olanes, 0xFFD6C8F5),
    "vestido_campesino" to Figure(R.drawable.d_vestido_campesino, 0xFF2F7D6B),
    "blusa_sin_manga" to Figure(R.drawable.d_blusa_sin_manga, 0xFF1F6F74),
    "blusa_manga_corta" to Figure(R.drawable.d_blusa_manga_corta, 0xFF2F7D6B),
    "blusa_kimono" to Figure(R.drawable.d_blusa_kimono, 0xFFFBC0D2),
    "blusa_manga_globo" to Figure(R.drawable.d_blusa_manga_globo, 0xFFBCD3F2),
    "camisa_mujer" to Figure(R.drawable.d_camisa_mujer, 0xFF2F7D6B),
    "blusa_cruzada" to Figure(R.drawable.d_blusa_cruzada, 0xFF33407A),
    "blusa_peplum" to Figure(R.drawable.d_blusa_peplum, 0xFFBFE3D3),
    "blusa_campesina" to Figure(R.drawable.d_blusa_campesina, 0xFFF5A524),
    "top_tirantes" to Figure(R.drawable.d_top_tirantes, 0xFFF2635A),
    "kimono_abierto" to Figure(R.drawable.d_kimono_abierto, 0xFFBFE3D3),
    "chaleco_mujer" to Figure(R.drawable.d_chaleco_mujer, 0xFF2F7D6B),
    "falda_linea_a" to Figure(R.drawable.d_falda_linea_a, 0xFFD6C8F5),
    "falda_recta" to Figure(R.drawable.d_falda_recta, 0xFFF2635A),
    "falda_media_campana" to Figure(R.drawable.d_falda_media_campana, 0xFF1F6F74),
    "falda_campana" to Figure(R.drawable.d_falda_campana, 0xFFFFCFB3),
    "falda_olanes" to Figure(R.drawable.d_falda_olanes, 0xFFBCD3F2),
    "falda_cruzada" to Figure(R.drawable.d_falda_cruzada, 0xFFBFE3D3),
    "falda_tableada" to Figure(R.drawable.d_falda_tableada, 0xFFFBC0D2),
    "falda_sirena" to Figure(R.drawable.d_falda_sirena, 0xFFBFE3D3),
    "falda_satinada" to Figure(R.drawable.d_falda_satinada, 0xFF33407A),
    "pantalon_tiro_alto" to Figure(R.drawable.d_pantalon_tiro_alto, 0xFFBCD3F2),
    "palazzo_resorte" to Figure(R.drawable.d_palazzo_resorte, 0xFFD6C8F5),
    "short_resorte_mujer" to Figure(R.drawable.d_short_resorte_mujer, 0xFFFBC0D2),
    "pantalon_basico" to Figure(R.drawable.d_pantalon_basico, 0xFFD6C8F5),
    "pantalon_acampanado" to Figure(R.drawable.d_pantalon_acampanado, 0xFFF5A524),
    "pantalon_culotte" to Figure(R.drawable.d_pantalon_culotte, 0xFF1F6F74),
    "pantalon_dos_pinzas" to Figure(R.drawable.d_pantalon_dos_pinzas, 0xFFFFCFB3),
    "pantalon_una_pinza" to Figure(R.drawable.d_pantalon_una_pinza, 0xFF1F6F74),
    "pantalon_barril" to Figure(R.drawable.d_pantalon_barril, 0xFFF2635A),
    "pantalon_recto" to Figure(R.drawable.d_pantalon_recto, 0xFFBCD3F2),
    "pantalon_resorte" to Figure(R.drawable.d_pantalon_resorte, 0xFFFFCFB3),
    "bermuda_pinza" to Figure(R.drawable.d_bermuda_pinza, 0xFFF5A524),
    "short_resorte_hombre" to Figure(R.drawable.d_short_resorte_hombre, 0xFFBFE3D3),
    "chaleco_clasico" to Figure(R.drawable.d_chaleco_clasico, 0xFFFBC0D2),
    "chaleco_cruzado" to Figure(R.drawable.d_chaleco_cruzado, 0xFFF2635A),
    "chaleco_trabajo" to Figure(R.drawable.d_chaleco_trabajo, 0xFFF5A524),
    "playera_basica" to Figure(R.drawable.d_playera_basica, 0xFFF2635A),
    "camisa_cubana" to Figure(R.drawable.d_camisa_cubana, 0xFFF5A524),
    "camisa_manga_larga" to Figure(R.drawable.d_camisa_manga_larga, 0xFF2F7D6B),
    "sudadera" to Figure(R.drawable.d_sudadera, 0xFF33407A),
    "sudadera_capucha" to Figure(R.drawable.d_sudadera_capucha, 0xFFBCD3F2),
    "chamarra_bomber" to Figure(R.drawable.d_chamarra_bomber, 0xFFF2635A),
    "guayabera" to Figure(R.drawable.d_guayabera, 0xFF1F6F74),
    "camisa_cuello_mao" to Figure(R.drawable.d_camisa_cuello_mao, 0xFF33407A),
    "sobrecamisa" to Figure(R.drawable.d_sobrecamisa, 0xFFBCD3F2),
    "playera_polo" to Figure(R.drawable.d_playera_polo, 0xFFBFE3D3),
    "playera_sin_manga" to Figure(R.drawable.d_playera_sin_manga, 0xFFF5A524),
    "pantalon_cargo" to Figure(R.drawable.d_pantalon_cargo, 0xFFD6C8F5),
    "jogger" to Figure(R.drawable.d_jogger, 0xFFFBC0D2),
    "boxer_tela" to Figure(R.drawable.d_boxer_tela, 0xFF33407A),
)

/** Color del parche de un diseño. */
fun fieldOf(id: String): Color = figures[id]?.field ?: Taller.Tape

/** Los últimos figurines que se vieron, para no volver a leerlos al subir y bajar. */
private val recent = LruCache<Int, ImageBitmap>(18)

private fun read(res: Resources, id: Int): ImageBitmap {
    val bitmap = BitmapFactory.decodeResource(res, id, BitmapFactory.Options().apply { inScaled = false })
    bitmap.setHasMipMap(true) // se ven más chicos que el original: así no salen dientes en las orillas
    return bitmap.asImageBitmap().also { recent.put(id, it) }
}

/** Figurín del diseño [id], apoyado en la orilla de abajo. Se lee fuera del hilo principal. */
@Composable
fun GarmentArt(id: String, modifier: Modifier = Modifier, alignment: Alignment = Alignment.BottomCenter) {
    val art = figures[id]?.art ?: return
    val res = LocalContext.current.resources
    val image by produceState<ImageBitmap?>(recent.get(art), art) {
        value = recent.get(art) ?: withContext(Dispatchers.IO) { read(res, art) }
    }
    // Si ya estaba leído aparece de inmediato; si no, entra suave.
    val shown by animateFloatAsState(if (image != null) 1f else 0f, tween(160), label = "figurín")
    image?.let { Image(it, contentDescription = null, modifier, alignment, ContentScale.Fit, alpha = shown) } ?: Spacer(modifier)
}
