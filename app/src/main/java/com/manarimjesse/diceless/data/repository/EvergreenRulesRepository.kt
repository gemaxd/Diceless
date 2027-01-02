package com.manarimjesse.diceless.data.repository

import android.content.Context
import com.manarimjesse.diceless.domain.model.EvergreenRule
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.serialization.json.Json
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class EvergreenRulesRepository @Inject constructor(
    @ApplicationContext private val context: Context
) {
    fun getEvergreenRules(): List<EvergreenRule> {
        return try {
            val jsonString = context.assets.open("evergreen_rules.json").bufferedReader().use { it.readText() }
            Json.decodeFromString(jsonString)
        } catch (e: Exception) {
            emptyList()
        }
    }
}
