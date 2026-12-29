package com.manarimjesse.diceless.features.search.mvi

import com.manarimjesse.diceless.domain.model.ScryfallCard

data class ProfileImageSearchListState (
    val listStatus: ProfileImageSearchListStatus = ProfileImageSearchListStatus.Idle,
    val cards: List<ScryfallCard> = emptyList(),
    val message: String? = null,
    val isFocusedSearch: Boolean = false
)

enum class ProfileImageSearchListStatus {
    Idle,
    Loading,
    Success,
    Error;
}