package com.rene.costup.ui.common

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import com.rene.costup.pattern.Garment
import com.rene.costup.pattern.GarmentType

/** Dibujo de la prenda terminada para la galería de moldes (lienzo lógico de 200 × 240). */
@Composable
fun GarmentArt(garment: Garment, modifier: Modifier = Modifier) {
    val box = if (garment.type == GarmentType.TOPS) Rect(14f, 4f, 186f, 236f) else Rect(30f, 4f, 170f, 236f)
    Canvas(modifier) { inBox(box) { garment(garment) } }
}

private fun DrawScope.line(d: String, c: Color, w: Float = 2f) =
    drawPath(svgPath(d), c, style = Stroke(w, cap = StrokeCap.Round))

private fun DrawScope.garment(g: Garment) {
    val shade = Color(0x33000000)
    when (g) {
        Garment.VEST -> {
            val cloth = Color(0xFF33407A); val seam = Color(0xFF8C99D6)
            drawPath(svgPath("M78 18C88 28 112 28 122 18L126 60L100 110L74 60Z"), Color(0xFFB9A7A5))
            drawPath(svgPath("M56 28L80 16C82 50 90 84 101 106V198L80 216L44 192C48 164 48 132 42 98C58 84 62 58 56 28Z"), cloth)
            drawPath(svgPath("M144 28L120 16C118 50 110 84 97 106V198L120 216L156 192C152 164 152 132 158 98C142 84 138 58 144 28Z"), cloth)
            drawPath(svgPath("M97 106V198L100 195V100Z"), shade)
            line("M97 106V198", seam, 1.6f)
            line("M72 128C72 148 71 168 74 190M128 128C128 148 129 168 126 190", seam, 1.4f)
            line("M56 168L86 163M144 168L114 163", seam, 4f)
            line("M116 124L136 120", seam, 3f)
            for (i in 0..4) drawCircle(Color.White, 2.8f, Offset(104f, 114f + i * 18f))
        }
        Garment.VEST_DOUBLE -> {
            val cloth = Color(0xFF4A4A52); val seam = Color(0xFFB4B4BE)
            drawPath(svgPath("M78 18C88 28 112 28 122 18L126 60L100 110L74 60Z"), Color(0xFFB9A7A5))
            drawPath(svgPath("M144 28L120 16C116 56 96 92 72 112V204H154C152 170 152 132 158 98C142 84 138 58 144 28Z"), cloth)
            drawPath(svgPath("M56 28L80 16C84 56 104 92 128 112V198Q128 204 122 204H46C48 170 48 132 42 98C58 84 62 58 56 28Z"), cloth)
            line("M80 16C84 56 104 92 128 112V198Q128 204 122 204H46", seam, 1.6f)
            line("M62 128C62 150 61 176 63 202M141 128C141 150 142 176 140 202", seam, 1.4f)
            line("M52 170L74 167M134 167L150 170", seam, 4f)
            for (i in 0..2) for (x in listOf(82f, 116f)) drawCircle(Color.White, 3.2f, Offset(x, 128f + i * 27f))
        }
        Garment.VEST_WORK -> {
            val cloth = Color(0xFF4E6C94); val seam = Color(0xFFF0B46A)
            drawPath(svgPath("M78 18C88 28 112 28 122 18L122 40L100 78L78 40Z"), Color(0xFFB9A7A5))
            drawPath(svgPath("M52 28L80 16C82 40 90 62 101 76V216H42C43 180 43 140 40 100C54 86 58 60 52 28Z"), cloth)
            drawPath(svgPath("M148 28L120 16C118 40 110 62 97 76V216H158C157 180 157 140 160 100C146 86 142 60 148 28Z"), cloth)
            drawPath(svgPath("M97 76V216H100V72Z"), shade)
            line("M97 76V216M44 210H156", seam, 1.5f)
            line("M52 150H88V196H52ZM112 150H148V196H112ZM52 157H88M112 157H148", seam, 1.5f)
            for (i in 0..4) drawCircle(Color.White, 2.8f, Offset(104f, 86f + i * 28f))
        }
        Garment.TEE -> {
            val body = "M76 22C86 36 114 36 124 22L150 32L180 82L154 96L148 84V214H52V84L46 96L20 82L50 32Z"
            drawPath(svgPath(body), Color(0xFFFFFDF8))
            drawPath(svgPath("M76 22C86 36 114 36 124 22C112 26 88 26 76 22Z"), Color(0xFFCDBDB9))
            line("M71 24C84 43 116 43 129 24", Color(0xFFA59490), 1.5f)
            line("M52 84C54 62 52 46 50 32M148 84C146 62 148 46 150 32M53 208H147M24 76L50 90M176 76L150 90", Color(0xFFA59490), 1.5f)
            line(body, Color(0xFF241314), 1.6f)
        }
        Garment.CUBAN -> {
            val body = svgPath("M74 22L126 22L154 34L184 92L156 106L150 94V214H50V94L44 106L16 92L46 34Z")
            drawPath(body, Color(0xFF2E6E73))
            clipPath(body) { for (i in 0..20) line("M${20 + i * 8} 14V220", Color(0x66FFF3DC), 1.6f) }
            drawPath(svgPath("M78 20H122L100 66Z"), Color(0xFFB9A7A5))
            drawPath(svgPath("M78 18L66 30L76 58L88 50L100 72L80 22Z"), Color(0xFF3B8589))
            drawPath(svgPath("M122 18L134 30L124 58L112 50L100 72L120 22Z"), Color(0xFF3B8589))
            val seam = Color(0xFFFFF3DC)
            line("M78 18L66 30L76 58L88 50L100 72M122 18L134 30L124 58L112 50L100 72V214", seam, 1.5f)
            line("M50 94C53 70 50 52 46 34M150 94C147 70 150 52 154 34M116 92H138V114L127 120L116 114Z", seam, 1.4f)
            for (i in 0..4) drawCircle(Color.White, 2.6f, Offset(94f, 84f + i * 28f))
            drawPath(body, Color(0xFF241314), style = Stroke(1.6f))
        }
        Garment.SHIRT -> {
            val cloth = Color(0xFFBFD3EA); val seam = Color(0xFF6484AC); val ink = Color(0xFF241314)
            val left = "M50 34C36 44 30 84 22 176L46 180L58 96Z"; val right = "M150 34C164 44 170 84 178 176L154 180L142 96Z"
            drawPath(svgPath(left), Color(0xFFA9C1DC)); drawPath(svgPath(right), Color(0xFFA9C1DC))
            val body = "M76 26L124 26L150 34L146 96V196C130 198 124 214 100 214C76 214 70 198 54 196V96L50 34Z"
            drawPath(svgPath(body), cloth)
            line(left, ink, 1.4f); line(right, ink, 1.4f); line(body, ink, 1.6f)
            drawPath(svgPath("M80 18H120L100 40Z"), Color(0xFF8DA9C9))
            drawPath(svgPath("M80 16L70 28L82 52L100 38Z"), Color(0xFFD6E4F4)); drawPath(svgPath("M120 16L130 28L118 52L100 38Z"), Color(0xFFD6E4F4))
            line("M80 16L70 28L82 52L100 38L118 52L130 28L120 16", ink, 1.4f)
            line("M95 44V213M105 44V213", seam, 1.3f)
            line("M23 164L47 168M177 164L153 168M114 84H136V106L125 112L114 106Z", seam, 1.4f)
            for (i in 0..5) drawCircle(Color.White, 2.4f, Offset(100f, 58f + i * 25f))
        }
        else -> {
            val (body, seam) = when (g) {
                Garment.PLEATED_TWO -> Color(0xFF34343C) to Color(0xFFA5A5B0)
                Garment.PLEATED_ONE -> Color(0xFFFFFDF8) to Color(0xFFA59490)
                Garment.BARREL -> Color(0xFF85858C) to Color(0xFFE9E9EE)
                Garment.STRAIGHT -> Color(0xFFB59B6E) to Color(0xFF6A5531)
                Garment.ELASTIC -> Color(0xFF6F7A4C) to Color(0xFFDDE3C2)
                Garment.BERMUDA -> Color(0xFF33407A) to Color(0xFFB9C3EE)
                else -> Color(0xFF4E6C94) to Color(0xFFC6D6EC)
            }
            val d = when (g) {
                Garment.PLEATED_TWO -> "M68 14H132C139 60 148 130 151 228H104L100 94L96 228H49C52 130 61 60 68 14Z"
                Garment.PLEATED_ONE -> "M70 14H130C138 60 142 130 138 228H106L100 94L94 228H62C58 130 62 60 70 14Z"
                Garment.BARREL -> "M70 14H130C143 56 172 136 142 228H106L100 96L94 228H58C28 136 57 56 70 14Z"
                Garment.BERMUDA -> "M66 44H134C142 80 148 116 152 166H105L100 120L95 166H48C52 116 58 80 66 44Z"
                Garment.ELASTIC -> "M66 14H134C142 60 146 130 136 228H106L100 96L94 228H64C54 130 58 60 66 14Z"
                else -> "M70 14H130C136 56 136 130 132 228H108L100 90L92 228H68C64 130 64 56 70 14Z"
            }
            val p = svgPath(d)
            drawPath(p, body)
            clipPath(p) {
                if (g == Garment.BARREL) {
                    for (i in -8..8) {
                        val t = i * 8f
                        line("M${100 + t * 0.55f} 14C${100 + t} 80 ${100 + t * 1.15f} 150 ${100 + t} 230", Color(0x99FFFFFF), 1.1f)
                    }
                    drawPath(svgPath("M122 24C138 60 152 100 152 150L176 150L140 14Z"), shade)
                    drawPath(svgPath("M78 24C62 60 48 100 48 150L24 150L60 14Z"), shade)
                }
                val top = if (g == Garment.BERMUDA) 30f else 0f
                drawPath(svgPath("M100 ${94 + top}L104 228H118C114 170 108 120 100 ${94 + top}Z"), shade)
                drawPath(svgPath("M60 ${14 + top}H140V${25 + top}H60Z"), shade)
            }
            if (g == Garment.BERMUDA) {
                line("M65 55H135M100 55V120M100 55C110 70 110 86 100 98", seam, 1.4f)
                line("M84 55L78 100M116 55L122 100M70 62L63 92M130 62L137 92M50 158H95M105 158H150", seam, 1.6f)
                drawPath(p, Color(0xFF241314), style = Stroke(1.6f))
                drawCircle(seam, 2f, Offset(100f, 49.5f))
                return
            }
            line("M69 25H131", seam, 1.4f)
            line(if (g == Garment.ELASTIC) "M100 25V94" else "M100 25V94M100 25C110 42 110 60 100 72", seam, 1.4f)
            when (g) {
                Garment.PLEATED_TWO -> { line("M86 25L81 70M78 25L72 58M114 25L119 70M122 25L128 58", seam, 1.6f); line("M80 74C76 130 74 180 73 226M120 74C124 130 126 180 127 226", seam.copy(alpha = .55f), 1.2f) }
                Garment.PLEATED_ONE -> line("M84 25C80 90 78 160 78 226M116 25C120 90 122 160 122 226", seam, 1.6f)
                Garment.BARREL -> line("M78 25C62 62 48 102 47 150M122 25C138 62 152 102 153 150", seam, 2f)
                Garment.STRAIGHT -> line("M80 25L68 56M120 25L132 56M84 70C82 130 80 180 80 226M116 70C118 130 120 180 120 226", seam, 1.4f)
                Garment.ELASTIC -> {
                    for (i in 0..9) line("M${70 + i * 6.6f} 15V24", seam, 1.2f)
                    line("M67 36L62 70M133 36L138 70", seam, 1.6f)
                    line("M96 20C92 34 94 44 90 52M104 20C108 34 105 46 110 56", Color.White, 2.4f)
                }
                else -> line("M84 25L82 46M116 25L118 46", seam, 1.6f)
            }
            drawPath(p, Color(0xFF241314), style = Stroke(1.6f))
            if (g != Garment.ELASTIC) drawCircle(seam, 2f, Offset(100f, 19.5f))
        }
    }
}
