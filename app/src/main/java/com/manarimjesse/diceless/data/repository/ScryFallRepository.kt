package com.manarimjesse.diceless.data.repository

import android.util.Log
import com.manarimjesse.diceless.data.datasource.remote.api.ScryfallApi
import com.manarimjesse.diceless.domain.model.ScryfallCard
import com.manarimjesse.diceless.domain.repository.ScryfallRepository
import retrofit2.HttpException
import java.net.URLEncoder
import javax.inject.Inject

class ScryfallRepositoryImpl @Inject constructor(
    private val api: ScryfallApi
): ScryfallRepository {
    private val cache = mutableMapOf<String, List<ScryfallCard>>()

    override suspend fun searchCards(query: String): Result<List<ScryfallCard>> {
        val q = query.trim()
        if (q.isBlank()) return Result.failure(IllegalArgumentException("Digite algo"))

        cache[q]?.let { return Result.success(it) }

        return try {
            val encoded = URLEncoder.encode(q, "UTF-8")
            Log.d("SCRYFALL_REPO", "searchCards query: $q (encoded: $encoded)")
            val response = api.searchCards(encoded)
            Log.d("SCRYFALL_REPO", "searchCards success: received ${response.data.size} cards")
            response.data.forEachIndexed { index, card ->
                Log.d("SCRYFALL_REPO", "Card[$index]: ${card.name}, imageUris: ${card.imageUris}, faces: ${card.cardFaces?.size}")
            }

            if (response.data.isEmpty()) {
                return Result.failure(Exception("Nenhum card encontrado"))
            }

            cache[q] = response.data
            Result.success(response.data)

        } catch (e: HttpException) {
            val errorBody = e.response()?.errorBody()?.string()
            Log.e("SCRYFALL_REPO", "HttpException code: ${e.code()}, error: $errorBody", e)
            if (e.code() == 400 || e.code() == 404) {
                Result.failure(Exception("Nenhum resultado para '$q'"))
            } else {
                Result.failure(e)
            }
        } catch (e: Exception) {
            Log.e("SCRYFALL_REPO", "Exception during searchCards", e)
            Result.failure(e)
        }
    }

    override suspend fun searchForAllPrints(printsSearchUri: String): Result<List<ScryfallCard>> {
        return try {
            val response = api.getPrints(printsSearchUri)

            if (response.data.isEmpty()) {
                return Result.failure(Exception("Nenhum card encontrado"))
            }

            Result.success(response.data)

        } catch (e: HttpException) {
            if (e.code() == 400 || e.code() == 404) {
                Result.failure(Exception("Nenhum resultado"))
            } else {
                Result.failure(e)
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}