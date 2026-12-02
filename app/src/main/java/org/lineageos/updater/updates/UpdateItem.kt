/*
 * SPDX-FileCopyrightText: The LineageOS Project
 * SPDX-FileCopyrightText: ZeroOne OS
 * SPDX-License-Identifier: Apache-2.0
 */

package org.lineageos.updater.updates

import android.content.Context
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Pause
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.SystemUpdate
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import com.android.settingslib.spa.debug.UiModePreviews
import org.lineageos.updater.R
import org.lineageos.updater.updates.action.UpdateAction
import org.lineageos.updater.updates.action.UpdateActionType
import org.lineageos.updater.updates.action.UpdateActions
import org.lineageos.updater.updates.button.ActionBar
import org.lineageos.updater.updates.button.ActionBarButton
import org.lineageos.updater.updates.state.ProgressState
import org.lineageos.updater.updates.state.UpdateItemState
import org.zeroone.support.expressive.CookieIconBadge
import org.zeroone.support.expressive.ExpressiveChip
import org.zeroone.support.expressive.ExpressiveTone
import org.zeroone.support.expressive.Haptic
import org.zeroone.support.expressive.WavyLinearProgressBar
import org.zeroone.support.expressive.ZeroOneExpressiveTheme
import org.zeroone.support.expressive.rememberHaptic
import org.zeroone.support.expressive.rememberTonePair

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
    val haptic = rememberHaptic()
    val isDark = isSystemInDarkTheme()
    val colorScheme = MaterialTheme.colorScheme
    val itemTone = if (state.isLocal) ExpressiveTone.TEAL else ExpressiveTone.PRIMARY
    val tonePair = rememberTonePair(itemTone)
    val badgeBg = if (isDark) tonePair.badge else tonePair.container
    val badgeFg = if (isDark) tonePair.onBadge else tonePair.onContainer

    val baseSurface = if (isDark) colorScheme.surfaceContainerHigh else colorScheme.surfaceContainerLowest
    val cardColor = if (state.progress != null) {
        lerp(baseSurface, tonePair.container, if (isDark) 0.35f else 0.40f)
    } else {
        baseSurface
    }
    val insetColor = if (isDark) {
        colorScheme.surfaceContainerHighest.copy(alpha = 0.65f)
    } else {
        colorScheme.surfaceContainerLow
    }

    val chevronRotation by animateFloatAsState(
        targetValue = if (expanded) 180f else 0f,
        label = "update_item_chevron",
    )

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(28.dp),
        color = cardColor,
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            key(state.downloadId) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .let { base ->
                            if (onExpandToggle != null) {
                                base.clickable {
                                    haptic(Haptic.CLICK)
                                    onExpandToggle()
                                }
                            } else {
                                base
                            }
                        }
                        .padding(horizontal = 18.dp, vertical = 16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    CookieIconBadge(
                        icon = if (state.isLocal) {
                            Icons.Outlined.Archive
                        } else {
                            Icons.Rounded.SystemUpdate
                        },
                        containerColor = badgeBg,
                        iconTint = badgeFg,
                        lobes = itemTone.cookieLobes,
                        size = 44.dp,
                        iconSize = 22.dp,
                    )

                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(2.dp),
                    ) {
                        Text(
                            text = state.buildDate,
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Bold,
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
                            .padding(horizontal = 18.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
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

                                WavyLinearProgressBar(
                                    progress = (progress.percent / 100f).coerceIn(0f, 1f),
                                    color = colorScheme.primary,
                                    trackColor = colorScheme.surfaceContainerHighest,
                                    modifier = Modifier.fillMaxWidth(),
                                )
                            }

                            ProgressState.Indeterminate -> {
                                WavyLinearProgressBar(
                                    progress = null,
                                    color = colorScheme.primary,
                                    trackColor = colorScheme.surfaceContainerHighest,
                                    modifier = Modifier.fillMaxWidth(),
                                )
                            }

                            null -> {
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    ExpressiveChip(
                                        label = stringResource(R.string.list_update_size, state.fileSize),
                                        containerColor = insetColor,
                                        contentColor = colorScheme.onSurfaceVariant,
                                    )
                                    if (state.androidUpdateInfo.isNotEmpty()) {
                                        ExpressiveChip(
                                            label = state.androidUpdateInfo,
                                            containerColor = insetColor,
                                            contentColor = colorScheme.onSurfaceVariant,
                                        )
                                    }
                                    if (state.securityUpdate.isNotEmpty()) {
                                        ExpressiveChip(
                                            label = stringResource(
                                                R.string.list_security_update,
                                                state.securityUpdate,
                                            ),
                                            containerColor = insetColor,
                                            contentColor = colorScheme.onSurfaceVariant,
                                        )
                                    }
                                }

                                Surface(
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(18.dp),
                                    color = insetColor,
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    ) {
                                        Icon(
                                            imageVector = Icons.Outlined.Info,
                                            contentDescription = null,
                                            tint = colorScheme.primary,
                                            modifier = Modifier.size(18.dp),
                                        )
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
                                        )
                                    }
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
        ActionBarButton.Tonal(
            text = type.title(context),
            enabled = enabled,
            onClick = { onAction(this) },
        )
    }
}

@UiModePreviews
@Composable
private fun UpdateItemIdleCollapsedPreview() {
    ZeroOneExpressiveTheme {
        UpdateItem(
            state = UpdateItemState(
                downloadId = "preview",
                buildDate = "2 Dec",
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
    ZeroOneExpressiveTheme {
        UpdateItem(
            state = UpdateItemState(
                downloadId = "preview",
                buildDate = "2 Dec",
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
