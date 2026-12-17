package com.rene.costup.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.text.ExperimentalTextApi
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.rene.costup.R

/** Colores del taller: alfiletero rojo, cinta métrica amarilla y tinta. */
object Taller {
    val Red = Color(0xFFC8282F)
    val RedDeep = Color(0xFF6E1218)
    val Tape = Color(0xFFFFD32E)
    val Ink = Color(0xFF241314)
    val Navy = Color(0xFF33407A)
    val Paper = Color(0xFFFFFFFF)
    val PaperPiece = Color(0xFFFBF1EF)
}

/** Tinta o blanco: el que mejor se lee sobre [field]. */
fun onField(field: Color): Color {
    val l = field.luminance() + 0.05f
    return if (l / (Taller.Ink.luminance() + 0.05f) >= 1.05f / l) Taller.Ink else Color.White
}

private val Light = lightColorScheme(
    primary = Color(0xFFB81F27), onPrimary = Color.White,
    primaryContainer = Taller.Tape, onPrimaryContainer = Taller.Ink,
    secondary = Color(0xFF33407A), onSecondary = Color.White,
    secondaryContainer = Taller.Tape, onSecondaryContainer = Taller.Ink,
    tertiary = Color(0xFF33407A), onTertiary = Color.White,
    background = Color.White, onBackground = Taller.Ink,
    surface = Color.White, onSurface = Taller.Ink,
    surfaceVariant = Color(0xFFFBF1EF), onSurfaceVariant = Color(0xFF6D5555),
    surfaceContainerLowest = Color.White, surfaceContainerLow = Color(0xFFFDF7F6),
    surfaceContainer = Color(0xFFFBF1EF), surfaceContainerHigh = Color(0xFFF8EBE8),
    surfaceContainerHighest = Color(0xFFFBF1EF),
    outline = Color(0xFF8C7372), outlineVariant = Color(0xFFE6D8D6),
    error = Color(0xFFB81F27), onError = Color.White,
)

private val Dark = darkColorScheme(
    primary = Color(0xFFFF8F88), onPrimary = Color(0xFF3B0407),
    primaryContainer = Taller.Tape, onPrimaryContainer = Taller.Ink,
    secondary = Color(0xFFB3BEF2), onSecondary = Color(0xFF1A2450),
    secondaryContainer = Taller.Tape, onSecondaryContainer = Taller.Ink,
    tertiary = Color(0xFFB3BEF2), onTertiary = Color(0xFF1A2450),
    background = Color(0xFF1D1113), onBackground = Color(0xFFFBEEEA),
    surface = Color(0xFF1D1113), onSurface = Color(0xFFFBEEEA),
    surfaceVariant = Color(0xFF2B1A1C), onSurfaceVariant = Color(0xFFC9AEAB),
    surfaceContainerLowest = Color(0xFF160C0E), surfaceContainerLow = Color(0xFF231517),
    surfaceContainer = Color(0xFF2B1A1C), surfaceContainerHigh = Color(0xFF332022),
    surfaceContainerHighest = Color(0xFF2B1A1C),
    outline = Color(0xFF9C8280), outlineVariant = Color(0xFF4A3032),
    error = Color(0xFFFF8F88), onError = Color(0xFF3B0407),
)

@OptIn(ExperimentalTextApi::class)
private fun familjen(w: FontWeight) = Font(
    R.font.familjen_grotesk, weight = w,
    variationSettings = FontVariation.Settings(FontVariation.weight(w.weight)),
)

private val Familjen = FontFamily(familjen(FontWeight.Medium), familjen(FontWeight.Bold))

private fun style(size: Int, line: Int, w: FontWeight = FontWeight.Medium) =
    TextStyle(fontFamily = Familjen, fontWeight = w, fontSize = size.sp, lineHeight = line.sp)

private val Type = Typography(
    displayLarge = style(48, 50, FontWeight.Bold),
    displayMedium = style(40, 43, FontWeight.Bold),
    displaySmall = style(34, 37, FontWeight.Bold),
    headlineLarge = style(32, 35, FontWeight.Bold),
    headlineMedium = style(28, 31, FontWeight.Bold),
    headlineSmall = style(24, 28, FontWeight.Bold),
    titleLarge = style(22, 26, FontWeight.Bold),
    titleMedium = style(18, 23, FontWeight.Bold),
    titleSmall = style(16, 20, FontWeight.Bold),
    bodyLarge = style(17, 25),
    bodyMedium = style(16, 23),
    bodySmall = style(14, 20),
    labelLarge = style(16, 20, FontWeight.Bold),
    labelMedium = style(14, 18),
    labelSmall = style(13, 16),
)

@Composable
fun CostupTheme(dark: Boolean = isSystemInDarkTheme(), content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = if (dark) Dark else Light,
        typography = Type,
        shapes = Shapes(
            extraSmall = RoundedCornerShape(6.dp), small = RoundedCornerShape(8.dp),
            medium = RoundedCornerShape(10.dp), large = RoundedCornerShape(14.dp), extraLarge = RoundedCornerShape(20.dp),
        ),
        content = content,
    )
}
