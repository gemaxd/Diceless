package com.manarimjesse.diceless.features.bottombelt.options.diceroll.presentation

import android.content.res.Configuration
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.manarimjesse.diceless.R
import com.manarimjesse.diceless.domain.model.DiceType
import com.manarimjesse.diceless.features.bottombelt.options.diceroll.mvi.DiceRollState
import com.manarimjesse.diceless.features.bottombelt.options.diceroll.mvi.DiceUIState
import com.manarimjesse.diceless.features.common.theme.DicelessTheme

@Composable
fun DiceRollItem(
    diceState: DiceUIState,
    onClick: () -> Unit
) {
    val rotation by animateFloatAsState(
        targetValue = if (diceState.rolling) 360f else 0f,
        animationSpec = tween(400)
    )

    val scale by animateFloatAsState(
        targetValue = if (diceState.rolling) 0f else 1f,
        animationSpec = tween(400)
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(12.dp)
            .size(width = 110.dp, height = 90.dp)
            .clickable { onClick() },
        contentAlignment = Alignment.Center
    ) {
        if (diceState.result == null) {
            if(diceState.dice.diceRes != null) {
                Image(
                    modifier = Modifier
                        .scale(scale)
                        .rotate(rotation),
                    painter = painterResource(id = diceState.dice.diceRes),
                    contentDescription = null,
                    colorFilter = ColorFilter.tint(
                        color = MaterialTheme.colorScheme.inverseSurface
                    )
                )
            } else {
                Text(
                    diceState.dice.label,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier
                        .rotate(rotation)
                        .scale(scale),
                    color = MaterialTheme.colorScheme.inverseSurface

                )
            }
        } else {
            AnimatedVisibility(
                visible = true,
                enter = fadeIn(),
                exit = fadeOut()
            ) {
                Text(
                    diceState.result,
                    fontSize = 26.sp,
                    fontWeight = FontWeight.ExtraBold
                )
            }
        }
    }
}

@Preview(name = "Dice Roll Light", uiMode = Configuration.UI_MODE_NIGHT_NO)
@Preview(name = "Dice Roll Dark", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun PreviewDiceRollItem(){
    val dice = DiceType(id = "1", label = "d4", 4, diceRes = R.drawable.d4_icon)

    val state = DiceUIState(
        dice = dice
    )
    DicelessTheme {
        Surface {
            DiceRollItem(
                diceState = state,
                onClick = {}
            )
        }
    }
}