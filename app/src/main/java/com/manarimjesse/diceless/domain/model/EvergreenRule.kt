package com.manarimjesse.diceless.domain.model

import kotlinx.serialization.Serializable

@Serializable
data class EvergreenRule(
    val keyword: String,
    val explanation: String
)
