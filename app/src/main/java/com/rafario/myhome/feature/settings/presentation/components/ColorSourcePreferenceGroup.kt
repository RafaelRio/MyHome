package com.rafario.myhome.feature.settings.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.rafario.myhome.R
import com.rafario.myhome.feature.settings.domain.ColorSource
import com.rafario.myhome.ui.theme.MyHomeShapes
import com.rafario.myhome.ui.theme.MyHomeTheme

@Composable
fun ColorSourcePreferenceGroup(
    selectedColorSource: ColorSource,
    darkTheme: Boolean,
    dynamicColorAvailable: Boolean,
    onColorSourceSelected: (ColorSource) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {
    val colorScheme = MaterialTheme.colorScheme
    val unselectedContainerColor = if (darkTheme) {
        colorScheme.surfaceContainer
    } else {
        colorScheme.surfaceContainerLowest
    }
    val effectiveColorSource = if (dynamicColorAvailable) {
        selectedColorSource
    } else {
        ColorSource.Own
    }
    val unavailableMessage = stringResource(
        R.string.settings_color_source_dynamic_unavailable_description
    )
    val savedMessage =
        if (!dynamicColorAvailable && selectedColorSource == ColorSource.Dynamic)
            stringResource(R.string.settings_color_source_dynamic_saved_message)
        else null

    PreferenceGroupCard(
        title = stringResource(R.string.settings_color_source_title), modifier = modifier
    ) {
        Column(Modifier.selectableGroup(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            PreferenceOptionRow(
                title = stringResource(R.string.settings_color_source_own_label),
                description = stringResource(
                    R.string.settings_color_source_own_description
                ),
                icon = painterResource(R.drawable.ic_palette),
                selected = effectiveColorSource == ColorSource.Own,
                enabled = enabled,
                onClick = {
                    onColorSourceSelected(ColorSource.Own)
                },
                unselectedContainerColor = unselectedContainerColor,
                titleAccessory = {
                    OwnColorPaletteSwatch(darkTheme = darkTheme)
                })

            PreferenceOptionRow(
                modifier = if (!dynamicColorAvailable) {
                    Modifier.semantics {
                        stateDescription = unavailableMessage
                    }
                } else {
                    Modifier
                },
                title = stringResource(R.string.settings_color_source_dynamic_label),
                description = if (dynamicColorAvailable) {
                    stringResource(R.string.settings_color_source_dynamic_description)
                } else {
                    null
                },
                icon = painterResource(R.drawable.ic_wallpaper),
                selected = effectiveColorSource == ColorSource.Dynamic,
                enabled = enabled && dynamicColorAvailable,
                onClick = {
                    onColorSourceSelected(ColorSource.Dynamic)
                },
                unselectedContainerColor = unselectedContainerColor,
                titleAccessory = if (!dynamicColorAvailable) {
                    {
                        Text(
                            text = stringResource(R.string.common_not_available),
                            style = MaterialTheme.typography.labelMedium,
                            color = colorScheme.onSurfaceVariant,
                            modifier = Modifier
                                .background(
                                    color = colorScheme.surfaceContainerHighest,
                                    shape = MyHomeShapes.Pill
                                )
                                .padding(horizontal = 12.dp, vertical = 4.dp)
                        )
                    }
                } else {
                    null
                })
        }

        if (!dynamicColorAvailable) {
            DynamicColorCompatibilityNotice(
                message = unavailableMessage,
                savedMessage = savedMessage
            )
        }
    }
}

@Composable
private fun DynamicColorCompatibilityNotice(
    message: String, modifier: Modifier = Modifier, savedMessage: String? = null
) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(8.dp)) {
        HorizontalDivider(
            color = MaterialTheme.colorScheme.outlineVariant.copy(
                alpha = 0.3f
            )
        )
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Icon(
                painterResource(R.drawable.ic_info),
                contentDescription = null,
                modifier = Modifier.size(16.dp),
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    message,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                savedMessage?.let {
                    Text(
                        it,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

        }
    }
}

@Composable
private fun ColorSourceGroupPreview(
    selectedColorSource: ColorSource,
    dynamicColorAvailable: Boolean
) {
    MyHomeTheme(
        darkTheme = false,
        dynamicColor = false
    ) {
        ColorSourcePreferenceGroup(
            selectedColorSource = selectedColorSource,
            darkTheme = false,
            dynamicColorAvailable = dynamicColorAvailable,
            onColorSourceSelected = {}
        )
    }
}

@Preview(name = "Compatible - Own", widthDp = 360)
@Composable
private fun OwnColorPreview() {
    ColorSourceGroupPreview(ColorSource.Own, true)
}

@Preview(name = "Compatible - Dynamic", widthDp = 360)
@Composable
private fun DynamicColorPreview() {
    ColorSourceGroupPreview(ColorSource.Dynamic, true)
}

@Preview(name = "Incompatible - Own", widthDp = 360)
@Composable
private fun UnavailableOwnColorPreview() {
    ColorSourceGroupPreview(ColorSource.Own, false)
}

@Preview(name = "Incompatible - Dynamic guardado", widthDp = 360)
@Preview(name = "Texto ampliado", widthDp = 240, fontScale = 2f)
@Composable
private fun UnavailableDynamicColorPreview() {
    ColorSourceGroupPreview(ColorSource.Dynamic, false)
}