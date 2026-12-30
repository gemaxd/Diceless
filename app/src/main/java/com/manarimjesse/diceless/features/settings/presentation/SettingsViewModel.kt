package com.manarimjesse.diceless.features.settings.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.manarimjesse.diceless.data.repository.SettingsRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class SettingsState(
    val startingLife: Int = 40,
    val linkCommanderDamageToLife: Boolean = false,
    val allowSelfCommanderDamage: Boolean = false
)

sealed interface SettingsActions {
    data class OnStartingLifeChanged(val life: Int) : SettingsActions
    data class OnLinkCommanderDamageToLifeChanged(val enabled: Boolean) : SettingsActions
    data class OnAllowSelfCommanderDamageChanged(val enabled: Boolean) : SettingsActions
}

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val settingsRepository: SettingsRepository
) : ViewModel() {

    private val _state = MutableStateFlow(SettingsState())
    val state: StateFlow<SettingsState> = _state.asStateFlow()

    init {
        loadSettings()
    }

    private fun loadSettings() {
        viewModelScope.launch {
            val startingLife = settingsRepository.getStartingLife()
            val linkDamage = settingsRepository.getLinkCommanderDamageToLife()
            val allowSelf = settingsRepository.getAllowSelfCommanderDamage()

            _state.value = SettingsState(
                startingLife = startingLife,
                linkCommanderDamageToLife = linkDamage,
                allowSelfCommanderDamage = allowSelf
            )
        }
    }

    fun onAction(action: SettingsActions) {
        when (action) {
            is SettingsActions.OnStartingLifeChanged -> {
                viewModelScope.launch {
                    settingsRepository.saveStartingLife(action.life)
                    _state.update { it.copy(startingLife = action.life) }
                }
            }
            is SettingsActions.OnLinkCommanderDamageToLifeChanged -> {
                viewModelScope.launch {
                    settingsRepository.saveLinkCommanderDamageToLife(action.enabled)
                    _state.update { it.copy(linkCommanderDamageToLife = action.enabled) }
                }
            }
            is SettingsActions.OnAllowSelfCommanderDamageChanged -> {
                viewModelScope.launch {
                    settingsRepository.saveAllowSelfCommanderDamage(action.enabled)
                    _state.update { it.copy(allowSelfCommanderDamage = action.enabled) }
                }
            }
        }
    }
}
