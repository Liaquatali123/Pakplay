package com.veyraplay.videoplayer.ui.theme

import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

// Android 18 Spatial Cinema palette — luminous ice-cyan + electric indigo on deep obsidian
val CyanNeon = Color(0xFF40ECFF)
val CyanDark = Color(0xFF00B8D9)
val CyanGlow = Color(0xFF9BF6FF)

// Secondary electric indigo & soft lavender accents
val PurpleElectric = Color(0xFF8B5CF6)
val PurpleAccent = Color(0xFFA78BFA)
val PurpleDim = Color(0xFF6D4AFF)

// Tertiary expressive accents
val AmberWarm = Color(0xFFFFBE6B)
val OrangeFlame = Color(0xFFFF8C52)
val CoralRed = Color(0xFFFF4D7D)
val GreenSuccess = Color(0xFF34D399)

// Deep spatial OLED obsidian surfaces
val BackgroundDark = Color(0xFF05070C)
val SurfaceDark = Color(0xFF0B0E17)
val SurfaceContainerDark = Color(0xFF121623)
val SurfaceVariantDark = Color(0xFF1A2033)
val CardBorderDark = Color(0xFF28324C)

// Glassmorphic borders & subtle tints (zero-jank layered fills)
val GlassBorder = Color(0x1FFFFFFF)
val GlassBorderStrong = Color(0x33FFFFFF)
val GlassFill = Color(0xCC121623)
val GlassDockFill = Color(0xE60F1320)

val TextPrimaryDark = Color(0xFFF4F7FC)
val TextSecondaryDark = Color(0xFF9AA6BF)
val TextTertiaryDark = Color(0xFF68748E)

// Light theme surfaces
val BackgroundLight = Color(0xFFF4F7FC)
val SurfaceLight = Color(0xFFFFFFFF)
val SurfaceContainerLight = Color(0xFFE9EFF8)
val SurfaceVariantLight = Color(0xFFDFE7F4)
val CardBorderLight = Color(0xFFC8D4E8)

val TextPrimaryLight = Color(0xFF0E1320)
val TextSecondaryLight = Color(0xFF526079)
val TextTertiaryLight = Color(0xFF7D8AA1)

// Shared reusable brushes (avoid per-frame allocations in LazyLists)
val BrandGradient = Brush.linearGradient(listOf(CyanNeon, PurpleElectric))
val AmbientTopGlow = Brush.verticalGradient(
    colors = listOf(
        Color(0x2E40ECFF),
        Color(0x188B5CF6),
        Color.Transparent
    ),
    endY = 560f
)
val ThumbnailBottomScrim = Brush.verticalGradient(
    listOf(Color.Transparent, Color(0xD905070C)),
    startY = 40f
)
