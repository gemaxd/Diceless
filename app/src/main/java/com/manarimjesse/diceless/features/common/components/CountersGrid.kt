package com.manarimjesse.diceless.features.common.components

import android.content.res.Configuration
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.manarimjesse.diceless.R
import com.manarimjesse.diceless.app.navigation.LocalNavigator
import com.manarimjesse.diceless.app.navigation.Route
import com.manarimjesse.diceless.core.designsystem.dimens.Dimens
import com.manarimjesse.diceless.domain.model.BackgroundProfileData
import com.manarimjesse.diceless.domain.model.CounterData
import com.manarimjesse.diceless.domain.model.CounterIcon
import com.manarimjesse.diceless.domain.model.CounterIconType
import com.manarimjesse.diceless.domain.model.PlayerData
import com.manarimjesse.diceless.domain.model.enums.PositionEnum
import com.manarimjesse.diceless.domain.model.enums.RotationEnum
import com.manarimjesse.diceless.domain.model.getDefaultCounterData
import com.manarimjesse.diceless.features.battlegrid.mvi.BattleGridActions
import com.manarimjesse.diceless.features.common.theme.DicelessTheme
import com.manarimjesse.diceless.presentation.battlegrid.components.button.CounterControlButton

@Composable
fun CountersGrid(
    playerData: PlayerData,
    rotationEnum: RotationEnum,
    onAction: (BattleGridActions) -> Unit,
    isVisible: Boolean = true
) {
    val navigator = LocalNavigator.current

    CountersGridContent(
        playerData = playerData,
        rotationEnum = rotationEnum,
        onAction = onAction,
        isVisible = isVisible,
        onSearchImageClick = {
            navigator.navigate(
                Route.ProfileImageSearch(
                    playerData = playerData,
                    onCardSelected = { selectedCard ->
                        onAction(
                            BattleGridActions.OnBackgroundSelected(
                                player = playerData,
                                card = selectedCard
                            )
                        )
                    }
                )
            )
        },
        onLoadProfileClick = {
            navigator.navigate(
                Route.ProfileImageList(
                    playerData = playerData,
                    onProfileSelected = { selectedCard ->
                        onAction(
                            BattleGridActions.OnBackgroundSelected(
                                player = playerData,
                                card = selectedCard
                            )
                        )
                    }
                )
            )
        }
    )
}

