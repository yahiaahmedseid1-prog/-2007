package com.example.data.remote

import com.example.data.local.FavoriteAnimeEntity
import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class EpisodeRemote(
    @Json(name = "episodeId") val episodeId: String = "",
    @Json(name = "episodeNumber") val episodeNumber: Int = 1,
    @Json(name = "episodeTitle") val episodeTitle: String = "",
    @Json(name = "episodeTitleAr") val episodeTitleAr: String = "",
    @Json(name = "videoUrl") val videoUrl: String = "",
    @Json(name = "fileSize") val fileSize: String = "100MB"
)

@JsonClass(generateAdapter = true)
data class AnimeRemote(
    @Json(name = "id") val id: String = "",
    @Json(name = "title") val title: String = "",
    @Json(name = "titleAr") val titleAr: String = "",
    @Json(name = "bannerUrl") val bannerUrl: String = "",
    @Json(name = "genre") val genre: String = "",
    @Json(name = "rating") val rating: Double = 8.5,
    @Json(name = "status") val status: String = "مستمر",
    @Json(name = "description") val description: String = "",
    @Json(name = "descriptionAr") val descriptionAr: String = "",
    @Json(name = "episodes") val episodes: List<EpisodeRemote>? = emptyList(),
    @Json(name = "isFeatured") val isFeatured: Boolean = false
) {
    fun toFavoriteEntity(): FavoriteAnimeEntity {
        return FavoriteAnimeEntity(
            id = id,
            title = title,
            titleAr = titleAr,
            bannerUrl = bannerUrl,
            genre = genre,
            rating = rating,
            status = status,
            description = description,
            descriptionAr = descriptionAr
        )
    }
}

@JsonClass(generateAdapter = true)
data class NotificationRemote(
    @Json(name = "id") val id: String = "",
    @Json(name = "animeId") val animeId: String = "",
    @Json(name = "animeTitleAr") val animeTitleAr: String = "",
    @Json(name = "episodeNumber") val episodeNumber: Int = 1,
    @Json(name = "timestamp") val timestamp: Long = System.currentTimeMillis()
)
