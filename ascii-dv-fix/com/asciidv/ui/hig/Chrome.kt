package com.asciidv.ui.hig

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.unit.dp
import com.asciidv.glass.GlassParams
import com.asciidv.glass.GlassSurface
import com.asciidv.ui.theme.HigText
import com.asciidv.ui.theme.LocalAppleColors

data class GlassTab(
    val label: String,
    val icon: ImageVector,
)

/**
 * The floating tab bar.
 *
 * The bar is a single glass surface, the icons are tinted by the selection
 * state and the active item grows a little, the way the system tab bar does.
 */
@Composable
fun GlassTabBar(
    tabs: List<GlassTab>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = LocalAppleColors.current
    val haptics = LocalHapticFeedback.current

    Box(
        modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 16.dp, vertical = 8.dp),
    ) {
        GlassSurface(
            modifier = Modifier.fillMaxWidth(),
            cornerRadius = 26.dp,
            params = GlassParams(
                blurRadius = 18.dp,
                cornerRadius = 26.dp,
                bevelWidth = 22.dp,
                refraction = 20.dp,
                tint = colors.label,
                tintAmount = 0.08f,
                rim = 0.7f,
                saturation = 1.2f,
            ),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceEvenly,
            ) {
                tabs.forEachIndexed { index, tab ->
                    GlassTabItem(
                        tab = tab,
                        selected = index == selectedIndex,
                        onClick = {
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onSelect(index)
                        },
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }
    }
}

@Composable
private fun GlassTabItem(
    tab: GlassTab,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = LocalAppleColors.current
    val scale by animateFloatAsState(
        targetValue = if (selected) 1.08f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMediumLow,
        ),
        label = "tabScale",
    )

    Column(
        modifier = modifier
            .clickable(indication = null, onClick = onClick)
            .padding(vertical = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        Icon(
            imageVector = tab.icon,
            contentDescription = tab.label,
            tint = if (selected) colors.accent else colors.secondaryLabel,
            modifier = Modifier
                .size(24.dp)
                .graphicsLayer {
                    scaleX = scale
                    scaleY = scale
                },
        )
        Text(
            text = tab.label,
            style = HigText.caption2,
            color = if (selected) colors.accent else colors.secondaryLabel,
        )
    }
}

/**
 * The navigation bar at the top of the screen.
 *
 * While the content is scrolled to the top the bar stays transparent and the
 * large title of the content is visible. As soon as the content moves, the bar
 * fades in as a glass surface with the compact title and a hairline.
 */
@Composable
fun GlassNavigationBar(
    title: String,
    collapsed: Boolean,
    modifier: Modifier = Modifier,
    scrim: Color = LocalAppleColors.current.background,
    leading: @Composable (() -> Unit)? = null,
    trailing: @Composable (() -> Unit)? = null,
) {
    val colors = LocalAppleColors.current

    val alpha by animateFloatAsState(
        targetValue = if (collapsed) 1f else 0f,
        animationSpec = tween(durationMillis = 220),
        label = "navBarAlpha",
    )

    Column(
        modifier
            .fillMaxWidth()
            .background(scrim.copy(alpha = alpha))
            .graphicsLayer { this.alpha = alpha },
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .height(44.dp)
                .padding(horizontal = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (leading != null) {
                leading()
            } else {
                Spacer(Modifier.width(8.dp))
            }

            Box(Modifier.weight(1f), contentAlignment = Alignment.Center) {
                if (alpha > 0.01f) {
                    Text(
                        text = title,
                        style = HigText.headline,
                        color = colors.label,
                    )
                }
            }

            if (trailing != null) {
                trailing()
            } else {
                Spacer(Modifier.width(8.dp))
            }
        }

        Box(
            Modifier
                .fillMaxWidth()
                .height(0.5.dp)
                .background(colors.separator.copy(alpha = alpha)),
        )
    }
}

/** A round glass button that holds a single icon. */
@Composable
fun GlassIconButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    size: androidx.compose.ui.unit.Dp = 36.dp,
    tint: Color = LocalAppleColors.current.label,
) {
    GlassButton(
        onClick = onClick,
        modifier = modifier.size(size),
        icon = icon,
        params = GlassParams(
            blurRadius = 12.dp,
            cornerRadius = size / 2,
            bevelWidth = 16.dp,
            refraction = 16.dp,
            tint = LocalAppleColors.current.label,
            tintAmount = 0.06f,
            rim = 0.6f,
        ),
        cornerRadius = size / 2,
        contentColor = tint,
    )
}
