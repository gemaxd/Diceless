package com.manarimjesse.diceless.features.common.components

import android.content.res.Configuration
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.manarimjesse.diceless.R
import com.manarimjesse.diceless.core.designsystem.dimens.Dimens
import com.manarimjesse.diceless.domain.model.MenuItem
import com.manarimjesse.diceless.domain.model.enums.MenuItemEnum
import com.manarimjesse.diceless.domain.model.extension.getIconButton
import com.manarimjesse.diceless.features.common.theme.DicelessTheme

private val MenuCollapsedSize = 46.dp
private val MenuExpandedHeight = 52.dp
private val MenuToggleExpandedSize = 40.dp

@Composable
fun MiddleMenu(
    modifier: Modifier = Modifier,
    expanded: Boolean,
    onExpandMiddleMenu: () -> Unit,
    firstRow: List<MenuItem> = emptyList(),
    secondRow: List<MenuItem> = emptyList()
) {
    val containerHeight by animateDpAsState(
        targetValue = if (expanded) MenuExpandedHeight else MenuCollapsedSize,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioLowBouncy,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "middleMenuHeight"
    )
    val horizontalPadding by animateDpAsState(
        targetValue = if (expanded) 6.dp else 0.dp,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "middleMenuPadding"
    )
    val containerColor by animateColorAsState(
        targetValue = if (expanded) {
            MaterialTheme.colorScheme.surface.copy(alpha = 0.96f)
        } else {
            MaterialTheme.colorScheme.surface.copy(alpha = 0.92f)
        },
        animationSpec = tween(durationMillis = 220),
        label = "middleMenuContainerColor"
    )
    val borderColor by animateColorAsState(
        targetValue = if (expanded) {
            MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)
        } else {
            MaterialTheme.colorScheme.primary.copy(alpha = 0.6f)
        },
        animationSpec = tween(durationMillis = 220),
        label = "middleMenuBorderColor"
    )
    val elevation by animateDpAsState(
        targetValue = if (expanded) 10.dp else 6.dp,
        animationSpec = tween(durationMillis = 220),
        label = "middleMenuElevation"
    )

    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(Dimens.PaddingSmall),
        horizontalArrangement = Arrangement.Center
    ) {
        Surface(
            shape = RoundedCornerShape(Dimens.CornerRadiusLarge),
            color = containerColor,
            border = BorderStroke(1.dp, borderColor),
            shadowElevation = elevation,
            tonalElevation = 2.dp
        ) {
            Row(
                modifier = Modifier
                    .height(containerHeight)
                    .padding(horizontal = horizontalPadding),
                verticalAlignment = Alignment.CenterVertically
            ) {
                MenuItemsGroup(
                    items = firstRow,
                    expanded = expanded,
                    expandFrom = Alignment.End,
                    showTrailingDivider = true
                )

                MiddleMenuToggleButton(
                    expanded = expanded,
                    onClick = onExpandMiddleMenu
                )

                MenuItemsGroup(
                    items = secondRow,
                    expanded = expanded,
                    expandFrom = Alignment.Start,
                    showLeadingDivider = true
                )
            }
        }
    }
}

