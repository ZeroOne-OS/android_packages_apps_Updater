/*
 * SPDX-FileCopyrightText: ZeroOne OS
 * SPDX-License-Identifier: Apache-2.0
 */

package org.lineageos.updater

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BugReport
import androidx.compose.material.icons.rounded.CloudDownload
import androidx.compose.material.icons.rounded.History
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.android.settingslib.spa.debug.UiModePreviews
import org.lineageos.updater.data.DeviceMetadata
import org.lineageos.updater.deviceinfo.DeviceInfoUtils
import org.lineageos.updater.deviceinfo.actions.openChangelog
import org.lineageos.updater.deviceinfo.actions.openExternalUrl
import org.zeroone.support.expressive.CookieIconBadge
import org.zeroone.support.expressive.ExpressiveChip
import org.zeroone.support.expressive.ExpressiveSectionLabel
import org.zeroone.support.expressive.ExpressiveTone
import org.zeroone.support.expressive.Haptic
import org.zeroone.support.expressive.ZeroOneExpressiveTheme
import org.zeroone.support.expressive.rememberExpressiveCardShape
import org.zeroone.support.expressive.rememberHaptic
import org.zeroone.support.expressive.rememberTonePair

private sealed interface ResourceIcon {
    data class Vector(val imageVector: ImageVector) : ResourceIcon
    data class Drawable(@param:DrawableRes val resId: Int) : ResourceIcon
}

private data class ResourceTileItem(
    val icon: ResourceIcon,
    @param:StringRes val titleRes: Int,
    @param:StringRes val subtitleRes: Int,
    val tone: ExpressiveTone,
    val onClick: () -> Unit,
)

@Composable
fun DeviceLinksRow(
    metadata: DeviceMetadata,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val downloadsUrl = stringResource(R.string.menu_downloads_url, DeviceInfoUtils.device)
    val reportIssueUrl = stringResource(R.string.report_issue_url)
    val telegramUrl = metadata.telegram?.takeIf(String::isNotBlank) ?: DeviceMetadata.DEFAULT_TELEGRAM

    val tiles = listOf(
        ResourceTileItem(
            icon = ResourceIcon.Vector(Icons.Rounded.History),
            titleRes = R.string.show_changelog,
            subtitleRes = R.string.updater_link_changelog_sub,
            tone = ExpressiveTone.PRIMARY,
            onClick = { openChangelog(context) },
        ),
        ResourceTileItem(
            icon = ResourceIcon.Vector(Icons.Rounded.CloudDownload),
            titleRes = R.string.updater_link_downloads,
            subtitleRes = R.string.updater_link_downloads_sub,
            tone = ExpressiveTone.TEAL,
            onClick = { openExternalUrl(context, downloadsUrl) },
        ),
        ResourceTileItem(
            icon = ResourceIcon.Drawable(R.drawable.ic_telegram),
            titleRes = R.string.updater_link_telegram,
            subtitleRes = R.string.updater_link_telegram_sub,
            tone = ExpressiveTone.TERTIARY,
            onClick = { openExternalUrl(context, telegramUrl) },
        ),
        ResourceTileItem(
            icon = ResourceIcon.Vector(Icons.Rounded.BugReport),
            titleRes = R.string.report_issues,
            subtitleRes = R.string.updater_link_issues_sub,
            tone = ExpressiveTone.CORAL,
            onClick = { openExternalUrl(context, reportIssueUrl) },
        ),
    )

    Column(modifier = modifier.fillMaxWidth()) {
        ExpressiveSectionLabel(text = stringResource(R.string.updater_section_resources))

        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            tiles.chunked(2).forEach { pair ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    pair.forEach { item ->
                        ResourceBentoTile(
                            item = item,
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ResourceBentoTile(
    item: ResourceTileItem,
    modifier: Modifier = Modifier,
) {
    val haptic = rememberHaptic()
    val tone = rememberTonePair(item.tone)
    val interactionSource = remember { MutableInteractionSource() }
    val (shape, scale) = rememberExpressiveCardShape(
        interactionSource = interactionSource,
        baseRadius = 28.dp,
        pressedRadius = 16.dp,
    )
    val title = stringResource(item.titleRes)
    val subtitle = stringResource(item.subtitleRes)

    Surface(
        onClick = {
            haptic(Haptic.CLICK)
            item.onClick()
        },
        interactionSource = interactionSource,
        shape = shape,
        color = tone.container,
        modifier = modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .semantics {
                contentDescription = "$title, $subtitle"
            },
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .defaultMinSize(minHeight = 148.dp)
                .padding(horizontal = 16.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            when (val icon = item.icon) {
                is ResourceIcon.Vector -> CookieIconBadge(
                    icon = icon.imageVector,
                    containerColor = tone.badge,
                    iconTint = tone.onBadge,
                    lobes = item.tone.cookieLobes,
                    size = 44.dp,
                    iconSize = 21.dp,
                )

                is ResourceIcon.Drawable -> CookieIconBadge(
                    painter = painterResource(icon.resId),
                    containerColor = tone.badge,
                    iconTint = tone.onBadge,
                    lobes = item.tone.cookieLobes,
                    size = 44.dp,
                    iconSize = 21.dp,
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold,
                    ),
                    color = tone.onContainer,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                ExpressiveChip(
                    label = subtitle,
                    containerColor = tone.badge,
                    contentColor = tone.onBadge,
                )
            }
        }
    }
}

@UiModePreviews
@Composable
private fun DeviceLinksRowPreview() {
    ZeroOneExpressiveTheme {
        DeviceLinksRow(
            metadata = DeviceMetadata(
                maintainer = "fakhrads",
                telegram = DeviceMetadata.DEFAULT_TELEGRAM,
            ),
            modifier = Modifier.padding(16.dp),
        )
    }
}
