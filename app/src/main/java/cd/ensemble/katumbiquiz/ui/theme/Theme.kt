package cd.ensemble.katumbiquiz.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.sp
import cd.ensemble.katumbiquiz.R
import cd.ensemble.katumbiquiz.data.ThemeMode

object KColors {
    val Sky = Color(0xFF28BEEB)
    val DeepBlue = Color(0xFF06469A)
    val Navy = Color(0xFF0B2463)
    val Yellow = Color(0xFFF7C519)
    val Green = Color(0xFF18B25A)
    val Red = Color(0xFFE23636)
    val NightTop = Color(0xFF0E2A55)
    val NightBottom = Color(0xFF050E24)

    /** One colour per category (pillar), in the order of the file. */
    val Pillars = listOf(
        Color(0xFF1E6FD9), Color(0xFFF29E1F), Color(0xFF18A878), Color(0xFF5BAA2D), Color(0xFF8B4FD6), Color(0xFFD94A7A),
    )
}

val Poppins = FontFamily(
    Font(R.font.poppins_regular, FontWeight.Normal),
    Font(R.font.poppins_medium, FontWeight.Medium),
    Font(R.font.poppins_bold, FontWeight.Bold),
)
val Montserrat = FontFamily(
    Font(R.font.montserrat_regular, FontWeight.Normal),
    Font(R.font.montserrat_medium, FontWeight.Medium),
    Font(R.font.montserrat_semibold, FontWeight.SemiBold),
    Font(R.font.montserrat_bold, FontWeight.Bold),
)

private val AppTypography = Typography(
    displaySmall = TextStyle(fontFamily = Poppins, fontWeight = FontWeight.Bold, fontSize = 34.sp, lineHeight = 42.sp),
    headlineMedium = TextStyle(fontFamily = Poppins, fontWeight = FontWeight.Bold, fontSize = 26.sp, lineHeight = 34.sp),
    headlineSmall = TextStyle(fontFamily = Poppins, fontWeight = FontWeight.Bold, fontSize = 22.sp, lineHeight = 30.sp),
    titleLarge = TextStyle(fontFamily = Poppins, fontWeight = FontWeight.Bold, fontSize = 20.sp, lineHeight = 28.sp),
    titleMedium = TextStyle(fontFamily = Poppins, fontWeight = FontWeight.Medium, fontSize = 17.sp, lineHeight = 24.sp),
    titleSmall = TextStyle(fontFamily = Poppins, fontWeight = FontWeight.Medium, fontSize = 15.sp, lineHeight = 21.sp),
    bodyLarge = TextStyle(fontFamily = Montserrat, fontWeight = FontWeight.Medium, fontSize = 17.sp, lineHeight = 25.sp),
    bodyMedium = TextStyle(fontFamily = Montserrat, fontWeight = FontWeight.Normal, fontSize = 15.sp, lineHeight = 22.sp),
    bodySmall = TextStyle(fontFamily = Montserrat, fontWeight = FontWeight.Normal, fontSize = 13.sp, lineHeight = 18.sp),
    labelLarge = TextStyle(fontFamily = Montserrat, fontWeight = FontWeight.SemiBold, fontSize = 15.sp, lineHeight = 20.sp),
    labelMedium = TextStyle(fontFamily = Montserrat, fontWeight = FontWeight.SemiBold, fontSize = 13.sp, lineHeight = 18.sp),
    labelSmall = TextStyle(fontFamily = Montserrat, fontWeight = FontWeight.SemiBold, fontSize = 11.sp, lineHeight = 16.sp),
)

private val Light = lightColorScheme(
    primary = KColors.DeepBlue, onPrimary = Color.White,
    primaryContainer = Color(0xFFD8ECFF), onPrimaryContainer = KColors.Navy,
    secondary = KColors.Yellow, onSecondary = KColors.Navy,
    secondaryContainer = Color(0xFFFFF0C2), onSecondaryContainer = KColors.Navy,
    tertiary = KColors.Sky,
    background = Color(0xFFF2F7FD), onBackground = KColors.Navy,
    surface = Color.White, onSurface = KColors.Navy,
    surfaceVariant = Color(0xFFE6EEF8), onSurfaceVariant = Color(0xFF3B4D70),
    outline = Color(0xFFB4C3DA), error = KColors.Red,
)
private val Dark = darkColorScheme(
    primary = Color(0xFF7CC8FF), onPrimary = KColors.Navy,
    primaryContainer = Color(0xFF173B73), onPrimaryContainer = Color(0xFFD8ECFF),
    secondary = KColors.Yellow, onSecondary = KColors.Navy,
    secondaryContainer = Color(0xFF4A3B05), onSecondaryContainer = Color(0xFFFFE9A6),
    tertiary = KColors.Sky,
    background = Color(0xFF07122B), onBackground = Color(0xFFE7EEFA),
    surface = Color(0xFF112247), onSurface = Color(0xFFE7EEFA),
    surfaceVariant = Color(0xFF1B3060), onSurfaceVariant = Color(0xFFB9C7E2),
    outline = Color(0xFF3E5788), error = Color(0xFFFF6B6B),
)

/** True when the dark palette is active (used for gradients and custom surfaces). */
val LocalDark = staticCompositionLocalOf { false }

@Composable
fun headerBrush(): Brush =
    if (LocalDark.current) Brush.verticalGradient(listOf(KColors.NightTop, KColors.NightBottom))
    else Brush.verticalGradient(listOf(KColors.Sky, KColors.DeepBlue))

@Composable
fun KatumbiTheme(mode: ThemeMode, textScale: Float, content: @Composable () -> Unit) {
    val dark = when (mode) { ThemeMode.SYSTEM -> isSystemInDarkTheme(); ThemeMode.DARK -> true; ThemeMode.LIGHT -> false }
    val density = LocalDensity.current
    CompositionLocalProvider(
        LocalDark provides dark,
        LocalDensity provides Density(density.density, density.fontScale * textScale),
    ) {
        MaterialTheme(colorScheme = if (dark) Dark else Light, typography = AppTypography, content = content)
    }
}
