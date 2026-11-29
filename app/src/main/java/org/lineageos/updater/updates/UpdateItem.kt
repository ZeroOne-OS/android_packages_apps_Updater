/*
 * SPDX-FileCopyrightText: The LineageOS Project
 * SPDX-FileCopyrightText: ZeroOne OS
 * SPDX-License-Identifier: Apache-2.0
 */

package org.lineageos.updater.updates

import android.content.Context
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Archive
import androidx.compose.material.icons.outlined.Pause
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.SystemUpdate
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import com.android.settingslib.spa.debug.UiModePreviews
import com.android.settingslib.spa.framework.theme.SettingsTheme
import org.lineageos.updater.R
import org.lineageos.updater.updates.action.UpdateAction
import org.lineageos.updater.updates.action.UpdateActionType
import org.lineageos.updater.updates.action.UpdateActions
import org.lineageos.updater.updates.button.ActionBar
import org.lineageos.updater.updates.button.ActionBarButton
import org.lineageos.updater.updates.state.ProgressState
import org.lineageos.updater.updates.state.UpdateItemState

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun UpdateItem(
    state: UpdateItemState,
    expanded: Boolean,
    onExpandToggle: (() -> Unit)?,
    onAction: (UpdateAction) -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val colorScheme = MaterialTheme.colorScheme
    val chevronRotation by animateFloatAsState(
        targetValue = if (expanded) 180f else 0f,
        label = "update_item_chevron",
    )

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        color = colorScheme.surfaceContainerLow,
        border = BorderStroke(
            width = 1.dp,
            color = if (state.progress != null) {
                colorScheme.primary.copy(alpha = 0.45f)
            } else {
                colorScheme.outlineVariant.copy(alpha = 0.38f)
            },
        ),
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            key(state.downloadId) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .let { base ->
                            if (onExpandToggle != null) base.clickable(onClick = onExpandToggle)
                            else base
                        }
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(
                                if (state.isLocal) colorScheme.secondaryContainer
                                else colorScheme.primaryContainer,
                            ),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = if (state.isLocal) {
                                Icons.Outlined.Archive
                            } else {
                                Icons.Rounded.SystemUpdate
                            },
                            contentDescription = null,
                            tint = if (state.isLocal) {
                                colorScheme.onSecondaryContainer
                            } else {
                                colorScheme.onPrimaryContainer
                            },
                            modifier = Modifier.size(22.dp),
                        )
                    }

                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(2.dp),
                    ) {
                        Text(
                            text = state.buildDate,
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.SemiBold,
                            ),
                            color = colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = buildString {
                                append(state.buildVersion)
                                if (state.status.isNotEmpty()) {
                                    append("  ·  ")
                                    append(state.status)
                                }
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = if (state.status.isNotEmpty()) {
                                colorScheme.primary
                            } else {
                                colorScheme.onSurfaceVariant
                            },
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }

                    if (onExpandToggle != null) {
                        Icon(
                            imageVector = Icons.Rounded.ExpandMore,
                            contentDescription = null,
                            tint = colorScheme.onSurfaceVariant,
                            modifier = Modifier
                                .size(22.dp)
                                .rotate(chevronRotation),
                        )
                    }
                }
            }

            AnimatedVisibility(visible = expanded) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        when (val progress = state.progress) {
                            is ProgressState.Determinate -> {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.Bottom,
                                ) {
                                    Text(
                                        text = buildAnnotatedString {
                                            withStyle(
                                                MaterialTheme.typography.headlineSmall.copy(
                                                    fontWeight = FontWeight.Bold,
                                                ).toSpanStyle(),
                                            ) {
                                                append(progress.percent.toInt().toString())
                                            }
                                            append("%")
                                        },
                                        color = colorScheme.onSurface,
                                        modifier = Modifier.alignByBaseline(),
                                    )

                                    if (progress.downloadedSize.isNotEmpty()) {
                                        Text(
                                            text = "  ·  ${progress.downloadedSize}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = colorScheme.onSurfaceVariant,
                                            modifier = Modifier
                                                .weight(1f)
                                                .alignByBaseline(),
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                    } else {
                                        Spacer(modifier = Modifier.weight(1f))
                                    }

                                    if (progress.eta.isNotEmpty()) {
                                        Text(
                                            text = progress.eta,
                                            style = MaterialTheme.typography.labelMedium,
                                            color = colorScheme.primary,
                                            modifier = Modifier.alignByBaseline(),
                                        )
                                    }
                                }

                                LinearProgressIndicator(
                                    progress = { (progress.percent / 100f).coerceIn(0f, 1f) },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(8.dp)
                                        .clip(RoundedCornerShape(4.dp)),
                                    strokeCap = StrokeCap.Round,
                                    trackColor = colorScheme.surfaceContainerHighest,
                                )
                            }

                            ProgressState.Indeterminate -> {
                                LinearProgressIndicator(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(8.dp)
                                        .clip(RoundedCornerShape(4.dp)),
                                    strokeCap = StrokeCap.Round,
                                    trackColor = colorScheme.surfaceContainerHighest,
                                )
                            }

                            null -> {
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    MetaPill(text = stringResource(R.string.list_update_size, state.fileSize))
                                    if (state.androidUpdateInfo.isNotEmpty()) {
                                        MetaPill(text = state.androidUpdateInfo)
                                    }
                                    if (state.securityUpdate.isNotEmpty()) {
                                        MetaPill(
                                            text = stringResource(
                                                R.string.list_security_update,
                                                state.securityUpdate,
                                            ),
                                        )
                                    }
                                }

                                Surface(
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(14.dp),
                                    color = colorScheme.surfaceContainerHigh.copy(alpha = 0.65f),
                                ) {
                                    Text(
                                        text = if (state.installNote == R.string.list_major_upgrade_recovery_install) {
                                            stringResource(
                                                state.installNote,
                                                stringResource(R.string.brand_name),
                                            )
                                        } else {
                                            stringResource(state.installNote)
                                        },
                                        style = MaterialTheme.typography.bodySmall,
                                        color = colorScheme.onSurfaceVariant,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    ActionBar(
                        buttons = listOfNotNull(
                            state.actions.primary.toActionBarButton(
                                context,
                                onAction,
                                isPrimary = true,
                            ),
                            state.actions.secondary?.toActionBarButton(context, onAction),
                        ),
                        menuContent = if (state.actions.overflow.isEmpty()) {
                            null
                        } else {
                            {
                                state.actions.overflow.forEach { action ->
                                    MenuItem(
                                        text = action.type.title(context),
                                        enabled = action.enabled,
                                    ) {
                                        onAction(action)
                                    }
                                }
                            }
                        },
                    )
                }
            }
        }
    }
}

