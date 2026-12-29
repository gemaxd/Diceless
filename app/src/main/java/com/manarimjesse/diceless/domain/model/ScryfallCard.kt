package com.manarimjesse.diceless.domain.model

import com.google.gson.annotations.SerializedName
import kotlinx.serialization.Serializable

@Serializable
data class ScryfallCard(
    val name: String,

    @SerializedName("id")
    val cardId: String,

    @SerializedName("image_uris")
    val imageUris: ImageUris?,

    @SerializedName("card_faces")
    val cardFaces: List<CardFace>?,

    @SerializedName("artist")
    val artistName: String? = null,

    @SerializedName("prints_search_uri")
    val printsSearchUri: String = ""
)

@Serializable
data class CardFace(
    val name: String,
    @SerializedName("type_line") val typeLine: String?,

    @SerializedName("image_uris")
    val imageUris: ImageUris?
)

@Serializable
data class ImageUris(
    val small: String?,
    val normal: String?,
    val large: String?,
    val png: String?,

    @SerializedName("art_crop")
    val artCrop: String = "",

    @SerializedName("border_crop")
    val borderCrop: String?
)

fun ScryfallCard.getBestImageUrl(): String {
    imageUris?.let {
        it.artCrop.takeIf { s -> s.isNotBlank() }?.let { url -> return url }
        it.large?.takeIf { s -> s.isNotBlank() }?.let { url -> return url }
        it.normal?.takeIf { s -> s.isNotBlank() }?.let { url -> return url }
        it.small?.takeIf { s -> s.isNotBlank() }?.let { url -> return url }
        it.png?.takeIf { s -> s.isNotBlank() }?.let { url -> return url }
    }
    cardFaces?.forEach { face ->
        face.imageUris?.let {
            it.artCrop.takeIf { s -> s.isNotBlank() }?.let { url -> return url }
            it.large?.takeIf { s -> s.isNotBlank() }?.let { url -> return url }
            it.normal?.takeIf { s -> s.isNotBlank() }?.let { url -> return url }
            it.small?.takeIf { s -> s.isNotBlank() }?.let { url -> return url }
            it.png?.takeIf { s -> s.isNotBlank() }?.let { url -> return url }
        }
    }
    return ""
}

fun ScryfallCard.toBackgroundProfile() : BackgroundProfileData {
    val imageUrl = getBestImageUrl()
    return BackgroundProfileData(
        id = imageUrl.ifEmpty { this.cardId },
        cardName = this.name,
        imageUri = imageUrl
    )
}
