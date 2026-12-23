package com.example.ui.theme

import androidx.compose.ui.graphics.Color

// Modern Friendly Party-Game Palette
val WarmBackground = Color(0xFFF7F7F2)
val CardWhite = Color(0xFFFFFFFF)
val SoftNeutral = Color(0xFFF0EFE9)
val SoftBorder = Color(0xFFE7E6DF)

val CoralAccent = Color(0xFFFF6B6B)
val CoralDark = Color(0xFFE05252)
val CoralSurface = Color(0xFFFFEFEF)
val CoralBorder = Color(0x55FF6B6B)

val BlueAccent = Color(0xFF5B8DEF)
val BlueDark = Color(0xFF3A6FD4)
val BlueSurface = Color(0xFFEDF3FE)

val YellowAccent = Color(0xFFFFD166)
val YellowDark = Color(0xFFB37D00)
val YellowSurface = Color(0xFFFFF7E0)

val MintAccent = Color(0xFF73D6B0)
val MintText = Color(0xFF1F7E5B)
val MintSurface = Color(0xFFE7F9F2)

val CharcoalText = Color(0xFF292D32)
val MutedGreyText = Color(0xFF777F87)
val SubtleGreyText = Color(0xFF9AA1A8)

// Semantic aliases kept in sync across all existing screens
val VoidBackground = WarmBackground
val PrimarySurface = CardWhite
val SecondarySurface = SoftNeutral
val ElevatedSurface = Color(0xFFEBEAE3)

val GoldAccent = CoralAccent
val GoldAccentSoft = CoralSurface
val GoldAccentDim = CoralDark
val GoldBorderSubtle = SoftBorder
val GoldGlow = CoralSurface

val TextPrimary = CharcoalText
val TextSecondary = MutedGreyText
val TextMuted = SubtleGreyText

val Danger = CoralDark
val DangerSurface = CoralSurface
val Success = MintText
val SuccessSurface = MintSurface
val NeutralDivider = SoftBorder

// Cheerful modern player token colors (high legibility on white)
val PlayerColors = listOf(
    Color(0xFFFF6B6B), // Fresh Coral
    Color(0xFF5B8DEF), // Cheerful Blue
    Color(0xFF2DA87C), // Mint Emerald
    Color(0xFFE8A317), // Sunny Amber
    Color(0xFF8C6CE5), // Friendly Violet
    Color(0xFFFF8F5C), // Warm Tangerine
    Color(0xFF33A6B8), // Crisp Aqua
    Color(0xFFD9649A)  // Berry Pink
)
