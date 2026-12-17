package com.rene.costup.ui.measure

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.PathMeasure
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.rene.costup.ui.common.inBox
import com.rene.costup.ui.common.svgPath
import com.rene.costup.ui.theme.Taller

private enum class Scene { FRONT, BACK, SEATED, TROUSERS }

/** Cómo se dibuja una medida: por dónde pasa la cinta y qué parte de la figura se encuadra. */
private class Spec(
    val box: Rect,
    val tape: String? = null,
    val behind: String? = null,
    val scene: Scene = Scene.FRONT,
    val cord: Boolean = false,
    val book: Boolean = false,
    val headBook: Boolean = false,
)

private fun box(x: Int, y: Int, w: Int, h: Int) = Rect(x.toFloat(), y.toFloat(), (x + w).toFloat(), (y + h).toFloat())

/** Cinta que rodea el cuerpo: mitad de enfrente y mitad que pasa por atrás. */
private fun ring(cx: Int, cy: Int, rx: Int, ry: Int, b: Rect) = Spec(
    b,
    tape = "M${cx - rx} ${cy}A$rx $ry 0 0 0 ${cx + rx} $cy",
    behind = "M${cx - rx} ${cy}A$rx $ry 0 0 1 ${cx + rx} $cy",
)

/** Las llaves son los id de medida (MeasurementKey.id), más "preparacion". */
private val specs = mapOf(
    "preparacion" to Spec(box(60, 180, 280, 320), cord = true),
    "cintura" to ring(200, 335, 58, 12, box(70, 215, 260, 250)),
    "cadera" to ring(200, 430, 77, 14, box(60, 300, 280, 260)),
    "altura_cadera" to Spec(box(70, 265, 290, 250), tape = "M263 335C266 365 283 395 285 430", cord = true),
    "muslo" to ring(240, 505, 38, 9, box(90, 400, 260, 250)),
    "rodilla" to ring(236, 655, 27, 7, box(90, 540, 260, 240)),
    "largo_exterior" to Spec(box(40, 300, 330, 590), tape = "M263 335C266 370 284 395 285 430C288 560 279 700 274 860", cord = true),
    "entrepierna" to Spec(box(50, 420, 300, 470), tape = "M200 471V862", book = true),
    "tiro" to Spec(box(40, 200, 370, 410), tape = "M168 326V434", scene = Scene.SEATED),
    "bajo" to Spec(box(60, 20, 280, 590), tape = "M210 556H306", scene = Scene.TROUSERS),
    "estatura" to Spec(box(20, 0, 380, 890), tape = "M352 27V864", headBook = true),
    "cuello" to ring(200, 143, 22, 6, box(90, 30, 220, 210)),
    "hombros" to Spec(box(70, 80, 260, 250), tape = "M113 178C150 160 250 160 287 178", scene = Scene.BACK),
    "talle_espalda" to Spec(box(70, 90, 260, 300), tape = "M200 142V335", scene = Scene.BACK, cord = true),
    "pecho" to ring(200, 232, 72, 13, box(60, 110, 280, 260)),
    "manga" to Spec(box(170, 140, 240, 340), tape = "M291 180C314 205 322 300 336 360C343 395 349 425 351 448"),
    "brazo" to ring(297, 258, 23, 7, box(200, 160, 180, 190)),
    "largo_camisa" to Spec(box(70, 110, 260, 370), tape = "M226 158C230 200 228 260 226 330V442"),
)

/** Medidas que cambian de lugar o solo existen en la figura de mujer. */
private val womenSpecs = mapOf(
    "cintura" to ring(200, 335, 48, 10, box(70, 215, 260, 250)),
    "cadera" to ring(200, 432, 80, 14, box(60, 300, 280, 260)),
    "altura_cadera" to Spec(box(70, 265, 290, 250), tape = "M252 335C254 366 284 398 287 432", cord = true),
    "largo_exterior" to Spec(box(40, 300, 330, 590), tape = "M252 335C254 366 284 398 287 432C290 560 280 700 274 860", cord = true),
    "largo_falda" to Spec(box(40, 300, 330, 440), tape = "M252 335C254 366 284 398 287 432C289 500 284 580 278 660", cord = true),
    "hombros" to Spec(box(70, 80, 260, 250), tape = "M124 180C156 162 244 162 276 180", scene = Scene.BACK),
    "talle_delantero" to Spec(box(70, 110, 260, 290), tape = "M221 157C224 190 232 214 232 242C231 276 226 306 225 335", cord = true),
    "altura_busto" to Spec(box(70, 100, 260, 240), tape = "M221 157C224 190 232 214 232 242"),
    "separacion_busto" to Spec(box(90, 140, 220, 200), tape = "M168 242H232"),
    "pecho" to ring(200, 240, 68, 14, box(60, 120, 280, 250)),
    "cuello" to ring(200, 143, 18, 5, box(90, 30, 220, 210)),
    "brazo" to ring(285, 258, 21, 7, box(190, 160, 180, 190)),
    "manga" to Spec(box(160, 140, 240, 340), tape = "M279 180C299 205 308 300 322 360C330 395 335 425 338 448"),
)

