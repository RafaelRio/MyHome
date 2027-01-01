package com.rafario.myhome.feature.settings.presentation

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.rafario.myhome.R
import com.rafario.myhome.feature.auth.domain.AuthSession
import com.rafario.myhome.feature.settings.domain.AppearancePreferences
import com.rafario.myhome.feature.settings.domain.ColorSource
import com.rafario.myhome.feature.settings.domain.ThemeMode
import com.rafario.myhome.feature.settings.presentation.components.AppearanceErrorCard
import com.rafario.myhome.feature.settings.presentation.components.AppearanceErrorVariant
import com.rafario.myhome.feature.settings.presentation.components.AppearanceLoadingSkeleton
import com.rafario.myhome.feature.settings.presentation.components.AppearanceProgressIndicator
import com.rafario.myhome.feature.settings.presentation.components.ColorSourcePreferenceGroup
import com.rafario.myhome.feature.settings.presentation.components.ThemePreferenceGroup

@Composable
fun SettingsScreen(
    modifier: Modifier = Modifier,
    onBack: () -> Unit,
    appearanceUiState: AppearanceUiState,
    isSaving: Boolean,
    onThemeModeSelected: (ThemeMode) -> Unit,
    onColorSourceSelected: (ColorSource) -> Unit,
    onRetryRead: () -> Unit,
    hasWriteError: Boolean,
    onRetryWrite: () -> Unit,
    darkTheme: Boolean,
    dynamicColorAvailable: Boolean,
    session: AuthSession
) {
    val appearancePreferences =
        if (appearanceUiState is AppearanceUiState.Success) {
            appearanceUiState.appearancePreferences
        } else {
            AppearancePreferences()
        }

    val presentationState = when (appearanceUiState) {
        is AppearanceUiState.Error -> AppearancePresentationState.ReadError

        AppearanceUiState.Loading -> AppearancePresentationState.Loading

        is AppearanceUiState.Success -> {
            when {
                isSaving -> AppearancePresentationState.Saving
                hasWriteError -> AppearancePresentationState.WriteError
                else -> AppearancePresentationState.Normal
            }
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.surface)
            .safeDrawingPadding()
            .verticalScroll(rememberScrollState())
    ) {
        SettingsHeader(onBack = onBack)
        SettingsAppearanceSection(
            selectedThemeMode = appearancePreferences.themeMode,
            darkTheme = darkTheme,
            onThemeModeSelected = {
                onThemeModeSelected(it)
            },
            selectedColorSource = appearancePreferences.colorSource,
            dynamicColorAvailable = dynamicColorAvailable,
            onColorSourceSelected = {
                onColorSourceSelected(it)
            },
            state = presentationState,
            onRetryRead = onRetryRead,
            onRetryWrite = onRetryWrite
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
    onColorSourceSelected: (ColorSource) -> Unit,
    state: AppearancePresentationState,
    onRetryRead: () -> Unit,
    onRetryWrite: () -> Unit
) {
    val progressMessage = when (state) {
        AppearancePresentationState.Loading ->
            stringResource(R.string.settings_appearance_loading_message)

        AppearancePresentationState.Saving ->
            stringResource(R.string.settings_appearance_saving_message)

        else -> null
    }

    Column(
        modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .padding(top = 16.dp, bottom = 32.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = stringResource(R.string.settings_appearance_title),
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier
                    .align(Alignment.CenterVertically)
                    .padding(horizontal = 4.dp)
                    .semantics { heading() }
            )

            progressMessage?.let { message ->
                AppearanceProgressIndicator(
                    message = message,
                    modifier = Modifier.align(Alignment.CenterVertically)
                )
            }
        }

        when (state) {
            AppearancePresentationState.Loading -> {
                AppearanceLoadingSkeleton(
                    darkTheme = darkTheme
                )
            }

            AppearancePresentationState.ReadError -> {
                AppearanceErrorCard(
                    title = stringResource(R.string.settings_appearance_read_error_title),
                    description = stringResource(R.string.settings_appearance_read_error_description),
                    retryLabel = stringResource(R.string.settings_appearance_read_retry_action),
                    variant = AppearanceErrorVariant.Read,
                    onRetry = onRetryRead
                )
            }

            AppearancePresentationState.Normal,
            AppearancePresentationState.Saving,
            AppearancePresentationState.WriteError -> {

                if (state == AppearancePresentationState.WriteError) {
                    AppearanceErrorCard(
                        title = stringResource(R.string.settings_appearance_write_error_title),
                        description = stringResource(R.string.settings_appearance_write_error_description),
                        retryLabel = stringResource(R.string.settings_appearance_write_retry_action),
                        variant = AppearanceErrorVariant.Write,
                        onRetry = onRetryWrite
                    )
                }

                ThemePreferenceGroup(
                    selectedThemeMode = selectedThemeMode,
                    darkTheme = darkTheme,
                    onThemeModeSelected = onThemeModeSelected,
                    enabled = state != AppearancePresentationState.Saving
                )

                ColorSourcePreferenceGroup(
                    selectedColorSource = selectedColorSource,
                    dynamicColorAvailable = dynamicColorAvailable,
                    onColorSourceSelected = onColorSourceSelected,
                    darkTheme = darkTheme,
                    enabled = state != AppearancePresentationState.Saving
                )
            }
        }
    }
}

private enum class AppearancePresentationState {
    Loading,
    Normal,
    Saving,
    ReadError,
    WriteError
}