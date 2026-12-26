package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R

data class AppPalette(
    val warmBg: Color,
    val cardWhite: Color,
    val cardSheen: Color,
    val chipSurface: Color,
    val softNeutral: Color,
    val softBorder: Color,
    val elevated: Color,

    val coral: Color,
    val coralBrand: Color,
    val coralDark: Color,
    val coralSurface: Color,

    val blueAccent: Color,
    val blueDark: Color,
    val blueSurface: Color,
    val blueBorder: Color,

    val yellowAccent: Color,
    val yellowStrong: Color,
    val yellowDark: Color,
    val yellowDeep: Color,
    val yellowSurface: Color,

    val mint: Color,
    val mintStrong: Color,
    val mintText: Color,
    val mintSurface: Color,

    val purpleAccent: Color,
    val purpleSurface: Color,

    val charcoal: Color,
    val mutedGrey: Color,
    val subtleGrey: Color,
)

private val DarkPalette = AppPalette(
    warmBg = Color(0xFF0A0D14),
    cardWhite = Color(0xFF141A28),
    cardSheen = Color(0xFF222B42),
    chipSurface = Color(0xFF1D2538),
    softNeutral = Color(0xFF1B2234),
    softBorder = Color(0xFF29334D),
    elevated = Color(0xFF242E47),

    coral = Color(0xFFFF5A6E),
    coralBrand = Color(0xFFFF545E),
    coralDark = Color(0xFFFF8595),
    coralSurface = Color(0xFF2F141D),

    blueAccent = Color(0xFF4DA3FF),
    blueDark = Color(0xFF8CC4FF),
    blueSurface = Color(0xFF10223B),
    blueBorder = Color(0xFF224273),

    yellowAccent = Color(0xFFFFC845),
    yellowStrong = Color(0xFFF5A623),
    yellowDark = Color(0xFFFFDA78),
    yellowDeep = Color(0xFF281A00),
    yellowSurface = Color(0xFF2C220D),

    mint = Color(0xFF42E5B1),
    mintStrong = Color(0xFF1FC790),
    mintText = Color(0xFF6EF5C8),
    mintSurface = Color(0xFF0E2B24),

    purpleAccent = Color(0xFFA182FF),
    purpleSurface = Color(0xFF1F1838),

    charcoal = Color(0xFFF4F7FC),
    mutedGrey = Color(0xFF9AA5BD),
    subtleGrey = Color(0xFF6E7994),
)

private val LightPalette = AppPalette(
    warmBg = Color(0xFFF7F7F2),
    cardWhite = Color(0xFFFFFFFF),
    cardSheen = Color(0xFFFFFFFF),
    chipSurface = Color(0xFFFFFFFF),
    softNeutral = Color(0xFFF0EFE9),
    softBorder = Color(0xFFE7E6DF),
    elevated = Color(0xFFEBEAE3),

    coral = Color(0xFFFF6B6B),
    coralBrand = Color(0xFFFF625B),
    coralDark = Color(0xFFE05252),
    coralSurface = Color(0xFFFFEFEF),

    blueAccent = Color(0xFF5B8DEF),
    blueDark = Color(0xFF3A6FD4),
    blueSurface = Color(0xFFEDF3FE),
    blueBorder = Color(0xFFDCE6FB),

    yellowAccent = Color(0xFFFFD166),
    yellowStrong = Color(0xFFE8A317),
    yellowDark = Color(0xFFB37D00),
    yellowDeep = Color(0xFF6E4E00),
    yellowSurface = Color(0xFFFFF7E0),

    mint = Color(0xFF73D6B0),
    mintStrong = Color(0xFF2DA87C),
    mintText = Color(0xFF1F7E5B),
    mintSurface = Color(0xFFE7F9F2),

    purpleAccent = Color(0xFF8C6CE5),
    purpleSurface = Color(0xFFF3EEFD),

    charcoal = Color(0xFF292D32),
    mutedGrey = Color(0xFF777F87),
    subtleGrey = Color(0xFF9AA1A8),
)

object AppColors {
    var isDark by mutableStateOf(true)
        private set

    fun setDarkMode(dark: Boolean) {
        isDark = dark
    }

    private val palette: AppPalette
        get() = if (isDark) DarkPalette else LightPalette

    val WarmBg: Color get() = palette.warmBg
    val CardWhite: Color get() = palette.cardWhite
    val CardSheen: Color get() = palette.cardSheen
    val ChipSurface: Color get() = palette.chipSurface
    val SoftNeutral: Color get() = palette.softNeutral
    val SoftBorder: Color get() = palette.softBorder
    val Elevated: Color get() = palette.elevated

    val Coral: Color get() = palette.coral
    val CoralBrand: Color get() = palette.coralBrand
    val CoralDark: Color get() = palette.coralDark
    val CoralSurface: Color get() = palette.coralSurface

    val BlueAccent: Color get() = palette.blueAccent
    val BlueDark: Color get() = palette.blueDark
    val BlueSurface: Color get() = palette.blueSurface
    val BlueBorder: Color get() = palette.blueBorder

    val YellowAccent: Color get() = palette.yellowAccent
    val YellowStrong: Color get() = palette.yellowStrong
    val YellowDark: Color get() = palette.yellowDark
    val YellowDeep: Color get() = palette.yellowDeep
    val YellowSurface: Color get() = palette.yellowSurface

