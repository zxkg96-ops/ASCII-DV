package com.asciidv.ui.hig

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.asciidv.glass.GlassParams
import com.asciidv.glass.GlassSurface
import com.asciidv.ui.theme.HigText
import com.asciidv.ui.theme.LocalAppleColors

/**
 * A pill shaped glass button.
 *
 * The press state compresses the surface and flattens the lens, which is the
 * "gel" behaviour of the material.
 */
@Composable
fun GlassButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    text: String? = null,
    icon: ImageVector? = null,
    params: GlassParams = GlassParams(),
    cornerRadius: Dp = 22.dp,
    contentColor: Color = LocalAppleColors.current.label,
) {
    val colors = LocalAppleColors.current
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()

    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.95f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMediumLow,
        ),
        label = "glassButtonScale",
    )

    Box(
        modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick,
            ),
    ) {
        GlassSurface(
            modifier = Modifier.matchParentSize(),
            cornerRadius = cornerRadius,
            params = params,
            pressed = pressed,
        )
        Box(
            Modifier.padding(horizontal = 18.dp, vertical = 12.dp),
            contentAlignment = Alignment.Center,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                if (icon != null) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = contentColor,
                        modifier = Modifier.size(18.dp),
                    )
                }
                if (text != null) {
                    Text(text = text, style = HigText.headline, color = contentColor)
                }
            }
        }
    }
}

/**
 * The search field of the Human Interface Guidelines: a rounded rectangle with
 * a magnifying glass on the left and the placeholder in the secondary label
 * colour.
 */
@Composable
fun GlassSearchField(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    placeholder: String = "Search",
) {
    val colors = LocalAppleColors.current

    GlassSurface(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 36.dp),
        cornerRadius = 10.dp,
        params = GlassParams(
            blurRadius = 10.dp,
            cornerRadius = 10.dp,
            bevelWidth = 14.dp,
            refraction = 10.dp,
            tint = colors.label,
            tintAmount = 0.06f,
            rim = 0.35f,
            saturation = 1.1f,
        ),
    ) {
        Row(
            modifier = Modifier
                .matchParentSize()
                .padding(horizontal = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Icon(
                imageVector = GlassIcons.Search,
                contentDescription = null,
                tint = colors.secondaryLabel,
                modifier = Modifier.size(15.dp),
            )
            Box(Modifier.weight(1f)) {
                if (value.isEmpty()) {
                    Text(
                        text = placeholder,
                        style = HigText.callout,
                        color = colors.secondaryLabel,
                    )
                }
                BasicTextField(
                    value = value,
                    onValueChange = onValueChange,
                    singleLine = true,
                    textStyle = HigText.callout.copy(color = colors.label),
                    cursorBrush = SolidColor(colors.accent),
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
    }
}

/**
 * A section of a grouped inset list.
 *
 * This is the classic iOS Settings layout: a caption header, a rounded card
 * that holds the rows and an optional footer note.
 */
@Composable
fun InsetGroupedSection(
    title: String,
    modifier: Modifier = Modifier,
    footer: String? = null,
    headerInset: Dp = 32.dp,
    content: @Composable ColumnScope.() -> Unit,
) {
    val colors = LocalAppleColors.current

    Column(modifier.fillMaxWidth()) {
        Text(
            text = title,
            style = HigText.sectionHeader,
            color = colors.secondaryLabel,
            modifier = Modifier
                .padding(start = headerInset, end = 16.dp, bottom = 6.dp),
        )
        Box(
            Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .background(colors.elevatedBackground, RoundedCornerShape(10.dp)),
        ) {
            Column(content = content)
        }
        if (footer != null) {
            Text(
                text = footer,
                style = HigText.footnote,
                color = colors.secondaryLabel,
                modifier = Modifier
                    .padding(start = headerInset, end = 16.dp, top = 6.dp),
            )
        }
    }
}

/**
 * A row of a grouped inset list.
 *
 * Rows are at least 44dp tall, which is the minimum comfortable touch target
 * of the guidelines.
 */
@Composable
fun InsetRow(
    title: String,
    modifier: Modifier = Modifier,
    value: String? = null,
    icon: ImageVector? = null,
    iconColor: Color? = null,
    showDivider: Boolean = true,
    showChevron: Boolean = false,
    onClick: (() -> Unit)? = null,
    trailing: @Composable (() -> Unit)? = null,
) {
    val colors = LocalAppleColors.current
    val interactionSource = remember { MutableInteractionSource() }

    Column(modifier.fillMaxWidth()) {
        if (showDivider) {
            Box(
                Modifier
                    .fillMaxWidth()
                    .padding(start = if (icon != null) 52.dp else 16.dp)
                    .height(0.5.dp)
                    .background(colors.separator),
            )
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .defaultMinSize(minHeight = 44.dp)
                .then(
                    if (onClick != null) {
                        Modifier.clickable(
                            interactionSource = interactionSource,
                            indication = null,
                            onClick = onClick,
                        )
                    } else {
                        Modifier
                    },
                )
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = iconColor ?: colors.accent,
                    modifier = Modifier.size(20.dp),
                )
                Spacer(Modifier.width(12.dp))
            }
            Text(
                text = title,
                style = HigText.body,
                color = colors.label,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
            )
            if (value != null) {
                Spacer(Modifier.width(8.dp))
                Text(text = value, style = HigText.body, color = colors.secondaryLabel)
            }
            if (trailing != null) {
                Spacer(Modifier.width(8.dp))
                trailing()
            }
            if (showChevron) {
                Spacer(Modifier.width(6.dp))
                Icon(
                    imageVector = GlassIcons.ChevronRight,
                    contentDescription = null,
                    tint = colors.tertiaryLabel,
                    modifier = Modifier.size(14.dp),
                )
            }
        }
    }
}

/** A vertical list of rows, separated by hairlines. */
@Composable
fun InsetRowGroup(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    Column(modifier.fillMaxWidth(), content = content)
}
