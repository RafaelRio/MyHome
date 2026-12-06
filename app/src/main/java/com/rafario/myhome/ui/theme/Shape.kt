package com.rafario.myhome.ui.theme

import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.ui.unit.dp

internal object MyHomeShapes {
    val Small = RoundedCornerShape(8.dp)
    val Base = RoundedCornerShape(12.dp)
    val Seal = RoundedCornerShape(16.dp)
    val AreaIcon = RoundedCornerShape(20.dp)
    val Card = RoundedCornerShape(24.dp)
    val Hero = RoundedCornerShape(28.dp)
    val Pill = CircleShape
}

internal val MyHomeMaterialShapes = Shapes(
    extraSmall = MyHomeShapes.Small,
    small = MyHomeShapes.Base,
    medium = MyHomeShapes.Seal,
    large = MyHomeShapes.Card,
    extraLarge = MyHomeShapes.Hero
)