/*
 * SPDX-FileCopyrightText: The LineageOS Project
 * SPDX-FileCopyrightText: ZeroOne OS
 * SPDX-License-Identifier: Apache-2.0
 */

package org.lineageos.updater.deviceinfo

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import com.android.settingslib.spa.debug.UiModePreviews
import com.android.settingslib.spa.framework.theme.SettingsDimension
import com.android.settingslib.spa.framework.theme.SettingsShape.CornerExtraLarge1
import com.android.settingslib.spa.framework.theme.SettingsSpace
import com.android.settingslib.spa.framework.theme.SettingsTheme
import org.lineageos.updater.R

private const val MARK_X_HEIGHT_RATIO = 0.56f
private const val MARK_WIDTH_MULTIPLIER = 440f / 82f
private const val MARK_SIZE_MULTIPLIER = 1.10f

@Composable
fun UpdaterCard(
    buildVersion: String,
    androidVersion: String,
    buildDate: String,
    securityPatch: String,
    modifier: Modifier = Modifier,
    shape: Shape = CornerExtraLarge1,
    maintainer: String? = null,
    device: String? = null,
) {
    val containerColor = MaterialTheme.colorScheme.surfaceContainerHighest
    val contentColor = MaterialTheme.colorScheme.onSurface
    val accentStart = colorResource(R.color.brand_accent_gradient_start)
    val accentEnd = colorResource(R.color.brand_accent_gradient_end)

    val density = LocalDensity.current
    val displayLarge = MaterialTheme.typography.displayLarge

    val versionStyle = remember(displayLarge) {
        displayLarge.copy(
            fontFamily = FontFamily.SansSerif,
            fontWeight = FontWeight.Light,
            letterSpacing = (-0.08).em,
            lineHeight = displayLarge.fontSize,
        )
    }

    val markHeight = remember(versionStyle, density) {
        with(density) { (versionStyle.fontSize.toPx() * MARK_X_HEIGHT_RATIO).toDp() }
    }
    val markWidth = markHeight * MARK_WIDTH_MULTIPLIER * MARK_SIZE_MULTIPLIER
    val bylineText = if (!maintainer.isNullOrBlank()) {
        stringResource(R.string.updater_maintainer_by, maintainer)
    } else {
        stringResource(R.string.updater_build_unofficial)
    }
    val versionBadge = if (buildVersion.isNotBlank()) {
        "${stringResource(R.string.header_build_version, buildVersion)}  •  $bylineText"
    } else {
        bylineText
    }

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = shape,
        colors = CardDefaults.cardColors(
            containerColor = Color.Transparent,
            contentColor = contentColor,
        ),
    ) {
        UpdaterHeaderRippleBox(
            baseColor = containerColor,
            accentStart = accentStart,
            accentEnd = accentEnd,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 24.dp),
            ) {
                // ZeroOne Hero Brand Mark + Frosted Status Pill
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp)
                        .semantics(mergeDescendants = true) {},
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Image(
                        painter = painterResource(R.drawable.derpfest_mark_tight),
                        contentDescription = stringResource(R.string.brand_name),
                        modifier = Modifier.width(markWidth),
                        contentScale = ContentScale.FillWidth,
                        colorFilter = ColorFilter.tint(contentColor),
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    Surface(
                        shape = RoundedCornerShape(50),
                        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.34f),
                        border = BorderStroke(
                            1.dp,
                            MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f),
                        ),
                    ) {
                        Text(
                            text = versionBadge,
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontWeight = FontWeight.Medium,
                            ),
                            color = contentColor,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                        )
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                // 3-Column ZeroOne Bento Glass Telemetry Strip
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    BentoTelemetryTile(
                        label = stringResource(R.string.header_android_version, androidVersion),
                        value = device.orEmpty().ifBlank { "Android $androidVersion" },
                        modifier = Modifier.weight(1f),
                    )
                    BentoTelemetryTile(
                        label = stringResource(R.string.build_date),
                        value = buildDate,
                        modifier = Modifier.weight(1f),
                    )
                    BentoTelemetryTile(
                        label = stringResource(R.string.security_update),
                        value = securityPatch,
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }
    }
}

@Composable
private fun BentoTelemetryTile(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.36f),
        border = BorderStroke(
            1.dp,
            MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f),
        ),
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(SettingsSpace.extraSmall2),
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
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
}

@UiModePreviews
@Composable
private fun UpdaterCardPreview() {
    SettingsTheme {
        UpdaterCard(
            buildVersion = "17",
            androidVersion = "17",
            buildDate = "Nov 29",
            securityPatch = "Nov 2026",
            modifier = Modifier.padding(SettingsDimension.itemPadding),
            maintainer = "fakhrads",
            device = "POCO F7",
        )
    }
}
