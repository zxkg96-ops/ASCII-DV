package com.asciidv.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import com.asciidv.ui.hig.GlassIcons
import com.asciidv.ui.theme.AsciiDVBrandColors
import com.asciidv.ui.theme.HigText
import com.asciidv.ui.theme.LocalAsciiDVColors

/**
 * The home screen, laid out after the Human Interface Guidelines.
 *
 * A large title that scrolls away, uppercase section headers, a row of studio
 * cards and an empty state for the projects. The glass chrome (navigation bar
 * and tab bar) is drawn by the shell on top of this content.
 */
@Composable
fun GlassHomeScreen(
    listState: LazyListState,
    onNavigate: (String) -> Unit,
) {
    val colors = LocalAsciiDVColors.current

    Box(
        Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(
                        colors.background,
                        Color(0xFF141026),
                        colors.background,
                    ),
                ),
            ),
    ) {
        LazyColumn(
            state = listState,
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding(),
            contentPadding = PaddingValues(top = 56.dp, bottom = 140.dp),
        ) {
            item {
                Text(
                    text = "ASCII DV",
                    style = HigText.largeTitle,
                    color = colors.textPrimary,
                    modifier = Modifier.padding(start = 20.dp, top = 8.dp),
                )
                Text(
                    text = "Visuals, reimagined.",
                    style = HigText.body,
                    color = colors.textSecondary,
                    modifier = Modifier.padding(start = 20.dp, top = 2.dp),
                )
                Spacer(Modifier.height(28.dp))
            }

            item {
                SectionHeader("WORKSPACE")
                Row(
                    Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    StudioCard(
                        title = "Image Studio",
                        subtitle = "Transform images into ASCII art",
                        icon = GlassIcons.Image,
                        onClick = { onNavigate("image") },
                        modifier = Modifier.weight(1f),
                    )
                    StudioCard(
                        title = "Video Studio",
                        subtitle = "Create moving ASCII visuals",
                        icon = GlassIcons.Video,
                        onClick = { onNavigate("video") },
                        modifier = Modifier.weight(1f),
                    )
                }
                Spacer(Modifier.height(28.dp))
            }

            item {
                SectionHeader("RECENT PROJECTS")
                Column(
                    Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .clip(RoundedCornerShape(18.dp))
                        .background(colors.surface)
                        .border(1.dp, colors.border, RoundedCornerShape(18.dp))
                        .padding(vertical = 32.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Text(
                        text = "No projects yet",
                        style = HigText.headline,
                        color = colors.textPrimary,
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "Your creations will appear here",
                        style = HigText.subheadline,
                        color = colors.textSecondary,
                    )
                }
            }
        }
    }
}

@Composable
private fun SectionHeader(title: String) {
    val colors = LocalAsciiDVColors.current
    Text(
        text = title,
        style = HigText.sectionHeader,
        color = colors.textSecondary,
        modifier = Modifier.padding(start = 20.dp, end = 16.dp, bottom = 8.dp),
    )
}

/**
 * A studio card.
 *
 * The card is a flat surface with a hairline border and a soft gradient of the
 * brand colour, the way the system draws a grouped cell in dark mode.
 */
@Composable
private fun StudioCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = LocalAsciiDVColors.current

    Column(
        modifier
            .clip(RoundedCornerShape(18.dp))
            .background(
                Brush.verticalGradient(
                    listOf(colors.surfaceVariant, colors.surface),
                ),
            )
            .border(1.dp, colors.border, RoundedCornerShape(18.dp))
            .clickable(onClick = onClick)
            .padding(16.dp),
    ) {
        Box(
            Modifier
                .size(36.dp)
                .clip(RoundedCornerShape(11.dp))
                .background(
                    Brush.linearGradient(
                        listOf(colors.primary, colors.primaryDark),
                    ),
                ),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = Color(0xFF0B0B12),
                modifier = Modifier.size(20.dp),
            )
        }
        Spacer(Modifier.height(14.dp))
        Text(
            text = title,
            style = HigText.headline,
            color = colors.textPrimary,
        )
        Spacer(Modifier.height(4.dp))
        Text(
            text = subtitle,
            style = HigText.caption,
            color = colors.textSecondary,
        )
    }
}
