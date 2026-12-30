package com.manarimjesse.diceless.features.startarea.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.manarimjesse.diceless.core.utils.DefaultGameScheme
import com.manarimjesse.diceless.core.utils.DefaultPlayers
import com.manarimjesse.diceless.data.repository.SettingsRepository
import com.manarimjesse.diceless.domain.model.MatchData
import com.manarimjesse.diceless.domain.usecase.EndCurrentOpenMatchUseCase
import com.manarimjesse.diceless.domain.usecase.GetCurrentOpenMatchUseCase
import com.manarimjesse.diceless.domain.usecase.GetAllPlayersUseCase
import com.manarimjesse.diceless.domain.usecase.RegisterMatchUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class StartingAreaViewModel @Inject constructor(
    private val getCurrentOpenMatchUseCase: GetCurrentOpenMatchUseCase,
    private val endCurrentOpenMatchUseCase: EndCurrentOpenMatchUseCase,
    private val registerMatchUseCase: RegisterMatchUseCase,
    private val getAllPlayersUseCase: GetAllPlayersUseCase,
    private val settingsRepository: SettingsRepository
): ViewModel() {

    fun startNewGame(onReady: () -> Unit) {
        viewModelScope.launch {
            val currentOpenMatch = getCurrentOpenMatchUseCase()
            if (currentOpenMatch != null) {
                endCurrentOpenMatchUseCase(
                    matchId = currentOpenMatch.id,
                    finishedAt = System.currentTimeMillis()
                )
            }

            val startingLife = settingsRepository.getStartingLife()

            var players = getAllPlayersUseCase()
            if (players.isEmpty()) {
                players = DefaultPlayers.create()
            }

            val scheme = DefaultGameScheme.create()
            val soloPlayers = players.take(scheme.schemeEnum.numbersOfPlayers).map { player ->
                player.copy(
                    life = startingLife,
                    baseLife = startingLife
                )
            }

            val newMatch = MatchData(
                players = soloPlayers,
                startingLife = startingLife,
                gameScheme = scheme,
                createdAt = System.currentTimeMillis()
            )
            registerMatchUseCase(newMatch)

            onReady()
        }
    }
}
