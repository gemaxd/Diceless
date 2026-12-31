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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.manarimjesse.diceless.domain.model.CounterData
import com.manarimjesse.diceless.domain.model.CounterIcon
import com.manarimjesse.diceless.domain.model.PlayerData
import com.manarimjesse.diceless.features.battlegrid.mvi.BattleGridActions
import com.manarimjesse.diceless.features.common.theme.InterFont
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
        delay(4000L)
        targetAlpha = 0f
        delay(1000L)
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
        val contentColor = if (counter.isActive()) Color.White else Color.Gray

        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            CounterIcon(
                iconType = counter.iconType,
                tint = contentColor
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

                    Spacer(modifier = Modifier.width(12.dp))
                }
            } else {
                val value = counter.value ?: 0

                IconButton(
                    onClick = {
                        resetTimer()
                        onAction(BattleGridActions.OnCounterDecrement(playerData, counter))
                    },
                    colors = IconButtonDefaults.iconButtonColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f),
                        contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                    ),
                    modifier = Modifier.size(36.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.KeyboardArrowDown,
                        contentDescription = "Decrement",
                        modifier = Modifier.size(24.dp)
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                Text(
                    text = value.toString(),
                    style = MaterialTheme.typography.headlineSmall.copy(
                        fontFamily = InterFont,
                        fontWeight = FontWeight.Bold,
                        fontFeatureSettings = "tnum"
                    ),
                    color = MaterialTheme.colorScheme.onSurface
                )

                Spacer(modifier = Modifier.width(12.dp))

                IconButton(
                    onClick = {
                        resetTimer()
                        onAction(BattleGridActions.OnCounterIncrement(playerData, counter))
                    },
                    colors = IconButtonDefaults.iconButtonColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f),
                        contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                    ),
                    modifier = Modifier.size(36.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.KeyboardArrowUp,
                        contentDescription = "Increment",
                        modifier = Modifier.size(24.dp)
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))
            }

            IconButton(
                onClick = {
                    onDismiss()
                },
                colors = IconButtonDefaults.iconButtonColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                    contentColor = MaterialTheme.colorScheme.onSurfaceVariant
                ),
                modifier = Modifier.size(32.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Close,
                    contentDescription = "Fechar",
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}
