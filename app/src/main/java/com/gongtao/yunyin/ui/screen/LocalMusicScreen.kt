package com.gongtao.yunyin.ui.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.gongtao.yunyin.data.MusicRepository
import com.gongtao.yunyin.player.PlayerViewModel
import com.gongtao.yunyin.ui.components.AppTopBar
import com.gongtao.yunyin.ui.components.MiniPlayer
import com.gongtao.yunyin.ui.components.SectionHeader
import com.gongtao.yunyin.ui.components.SongRow

@Composable
fun LocalMusicScreen(navController: NavController, player: PlayerViewModel) {
    val songs = MusicRepository.localSongs
    val favorites by player.favorites.collectAsState()
    val current by player.currentSong.collectAsState()
    val playing by player.isPlaying.collectAsState()
    val progress by player.progress.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        AppTopBar(title = "本地音乐", subtitle = "已扫描 ${songs.size} 首", onBack = { navController.popBackStack() })
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                "本机歌曲",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.weight(1f)
            )
            Button(onClick = { player.playList(songs) }) {
                Icon(Icons.Filled.PlayArrow, contentDescription = null)
                Spacer(Modifier.width(6.dp))
                Text("播放全部")
            }
        }
        SectionHeader("歌曲列表", subtitle = "点击可播放")
        LazyColumn(modifier = Modifier.weight(1f)) {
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
