package com.oralive.ora_live.ui.theme

import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

// Metallic Royal Gold Tokens (#F6E27A -> #D4AF37 -> #AA771C)
val OraGoldLight = Color(0xFFF6E27A)
val OraGoldPrimary = Color(0xFFD4AF37)
val OraGoldDark = Color(0xFFAA771C)
val OraOnGold = Color(0xFF140D02)

// Semantic Status Colors
val AuraOnlineGreen = Color(0xFF22C55E) // Mic ON / Online
val AuraDangerRed = Color(0xFFEF4444)   // Mic OFF / Leave / Live

// Mapped Brand Accents -> Royal Gold System
val AuraPurple = OraGoldPrimary
val AuraPink = OraGoldLight
val AuraOrange = OraGoldDark
val AuraCyan = OraGoldLight
val AuraGold = OraGoldPrimary

val AuraGradientColors = listOf(OraGoldLight, OraGoldPrimary, OraGoldDark)
val AuraPrimaryBrush = Brush.linearGradient(colors = AuraGradientColors)
val AuraHorizontalBrush = Brush.horizontalGradient(colors = AuraGradientColors)

// Black + Gold Dark Theme Palette (Primary)
val AuraDarkBackground = Color(0xFF0B0B0F)   // Royal Black
val AuraDarkSurface = Color(0xFF17171F)      // Card / Room Background
val AuraDarkElevated = Color(0xFF1F1F2A)     // Second Card
val AuraDarkCard = Color(0xFF17171F)
val AuraDarkCardBorder = Color(0xFF2A2A35)   // Subtle Border
val AuraDarkTextPrimary = Color(0xFFFFFFFF)  // Text White
val AuraDarkTextSecondary = Color(0xFFA8A8B3)// Text Grey
val AuraDarkTextMuted = Color(0xFF7D7D8C)
val AuraDarkError = AuraDangerRed

// Light Theme Palette (Optional fallback with warm gold accents)
val AuraLightBackground = Color(0xFFFAF7F0)
val AuraLightSurface = Color(0xFFFFFFFF)
val AuraLightElevated = Color(0xFFF3ECE0)
val AuraLightCard = Color(0xFFFFFFFF)
val AuraLightCardBorder = Color(0xFFE5DAC2)
val AuraLightTextPrimary = Color(0xFF17171F)
val AuraLightTextSecondary = Color(0xFF5C5852)
val AuraLightTextMuted = Color(0xFF8A8377)
val AuraLightError = AuraDangerRed
