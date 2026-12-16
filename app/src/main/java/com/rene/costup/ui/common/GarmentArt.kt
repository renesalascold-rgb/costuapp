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
    val box = if (garment.type == GarmentType.TOPS || garment.type == GarmentType.SKIRTS) Rect(14f, 4f, 186f, 236f) else Rect(30f, 4f, 170f, 236f)
    Canvas(modifier) { inBox(box) { garment(garment) } }
}

private fun DrawScope.line(d: String, c: Color, w: Float = 2f) =
    drawPath(svgPath(d), c, style = Stroke(w, cap = StrokeCap.Round))

private fun DrawScope.shape(d: String, c: Color) {
    drawPath(svgPath(d), c)
    drawPath(svgPath(d), Color(0xFF241314), style = Stroke(1.6f))
}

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
        Garment.PENCIL -> {
            val d = "M72 30H128C138 62 144 96 142 130L136 206H64L58 130C56 96 62 62 72 30Z"
            shape(d, Color(0xFF3A3A42))
            drawPath(svgPath("M71 30H129L131 42H69Z"), shade)
            line("M69 42H131M86 42L83 68M74 42L76 62M114 42L117 68M126 42L124 62", Color(0xFFA5A5B0), 1.6f)
            line("M65 198H135", Color(0xFFA5A5B0), 1.2f)
        }
        Garment.A_LINE -> {
            val d = "M74 30H126C136 70 152 140 170 200C140 212 60 212 30 200C48 140 64 70 74 30Z"
            shape(d, Color(0xFFC8553D))
            drawPath(svgPath("M73 30H127L130 42H70Z"), shade)
            line("M70 42H130M88 42L86 66M112 42L114 66M84 90C78 130 70 170 62 206M116 90C122 130 130 170 138 206M34 193C64 204 136 204 166 193", Color(0xFFFFD9CC), 1.5f)
        }
        Garment.CIRCLE -> {
            val d = "M78 34H122C136 78 160 130 184 178C176 196 164 184 152 198C140 208 128 192 114 206C104 212 96 212 86 206C72 192 60 208 48 198C36 184 24 196 16 178C40 130 64 78 78 34Z"
            shape(d, Color(0xFFE0A526))
            val p = svgPath(d)
            clipPath(p) {
                drawPath(svgPath("M92 46C84 110 70 160 48 200L86 208C92 150 94 96 96 46Z"), shade)
                drawPath(svgPath("M108 46C116 110 130 160 152 200L176 190C150 140 124 96 112 46Z"), shade)
            }
            drawPath(svgPath("M77 34H123L126 45H74Z"), shade)
            line("M74 45H126", Color(0xFF7A5200), 1.5f)
            line("M96 52C94 100 92 150 86 204M108 52C116 104 130 156 152 196M88 52C80 104 66 154 48 196", Color(0xFF7A5200).copy(alpha = .6f), 1.4f)
        }
        Garment.TIERED -> {
            val seam = Color(0xFF4F7B5A)
            shape("M40 140C80 150 120 150 160 140L182 202C172 212 160 200 148 210C134 216 122 204 108 212C94 216 82 204 68 212C54 216 42 202 18 204Z", Color(0xFFA9CBB0))
            shape("M58 86C84 94 116 94 142 86L164 142C150 152 138 142 124 150C110 156 98 146 82 152C66 154 54 144 36 144Z", Color(0xFFBBD8C0))
            shape("M72 32H128L146 88C134 98 122 88 110 96C98 100 86 92 74 96C66 96 60 92 54 90Z", Color(0xFFCDE4D1))
            for (i in 0..8) line("M${74 + i * 6.5f} 33V42", seam, 1.1f)
            line("M71 43H129", seam, 1.4f)
            for (i in 0..7) { line("M${68 + i * 9} 94L${64 + i * 10} 112", seam, 1.1f); line("M${52 + i * 14} 151L${46 + i * 15.5f} 170", seam, 1.1f) }
        }
        Garment.SHELL -> {
            val d = "M66 34L78 28C84 50 116 50 122 28L134 34C134 66 138 84 150 96L146 208H54L50 96C62 84 66 66 66 34Z"
            shape(d, Color(0xFFF0B8B0))
            line("M78 28C84 50 116 50 122 28M54 200H146M50 112L76 108M150 112L124 108", Color(0xFF9C4B45), 1.6f)
        }
        Garment.BLOUSE -> {
            val d = "M78 26C84 44 116 44 122 26L148 36L172 84L148 94L146 88V208H54V88L52 94L28 84L52 36Z"
            shape(d, Color(0xFFF7EBD8))
            for (x in listOf(66, 86, 106, 126)) for (y in 62..196 step 22) drawCircle(Color(0xFFC8553D), 2.4f, Offset(x + if ((y / 22) % 2 == 0) 4f else 12f, y.toFloat()))
            line("M78 26C84 44 116 44 122 26M54 88C56 66 54 50 52 36M146 88C144 66 146 50 148 36M30 78L54 88M170 78L146 88M54 200H146", Color(0xFF9C7B4B), 1.5f)
            line(d, Color(0xFF241314), 1.6f)
        }
        Garment.KIMONO -> {
            val d = "M74 30C84 52 116 52 126 30L186 66L170 116L146 102C142 110 142 118 142 128V206H58V128C58 118 58 110 54 102L30 116L14 66Z"
            shape(d, Color(0xFF7A4E8C))
            line("M74 30C84 52 116 52 126 30M19 62L35 112M181 62L165 112M58 198H142", Color(0xFFE2CDEB), 1.6f)
            line("M84 70C80 110 78 150 78 196M116 70C120 110 122 150 122 196", Color(0x66E2CDEB), 1.4f)
        }
        Garment.DRESS_A -> {
            val d = "M72 18L82 12C88 34 112 34 118 12L128 18C128 44 132 58 140 66C146 120 156 172 166 218C130 230 70 230 34 218C44 172 54 120 60 66C68 58 72 44 72 18Z"
            shape(d, Color(0xFF2E6E73))
            line("M82 12C88 34 112 34 118 12M60 80L82 76M140 80L118 76M37 210C72 222 128 222 163 210", Color(0xFFCDE7E5), 1.6f)
            line("M82 100C78 140 72 180 66 222M118 100C122 140 128 180 134 222", Color(0x66CDE7E5), 1.4f)
        }
        Garment.DRESS_FITTED -> {
            val d = "M70 18L82 12C88 30 112 30 118 12L130 18C130 44 134 56 140 64C140 84 130 96 130 112C132 132 146 144 146 168L140 226H60L54 168C54 144 68 132 70 112C70 96 60 84 60 64C66 56 70 44 70 18Z"
            shape(d, Color(0xFF8E1F2B))
            line("M82 12C88 30 112 30 118 12M60 76L80 74M140 76L120 74M84 84C88 104 88 122 84 142M116 84C112 104 112 122 116 142M60 218H140", Color(0xFFF1B9BC), 1.6f)
        }
        else -> {
            val (body, seam) = when (g) {
                Garment.PLEATED_TWO -> Color(0xFF34343C) to Color(0xFFA5A5B0)
                Garment.PLEATED_ONE -> Color(0xFFFFFDF8) to Color(0xFFA59490)
                Garment.BARREL -> Color(0xFF85858C) to Color(0xFFE9E9EE)
                Garment.STRAIGHT -> Color(0xFFB59B6E) to Color(0xFF6A5531)
                Garment.ELASTIC -> Color(0xFF6F7A4C) to Color(0xFFDDE3C2)
                Garment.BERMUDA -> Color(0xFF33407A) to Color(0xFFB9C3EE)
                Garment.SHORT_MEN -> Color(0xFF6B6B75) to Color(0xFFDADAE2)
                Garment.SHORT_WOMEN -> Color(0xFFE7B8A0) to Color(0xFF8A4A34)
                Garment.HIGH_WAIST -> Color(0xFFC9A37A) to Color(0xFF6B4A28)
                Garment.PALAZZO -> Color(0xFF8E1F2B) to Color(0xFFF1B9BC)
                else -> Color(0xFF4E6C94) to Color(0xFFC6D6EC)
            }
            val d = when (g) {
                Garment.PLEATED_TWO -> "M68 14H132C139 60 148 130 151 228H104L100 94L96 228H49C52 130 61 60 68 14Z"
                Garment.PLEATED_ONE -> "M70 14H130C138 60 142 130 138 228H106L100 94L94 228H62C58 130 62 60 70 14Z"
                Garment.BARREL -> "M70 14H130C143 56 172 136 142 228H106L100 96L94 228H58C28 136 57 56 70 14Z"
                Garment.BERMUDA -> "M66 44H134C142 80 148 116 152 166H105L100 120L95 166H48C52 116 58 80 66 44Z"
                Garment.SHORT_MEN -> "M64 44H136C144 80 150 116 153 154H105L100 118L95 154H47C50 116 56 80 64 44Z"
                Garment.SHORT_WOMEN -> "M66 52H134C144 82 152 110 156 138H106L100 118L94 138H44C48 110 56 82 66 52Z"
                Garment.HIGH_WAIST -> "M74 14H126C140 60 144 130 140 228H107L100 100L93 228H60C56 130 60 60 74 14Z"
                Garment.PALAZZO -> "M72 14H128C142 60 156 140 166 228H103L100 96L97 228H34C44 140 58 60 72 14Z"
                Garment.ELASTIC -> "M66 14H134C142 60 146 130 136 228H106L100 96L94 228H64C54 130 58 60 66 14Z"
                else -> "M70 14H130C136 56 136 130 132 228H108L100 90L92 228H68C64 130 64 56 70 14Z"
            }
            val p = svgPath(d)
            drawPath(p, body)
            if (g == Garment.SHORT_MEN || g == Garment.SHORT_WOMEN) {
                val y = if (g == Garment.SHORT_MEN) 44 else 52
                val low = if (g == Garment.SHORT_MEN) 146 else 130
                clipPath(p) { drawPath(svgPath("M40 ${y}H160V${y + 11}H40Z"), shade) }
                for (i in 0..10) line("M${67 + i * 6.6f} ${y + 1}V${y + 10}", seam, 1.2f)
                line("M63 ${y + 12}H137M100 ${y + 12}V118M64 ${y + 24}L56 ${y + 54}M136 ${y + 24}L144 ${y + 54}M48 ${low}H95M105 ${low}H152", seam, 1.5f)
                line("M96 ${y + 6}C92 ${y + 20} 94 ${y + 30} 90 ${y + 38}M104 ${y + 6}C108 ${y + 20} 105 ${y + 32} 110 ${y + 42}", Color.White, 2.4f)
                drawPath(p, Color(0xFF241314), style = Stroke(1.6f))
                return
            }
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
            line(if (g == Garment.ELASTIC || g == Garment.PALAZZO) "M100 25V94" else "M100 25V94M100 25C110 42 110 60 100 72", seam, 1.4f)
            when (g) {
                Garment.PLEATED_TWO -> { line("M86 25L81 70M78 25L72 58M114 25L119 70M122 25L128 58", seam, 1.6f); line("M80 74C76 130 74 180 73 226M120 74C124 130 126 180 127 226", seam.copy(alpha = .55f), 1.2f) }
                Garment.PLEATED_ONE -> line("M84 25C80 90 78 160 78 226M116 25C120 90 122 160 122 226", seam, 1.6f)
                Garment.BARREL -> line("M78 25C62 62 48 102 47 150M122 25C138 62 152 102 153 150", seam, 2f)
                Garment.STRAIGHT -> line("M80 25L68 56M120 25L132 56M84 70C82 130 80 180 80 226M116 70C118 130 120 180 120 226", seam, 1.4f)
                Garment.HIGH_WAIST -> line("M86 25C82 90 78 160 77 226M114 25C118 90 122 160 123 226M70 36L64 70M130 36L136 70", seam, 1.5f)
                Garment.PALAZZO -> {
                    for (i in 0..7) line("M${74 + i * 7.2f} 15V24", seam, 1.2f)
                    line("M86 30C78 90 68 160 62 226M114 30C122 90 132 160 138 226M94 110C90 150 84 190 82 226M106 110C110 150 116 190 118 226", seam.copy(alpha = .6f), 1.4f)
                }
                Garment.ELASTIC -> {
                    for (i in 0..9) line("M${70 + i * 6.6f} 15V24", seam, 1.2f)
                    line("M67 36L62 70M133 36L138 70", seam, 1.6f)
                    line("M96 20C92 34 94 44 90 52M104 20C108 34 105 46 110 56", Color.White, 2.4f)
                }
                else -> line("M84 25L82 46M116 25L118 46", seam, 1.6f)
            }
            drawPath(p, Color(0xFF241314), style = Stroke(1.6f))
            if (g != Garment.ELASTIC && g != Garment.PALAZZO) drawCircle(seam, 2f, Offset(100f, 19.5f))
        }
    }
}
