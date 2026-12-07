package com.asciidv.glass

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.layer.GraphicsLayer
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.graphics.rememberGraphicsLayer
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.draw.drawWithContent

/**
 * Holds the recorded backdrop of a [GlassScene].
 *
 * [backdrop] is a GPU layer that contains everything that was drawn behind the
 * glass. Every glass surface reads from it, which is the only way a shader can
 * see "what is behind me".
 */
class GlassSceneState internal constructor(
    val backdrop: GraphicsLayer,
) {
    /** Position of the recorded backdrop inside the root coordinate space. */
    internal var origin: Offset by mutableStateOf(Offset.Zero)
}

/** The scene the current glass surface belongs to, if any. */
val LocalGlassScene = androidx.compose.runtime.staticCompositionLocalOf<GlassSceneState?> { null }

/**
 * Splits the screen into a recorded [background] and an [overlay] drawn on top.
 *
 * Everything in [background] is recorded into a graphics layer every frame.
 * Glass surfaces in [overlay] read that layer and refract it. The overlay is
 * deliberately kept out of the recording, otherwise the glass would refract
 * itself.
 */
@Composable
fun GlassScene(
    modifier: Modifier = Modifier,
    background: @Composable BoxScope.() -> Unit,
    overlay: @Composable BoxScope.() -> Unit,
) {
    val backdrop = rememberGraphicsLayer()
    val state = remember(backdrop) { GlassSceneState(backdrop) }

    Box(modifier) {
        Box(
            Modifier
                .matchParentSize()
                .onGloballyPositioned { state.origin = it.positionInRoot() }
                .drawWithContent {
                    // Record the background into a layer...
                    backdrop.record(
                        density = this@drawWithContent.density,
                        layoutDirection = this@drawWithContent.layoutDirection,
                        size = this@drawWithContent.size,
                    ) {
                        this@drawWithContent.drawContent()
                    }
                    // ...and draw that layer back, so nothing changes visually.
                    drawLayer(backdrop)
                },
        ) {
            background()
        }

        CompositionLocalProvider(LocalGlassScene provides state) {
            overlay()
        }
    }
}
