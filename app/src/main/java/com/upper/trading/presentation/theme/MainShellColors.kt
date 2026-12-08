package com.upper.trading.presentation.theme

import androidx.compose.ui.graphics.Color

internal data class MainHeaderColors(
    val surface: Color,
    val controlContainer: Color,
    val selectedContainer: Color,
    val selectedText: Color,
    val inactiveText: Color,
    val icon: Color
)

internal val lightMainHeaderColors = MainHeaderColors(
    surface = Color(0xFFFAF9FD),
    controlContainer = Color(0xFFEFEDF4),
    selectedContainer = Color(0xFFE6DFFC),
    selectedText = Color(0xFF6241DC),
    inactiveText = Color(0xFF777181),
    icon = Color(0xFF302A3B)
)

internal val darkMainHeaderColors = MainHeaderColors(
    surface = Color(0xFF1C2838),
    controlContainer = Color(0xFF111B29),
    selectedContainer = Color(0xFF392D65),
    selectedText = Color(0xFFC4B5FD),
    inactiveText = Color(0xFFAAB3C2),
    icon = Color(0xFFF1F4F9)
)

internal val mainDrawerWordmarkAccent = Color(0xFFA995FF)
internal val mainDrawerVerified = Color(0xFF86EFAC)
