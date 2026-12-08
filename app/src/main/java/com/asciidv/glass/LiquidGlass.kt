@file:OptIn(androidx.compose.ui.graphics.ExperimentalGraphicsApi::class)

package com.asciidv.glass

import android.graphics.RenderEffect
import android.graphics.RuntimeShader
import android.graphics.Shader
import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/** How much of the effect the current device can actually render. */
enum class GlassQuality {
    /** Full material: blur, refraction, dispersion, rim light. Android 13+. */
    SHADER,

    /** Frosted blur without refraction. Android 12+. */
    BLUR,

    /** Flat translucent material. Everything older. */
    FLAT,
}

/** The quality tier of the current device. */
val currentGlassQuality: GlassQuality
    get() = when {
        Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU -> GlassQuality.SHADER
        Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> GlassQuality.BLUR
        else -> GlassQuality.FLAT
    }

/**
 * Tunables of the glass material.
 *
 * Lengths are density independent, so they behave like every other size in
 * Compose. The values are converted to pixels right before they reach the
 * shader.
 */
@Immutable
data class GlassParams(
    /** Radius of the Gaussian blur applied to the backdrop. */
    val blurRadius: Dp = 14.dp,
    /** Width of the lens bevel. Wider means a softer, deeper lens. */
    val bevelWidth: Dp = 26.dp,
    /** How far the background is displaced at the rim. */
    val refraction: Dp = 24.dp,
    /** Spread of the refractive index between the colour channels. */
    val dispersion: Float = 0.035f,
    /** Ratio of refractive indices. 1 / 1.5 is ordinary glass. */
    val eta: Float = 1f / 1.5f,
    /** Colour of the glass. */
    val tint: Color = Color.White,
    /** How strongly the tint is applied, 0..1. */
    val tintAmount: Float = 0.30f,
    /** Optical thickness of the slab, drives the Beer-Lambert absorption. */
    val thickness: Float = 0.35f,
    /** Intensity of the rim light. */
    val rim: Float = 0.85f,
    /** Colour of the rim light. */
    val rimColor: Color = Color.White,
    /** Direction of the key light, in screen space. */
    val lightDirection: Offset = Offset(-0.4f, -0.6f),
    /** Saturation boost applied to the refracted backdrop. */
    val saturation: Float = 1.25f,
    /** Film grain amplitude. */
    val grain: Float = 0.006f,
)

@RequiresApi(Build.VERSION_CODES.S)
private fun createBlurEffect(radius: Float): RenderEffect =
    RenderEffect.createBlurEffect(radius, radius, Shader.TileMode.CLAMP)

@RequiresApi(Build.VERSION_CODES.TIRAMISU)
private fun createLensEffect(shader: RuntimeShader): RenderEffect? = try {
    RenderEffect.createRuntimeShaderEffect(shader, "content")
} catch (e: Throwable) {
    // A shader that the driver refuses to compile must not take the app down.
    null
}

/**
 * Builds a [Modifier] that turns the content behind it into a glass surface.
 *
 * The modifier draws the recorded backdrop of the enclosing [GlassScene] into
 * its own layer, and that layer is then filtered by a blur plus the AGSL lens
 * shader. Children are never distorted, so draw the glass content on top with
 * [GlassSurface].
 */
