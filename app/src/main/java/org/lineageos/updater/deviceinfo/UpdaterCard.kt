/*
 * SPDX-FileCopyrightText: The LineageOS Project
 * SPDX-FileCopyrightText: ZeroOne OS
 * SPDX-License-Identifier: Apache-2.0
 */

package org.lineageos.updater.deviceinfo

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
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
import org.lineageos.updater.R
import org.zeroone.support.expressive.ExpressiveChip
import org.zeroone.support.expressive.ExpressiveTone
import org.zeroone.support.expressive.ZeroOneExpressiveTheme
import org.zeroone.support.expressive.rememberTonePair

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
    shape: Shape = RoundedCornerShape(32.dp),
    maintainer: String? = null,
    device: String? = null,
    statusBadge: HeroStatusBadge? = null,
) {
    val isDark = isSystemInDarkTheme()
    val primaryTone = rememberTonePair(ExpressiveTone.PRIMARY)
    val tertiaryTone = rememberTonePair(ExpressiveTone.TERTIARY)

    // Harmonize ZeroOne signature cyan/violet with dynamic Monet hero container.
    val brandCyan = colorResource(R.color.zeroone_cyan)
    val brandViolet = colorResource(R.color.zeroone_violet)
    val accentStart = lerp(primaryTone.accent, brandCyan, 0.28f)
    val accentEnd = lerp(tertiaryTone.accent, brandViolet, 0.28f)

    val density = LocalDensity.current
    val markHeight = remember(density) { 30.dp }
    val markWidth = markHeight * MARK_ASPECT_RATIO

    val isOfficial = remember { DeviceInfoUtils.isOfficial }
    val buildStatusText = when {
        isOfficial -> stringResource(R.string.updater_build_official)
        !maintainer.isNullOrBlank() -> stringResource(R.string.updater_maintainer_by, maintainer)
        else -> stringResource(R.string.updater_build_unofficial)
    }
    val versionLine = if (buildVersion.isNotBlank()) {
        "${stringResource(R.string.header_build_version, buildVersion)}  ·  $buildStatusText"
    } else {
        buildStatusText
    }
    val maintainerSubline = if (isOfficial && !maintainer.isNullOrBlank()) {
        stringResource(R.string.updater_maintainer_by, maintainer)
    } else {
        null
    }

    val telemetryBg = if (isDark) {
        Color.Black.copy(alpha = 0.22f)
    } else {
        Color.White.copy(alpha = 0.56f)
    }

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = shape,
        color = primaryTone.container,
        contentColor = primaryTone.onContainer,
    ) {
        UpdaterHeaderRippleBox(
            baseColor = primaryTone.container,
            accentStart = accentStart,
            accentEnd = accentEnd,
            ringColor = primaryTone.onContainer,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 20.dp),
            ) {
                // Top utility strip: live status pill + Android release chip (zero borders)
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

                    ExpressiveChip(
                        label = stringResource(R.string.header_android_version, androidVersion),
                        containerColor = if (isDark) {
                            Color.Black.copy(alpha = 0.24f)
                        } else {
                            Color.White.copy(alpha = 0.60f)
                        },
                        contentColor = primaryTone.onContainer,
                    )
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
                        colorFilter = ColorFilter.tint(primaryTone.onContainer),
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    Text(
                        text = versionLine,
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontWeight = FontWeight.Medium,
                            letterSpacing = 0.2.sp,
                        ),
                        color = primaryTone.supporting,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )

                    if (maintainerSubline != null) {
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = maintainerSubline,
                            style = MaterialTheme.typography.labelMedium,
                            color = primaryTone.supporting.copy(alpha = 0.80f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                // Borderless tonal telemetry strip
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(22.dp),
                    color = telemetryBg,
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(IntrinsicSize.Min)
                            .padding(vertical = 13.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        TelemetryColumn(
                            label = stringResource(R.string.updater_device_label),
                            value = device.orEmpty().ifBlank { DeviceInfoUtils.device },
                            labelColor = primaryTone.supporting,
                            valueColor = primaryTone.onContainer,
                            modifier = Modifier.weight(1f),
                        )
                        VerticalDivider(
                            modifier = Modifier
                                .fillMaxHeight()
                                .padding(vertical = 4.dp),
                            thickness = 1.dp,
                            color = primaryTone.onContainer.copy(alpha = 0.14f),
                        )
                        TelemetryColumn(
                            label = stringResource(R.string.build_date),
                            value = buildDate,
                            labelColor = primaryTone.supporting,
                            valueColor = primaryTone.onContainer,
                            modifier = Modifier.weight(1f),
                        )
                        VerticalDivider(
                            modifier = Modifier
                                .fillMaxHeight()
                                .padding(vertical = 4.dp),
                            thickness = 1.dp,
                            color = primaryTone.onContainer.copy(alpha = 0.14f),
                        )
                        TelemetryColumn(
                            label = stringResource(R.string.security_update),
                            value = securityPatch,
                            labelColor = primaryTone.supporting,
                            valueColor = primaryTone.onContainer,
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
    val primaryTone = rememberTonePair(ExpressiveTone.PRIMARY)
    val mintTone = rememberTonePair(ExpressiveTone.MINT)
    val amberTone = rememberTonePair(ExpressiveTone.AMBER)

    val (dotColor, container, textColor) = when (badge.tone) {
        HeroStatusTone.OK -> Triple(mintTone.accent, mintTone.badge, mintTone.onBadge)
        HeroStatusTone.ACTIVE -> Triple(primaryTone.accent, primaryTone.badge, primaryTone.onBadge)
        HeroStatusTone.WARNING -> Triple(amberTone.accent, amberTone.badge, amberTone.onBadge)
        HeroStatusTone.ERROR -> Triple(
            colorScheme.error,
            colorScheme.errorContainer,
            colorScheme.onErrorContainer,
        )
    }

    Surface(
        shape = CircleShape,
        color = container,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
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
                style = MaterialTheme.typography.labelMedium,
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
    labelColor: Color,
    valueColor: Color,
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
                fontWeight = FontWeight.Medium,
                letterSpacing = 0.2.sp,
            ),
            color = labelColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Text(
            text = value,
            style = MaterialTheme.typography.titleSmall.copy(
                fontWeight = FontWeight.Bold,
            ),
            color = valueColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@UiModePreviews
@Composable
private fun UpdaterCardPreview() {
    ZeroOneExpressiveTheme {
        UpdaterCard(
            buildVersion = "17",
            androidVersion = "17",
            buildDate = "2 Dec",
            securityPatch = "Nov 2026",
            modifier = Modifier.padding(16.dp),
            maintainer = "fakhrads",
            device = "POCO F7",
            statusBadge = HeroStatusBadge("Up to date", HeroStatusTone.OK),
        )
    }
}
