package com.manarimjesse.diceless.features.search.viewmodel

import androidx.lifecycle.viewModelScope
import com.manarimjesse.diceless.core.extensions.removeSpecialCharacters
import com.manarimjesse.diceless.core.viewmodel.BaseViewModel
import com.manarimjesse.diceless.domain.model.PlayerData
import com.manarimjesse.diceless.domain.model.ScryfallCard
import com.manarimjesse.diceless.domain.model.toBackgroundProfile
import com.manarimjesse.diceless.domain.usecase.InsertPlayerWithBackgroundUseCase
import com.manarimjesse.diceless.domain.usecase.SearchForAllPrintsUseCase
import com.manarimjesse.diceless.domain.usecase.SearchForCardsUseCase
import com.manarimjesse.diceless.features.search.mvi.ProfileImageSearchActions
import com.manarimjesse.diceless.features.search.mvi.ProfileImageSearchListState
import com.manarimjesse.diceless.features.search.mvi.ProfileImageSearchListStatus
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
) : BaseViewModel<ProfileImageSearchActions, Unit, ProfileImageSearchListState>() {
    override val initialState: ProfileImageSearchListState
        get() = ProfileImageSearchListState()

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

    private var searchJob: Job? = null

    fun profileSave(player: PlayerData, backgroundProfile: ScryfallCard){
        viewModelScope.launch {
            insertPlayerWithBackground(player, backgroundProfile.toBackgroundProfile())
        }
    }

    fun querySearchForCards(query: String) {
        val q = query.trim().removeSpecialCharacters()
        if (q.isBlank()) {
            searchJob?.cancel()
            updateUiState {
                uiState.value.copy(
                    listStatus = ProfileImageSearchListStatus.Idle,
                    cards = emptyList(),
                    message = null,
                    isFocusedSearch = false
                )
            }
            return
        }

        searchJob?.cancel()
        searchJob = viewModelScope.launch {
            delay(400)
            updateUiState {
                uiState.value.copy(
                    listStatus = ProfileImageSearchListStatus.Loading,
                    cards = emptyList(),
                    message = null,
                    isFocusedSearch = false
                )
            }
            val result = searchCardUseCase.invoke(q)
            result.fold(
                onSuccess = {
                    updateUiState {
                        uiState.value.copy(
                            listStatus = ProfileImageSearchListStatus.Success,
                            cards = it,
                            message = null,
                            isFocusedSearch = false
                        )
                    }
                },
                onFailure = {
                    updateUiState {
                        uiState.value.copy(
                            listStatus = ProfileImageSearchListStatus.Error,
                            cards = emptyList(),
                            message = it.message ?: "Erro"
                        )
                    }
                }
            )
        }
    }

    fun searchForAllPrints(printsSearchUri: String){
        viewModelScope.launch {
            val result = searchForAllPrintsUseCase.invoke(printsSearchUri)
            result.fold(
                onSuccess = {
                    updateUiState {
                        uiState.value.copy(
                            listStatus = ProfileImageSearchListStatus.Success,
                            cards = it,
                            message = null,
                            isFocusedSearch = true
                        )
                    }
                },
                onFailure = {
                    updateUiState {
                        uiState.value.copy(
                            listStatus = ProfileImageSearchListStatus.Error,
                            cards = emptyList(),
                            message = it.message ?: "Erro"
                        )
                    }
                }
            )
        }
    }
}