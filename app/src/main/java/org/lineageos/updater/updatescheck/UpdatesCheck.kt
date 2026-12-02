/*
 * SPDX-FileCopyrightText: The LineageOS Project
 * SPDX-FileCopyrightText: ZeroOne OS
 * SPDX-License-Identifier: Apache-2.0
 */

package org.lineageos.updater.updatescheck

import android.content.Context
import android.os.SystemClock
import android.text.format.DateFormat
import android.text.format.DateUtils
import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CloudOff
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.airbnb.lottie.compose.LottieConstants
import kotlinx.coroutines.delay
import org.lineageos.updater.R
import org.lineageos.updater.ui.Lottie
import org.zeroone.support.expressive.CookieIconBadge
import org.zeroone.support.expressive.ExpressiveChip
import org.zeroone.support.expressive.ExpressiveSectionLabel
import org.zeroone.support.expressive.ExpressiveTone
import org.zeroone.support.expressive.Haptic
import org.zeroone.support.expressive.expressiveSquish
import org.zeroone.support.expressive.rememberHaptic
import org.zeroone.support.expressive.rememberTonePair
import java.util.Date

// Keeps checking feedback smooth without holding the user needlessly long.
private const val MIN_CHECKING_DURATION_MILLIS = 1_800L

sealed interface UpdatesCheckState {
    data object Idle : UpdatesCheckState
    data object Checking : UpdatesCheckState
    data object NoInternet : UpdatesCheckState
    data object Error : UpdatesCheckState
}

data class UpdatesCheckModel(
    val state: UpdatesCheckState,
    val lastCheckedTimestamp: Long,
    val canCheckForUpdates: Boolean,
)

class UpdatesCheckUiState internal constructor(
    internal val displayedState: UpdatesCheckState,
) {
    val isStatusVisible = when (displayedState) {
        UpdatesCheckState.Idle -> false
        UpdatesCheckState.Checking,
        UpdatesCheckState.NoInternet,
        UpdatesCheckState.Error -> true
    }
}

@Composable
fun UpdatesCheck(
    model: UpdatesCheckModel,
    uiState: UpdatesCheckUiState,
    hasUpdates: Boolean,
    onCheckClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val lastCheckedText = remember(model.lastCheckedTimestamp) {
        formatLastCheckedText(context, model.lastCheckedTimestamp)
    }

    if (hasUpdates) {
        UpdatesHeaderBar(
            model = model,
            uiState = uiState,
            lastCheckedText = lastCheckedText,
            onCheckClick = onCheckClick,
            modifier = modifier,
        )
    } else {
        ZeroOneEmptyStatusCard(
            model = model,
            uiState = uiState,
            lastCheckedText = lastCheckedText,
            onCheckClick = onCheckClick,
            modifier = modifier,
        )
    }
}

@Composable
private fun UpdatesHeaderBar(
    model: UpdatesCheckModel,
    uiState: UpdatesCheckUiState,
    lastCheckedText: String,
    onCheckClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colorScheme = MaterialTheme.colorScheme
    val isDark = isSystemInDarkTheme()
    val haptic = rememberHaptic()
    val isChecking = uiState.displayedState is UpdatesCheckState.Checking
    val buttonContainer = if (isDark) colorScheme.surfaceContainerHigh else colorScheme.surfaceContainerLowest

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(end = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                ExpressiveSectionLabel(
                    text = stringResource(R.string.updater_section_updates),
                    modifier = Modifier.padding(top = 4.dp, bottom = 0.dp),
                )
                Text(
                    text = lastCheckedText,
                    style = MaterialTheme.typography.bodySmall,
                    color = colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(start = 12.dp),
                )
            }

            if (isChecking) {
                CircularProgressIndicator(
                    modifier = Modifier
                        .padding(8.dp)
                        .size(22.dp),
                    strokeWidth = 2.5.dp,
                )
            } else if (model.canCheckForUpdates) {
                FilledTonalIconButton(
                    onClick = {
                        haptic(Haptic.CLICK)
                        onCheckClick()
                    },
                    shape = CircleShape,
                    colors = IconButtonDefaults.filledTonalIconButtonColors(
                        containerColor = buttonContainer,
                        contentColor = colorScheme.onSurface,
                    ),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Refresh,
                        contentDescription = stringResource(R.string.check_for_updates),
                        modifier = Modifier.size(20.dp),
                    )
                }
            }
        }

        if (uiState.displayedState is UpdatesCheckState.NoInternet ||
            uiState.displayedState is UpdatesCheckState.Error
        ) {
            val isOffline = uiState.displayedState is UpdatesCheckState.NoInternet
            val amberTone = rememberTonePair(ExpressiveTone.AMBER)
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                color = if (isOffline) amberTone.container else colorScheme.errorContainer,
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Icon(
                        imageVector = if (isOffline) Icons.Rounded.CloudOff else Icons.Rounded.ErrorOutline,
                        contentDescription = null,
                        tint = if (isOffline) amberTone.onContainer else colorScheme.onErrorContainer,
                        modifier = Modifier.size(20.dp),
                    )
                    Text(
                        text = stringResource(
                            if (isOffline) R.string.check_your_internet_connection
                            else R.string.updates_check_failed,
                        ),
                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                        color = if (isOffline) amberTone.onContainer else colorScheme.onErrorContainer,
                    )
                }
            }
        }
    }
}

