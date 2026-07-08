package com.example.ui.theme

import androidx.compose.ui.graphics.Color

// Sophisticated Dark Design Palette
val SophisticatedBackground = Color(0xFF1C1B1F)
val SophisticatedSurface = Color(0xFF2B2930)
val SophisticatedNavBar = Color(0xFF211F26)
val SophisticatedPrimary = Color(0xFFD0BCFF)
val SophisticatedOnPrimary = Color(0xFF381E72)
val SophisticatedSecondary = Color(0xFFE8DEF8)
val SophisticatedOnSecondary = Color(0xFF1D192B)
val SophisticatedTextPrimary = Color(0xFFE6E1E5)
val SophisticatedTextSecondary = Color(0xFFCAC4D0)
val SophisticatedBorder = Color(0xFF49454F)
val SophisticatedSurfaceVariant = Color(0xFF4A4458)

// Map existing Light Palette (re-targeted to Sophisticated Dark for unified aesthetic)
val JadePrimary = SophisticatedPrimary
val JadeSecondary = SophisticatedSecondary
val SageBackground = SophisticatedTextPrimary
val SandSurface = SophisticatedSurface
val CharcoalText = SophisticatedBackground

// Map existing Dark Palette (re-targeted to Sophisticated Dark)
val ObsidianBackground = SophisticatedBackground
val ObsidianSurface = SophisticatedSurface
val AuroraPrimary = SophisticatedPrimary
val AuroraSecondary = SophisticatedSecondary
val AuroraTertiary = SophisticatedOnPrimary

// Common semantic colors (adjusted for high contrast on Sophisticated Dark)
val RecordingRed = Color(0xFFF2B8B5)       // Soft, high-contrast M3 Dark Red
val AccentGold = Color(0xFFFFB4AB)         // Soft Coral Gold for dark mode favorites
val SlateTextSecondary = SophisticatedTextSecondary
val AccentSage = SophisticatedBorder