private val womenOnly = setOf("largo_falda", "talle_delantero", "altura_busto", "separacion_busto")

private const val HALF_W = "M199 122H213C213 148 220 156 238 163C254 168 268 169 279 183L260 232C266 252 264 272 257 288C249 306 246 320 246 335C247 368 277 396 279 434C281 484 273 540 262 600C256 640 259 660 259 690C260 730 248 780 244 825L246 840C262 848 270 862 258 864H222C216 850 221 838 221 825C220 780 212 730 214 690C214 660 212 640 212 600C210 550 206 500 199 470Z"
private const val ARM_W = "M262 170C286 172 295 192 299 225C305 270 314 310 320 350C327 390 333 420 337 446C342 462 340 486 332 491C324 493 318 476 318 452C311 420 298 390 292 350C285 310 277 270 262 232Z"
private const val TOP_W = "M199 200C214 203 227 192 231 166L242 167C245 196 252 220 261 235C266 252 264 272 258 285H199Z"
private const val SHORTS_W = "M199 345H247C253 372 277 398 279 434C281 466 280 495 277 520L207 520C206 503 204 488 199 470Z"

private const val HALF = "M199 122H217C217 148 224 154 244 160C262 165 278 164 291 180L268 232C266 270 256 300 256 335C256 370 272 395 274 430C278 480 272 540 262 600C256 640 259 660 259 690C260 730 248 780 244 825L246 840C262 848 270 862 258 864H222C216 850 221 838 221 825C220 780 212 730 214 690C214 660 212 640 212 600C210 550 206 500 199 470Z"
private const val ARM = "M270 166C298 168 308 190 312 225C318 270 326 310 332 350C339 390 344 420 348 446C353 462 351 488 342 493C333 495 328 476 328 452C320 420 308 390 302 350C294 310 284 270 268 232Z"
private const val SHORTS = "M199 345H256C260 370 273 395 274 430C277 465 276 495 273 526L207 526C206 505 204 488 199 470Z"
private const val SEATED = "M150 126H188C190 150 214 165 216 215C218 260 208 290 212 330C214 345 216 352 224 356L330 350C354 350 364 366 362 390C360 440 350 500 346 560C362 572 386 574 388 588H312C310 560 316 500 312 452C310 436 306 434 296 434H160C130 434 118 412 122 382C124 350 140 330 136 300C130 260 118 230 120 190C122 160 148 155 150 126Z"

private val Skin = Color(0xFFFFE9D6)
private val SkinShade = Color(0xFFE9B999)
private val Crease = Color(0xFFD9A380)
private val Hair = Color(0xFF33191A)
private val Cloth = Color(0xFF33407A)
private val Band = Color(0xFF5565A8)

private fun DrawScope.fill(d: String, c: Color) = drawPath(svgPath(d), c)
private fun DrawScope.stroke(d: String, c: Color, w: Float) =
    drawPath(svgPath(d), c, style = Stroke(w, cap = StrokeCap.Round, join = StrokeJoin.Round))

private fun DrawScope.floor(y: Float) = drawRect(Color(0x29000000), Offset(-1500f, y), Size(4000f, 2000f))

