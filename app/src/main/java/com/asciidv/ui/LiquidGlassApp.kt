package com.asciidv.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.asciidv.glass.GlassParams
import com.asciidv.glass.GlassScene
import com.asciidv.glass.GlassSurface
import com.asciidv.ui.hig.GlassIconButton
import com.asciidv.ui.hig.GlassIcons
import com.asciidv.ui.hig.GlassNavigationBar
import com.asciidv.ui.hig.GlassTab
import com.asciidv.ui.hig.GlassTabBar
import com.asciidv.ui.hig.InsetGroupedSection
import com.asciidv.ui.hig.InsetRow
import com.asciidv.ui.theme.AppleText
import com.asciidv.ui.theme.LocalAppleColors

private val Tabs = listOf(
    GlassTab("Glass", GlassIcons.Sparkles),
    GlassTab("Adjust", GlassIcons.Tune),
    GlassTab("Profile", GlassIcons.Person),
)

private fun titleFor(index: Int): String = when (index) {
    0 -> "Liquid Glass"
    1 -> "Settings"
    else -> "Profile"
}

@Composable
fun LiquidGlassApp() {
    val colors = LocalAppleColors.current
    val listState = rememberLazyListState()
    var tab by remember { mutableStateOf(0) }
    var params by remember { mutableStateOf(GlassParams()) }

    // The navigation bar switches to its compact form as soon as the content
    // starts to move under it.
    val collapsed by remember {
        derivedStateOf {
            listState.firstVisibleItemIndex > 0 || listState.firstVisibleItemScrollOffset > 4
        }
    }

    GlassScene(
        modifier = Modifier.fillMaxSize(),
        background = {
            when (tab) {
                0 -> ShowcaseScreen(listState)
                1 -> SettingsScreen(listState)
                else -> ProfileScreen(listState)
            }
        },
        overlay = {
            GlassNavigationBar(
                title = titleFor(tab),
                collapsed = collapsed,
                scrim = if (tab == 0) Color.Black.copy(alpha = 0.4f) else colors.background,
                trailing = {
                    GlassIconButton(
                        icon = GlassIcons.Plus,
                        contentDescription = "Add",
                        onClick = {},
                        modifier = Modifier.padding(end = 4.dp),
                    )
                },
            )

            // The control deck sits directly on top of the tab bar, so it
            // follows the bottom inset of the system automatically.
            Column(
                Modifier.align(Alignment.BottomCenter),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                if (tab == 0) {
                    ControlDeck(
                        params = params,
                        onParamsChange = { params = it },
                        modifier = Modifier.padding(bottom = 8.dp),
                    )
                }

                GlassTabBar(
                    tabs = Tabs,
                    selectedIndex = tab,
                    onSelect = { tab = it },
                )
            }
        },
    )
}

/**
 * The showcase screen: a colourful background with content that scrolls under
 * the glass surfaces, so the refraction is easy to see.
 */
@Composable
private fun ShowcaseScreen(listState: LazyListState) {
    Box(
        Modifier
            .fillMaxSize()
            .background(
                Brush.linearGradient(
                    listOf(
                        Color(0xFF1B2A6B),
                        Color(0xFF6B2B8A),
                        Color(0xFF14456B),
                    ),
                ),
            ),
    ) {
        LazyColumn(
            state = listState,
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding(),
            contentPadding = PaddingValues(top = 56.dp, bottom = 320.dp),
        ) {
            item {
                Text(
                    text = "Liquid Glass",
                    style = AppleText.largeTitle,
                    color = Color.White,
                    modifier = Modifier.padding(start = 20.dp, top = 8.dp),
                )
            }
            item {
                Text(
                    text = "A real lens, drawn on the GPU. The backdrop is " +
                        "captured in a layer, blurred, and then refracted by an " +
                        "AGSL shader that bends the light around the rim.",
                    style = AppleText.body,
                    color = Color.White.copy(alpha = 0.82f),
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 12.dp),
                )
            }
            item {
                // A blob that scrolls under the glass surfaces, so you can see
                // the refraction track the content.
                Box(
                    Modifier
                        .padding(start = 30.dp, top = 20.dp)
                        .size(220.dp)
                        .background(
                            Brush.radialGradient(
                                listOf(Color(0xFFFF6B6B), Color(0x00FF6B6B)),
                            ),
                            CircleShape,
                        ),
                )
            }
            item {
                Box(
                    Modifier
                        .padding(end = 24.dp, top = 16.dp)
                        .size(160.dp)
                        .background(
                            Brush.radialGradient(
                                listOf(Color(0xFF4DFFB8), Color(0x004DFFB8)),
                            ),
                            CircleShape,
                        ),
                )
            }
            item {
                Text(
                    text = "Scroll",
                    style = AppleText.largeTitle,
                    color = Color.White,
                    modifier = Modifier.padding(start = 20.dp, top = 40.dp),
                )
            }
            item {
                Text(
                    text = "The glass keeps refracting whatever passes behind " +
                        "it, in every direction, at 60 frames per second.",
                    style = AppleText.body,
                    color = Color.White.copy(alpha = 0.82f),
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 12.dp),
                )
            }
        }
    }
}