@Composable
private fun ZeroOneEmptyStatusCard(
    model: UpdatesCheckModel,
    uiState: UpdatesCheckUiState,
    lastCheckedText: String,
    onCheckClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colorScheme = MaterialTheme.colorScheme
    val isDark = isSystemInDarkTheme()
    val haptic = rememberHaptic()
    val isChecking = uiState.displayedState is UpdatesCheckState.Checking
    val cardColor = if (isDark) colorScheme.surfaceContainerHigh else colorScheme.surfaceContainerLowest
    val chipBg = if (isDark) colorScheme.surfaceContainerHighest else colorScheme.surfaceContainerLow

    val mintTone = rememberTonePair(ExpressiveTone.MINT)
    val amberTone = rememberTonePair(ExpressiveTone.AMBER)

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(28.dp),
        color = cardColor,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 22.dp, vertical = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            AnimatedContent(
                targetState = uiState.displayedState,
                label = "updater_status_content",
            ) { state ->
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    when (state) {
                        UpdatesCheckState.Checking -> {
                            val checkingText = stringResource(R.string.checking_for_updates)
                            Lottie(
                                resId = R.raw.sysupdater_progress,
                                modifier = Modifier
                                    .size(92.dp)
                                    .semantics { contentDescription = checkingText },
                                iterations = LottieConstants.IterateForever,
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(
                                text = checkingText,
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                ),
                                color = colorScheme.onSurface,
                                textAlign = TextAlign.Center,
                            )
                        }

                        UpdatesCheckState.NoInternet -> {
                            ExpressiveStatusEmblem(
                                icon = Icons.Rounded.CloudOff,
                                haloColor = amberTone.container.copy(alpha = 0.45f),
                                badgeColor = if (isDark) amberTone.badge else amberTone.container,
                                iconTint = if (isDark) amberTone.onBadge else amberTone.onContainer,
                                lobes = ExpressiveTone.AMBER.cookieLobes,
                            )
                            Spacer(modifier = Modifier.height(14.dp))
                            Text(
                                text = stringResource(R.string.updater_status_offline),
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                ),
                                color = colorScheme.onSurface,
                                textAlign = TextAlign.Center,
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = stringResource(R.string.check_your_internet_connection),
                                style = MaterialTheme.typography.bodyMedium,
                                color = colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center,
                            )
                        }

                        UpdatesCheckState.Error -> {
                            ExpressiveStatusEmblem(
                                icon = Icons.Rounded.ErrorOutline,
                                haloColor = colorScheme.errorContainer.copy(alpha = 0.45f),
                                badgeColor = colorScheme.errorContainer,
                                iconTint = colorScheme.onErrorContainer,
                                lobes = 7,
                            )
                            Spacer(modifier = Modifier.height(14.dp))
                            Text(
                                text = stringResource(R.string.updater_status_error),
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                ),
                                color = colorScheme.onSurface,
                                textAlign = TextAlign.Center,
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = stringResource(R.string.updates_check_failed),
                                style = MaterialTheme.typography.bodyMedium,
                                color = colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center,
                            )
                        }

                        UpdatesCheckState.Idle -> {
                            ExpressiveStatusEmblem(
                                icon = Icons.Rounded.Verified,
                                haloColor = mintTone.container.copy(alpha = 0.45f),
                                badgeColor = if (isDark) mintTone.badge else mintTone.container,
                                iconTint = if (isDark) mintTone.onBadge else mintTone.onContainer,
                                lobes = ExpressiveTone.MINT.cookieLobes,
                            )
                            Spacer(modifier = Modifier.height(14.dp))
                            Text(
                                text = stringResource(R.string.updates_zero_state_title),
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                ),
                                color = colorScheme.onSurface,
                                textAlign = TextAlign.Center,
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = stringResource(R.string.updates_zero_state_description),
                                style = MaterialTheme.typography.bodyMedium,
                                color = colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center,
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            ExpressiveChip(
                label = lastCheckedText,
                containerColor = chipBg,
                contentColor = colorScheme.onSurfaceVariant,
            )

            Spacer(modifier = Modifier.height(18.dp))

            val buttonEnabled = model.canCheckForUpdates && !isChecking
            Button(
                onClick = {
                    haptic(Haptic.CLICK)
                    onCheckClick()
                },
                enabled = buttonEnabled,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .expressiveSquish(enabled = buttonEnabled),
                shape = CircleShape,
                contentPadding = PaddingValues(horizontal = 20.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = colorScheme.primary,
                    contentColor = colorScheme.onPrimary,
                ),
            ) {
                if (isChecking) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(18.dp),
                        strokeWidth = 2.dp,
                        color = colorScheme.onSurfaceVariant,
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = stringResource(R.string.checking_for_updates),
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontWeight = FontWeight.Bold,
                        ),
                    )
                } else {
                    Icon(
                        imageVector = Icons.Rounded.Refresh,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = stringResource(R.string.check_for_updates),
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontWeight = FontWeight.Bold,
                        ),
                    )
                }
            }
        }
    }
}

