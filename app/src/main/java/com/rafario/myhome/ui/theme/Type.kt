package com.rafario.myhome.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

private fun myHomeTextStyle(
    fontSize: Int,
    lineHeight: Int,
    fontWeight: FontWeight,
    letterSpacing: Float = 0f
): TextStyle = TextStyle(
    fontFamily = FontFamily.Default,
    fontWeight = fontWeight,
    fontSize = fontSize.sp,
    lineHeight = lineHeight.sp,
    letterSpacing = letterSpacing.sp
)

val Typography = Typography(

    // Display
    displaySmall = myHomeTextStyle(
        fontSize = 36,
        lineHeight = 44,
        fontWeight = FontWeight.Normal
    ),

    // Headlines
    headlineLarge = myHomeTextStyle(
        fontSize = 32,
        lineHeight = 40,
        fontWeight = FontWeight.Medium
    ),
    headlineMedium = myHomeTextStyle(
        fontSize = 28,
        lineHeight = 36,
        fontWeight = FontWeight.Medium
    ),
    headlineSmall = myHomeTextStyle(
        fontSize = 24,
        lineHeight = 32,
        fontWeight = FontWeight.Medium
    ),

    // Titles
    titleLarge = myHomeTextStyle(
        fontSize = 22,
        lineHeight = 28,
        fontWeight = FontWeight.Medium
    ),
    titleMedium = myHomeTextStyle(
        fontSize = 16,
        lineHeight = 24,
        fontWeight = FontWeight.Medium,
        letterSpacing = 0.15f
    ),
    titleSmall = myHomeTextStyle(
        fontSize = 14,
        lineHeight = 20,
        fontWeight = FontWeight.Medium,
        letterSpacing = 0.1f
    ),

    // Body
    bodyLarge = myHomeTextStyle(
        fontSize = 16,
        lineHeight = 24,
        fontWeight = FontWeight.Normal,
        letterSpacing = 0.5f
    ),
    bodyMedium = myHomeTextStyle(
        fontSize = 14,
        lineHeight = 20,
        fontWeight = FontWeight.Normal,
        letterSpacing = 0.25f
    ),
    bodySmall = myHomeTextStyle(
        fontSize = 12,
        lineHeight = 16,
        fontWeight = FontWeight.Normal,
        letterSpacing = 0.4f
    ),

    // Labels
    labelLarge = myHomeTextStyle(
        fontSize = 14,
        lineHeight = 20,
        fontWeight = FontWeight.Medium,
        letterSpacing = 0.1f
    ),
    labelMedium = myHomeTextStyle(
        fontSize = 12,
        lineHeight = 16,
        fontWeight = FontWeight.Medium,
        letterSpacing = 0.5f
    ),
    labelSmall = myHomeTextStyle(
        fontSize = 11,
        lineHeight = 16,
        fontWeight = FontWeight.Medium,
        letterSpacing = 0.5f
    )
)