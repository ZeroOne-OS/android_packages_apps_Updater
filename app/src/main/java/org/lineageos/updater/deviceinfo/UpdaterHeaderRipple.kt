/*
 * SPDX-FileCopyrightText: ZeroOne OS
 * SPDX-License-Identifier: Apache-2.0
 */

package org.lineageos.updater.deviceinfo

import android.graphics.RuntimeShader
import android.provider.Settings
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ShaderBrush
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.isActive
import kotlin.math.max

private const val HERO_SHADER_SRC = """
    uniform float2 iResolution;
    uniform float iTime;
    uniform float2 iTouch;
    uniform float iTouchStrength;
    uniform half3 iBaseColor;
    layout(color) uniform half4 iAccentStart;
    layout(color) uniform half4 iAccentEnd;

    float softGlow(float2 uv, float2 center, float radius) {
        float d = length(uv - center);
        return smoothstep(radius, radius * 0.12, d);
    }

    float2 rippleOffset(float2 coord, float2 origin, float strength, float time) {
        float2 delta = coord - origin;
        float dist = length(delta);
        if (dist < 0.001) {
            return float2(0.0);
        }
        float2 dir = delta / dist;
        float wave = strength * sin(dist * 0.04 - time * 4.2) * exp(-dist * 0.0085);
        return dir * wave * 12.0;
    }

    half4 main(float2 fragCoord) {
        float2 coord = fragCoord;
        if (iTouchStrength > 0.001) {
            coord += rippleOffset(fragCoord, iTouch, iTouchStrength, iTime);
        }

        float2 uv = coord / max(iResolution, float2(1.0));
        half3 color = iBaseColor;

        // Subtle asymmetric ZeroOne aurora glow: cyan-tinted upper-left, violet-tinted lower-right
        float glowTopLeft = softGlow(uv, float2(0.14, 0.16), 0.72);
        float glowBottomRight = softGlow(uv, float2(0.88, 0.84), 0.74);
        float glowCenter = softGlow(uv, float2(0.54, 0.42), 0.56);

        color = mix(color, iAccentStart.rgb, half(glowTopLeft * 0.18));
        color = mix(color, iAccentEnd.rgb, half(glowBottomRight * 0.20));
        color = mix(
            color,
            (iAccentStart.rgb * 0.5 + iAccentEnd.rgb * 0.5),
            half(glowCenter * 0.06)
        );

        if (iTouchStrength > 0.001) {
            float2 touchUv = iTouch / max(iResolution, float2(1.0));
            float pulse = softGlow(uv, touchUv, 0.34) * iTouchStrength;
            color = mix(color, iAccentStart.rgb, half(pulse * 0.18));
        }

        return half4(color, 1.0);
    }
"""

private fun RuntimeShader.setBaseColorUniform(color: Color) {
    setFloatUniform("iBaseColor", color.red, color.green, color.blue)
}

/**
 * Ambient ZeroOne hero background with geometric orbital rings and on-demand touch ripple.
 * Unlike a permanent render loop, the frame clock only runs while a touch ripple is decaying,
 * keeping idle GPU/battery cost at zero on 120 Hz displays.
 */
@Composable
fun UpdaterHeaderRippleBox(
    baseColor: Color,
    accentStart: Color,
    accentEnd: Color,
    ringColor: Color = Color.White,
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit,
) {
    val view = LocalView.current
    val shader = remember { RuntimeShader(HERO_SHADER_SRC) }
    var elapsedSeconds by remember { mutableFloatStateOf(0f) }
    var touchPoint by remember { mutableStateOf(Offset.Zero) }
    var touchStrength by remember { mutableFloatStateOf(0f) }
    var touchNonce by remember { mutableIntStateOf(0) }

    val animationsEnabled = remember(view) {
        Settings.Global.getFloat(
            view.context.contentResolver,
            Settings.Global.ANIMATOR_DURATION_SCALE,
            1f,
        ) > 0f
    }

    LaunchedEffect(animationsEnabled, touchNonce) {
        if (!animationsEnabled || touchNonce == 0) return@LaunchedEffect

        var lastFrameTimeNanos = withFrameNanos { it }
        while (isActive && touchStrength > 0f) {
            withFrameNanos { frameTimeNanos ->
                val deltaSeconds = (frameTimeNanos - lastFrameTimeNanos) / 1_000_000_000f
                lastFrameTimeNanos = frameTimeNanos
                elapsedSeconds += deltaSeconds
                touchStrength = max(0f, touchStrength - deltaSeconds * 1.9f)
            }
        }
    }

    Box(
        modifier = modifier
            .pointerInput(animationsEnabled) {
                if (!animationsEnabled) return@pointerInput
                awaitPointerEventScope {
                    while (true) {
                        val event = awaitPointerEvent()
                        val change = event.changes.firstOrNull { it.pressed } ?: continue
                        touchPoint = change.position
                        touchStrength = 1f
                        touchNonce++
                    }
                }
            }
            .drawBehind {
                shader.setFloatUniform("iResolution", size.width, size.height)
                shader.setFloatUniform("iTime", elapsedSeconds)
                shader.setFloatUniform("iTouch", touchPoint.x, touchPoint.y)
                shader.setFloatUniform("iTouchStrength", touchStrength)
                shader.setBaseColorUniform(baseColor)
                shader.setColorUniform("iAccentStart", accentStart.toArgb())
                shader.setColorUniform("iAccentEnd", accentEnd.toArgb())
                drawRect(ShaderBrush(shader))

                // Delicate ZeroOne orbital precision arcs in top-right corner
                val arcCenter = Offset(size.width * 0.94f, size.height * 0.08f)
                val strokeWidth = 1.dp.toPx()
                drawCircle(
                    color = ringColor.copy(alpha = 0.07f),
                    radius = size.minDimension * 0.42f,
                    center = arcCenter,
                    style = Stroke(width = strokeWidth),
                )
                drawCircle(
                    color = ringColor.copy(alpha = 0.045f),
                    radius = size.minDimension * 0.66f,
                    center = arcCenter,
                    style = Stroke(width = strokeWidth),
                )
            },
        content = content,
    )
}