@Composable
fun MiddleMenuSolo(
    modifier: Modifier = Modifier,
    expanded: Boolean,
    onExpandMiddleMenu: () -> Unit,
    firstRow: List<MenuItem> = emptyList()
) {
    val containerHeight by animateDpAsState(
        targetValue = if (expanded) MenuExpandedHeight else MenuCollapsedSize,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioLowBouncy,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "middleMenuSoloHeight"
    )
    val horizontalPadding by animateDpAsState(
        targetValue = if (expanded) 6.dp else 0.dp,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "middleMenuSoloPadding"
    )
    val containerColor by animateColorAsState(
        targetValue = if (expanded) {
            MaterialTheme.colorScheme.surface.copy(alpha = 0.96f)
        } else {
            MaterialTheme.colorScheme.surface.copy(alpha = 0.92f)
        },
        animationSpec = tween(durationMillis = 220),
        label = "middleMenuSoloContainerColor"
    )
    val borderColor by animateColorAsState(
        targetValue = if (expanded) {
            MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)
        } else {
            MaterialTheme.colorScheme.primary.copy(alpha = 0.6f)
        },
        animationSpec = tween(durationMillis = 220),
        label = "middleMenuSoloBorderColor"
    )
    val elevation by animateDpAsState(
        targetValue = if (expanded) 10.dp else 6.dp,
        animationSpec = tween(durationMillis = 220),
        label = "middleMenuSoloElevation"
    )

    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(Dimens.PaddingDefault),
        horizontalArrangement = Arrangement.End
    ) {
        Surface(
            shape = RoundedCornerShape(Dimens.CornerRadiusLarge),
            color = containerColor,
            border = BorderStroke(1.dp, borderColor),
            shadowElevation = elevation,
            tonalElevation = 2.dp
        ) {
            Row(
                modifier = Modifier
                    .height(containerHeight)
                    .padding(horizontal = horizontalPadding),
                verticalAlignment = Alignment.CenterVertically
            ) {
                MenuItemsGroup(
                    items = firstRow,
                    expanded = expanded,
                    expandFrom = Alignment.Start,
                    showTrailingDivider = true
                )

                MiddleMenuToggleButton(
                    expanded = expanded,
                    onClick = onExpandMiddleMenu
                )
            }
        }
    }
}

@Composable
private fun MenuItemsGroup(
    items: List<MenuItem>,
    expanded: Boolean,
    expandFrom: Alignment.Horizontal,
    showLeadingDivider: Boolean = false,
    showTrailingDivider: Boolean = false
) {
    if (items.isEmpty()) return

    AnimatedVisibility(
        visible = expanded,
        enter = expandHorizontally(
            expandFrom = expandFrom,
            animationSpec = spring(
                dampingRatio = Spring.DampingRatioLowBouncy,
                stiffness = Spring.StiffnessMediumLow
            )
        ) + fadeIn(animationSpec = tween(durationMillis = 200)),
        exit = shrinkHorizontally(
            shrinkTowards = expandFrom,
            animationSpec = spring(
                dampingRatio = Spring.DampingRatioNoBouncy,
                stiffness = Spring.StiffnessMedium
            )
        ) + fadeOut(animationSpec = tween(durationMillis = 140))
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            if (showLeadingDivider) {
                MenuSectionDivider()
            }

            items.forEach { option ->
                Box(
                    modifier = Modifier.animateEnterExit(
                        enter = scaleIn(
                            initialScale = 0.72f,
                            animationSpec = spring(
                                dampingRatio = Spring.DampingRatioMediumBouncy,
                                stiffness = Spring.StiffnessMedium
                            )
                        ) + fadeIn(animationSpec = tween(durationMillis = 180)),
                        exit = scaleOut(
                            targetScale = 0.72f,
                            animationSpec = tween(durationMillis = 120)
                        ) + fadeOut(animationSpec = tween(durationMillis = 100))
                    ),
                    contentAlignment = Alignment.Center
                ) {
                    option.icon()
                }
            }

            if (showTrailingDivider) {
                MenuSectionDivider()
            }
        }
    }
}

@Composable
private fun MenuSectionDivider() {
    VerticalDivider(
        modifier = Modifier
            .padding(horizontal = Dimens.PaddingExtraSmall)
            .height(20.dp),
        thickness = 1.dp,
        color = MaterialTheme.colorScheme.outline.copy(alpha = 0.22f)
    )
}

@Composable
private fun MiddleMenuToggleButton(
    expanded: Boolean,
    onClick: () -> Unit
) {
    val iconRotation by animateFloatAsState(
        targetValue = if (expanded) 45f else 0f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "middleMenuToggleRotation"
    )
    val buttonSize by animateDpAsState(
        targetValue = if (expanded) MenuToggleExpandedSize else MenuCollapsedSize,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioLowBouncy,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "middleMenuToggleSize"
    )
    val toggleBackground by animateColorAsState(
        targetValue = if (expanded) {
            MaterialTheme.colorScheme.primaryContainer
        } else {
            MaterialTheme.colorScheme.surface.copy(alpha = 0f)
        },
        animationSpec = tween(durationMillis = 200),
        label = "middleMenuToggleBg"
    )

    Box(
        modifier = Modifier
            .size(buttonSize)
            .clip(CircleShape)
            .background(toggleBackground)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            modifier = Modifier
                .size(22.dp)
                .graphicsLayer { rotationZ = iconRotation },
            imageVector = Icons.Rounded.Add,
            contentDescription = stringResource(
                if (expanded) R.string.middle_menu_collapse_cd else R.string.middle_menu_expand_cd
            ),
            tint = MaterialTheme.colorScheme.primary
        )
    }
}

