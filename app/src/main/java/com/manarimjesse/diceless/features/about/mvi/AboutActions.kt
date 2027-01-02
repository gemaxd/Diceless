package com.manarimjesse.diceless.features.about.mvi

sealed interface AboutActions {
    data class SelectTab(val tabIndex: Int) : AboutActions
}
