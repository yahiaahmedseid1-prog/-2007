package com.example

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.lifecycleScope
import com.example.data.local.AppDatabase
import com.example.data.local.DownloadedEpisodeEntity
import com.example.data.local.FavoriteAnimeEntity
import com.example.data.remote.AnimeRemote
import com.example.data.remote.FirebaseApi
import com.example.data.remote.NotificationRemote
import com.example.data.repository.AnimeRepository
import com.example.ui.components.UnityAdsManager
import com.example.ui.screens.*
import com.example.ui.theme.MyApplicationTheme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class MainActivity : ComponentActivity() {

    private lateinit var animeRepository: AnimeRepository

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // 1. Initialize Room Local Database
        val localDb = AppDatabase.getDatabase(this)
        val animeDao = localDb.animeDao()

        // 2. Initialize Firebase Api Retrofit Client
        val firebaseApi = FirebaseApi.create()

        // 3. Create repository
        animeRepository = AnimeRepository(this, animeDao, firebaseApi)

        // 4. Initialize Unity Ads with Game ID: 6157767
        UnityAdsManager.initialize(this, testMode = true)

        setContent {
            MyApplicationTheme {
                MainAppLayout(repository = animeRepository)
            }
        }
    }
}

// Sealed class for simple, type-safe robust navigation without complex external library configuration
sealed class AppScreen {
    object Home : AppScreen()
    object Favorites : AppScreen()
    object Downloads : AppScreen()
    object AdminInfo : AppScreen()
    data class AnimeDetails(val anime: AnimeRemote) : AppScreen()
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainAppLayout(repository: AnimeRepository) {
    val coroutineScope = rememberCoroutineScope()

    // 1. Navigation state
    var currentScreen by remember { mutableStateOf<AppScreen>(AppScreen.Home) }
    val navigationBackstack = remember { mutableStateListOf<AppScreen>(AppScreen.Home) }

    fun navigateTo(screen: AppScreen) {
        if (currentScreen != screen) {
            navigationBackstack.add(screen)
            currentScreen = screen
        }
    }

    fun navigateBack() {
        if (navigationBackstack.size > 1) {
            navigationBackstack.removeAt(navigationBackstack.lastIndex)
            currentScreen = navigationBackstack.last()
        }
    }

    // 2. Load lists states
    var animeList by remember { mutableStateOf<List<AnimeRemote>>(emptyList()) }
    var notifications by remember { mutableStateOf<List<NotificationRemote>>(emptyList()) }
    var isDataLoading by remember { mutableStateOf(true) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    // Fetch live Anime list and notifications on start-up
    fun loadFirebaseData() {
        coroutineScope.launch {
            isDataLoading = true
            errorMessage = null
            try {
                val list = withContext(Dispatchers.IO) { repository.fetchAnimeList() }
                val notifs = withContext(Dispatchers.IO) { repository.fetchNotifications() }
                animeList = list
                notifications = notifs
            } catch (e: Exception) {
                errorMessage = "خطأ في الاتصال بقاعدة البيانات. تأكد من اتصال الإنترنت."
            } finally {
                isDataLoading = false
            }
        }
    }

    LaunchedEffect(Unit) {
        loadFirebaseData()
    }

    // 3. Observe Room Database states reactively
    val favoriteAnimes by repository.favorites.collectAsState(initial = emptyList())
    val downloadedEpisodes by repository.downloads.collectAsState(initial = emptyList())
    val activeDownloadProgress by repository.downloadProgress.collectAsState()

    val downloadedEpisodeIdsSet = remember(downloadedEpisodes) {
        downloadedEpisodes.map { it.episodeId }.toSet()
    }

    Scaffold(
        bottomBar = {
            // Render Bottom Bar only for main root destinations
            if (currentScreen !is AppScreen.AnimeDetails) {
                BottomNavBar(
                    currentScreen = currentScreen,
                    onNavigate = { dest ->
                        // Clear backstack to destination
                        navigationBackstack.clear()
                        navigationBackstack.add(dest)
                        currentScreen = dest
                    }
                )
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(Color(0xFF0A0A0C))
        ) {
            // Render Screens based on backstack state
            when (val screen = currentScreen) {
                is AppScreen.Home -> {
                    if (isDataLoading) {
                        LoadingView(onRefresh = { loadFirebaseData() })
                    } else if (errorMessage != null) {
                        ErrorView(message = errorMessage!!, onRetry = { loadFirebaseData() })
                    } else {
                        HomeScreen(
                            animeList = animeList,
                            notifications = notifications,
                            onAnimeClick = { chosen -> navigateTo(AppScreen.AnimeDetails(chosen)) },
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                }
                is AppScreen.Favorites -> {
                    FavoritesScreen(
                        favoritesList = favoriteAnimes,
                        onAnimeClick = { chosen ->
                            // When clicked from bookmarks, find the full remote anime with episodes list
                            val fullAnime = animeList.firstOrNull { it.id == chosen.id } ?: chosen
                            navigateTo(AppScreen.AnimeDetails(fullAnime))
                        },
                        modifier = Modifier.fillMaxSize()
                    )
                }
                is AppScreen.Downloads -> {
                    OfflineDownloadsScreen(
                        downloadsList = downloadedEpisodes,
                        onDeleteClick = { epId ->
                            coroutineScope.launch {
                                repository.deleteDownload(epId)
                            }
                        },
                        modifier = Modifier.fillMaxSize()
                    )
                }
                is AppScreen.AdminInfo -> {
                    AdminInfoScreen(modifier = Modifier.fillMaxSize())
                }
                is AppScreen.AnimeDetails -> {
                    val currentAnimeId = screen.anime.id
                    val isFav = favoriteAnimes.any { it.id == currentAnimeId }

                    // Fetch the most up-to-date details of this anime from the main list
                    val fullAnime = remember(animeList, screen.anime) {
                        animeList.firstOrNull { it.id == currentAnimeId } ?: screen.anime
                    }

                    AnimeDetailsScreen(
                        anime = fullAnime,
                        isFavorite = isFav,
                        onFavoriteToggle = {
                            coroutineScope.launch {
                                if (isFav) {
                                    repository.removeFavorite(currentAnimeId)
                                } else {
                                    repository.addFavorite(fullAnime)
                                }
                            }
                        },
                        downloadedEpisodes = downloadedEpisodeIdsSet,
                        downloadProgress = activeDownloadProgress,
                        onDownloadEpisode = { ep ->
                            coroutineScope.launch {
                                repository.downloadEpisode(fullAnime, ep)
                            }
                        },
                        onBackClick = { navigateBack() },
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }
        }
    }
}

@Composable
fun LoadingView(onRefresh: () -> Unit) {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.padding(24.dp)
        ) {
            CircularProgressIndicator(color = Color(0xFFEA580C))
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = "جاري جلب أحدث الأنميات بجودة عالية...",
                color = Color.White,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )
            Text(
                text = "تأكد من الاتصال بـ Firebase Realtime Database لتدفق سلس",
                color = Color(0xFF94A3B8),
                fontSize = 11.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(top = 4.dp)
            )
        }
    }
}

@Composable
fun ErrorView(message: String, onRetry: () -> Unit) {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.padding(24.dp)
        ) {
            Icon(
                imageVector = Icons.Default.CloudOff,
                contentDescription = null,
                tint = Color(0xFFEF4444),
                modifier = Modifier.size(64.dp)
            )
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = "فشل الاتصال بقاعدة البيانات",
                color = Color.White,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = message,
                color = Color(0xFF94A3B8),
                fontSize = 12.sp,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(16.dp))
            Button(
                onClick = onRetry,
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFEA580C))
            ) {
                Text(text = "إعادة المحاولة 🔄", color = Color.White)
            }
        }
    }
}

