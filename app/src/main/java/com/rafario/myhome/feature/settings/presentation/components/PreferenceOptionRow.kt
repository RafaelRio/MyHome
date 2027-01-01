package com.rafario.myhome.feature.settings.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.disabled
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.rafario.myhome.R
import com.rafario.myhome.ui.theme.MyHomeShapes
import com.rafario.myhome.ui.theme.MyHomeTheme

@Composable
fun PreferenceOptionRow(
    title: String,
    icon: Painter,
    selected: Boolean,
    onClick: () -> Unit,
    unselectedContainerColor: Color,
    modifier: Modifier = Modifier,
    description: String? = null,
    enabled: Boolean = true,
    titleAccessory: (@Composable () -> Unit)? = null
) {
    val colorScheme = MaterialTheme.colorScheme
    val colors = when {
        enabled && selected -> PreferenceOptionColors(
            containerColor = colorScheme.secondaryContainer,
            borderColor = colorScheme.primary.copy(alpha = 0.4f),
            titleColor = colorScheme.onSecondaryContainer,
            descriptionColor = colorScheme.onSecondaryContainer,
            iconContainerColor = colorScheme.primaryContainer,
            iconColor = colorScheme.onPrimaryContainer
        )

        enabled && !selected -> PreferenceOptionColors(
            containerColor = unselectedContainerColor,
            borderColor = colorScheme.outlineVariant.copy(alpha = 0.3f),
            titleColor = colorScheme.onSurface,
            descriptionColor = colorScheme.onSurfaceVariant,
            iconContainerColor = colorScheme.surfaceContainerHigh,
            iconColor = colorScheme.onSurfaceVariant
        )

        !enabled && selected -> PreferenceOptionColors(
            containerColor = colorScheme.surfaceContainerHigh,
            borderColor = colorScheme.outlineVariant,
            titleColor = colorScheme.onSurfaceVariant,
            descriptionColor = colorScheme.onSurfaceVariant,
            iconContainerColor = colorScheme.surfaceContainerHighest,
            iconColor = colorScheme.onSurfaceVariant
        )

        else -> PreferenceOptionColors(
            containerColor = colorScheme.surfaceContainer,
            borderColor = colorScheme.outlineVariant.copy(alpha = 0.3f),
            titleColor = colorScheme.onSurfaceVariant,
            descriptionColor = colorScheme.onSurfaceVariant,
            iconContainerColor = colorScheme.surfaceContainerHigh,
            iconColor = colorScheme.onSurfaceVariant
        )
    }

    val selectionModifier = if (enabled) Modifier.selectable(
        selected = selected, role = Role.RadioButton, onClick = onClick
    ) else Modifier.semantics(mergeDescendants = true) {
        role = Role.RadioButton
        this.selected = selected
        disabled()
    }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .clip(MyHomeShapes.Seal)
            .background(color = colors.containerColor)
            .border(1.dp, color = colors.borderColor, shape = MyHomeShapes.Seal)
            .then(selectionModifier)
            .padding(12.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .background(color = colors.iconContainerColor, shape = MyHomeShapes.Small),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                painter = icon,
                contentDescription = null,
                modifier = Modifier.size(22.dp),
                tint = colors.iconColor
            )
        }

        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            if (titleAccessory == null) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = colors.titleColor
                )
            } else {
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleMedium,
                        color = colors.titleColor,
                        modifier = Modifier.align(Alignment.CenterVertically)
                    )

                    Box(
                        modifier = Modifier.align(Alignment.CenterVertically)
                    ) {
                        titleAccessory()
                    }
                }
            }

            description?.let {
                Text(
                    text = it,
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.descriptionColor
                )
            }
        }

        RadioButton(
            selected = selected,
            onClick = null,
            enabled = enabled,
            colors = RadioButtonDefaults.colors(
                selectedColor = colorScheme.primary,
                unselectedColor = colorScheme.onSurfaceVariant,
                disabledSelectedColor = colorScheme.onSurfaceVariant,
                disabledUnselectedColor = colorScheme.onSurfaceVariant
            )
        )
    }
}

@Preview(name = "Ancho normal", widthDp = 360, showBackground = true)
@Preview(name = "Texto ampliado", widthDp = 240, fontScale = 2f, showBackground = true)
@Composable
private fun PreferenceOptionRowAccessoryPreview() {
    MyHomeTheme(darkTheme = true, dynamicColor = true) {
        PreferenceOptionRow(
            title = "Colores propios",
            description = "Utiliza la paleta original de MyHome.",
            icon = painterResource(R.drawable.ic_light_mode),
            selected = true,
            onClick = {},
            unselectedContainerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
            titleAccessory = {
                OwnColorPaletteSwatch(darkTheme = true)
            }
        )
    }
}
private data class PreferenceOptionColors(
    val containerColor: Color,
    val borderColor: Color,
    val titleColor: Color,
    val descriptionColor: Color,
    val iconContainerColor: Color,
    val iconColor: Color
)