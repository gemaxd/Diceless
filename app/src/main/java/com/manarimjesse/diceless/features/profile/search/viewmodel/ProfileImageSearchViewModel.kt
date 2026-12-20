package com.manarimjesse.diceless.features.profile.search.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.viewModelScope
import com.manarimjesse.diceless.core.viewmodel.BaseViewModel
import com.manarimjesse.diceless.domain.model.PlayerData
import com.manarimjesse.diceless.domain.model.ScryfallCard
import com.manarimjesse.diceless.domain.model.toBackgroundProfile
import com.manarimjesse.diceless.domain.usecase.InsertPlayerWithBackgroundUseCase
import com.manarimjesse.diceless.domain.usecase.SearchForAllPrintsUseCase
import com.manarimjesse.diceless.domain.usecase.SearchForCardsUseCase
import com.manarimjesse.diceless.features.profile.search.mvi.ProfileImageSearchListState
import com.manarimjesse.diceless.features.profile.search.mvi.ProfileImageSearchActions
import com.manarimjesse.diceless.features.profile.search.mvi.ProfileImageSearchState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ProfileImageSearchViewModel @Inject constructor(
    private val searchForAllPrintsUseCase: SearchForAllPrintsUseCase,
    private val searchCardUseCase: SearchForCardsUseCase,
    private val insertPlayerWithBackground: InsertPlayerWithBackgroundUseCase
) : BaseViewModel<ProfileImageSearchActions, Unit, ProfileImageSearchState>() {
    override val initialState: ProfileImageSearchState
        get() = ProfileImageSearchState()

    override fun onAction(action: ProfileImageSearchActions) {
        when (action) {
            is ProfileImageSearchActions.OnImageSelect -> {
                profileSave(action.playerData, action.backgroundProfile)
            }
            is ProfileImageSearchActions.OnSearchQueryChanged -> {
                querySearchForCards(action.query)
            }
            is ProfileImageSearchActions.OnLoadAllPrints -> {
                searchForAllPrints(action.printsSearchUri)
            }
        }

    }

    var state by mutableStateOf<ProfileImageSearchListState>(ProfileImageSearchListState.Idle)
        private set

    private var searchJob: Job? = null

    fun profileSave(player: PlayerData, backgroundProfile: ScryfallCard){
        viewModelScope.launch {
            insertPlayerWithBackground(player, backgroundProfile.toBackgroundProfile())
        }
    }

    fun querySearchForCards(query: String) {
        val q = query.trim()
        if (q.isBlank()) {
            searchJob?.cancel()
            state = ProfileImageSearchListState.Idle
            return
        }

        searchJob?.cancel()
        searchJob = viewModelScope.launch {
            delay(400) // Debounce search to prevent rapid requests per keystroke
            state = ProfileImageSearchListState.Loading
            val result = searchCardUseCase.invoke(q)
            state = result.fold(
                onSuccess = { ProfileImageSearchListState.Success(it) },
                onFailure = { ProfileImageSearchListState.Error(it.message ?: "Erro") }
            )
        }
    }

    fun searchForAllPrints(printsSearchUri: String){
        viewModelScope.launch {
            val result = searchForAllPrintsUseCase.invoke(printsSearchUri)
            state = result.fold(
                onSuccess = { ProfileImageSearchListState.Success(it) },
                onFailure = { ProfileImageSearchListState.Error(it.message ?: "Erro") }
            )
        }
    }
}