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

/** Dibujo de la prenda terminada para la galería de moldes (lienzo lógico de 200 × 240). */
@Composable
fun GarmentArt(garment: Garment, modifier: Modifier = Modifier) {
    Canvas(modifier) { inBox(Rect(30f, 4f, 170f, 236f)) { garment(garment) } }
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
        else -> {
            val (body, seam) = when (g) {
                Garment.PLEATED_TWO -> Color(0xFF34343C) to Color(0xFFA5A5B0)
                Garment.PLEATED_ONE -> Color(0xFFFFFDF8) to Color(0xFFA59490)
                Garment.BARREL -> Color(0xFF85858C) to Color(0xFFE9E9EE)
                else -> Color(0xFF4E6C94) to Color(0xFFC6D6EC)
            }
            val d = when (g) {
                Garment.PLEATED_TWO -> "M68 14H132C139 60 148 130 151 228H104L100 94L96 228H49C52 130 61 60 68 14Z"
                Garment.PLEATED_ONE -> "M70 14H130C138 60 142 130 138 228H106L100 94L94 228H62C58 130 62 60 70 14Z"
                Garment.BARREL -> "M70 14H130C143 56 172 136 142 228H106L100 96L94 228H58C28 136 57 56 70 14Z"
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
                drawPath(svgPath("M100 94L104 228H118C114 170 108 120 100 94Z"), shade)
                drawPath(svgPath("M60 14H140V25H60Z"), shade)
            }
            line("M69 25H131", seam, 1.4f)
            line("M100 25V94M100 25C110 42 110 60 100 72", seam, 1.4f)
            when (g) {
                Garment.PLEATED_TWO -> { line("M86 25L81 70M78 25L72 58M114 25L119 70M122 25L128 58", seam, 1.6f); line("M80 74C76 130 74 180 73 226M120 74C124 130 126 180 127 226", seam.copy(alpha = .55f), 1.2f) }
                Garment.PLEATED_ONE -> line("M84 25C80 90 78 160 78 226M116 25C120 90 122 160 122 226", seam, 1.6f)
                Garment.BARREL -> line("M78 25C62 62 48 102 47 150M122 25C138 62 152 102 153 150", seam, 2f)
                else -> line("M84 25L82 46M116 25L118 46", seam, 1.6f)
            }
            drawPath(p, Color(0xFF241314), style = Stroke(1.6f))
            drawCircle(seam, 2f, Offset(100f, 19.5f))
        }
    }
}
