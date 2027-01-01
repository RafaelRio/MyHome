package com.rafario.myhome.feature.settings.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.rafario.myhome.R
import com.rafario.myhome.ui.theme.MyHomeShapes

@Composable
fun AppearanceLoadingSkeleton(
    darkTheme: Boolean,
    modifier: Modifier = Modifier
) {
    val containerColor =
        if (!darkTheme) MaterialTheme.colorScheme.surfaceContainerLowest
        else MaterialTheme.colorScheme.surfaceContainer

    Column(verticalArrangement = Arrangement.spacedBy(12.dp), modifier = modifier) {
        PreferenceGroupCard(title = stringResource(R.string.settings_theme_title)) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                repeat(3) {
                    PreferenceOptionSkeleton(containerColor = containerColor)
                }
            }
        }

        PreferenceGroupCard(title = stringResource(R.string.settings_color_source_title)) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                repeat(2) {
                    PreferenceOptionSkeleton(containerColor = containerColor)
                }
            }
        }
    }
}

@Composable
private fun PreferenceOptionSkeleton(
    containerColor: Color,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .background(color = containerColor, shape = MyHomeShapes.Seal)
            .border(
                width = 1.dp,
                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.25f),
                shape = MyHomeShapes.Seal
            )
            .padding(12.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .background(
                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                    shape = MyHomeShapes.Small
                )
        )

        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(0.65f)
                    .background(
                        color = MaterialTheme.colorScheme.surfaceContainerHighest,
                        shape = MyHomeShapes.Small
                    )
                    .height(16.dp)
            )
            Box(
                modifier = Modifier
                    .fillMaxWidth(0.9f)
                    .background(
                        color = MaterialTheme.colorScheme.surfaceContainerHigh,
                        shape = MyHomeShapes.Small
                    )
                    .height(12.dp)
            )
        }

        Box(
            modifier = Modifier
                .size(20.dp)
                .background(
                    color = MaterialTheme.colorScheme.surfaceContainerHighest,
                    shape = CircleShape
                )
        )
    }
}