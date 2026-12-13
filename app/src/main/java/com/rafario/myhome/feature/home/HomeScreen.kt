package com.rafario.myhome.feature.home

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarDefaults
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.disabled
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.isTraversalGroup
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign.Companion.Center
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.rafario.myhome.R
import com.rafario.myhome.ui.theme.MyHomeShapes

// Umbrales de diseño: no modifican la escala de fuente del usuario.
private const val LargeFontScale = 1.3f
private val CompactContentWidth = 340.dp
private val TwoRowNavigationMinHeight = 480.dp
private val NavigationItemSpacing = 8.dp

@Composable
fun HomeScreen(
    onOpenSettings: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Scaffold(
        modifier = modifier,
        containerColor = MaterialTheme.colorScheme.surface,
        bottomBar = { HomeBottomNavigation() }
    ) { innerPadding ->
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .consumeWindowInsets(innerPadding)
        ) {
            val adaptiveLayout = LocalDensity.current.fontScale > LargeFontScale ||
                    maxWidth < CompactContentWidth

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(bottom = 24.dp)
            ) {
                HomeHeader(
                    onOpenSettings = onOpenSettings,
                    adaptiveLayout = adaptiveLayout
                )
                HomeWelcomeCard(
                    adaptiveLayout = adaptiveLayout,
                    modifier = Modifier.padding(top = 16.dp)
                )
                HomeAreasSection(
                    adaptiveLayout = adaptiveLayout,
                    modifier = Modifier.padding(top = 24.dp)
                )
            }
        }
    }
}

private data class HomeDestination(
    val iconRes: Int,
    val label: String,
    val selected: Boolean = false,
    val enabled: Boolean = false,
)

private fun navigationRequiredWidth(
    itemCount: Int,
    minItemWidth: Dp
): Dp {
    return minItemWidth * itemCount +
            NavigationItemSpacing * (itemCount - 1).coerceAtLeast(0)
}

@Composable
private fun HomeBottomNavigation() {
    val navigationDescription =
        stringResource(R.string.accessibility_main_navigation)
    val destinations = listOf(
        HomeDestination(
            R.drawable.ic_home_filled,
            stringResource(R.string.navigation_home),
            selected = true,
            enabled = true
        ),
        HomeDestination(
            R.drawable.ic_shopping_bag,
            stringResource(R.string.navigation_shopping)
        ),
        HomeDestination(
            R.drawable.ic_restaurant,
            stringResource(R.string.navigation_food)
        ),
        HomeDestination(
            R.drawable.ic_cottage,
            stringResource(R.string.navigation_household)
        )
    )
    val textMeasurer = rememberTextMeasurer()
    val density = LocalDensity.current
    val labelStyle = MaterialTheme.typography.labelMedium

    // Medir los textos reales, con su idioma y escala de fuente actuales.
    val widestLabel = destinations.maxOf { destination ->
        textMeasurer.measure(
            text = destination.label,
            style = labelStyle,
            softWrap = false,
            maxLines = 1
        ).size.width
    }
    // Margen de seguridad para el texto y la separación interna de Material.
    val minItemWidth = maxOf(
        64.dp,
        with(density) { widestLabel.toDp() } + 8.dp
    )

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surfaceContainer)
            .windowInsetsPadding(NavigationBarDefaults.windowInsets)
            .semantics(mergeDescendants = false) {
                contentDescription = navigationDescription
                isTraversalGroup = true
            }
    ) {
        val availableWidth = maxWidth
        val useTwoRows = navigationRequiredWidth(
            destinations.size,
            minItemWidth
        ) > availableWidth &&
                maxHeight >= TwoRowNavigationMinHeight

        Column(Modifier.fillMaxWidth()) {
            val rows = if (useTwoRows) destinations.chunked(2) else listOf(destinations)
            rows.forEach { row ->
                HomeNavigationRow(
                    destinations = row,
                    availableWidth = availableWidth,
                    minItemWidth = minItemWidth
                )
            }
        }
    }
}

