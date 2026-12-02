/*
 * SPDX-FileCopyrightText: The LineageOS Project
 * SPDX-FileCopyrightText: ZeroOne OS
 * SPDX-License-Identifier: Apache-2.0
 */

package org.lineageos.updater.updates.button

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Pause
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.android.settingslib.spa.debug.UiModePreviews
import com.android.settingslib.spa.widget.scaffold.MoreOptionsAction
import com.android.settingslib.spa.widget.scaffold.MoreOptionsScope
import org.zeroone.support.expressive.Haptic
import org.zeroone.support.expressive.ZeroOneExpressiveTheme
import org.zeroone.support.expressive.expressiveSquish
import org.zeroone.support.expressive.rememberHaptic

@Composable
fun ActionBar(
    buttons: List<ActionBarButton>,
    menuContent: (@Composable MoreOptionsScope.() -> Unit)? = null,
) {
    val haptic = rememberHaptic()
    val isDark = isSystemInDarkTheme()
    val colorScheme = MaterialTheme.colorScheme
    val buttonPadding = PaddingValues(horizontal = 22.dp, vertical = 11.dp)
    val neutralTonalBg = if (isDark) colorScheme.surfaceContainerHighest else colorScheme.surfaceContainer

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 18.dp, vertical = 14.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        buttons.forEach { button ->
            when (button) {
                is ActionBarButton.Primary -> Button(
                    onClick = {
                        haptic(Haptic.CLICK)
                        button.onClick()
                    },
                    modifier = Modifier
                        .defaultMinSize(minHeight = 44.dp)
                        .expressiveSquish(enabled = button.enabled),
                    shape = CircleShape,
                    contentPadding = buttonPadding,
                    enabled = button.enabled,
                ) {
                    Text(
                        text = button.text,
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontWeight = FontWeight.Bold,
                        ),
                    )
                }

                is ActionBarButton.Tonal,
                is ActionBarButton.Outlined -> FilledTonalButton(
                    onClick = {
                        haptic(Haptic.CLICK)
                        button.onClick()
                    },
                    modifier = Modifier
                        .defaultMinSize(minHeight = 44.dp)
                        .expressiveSquish(enabled = button.enabled),
                    shape = CircleShape,
                    contentPadding = buttonPadding,
                    enabled = button.enabled,
                    colors = ButtonDefaults.filledTonalButtonColors(
                        containerColor = neutralTonalBg,
                        contentColor = colorScheme.onSurface,
                    ),
                ) {
                    Text(
                        text = when (button) {
                            is ActionBarButton.Tonal -> button.text
                            is ActionBarButton.Outlined -> button.text
                            else -> ""
                        },
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontWeight = FontWeight.SemiBold,
                        ),
                    )
                }

                is ActionBarButton.Icon -> FilledTonalIconButton(
                    onClick = {
                        haptic(Haptic.CLICK)
                        button.onClick()
                    },
                    modifier = Modifier
                        .size(44.dp)
                        .expressiveSquish(enabled = button.enabled),
                    shape = CircleShape,
                    enabled = button.enabled,
                    colors = IconButtonDefaults.filledTonalIconButtonColors(
                        containerColor = colorScheme.primaryContainer,
                        contentColor = colorScheme.onPrimaryContainer,
                    ),
                ) {
                    Icon(
                        imageVector = button.imageVector,
                        contentDescription = button.contentDescription,
                        modifier = Modifier.size(20.dp),
                    )
                }
            }
        }

        if (menuContent != null) {
            Spacer(Modifier.weight(1f))
            MoreOptionsAction(content = menuContent)
        }
    }
}

sealed interface ActionBarButton {
    val enabled: Boolean
    val onClick: () -> Unit

    data class Primary(
        val text: String,
        override val enabled: Boolean = true,
        override val onClick: () -> Unit,
    ) : ActionBarButton

    data class Tonal(
        val text: String,
        override val enabled: Boolean = true,
        override val onClick: () -> Unit,
    ) : ActionBarButton

    data class Outlined(
        val text: String,
        override val enabled: Boolean = true,
        override val onClick: () -> Unit,
    ) : ActionBarButton

    data class Icon(
        val imageVector: ImageVector,
        val contentDescription: String? = null,
        override val enabled: Boolean = true,
        override val onClick: () -> Unit,
    ) : ActionBarButton
}

@UiModePreviews
@Composable
private fun ActionBarDownloadPreview() {
    ZeroOneExpressiveTheme {
        ActionBar(
            buttons = listOf(ActionBarButton.Primary(text = "Download") {}),
            menuContent = { MenuItem(text = "View downloads") {} },
        )
    }
}

@UiModePreviews
@Composable
private fun ActionBarDownloadingPreview() {
    ZeroOneExpressiveTheme {
        ActionBar(
            buttons = listOf(
                ActionBarButton.Icon(
                    imageVector = Icons.Outlined.Pause,
                    contentDescription = "Pause",
                ) {},
                ActionBarButton.Tonal(text = "Cancel") {},
            ),
            menuContent = { MenuItem(text = "View downloads") {} },
        )
    }
}

@UiModePreviews
@Composable
private fun ActionBarPausedPreview() {
    ZeroOneExpressiveTheme {
        ActionBar(
            buttons = listOf(
                ActionBarButton.Icon(
                    imageVector = Icons.Outlined.PlayArrow,
                    contentDescription = "Resume",
                ) {},
                ActionBarButton.Tonal(text = "Cancel") {},
            ),
            menuContent = {
                MenuItem(text = "Delete") {}
                MenuItem(text = "View downloads") {}
            },
        )
    }
}
