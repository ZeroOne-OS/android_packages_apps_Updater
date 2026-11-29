/*
 * SPDX-FileCopyrightText: The LineageOS Project
 * SPDX-FileCopyrightText: ZeroOne OS
 * SPDX-License-Identifier: Apache-2.0
 */

package org.lineageos.updater.deviceinfo

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.android.settingslib.spa.debug.UiModePreviews
import com.android.settingslib.spa.framework.theme.SettingsTheme
import org.lineageos.updater.R

private const val MARK_ASPECT_RATIO = 440f / 82f

enum class HeroStatusTone {
    OK,
    ACTIVE,
    WARNING,
    ERROR,
}

data class HeroStatusBadge(
    val label: String,
    val tone: HeroStatusTone = HeroStatusTone.OK,
)

@Composable
fun UpdaterCard(
    buildVersion: String,
    androidVersion: String,
    buildDate: String,
    securityPatch: String,
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(28.dp),
    maintainer: String? = null,
    device: String? = null,
    statusBadge: HeroStatusBadge? = null,
) {
    val colorScheme = MaterialTheme.colorScheme
    val containerColor = colorScheme.surfaceContainerHigh
    val contentColor = colorScheme.onSurface

    // Blend ZeroOne signature cyan/violet with dynamic Monet accents so it fits any wallpaper.
    val brandCyan = colorResource(R.color.zeroone_cyan)
    val brandViolet = colorResource(R.color.zeroone_violet)
    val accentStart = lerp(colorScheme.primary, brandCyan, 0.35f)
    val accentEnd = lerp(colorScheme.tertiary, brandViolet, 0.35f)

    val density = LocalDensity.current
    val markHeight = remember(density) { 30.dp }
    val markWidth = markHeight * MARK_ASPECT_RATIO

    val bylineText = if (!maintainer.isNullOrBlank()) {
        stringResource(R.string.updater_maintainer_by, maintainer)
    } else {
        stringResource(R.string.updater_build_unofficial)
    }
    val versionLine = if (buildVersion.isNotBlank()) {
        "${stringResource(R.string.header_build_version, buildVersion)}  ·  $bylineText"
    } else {
        bylineText
    }

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = shape,
        border = BorderStroke(1.dp, colorScheme.outlineVariant.copy(alpha = 0.42f)),
        colors = CardDefaults.cardColors(
            containerColor = Color.Transparent,
            contentColor = contentColor,
        ),
    ) {
        UpdaterHeaderRippleBox(
            baseColor = containerColor,
            accentStart = accentStart,
            accentEnd = accentEnd,
            ringColor = contentColor,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 20.dp),
            ) {
                // Top utility strip: live status pill + Android release chip
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    if (statusBadge != null) {
                        StatusChip(badge = statusBadge)
                    } else {
                        Spacer(modifier = Modifier.width(1.dp))
                    }

                    Surface(
                        shape = RoundedCornerShape(50),
                        color = colorScheme.surface.copy(alpha = 0.42f),
                        border = BorderStroke(
                            1.dp,
                            colorScheme.outlineVariant.copy(alpha = 0.35f),
                        ),
                    ) {
                        Text(
                            text = stringResource(R.string.header_android_version, androidVersion),
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontWeight = FontWeight.Medium,
                            ),
                            color = colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            modifier = Modifier.padding(horizontal = 11.dp, vertical = 5.dp),
                        )
                    }
                }

                Spacer(modifier = Modifier.height(26.dp))

                // Center ZeroOne geometric brand showcase
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .semantics(mergeDescendants = true) {},
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Image(
                        painter = painterResource(R.drawable.zeroone_mark),
                        contentDescription = stringResource(R.string.brand_name),
                        modifier = Modifier.width(markWidth),
                        contentScale = ContentScale.FillWidth,
                        colorFilter = ColorFilter.tint(contentColor),
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    Text(
                        text = versionLine,
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontWeight = FontWeight.Medium,
                            letterSpacing = 0.2.sp,
                        ),
                        color = colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }

                Spacer(modifier = Modifier.height(24.dp))

                // Unified frosted telemetry strip with hairline dividers
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    color = colorScheme.surface.copy(alpha = 0.44f),
                    border = BorderStroke(
                        1.dp,
                        colorScheme.outlineVariant.copy(alpha = 0.34f),
                    ),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(IntrinsicSize.Min)
                            .padding(vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        TelemetryColumn(
                            label = stringResource(R.string.updater_device_label),
                            value = device.orEmpty().ifBlank { DeviceInfoUtils.device },
                            modifier = Modifier.weight(1f),
                        )
                        VerticalDivider(
                            modifier = Modifier
                                .fillMaxHeight()
                                .padding(vertical = 4.dp),
                            thickness = 1.dp,
                            color = colorScheme.outlineVariant.copy(alpha = 0.40f),
                        )
                        TelemetryColumn(
                            label = stringResource(R.string.build_date),
                            value = buildDate,
                            modifier = Modifier.weight(1f),
                        )
                        VerticalDivider(
                            modifier = Modifier
                                .fillMaxHeight()
                                .padding(vertical = 4.dp),
                            thickness = 1.dp,
                            color = colorScheme.outlineVariant.copy(alpha = 0.40f),
                        )
                        TelemetryColumn(
                            label = stringResource(R.string.security_update),
                            value = securityPatch,
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun StatusChip(badge: HeroStatusBadge) {
    val colorScheme = MaterialTheme.colorScheme
    val dotColor = when (badge.tone) {
        HeroStatusTone.OK -> colorResource(R.color.zeroone_cyan)
        HeroStatusTone.ACTIVE -> colorScheme.primary
        HeroStatusTone.WARNING -> colorScheme.tertiary
        HeroStatusTone.ERROR -> colorScheme.error
    }
    val container = when (badge.tone) {
        HeroStatusTone.OK -> colorScheme.surface.copy(alpha = 0.46f)
        HeroStatusTone.ACTIVE -> colorScheme.primaryContainer.copy(alpha = 0.80f)
        HeroStatusTone.WARNING -> colorScheme.tertiaryContainer.copy(alpha = 0.78f)
        HeroStatusTone.ERROR -> colorScheme.errorContainer.copy(alpha = 0.78f)
    }
    val textColor = when (badge.tone) {
        HeroStatusTone.OK -> colorScheme.onSurface
        HeroStatusTone.ACTIVE -> colorScheme.onPrimaryContainer
        HeroStatusTone.WARNING -> colorScheme.onTertiaryContainer
        HeroStatusTone.ERROR -> colorScheme.onErrorContainer
    }

    Surface(
        shape = RoundedCornerShape(50),
        color = container,
        border = BorderStroke(1.dp, dotColor.copy(alpha = 0.35f)),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 11.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(7.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(7.dp)
                    .clip(CircleShape)
                    .background(dotColor),
            )
            Text(
                text = badge.label,
                style = MaterialTheme.typography.labelMedium.copy(
                    fontWeight = FontWeight.SemiBold,
                ),
                color = textColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun TelemetryColumn(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.padding(horizontal = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(3.dp),
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(
                letterSpacing = 0.3.sp,
            ),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Text(
            text = value,
            style = MaterialTheme.typography.titleSmall.copy(
                fontWeight = FontWeight.SemiBold,
            ),
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@UiModePreviews
@Composable
private fun UpdaterCardPreview() {
    SettingsTheme {
        UpdaterCard(
            buildVersion = "17",
            androidVersion = "17",
            buildDate = "29 Nov",
            securityPatch = "Nov 2026",
            modifier = Modifier.padding(16.dp),
            maintainer = "fakhrads",
            device = "POCO F7",
            statusBadge = HeroStatusBadge("Up to date", HeroStatusTone.OK),
        )
    }
}
