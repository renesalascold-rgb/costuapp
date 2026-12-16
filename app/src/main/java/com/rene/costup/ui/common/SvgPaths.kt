package com.rene.costup.ui.common

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.vector.PathParser
import kotlin.math.min

/** Los dibujos de la app se escriben como trazos SVG; se leen una sola vez y se guardan. */
private val cache = HashMap<String, Path>()

fun svgPath(d: String): Path = synchronized(cache) { cache.getOrPut(d) { PathParser().parsePathString(d).toPath() } }

/** Dibuja en coordenadas de [box], centrado y escalado para que quepa completo en el lienzo. */
fun DrawScope.inBox(box: Rect, block: DrawScope.() -> Unit) {
    val k = min(size.width / box.width, size.height / box.height)
    val dx = (size.width - box.width * k) / 2 - box.left * k
    val dy = (size.height - box.height * k) / 2 - box.top * k
    withTransform({ translate(dx, dy); scale(k, k, Offset.Zero) }, block)
}