/** Figura que muestra dónde va la cinta para la medida [id]. La cinta se extiende al aparecer. */
@Composable
fun MeasureFigure(id: String, description: String, view: String, modifier: Modifier = Modifier, woman: Boolean = false) {
    val female = woman || id in womenOnly
    val spec = womenSpecs[id]?.takeIf { female } ?: specs[id] ?: specs.getValue("preparacion")
    val move = tween<Float>(450)
    val l by animateFloatAsState(spec.box.left, move, label = "x")
    val t by animateFloatAsState(spec.box.top, move, label = "y")
    val r by animateFloatAsState(spec.box.right, move, label = "x2")
    val b by animateFloatAsState(spec.box.bottom, move, label = "y2")
    val drawn = remember(id) { Animatable(0f) }
    LaunchedEffect(id) { drawn.animateTo(1f, tween(1100)) }

    Box(modifier.background(Taller.Red).clipToBounds().semantics { contentDescription = description }) {
        Canvas(Modifier.fillMaxSize()) {
            inBox(Rect(l, t, r, b)) {
                when (spec.scene) {
                    Scene.SEATED -> seated()
                    Scene.TROUSERS -> trousers()
                    else -> if (female) standingWoman(spec) else standing(spec)
                }
                spec.tape?.let { tape(it, drawn.value, pin = spec.behind == null && spec.scene != Scene.TROUSERS) }
            }
        }
        if (view.isNotBlank()) {
            Text(
                view,
                Modifier.align(Alignment.TopStart).padding(12.dp)
                    .background(Taller.Ink, RoundedCornerShape(6.dp)).padding(horizontal = 10.dp, vertical = 3.dp),
                color = Color.White, style = MaterialTheme.typography.bodySmall,
            )
        }
    }
}

private fun DrawScope.standing(s: Spec) {
    floor(858f)
    s.behind?.let { drawPath(svgPath(it), Taller.Tape.copy(alpha = .75f), style = Stroke(9f)) }
    val skin = Brush.linearGradient(listOf(Skin, SkinShade), Offset(200f, 0f), Offset(350f, 0f))
    fun half() {
        drawPath(svgPath(ARM), skin)
        drawPath(svgPath(HALF), skin)
        fill(SHORTS, Cloth)
        fill("M199 345H257L258 354H199Z", Band)
    }
    half()
    scale(-1f, 1f, Offset(200f, 0f)) { half() }
    fill("M182 124C190 134 210 134 218 124V136C208 144 192 144 182 136Z", Crease.copy(alpha = .6f))
    drawOval(Skin, Offset(163f, 29f), Size(74f, 96f))
    if (s.scene == Scene.BACK) {
        fill("M162 80C160 10 240 10 238 80C238 106 226 120 200 120C174 120 162 106 162 80Z", Hair)
        if (!s.cord) stroke("M200 190V330", Crease.copy(alpha = .7f), 3f)
    } else {
        fill("M162 80C156 14 244 14 238 80C234 60 226 52 214 50C196 56 172 54 162 80Z", Hair)
        drawCircle(Hair, 3f, Offset(186f, 80f)); drawCircle(Hair, 3f, Offset(214f, 80f))
        stroke("M190 102C196 107 204 107 210 102", Color(0xFFB0664F), 3f)
        stroke("M150 226C164 240 186 240 198 230C214 240 236 240 250 226", Crease.copy(alpha = .7f), 2.5f)
        drawOval(Color(0xFFC98E6C), Offset(197.5f, 330f), Size(5f, 8f))
    }
    props(s, 56)
}

/** Listón de la cintura y libros, iguales en las dos figuras. */
private fun DrawScope.props(s: Spec, waist: Int) {
    if (s.cord) {
        stroke("M${200 - waist} 335A$waist 10 0 0 0 ${200 + waist} 335", Color.White, 6f)
        if (s.scene == Scene.FRONT) stroke("M200 345L191 367M200 345L210 365", Color.White, 4f)
    }
    if (s.book) {
        fill("M172 470H228V483H172Z", Color.White)
        stroke("M172 476.5H228", Taller.Ink, 1.5f)
    }
    if (s.headBook) fill("M170 17H362V28H170Z", Color.White)
}