@Composable
private fun HomeNavigationRow(
    destinations: List<HomeDestination>,
    availableWidth: Dp,
    minItemWidth: Dp,
) {
    val minimumWidth = navigationRequiredWidth(
        destinations.size,
        minItemWidth
    )
    val rowWidth = maxOf(availableWidth, minimumWidth)
    // Alternativa para ventanas muy estrechas o de poca altura (p. ej. horizontal).
    val scrollModifier = if (minimumWidth > availableWidth) {
        Modifier.horizontalScroll(rememberScrollState())
    } else {
        Modifier
    }

    Box(
        Modifier
            .fillMaxWidth()
            .then(scrollModifier)
    ) {
        NavigationBar(
            modifier = Modifier.width(rowWidth),
            containerColor = MaterialTheme.colorScheme.surfaceContainer,
            tonalElevation = 0.dp,
            // El contenedor exterior ya se ocupa de los insets, una sola vez.
            windowInsets = WindowInsets(0, 0, 0, 0)
        ) {
            destinations.forEach { destination ->
                NavigationButton(
                    icon = painterResource(destination.iconRes),
                    text = destination.label,
                    selected = destination.selected,
                    enabled = destination.enabled,
                    onClick = {}
                )
            }
        }
    }
}

@Composable
private fun RowScope.NavigationButton(
    icon: Painter,
    text: String,
    selected: Boolean,
    enabled: Boolean,
    onClick: () -> Unit,
) {
    val colorScheme = MaterialTheme.colorScheme

    if (!enabled) {
        UnavailableNavigationItem(
            icon = icon,
            text = text
        )
        return
    }

    NavigationBarItem(
        selected = selected,
        onClick = onClick,
        icon = {
            Icon(
                painter = icon,
                contentDescription = null,
                modifier = Modifier.size(22.dp)
            )
        },
        label = {
            Text(
                text = text,
                style = MaterialTheme.typography.labelMedium,
                textAlign = Center,
                softWrap = false
            )
        },
        colors = NavigationBarItemDefaults.colors(
            selectedIconColor = colorScheme.onPrimaryContainer,
            selectedTextColor = colorScheme.primary,
            indicatorColor = colorScheme.primaryContainer,
            unselectedIconColor = colorScheme.onSurfaceVariant,
            unselectedTextColor = colorScheme.onSurfaceVariant,
            disabledIconColor = colorScheme.onSurfaceVariant,
            disabledTextColor = colorScheme.onSurfaceVariant
        )
    )
}

@Composable
private fun RowScope.UnavailableNavigationItem(
    icon: Painter,
    text: String
) {
    val colorScheme = MaterialTheme.colorScheme
    val unavailable = stringResource(R.string.common_not_available)

    Column(
        modifier = Modifier
            .weight(1f)
            .heightIn(min = 80.dp)
            .semantics(mergeDescendants = true) {
                disabled()
                stateDescription = unavailable
            },
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier.size(
                width = 64.dp,
                height = 32.dp
            ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                painter = icon,
                contentDescription = null,
                tint = colorScheme.onSurfaceVariant,
                modifier = Modifier.size(22.dp)
            )
        }

        Text(
            text = text,
            style = MaterialTheme.typography.labelMedium,
            color = colorScheme.onSurfaceVariant,
            textAlign = Center,
            softWrap = false,
            modifier = Modifier.padding(top = 4.dp)
        )
    }
}

@Composable
private fun HomeSettingsButton(
    onOpenSettings: () -> Unit,
    modifier: Modifier = Modifier,
) {
    OutlinedButton(
        onClick = onOpenSettings,
        modifier = modifier.heightIn(min = 48.dp),
        shape = CircleShape,
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
            contentColor = MaterialTheme.colorScheme.onSurface
        ),
        border = BorderStroke(
            width = 1.dp,
            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)
        )
    ) {
        Icon(
            painter = painterResource(R.drawable.ic_settings),
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary
        )
        Text(
            text = stringResource(R.string.common_settings),
            style = MaterialTheme.typography.labelLarge,
            modifier = Modifier.padding(horizontal = 4.dp)
        )
    }
}

