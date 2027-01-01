package com.manarimjesse.diceless.features.bottombelt.options.diceroll.presentation

import android.content.res.Configuration
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.manarimjesse.diceless.features.bottombelt.options.diceroll.mvi.DiceRollActions
import com.manarimjesse.diceless.features.bottombelt.options.diceroll.viewmodel.DiceRollViewModel
import com.manarimjesse.diceless.features.common.theme.DicelessTheme

@Composable
fun DiceRollScreen(
    modifier: Modifier = Modifier,
    viewModel: DiceRollViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsState()

    LazyVerticalGrid(
        columns = GridCells.Fixed(3),
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 380.dp, max = 550.dp),
        contentPadding = PaddingValues(16.dp)
    ) {
        items(state.diceList) { diceState ->
            DiceRollItem(
                diceState = diceState,
                onClick = {
                    viewModel.onAction(
                        DiceRollActions.OnDiceClicked(diceState.dice.id)
                    )
                }
            )
        }
    }
}

@Preview(name = "Dice Roll Light", uiMode = Configuration.UI_MODE_NIGHT_NO)
@Preview(name = "Dice Roll Dark", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
fun PreviewDiceRollScreen() {
    DicelessTheme {
        Surface {
            DiceRollScreen()
        }
    }
}