private fun DrawScope.standingWoman(s: Spec) {
    floor(858f)
    val back = s.scene == Scene.BACK
    if (!back) fill("M160 80C152 130 150 168 160 196H240C250 168 248 130 240 80Z", Hair)
    s.behind?.let { drawPath(svgPath(it), Taller.Tape.copy(alpha = .75f), style = Stroke(9f)) }
    val skin = Brush.linearGradient(listOf(Skin, SkinShade), Offset(200f, 0f), Offset(340f, 0f))
    fun half() {
        drawPath(svgPath(ARM_W), skin)
        drawPath(svgPath(HALF_W), skin)
        fill(TOP_W, Cloth)
        fill("M199 276H261L258 285H199Z", Band)
        fill(SHORTS_W, Cloth)
        fill("M199 345H247L250 354H199Z", Band)
    }
    half()
    scale(-1f, 1f, Offset(200f, 0f)) { half() }
    fill("M186 124C192 133 208 133 214 124V135C206 143 194 143 186 135Z", Crease.copy(alpha = .6f))
    drawOval(Skin, Offset(165f, 30f), Size(70f, 94f))
    if (back) {
        // Pelo recogido: deja ver la nuca, que es donde empieza el talle.
        fill("M163 80C160 12 240 12 237 80C237 106 226 120 200 120C174 120 163 106 163 80Z", Hair)
        drawCircle(Hair, 19f, Offset(200f, 24f))
        if (!s.cord) stroke("M200 190V270", Band, 3f)
    } else {
        fill("M161 92C152 12 248 12 239 92C238 66 226 50 206 46C190 60 170 66 161 92Z", Hair)
        drawCircle(Hair, 3f, Offset(187f, 82f)); drawCircle(Hair, 3f, Offset(213f, 82f))
        stroke("M190 103C196 109 204 109 210 103", Color(0xFFB0664F), 3.5f)
        stroke("M151 252C162 268 186 268 197 254C214 268 238 268 249 252", Band, 3f)
        drawOval(Color(0xFFC98E6C), Offset(197.5f, 322f), Size(5f, 8f))
    }
    props(s, 46)
}

private fun DrawScope.seated() {
    floor(588f)
    fill("M84 215H98V588H84ZM84 434H298V449H84ZM276 440H289V588H276Z", Taller.RedDeep)
    drawOval(Color(0xFFFFE1CA), Offset(136f, 36f), Size(76f, 92f))
    fill("M204 52C190 28 138 30 134 76C134 100 142 112 152 116C150 92 160 74 204 52Z", Hair)
    fill("M210 78L220 92L210 96Z", Color(0xFFFFE1CA))
    fill(SEATED, Color(0xFFFFE1CA))
    clipPath(svgPath(SEATED)) { fill("M100 326H222L290 340V440H100Z", Cloth) }
    stroke("M134 326H212", Color.White, 5f)
    stroke("M172 194C170 236 178 262 200 288C226 310 256 322 284 338", SkinShade, 27f)
}

private fun DrawScope.trousers() {
    drawRect(Color(0x1A000000), Offset(-1500f, -1500f), Size(4000f, 4000f))
    fill("M126 58H286C296 138 306 308 312 570H218L206 200L194 570H102C106 308 116 138 126 58Z", Color(0x40000000))
    fill("M120 50H280C290 130 300 300 306 562H210L200 190L190 562H94C100 300 110 130 120 50Z", Color(0xFF34343C))
    fill("M119 50H281L283 72H117Z", Color(0xFF4B4B55))
    stroke("M200 72V190M200 72C214 100 214 130 200 146M152 72L146 150M166 72L162 140M248 72L254 150M234 72L238 140", Color(0xFF85858F), 2f)
    stroke("M146 150C142 300 141 430 142 560M254 150C258 300 259 430 258 560", Color(0x9985858F), 2f)
    drawCircle(Color(0xFFC9C9D2), 4.5f, Offset(200f, 61f))
}

private fun DrawScope.tape(d: String, progress: Float, pin: Boolean) {
    val pm = PathMeasure().apply { setPath(svgPath(d), false) }
    val p = Path().also { pm.getSegment(0f, pm.length * progress, it, true) }
    drawPath(p, Color(0x405D0C12), style = Stroke(17f))
    drawPath(p, Taller.Tape, style = Stroke(13f))
    drawPath(p, Taller.Ink, style = Stroke(13f, pathEffect = PathEffect.dashPathEffect(floatArrayOf(1.2f, 7f))))
    drawPath(p, Taller.Tape, style = Stroke(5f))
    if (pin) pm.getPosition(0f).let {
        drawCircle(Color.White, 8f, it)
        drawCircle(Taller.Ink, 8f, it, style = Stroke(2.5f))
    }
}
