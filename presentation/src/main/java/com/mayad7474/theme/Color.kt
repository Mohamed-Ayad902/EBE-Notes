package com.mayad7474.theme

import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

val LightColors = lightColorScheme(
    primary = Color(0xFFEF476F),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFFFDDE6),
    secondary = Color(0xFFFFA41B),
    background = Color(0xFFFFFBF7),
    surface = Color.White,
    onSurface = Color(0xFF2B2B2B)
)

val DarkColors = darkColorScheme(
    primary = Color(0xFFFF6B6B),
    onPrimary = Color.Black,
    background = Color(0xFF1A051D),
    surface = Color(0xFF26061E),
    onSurface = Color(0xFFFCEDEE)
)

val AppGradient = Brush.linearGradient(
    colors = listOf(Color(0xFFEF476F), Color(0xFFFFA41B))
)
