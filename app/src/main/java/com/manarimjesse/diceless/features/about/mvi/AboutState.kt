package com.manarimjesse.diceless.features.about.mvi

import com.manarimjesse.diceless.domain.model.RuleCategory

data class AboutState(
    val selectedTab: Int = 0,
    val ruleCategories: List<RuleCategory> = emptyList()
)
