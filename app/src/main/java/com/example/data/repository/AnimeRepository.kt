package com.example.data.repository

import android.content.Context
import android.util.Log
import com.example.data.local.AnimeDao
import com.example.data.local.DownloadedEpisodeEntity
import com.example.data.local.FavoriteAnimeEntity
import com.example.data.remote.AnimeRemote
import com.example.data.remote.EpisodeRemote
import com.example.data.remote.FirebaseApi
import com.example.data.remote.NotificationRemote
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class AnimeRepository(
    private val context: Context,
    private val animeDao: AnimeDao,
    private val firebaseApi: FirebaseApi
) {
    // Active download progress tracking (Episode ID -> Progress 0..100)
    private val _downloadProgress = MutableStateFlow<Map<String, Int>>(emptyMap())
    val downloadProgress: StateFlow<Map<String, Int>> = _downloadProgress.asStateFlow()

    // 1. Favorites local queries
    val favorites: Flow<List<FavoriteAnimeEntity>> = animeDao.getAllFavorites()
    fun isFavorite(animeId: String): Flow<Boolean> = animeDao.isFavorite(animeId)

    suspend fun addFavorite(anime: AnimeRemote) {
        animeDao.insertFavorite(anime.toFavoriteEntity())
    }

    suspend fun removeFavorite(animeId: String) {
        animeDao.deleteFavorite(animeId)
    }

    // 2. Offline Downloads queries
    val downloads: Flow<List<DownloadedEpisodeEntity>> = animeDao.getAllDownloads()
    fun isDownloaded(episodeId: String): Flow<Boolean> = animeDao.isEpisodeDownloaded(episodeId)

    suspend fun deleteDownload(episodeId: String) {
        animeDao.deleteDownload(episodeId)
    }

    // Simulate episode downloading with progressive updates
    suspend fun downloadEpisode(anime: AnimeRemote, episode: EpisodeRemote) {
        val episodeId = episode.episodeId.ifEmpty { "${anime.id}_ep_${episode.episodeNumber}" }
        
        // Start download progress simulation
        for (progress in 0..100 step 10) {
            _downloadProgress.value = _downloadProgress.value.toMutableMap().apply {
                put(episodeId, progress)
            }
            delay(400) // Simulate download speed
        }

        // Save downloaded record to Room
        val downloadEntity = DownloadedEpisodeEntity(
            episodeId = episodeId,
            animeId = anime.id,
            animeTitle = anime.title,
            animeTitleAr = anime.titleAr,
            episodeNumber = episode.episodeNumber,
            episodeTitle = episode.episodeTitle,
            episodeTitleAr = episode.episodeTitleAr,
            localPath = "file:///android_asset/sample_offline_video.mp4", // Simulated offline path
            videoUrl = episode.videoUrl,
            fileSize = episode.fileSize
        )
        animeDao.insertDownload(downloadEntity)

        // Clear progress indicator
        _downloadProgress.value = _downloadProgress.value.toMutableMap().apply {
            remove(episodeId)
        }
    }

    // 3. Remote Firebase queries with robust parser fallbacks (Map vs List)
    suspend fun fetchAnimeList(): List<AnimeRemote> {
        try {
            // First, try to fetch as a JSON Map (Standard Firebase Push DB layout)
            val responseMap = firebaseApi.getAnimeMap()
            if (responseMap.isSuccessful) {
                val mapBody = responseMap.body()
                if (mapBody != null && mapBody.isNotEmpty()) {
                    Log.d("AnimeRepository", "Fetched ${mapBody.size} anime from Firebase Map.")
                    return mapBody.values.filterNotNull().map { cleanAnimeRemote(it) }
                }
            }
        } catch (e: Exception) {
            Log.e("AnimeRepository", "Error fetching as map: ${e.message}")
        }

        try {
            // Second, fallback to fetching as a JSON List
            val responseList = firebaseApi.getAnimeList()
            if (responseList.isSuccessful) {
                val listBody = responseList.body()
                if (listBody != null && listBody.isNotEmpty()) {
                    Log.d("AnimeRepository", "Fetched ${listBody.size} anime from Firebase List.")
                    return listBody.filterNotNull().map { cleanAnimeRemote(it) }
                }
            }
        } catch (e: Exception) {
            Log.e("AnimeRepository", "Error fetching as list: ${e.message}")
        }

        // If both failed or database is empty, return premium high-quality default mock data
        Log.d("AnimeRepository", "No Firebase data found or network offline. Returning high quality default anime list.")
        return getMockAnimeList()
    }

    suspend fun fetchNotifications(): List<NotificationRemote> {
        try {
            val responseMap = firebaseApi.getNotificationsMap()
            if (responseMap.isSuccessful) {
                val mapBody = responseMap.body()
                if (mapBody != null) {
                    return mapBody.values.toList()
                }
            }
        } catch (e: Exception) {
            Log.e("AnimeRepository", "Error fetching notifications as map: ${e.message}")
        }

        try {
            val responseList = firebaseApi.getNotificationsList()
            if (responseList.isSuccessful) {
                val listBody = responseList.body()
                if (listBody != null) {
                    return listBody.filterNotNull()
                }
            }
        } catch (e: Exception) {
            Log.e("AnimeRepository", "Error fetching notifications as list: ${e.message}")
        }

        // Return beautiful default new episode alerts
        return getMockNotifications()
    }

    private fun cleanAnimeRemote(anime: AnimeRemote): AnimeRemote {
        // Ensure lists of episodes inside remote model are clean and have valid IDs
        val cleanedEpisodes = anime.episodes?.mapIndexed { index, ep ->
            val num = if (ep.episodeNumber > 0) ep.episodeNumber else (index + 1)
            ep.copy(
                episodeId = ep.episodeId.ifEmpty { "${anime.id}_ep_$num" },
                episodeNumber = num,
                episodeTitle = ep.episodeTitle.ifEmpty { "Episode $num" },
                episodeTitleAr = ep.episodeTitleAr.ifEmpty { "الحلقة $num" }
            )
        } ?: emptyList()
        return anime.copy(episodes = cleanedEpisodes)
    }

    private fun getMockAnimeList(): List<AnimeRemote> {
        return listOf(
            AnimeRemote(
                id = "solo_leveling",
                title = "Solo Leveling: Arise",
                titleAr = "سولو ليفيلينغ: النهوض",
                bannerUrl = "https://images.unsplash.com/photo-1578632767115-351597cf2477?w=800&auto=format&fit=crop&q=80",
                genre = "أكشن / خيال / قوة خارقة",
                rating = 9.4,
                status = "مستمر",
                description = "In a world where hunters must battle deadly monsters to protect mankind, Sung Jinwoo, the weakest hunter of all, finds himself in a struggle for survival.",
                descriptionAr = "في عالم يتعين فيه على الصيادين محاربة الوحوش الفتاكة لحماية البشرية، يجد سونغ جين وو، أضعف صياد على الإطلاق، نفسه في صراع من أجل البقاء.",
                isFeatured = true,
                episodes = listOf(
                    EpisodeRemote("solo_1", 1, "I'm Used to It", "لقد اعتدت على ذلك", "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/BigBuckBunny.mp4", "120MB"),
                    EpisodeRemote("solo_2", 2, "If Only I Had One More Chance", "لو كان لدي فرصة أخرى فقط", "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ElephantsDream.mp4", "130MB"),
                    EpisodeRemote("solo_3", 3, "It's Like a Game", "إنها تشبه اللعبة تماماً", "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ForBiggerBlazes.mp4", "115MB"),
                    EpisodeRemote("solo_4", 4, "I've Grown Stronger", "لقد أصبحت أقوى", "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ForBiggerEscapes.mp4", "140MB")
                )
            ),
            AnimeRemote(
                id = "demon_slayer",
                title = "Demon Slayer: Hashira Training Arc",
                titleAr = "قاتل الشياطين: تدريب الهاشيرا",
                bannerUrl = "https://images.unsplash.com/photo-1607604276583-eef5d076aa5f?w=800&auto=format&fit=crop&q=80",
                genre = "أكشن / مغامرة / شونين",
                rating = 9.2,
                status = "مستمر",
                description = "Tanjiro goes to see the Stone Hashira, Himejima, who intends to prepare him for the battles to come. The training to become a Hashira is intense and demanding.",
                descriptionAr = "يذهب تانجيرو لرؤية هاشيرا الحجر، هيميجيما، الذي ينوي إعداده للمعارك القادمة. التدريب ليصبح هاشيرا مكثف ويتطلب مجهودًا جبارًا.",
                episodes = listOf(
                    EpisodeRemote("ds_1", 1, "To Defeat Muzan Kibutsuji", "لهزيمة موزان كيبوتسوجي", "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/BigBuckBunny.mp4", "145MB"),
                    EpisodeRemote("ds_2", 2, "The Pain of the Water Hashira", "ألم هاشيرا الماء", "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ElephantsDream.mp4", "122MB")
                )
            ),
            AnimeRemote(
                id = "one_piece",
                title = "One Piece: Egghead Arc",
                titleAr = "ون بيس: جزيرة المستقبل إيغ هيد",
                bannerUrl = "https://images.unsplash.com/photo-1560169897-fc0cdbdfa4d5?w=800&auto=format&fit=crop&q=80",
                genre = "أكشن / مغامرة / خيال",
                rating = 9.6,
                status = "مستمر",
                description = "The Straw Hat Pirates arrive on Egghead, the island of the future, where they encounter the legendary genius scientist, Dr. Vegapunk.",
                descriptionAr = "يصل قراصنة قبعة القش إلى إيغ هيد، جزيرة المستقبل، حيث يلتقون بالعالم العبقري الأسطوري، الدكتور فيغابانك.",
                episodes = listOf(
                    EpisodeRemote("op_1", 1090, "A New Island! Future Island Egghead", "جزيرة جديدة! جزيرة المستقبل إيغ هيد", "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/BigBuckBunny.mp4", "150MB"),
                    EpisodeRemote("op_2", 1091, "Full of Mystery! Egghead Labophase", "مليئة بالغموض! مرحلة مختبر إيغ هيد", "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ElephantsDream.mp4", "138MB")
                )
            ),
            AnimeRemote(
                id = "kaiju_no_8",
                title = "Kaiju No. 8",
                titleAr = "كايجو الرقم 8",
                bannerUrl = "https://images.unsplash.com/photo-1541701494587-cb58502866ab?w=800&auto=format&fit=crop&q=80",
                genre = "أكشن / خيال علمي / عسكري",
                rating = 8.9,
                status = "منتهي",
                description = "A man working a job far suited from his childhood dreams gets involved in an unexpected situation, turning into a Kaiju himself.",
                descriptionAr = "يتورط رجل يعمل في وظيفة بعيدة كل البعد عن أحلام طفولته في موقف غير متوقع، ليتحول هو نفسه إلى كايجو.",
                episodes = listOf(
                    EpisodeRemote("k8_1", 1, "The Man Who Became a Kaiju", "الرجل الذي أصبح كايجو", "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/BigBuckBunny.mp4", "110MB"),
                    EpisodeRemote("k8_2", 2, "The Kaiju Who Defeats Kaiju", "الكايجو الذي يهزم الكايجو", "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ElephantsDream.mp4", "118MB")
                )
            )
        )
    }

    private fun getMockNotifications(): List<NotificationRemote> {
        return listOf(
            NotificationRemote("n_1", "solo_leveling", "سولو ليفيلينغ: النهوض", 12, System.currentTimeMillis() - 3600000),
            NotificationRemote("n_2", "demon_slayer", "قاتل الشياطين: تدريب الهاشيرا", 8, System.currentTimeMillis() - 7200000),
            NotificationRemote("n_3", "one_piece", "ون بيس: جزيرة المستقبل إيغ هيد", 1105, System.currentTimeMillis() - 86400000)
        )
    }
}