@Composable
private fun CountersGridContent(
    playerData: PlayerData,
    rotationEnum: RotationEnum,
    onAction: (BattleGridActions) -> Unit,
    isVisible: Boolean = true,
    onSearchImageClick: () -> Unit,
    onLoadProfileClick: () -> Unit
) {
    val selectedCounters = playerData.counters.filter { it.isSelected }
    val allCounters = playerData.counters
    val middleIndex = ((allCounters.size + 1) / 2).coerceAtLeast(0)
    val firstHalf = allCounters.take(middleIndex)
    val secondHalf = allCounters.drop(middleIndex)

    val scrollState = rememberScrollState()

    // Resets silently to the start when leaving the tab so "Buscar imagem" is always visible on return.
    LaunchedEffect(isVisible) {
        if (!isVisible) {
            scrollState.scrollTo(0)
        }
    }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        RotatableCell(rotation = rotationEnum) { isVertical ->
            val outerPadding = if (isVertical) Dimens.PaddingSmall else Dimens.PaddingMedium
            val sectionContentHeight = if (isVertical) 80.dp else 92.dp
            val dividerHeight = if (isVertical) 56.dp else 68.dp
            val dividerSpacing = if (isVertical) Dimens.PaddingMedium else Dimens.PaddingLarge
            val labelSpacing = if (isVertical) 6.dp else Dimens.SpacingSmall

            Card(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(outerPadding),
                shape = RoundedCornerShape(
                    if (isVertical) Dimens.CornerRadiusMedium else Dimens.CornerRadiusDefault
                ),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surface
                ),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.14f))
            ) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Row(
                        modifier = Modifier
                            .horizontalScroll(scrollState)
                            .padding(
                                horizontal = if (isVertical) Dimens.PaddingDefault else Dimens.PaddingLarge,
                                vertical = Dimens.PaddingSmall
                            ),
                        verticalAlignment = Alignment.Bottom,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        CountersSection(
                            label = stringResource(R.string.counters_section_avatar),
                            contentHeight = sectionContentHeight,
                            labelSpacing = labelSpacing
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(Dimens.SpacingSmall)
                            ) {
                                CountersActionButton(
                                    label = stringResource(R.string.counters_action_search_image),
                                    icon = Icons.Default.Search,
                                    isPrimary = true,
                                    isCompact = isVertical,
                                    onClick = onSearchImageClick
                                )

                                CountersActionButton(
                                    label = stringResource(R.string.counters_action_load_profile),
                                    icon = Icons.Default.Person,
                                    isPrimary = false,
                                    isCompact = isVertical,
                                    onClick = onLoadProfileClick
                                )
                            }
                        }

                        SectionDivider(
                            dividerHeight = dividerHeight,
                            contentHeight = sectionContentHeight,
                            horizontalPadding = dividerSpacing
                        )

                        if (selectedCounters.isNotEmpty()) {
                            CountersSection(
                                label = stringResource(R.string.counters_section_active),
                                contentHeight = sectionContentHeight,
                                labelSpacing = labelSpacing
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(Dimens.SpacingSmall)
                                ) {
                                    selectedCounters.forEach { counter ->
                                        CounterControlButton(
                                            rotationEnum = RotationEnum.NONE,
                                            counter = counter,
                                            onToggle = {
                                                onAction(
                                                    BattleGridActions.OnCounterToggled(
                                                        playerData,
                                                        counter
                                                    )
                                                )
                                            },
                                            onIncrement = {
                                                onAction(
                                                    BattleGridActions.OnCounterIncrement(
                                                        playerData,
                                                        counter
                                                    )
                                                )
                                            },
                                            onDecrement = {
                                                onAction(
                                                    BattleGridActions.OnCounterDecrement(
                                                        playerData,
                                                        counter
                                                    )
                                                )
                                            }
                                        )
                                    }
                                }
                            }

                            SectionDivider(
                                dividerHeight = dividerHeight,
                                contentHeight = sectionContentHeight,
                                horizontalPadding = dividerSpacing
                            )
                        }

                        CountersSection(
                            label = stringResource(R.string.counters_section_available),
                            contentHeight = sectionContentHeight,
                            labelSpacing = labelSpacing
                        ) {
                            Column(
                                verticalArrangement = Arrangement.spacedBy(Dimens.SpacingExtraSmall),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(Dimens.SpacingExtraSmall),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    firstHalf.forEach { counter ->
                                        CounterContent(
                                            counter = counter,
                                            isCompact = isVertical,
                                            onClick = {
                                                onAction(
                                                    BattleGridActions.OnCounterSelected(
                                                        playerData,
                                                        counter
                                                    )
                                                )
                                            }
                                        )
                                    }
                                }
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(Dimens.SpacingExtraSmall),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    secondHalf.forEach { counter ->
                                        CounterContent(
                                            counter = counter,
                                            isCompact = isVertical,
                                            onClick = {
                                                onAction(
                                                    BattleGridActions.OnCounterSelected(
                                                        playerData,
                                                        counter
                                                    )
                                                )
                                            }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CountersSection(
    label: String,
    contentHeight: Dp,
    labelSpacing: Dp,
    content: @Composable () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.Start
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(
                fontWeight = FontWeight.Medium,
                letterSpacing = 0.2.sp
            ),
            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.72f),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Spacer(modifier = Modifier.height(labelSpacing))
        Box(
            modifier = Modifier.height(contentHeight),
            contentAlignment = Alignment.CenterStart
        ) {
            content()
        }
    }
}

@Composable
private fun SectionDivider(
    dividerHeight: Dp,
    contentHeight: Dp,
    horizontalPadding: Dp
) {
    Box(
        modifier = Modifier
            .height(contentHeight)
            .padding(horizontal = horizontalPadding),
        contentAlignment = Alignment.Center
    ) {
        VerticalDivider(
            modifier = Modifier.height(dividerHeight),
            thickness = 1.dp,
            color = MaterialTheme.colorScheme.outline.copy(alpha = 0.18f)
        )
    }
}

@Composable
private fun CountersActionButton(
    modifier: Modifier = Modifier,
    label: String,
    icon: ImageVector,
    isPrimary: Boolean,
    isCompact: Boolean,
    onClick: () -> Unit
) {
    val containerColor = if (isPrimary) {
        MaterialTheme.colorScheme.primaryContainer
    } else {
        MaterialTheme.colorScheme.surfaceVariant
    }

    val borderColor = if (isPrimary) {
        MaterialTheme.colorScheme.primary.copy(alpha = 0.4f)
    } else {
        MaterialTheme.colorScheme.outline.copy(alpha = 0.14f)
    }

    val contentColor = if (isPrimary) {
        MaterialTheme.colorScheme.primary
    } else {
        MaterialTheme.colorScheme.onSurface
    }

    Surface(
        modifier = modifier.height(if (isCompact) 36.dp else 40.dp),
        onClick = onClick,
        shape = RoundedCornerShape(Dimens.CornerRadiusSmall),
        color = containerColor,
        border = BorderStroke(1.dp, borderColor)
    ) {
        Row(
            modifier = Modifier.padding(
                horizontal = if (isCompact) Dimens.PaddingMedium else Dimens.PaddingDefault
            ),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                modifier = Modifier.size(if (isCompact) Dimens.IconSizeSmall else 18.dp),
                imageVector = icon,
                contentDescription = null,
                tint = contentColor
            )
            Spacer(modifier = Modifier.width(Dimens.SpacingSmall))
            Text(
                text = label,
                style = (if (isCompact) {
                    MaterialTheme.typography.labelSmall
                } else {
                    MaterialTheme.typography.labelMedium
                }).copy(
                    fontWeight = FontWeight.Bold
                ),
                color = contentColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun CounterContent(
    counter: CounterData,
    isCompact: Boolean = false,
    onClick: () -> Unit
) {
    val containerColor = if (counter.isSelected) {
        MaterialTheme.colorScheme.primaryContainer
    } else {
        Color.Transparent
    }

    val border = if (counter.isSelected) {
        BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.65f))
    } else {
        null
    }

    val iconTint = if (counter.isSelected) {
        MaterialTheme.colorScheme.primary
    } else {
        MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.72f)
    }

    Surface(
        modifier = Modifier.size(if (isCompact) 36.dp else 42.dp),
        onClick = onClick,
        shape = RoundedCornerShape(Dimens.CornerRadiusSmall),
        color = containerColor,
        border = border
    ) {
        Box(contentAlignment = Alignment.Center) {
            CounterIcon(
                iconType = counter.iconType,
                modifier = Modifier.size(if (isCompact) Dimens.IconSizeDefault else 22.dp),
                tint = iconTint
            )
        }
    }
}

private fun previewCountersPlayer(withSelected: Boolean = true): PlayerData {
    val counters = getDefaultCounterData()
    if (withSelected) {
        counters.forEachIndexed { index, counter ->
            when (counter.iconType) {
                CounterIconType.EXPERIENCE -> counters[index] = counter.copy(isSelected = true, value = 10)
                CounterIconType.CITY_BLESS -> counters[index] = counter.copy(isSelected = true, toggleValue = true)
                CounterIconType.RAD -> counters[index] = counter.copy(isSelected = true, value = 0)
                else -> Unit
            }
        }
    }
    return PlayerData(
        backgroundProfile = BackgroundProfileData(),
        name = "Jogador 1",
        playerPosition = PositionEnum.PLAYER_ONE,
        counters = counters
    )
}

@Preview(
    name = "Counters Wide (Dark - All Sections)",
    widthDp = 960,
    heightDp = 220,
    uiMode = Configuration.UI_MODE_NIGHT_YES
)
@Composable
fun PreviewCountersGridWideDark() {
    DicelessTheme(darkTheme = true) {
        CountersGridContent(
            playerData = previewCountersPlayer(),
            rotationEnum = RotationEnum.NONE,
            onAction = {},
            onSearchImageClick = {},
            onLoadProfileClick = {}
        )
    }
}

@Preview(
    name = "Counters NONE (Dark)",
    widthDp = 400,
    heightDp = 260,
    uiMode = Configuration.UI_MODE_NIGHT_YES
)
@Composable
fun PreviewCountersGridNONE() {
    DicelessTheme(darkTheme = true) {
        CountersGridContent(
            playerData = previewCountersPlayer(),
            rotationEnum = RotationEnum.NONE,
            onAction = {},
            onSearchImageClick = {},
            onLoadProfileClick = {}
        )
    }
}

@Preview(
    name = "Counters INVERTED (Light)",
    widthDp = 400,
    heightDp = 260,
    uiMode = Configuration.UI_MODE_NIGHT_NO
)
@Composable
fun PreviewCountersGridINVERTED() {
    DicelessTheme(darkTheme = false) {
        CountersGridContent(
            playerData = previewCountersPlayer(),
            rotationEnum = RotationEnum.INVERTED,
            onAction = {},
            onSearchImageClick = {},
            onLoadProfileClick = {}
        )
    }
}

@Preview(
    name = "Counters RIGHT (Dark)",
    widthDp = 195,
    heightDp = 420,
    uiMode = Configuration.UI_MODE_NIGHT_YES
)
@Composable
fun PreviewCountersGridRIGHT() {
    DicelessTheme(darkTheme = true) {
        CountersGridContent(
            playerData = previewCountersPlayer(),
            rotationEnum = RotationEnum.RIGHT,
            onAction = {},
            onSearchImageClick = {},
            onLoadProfileClick = {}
        )
    }
}

@Preview(
    name = "Counters LEFT (Light - Empty)",
    widthDp = 195,
    heightDp = 420,
    uiMode = Configuration.UI_MODE_NIGHT_NO
)
@Composable
fun PreviewCountersGridLEFT() {
    DicelessTheme(darkTheme = false) {
        CountersGridContent(
            playerData = previewCountersPlayer(withSelected = false),
            rotationEnum = RotationEnum.LEFT,
            onAction = {},
            onSearchImageClick = {},
            onLoadProfileClick = {}
        )
    }
}
