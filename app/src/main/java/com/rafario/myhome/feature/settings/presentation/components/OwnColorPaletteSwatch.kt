package com.rafario.myhome.feature.settings.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.rafario.myhome.ui.theme.DarkPrimary
import com.rafario.myhome.ui.theme.DarkPrimaryContainer
import com.rafario.myhome.ui.theme.DarkSurfaceContainerHighest
import com.rafario.myhome.ui.theme.LightPrimary
import com.rafario.myhome.ui.theme.LightPrimaryContainer
import com.rafario.myhome.ui.theme.LightSurfaceContainerHighest
import com.rafario.myhome.ui.theme.MyHomeShapes

@Composable
fun OwnColorPaletteSwatch(
    darkTheme: Boolean, modifier: Modifier = Modifier
) {
    val colorScheme = MaterialTheme.colorScheme
    val paletteColors = if (!darkTheme) listOf(
        LightPrimary, LightPrimaryContainer, LightSurfaceContainerHighest
    ) else listOf(
        DarkPrimary, DarkPrimaryContainer, DarkSurfaceContainerHighest
    )
    val containerColor =
        if (!darkTheme)
            colorScheme.surfaceContainerLowest.copy(0.8f)
        else colorScheme.surfaceContainerLow.copy(
            0.8f
        )
    val borderColor = colorScheme.outlineVariant.copy(alpha = if (!darkTheme) 0.3f else 0.4f)

    Row(
        modifier = modifier
            .background(containerColor, shape = MyHomeShapes.Pill)
            .border(1.dp, color = borderColor, shape = MyHomeShapes.Pill)
            .padding(horizontal = 8.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        paletteColors.forEach { color ->
            Box(
                Modifier
                    .size(12.dp)
                    .background(color, shape = CircleShape)
            )
        }
    }
}