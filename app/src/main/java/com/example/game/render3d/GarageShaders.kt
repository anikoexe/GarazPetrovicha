package com.example.game.render3d

import android.graphics.RuntimeShader
import android.os.Build
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ShaderBrush
import androidx.compose.ui.graphics.drawscope.DrawScope
import kotlin.math.sin

/**
 * Hardware-accelerated Android AGSL RuntimeShader post-processing pipeline (API 33+)
 * with smooth procedural Canvas fallbacks for API 24..32:
 * - Warm volumetric garage lamp bloom & stylized vignette
 * - Moonshine X-Ray CRT scanlines + emerald distortion waves
 * - Dynamic Power Outage flicker & Radio Static glitch interference ("помехи")!
 */
class GarageShaderEngine {

    private val postShader: Any? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        try {
            RuntimeShader(GARAGE_POST_AGSL)
        } catch (_: Throwable) {
            null
        }
    } else {
        null
    }

    fun drawPostProcessing(
        scope: DrawScope,
        timeSec: Float,
        scannerActive: Boolean,
        powerOutage: Boolean,
        radioStatic: Boolean,
        shadersEnabled: Boolean,
        ultraQuality: Boolean
    ) {
        val w = scope.size.width
        val h = scope.size.height
        if (w <= 1f || h <= 1f) return

        // 1. Hardware AGSL RuntimeShader pass on Android 13+ when enabled
        if (shadersEnabled && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && postShader is RuntimeShader) {
            postShader.setFloatUniform("uResolution", w, h)
            postShader.setFloatUniform("uTime", timeSec)
            postShader.setFloatUniform("uScanner", if (scannerActive) 1.0f else 0.0f)
            postShader.setFloatUniform("uPowerFlicker", if (powerOutage) 1.0f else 0.0f)
            postShader.setFloatUniform("uStaticNoise", if (radioStatic) 1.0f else 0.0f)
            postShader.setFloatUniform("uBloomStrength", if (ultraQuality) 1.15f else 0.85f)

            scope.drawRect(
                brush = ShaderBrush(postShader),
                size = Size(w, h)
            )
            return
        }

        // 2. Smooth procedural shader fallback (API 24..32 or Low mode)
        if (shadersEnabled) {
            // Overhead warm workshop lamp volumetric light shafts
            val lampPulse = 0.90f + 0.10f * sin(timeSec * 2.4f)
            val bloomAlpha = (if (ultraQuality) 0.18f else 0.12f) * lampPulse * (if (powerOutage) 0.25f else 1f)
            scope.drawRect(
                brush = Brush.radialGradient(
                    colors = listOf(
                        Color(0xFFFFD88A).copy(alpha = bloomAlpha),
                        Color(0xFFFFA94D).copy(alpha = bloomAlpha * 0.35f),
                        Color.Transparent
                    ),
                    center = Offset(w * 0.50f, h * 0.14f),
                    radius = w * 0.85f
                ),
                size = Size(w, h),
                blendMode = BlendMode.Screen
            )

            // Stylized comic-cinematic vignette
            scope.drawRect(
                brush = Brush.radialGradient(
                    colors = listOf(
                        Color.Transparent,
                        Color.Transparent,
                        Color(0xFF0A0D16).copy(alpha = if (powerOutage) 0.62f else 0.28f)
                    ),
                    center = Offset(w * 0.5f, h * 0.48f),
                    radius = maxOf(w, h) * 0.72f
                ),
                size = Size(w, h)
            )
        }

        // Moonshine X-Ray emerald scanlines
        if (scannerActive) {
            val step = 12f
            val shift = (timeSec * 55f) % step
            var y = shift
            while (y < h) {
                scope.drawLine(
                    color = Color(0xFF2CE8B3).copy(alpha = 0.11f),
                    start = Offset(0f, y),
                    end = Offset(w, y),
                    strokeWidth = 2f
                )
                y += step
            }
        }

        // Power outage flicker darkness pulse
        if (powerOutage) {
            val flick = ((sin(timeSec * 29f) * sin(timeSec * 13f)) + 1f) * 0.5f
            val darkAlpha = 0.24f + flick * 0.34f
            scope.drawRect(Color(0xFF050710).copy(alpha = darkAlpha), size = Size(w, h))
        }

        // Radio/Scanner static glitch interference bands ("помехи")
        if (radioStatic) {
            for (i in 0..9) {
                val bandY = ((timeSec * (160f + i * 37f) + i * 91f) % h)
                val bandH = 6f + (i % 4) * 5f
                val col = if (i % 2 == 0) Color(0xFFA66BFF) else Color(0xFF2CE8B3)
                scope.drawRect(
                    color = col.copy(alpha = 0.18f),
                    topLeft = Offset(0f, bandY),
                    size = Size(w, bandH)
                )
            }
        }
    }

    companion object {
        // Real AGSL Fragment Shader: volumetric lamp bloom, comic vignette, emerald X-Ray scanlines,
        // electrical power-flicker darkness, and chromatic horizontal glitch static ("помехи")!
        private const val GARAGE_POST_AGSL = """
            uniform float2 uResolution;
            uniform float uTime;
            uniform float uScanner;
            uniform float uPowerFlicker;
            uniform float uStaticNoise;
            uniform float uBloomStrength;

            float hash(float2 p) {
                return fract(sin(dot(p, float2(127.1, 311.7))) * 43758.5453);
            }

            half4 main(float2 fragCoord) {
                float2 uv = fragCoord / max(uResolution, float2(1.0, 1.0));
                float3 col = float3(0.0);
                float alpha = 0.0;

                // 1. Warm volumetric overhead workshop lamp bloom + subtle light cone
                float2 lampPos = float2(0.50, 0.12);
                float lampDist = length((uv - lampPos) * float2(1.0, 1.45));
                float lampCone = exp(-lampDist * 3.1) * 0.18 * uBloomStrength;
                float sunShaft = smoothstep(0.55, 0.0, abs(uv.x - 0.50 - (uv.y - 0.1) * 0.15)) * (1.0 - uv.y) * 0.07 * uBloomStrength;
                float lightScale = mix(1.0, 0.18, uPowerFlicker);
                col += float3(1.0, 0.84, 0.54) * (lampCone + sunShaft) * lightScale;
                alpha += (lampCone + sunShaft) * 0.9 * lightScale;

                // 2. Stylized cinematic vignette (deepens on power outage)
                float vigDist = length((uv - float2(0.5, 0.48)) * float2(1.1, 1.0));
                float vig = smoothstep(0.36, 0.92, vigDist);
                float vigAlpha = vig * mix(0.26, 0.70, uPowerFlicker);
                col = mix(col, float3(0.03, 0.04, 0.08), vigAlpha);
                alpha = max(alpha, vigAlpha);

                // 3. Moonshine X-Ray emerald scanlines & pulsing radar ring
                if (uScanner > 0.5) {
                    float scanline = 0.5 + 0.5 * sin(fragCoord.y * 0.85 - uTime * 9.0);
                    float radar = exp(-abs(length(uv - float2(0.5, 0.5)) - fract(uTime * 0.45)) * 28.0);
                    float3 mint = float3(0.17, 0.91, 0.70);
                    col += mint * (scanline * 0.10 + radar * 0.28);
                    alpha = max(alpha, scanline * 0.11 + radar * 0.26);
                }

                // 4. Power outage electrical flicker interference
                if (uPowerFlicker > 0.5) {
                    float flick = step(0.35, sin(uTime * 27.0) * sin(uTime * 11.3));
                    float dim = mix(0.48, 0.18, flick);
                    col = mix(col, float3(0.02, 0.03, 0.07), dim);
                    alpha = max(alpha, dim);
                }

                // 5. Radio / Electrical static glitch bars ("помехи")
                if (uStaticNoise > 0.5) {
                    float rowId = floor(uv.y * 42.0 + uTime * 14.0);
                    float n = hash(float2(rowId, floor(uTime * 18.0)));
                    float glitchBand = step(0.84, n);
                    float grain = hash(uv * 180.0 + uTime * 11.0);
                    float3 glitchCol = mix(float3(0.65, 0.42, 1.0), float3(0.17, 0.91, 0.70), step(0.5, grain));
                    col += glitchCol * (glitchBand * 0.30 + grain * 0.08);
                    alpha = max(alpha, glitchBand * 0.28 + 0.06);
                }

                return half4(half3(clamp(col, 0.0, 1.0)), half(clamp(alpha, 0.0, 0.82)));
            }
        """
    }
}