    val Mint: Color get() = palette.mint
    val MintStrong: Color get() = palette.mintStrong
    val MintText: Color get() = palette.mintText
    val MintSurface: Color get() = palette.mintSurface

    val PurpleAccent: Color get() = palette.purpleAccent
    val PurpleSurface: Color get() = palette.purpleSurface

    val Charcoal: Color get() = palette.charcoal
    val MutedGrey: Color get() = palette.mutedGrey
    val SubtleGrey: Color get() = palette.subtleGrey
}

val InterFontFamily = FontFamily(
    Font(R.font.inter, FontWeight.Normal),
    Font(R.font.inter, FontWeight.Medium),
    Font(R.font.inter, FontWeight.SemiBold),
    Font(R.font.inter, FontWeight.Bold),
    Font(R.font.inter, FontWeight.ExtraBold),
    Font(R.font.inter, FontWeight.Black),
)

private val AppDarkColorScheme = darkColorScheme(
    primary = DarkPalette.coral,
    onPrimary = Color.White,
    primaryContainer = DarkPalette.coralSurface,
    onPrimaryContainer = DarkPalette.coralDark,
    secondary = DarkPalette.blueAccent,
    onSecondary = Color.White,
    secondaryContainer = DarkPalette.blueSurface,
    onSecondaryContainer = DarkPalette.blueDark,
    tertiary = DarkPalette.mintStrong,
    onTertiary = Color.White,
    tertiaryContainer = DarkPalette.mintSurface,
    onTertiaryContainer = DarkPalette.mintText,
    background = DarkPalette.warmBg,
    onBackground = DarkPalette.charcoal,
    surface = DarkPalette.cardWhite,
    onSurface = DarkPalette.charcoal,
    surfaceVariant = DarkPalette.softNeutral,
    onSurfaceVariant = DarkPalette.mutedGrey,
    outline = DarkPalette.softBorder,
    error = DarkPalette.coral,
    onError = Color.White,
    errorContainer = DarkPalette.coralSurface,
    onErrorContainer = DarkPalette.coralDark,
)

private val AppLightColorScheme = lightColorScheme(
    primary = LightPalette.coral,
    onPrimary = Color.White,
    primaryContainer = LightPalette.coralSurface,
    onPrimaryContainer = LightPalette.coralDark,
    secondary = LightPalette.blueAccent,
    onSecondary = Color.White,
    secondaryContainer = LightPalette.blueSurface,
    onSecondaryContainer = LightPalette.blueDark,
    tertiary = LightPalette.mintStrong,
    onTertiary = Color.White,
    tertiaryContainer = LightPalette.mintSurface,
    onTertiaryContainer = LightPalette.mintText,
    background = LightPalette.warmBg,
    onBackground = LightPalette.charcoal,
    surface = LightPalette.cardWhite,
    onSurface = LightPalette.charcoal,
    surfaceVariant = LightPalette.softNeutral,
    onSurfaceVariant = LightPalette.mutedGrey,
    outline = LightPalette.softBorder,
    error = LightPalette.coralDark,
    onError = Color.White,
    errorContainer = LightPalette.coralSurface,
    onErrorContainer = LightPalette.coralDark,
)

private val AppTypography = Typography(
    displayLarge = TextStyle(fontFamily = InterFontFamily, fontWeight = FontWeight.Black, fontSize = 36.sp, lineHeight = 40.sp),
    headlineLarge = TextStyle(fontFamily = InterFontFamily, fontWeight = FontWeight.Black, fontSize = 30.sp, lineHeight = 36.sp),
    headlineMedium = TextStyle(fontFamily = InterFontFamily, fontWeight = FontWeight.Black, fontSize = 25.sp, lineHeight = 31.sp),
    titleLarge = TextStyle(fontFamily = InterFontFamily, fontWeight = FontWeight.ExtraBold, fontSize = 20.sp, lineHeight = 26.sp),
    titleMedium = TextStyle(fontFamily = InterFontFamily, fontWeight = FontWeight.ExtraBold, fontSize = 16.sp, lineHeight = 22.sp),
    bodyLarge = TextStyle(fontFamily = InterFontFamily, fontWeight = FontWeight.Medium, fontSize = 15.sp, lineHeight = 22.sp),
    bodyMedium = TextStyle(fontFamily = InterFontFamily, fontWeight = FontWeight.Medium, fontSize = 13.5.sp, lineHeight = 19.sp),
    labelLarge = TextStyle(fontFamily = InterFontFamily, fontWeight = FontWeight.ExtraBold, fontSize = 14.sp, letterSpacing = 0.5.sp),
    labelMedium = TextStyle(fontFamily = InterFontFamily, fontWeight = FontWeight.ExtraBold, fontSize = 11.5.sp, letterSpacing = 0.6.sp),
    labelSmall = TextStyle(fontFamily = InterFontFamily, fontWeight = FontWeight.Bold, fontSize = 11.sp, letterSpacing = 0.5.sp),
)

private val AppShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

@Composable
fun LazesKoPasTheme(
    darkMode: Boolean = true,
    content: @Composable () -> Unit,
) {
    AppColors.setDarkMode(darkMode)
    MaterialTheme(
        colorScheme = if (darkMode) AppDarkColorScheme else AppLightColorScheme,
        typography = AppTypography,
        shapes = AppShapes,
        content = content,
    )
}
