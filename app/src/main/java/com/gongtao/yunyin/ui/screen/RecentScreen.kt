package com.gongtao.yunyin.ui.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.History
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.NavController
import com.gongtao.yunyin.data.MusicRepository
import com.gongtao.yunyin.player.PlayerViewModel
import com.gongtao.yunyin.ui.components.AppTopBar
import com.gongtao.yunyin.ui.components.EmptyHint
import com.gongtao.yunyin.ui.components.MiniPlayer
import com.gongtao.yunyin.ui.components.SectionHeader
import com.gongtao.yunyin.ui.components.SongRow

@Composable
fun RecentScreen(navController: NavController, player: PlayerViewModel) {
    val recentIds by player.recent.collectAsState()
    val songs = MusicRepository.songsOf(recentIds)
    val favorites by player.favorites.collectAsState()
    val current by player.currentSong.collectAsState()
    val playing by player.isPlaying.collectAsState()
    val progress by player.progress.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        AppTopBar(title = "最近播放", subtitle = "${songs.size} 首歌曲", onBack = { navController.popBackStack() })
        SectionHeader("播放历史", subtitle = "最近收听的歌曲")
        LazyColumn(modifier = Modifier.weight(1f)) {
            if (songs.isEmpty()) {
                item { EmptyHint("暂无播放记录", icon = Icons.Filled.History) }
            }
            itemsIndexed(songs, key = { _, song -> song.id }) { index, song ->
                SongRow(
                    song = song,
                    index = index,
                    isFavorite = favorites.contains(song.id),
                    isCurrent = current.id == song.id,
                    isPlaying = playing,
                    onClick = { player.playSong(song, songs) },
                    onFavorite = { player.toggleFavorite(song.id) }
                )
            }
        }
        MiniPlayer(
            title = current.title,
            artist = current.artist,
            seed = current.coverSeed,
            isPlaying = playing,
            progress = progress,
            onToggle = { player.togglePlay() },
            onOpen = { navController.navigate("player") },
            onOpenQueue = { navController.navigate("queue") }
        )
    }
}
