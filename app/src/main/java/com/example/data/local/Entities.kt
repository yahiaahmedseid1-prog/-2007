package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "favorites")
data class FavoriteAnimeEntity(
    @PrimaryKey val id: String,
    val title: String,
    val titleAr: String,
    val bannerUrl: String,
    val genre: String,
    val rating: Double,
    val status: String,
    val description: String,
    val descriptionAr: String,
    val addedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "downloads")
data class DownloadedEpisodeEntity(
    @PrimaryKey val episodeId: String,
    val animeId: String,
    val animeTitle: String,
    val animeTitleAr: String,
    val episodeNumber: Int,
    val episodeTitle: String,
    val episodeTitleAr: String,
    val localPath: String,
    val videoUrl: String,
    val fileSize: String,
    val downloadedAt: Long = System.currentTimeMillis()
)