/** The classic inset grouped list of the Human Interface Guidelines. */
@Composable
private fun SettingsScreen(listState: LazyListState) {
    val colors = LocalAppleColors.current

    LazyColumn(
        state = listState,
        modifier = Modifier
            .fillMaxSize()
            .background(colors.groupedBackground)
            .statusBarsPadding(),
        contentPadding = PaddingValues(top = 56.dp, bottom = 140.dp),
    ) {
        item {
            Text(
                text = "Settings",
                style = AppleText.largeTitle,
                color = colors.label,
                modifier = Modifier.padding(start = 20.dp, top = 8.dp, bottom = 12.dp),
            )
        }
        item {
            InsetGroupedSection(
                title = "Appearance",
                footer = "Live values of the glass material. Change them on " +
                    "the Glass tab and watch the tab bar react.",
            ) {
                InsetRow(
                    title = "Material",
                    value = "Liquid",
                    icon = GlassIcons.Sparkles,
                    showDivider = false,
                    showChevron = true,
                )
                InsetRow(
                    title = "Tint",
                    value = "System",
                    icon = GlassIcons.Tune,
                    showChevron = true,
                )
                InsetRow(
                    title = "Reduce transparency",
                    value = "Off",
                    icon = GlassIcons.Person,
                )
            }
        }
        item {
            Spacer(Modifier.height(24.dp))
        }
        item {
            InsetGroupedSection(
                title = "General",
            ) {
                InsetRow(
                    title = "About",
                    icon = GlassIcons.Person,
                    showDivider = false,
                    showChevron = true,
                )
            }
        }
    }
}

@Composable
private fun ProfileScreen(listState: LazyListState) {
    val colors = LocalAppleColors.current

    LazyColumn(
        state = listState,
        modifier = Modifier
            .fillMaxSize()
            .background(colors.groupedBackground)
            .statusBarsPadding(),
        contentPadding = PaddingValues(top = 56.dp, bottom = 140.dp),
    ) {
        item {
            Text(
                text = "Profile",
                style = AppleText.largeTitle,
                color = colors.label,
                modifier = Modifier.padding(start = 20.dp, top = 8.dp, bottom = 12.dp),
            )
        }
        item {
            InsetGroupedSection(title = "Account", headerInset = 20.dp) {
                InsetRow(
                    title = "Sign in",
                    icon = GlassIcons.Person,
                    showDivider = false,
                    showChevron = true,
                )
            }
        }
    }
}

/**
 * The control deck: a glass panel with sliders that drive the material of
 * every other glass surface in the app.
 */
@Composable
private fun ControlDeck(
    params: GlassParams,
    onParamsChange: (GlassParams) -> Unit,
    modifier: Modifier = Modifier,
) {
    GlassSurface(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        cornerRadius = 24.dp,
        params = params,
    ) {
        Column(
            Modifier.padding(horizontal = 18.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Text(
                text = "Material",
                style = AppleText.headline,
                color = Color.White,
            )
            GlassSlider(
                label = "Blur",
                value = params.blurRadius.value,
                range = 0f..30f,
            ) { onParamsChange(params.copy(blurRadius = it.dp)) }
            GlassSlider(
                label = "Refraction",
                value = params.refraction.value,
                range = 0f..56f,
            ) { onParamsChange(params.copy(refraction = it.dp)) }
            GlassSlider(
                label = "Dispersion",
                value = params.dispersion,
                range = 0f..0.14f,
            ) { onParamsChange(params.copy(dispersion = it)) }
            GlassSlider(
                label = "Tint",
                value = params.tintAmount,
                range = 0f..1f,
            ) { onParamsChange(params.copy(tintAmount = it)) }
        }
    }
}

@Composable
private fun GlassSlider(
    label: String,
    value: Float,
    range: ClosedFloatingPointRange<Float>,
    onValueChange: (Float) -> Unit,
) {
    val colors = LocalAppleColors.current
    Column {
        Text(
            text = label,
            style = AppleText.caption,
            color = Color.White.copy(alpha = 0.75f),
        )
        Slider(
            value = value.coerceIn(range.start, range.endInclusive),
            onValueChange = onValueChange,
            valueRange = range,
            colors = SliderDefaults.colors(
                thumbColor = Color.White,
                activeTrackColor = Color.White,
                inactiveTrackColor = Color.White.copy(alpha = 0.25f),
            ),
        )
    }
}
