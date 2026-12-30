package com.manarimjesse.diceless.features.common.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.manarimjesse.diceless.domain.model.enums.RotationEnum
import com.manarimjesse.diceless.domain.model.CounterData
import com.manarimjesse.diceless.domain.model.PlayerData
import com.manarimjesse.diceless.domain.model.randomColor
import com.manarimjesse.diceless.presentation.battlegrid.components.button.CounterPill
import com.manarimjesse.diceless.features.battlegrid.mvi.BattleGridActions
import com.manarimjesse.diceless.features.common.components.counter.FocusedCounterControlOverlay

@Composable
fun LifeGrid(
    playerData: PlayerData,
    rotation: RotationEnum = RotationEnum.NONE,
    isCmdDamageLinked: Boolean,
    onAction: (BattleGridActions) -> Unit
) {
    val scrollState = rememberScrollState()
    val isVertical = rotation.isVerticalRotated()
    val roundedCorner = if (isVertical) 5 else 3

    var activeCounter by remember { mutableStateOf<CounterData?>(null) }

    RotatableCell(
        modifier = Modifier.clip(RoundedCornerShape(roundedCorner)),
        rotation = rotation
    ) {
        val hasImage = !playerData.backgroundProfile?.imageUri.isNullOrEmpty()
        val playerColor = Color(playerData.backgroundProfile?.backgroundColor ?: randomColor())

        AsyncImage(
            modifier = Modifier.fillMaxSize(),
            model = playerData.backgroundProfile?.imageUri,
            contentDescription = playerData.backgroundProfile?.cardName,
            contentScale = ContentScale.Crop,
            alignment = Alignment.Center
        )

        val gradientBrush = if (hasImage) {
            Brush.verticalGradient(
                colorStops = arrayOf(
                    0.0f to MaterialTheme.colorScheme.background.copy(alpha = 0.45f),
                    0.3f to Color.Transparent,
                    0.7f to Color.Transparent,
                    1.0f to MaterialTheme.colorScheme.background.copy(alpha = 0.45f)
                ),
                startY = 0f,
                endY = Float.POSITIVE_INFINITY
            )
        } else {
            Brush.verticalGradient(
                colors = listOf(
                    playerColor.copy(alpha = 0.85f),
                    playerColor,
                    playerColor.copy(alpha = 0.85f)
                ),
                startY = 0f,
                endY = Float.POSITIVE_INFINITY
            )
        }

        Box(
            modifier = Modifier
                .matchParentSize()
                .background(brush = gradientBrush)
        )

        val (decreaseAlign, increaseAlign, decModifier, incModifier) = when (rotation) {
            RotationEnum.NONE -> Quadruple(
                Alignment.CenterStart, Alignment.CenterEnd,
                Modifier.fillMaxWidth(0.5f).fillMaxHeight(),
                Modifier.fillMaxWidth(0.5f).fillMaxHeight()
            )
            RotationEnum.INVERTED -> Quadruple(
                Alignment.CenterEnd, Alignment.CenterStart,
                Modifier.fillMaxWidth(0.5f).fillMaxHeight(),
                Modifier.fillMaxWidth(0.5f).fillMaxHeight()
            )
            RotationEnum.RIGHT -> Quadruple(
                Alignment.TopCenter, Alignment.BottomCenter,
                Modifier.fillMaxWidth().fillMaxHeight(0.5f),
                Modifier.fillMaxWidth().fillMaxHeight(0.5f)
            )
            RotationEnum.LEFT -> Quadruple(
                Alignment.BottomCenter, Alignment.TopCenter,
                Modifier.fillMaxWidth().fillMaxHeight(0.5f),
                Modifier.fillMaxWidth().fillMaxHeight(0.5f)
            )
        }

        Box(
            modifier = decModifier
                .clickable { onAction(BattleGridActions.OnLifeDecreased(playerData)) }
                .align(decreaseAlign)
        )

        Box(
            modifier = incModifier
                .clickable { onAction(BattleGridActions.OnLifeIncreased(playerData)) }
                .align(increaseAlign)
        )

        val fontSizeScale = if (isVertical) 1.25 else 2.5
        Text(
            modifier = Modifier.align(Alignment.Center),
            text = "${playerData.getCorrectLifeValue(isCmdDamageLinked)}",
            style = MaterialTheme.typography.displayLarge.copy(
                fontSize = MaterialTheme.typography.displayLarge.fontSize * fontSizeScale,
                fontWeight = FontWeight.SemiBold
            ),
            color = Color.White
        )

        if (playerData.counters.any { it.isSelected }) {
            val counterAlign = if (rotation == RotationEnum.INVERTED) Alignment.TopCenter else Alignment.BottomCenter
            Row(
                modifier = Modifier
                    .padding(8.dp)
                    .fillMaxWidth()
                    .horizontalScroll(scrollState)
                    .align(counterAlign)
            ) {
                playerData.counters.filter { it.isSelected }.forEach { selectCounter ->
                    CounterPill(
                        counterData = selectCounter,
                        onClick = {
                            activeCounter = selectCounter
                        }
                    )
                }
            }
        }

        activeCounter?.let { currentCounter ->
            val latestCounter = playerData.counters.find { it.id == currentCounter.id }
            if (latestCounter != null && latestCounter.isSelected) {
                FocusedCounterControlOverlay(
                    modifier = Modifier.align(Alignment.Center),
                    counter = latestCounter,
                    playerData = playerData,
                    onAction = onAction,
                    onDismiss = { activeCounter = null }
                )
            } else {
                activeCounter = null
            }
        }
    }
}

private data class Quadruple<A, B, C, D>(
    val first: A,
    val second: B,
    val third: C,
    val fourth: D
)
