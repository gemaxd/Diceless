package com.manarimjesse.diceless.features.about.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.manarimjesse.diceless.data.repository.EvergreenRulesRepository
import com.manarimjesse.diceless.features.about.mvi.AboutActions
import com.manarimjesse.diceless.features.about.mvi.AboutState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AboutViewModel @Inject constructor(
    private val evergreenRulesRepository: EvergreenRulesRepository
) : ViewModel() {

    private val _state = MutableStateFlow(AboutState())
    val state: StateFlow<AboutState> = _state.asStateFlow()

    init {
        loadEvergreenRules()
    }

    private fun loadEvergreenRules() {
        viewModelScope.launch {
            val rules = evergreenRulesRepository.getEvergreenRules()
            _state.value = _state.value.copy(evergreenRules = rules)
        }
    }

    fun onAction(action: AboutActions) {
        when (action) {
            is AboutActions.SelectTab -> {
                _state.value = _state.value.copy(selectedTab = action.tabIndex)
            }
        }
    }
}
