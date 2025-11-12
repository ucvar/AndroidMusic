package com.example.androidmusic

import android.media.MediaPlayer
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.example.androidmusic.models.Track
import com.example.androidmusic.ui.screens.ActivityItem
import com.example.androidmusic.ui.screens.ProfileScreen
import com.example.androidmusic.ui.theme.AndroidMusicTheme
import com.example.androidmusic.ui.components.TrackCard
import com.example.androidmusic.R
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {

    private val tracks = listOf(
        Track(1, "minecraft", "@scizzie", R.raw.song1, R.drawable.cover1),
        Track(2, "C418 - Living Mice", "C418", R.raw.song2, R.drawable.cover2),
        Track(3, "C418 - Minecraft (Cover)", "ibi", R.raw.song3, R.drawable.cover3),
        Track(4, "C418 [Minecraft] - Sweden (reverb + remix)", "C418", R.raw.song4, R.drawable.cover4),
        Track(5, "C418 - Moog City 2", "C418", R.raw.song5, R.drawable.cover5),
        Track(6, "Майнкрафт - Музыка Из Майнкрафта 2", "Максим Гилев", R.raw.song7, R.drawable.cover6),
        Track(7, "C418 - Moog", "Artist 1", R.raw.song8, R.drawable.cover1),
        Track(8, "C418", "C418", R.raw.song2, R.drawable.cover4),
        Track(9, "Song 3", "Artist 3", R.raw.song3, R.drawable.cover2)
    )

    private var mediaPlayer: MediaPlayer? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            AndroidMusicTheme {
                var currentTrackIndex by remember { mutableStateOf(-1) }
                var isPlaying by remember { mutableStateOf(false) }
                var selectedTab by remember { mutableStateOf(0) }
                var progress by remember { mutableStateOf(0f) }
                val likedTracks = remember { mutableStateListOf<Int>() }
                val recentActivities = remember { mutableStateListOf<ActivityItem>() }
                val coroutineScope = rememberCoroutineScope()

                fun playTrack(index: Int) {
                    val track = tracks[index]
                    mediaPlayer?.release()
                    mediaPlayer = MediaPlayer.create(this@MainActivity, track.audioRes).apply {
                        setOnCompletionListener {
                            isPlaying = false
                        }
                        start()
                    }
                    currentTrackIndex = index
                    isPlaying = true
                    coroutineScope.launch {
                        while (isPlaying && mediaPlayer != null) {
                            progress = mediaPlayer!!.currentPosition.toFloat() / mediaPlayer!!.duration.toFloat()
                            delay(200)
                        }
                        progress = 0f
                    }
                }

                fun togglePlay() {
                    mediaPlayer?.let {
                        if (it.isPlaying) it.pause() else it.start()
                        isPlaying = it.isPlaying
                    }
                }

                fun playNext() {
                    if (tracks.isEmpty()) return
                    val nextIndex = if (currentTrackIndex == -1) 0 else (currentTrackIndex + 1) % tracks.size
                    playTrack(nextIndex)
                }

                fun playPrevious() {
                    if (tracks.isEmpty()) return
                    val prevIndex = if (currentTrackIndex <= 0) tracks.size - 1 else currentTrackIndex - 1
                    playTrack(prevIndex)
                }

                Scaffold(
                    topBar = { AppHeader() },
                    bottomBar = {
                        if (currentTrackIndex == -1) {
                            BottomNavigationBar(selectedTab) { selectedTab = it }
                        }
                    }
                ) { padding ->
                    Box(modifier = Modifier.padding(padding)) {
                        if (currentTrackIndex in tracks.indices) {
                            val track = tracks[currentTrackIndex]
                            PlayerScreen(
                                track = track,
                                isPlaying = isPlaying,
                                progress = progress,
                                onPlayPause = { togglePlay() },
                                onNext = { playNext() },
                                onPrevious = { playPrevious() },
                                onBack = {
                                    mediaPlayer?.stop()
                                    mediaPlayer?.release()
                                    mediaPlayer = null
                                    currentTrackIndex = -1
                                    isPlaying = false
                                    progress = 0f
                                }
                            )
                        } else {
                            when (selectedTab) {
                                0 -> TrackList(tracks, likedTracks, recentActivities) { index ->
                                    playTrack(index)
                                }
                                1 -> LikesScreen(
                                    tracks.filter { likedTracks.contains(it.id) },
                                    likedTracks,
                                    recentActivities
                                ) { trackId ->
                                    val index = tracks.indexOfFirst { it.id == trackId }
                                    if (index != -1) playTrack(index)
                                }
                                2 -> ProfileScreen(tracks.size, likedTracks.size, 5, recentActivities)
                            }
                        }
                    }
                }
            }
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        mediaPlayer?.release()
        mediaPlayer = null
    }

    @OptIn(ExperimentalMaterial3Api::class)
    @Composable
    fun AppHeader() {
        TopAppBar(
            title = { Text("Android Music") },
            colors = TopAppBarDefaults.topAppBarColors(
                containerColor = MaterialTheme.colorScheme.primary,
                titleContentColor = MaterialTheme.colorScheme.onPrimary
            )
        )
    }

    @Composable
    fun BottomNavigationBar(selectedTab: Int, onTabSelected: (Int) -> Unit) {
        NavigationBar {
            NavigationBarItem(selected = selectedTab == 0, onClick = { onTabSelected(0) }, label = { Text("Главная") }, icon = {})
            NavigationBarItem(selected = selectedTab == 1, onClick = { onTabSelected(1) }, label = { Text("Лайки") }, icon = {})
            NavigationBarItem(selected = selectedTab == 2, onClick = { onTabSelected(2) }, label = { Text("Профиль") }, icon = {})
        }
    }

    @Composable
    fun TrackList(tracks: List<Track>, likedTracks: MutableList<Int>, recentActivities: MutableList<ActivityItem>, onTrackClick: (Int) -> Unit) {
        var searchQuery by remember { mutableStateOf("") }
        val filteredTracks = tracks.filter { it.title.contains(searchQuery, true) || it.artist.contains(searchQuery, true) }

        Column(modifier = Modifier.fillMaxSize()) {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                label = { Text("Поиск трека или исполнителя") },
                modifier = Modifier.fillMaxWidth().padding(8.dp)
            )
            Spacer(modifier = Modifier.height(8.dp))
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(filteredTracks) { track ->
                    TrackCard(track, likedTracks, onInteraction = null) {
                        recentActivities.add(ActivityItem(R.drawable.heart, "Взаимодействие с треком '${track.title}'"))
                        onTrackClick(tracks.indexOf(track))
                    }
                }
            }
        }
    }

    @Composable
    fun LikesScreen(tracks: List<Track>, likedTracks: MutableList<Int>, recentActivities: MutableList<ActivityItem>, onTrackClick: (Int) -> Unit) {
        if (tracks.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("Нет лайкнутых треков")
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(tracks) { track ->
                    TrackCard(track, likedTracks, onInteraction = null) {
                        recentActivities.add(ActivityItem(R.drawable.heart, "Лайкнут трек '${track.title}'"))
                        onTrackClick(track.id)
                    }
                }
            }
        }
    }

    @OptIn(ExperimentalMaterial3Api::class)
    @Composable
    fun PlayerScreen(track: Track, isPlaying: Boolean, progress: Float, onPlayPause: () -> Unit, onNext: () -> Unit, onPrevious: () -> Unit, onBack: () -> Unit) {
        Column(modifier = Modifier.fillMaxSize()) {
            TopAppBar(title = { Text(track.title) }, navigationIcon = {
                IconButton(onClick = onBack) { Icon(painterResource(id = R.drawable.ic_back), contentDescription = "Back") }
            })
            Spacer(modifier = Modifier.height(16.dp))
            Column(
                modifier = Modifier.fillMaxSize().padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Image(
                    painter = painterResource(id = track.coverResId),
                    contentDescription = "Track Cover",
                    modifier = Modifier.size(300.dp).clip(RoundedCornerShape(16.dp))
                )
                Spacer(modifier = Modifier.height(24.dp))
                Text(track.title, style = MaterialTheme.typography.titleLarge)
                Text(track.artist, style = MaterialTheme.typography.bodyMedium)
                Spacer(modifier = Modifier.height(24.dp))
                LinearProgressIndicator(progress = progress, modifier = Modifier.fillMaxWidth())
                Spacer(modifier = Modifier.height(24.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(32.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = onPrevious) { Icon(painterResource(id = R.drawable.ic_previous), contentDescription = "Prev") }
                    IconButton(onClick = onPlayPause) {
                        Icon(
                            painterResource(id = if (isPlaying) R.drawable.ic_pause else R.drawable.ic_play),
                            contentDescription = "Play/Pause",
                            modifier = Modifier.size(48.dp)
                        )
                    }
                    IconButton(onClick = onNext) { Icon(painterResource(id = R.drawable.ic_next), contentDescription = "Next") }
                }
            }
        }
    }
}

