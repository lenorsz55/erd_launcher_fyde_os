package com.example.presentation.home

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.MenuOpen
import androidx.compose.material.icons.outlined.Apps
import androidx.compose.material.icons.outlined.Folder
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.StarOutline
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.core.theme.GlassSurface
import com.example.core.theme.LocalErdVisualConfig

@Composable
fun LeftNavigationPanel(
    activeSection: NavSection,
    expanded: Boolean,
    onToggleExpand: () -> Unit,
    onSelectSection: (NavSection) -> Unit,
    modifier: Modifier = Modifier,
) {
    val visualConfig = LocalErdVisualConfig.current
    val panelWidth by animateDpAsState(
        targetValue = if (expanded) 176.dp else 64.dp,
        animationSpec = spring(dampingRatio = 0.8f, stiffness = 360f),
        label = "left_nav_width",
    )

    GlassSurface(
        modifier = modifier
            .width(panelWidth)
            .fillMaxHeight(),
        cornerRadius = 22.dp,
    ) {
        Column(
            modifier = Modifier
                .fillMaxHeight()
                .padding(horizontal = 8.dp, vertical = 10.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = if (expanded) Arrangement.SpaceBetween else Arrangement.Center,
                modifier = Modifier.fillMaxWidth(),
            ) {
                AnimatedVisibility(
                    visible = expanded,
                    enter = fadeIn(tween(180)) + expandHorizontally(),
                    exit = fadeOut(tween(150)) + shrinkHorizontally(),
                ) {
                    Text(
                        text = "MENÜ",
                        style = MaterialTheme.typography.labelMedium,
                        color = visualConfig.secondaryAccent,
                        modifier = Modifier.padding(start = 8.dp),
                    )
                }

                IconButton(
                    onClick = onToggleExpand,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("nav_collapse_toggle"),
                ) {
                    Icon(
                        imageVector = if (expanded) Icons.AutoMirrored.Rounded.MenuOpen else Icons.Rounded.Menu,
                        contentDescription = "Menüyü Daralt/Genişlet",
                        tint = MaterialTheme.colorScheme.onSurface,
                    )
                }
            }

            NavSection.entries.forEach { section ->
                val selected = section == activeSection
                val bgColor by animateColorAsState(
                    targetValue = if (selected) {
                        visualConfig.primaryAccent.copy(alpha = 0.28f)
                    } else {
                        Color.Transparent
                    },
                    label = "nav_item_bg",
                )

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = if (expanded) Arrangement.Start else Arrangement.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(14.dp))
                        .background(
                            if (selected) {
                                Brush.horizontalGradient(
                                    listOf(
                                        visualConfig.primaryAccent.copy(alpha = 0.34f),
                                        visualConfig.secondaryAccent.copy(alpha = 0.16f),
                                    )
                                )
                            } else {
                                Brush.horizontalGradient(listOf(bgColor, bgColor))
                            }
                        )
                        .border(
                            width = if (selected) 1.dp else 0.dp,
                            color = if (selected) visualConfig.primaryAccent.copy(alpha = 0.65f) else Color.Transparent,
                            shape = RoundedCornerShape(14.dp),
                        )
                        .clickable { onSelectSection(section) }
                        .padding(horizontal = 10.dp, vertical = 10.dp)
                        .testTag("nav_${section.name.lowercase()}"),
                ) {
                    Icon(
                        imageVector = sectionIcon(section, selected),
                        contentDescription = section.label,
                        tint = if (selected) visualConfig.secondaryAccent else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(22.dp),
                    )
                    AnimatedVisibility(
                        visible = expanded,
                        enter = fadeIn(tween(180)) + expandHorizontally(),
                        exit = fadeOut(tween(120)) + shrinkHorizontally(),
                    ) {
                        Row {
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = section.label,
                                style = MaterialTheme.typography.labelLarge,
                                color = if (selected) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }
            }
        }
    }
}

private fun sectionIcon(section: NavSection, selected: Boolean): ImageVector = when (section) {
    NavSection.HOME -> if (selected) Icons.Rounded.Home else Icons.Outlined.Home
    NavSection.APPS -> if (selected) Icons.Rounded.Apps else Icons.Outlined.Apps
    NavSection.FAVORITES -> if (selected) Icons.Rounded.Star else Icons.Outlined.StarOutline
    NavSection.RECENT -> if (selected) Icons.Rounded.History else Icons.Outlined.History
    NavSection.FILES -> if (selected) Icons.Rounded.Folder else Icons.Outlined.Folder
    NavSection.SETTINGS -> if (selected) Icons.Rounded.Settings else Icons.Outlined.Settings
}
