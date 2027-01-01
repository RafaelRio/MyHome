package com.rafario.myhome.feature.settings.presentation.components

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.rafario.myhome.R
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.tooling.preview.Preview
import com.rafario.myhome.feature.settings.domain.ThemeMode
import com.rafario.myhome.ui.theme.MyHomeTheme

private val themeModeList = listOf(
    ThemePreferenceOption(
        mode = ThemeMode.System,
        titleRes = R.string.settings_theme_system_label,
        descriptionRes = R.string.settings_theme_system_description,
        iconRes = R.drawable.ic_brightness_auto
    ),
    ThemePreferenceOption(
        mode = ThemeMode.Light,
        titleRes = R.string.settings_theme_light_label,
        descriptionRes = R.string.settings_theme_light_description,
        iconRes = R.drawable.ic_light_mode
    ),
    ThemePreferenceOption(
        mode = ThemeMode.Dark,
        titleRes = R.string.settings_theme_dark_label,
        descriptionRes = R.string.settings_theme_dark_description,
        iconRes = R.drawable.ic_dark_mode
    ),
)

@Composable
fun ThemePreferenceGroup(
    selectedThemeMode: ThemeMode,
    darkTheme: Boolean,
    onThemeModeSelected: (ThemeMode) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {
    val colorScheme = MaterialTheme.colorScheme

    val unselectedContainerColor = if (darkTheme) {
        colorScheme.surfaceContainer
    } else {
        colorScheme.surfaceContainerLowest
    }

    PreferenceGroupCard(
        title = stringResource(R.string.settings_theme_title),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .selectableGroup(),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            themeModeList.forEach {
                PreferenceOptionRow(
                    title = stringResource(it.titleRes),
                    icon = painterResource(it.iconRes),
                    selected = selectedThemeMode == it.mode,
                    onClick = { onThemeModeSelected(it.mode) },
                    unselectedContainerColor = unselectedContainerColor,
                    description = stringResource(it.descriptionRes),
                    enabled = enabled
                )
            }
        }
    }

}

private data class ThemePreferenceOption(
    val mode: ThemeMode,
    @param:StringRes val titleRes: Int,
    @param:StringRes val descriptionRes: Int,
    @param:DrawableRes val iconRes: Int,
)

@Composable
private fun ThemePreferenceGroupPreviewContent(
    darkTheme: Boolean = false,
    enabled: Boolean = true,
    initialThemeMode: ThemeMode = ThemeMode.System
) {
    var selectedThemeMode by remember {
        mutableStateOf(initialThemeMode)
    }

    MyHomeTheme(darkTheme = darkTheme) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.surface)
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
        ) {
            ThemePreferenceGroup(
                selectedThemeMode = selectedThemeMode,
                darkTheme = darkTheme,
                onThemeModeSelected = {
                    selectedThemeMode = it
                },
                enabled = enabled
            )
        }
    }
}

@Preview(
    name = "Theme Group - Light",
    widthDp = 412,
    heightDp = 892,
    showBackground = true
)
@Composable
private fun ThemePreferenceGroupLightPreview() {
    ThemePreferenceGroupPreviewContent(
        darkTheme = false
    )
}

@Preview(
    name = "Theme Group - Dark",
    widthDp = 412,
    heightDp = 892,
    showBackground = true
)
@Composable
private fun ThemePreferenceGroupDarkPreview() {
    ThemePreferenceGroupPreviewContent(
        darkTheme = true
    )
}
@Preview(
    name = "Theme Group - Disabled",
    widthDp = 412,
    heightDp = 892,
    showBackground = true
)
@Composable
private fun ThemePreferenceGroupDisabledPreview() {
    ThemePreferenceGroupPreviewContent(
        darkTheme = false,
        enabled = false,
        initialThemeMode = ThemeMode.Dark
    )
}

@Preview(
    name = "Theme Group - Accessibility",
    widthDp = 320,
    heightDp = 640,
    fontScale = 2f,
    showBackground = true
)
@Composable
private fun ThemePreferenceGroupAccessibilityPreview() {
    ThemePreferenceGroupPreviewContent(
        darkTheme = false
    )
}