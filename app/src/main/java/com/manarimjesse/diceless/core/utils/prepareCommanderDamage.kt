package com.manarimjesse.diceless.core.utils

import com.manarimjesse.diceless.domain.model.CommanderDamage
import com.manarimjesse.diceless.domain.model.PlayerData

fun prepareCommanderDamage(
    player: PlayerData,
    players: List<PlayerData>,
    numberOfPlayers: Int
): MutableList<CommanderDamage> {
    val opponents = players.take(numberOfPlayers).filter { it.name != player.name }
    val existingDamageMap = player.commanderDamageReceived.associateBy { it.name }

    return opponents.map { opponent ->
        val existingDamage = existingDamageMap[opponent.name]?.damage ?: 0
        CommanderDamage(
            name = opponent.name,
            damage = existingDamage,
            backgroundProfile = opponent.backgroundProfile
        )
    }.toMutableList()
}