@Composable
fun BottomNavBar(
    currentScreen: AppScreen,
    onNavigate: (AppScreen) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(65.dp)
            .background(Color(0xFF141418))
            .border(1.dp, Color(0xFF1F1F24), RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp))
            .padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceAround
    ) {
        BottomNavItem(
            icon = Icons.Default.Home,
            label = "الرئيسية",
            isSelected = currentScreen is AppScreen.Home,
            onClick = { onNavigate(AppScreen.Home) }
        )
        BottomNavItem(
            icon = Icons.Default.Favorite,
            label = "مفضلتي",
            isSelected = currentScreen is AppScreen.Favorites,
            onClick = { onNavigate(AppScreen.Favorites) }
        )
        BottomNavItem(
            icon = Icons.Default.DownloadForOffline,
            label = "دون اتصال",
            isSelected = currentScreen is AppScreen.Downloads,
            onClick = { onNavigate(AppScreen.Downloads) }
        )
        BottomNavItem(
            icon = Icons.Default.AdminPanelSettings,
            label = "الآدمن",
            isSelected = currentScreen is AppScreen.AdminInfo,
            onClick = { onNavigate(AppScreen.AdminInfo) }
        )
    }
}

@Composable
fun BottomNavItem(
    icon: ImageVector,
    label: String,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .clickable { onClick() }
            .padding(vertical = 6.dp, horizontal = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = if (isSelected) Color(0xFFEA580C) else Color(0xFF94A3B8),
            modifier = Modifier.size(24.dp)
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = label,
            color = if (isSelected) Color(0xFFEA580C) else Color(0xFF94A3B8),
            fontSize = 9.sp,
            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
        )
    }
}
