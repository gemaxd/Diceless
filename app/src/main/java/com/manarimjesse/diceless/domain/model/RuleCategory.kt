package com.manarimjesse.diceless.domain.model

import kotlinx.serialization.Serializable

@Serializable
data class RuleCategory(
    val title: String,
    val description: String,
    val rules: List<EvergreenRule>
)