@Composable
private fun ExpressiveStatusEmblem(
    icon: ImageVector,
    haloColor: Color,
    badgeColor: Color,
    iconTint: Color,
    lobes: Int,
) {
    Box(
        modifier = Modifier
            .size(82.dp)
            .clip(CircleShape)
            .background(haloColor),
        contentAlignment = Alignment.Center,
    ) {
        CookieIconBadge(
            icon = icon,
            containerColor = badgeColor,
            iconTint = iconTint,
            lobes = lobes,
            size = 60.dp,
            iconSize = 28.dp,
        )
    }
}

/**
 * Keeps the checking state visible long enough for the progress animation to be readable.
 */
@Composable
private fun rememberStateWithMinimumCheckingDuration(
    state: UpdatesCheckState,
): UpdatesCheckState {
    var displayedState by remember { mutableStateOf(state) }
    var checkingStartedAtMillis by remember { mutableLongStateOf(0L) }

    LaunchedEffect(state) {
        if (state == UpdatesCheckState.Checking) {
            checkingStartedAtMillis = SystemClock.elapsedRealtime()
            displayedState = state
            return@LaunchedEffect
        }

        if (displayedState == UpdatesCheckState.Checking) {
            val elapsed = SystemClock.elapsedRealtime() - checkingStartedAtMillis
            val remaining = MIN_CHECKING_DURATION_MILLIS - elapsed
            if (remaining > 0L) delay(remaining)
        }

        displayedState = state
    }

    return displayedState
}

@Composable
internal fun rememberUpdatesCheckUiState(
    state: UpdatesCheckState,
): UpdatesCheckUiState {
    val displayedState = rememberStateWithMinimumCheckingDuration(state)
    return remember(displayedState) { UpdatesCheckUiState(displayedState) }
}

/**
 * Formats the last checked time.
 *
 * Never-checked state displays a friendly string instead of 1970.
 * Today's checks show only the time. Older checks show both date and time.
 */
private fun formatLastCheckedText(
    context: Context,
    timestampMillis: Long,
): String {
    if (timestampMillis <= 0L) {
        return context.getString(R.string.updater_last_checked_never)
    }

    val time = DateFormat.getTimeFormat(context).format(Date(timestampMillis))

    if (DateUtils.isToday(timestampMillis)) {
        return context.getString(R.string.header_last_updates_check_time, time)
    }

    val date = DateUtils.formatDateTime(
        context,
        timestampMillis,
        DateUtils.FORMAT_SHOW_DATE or
                DateUtils.FORMAT_ABBREV_MONTH or
                DateUtils.FORMAT_NO_YEAR,
    )

    return context.getString(R.string.header_last_updates_check, date, time)
}
