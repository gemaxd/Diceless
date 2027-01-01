package com.manarimjesse.diceless.features.common.components

import android.content.res.Configuration
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.manarimjesse.diceless.R
import com.manarimjesse.diceless.core.designsystem.dimens.Dimens
import com.manarimjesse.diceless.core.designsystem.text.DiceLessTextStyle.CellLargeValue
import com.manarimjesse.diceless.core.designsystem.text.DiceLessTextStyle.CellValue
import com.manarimjesse.diceless.domain.model.BackgroundProfileData
import com.manarimjesse.diceless.domain.model.CommanderDamage
import com.manarimjesse.diceless.domain.model.PlayerData
import com.manarimjesse.diceless.domain.model.enums.PositionEnum
import com.manarimjesse.diceless.domain.model.enums.RotationEnum
import com.manarimjesse.diceless.features.battlegrid.mvi.BattleGridActions
import com.manarimjesse.diceless.features.common.theme.DicelessTheme

private const val LETHAL_COMMANDER_DAMAGE = 21

@Composable
fun CommanderDamageGrid(
    playerData: PlayerData,
    rotationEnum: RotationEnum,
    onAction: (BattleGridActions) -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        RotatableCell(
            rotation = rotationEnum
        ) { isVertical ->
            val horizontalPadding = if (isVertical) Dimens.PaddingMedium else Dimens.PaddingDefault
            val verticalPadding = if (isVertical) Dimens.PaddingSmall else Dimens.PaddingDefault

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = horizontalPadding, vertical = verticalPadding),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(
                    if (isVertical) Dimens.SpacingSmall else Dimens.SpacingMedium
                )
            ) {
                CommanderDamageHeader(
                    playerName = playerData.name,
                    isCompact = isVertical
                )

                val damages = playerData.commanderDamageReceived

                if (damages.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth(),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = stringResource(R.string.commander_damage_empty),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )
                    }
                } else {
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(
                            if (isVertical) Dimens.SpacingSmall else Dimens.SpacingMedium
                        ),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        damages.forEach { cmd ->
                            CommanderDamageControlCell(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight(),
                                backgroundProfileData = cmd.backgroundProfile,
                                playerData = playerData,
                                rotationEnum = rotationEnum,
                                cmdDamage = cmd,
                                onAction = onAction
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CommanderDamageHeader(
    playerName: String,
    isCompact: Boolean
) {
    if (isCompact) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = Dimens.PaddingMedium, end = Dimens.PaddingMedium, top = Dimens.PaddingSmall),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = stringResource(R.string.commander_damage_header),
                style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = FontWeight.Bold,
                    letterSpacing = Dimens.LetterSpacingMedium
                ),
                color = MaterialTheme.colorScheme.primary,
                maxLines = 1
            )

            Text(
                text = playerName,
                style = MaterialTheme.typography.titleSmall.copy(
                    fontWeight = FontWeight.Bold
                ),
                color = MaterialTheme.colorScheme.onBackground,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    } else {
        Row (
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = Dimens.PaddingMedium, end = Dimens.PaddingMedium, top = Dimens.PaddingSmall),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = stringResource(R.string.commander_damage_header),
                style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = FontWeight.Bold,
                    letterSpacing = Dimens.LetterSpacingMedium
                ),
                color = MaterialTheme.colorScheme.primary,
                maxLines = 1
            )
            Spacer(modifier = Modifier.height(Dimens.SpacingTiny))
            Text(
                text = playerName,
                style = MaterialTheme.typography.titleLarge.copy(
                    fontWeight = FontWeight.Bold
                ),
                color = MaterialTheme.colorScheme.onBackground,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun CommanderDamageControlCell(
    modifier: Modifier = Modifier,
    backgroundProfileData: BackgroundProfileData? = null,
    playerData: PlayerData,
    rotationEnum: RotationEnum,
    cmdDamage: CommanderDamage,
    onAction: (BattleGridActions) -> Unit
) {
    val isCompact = rotationEnum.isVerticalRotated()
    val hasImage = !backgroundProfileData?.imageUri.isNullOrBlank()
    val isLethal = cmdDamage.damage >= LETHAL_COMMANDER_DAMAGE

    val cornerRadius = if (isCompact) Dimens.CornerRadiusMedium else Dimens.CornerRadiusDefault
    val buttonSize = if (isCompact) 24.dp else 32.dp
    val iconSize = if (isCompact) Dimens.IconSizeMedium else Dimens.IconSizeSmall
    val damageTextStyle = if (isCompact) {
        CellValue
    } else {
        CellLargeValue.copy(
            fontSize = 24.sp
        )
    }

    val borderColor = when {
        isLethal -> MaterialTheme.colorScheme.error.copy(alpha = 0.85f)
        cmdDamage.damage > 0 -> MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)
        else -> MaterialTheme.colorScheme.outline.copy(alpha = 0.14f)
    }

    val valueColor = when {
        isLethal -> MaterialTheme.colorScheme.error
        hasImage -> Color.White
        else -> MaterialTheme.colorScheme.onSurface
    }

    val labelColor = if (hasImage) {
        Color.White.copy(alpha = 0.9f)
    } else {
        MaterialTheme.colorScheme.onSurfaceVariant
    }

    val buttonColors = IconButtonDefaults.iconButtonColors(
        containerColor = if (hasImage) {
            MaterialTheme.colorScheme.background.copy(alpha = 0.55f)
        } else {
            MaterialTheme.colorScheme.primaryContainer
        },
        contentColor = if (hasImage) {
            Color.White
        } else {
            MaterialTheme.colorScheme.primary
        }
    )


    Box(modifier = modifier.padding(all = 12.dp)) {
        Card(
            shape = RoundedCornerShape(cornerRadius),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceVariant
            ),
            border = BorderStroke(
                width = if (isLethal) 2.5.dp else 1.dp,
                color = borderColor
            )
        ) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                if (hasImage) {
                    AsyncImage(
                        modifier = Modifier.fillMaxSize(),
                        model = backgroundProfileData.imageUri,
                        contentDescription = backgroundProfileData.cardName,
                        contentScale = ContentScale.Crop,
                        alignment = Alignment.TopCenter
                    )
                    Box(
                        modifier = Modifier
                            .matchParentSize()
                            .background(
                                Brush.verticalGradient(
                                    colorStops = arrayOf(
                                        0.0f to MaterialTheme.colorScheme.background.copy(alpha = 0.72f),
                                        0.5f to MaterialTheme.colorScheme.background.copy(alpha = 0.48f),
                                        1.0f to MaterialTheme.colorScheme.background.copy(alpha = 0.72f)
                                    )
                                )
                            )
                    )
                } else {
                    backgroundProfileData?.backgroundColor?.let { bgColor ->
                        val tint = Color(bgColor)
                        Box(
                            modifier = Modifier
                                .matchParentSize()
                                .background(
                                    Brush.verticalGradient(
                                        colors = listOf(
                                            tint.copy(alpha = 0.22f),
                                            tint.copy(alpha = 0.08f),
                                            tint.copy(alpha = 0.22f)
                                        )
                                    )
                                )
                        )
                    }
                }

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(
                            horizontal = Dimens.PaddingSmall,
                            vertical = if (isCompact) Dimens.PaddingSmall else Dimens.PaddingMedium
                        ),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = cmdDamage.name,
                        style = if (isCompact) {
                            MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold)
                        } else {
                            MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold)
                        },
                        color = labelColor,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        textAlign = TextAlign.Center
                    )

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth(),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(Dimens.SpacingExtraSmall)
                        ) {
                            IconButton(
                                modifier = Modifier.size(buttonSize),
                                colors = buttonColors,
                                onClick = {
                                    onAction(
                                        BattleGridActions.OnCommanderDamageChanged(
                                            receivingPlayer = playerData,
                                            playerName = cmdDamage.name,
                                            amount = 1
                                        )
                                    )
                                }
                            ) {
                                Icon(
                                    modifier = Modifier.size(iconSize),
                                    contentDescription = stringResource(R.string.commander_damage_increase_cd),
                                    imageVector = Icons.Filled.KeyboardArrowUp
                                )
                            }

                            Text(
                                text = cmdDamage.damage.toString(),
                                style = damageTextStyle,
                                color = valueColor,
                                maxLines = 1,
                                textAlign = TextAlign.Center
                            )

                            IconButton(
                                modifier = Modifier.size(buttonSize),
                                colors = buttonColors,
                                onClick = {
                                    onAction(
                                        BattleGridActions.OnCommanderDamageChanged(
                                            receivingPlayer = playerData,
                                            playerName = cmdDamage.name,
                                            amount = -1
                                        )
                                    )
                                }
                            ) {
                                Icon(
                                    modifier = Modifier.size(iconSize),
                                    contentDescription = stringResource(R.string.commander_damage_decrease_cd),
                                    imageVector = Icons.Filled.KeyboardArrowDown
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun previewPlayerData() = PlayerData(
    backgroundProfile = BackgroundProfileData(),
    name = "Jogador 1",
    playerPosition = PositionEnum.PLAYER_ONE,
    commanderDamageReceived = mutableListOf(
        CommanderDamage(name = "P2", damage = 0),
        CommanderDamage(name = "P3", damage = 10),
        CommanderDamage(name = "P4", damage = 21)
    )
)

@Preview(
    name = "Commander Damage RIGHT (Dark)",
    widthDp = 195,
    heightDp = 420,
    uiMode = Configuration.UI_MODE_NIGHT_YES
)
@Composable
fun PreviewCommanderDamageGridRIGHT() {
    DicelessTheme(darkTheme = true) {
        CommanderDamageGrid(
            playerData = previewPlayerData(),
            rotationEnum = RotationEnum.RIGHT,
            onAction = {}
        )
    }
}

@Preview(
    name = "Commander Damage LEFT (Light)",
    widthDp = 195,
    heightDp = 420,
    uiMode = Configuration.UI_MODE_NIGHT_NO
)
@Composable
fun PreviewCommanderDamageGridLEFT() {
    DicelessTheme(darkTheme = false) {
        CommanderDamageGrid(
            playerData = previewPlayerData(),
            rotationEnum = RotationEnum.LEFT,
            onAction = {}
        )
    }
}

@Preview(
    name = "Commander Damage NONE (Dark)",
    widthDp = 400,
    heightDp = 260,
    uiMode = Configuration.UI_MODE_NIGHT_YES
)
@Composable
fun PreviewCommanderDamageGridNONE() {
    DicelessTheme(darkTheme = true) {
        CommanderDamageGrid(
            playerData = previewPlayerData(),
            rotationEnum = RotationEnum.NONE,
            onAction = {}
        )
    }
}

@Preview(
    name = "Commander Damage INVERTED (Light)",
    widthDp = 400,
    heightDp = 260,
    uiMode = Configuration.UI_MODE_NIGHT_NO
)
@Composable
fun PreviewCommanderDamageGridINVERTED() {
    DicelessTheme(darkTheme = false) {
        CommanderDamageGrid(
            playerData = previewPlayerData(),
            rotationEnum = RotationEnum.INVERTED,
            onAction = {}
        )
    }
}
