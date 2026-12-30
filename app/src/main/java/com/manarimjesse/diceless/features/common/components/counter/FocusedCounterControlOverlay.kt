package com.manarimjesse.diceless.features.common.components.counter

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.manarimjesse.diceless.domain.model.CounterData
import com.manarimjesse.diceless.domain.model.CounterIcon
import com.manarimjesse.diceless.domain.model.PlayerData
import com.manarimjesse.diceless.features.battlegrid.mvi.BattleGridActions
import kotlinx.coroutines.delay

@Composable
fun FocusedCounterControlOverlay(
    modifier: Modifier = Modifier,
    counter: CounterData,
    playerData: PlayerData,
    onAction: (BattleGridActions) -> Unit,
    onDismiss: () -> Unit
) {
    var userActionTrigger by remember(counter.id) { mutableIntStateOf(0) }
    var targetAlpha by remember(counter.id) { mutableFloatStateOf(0f) }

    LaunchedEffect(counter.id, userActionTrigger) {
        targetAlpha = 1f
        delay(5000L)
        targetAlpha = 0f
        delay(2000L)
        onDismiss()
    }

    val animatedAlpha by animateFloatAsState(
        targetValue = targetAlpha,
        animationSpec = tween(durationMillis = if (targetAlpha == 1f) 300 else 2000),
        label = "CounterOverlayAlpha"
    )

    fun resetTimer() {
        userActionTrigger++
    }

    Card(
        modifier = modifier
            .alpha(animatedAlpha)
            .padding(16.dp),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.88f)
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            CounterIcon(
                iconType = counter.iconType,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(28.dp)
            )

            Spacer(modifier = Modifier.width(12.dp))

            if (counter.isToggle()) {
                counter.toggleValue?.let { isToggled ->
                    Switch(
                        checked = isToggled,
                        onCheckedChange = {
                            resetTimer()
                            onAction(BattleGridActions.OnCounterToggled(playerData, counter))
                        },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = MaterialTheme.colorScheme.onPrimary,
                            checkedTrackColor = MaterialTheme.colorScheme.primary,
                            uncheckedThumbColor = MaterialTheme.colorScheme.outline,
                            uncheckedTrackColor = MaterialTheme.colorScheme.surfaceVariant
                        )
                    )
                }
            } else {
                counter.value?.let { value ->
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        androidx.compose.material3.IconButton(
                            onClick = {
                                resetTimer()
                                onAction(BattleGridActions.OnCounterDecrement(playerData, counter))
                            }
                        ) {
                            androidx.compose.material3.Text(text = "-", fontSize = 20.sp, fontWeight = FontWeight.Bold)
                        }

                        androidx.compose.material3.Text(
                            text = value.toString(),
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 4.dp)
                        )

                        androidx.compose.material3.IconButton(
                            onClick = {
                                resetTimer()
                                onAction(BattleGridActions.OnCounterIncrement(playerData, counter))
                            }
                        ) {
                            androidx.compose.material3.Text(text = "+", fontSize = 20.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}
