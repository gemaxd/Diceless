package com.manarimjesse.diceless.features.battlegrid.viewmodel

import android.util.Log
import androidx.lifecycle.viewModelScope
import com.manarimjesse.diceless.core.utils.DefaultPlayers
import com.manarimjesse.diceless.core.utils.prepareCommanderDamage
import com.manarimjesse.diceless.core.viewmodel.BaseViewModel
import com.manarimjesse.diceless.data.repository.SettingsRepository
import com.manarimjesse.diceless.domain.match.reducer.MatchState
import com.manarimjesse.diceless.domain.model.BackgroundProfileData
import com.manarimjesse.diceless.domain.model.CounterData
import com.manarimjesse.diceless.domain.model.LifeChangeEvent
import com.manarimjesse.diceless.domain.model.MatchData
import com.manarimjesse.diceless.domain.model.MatchHistoryChangeSource
import com.manarimjesse.diceless.domain.model.MatchHistoryRegistry
import com.manarimjesse.diceless.domain.model.PendingLifeChange
import com.manarimjesse.diceless.domain.model.PlayerData
import com.manarimjesse.diceless.domain.model.enums.SchemeEnum
import com.manarimjesse.diceless.domain.model.getDefaultCounterData
import com.manarimjesse.diceless.domain.usecase.EndCurrentOpenMatchUseCase
import com.manarimjesse.diceless.domain.usecase.GetAllPlayersUseCase
import com.manarimjesse.diceless.domain.usecase.GetCurrentOpenMatchUseCase
import com.manarimjesse.diceless.domain.usecase.InsertPlayerWithBackgroundUseCase
import com.manarimjesse.diceless.domain.usecase.RegisterMatchHistoryUseCase
import com.manarimjesse.diceless.domain.usecase.RegisterMatchUseCase
import com.manarimjesse.diceless.domain.usecase.UpdateMatchUseCase
import com.manarimjesse.diceless.domain.usecase.UpdatePlayerUseCase
import com.manarimjesse.diceless.domain.usecase.UpdatePlayersUseCase
import com.manarimjesse.diceless.features.battlegrid.mvi.BattleGridActions
import com.manarimjesse.diceless.features.battlegrid.mvi.BattleGridState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class BattleGridViewModel @Inject constructor(
    private val settingsRepository: SettingsRepository,
    private val updatePlayersUseCase: UpdatePlayersUseCase,
    private val updatePlayerUseCase: UpdatePlayerUseCase,
    private val registerMatchHistoryUseCase: RegisterMatchHistoryUseCase,
    private val getAllPlayersUseCase: GetAllPlayersUseCase,
    private val updateMatchUseCase: UpdateMatchUseCase,
    private val endCurrentOpenMatchUseCase: EndCurrentOpenMatchUseCase,
    private val fetchCurrentOpenMatchUseCase: GetCurrentOpenMatchUseCase,
    private val registerMatchUseCase: RegisterMatchUseCase,
    private val insertPlayerWithBackgroundUseCase: InsertPlayerWithBackgroundUseCase
) : BaseViewModel<BattleGridActions, Unit, BattleGridState>() {

    private val _state = MutableStateFlow(BattleGridState())
    val state: StateFlow<BattleGridState> = _state.asStateFlow()

    private val _matchState = MutableStateFlow(MatchState())
    val matchState: StateFlow<MatchState> = _matchState.asStateFlow()

    private val lifeChangeEvents = MutableSharedFlow<LifeChangeEvent>(extraBufferCapacity = 100)
    private val pendingLifeChanges = mutableMapOf<String, PendingLifeChange>()
    private var lifeObserverStarted = false
    private var isInitialized = false

    override val initialState: BattleGridState
        get() = BattleGridState()

    init {
        startLifeObserver()
    }

    override fun onAction(action: BattleGridActions) {
        when (action) {
            BattleGridActions.OnInit -> {
                onInitData()
            }

            is BattleGridActions.OnLifeIncreased -> {
                onLifeChange(player = action.player, amount = 1)
            }

            is BattleGridActions.OnLifeDecreased -> {
                onLifeChange(player = action.player, amount = -1)
            }

            is BattleGridActions.OnCounterSelected -> {
                selectCounter(action.player, action.counter)
            }

            is BattleGridActions.OnCounterToggled -> {
                toggleCounterState(action.player, action.counter)
            }

            is BattleGridActions.OnCounterIncrement -> {
                updateCounterValue(
                    player = action.player,
                    counterToToggle = action.counter,
                    updateValue = 1
                )
            }

            is BattleGridActions.OnCounterDecrement -> {
                updateCounterValue(
                    player = action.player,
                    counterToToggle = action.counter,
                    updateValue = -1
                )
            }

            is BattleGridActions.OnCommanderDamageChanged -> {
                if (!state.value.allowSelfCommanderDamage &&
                    action.receivingPlayer.name == action.playerName
                ) {
                    return
                }
                onCommanderDamageChange(
                    receivingPlayer = action.receivingPlayer,
                    playerName = action.playerName,
                    amount = action.amount
                )
            }

            BattleGridActions.OnRestart -> {
                restartMatch()
            }

            is BattleGridActions.OnStartingLifeChanged -> {
                updateStartingLife(action.life)
            }

            is BattleGridActions.OnAllowSelfCommanderDamageChanged -> {
                updateAllowSelfCommanderDamage(action.enabled)
            }

            is BattleGridActions.OnLinkCommanderDamageToLifeChanged -> {
                updateLinkCommanderDamageToLife(action.enabled)
            }

            is BattleGridActions.ToggleMonarchCounter -> {
                _matchState.value = _matchState.value.copy(
                    showMonarchSymbol = !_matchState.value.showMonarchSymbol
                )
            }

            is BattleGridActions.OnUpdateScheme -> {
                updateGameScheme(action.schemeEnum)
            }

            is BattleGridActions.OnBackgroundSelected -> {
                updatePlayerBackground(action.player, action.card)
            }
        }
    }

    // ---------------------------------------------------------------------------------------------
    // Initial Load & Settings
    // ---------------------------------------------------------------------------------------------

    private fun onInitData() {
        if (isInitialized) {
            Log.d(
                "BACKGROUND_DEBUG",
                "ON_INIT: ViewModel já inicializado. Ignorando nova inicialização."
            )
            return
        }

        isInitialized = true

        Log.d("BACKGROUND_DEBUG", "ON_INIT: primeira inicialização")
        loadSettingsFromPrefs()
        viewModelScope.launch {
            var players = getAllPlayersUseCase()

            Log.d(
                "BACKGROUND_DEBUG",
                "ON_INIT: jogadores carregados = ${
                    players.map { "${it.playerPosition}:${it.backgroundProfile?.cardName}" }
                }"
            )

            if (players.isEmpty()) {
                players = DefaultPlayers.create()
                for (p in players) {
                    insertPlayerWithBackgroundUseCase(p, p.backgroundProfile ?: BackgroundProfileData())
                }
            }
            _matchState.value = _matchState.value.copy(players = players)

            val currentOpenMatch = fetchCurrentOpenMatchUseCase()

            Log.d(
                "BACKGROUND_DEBUG",
                "ON_INIT: partida do banco = ${
                    currentOpenMatch?.players?.map {
                        "${it.playerPosition}:${it.backgroundProfile?.cardName}"
                    }
                }"
            )

            if (currentOpenMatch == null || currentOpenMatch.players.isEmpty()) {
                registerNewMatch(players)
            } else {
                val currentMatch = _matchState.value.matchData.copy(
                    id = currentOpenMatch.id,
                    players = currentOpenMatch.players,
                    gameScheme = currentOpenMatch.gameScheme,
                    createdAt = currentOpenMatch.createdAt,
                    startingLife = currentOpenMatch.startingLife
                )
                Log.d("BACKGROUND_DEBUG", "ON_INIT: publicando partida do banco")
                _matchState.value = _matchState.value.copy(
                    selectedStartingLife = currentOpenMatch.startingLife,
                    matchData = currentMatch
                )
            }
        }
    }

    private fun registerNewMatch(availablePlayers: List<PlayerData> = _matchState.value.players) {
        viewModelScope.launch {
            val currentMatchData = _matchState.value.matchData
            val startingLife = settingsRepository.getStartingLife()
            val playersList = availablePlayers.take(
                currentMatchData.gameScheme.schemeEnum.numbersOfPlayers
            ).ifEmpty { DefaultPlayers.create().take(currentMatchData.gameScheme.schemeEnum.numbersOfPlayers) }

            val resetPlayers = playersList.map { player ->
                player.copy(
                    life = startingLife,
                    baseLife = startingLife,
                    counters = getDefaultCounterData(),
                    commanderDamageReceived = prepareCommanderDamage(
                        player = player,
                        players = playersList,
                        numberOfPlayers = playersList.size
                    )
                )
            }

            val newMatchData = MatchData(
                players = resetPlayers,
                startingLife = startingLife,
                gameScheme = currentMatchData.gameScheme,
                createdAt = System.currentTimeMillis()
            )

            val currentMatchId = registerMatchUseCase(newMatchData)
            val updatedMatch = newMatchData.copy(id = currentMatchId)
            _matchState.value = _matchState.value.copy(
                selectedStartingLife = startingLife,
                players = availablePlayers,
                matchData = updatedMatch
            )
        }
    }

    private fun loadSettingsFromPrefs() {
        viewModelScope.launch {
            val startingLife = settingsRepository.getStartingLife()
            val allowSelf = settingsRepository.getAllowSelfCommanderDamage()
            val linkDamage = settingsRepository.getLinkCommanderDamageToLife()

            _state.value = _state.value.copy(
                selectedStartingLife = startingLife,
                allowSelfCommanderDamage = allowSelf,
                linkCommanderDamageToLife = linkDamage
            )
            _matchState.value = _matchState.value.copy(
                selectedStartingLife = startingLife,
                allowSelfCommanderDamage = allowSelf,
                linkCommanderDamageToLife = linkDamage
            )
        }
    }

    private fun updateStartingLife(life: Int) {
        viewModelScope.launch {
            val newLife = life.coerceAtLeast(1)
            settingsRepository.saveStartingLife(newLife)

            val updatedMatch = _matchState.value.matchData.copy(startingLife = newLife)
            updateMatchUseCase(updatedMatch)

            _state.value = _state.value.copy(selectedStartingLife = newLife)
            _matchState.value = _matchState.value.copy(
                selectedStartingLife = newLife,
                matchData = updatedMatch
            )

            _state.value.totalPlayers.forEach {
                updatePlayerUseCase(it.copy(baseLife = newLife))
            }
        }
    }

    private fun updateAllowSelfCommanderDamage(enabled: Boolean) {
        viewModelScope.launch {
            settingsRepository.saveAllowSelfCommanderDamage(enabled)
            _state.value = _state.value.copy(allowSelfCommanderDamage = enabled)
            _matchState.value = _matchState.value.copy(allowSelfCommanderDamage = enabled)
        }
    }

    private fun updateLinkCommanderDamageToLife(enabled: Boolean) {
        viewModelScope.launch {
            settingsRepository.saveLinkCommanderDamageToLife(enabled)
            _state.value = _state.value.copy(linkCommanderDamageToLife = enabled)
            _matchState.value = _matchState.value.copy(linkCommanderDamageToLife = enabled)
        }
    }

    // ---------------------------------------------------------------------------------------------
    // Game Logic
    // ---------------------------------------------------------------------------------------------

    private fun restartMatch() {
        viewModelScope.launch {
            val currentState = _matchState.value
            val startingLife = settingsRepository.getStartingLife()

            val updatedPlayers = currentState.players.map { player ->
                player.copy(
                    life = startingLife,
                    baseLife = startingLife,
                    counters = getDefaultCounterData(),
                    commanderDamageReceived = prepareCommanderDamage(
                        player = player,
                        players = currentState.players,
                        numberOfPlayers = currentState.scheme?.numbersOfPlayers ?: SchemeEnum.SOLO.numbersOfPlayers
                    )
                )
            }

            updatePlayersUseCase(updatedPlayers)

            endCurrentOpenMatchUseCase(
                matchId = currentState.matchData.id,
                finishedAt = System.currentTimeMillis()
            )

            _matchState.value = currentState.copy(
                selectedStartingLife = startingLife,
                players = updatedPlayers,
                winnerId = null
            )

            val currentOpenMatch = fetchCurrentOpenMatchUseCase()
            if (currentOpenMatch == null) {
                registerNewMatch()
            } else {
                val currentMatch = currentState.matchData.copy(
                    id = currentOpenMatch.id,
                    players = currentOpenMatch.players,
                    gameScheme = currentOpenMatch.gameScheme,
                    createdAt = currentOpenMatch.createdAt,
                    startingLife = startingLife
                )
                updateMatchUseCase(currentMatch)
                _matchState.value = _matchState.value.copy(
                    selectedStartingLife = startingLife,
                    matchData = currentMatch
                )
            }
        }
    }

    private fun updatePlayerBackground(player: PlayerData, card: BackgroundProfileData) {
        Log.d(
            "BACKGROUND_DEBUG",
            "Atualizando: player=${player.name}, " +
                    "position=${player.playerPosition}, " +
                    "card=${card.cardName}, uri=${card.imageUri}"
        )

        val currentState = _matchState.value
        val numberOfPlayers = currentState.matchData.gameScheme.schemeEnum.numbersOfPlayers

        var currentPlayers = currentState.matchData.players
        if (currentPlayers.isEmpty()) {
            currentPlayers = currentState.players.take(numberOfPlayers)
        }

        val baseUpdatedPlayers = currentPlayers.map {
            if (it.playerPosition == player.playerPosition || it.name == player.name) {
                it.copy(backgroundProfile = card)
            } else {
                it
            }
        }

        val updatedPlayers = baseUpdatedPlayers.map { p ->
            p.copy(
                commanderDamageReceived = prepareCommanderDamage(
                    player = p,
                    players = baseUpdatedPlayers,
                    numberOfPlayers = numberOfPlayers
                )
            )
        }

        val updatedReferencePlayers = currentState.players.map {
            if (it.playerPosition == player.playerPosition || it.name == player.name) {
                it.copy(backgroundProfile = card)
            } else {
                it
            }
        }

        val updatedReferencePlayer = updatedReferencePlayers.firstOrNull {
            player.playerPosition.name == it.playerPosition.name || player.name == it.name
        } ?: player.copy(backgroundProfile = card)

        val updatedMatch = currentState.matchData.copy(players = updatedPlayers)

        // 1. Update UI state immediately for real-time rendering
        _matchState.value = currentState.copy(
            matchData = updatedMatch,
            players = updatedReferencePlayers
        )

        Log.d(
            "BACKGROUND_DEBUG",
            "Estado atualizado: ${
                _matchState.value.matchData.players.map {
                    "${it.playerPosition}: ${it.backgroundProfile?.cardName}"
                }
            }"
        )

        // 2. Persist to database in background
        viewModelScope.launch {
            Log.d("BACKGROUND_DEBUG", "PERSIST: iniciando ${card.cardName}")
            insertPlayerWithBackgroundUseCase(updatedReferencePlayer, card)
            updateMatchUseCase(updatedMatch)
            Log.d("BACKGROUND_DEBUG", "PERSIST: concluída ${card.cardName}")
        }
    }

    private fun updateGameScheme(schemeEnum: SchemeEnum) {
        viewModelScope.launch {
            val currentState = _matchState.value
            val gameScheme = currentState.matchData.gameScheme.copy(
                schemeEnum = schemeEnum,
                schemeName = schemeEnum.name
            )

            val playersList = currentState.players.take(gameScheme.schemeEnum.numbersOfPlayers)
            val resetPlayers = playersList.map { player ->
                player.copy(
                    life = currentState.matchData.startingLife,
                    baseLife = currentState.matchData.startingLife,
                    counters = getDefaultCounterData(),
                    commanderDamageReceived = prepareCommanderDamage(
                        player = player,
                        players = playersList,
                        numberOfPlayers = playersList.size
                    )
                )
            }

            val updatedMatch = currentState.matchData.copy(
                players = resetPlayers,
                gameScheme = gameScheme
            )

            updateMatchUseCase(updatedMatch)
            _state.value = _state.value.copy(selectedScheme = schemeEnum)
            _matchState.value = currentState.copy(matchData = updatedMatch)

            restartMatch()
        }
    }

    fun onLifeChange(player: PlayerData, amount: Int) {
        viewModelScope.launch {
            lifeChangeEvents.emit(LifeChangeEvent(player = player, delta = amount))

            val currentMatch = _matchState.value.matchData
            val updatedPlayers = currentMatch.players.map { p ->
                if (p.playerPosition.name == player.playerPosition.name) {
                    p.copy(life = p.life + amount)
                } else {
                    p
                }
            }

            val updatedMatch = currentMatch.copy(players = updatedPlayers)
            updateMatchUseCase(updatedMatch)

            val winnerId = checkMatchEnd(updatedPlayers)
            _matchState.value = _matchState.value.copy(
                matchData = updatedMatch,
                winnerId = winnerId
            )
        }
    }

    private fun toggleCounterState(player: PlayerData, counterToToggle: CounterData) {
        viewModelScope.launch {
            val currentState = _matchState.value
            val updatedPlayers = currentState.matchData.players.map { p ->
                if (p.playerPosition == player.playerPosition) {
                    val updatedCounters = p.counters.map { c ->
                        if (c.id == counterToToggle.id) {
                            c.toggleValue?.let { toggleValue ->
                                c.copy(toggleValue = !toggleValue)
                            } ?: c
                        } else {
                            c
                        }
                    }
                    updatePlayerUseCase(p.copy(counters = updatedCounters))
                    p.copy(counters = updatedCounters)
                } else {
                    p
                }
            }

            val updatedMatch = currentState.matchData.copy(players = updatedPlayers)
            updateMatchUseCase(updatedMatch)
            _matchState.value = currentState.copy(matchData = updatedMatch)
            _state.value = _state.value.copy(activePlayers = updatedPlayers)
        }
    }

    private fun selectCounter(player: PlayerData, counterToToggle: CounterData) {
        viewModelScope.launch {
            val currentState = _matchState.value
            val updatedPlayers = currentState.matchData.players.map { p ->
                if (p.playerPosition == player.playerPosition) {
                    val updatedCounters = p.counters.map { c ->
                        if (c.id == counterToToggle.id) {
                            c.copy(isSelected = !c.isSelected)
                        } else {
                            c
                        }
                    }
                    p.copy(counters = updatedCounters)
                } else {
                    p
                }
            }

            val updatedMatch = currentState.matchData.copy(players = updatedPlayers)
            updateMatchUseCase(updatedMatch)
            _matchState.value = currentState.copy(matchData = updatedMatch)
        }
    }

    private fun updateCounterValue(
        player: PlayerData,
        counterToToggle: CounterData,
        updateValue: Int
    ) {
        viewModelScope.launch {
            val currentState = _matchState.value
            val updatedPlayers = currentState.matchData.players.map { p ->
                if (p.playerPosition == player.playerPosition) {
                    val updatedCounters = p.counters.map { c ->
                        if (c.id == counterToToggle.id) {
                            c.value?.let { value ->
                                c.copy(value = value + updateValue)
                            } ?: c
                        } else {
                            c
                        }
                    }
                    p.copy(counters = updatedCounters)
                } else {
                    p
                }
            }

            val updatedMatch = currentState.matchData.copy(players = updatedPlayers)
            updateMatchUseCase(updatedMatch)
            _matchState.value = currentState.copy(matchData = updatedMatch)
        }
    }

    private fun onCommanderDamageChange(
        receivingPlayer: PlayerData,
        playerName: String,
        amount: Int
    ) {
        viewModelScope.launch {
            val currentState = _matchState.value
            val updatedPlayers = currentState.matchData.players.map { player ->
                if (player.name == receivingPlayer.name) {
                    player.copy(
                        commanderDamageReceived = player.commanderDamageReceived.map { damageEntry ->
                            if (damageEntry.name == playerName) {
                                damageEntry.copy(
                                    damage = maxOf(0, damageEntry.damage + amount)
                                )
                            } else {
                                damageEntry
                            }
                        }.toMutableList()
                    )
                } else {
                    player
                }
            }

            val updatedMatch = currentState.matchData.copy(players = updatedPlayers)
            updateMatchUseCase(updatedMatch)

            val winnerId = checkMatchEnd(updatedPlayers)
            _matchState.value = currentState.copy(
                matchData = updatedMatch,
                winnerId = winnerId
            )
        }
    }

    private fun checkMatchEnd(players: List<PlayerData>): String? {
        if (players.size > 1) {
            val alive = players.filter { it.life > 0 }
            return if (alive.size == 1) alive.first().playerPosition.name else null
        }
        return null
    }

    // ---------------------------------------------------------------------------------------------
    // Match History Debounce Observer
    // ---------------------------------------------------------------------------------------------

    @OptIn(FlowPreview::class)
    private fun startLifeObserver() {
        if (lifeObserverStarted) return
        lifeObserverStarted = true

        viewModelScope.launch {
            lifeChangeEvents
                .onEach { accumulateLifeChange(it) }
                .debounce(700)
                .collect {
                    flushLifeChangesToHistory()
                }
        }
    }

    private fun accumulateLifeChange(event: LifeChangeEvent) {
        val playerKey = event.player.playerPosition.name
        val current = pendingLifeChanges[playerKey]

        if (current == null) {
            pendingLifeChanges[playerKey] = PendingLifeChange(
                totalDelta = event.delta,
                lifeBefore = event.player.life,
                lifeAfter = event.player.life + event.delta
            )
        } else {
            pendingLifeChanges[playerKey] = current.copy(
                totalDelta = current.totalDelta + event.delta,
                lifeAfter = current.lifeAfter + event.delta
            )
        }
    }

    private fun flushLifeChangesToHistory() {
        pendingLifeChanges.forEach { (playerId, change) ->
            if (change.totalDelta == 0) return@forEach

            viewModelScope.launch {
                registerMatchHistoryUseCase(
                    MatchHistoryRegistry(
                        matchId = _matchState.value.matchData.id,
                        playerId = playerId,
                        delta = change.totalDelta,
                        lifeBefore = change.lifeBefore,
                        lifeAfter = change.lifeAfter,
                        timestamp = System.currentTimeMillis(),
                        source = if (change.totalDelta > 0)
                            MatchHistoryChangeSource.HEAL
                        else
                            MatchHistoryChangeSource.DAMAGE
                    )
                )
            }
        }
        pendingLifeChanges.clear()
    }

    override fun onCleared() {
        super.onCleared()
        flushLifeChangesToHistory()
    }
}
