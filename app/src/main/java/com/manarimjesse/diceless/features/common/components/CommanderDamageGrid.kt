package com.manarimjesse.diceless.features.common.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.manarimjesse.diceless.core.designsystem.text.DiceLessTextStyle.CellLargeValue
import com.manarimjesse.diceless.core.designsystem.text.DiceLessTextStyle.CellValue
import com.manarimjesse.diceless.core.extensions.vertical
import com.manarimjesse.diceless.domain.model.BackgroundProfileData
import com.manarimjesse.diceless.domain.model.CommanderDamage
import com.manarimjesse.diceless.domain.model.PlayerData
import com.manarimjesse.diceless.domain.model.enums.PositionEnum
import com.manarimjesse.diceless.domain.model.enums.RotationEnum
import com.manarimjesse.diceless.features.battlegrid.mvi.BattleGridActions

@Composable
fun CommanderDamageGrid(
    playerData: PlayerData,
    rotationEnum: RotationEnum,
    onAction: (BattleGridActions) -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = "Dano de commander ${playerData.name}",
            modifier = Modifier
                .then(
                    other = when (rotationEnum) {
                        RotationEnum.NONE ->
                            Modifier
                                .padding(top = 45.dp)
                                .rotate(rotationEnum.degrees)
                                .align(Alignment.TopCenter)

                        RotationEnum.INVERTED ->
                            Modifier
                                .padding(bottom = 45.dp)
                                .rotate(rotationEnum.degrees)
                                .align(Alignment.BottomCenter)

                        RotationEnum.RIGHT ->
                            Modifier
                                .padding(end = 10.dp)
                                .rotate(rotationEnum.degrees)
                                .vertical()
                                .align(Alignment.CenterEnd)

                        RotationEnum.LEFT ->
                            Modifier
                                .padding(start = 10.dp)
                                .rotate(rotationEnum.degrees)
                                .vertical()
                                .align(Alignment.CenterStart)
                    }
                ),
            fontSize = if (rotationEnum.isVerticalRotated()) 20.sp else 30.sp
        )

        when (rotationEnum) {
            RotationEnum.NONE, RotationEnum.INVERTED -> {
                Row {
                    playerData.commanderDamageReceived.forEach { cmd ->
                        CommanderDamageControlCell(
                            modifier = Modifier.weight(1f),
                            cmd.backgroundProfile,
                            playerData = playerData,
                            rotationEnum = rotationEnum,
                            cmdDamage = cmd,
                            onAction = onAction
                        )
                    }
                }
            }

            RotationEnum.RIGHT, RotationEnum.LEFT -> {
                Column(
                    modifier = Modifier.then(
                        other = if (rotationEnum == RotationEnum.RIGHT) {
                            Modifier
                                .padding(start = 25.dp, top = 8.dp, bottom = 8.dp)
                                .align(Alignment.CenterStart)
                        } else {
                            Modifier
                                .padding(end = 25.dp, top = 8.dp, bottom = 8.dp)
                                .align(Alignment.CenterEnd)
                        }
                    )
                ) {
                    playerData.commanderDamageReceived.filterNot{ it.name == playerData.name }.forEach { cmd ->
                        CommanderDamageControlCell(
                            modifier = Modifier.weight(1f),
                            cmd.backgroundProfile,
                            playerData = playerData,
                            rotationEnum = rotationEnum,
                            cmdDamage = cmd,
                            onAction = onAction,
                        )
                    }
                }
            }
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
    val iconSize = if (rotationEnum.isVerticalRotated()) 24.dp else 36.dp
    val textSize = if (rotationEnum.isVerticalRotated()) CellValue else CellLargeValue

    Card(
        modifier = modifier
            .then(
                if (rotationEnum.isVerticalRotated()) {
                    Modifier
                        .vertical().fillMaxSize(0.75f)
                } else {
                    Modifier.fillMaxSize(0.5f)
                }
            )
            .rotate(rotationEnum.degrees)
            .padding(vertical = 12.dp, horizontal = 16.dp),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 4.dp
        ),
        shape = RoundedCornerShape(15)
    ) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            backgroundProfileData?.let { bg ->
                if (bg.imageUri.isNotBlank()) {
                    AsyncImage(
                        modifier = Modifier.fillMaxSize(),
                        alpha = 0.5f,
                        model = bg.imageUri,
                        contentDescription = bg.cardName,
                        contentScale = ContentScale.Crop,
                        alignment = Alignment.Center
                    )
                }
            }

            Text(
                text = cmdDamage.damage.toString(),
                style = textSize
            )

            Column(
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                IconButton(
                    modifier = Modifier.then(
                        if (rotationEnum.isVerticalRotated()) {
                            Modifier
                        } else {
                            Modifier.padding(8.dp)
                        }
                    ),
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
                        contentDescription = "raise commander damage",
                        imageVector = Icons.Filled.KeyboardArrowUp,
                    )
                }

                IconButton(
                    modifier = Modifier.then(
                        if (rotationEnum.isVerticalRotated()) {
                            Modifier
                        } else {
                            Modifier.padding(8.dp)
                        }
                    ),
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
                        contentDescription = "lower commander damage",
                        imageVector = Icons.Filled.KeyboardArrowDown,
                    )
                }
            }
        }
    }
}

@Preview
@Composable
fun PreviewCommanderDamageGridRIGHT() {
    val playerData = PlayerData(
        backgroundProfile = BackgroundProfileData(),
        name = "Teste",
        playerPosition = PositionEnum.PLAYER_ONE,
        commanderDamageReceived = mutableListOf(
            CommanderDamage(
                name = "teste",
                damage = 10
            )
        )
    )

    CommanderDamageGrid(
        playerData = playerData,
        rotationEnum = RotationEnum.RIGHT,
        onAction = {}
    )
}

@Preview
@Composable
fun PreviewCommanderDamageGridLEFT() {
    val playerData = PlayerData(
        backgroundProfile = BackgroundProfileData(),
        name = "Teste",
        playerPosition = PositionEnum.PLAYER_ONE,
        commanderDamageReceived = mutableListOf(
            CommanderDamage(
                name = "teste",
                damage = 10
            )
        )
    )

    CommanderDamageGrid(
        playerData = playerData,
        rotationEnum = RotationEnum.LEFT,
        onAction = {}
    )
}

@Preview
@Composable
fun PreviewCommanderDamageGridNONE() {
    val playerData = PlayerData(
        backgroundProfile = BackgroundProfileData(),
        name = "Teste",
        playerPosition = PositionEnum.PLAYER_ONE,
        commanderDamageReceived = mutableListOf(
            CommanderDamage(
                name = "teste",
                damage = 10
            )
        )
    )

    CommanderDamageGrid(
        playerData = playerData,
        rotationEnum = RotationEnum.NONE,
        onAction = {}
    )
}

@Preview
@Composable
fun PreviewCommanderDamageGridINVERTED() {
    val playerData = PlayerData(
            backgroundProfile = BackgroundProfileData(),
            name = "Teste",
            playerPosition = PositionEnum.PLAYER_ONE,
            commanderDamageReceived = mutableListOf(
                CommanderDamage(
                    name = "teste",
                    damage = 10
                )
            )
        )

    CommanderDamageGrid(
        playerData = playerData,
        rotationEnum = RotationEnum.INVERTED,
        onAction = {}
    )
}