package com.rafario.myhome.feature.settings

import android.os.Build
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedIconButton
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.rafario.myhome.R

@Composable
fun SettingsScreen(
    modifier: Modifier = Modifier,
    onBack: () -> Unit
) {
    var selectedThemeMode by rememberSaveable {
        mutableStateOf(ThemeMode.System)
    }
    var selectedColorSource by rememberSaveable { mutableStateOf(ColorSource.Own) }
    val dynamicColorAvailable = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S

    val darkTheme = isSystemInDarkTheme()
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.surface)
            .safeDrawingPadding()
            .verticalScroll(rememberScrollState())
    ) {
        SettingsHeader(onBack = onBack)
        SettingsAppearanceSection(
            selectedThemeMode = selectedThemeMode,
            darkTheme = darkTheme,
            onThemeModeSelected = {
                selectedThemeMode = it
            },
            selectedColorSource = selectedColorSource,
            dynamicColorAvailable = dynamicColorAvailable,
            onColorSourceSelected = {
                selectedColorSource = it
            }
        )
    }
}

@Composable
private fun SettingsHeader(
    modifier: Modifier = Modifier,
    onBack: () -> Unit
) {
    Column(
        modifier = modifier.fillMaxWidth()
    ) {
        OutlinedIconButton(
            modifier = Modifier
                .padding(start = 12.dp)
                .minimumInteractiveComponentSize()
                .size(40.dp),
            onClick = onBack,
            shape = CircleShape,
            border = BorderStroke(
                width = 1.dp,
                color = MaterialTheme.colorScheme
                    .outlineVariant.copy(alpha = 0.4f)
            ),
            colors = IconButtonDefaults.outlinedIconButtonColors(
                containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                contentColor = MaterialTheme.colorScheme.onSurface
            )
        ) {
            Icon(
                painter = painterResource(R.drawable.ic_arrow_back),
                contentDescription = stringResource(
                    R.string.accessibility_back_to_home_content_description
                ),
                modifier = Modifier.size(22.dp)
            )
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    start = 16.dp,
                    end = 16.dp,
                    top = 16.dp,
                    bottom = 8.dp
                ),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = stringResource(R.string.common_settings),
                style = MaterialTheme.typography.headlineLarge,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.semantics { heading() }
            )

            Text(
                text = stringResource(
                    R.string.settings_appearance_description
                ),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun SettingsAppearanceSection(
    modifier: Modifier = Modifier,
    selectedThemeMode: ThemeMode,
    darkTheme: Boolean,
    onThemeModeSelected: (ThemeMode) -> Unit,
    selectedColorSource: ColorSource,
    dynamicColorAvailable: Boolean,
    onColorSourceSelected: (ColorSource) -> Unit
) {
    Column(
        modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .padding(top = 16.dp, bottom = 32.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = stringResource(R.string.settings_appearance_title),
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.padding(horizontal = 4.dp).semantics { heading() }
        )

        ThemePreferenceGroup(
            selectedThemeMode = selectedThemeMode,
            darkTheme = darkTheme,
            onThemeModeSelected = onThemeModeSelected
        )

        ColorSourcePreferenceGroup(
            selectedColorSource = selectedColorSource,
            dynamicColorAvailable = dynamicColorAvailable,
            onColorSourceSelected = onColorSourceSelected,
            darkTheme = darkTheme
        )
    }
}