/*
 * SPDX-FileCopyrightText: ZeroOne OS
 * SPDX-License-Identifier: Apache-2.0
 */

package org.lineageos.updater

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BugReport
import androidx.compose.material.icons.rounded.CloudDownload
import androidx.compose.material.icons.rounded.History
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.android.settingslib.spa.debug.UiModePreviews
import com.android.settingslib.spa.framework.theme.SettingsTheme
import org.lineageos.updater.data.DeviceMetadata
import org.lineageos.updater.deviceinfo.DeviceInfoUtils
import org.lineageos.updater.deviceinfo.actions.openChangelog
import org.lineageos.updater.deviceinfo.actions.openExternalUrl

private sealed interface ResourceIcon {
    data class Vector(val imageVector: ImageVector) : ResourceIcon
    data class Drawable(@param:DrawableRes val resId: Int) : ResourceIcon
}

private data class ResourceTileItem(
    val icon: ResourceIcon,
    @param:StringRes val titleRes: Int,
    @param:StringRes val subtitleRes: Int,
    val badgeColor: Color,
    val iconTint: Color,
    val onClick: () -> Unit,
)

@Composable
fun DeviceLinksRow(
    metadata: DeviceMetadata,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val colorScheme = MaterialTheme.colorScheme
    val downloadsUrl = stringResource(R.string.menu_downloads_url, DeviceInfoUtils.device)
    val reportIssueUrl = stringResource(R.string.report_issue_url)
    val telegramUrl = metadata.telegram?.takeIf(String::isNotBlank) ?: DeviceMetadata.DEFAULT_TELEGRAM

    val tiles = listOf(
        ResourceTileItem(
            icon = ResourceIcon.Vector(Icons.Rounded.History),
            titleRes = R.string.show_changelog,
            subtitleRes = R.string.updater_link_changelog_sub,
            badgeColor = colorScheme.primaryContainer,
            iconTint = colorScheme.onPrimaryContainer,
            onClick = { openChangelog(context) },
        ),
        ResourceTileItem(
            icon = ResourceIcon.Vector(Icons.Rounded.CloudDownload),
            titleRes = R.string.updater_link_downloads,
            subtitleRes = R.string.updater_link_downloads_sub,
            badgeColor = colorScheme.secondaryContainer,
            iconTint = colorScheme.onSecondaryContainer,
            onClick = { openExternalUrl(context, downloadsUrl) },
        ),
        ResourceTileItem(
            icon = ResourceIcon.Drawable(R.drawable.ic_telegram),
            titleRes = R.string.updater_link_telegram,
            subtitleRes = R.string.updater_link_telegram_sub,
            badgeColor = colorScheme.tertiaryContainer,
            iconTint = colorScheme.onTertiaryContainer,
            onClick = { openExternalUrl(context, telegramUrl) },
        ),
        ResourceTileItem(
            icon = ResourceIcon.Vector(Icons.Rounded.BugReport),
            titleRes = R.string.report_issues,
            subtitleRes = R.string.updater_link_issues_sub,
            badgeColor = colorScheme.surfaceContainerHighest,
            iconTint = colorScheme.onSurfaceVariant,
            onClick = { openExternalUrl(context, reportIssueUrl) },
        ),
    )

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Text(
            text = stringResource(R.string.updater_section_resources),
            style = MaterialTheme.typography.titleSmall.copy(
                fontWeight = FontWeight.SemiBold,
            ),
            color = colorScheme.primary,
            modifier = Modifier.padding(start = 4.dp, bottom = 2.dp),
        )

        tiles.chunked(2).forEach { pair ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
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

@Composable
private fun ResourceBentoTile(
    item: ResourceTileItem,
    modifier: Modifier = Modifier,
) {
    val colorScheme = MaterialTheme.colorScheme
    Surface(
        onClick = item.onClick,
        modifier = modifier,
        shape = RoundedCornerShape(22.dp),
        color = colorScheme.surfaceContainerLow,
        border = BorderStroke(1.dp, colorScheme.outlineVariant.copy(alpha = 0.36f)),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(13.dp))
                    .background(item.badgeColor),
                contentAlignment = Alignment.Center,
            ) {
                when (val icon = item.icon) {
                    is ResourceIcon.Vector -> Icon(
                        imageVector = icon.imageVector,
                        contentDescription = null,
                        tint = item.iconTint,
                        modifier = Modifier.size(20.dp),
                    )

                    is ResourceIcon.Drawable -> Icon(
                        painter = painterResource(icon.resId),
                        contentDescription = null,
                        tint = item.iconTint,
                        modifier = Modifier.size(20.dp),
                    )
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = stringResource(item.titleRes),
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontWeight = FontWeight.SemiBold,
                    ),
                    color = colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = stringResource(item.subtitleRes),
                    style = MaterialTheme.typography.bodySmall,
                    color = colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@UiModePreviews
@Composable
private fun DeviceLinksRowPreview() {
    SettingsTheme {
        DeviceLinksRow(
            metadata = DeviceMetadata(
                maintainer = "fakhrads",
                telegram = DeviceMetadata.DEFAULT_TELEGRAM,
            ),
            modifier = Modifier.padding(16.dp),
        )
    }
}
