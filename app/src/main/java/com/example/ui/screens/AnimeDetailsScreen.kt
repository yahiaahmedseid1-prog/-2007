package com.example.ui.screens

import android.app.Activity
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import coil.compose.AsyncImage
import com.example.data.remote.AnimeRemote
import com.example.data.remote.EpisodeRemote
import com.example.ui.components.UnityAdsManager
import kotlinx.coroutines.delay

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AnimeDetailsScreen(
    anime: AnimeRemote,
    isFavorite: Boolean,
    onFavoriteToggle: () -> Unit,
    downloadedEpisodes: Set<String>,
    downloadProgress: Map<String, Int>,
    onDownloadEpisode: (EpisodeRemote) -> Unit,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val activity = context as? Activity
    
    var showPlayerOverlay by remember { mutableStateOf<EpisodeRemote?>(null) }
    var selectedStreamingEpisode by remember { mutableStateOf<EpisodeRemote?>(null) }
    
    // Ad loading countdown state
    var showAdWaitingScreen by remember { mutableStateOf(false) }
    var adCountdownValue by remember { mutableIntStateOf(3) }

    // Start countdown and trigger ad on completion
    LaunchedEffect(showAdWaitingScreen) {
        if (showAdWaitingScreen) {
            adCountdownValue = 3
            while (adCountdownValue > 0) {
                delay(1000)
                adCountdownValue--
            }
            showAdWaitingScreen = false
            
            // Show Unity Ad and transition to player
            selectedStreamingEpisode?.let { ep ->
                if (activity != null) {
                    UnityAdsManager.showRewardedAd(activity) {
                        showPlayerOverlay = ep
                        selectedStreamingEpisode = null
                    }
                } else {
                    showPlayerOverlay = ep
                    selectedStreamingEpisode = null
                }
            }
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFF0A0A0C))
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize()
        ) {
            // Hero Header Cover
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(260.dp)
                ) {
                    AsyncImage(
                        model = anime.bannerUrl,
                        contentDescription = anime.titleAr,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    
                    // Gradient overlay
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(Color.Transparent, Color(0xFF0A0A0C)),
                                    startY = 200f
                                )
                            )
                    )

                    // Header Controls overlay
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .statusBarsPadding()
                            .padding(horizontal = 16.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(
                            onClick = onBackClick,
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(Color.Black.copy(alpha = 0.5f))
                        ) {
                            Icon(Icons.Default.ArrowBack, contentDescription = "رجوع", tint = Color.White)
                        }

                        IconButton(
                            onClick = onFavoriteToggle,
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(Color.Black.copy(alpha = 0.5f))
                        ) {
                            Icon(
                                imageVector = if (isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                                contentDescription = "المفضلة",
                                tint = if (isFavorite) Color.Red else Color.White
                            )
                        }
                    }

                    // Floating Badges at bottom of cover
                    Row(
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(Color(0xFFEA580C))
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Text(text = anime.status, color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        }
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(Color(0xFF1E293B))
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Star, contentDescription = null, tint = Color(0xFFFFB300), modifier = Modifier.size(12.dp))
                                Spacer(modifier = Modifier.width(3.dp))
                                Text(text = anime.rating.toString(), color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }

            // Description Section
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalAlignment = Alignment.End
                ) {
                    Text(
                        text = anime.titleAr,
                        color = Color.White,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Right
                    )
                    Text(
                        text = anime.title,
                        color = Color(0xFF94A3B8),
                        fontSize = 13.sp,
                        textAlign = TextAlign.Right
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = anime.genre,
                        color = Color(0xFFF97316),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Right
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    Text(
                        text = "قصة الأنمي:",
                        color = Color.White,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Right
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = anime.descriptionAr.ifEmpty { anime.description },
                        color = Color(0xFF94A3B8),
                        fontSize = 12.sp,
                        textAlign = TextAlign.Right,
                        lineHeight = 18.sp
                    )

                    Spacer(modifier = Modifier.height(20.dp))

                    Text(
                        text = "حلقات الأنمي المتاحة بالجودة العالية 📺",
                        color = Color.White,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Right,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            // Episode List
            val episodeList = anime.episodes ?: emptyList()
            if (episodeList.isEmpty()) {
                item {
                    Text(
                        text = "سيتم إضافة الحلقات قريباً عبر لوحة التحكم للآدمن.",
                        color = Color(0xFF94A3B8),
                        fontSize = 12.sp,
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(32.dp)
                    )
                }
            } else {
                items(episodeList) { ep ->
                    val epId = ep.episodeId.ifEmpty { "${anime.id}_ep_${ep.episodeNumber}" }
                    val isDownloaded = downloadedEpisodes.contains(epId)
                    val progress = downloadProgress[epId]

                    EpisodeItemRow(
                        episode = ep,
                        isDownloaded = isDownloaded,
                        downloadProgress = progress,
                        onPlayClick = {
                            selectedStreamingEpisode = ep
                            showAdWaitingScreen = true
                        },
                        onDownloadClick = { onDownloadEpisode(ep) }
                    )
                }
            }
        }

        // Countdown/Ad Waiting Dialog Screen
        if (showAdWaitingScreen) {
            Dialog(onDismissRequest = { /* Force wait to prevent skipping ads */ }) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp)
                        .border(1.dp, Color(0xFF2E2E3A), RoundedCornerShape(16.dp)),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF141418))
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        CircularProgressIndicator(
                            color = Color(0xFFEA580C),
                            strokeWidth = 4.dp,
                            modifier = Modifier.size(54.dp)
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = "شاشة انتضار الإعلان ⏳",
                            color = Color.White,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "يتم الآن جلب وتحضير الإعلان المسبق لضمان تدفق سلس للحلقة بجودة فائقة الدقة خلال $adCountdownValue ثواني...",
                            color = Color(0xFF94A3B8),
                            fontSize = 11.sp,
                            textAlign = TextAlign.Center,
                            lineHeight = 16.sp
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(Color(0x2210B981))
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = "ميزة التحميل المسبق للإعلان مفعلة",
                                color = Color(0xFF10B981),
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }

        // Overlay Episode Video Player
        AnimatedVisibility(
            visible = showPlayerOverlay != null,
            enter = fadeIn(),
            exit = fadeOut()
        ) {
            showPlayerOverlay?.let { ep ->
                val mockDownloadEntity = com.example.data.local.DownloadedEpisodeEntity(
                    episodeId = ep.episodeId,
                    animeId = anime.id,
                    animeTitle = anime.title,
                    animeTitleAr = anime.titleAr,
                    episodeNumber = ep.episodeNumber,
                    episodeTitle = ep.episodeTitle,
                    episodeTitleAr = ep.episodeTitleAr,
                    localPath = ep.videoUrl,
                    videoUrl = ep.videoUrl,
                    fileSize = ep.fileSize
                )
                OfflinePlayerOverlay(
                    episode = mockDownloadEntity,
                    onClose = { showPlayerOverlay = null }
                )
            }
        }
    }
}

