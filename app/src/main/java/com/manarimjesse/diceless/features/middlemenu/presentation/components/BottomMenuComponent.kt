package com.manarimjesse.diceless.features.middlemenu.presentation.components

import android.content.res.Configuration
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.manarimjesse.diceless.R
import com.manarimjesse.diceless.core.designsystem.dimens.Dimens
import com.manarimjesse.diceless.features.battlegrid.mvi.BattleGridActions
import com.manarimjesse.diceless.features.bottombelt.options.diceroll.presentation.DiceRollScreen
import com.manarimjesse.diceless.features.common.components.bottomsheet.DiceRollIndicators
import com.manarimjesse.diceless.features.common.components.bottomsheet.GenericBottomSheet
import com.manarimjesse.diceless.features.common.theme.DicelessTheme
import com.manarimjesse.diceless.features.common.components.button.ActionPill

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BottomMenuComponent(
    modifier: Modifier = Modifier,
    isExpanded: Boolean = false,
    onUiEvent: (BattleGridActions) -> Unit
){
    var showDiceRollDialog by remember { mutableStateOf(false) }
    val diceRollModalSheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    if (showDiceRollDialog){
        GenericBottomSheet(
            sheetState = diceRollModalSheetState,
            onDismiss = { showDiceRollDialog = false },
            content = {
                DiceRollScreen(modifier = Modifier.padding(bottom = 24.dp))
            },
            indicators = {
                DiceRollIndicators()
            }
        )
    }

    AnimatedVisibility(
        modifier = modifier,
        visible = isExpanded,
        enter = slideInVertically(
            initialOffsetY = { fullHeight -> fullHeight },
            animationSpec = tween(
                durationMillis = 600,
                easing = FastOutSlowInEasing
            )
        ) + fadeIn(
            animationSpec = tween(
                durationMillis = 500,
                delayMillis = 100
            )
        ),
        exit = slideOutVertically(
            targetOffsetY = { fullHeight -> fullHeight },
            animationSpec = tween(
                durationMillis = 500,
                easing = FastOutSlowInEasing
            )
        ) + fadeOut(animationSpec = tween(durationMillis = 400))
    ) {
        Row(
            modifier = Modifier
                .background(color = MaterialTheme.colorScheme.background)
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 8.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            ActionPill(
                modifier = Modifier.padding(vertical = 8.dp),
                onClick = {
                    showDiceRollDialog = true
                },
                text = "Diceroll",
                icon = {
                    Icon(
                        modifier = Modifier.size(Dimens.IconSizeDefault),
                        painter = painterResource(id = R.drawable.d6_icon),
                        contentDescription = null,
                    )
                }
            )

            ActionPill(
                modifier = Modifier.padding(vertical = 8.dp),
                onClick = {
                    onUiEvent.invoke(BattleGridActions.ToggleMonarchCounter)
                },
                text = "Monarch",
                icon = {
                    Icon(
                        modifier = Modifier.size(Dimens.IconSizeDefault),
                        painter = painterResource(id = R.drawable.city_bless),
                        contentDescription = null,
                    )
                }
            )
        }
    }
}

@Preview(name = "Bottom Menu Component Light", uiMode = Configuration.UI_MODE_NIGHT_NO)
@Preview(name = "Bottom Menu Component Dark", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
fun PreviewBottomMenuComponent() {
    DicelessTheme {
        Surface {
            Column(modifier = Modifier.padding(16.dp)) {
                BottomMenuComponent(
                    isExpanded = true,
                    onUiEvent = {}
                )
            }
        }
    }
}
