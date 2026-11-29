/*
 * SPDX-FileCopyrightText: The LineageOS Project
 * SPDX-FileCopyrightText: ZeroOne OS
 * SPDX-License-Identifier: Apache-2.0
 */

package org.lineageos.updater.updates.button

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Pause
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material3.Button
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.android.settingslib.spa.debug.UiModePreviews
import com.android.settingslib.spa.framework.theme.SettingsTheme
import com.android.settingslib.spa.widget.scaffold.MoreOptionsAction
import com.android.settingslib.spa.widget.scaffold.MoreOptionsScope

@Composable
fun ActionBar(
    buttons: List<ActionBarButton>,
    menuContent: (@Composable MoreOptionsScope.() -> Unit)? = null,
) {
    val pillShape = RoundedCornerShape(50)
    val buttonPadding = PaddingValues(horizontal = 18.dp, vertical = 10.dp)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        buttons.forEach { button ->
            when (button) {
                is ActionBarButton.Primary -> Button(
                    onClick = button.onClick,
                    shape = pillShape,
                    contentPadding = buttonPadding,
                    enabled = button.enabled,
                ) {
                    Text(
                        text = button.text,
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontWeight = FontWeight.SemiBold,
                        ),
                    )
                }

                is ActionBarButton.Tonal -> FilledTonalButton(
                    onClick = button.onClick,
                    shape = pillShape,
                    contentPadding = buttonPadding,
                    enabled = button.enabled,
                ) {
                    Text(
                        text = button.text,
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontWeight = FontWeight.SemiBold,
                        ),
                    )
                }

                is ActionBarButton.Outlined -> OutlinedButton(
                    onClick = button.onClick,
                    shape = pillShape,
                    contentPadding = buttonPadding,
                    enabled = button.enabled,
                ) {
                    Text(button.text)
                }

                is ActionBarButton.Icon -> FilledTonalIconButton(
                    onClick = button.onClick,
                    enabled = button.enabled,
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
    SettingsTheme {
        ActionBar(
            buttons = listOf(ActionBarButton.Primary(text = "Download") {}),
            menuContent = { MenuItem(text = "View downloads") {} },
        )
    }
}

@UiModePreviews
@Composable
private fun ActionBarDownloadingPreview() {
    SettingsTheme {
        ActionBar(
            buttons = listOf(
                ActionBarButton.Icon(
                    imageVector = Icons.Outlined.Pause,
                    contentDescription = "Pause",
                ) {},
                ActionBarButton.Outlined(text = "Cancel") {},
            ),
            menuContent = { MenuItem(text = "View downloads") {} },
        )
    }
}

@UiModePreviews
@Composable
private fun ActionBarPausedPreview() {
    SettingsTheme {
        ActionBar(
            buttons = listOf(
                ActionBarButton.Icon(
                    imageVector = Icons.Outlined.PlayArrow,
                    contentDescription = "Resume",
                ) {},
                ActionBarButton.Outlined(text = "Cancel") {},
            ),
            menuContent = {
                MenuItem(text = "Delete") {}
                MenuItem(text = "View downloads") {}
            },
        )
    }
}
