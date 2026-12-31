package com.manarimjesse.diceless.features.common.components.pager

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.VerticalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.manarimjesse.diceless.domain.model.enums.RotationEnum
import com.manarimjesse.diceless.domain.model.PlayerData
import com.manarimjesse.diceless.features.battlegrid.mvi.BattleGridActions
import com.manarimjesse.diceless.features.common.components.CommanderDamageGrid
import com.manarimjesse.diceless.features.common.components.CountersGrid
import com.manarimjesse.diceless.features.common.components.LifeGrid

@Composable
fun InnerHorizontalPager(
    isDamageLinked: Boolean,
    playerData: PlayerData,
    rotation: RotationEnum,
    onAction: (BattleGridActions) -> Unit
){
    when(rotation){
        RotationEnum.NONE -> RegularHorizontalPagerContent(isDamageLinked, playerData, rotation, onAction)
        else -> InvertedHorizontalPagerContent(isDamageLinked, playerData, rotation, onAction)
    }
}

@Composable
fun RegularHorizontalPagerContent(
    isDamageLinked: Boolean,
    playerData: PlayerData,
    rotation: RotationEnum,
    onAction: (BattleGridActions) -> Unit
){
    val horizontalPagerState = rememberPagerState(initialPage = 1, pageCount = {3})
    val verticalPagerState = rememberPagerState(initialPage = 1, pageCount = {2})

    VerticalPager(
        state = verticalPagerState,
        modifier = Modifier
            .fillMaxSize()
    ) { page ->
        when(page){
            1 -> {
                HorizontalPager(
                    state = horizontalPagerState,
                    modifier = Modifier
                        .fillMaxSize()
                ) { page ->
                    when (page) {
                        0 -> CommanderDamageGrid(playerData, rotation, onAction)
                        1 -> LifeGrid(playerData, rotation,isDamageLinked, onAction)
                        2 -> CommanderDamageGrid(playerData, rotation, onAction)
                    }
                }
            }
            0 -> CountersGrid(
                playerData = playerData,
                rotationEnum = rotation,
                onAction = onAction,
                isVisible = verticalPagerState.settledPage == 0
            )
        }
    }
}

@Composable
fun InvertedHorizontalPagerContent(
    isDamageLinked: Boolean,
    playerData: PlayerData,
    rotation: RotationEnum,
    onAction: (BattleGridActions) -> Unit
){
    val horizontalPagerState = rememberPagerState(initialPage = 1, pageCount = {3})
    val verticalPagerState = rememberPagerState(initialPage = 0, pageCount = {2})

    VerticalPager(
        state = verticalPagerState,
        modifier = Modifier
            .fillMaxSize()
    ) { page ->
        when(page){
            0 -> {
                HorizontalPager(
                    state = horizontalPagerState,
                    modifier = Modifier
                        .fillMaxSize()
                ) { page ->
                    when (page) {
                        0 -> CommanderDamageGrid(playerData, rotation, onAction)
                        1 -> LifeGrid(playerData, rotation, isDamageLinked, onAction)
                        2 -> CommanderDamageGrid(playerData, rotation, onAction)
                    }
                }
            }
            1 -> CountersGrid(
                playerData = playerData,
                rotationEnum = rotation,
                onAction = onAction,
                isVisible = verticalPagerState.settledPage == 1
            )
        }
    }
}