@Composable
fun EpisodeItemRow(
    episode: EpisodeRemote,
    isDownloaded: Boolean,
    downloadProgress: Int?,
    onPlayClick: () -> Unit,
    onDownloadClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 5.dp)
            .border(1.dp, Color(0xFF1F1F24), RoundedCornerShape(10.dp)),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF141418))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            // Action button (Download or Play)
            Box {
                if (downloadProgress != null) {
                    // Show download progress circular indicator
                    Box(contentAlignment = Alignment.Center, modifier = Modifier.size(40.dp)) {
                        CircularProgressIndicator(
                            progress = { downloadProgress.toFloat() / 100f },
                            color = Color(0xFFEA580C),
                            trackColor = Color(0xFF1F1F24),
                            strokeWidth = 3.dp,
                            modifier = Modifier.size(34.dp)
                        )
                        Text(
                            text = "$downloadProgress%",
                            color = Color.White,
                            fontSize = 8.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                } else if (isDownloaded) {
                    // Show downloaded offline badge
                    IconButton(onClick = {}) {
                        Icon(
                            imageVector = Icons.Default.OfflinePin,
                            contentDescription = "محملة",
                            tint = Color(0xFF10B981)
                        )
                    }
                } else {
                    // Show download trigger button
                    IconButton(onClick = onDownloadClick) {
                        Icon(
                            imageVector = Icons.Default.Download,
                            contentDescription = "تحميل الحلقة للاوفلاين",
                            tint = Color(0xFF94A3B8)
                        )
                    }
                }
            }

            // Episode info and clickable trigger
            Row(
                modifier = Modifier
                    .weight(1f)
                    .clickable { onPlayClick() }
                    .padding(horizontal = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.End
            ) {
                Column(
                    horizontalAlignment = Alignment.End,
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = "الحلقة ${episode.episodeNumber}",
                        color = Color.White,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Right
                    )
                    Text(
                        text = episode.episodeTitleAr.ifEmpty { episode.episodeTitle },
                        color = Color(0xFF94A3B8),
                        fontSize = 11.sp,
                        textAlign = TextAlign.Right,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(CircleShape)
                        .background(Color(0xFFEA580C).copy(alpha = 0.15f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.PlayArrow,
                        contentDescription = "مشاهدة",
                        tint = Color(0xFFEA580C),
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}
