package com.asciidv.ui.hig

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.addPathNodes
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

private fun vectorIcon(name: String, pathData: String): ImageVector =
    ImageVector.Builder(
        name = name,
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f,
    ).apply {
        path(fill = SolidColor(Color.Black)) {
            addPathNodes(pathData)
        }
    }.build()

/**
 * A small set of icons drawn as vectors.
 *
 * They are bundled instead of pulled from a vector icon library so the project
 * stays free of extra dependencies and the tinting behaviour is fully under
 * our control.
 */
object GlassIcons {
    val Home: ImageVector = vectorIcon(
        "Home",
        "M10,20v-6h4v6h5v-8h3L12,3 2,12h3v8z",
    )

    val Sparkles: ImageVector = vectorIcon(
        "Sparkles",
        "M12,2C12,8 16,12 22,12 16,12 12,16 12,22 12,16 8,12 2,12 8,12 12,8 12,2z",
    )

    val Tune: ImageVector = vectorIcon(
        "Tune",
        "M3,17v2h6v-2H3zM3,5v2h10V5H3zm10,16v-2h8v-2h-8v-2h-2v6h2zM7,9v2H3v2h4v2h2V9H7zm14,4v-2H11v2h10zm-6,-4h2V7h4V5h-4V3h-2v6z",
    )

    val Person: ImageVector = vectorIcon(
        "Person",
        "M12,12c2.21,0 4,-1.79 4,-4s-1.79,-4 -4,-4 -4,1.79 -4,4 1.79,4 4,4zm0,2c-2.67,0 -8,1.34 -8,4v2h16v-2c0,-2.66 -5.33,-4 -8,-4z",
    )

    val Search: ImageVector = vectorIcon(
        "Search",
        "M15.5,14h-0.79l-0.28,-0.27C15.41,12.59 16,11.11 16,9.5 16,5.91 13.09,3 9.5,3S3,5.91 3,9.5 5.91,16 9.5,16c1.61,0 3.09,-0.59 4.23,-1.57l0.27,0.28v0.79l5,4.99L20.49,19l-4.99,-5zm-6,0C7.01,14 5,11.99 5,9.5S7.01,5 9.5,5 14,7.01 14,9.5 11.99,14 9.5,14z",
    )

    val ChevronRight: ImageVector = vectorIcon(
        "ChevronRight",
        "M10,6L8.59,7.41 13.17,12l-4.58,4.59L10,18l6,-6z",
    )

    val ChevronLeft: ImageVector = vectorIcon(
        "ChevronLeft",
        "M15.41,7.41L14,6l-6,6 6,6 1.41,-1.41L10.83,12z",
    )

    val Plus: ImageVector = vectorIcon(
        "Plus",
        "M19,13h-6v6h-2v-6H5v-2h6V5h2v6h6v2z",
    )

    val Checkmark: ImageVector = vectorIcon(
        "Checkmark",
        "M9,16.17L4.83,12l-1.42,1.41L9,19 21,7l-1.41,-1.41z",
    )
}