@Composable
private fun HomeHeader(
    onOpenSettings: () -> Unit,
    adaptiveLayout: Boolean,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
    ) {
        if (adaptiveLayout) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                HomeBrand(
                    modifier = Modifier.heightIn(min = 48.dp)
                )

                HomeSettingsButton(
                    onOpenSettings = onOpenSettings
                )
            }
        } else {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                HomeBrand(
                    modifier = Modifier.weight(1f)
                )

                HomeSettingsButton(
                    onOpenSettings = onOpenSettings
                )
            }
        }

        Text(
            text = stringResource(R.string.home_title),
            style = MaterialTheme.typography.headlineLarge,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier
                .padding(top = 16.dp)
                .semantics { heading() }
        )
    }
}

@Composable
private fun HomeBrand(modifier: Modifier = Modifier) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .background(
                    color = MaterialTheme.colorScheme.primary,
                    shape = MyHomeShapes.Seal
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                painter = painterResource(R.drawable.ic_myhome_logo),
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onPrimary
            )
        }
        Text(
            text = stringResource(R.string.app_name),
            style = MaterialTheme.typography.titleLarge
        )
    }
}

@Composable
private fun HomeWelcomeCard(
    adaptiveLayout: Boolean,
    modifier: Modifier = Modifier,
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        shape = MyHomeShapes.Hero,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary
        )
    ) {
        Row(
            modifier = Modifier.padding(20.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = stringResource(R.string.home_welcome_title),
                    style = MaterialTheme.typography.titleLarge
                )
                Text(
                    text = stringResource(R.string.home_welcome_description),
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = if (adaptiveLayout) Modifier else Modifier.widthIn(max = 210.dp)
                )
            }

            // El icono es decorativo: se puede omitir para dar más ancho al texto.
            if (!adaptiveLayout) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(56.dp)
                        .background(
                            MaterialTheme.colorScheme.primaryContainer,
                            shape = MyHomeShapes.Card
                        )
                ) {
                    Icon(
                        painter = painterResource(R.drawable.ic_cottage_filled),
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.size(28.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun HomeAreasSection(
    adaptiveLayout: Boolean,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = stringResource(R.string.home_areas_title),
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.semantics { heading() }
        )
        HomeAreaCard(
            icon = painterResource(R.drawable.ic_shopping_bag),
            title = stringResource(R.string.navigation_shopping),
            description = stringResource(R.string.home_shopping_description),
            adaptiveLayout = adaptiveLayout
        )
        HomeAreaCard(
            icon = painterResource(R.drawable.ic_restaurant),
            title = stringResource(R.string.navigation_food),
            description = stringResource(R.string.home_food_description),
            adaptiveLayout = adaptiveLayout
        )
        HomeAreaCard(
            icon = painterResource(R.drawable.ic_cottage),
            title = stringResource(R.string.navigation_household),
            description = stringResource(R.string.home_household_description),
            adaptiveLayout = adaptiveLayout
        )
    }
}

@Composable
private fun HomeAreaCard(
    icon: Painter,
    title: String,
    description: String,
    adaptiveLayout: Boolean,
    modifier: Modifier = Modifier,
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = MyHomeShapes.Card,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
            contentColor = MaterialTheme.colorScheme.onSurfaceVariant
        ),
        border = BorderStroke(
            width = 1.dp,
            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)
        )
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (!adaptiveLayout) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(48.dp)
                        .background(
                            MaterialTheme.colorScheme.surfaceContainerHigh,
                            shape = MyHomeShapes.AreaIcon
                        )
                ) {
                    Icon(
                        painter = icon,
                        contentDescription = null,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(title, style = MaterialTheme.typography.titleMedium)
                    Box(
                        modifier = Modifier.background(
                            MaterialTheme.colorScheme.surfaceContainerHighest,
                            shape = CircleShape
                        )
                    ) {
                        Text(
                            text = stringResource(R.string.common_not_available),
                            style = MaterialTheme.typography.labelMedium,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                Text(description, style = MaterialTheme.typography.bodyMedium)
            }
        }
    }
}