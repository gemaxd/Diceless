package com.manarimjesse.diceless.data.repository

import android.content.Context
import com.manarimjesse.diceless.domain.model.EvergreenRule
import com.manarimjesse.diceless.domain.model.RuleCategory
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.serialization.json.Json
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class EvergreenRulesRepository @Inject constructor(
    @ApplicationContext private val context: Context
) {
    fun getRuleCategories(): List<RuleCategory> {
        val files = listOf(
            Triple("rules/evergreen.json", "Evergreen", "Mecânicas fundamentais que aparecem em quase todas as coleções de Magic."),
            Triple("rules/ability_words.json", "Ability Words (Palavras de Habilidade)", "Rótulos em itálico sem significado próprio nas regras, que agrupam habilidades com condições semelhantes."),
            Triple("rules/deciduous.json", "Deciduous (Decíduas / Sazonais)", "Mecânicas que não aparecem em toda coleção principal, mas retornam com certa frequência quando o ambiente pede."),
            Triple("rules/set_block.json", "Set / Block / Expansion Keywords", "Palavras-chave criadas para a identidade mecânica de edições ou blocos específicos."),
            Triple("rules/format_specific.json", "Format-Specific Keywords", "Habilidades exclusivas de produtos e formatos especiais, como Commander.")
        )

        return files.mapNotNull { (fileName, title, description) ->
            try {
                val jsonString = context.assets.open(fileName).bufferedReader().use { it.readText() }
                val rules: List<EvergreenRule> = Json.decodeFromString(jsonString)
                RuleCategory(title = title, description = description, rules = rules)
            } catch (e: Exception) {
                null
            }
        }
    }
}
