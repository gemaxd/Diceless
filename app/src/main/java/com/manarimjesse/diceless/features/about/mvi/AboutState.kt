package com.manarimjesse.diceless.features.about.mvi

import com.manarimjesse.diceless.domain.model.EvergreenRule

data class AboutState(
    val selectedTab: Int = 0,
    val evergreenRules: List<EvergreenRule> = emptyList()
)