@Composable
private fun MetaPill(text: String) {
    Surface(
        shape = RoundedCornerShape(50),
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
        )
    }
}

private fun UpdateAction.toActionBarButton(
    context: Context,
    onAction: (UpdateAction) -> Unit,
    isPrimary: Boolean = false,
): ActionBarButton = when (type) {
    UpdateActionType.PAUSE_DOWNLOAD,
    UpdateActionType.PAUSE_INSTALL -> ActionBarButton.Icon(
        imageVector = Icons.Outlined.Pause,
        contentDescription = type.title(context),
        enabled = enabled,
        onClick = { onAction(this) },
    )

    UpdateActionType.RESUME_DOWNLOAD,
    UpdateActionType.RESUME_INSTALL -> ActionBarButton.Icon(
        imageVector = Icons.Outlined.PlayArrow,
        contentDescription = type.title(context),
        enabled = enabled,
        onClick = { onAction(this) },
    )

    else -> if (isPrimary) {
        ActionBarButton.Primary(
            text = type.title(context),
            enabled = enabled,
            onClick = { onAction(this) },
        )
    } else {
        ActionBarButton.Outlined(
            text = type.title(context),
            enabled = enabled,
            onClick = { onAction(this) },
        )
    }
}

@UiModePreviews
@Composable
private fun UpdateItemIdleCollapsedPreview() {
    SettingsTheme {
        UpdateItem(
            state = UpdateItemState(
                downloadId = "preview",
                buildDate = "Nov 30",
                buildVersion = "ZeroOne 17",
                status = "",
                isLocal = false,
                fileSize = "2.4 GB",
                androidUpdateInfo = "Android 17",
                securityUpdate = "Nov 2026",
                installNote = R.string.list_full_install,
                progress = null,
                actions = UpdateActions(
                    primary = UpdateAction(type = UpdateActionType.START_DOWNLOAD),
                    overflow = listOf(UpdateAction(type = UpdateActionType.VIEW_DOWNLOADS)),
                ),
            ),
            expanded = false,
            onExpandToggle = {},
            onAction = {},
        )
    }
}

@UiModePreviews
@Composable
private fun UpdateItemDownloadingPreview() {
    SettingsTheme {
        UpdateItem(
            state = UpdateItemState(
                downloadId = "preview",
                buildDate = "Nov 30",
                buildVersion = "ZeroOne 17",
                status = "Downloading",
                isLocal = false,
                fileSize = "2.4 GB",
                androidUpdateInfo = "Android 17",
                securityUpdate = "Nov 2026",
                installNote = R.string.list_full_install,
                progress = ProgressState.Determinate(
                    percent = 65f,
                    downloadedSize = "1.5 GB of 2.4 GB",
                    eta = "2 min left",
                ),
                actions = UpdateActions(
                    primary = UpdateAction(type = UpdateActionType.PAUSE_DOWNLOAD),
                    secondary = UpdateAction(type = UpdateActionType.CANCEL_DOWNLOAD),
                    overflow = listOf(UpdateAction(type = UpdateActionType.VIEW_DOWNLOADS)),
                ),
            ),
            expanded = true,
            onExpandToggle = {},
            onAction = {},
        )
    }
}