@Composable
fun Modifier.liquidGlass(
    cornerRadius: Dp = 28.dp,
    params: GlassParams = GlassParams(),
    pressed: Boolean = false,
): Modifier {
    val scene = LocalGlassScene.current ?: return this
    val density = LocalDensity.current

    // One shader instance per surface: uniforms live on the shader, so two
    // surfaces sharing one would fight over the values.
    val shader = remember {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            try {
                RuntimeShader(GLASS_SHADER_SOURCE)
            } catch (e: Throwable) {
                // No AGSL support on this driver: fall back to the blur tier.
                null
            }
        } else {
            null
        }
    }

    val blurPx = with(density) { params.blurRadius.toPx() }
    val effect = remember(blurPx, shader) {
        when {
            shader != null -> {
                @Suppress("NewApi")
                val blur = createBlurEffect(blurPx)
                @Suppress("NewApi")
                val lens = createLensEffect(shader)
                if (lens == null) {
                    blur
                } else {
                    // createChainEffect(outer, inner): the inner effect is
                    // evaluated first and its result is the source of the
                    // outer one. The blur has to run before the lens, so the
                    // lens is the outer effect and samples the blurred image.
                    RenderEffect.createChainEffect(lens, blur)
                }
            }

            Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
                @Suppress("NewApi")
                createBlurEffect(blurPx)
            }

            else -> null
        }
    }

    var position by remember { mutableStateOf(Offset.Zero) }
    var size by remember { mutableStateOf(Size.Zero) }
    val radiusPx = with(density) { cornerRadius.toPx() }
    val bevelPx = with(density) { params.bevelWidth.toPx() }
    val refractionPx = with(density) { params.refraction.toPx() }

    return this
        .onGloballyPositioned { coordinates ->
            position = coordinates.positionInRoot()
            size = Size(coordinates.size.width.toFloat(), coordinates.size.height.toFloat())
        }
        .then(
            if (effect == null) {
                Modifier
            } else {
                Modifier.graphicsLayer {
                    // The layer is bounded by the surface, so the blur never
                    // bleeds outside of the shape.
                    clip = true
                    shape = RectangleShape
                    renderEffect = effect
                }
            },
        )
        .drawBehind {
            val shader = shader ?: return@drawBehind
            val clampedRadius = minOf(radiusPx, minOf(size.width, size.height) / 2f)
            // A pressed surface behaves like gel: it compresses and the lens
            // flattens a little.
            val pressFactor = if (pressed) 0.92f else 1f

            shader.setFloatUniform("uSize", size.width, size.height)
            shader.setFloatUniform("uRadius", clampedRadius)
            shader.setFloatUniform("uBevel", bevelPx)
            shader.setFloatUniform("uRefraction", refractionPx * pressFactor)
            shader.setFloatUniform("uEta", params.eta)
            shader.setFloatUniform("uDispersion", params.dispersion)
            shader.setFloatUniform("uTintAmount", params.tintAmount)
            shader.setFloatUniform(
                "uTint",
                params.tint.red,
                params.tint.green,
                params.tint.blue,
                1f,
            )
            shader.setFloatUniform("uThickness", params.thickness)
            shader.setFloatUniform("uRim", params.rim)
            shader.setFloatUniform(
                "uRimColor",
                params.rimColor.red,
                params.rimColor.green,
                params.rimColor.blue,
                1f,
            )
            shader.setFloatUniform("uLight", params.lightDirection.x, params.lightDirection.y)
            shader.setFloatUniform("uSaturation", params.saturation)
            shader.setFloatUniform("uGrain", params.grain)

            // The backdrop was recorded in the scene coordinate space, this
            // surface lives somewhere else in the tree: line them up.
            val offset = position - scene.origin
            translate(-offset.x, -offset.y) {
                drawLayer(scene.backdrop)
            }
        }
}

/**
 * A rounded glass surface.
 *
 * The background behind it is refracted, the [content] is drawn on top of the
 * glass and is never distorted.
 */
@Composable
fun GlassSurface(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 28.dp,
    params: GlassParams = GlassParams(),
    pressed: Boolean = false,
    contentAlignment: Alignment = Alignment.Center,
    content: @Composable BoxScope.() -> Unit = {},
) {
    val quality = currentGlassQuality

    // The content is a direct child, so it takes part in the measurement
    // and gives the surface its size. The glass body uses matchParentSize and
    // therefore never influences the size itself.
    Box(modifier, contentAlignment = contentAlignment) {
        Box(
            Modifier
                .matchParentSize()
                .liquidGlass(cornerRadius = cornerRadius, params = params, pressed = pressed),
        )

        if (quality == GlassQuality.FLAT) {
            // No GPU effects available: fall back to a plain translucent fill.
            Box(
                Modifier
                    .matchParentSize()
                    .background(params.tint.copy(alpha = 0.45f)),
            )
        }

        content()
    }
}