private fun previewItems(vararg enums: MenuItemEnum): List<MenuItem> =
    enums.map { MenuItem(action = {}, menuItemEnum = it).getIconButton() }

@Preview(
    name = "Middle Menu Expanded (Dark)",
    widthDp = 360,
    uiMode = Configuration.UI_MODE_NIGHT_YES
)
@Composable
fun MiddleMenuExpandedDarkPreview() {
    DicelessTheme(darkTheme = true) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            MiddleMenu(
                expanded = true,
                onExpandMiddleMenu = {},
                firstRow = previewItems(MenuItemEnum.HISTORY, MenuItemEnum.RESTART),
                secondRow = previewItems(MenuItemEnum.SETTINGS, MenuItemEnum.SCHEMES)
            )
            MiddleMenu(
                expanded = false,
                onExpandMiddleMenu = {},
                firstRow = previewItems(MenuItemEnum.HISTORY, MenuItemEnum.RESTART),
                secondRow = previewItems(MenuItemEnum.SETTINGS, MenuItemEnum.SCHEMES)
            )
        }
    }
}

@Preview(
    name = "Middle Menu Expanded & Collapsed (Light)",
    widthDp = 360,
    uiMode = Configuration.UI_MODE_NIGHT_NO
)
@Composable
fun MiddleMenuLightPreview() {
    DicelessTheme(darkTheme = false) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            MiddleMenu(
                expanded = true,
                onExpandMiddleMenu = {},
                firstRow = previewItems(MenuItemEnum.HISTORY, MenuItemEnum.RESTART),
                secondRow = previewItems(MenuItemEnum.SETTINGS, MenuItemEnum.SCHEMES)
            )
            MiddleMenu(
                expanded = false,
                onExpandMiddleMenu = {},
                firstRow = previewItems(MenuItemEnum.HISTORY, MenuItemEnum.RESTART),
                secondRow = previewItems(MenuItemEnum.SETTINGS, MenuItemEnum.SCHEMES)
            )
        }
    }
}

@Preview(
    name = "Middle Menu Solo (Dark)",
    widthDp = 360,
    uiMode = Configuration.UI_MODE_NIGHT_YES
)
@Composable
fun MiddleMenuSoloDarkPreview() {
    DicelessTheme(darkTheme = true) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            MiddleMenuSolo(
                expanded = true,
                onExpandMiddleMenu = {},
                firstRow = previewItems(
                    MenuItemEnum.HISTORY,
                    MenuItemEnum.RESTART,
                    MenuItemEnum.SETTINGS,
                    MenuItemEnum.SCHEMES
                )
            )
            MiddleMenuSolo(
                expanded = false,
                onExpandMiddleMenu = {},
                firstRow = previewItems(
                    MenuItemEnum.HISTORY,
                    MenuItemEnum.RESTART,
                    MenuItemEnum.SETTINGS,
                    MenuItemEnum.SCHEMES
                )
            )
        }
    }
}

@Preview(
    name = "Middle Menu Solo (Light)",
    widthDp = 360,
    uiMode = Configuration.UI_MODE_NIGHT_NO
)
@Composable
fun MiddleMenuSoloLightPreview() {
    DicelessTheme(darkTheme = false) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            MiddleMenuSolo(
                expanded = true,
                onExpandMiddleMenu = {},
                firstRow = previewItems(
                    MenuItemEnum.HISTORY,
                    MenuItemEnum.RESTART,
                    MenuItemEnum.SETTINGS,
                    MenuItemEnum.SCHEMES
                )
            )
            MiddleMenuSolo(
                expanded = false,
                onExpandMiddleMenu = {},
                firstRow = previewItems(
                    MenuItemEnum.HISTORY,
                    MenuItemEnum.RESTART,
                    MenuItemEnum.SETTINGS,
                    MenuItemEnum.SCHEMES
                )
            )
        }
    }
}
