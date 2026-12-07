@file:Suppress("MagicNumber")

package org.fossify.documents.ui.theme

import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

@Immutable
internal data class DocPulseExtendedColors(
    val tealAccent: Color,
    val tealContainer: Color,
    val indigoDeep: Color,
    val headerStart: Color,
    val headerEnd: Color,
    val cardContainer: Color,
    val cardBorder: Color,
    val subtleText: Color,
    val isDark: Boolean,
)

internal val LightExtendedColors = DocPulseExtendedColors(
    tealAccent = Color(0xFF0D9488),
    tealContainer = Color(0xFFCCFBF1),
    indigoDeep = Color(0xFF1E293B),
    headerStart = Color(0xFF1E293B),
    headerEnd = Color(0xFF3949AB),
    cardContainer = Color(0xFFFFFFFF),
    cardBorder = Color(0xFFE2E8F0),
    subtleText = Color(0xFF475569),
    isDark = false,
)

internal val DarkExtendedColors = DocPulseExtendedColors(
    tealAccent = Color(0xFF2DD4BF),
    tealContainer = Color(0xFF134E4A),
    indigoDeep = Color(0xFF0F172A),
    headerStart = Color(0xFF0F172A),
    headerEnd = Color(0xFF283593),
    cardContainer = Color(0xFF151F33),
    cardBorder = Color(0xFF24324D),
    subtleText = Color(0xFF94A3B8),
    isDark = true,
)

internal val LocalDocPulseColors = staticCompositionLocalOf { LightExtendedColors }

internal val DocPulseLightColorScheme = lightColorScheme(
    primary = Color(0xFF3949AB),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFE0E7FF),
    onPrimaryContainer = Color(0xFF1E1B4B),
    secondary = Color(0xFF0D9488),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFCCFBF1),
    onSecondaryContainer = Color(0xFF134E4A),
    tertiary = Color(0xFF14B8A6),
    onTertiary = Color(0xFF042F2E),
    background = Color(0xFFF6F8FC),
    onBackground = Color(0xFF0F172A),
    surface = Color(0xFFF6F8FC),
    onSurface = Color(0xFF0F172A),
    surfaceVariant = Color(0xFFE8EEF7),
    onSurfaceVariant = Color(0xFF475569),
    outline = Color(0xFFCBD5E1),
    outlineVariant = Color(0xFFE2E8F0),
)

internal val DocPulseDarkColorScheme = darkColorScheme(
    primary = Color(0xFF818CF8),
    onPrimary = Color(0xFF0F172A),
    primaryContainer = Color(0xFF312E81),
    onPrimaryContainer = Color(0xFFE0E7FF),
    secondary = Color(0xFF2DD4BF),
    onSecondary = Color(0xFF042F2E),
    secondaryContainer = Color(0xFF134E4A),
    onSecondaryContainer = Color(0xFFCCFBF1),
    tertiary = Color(0xFF5EEAD4),
    onTertiary = Color(0xFF042F2E),
    background = Color(0xFF0B1120),
    onBackground = Color(0xFFF1F5F9),
    surface = Color(0xFF0B1120),
    onSurface = Color(0xFFF1F5F9),
    surfaceVariant = Color(0xFF151F33),
    onSurfaceVariant = Color(0xFF94A3B8),
    outline = Color(0xFF334155),
    outlineVariant = Color(0xFF24324D),
)
