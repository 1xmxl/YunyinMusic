package com.gongtao.yunyin.ui.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.gongtao.yunyin.data.MusicRepository
import com.gongtao.yunyin.player.PlayerViewModel
import com.gongtao.yunyin.ui.components.AlbumCover
import com.gongtao.yunyin.ui.components.AppTopBar
import com.gongtao.yunyin.ui.components.MiniPlayer
import com.gongtao.yunyin.ui.components.SectionHeader
import com.gongtao.yunyin.ui.components.SongRow

@Composable
fun RankingScreen(navController: NavController, player: PlayerViewModel) {
    val tabs = listOf("飙升榜", "热歌榜", "新歌榜")
    var selected by remember { mutableStateOf(tabs[0]) }
    val songs = MusicRepository.ranking(selected)
    val current by player.currentSong.collectAsState()
    val playing by player.isPlaying.collectAsState()
    val progress by player.progress.collectAsState()
    val favorites by player.favorites.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        AppTopBar(title = "排行榜", subtitle = "每小时更新", onBack = { navController.popBackStack() })
        Row(modifier = Modifier.padding(horizontal = 18.dp, vertical = 8.dp)) {
            tabs.forEach { tab ->
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = if (tab == selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier
                        .padding(end = 8.dp)
                        .clip(RoundedCornerShape(18.dp))
                        .clickable { selected = tab }
                ) {
                    Text(
                        text = tab,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = if (tab == selected) FontWeight.Bold else FontWeight.Normal,
                        color = if (tab == selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }

        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp),
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.primary.copy(alpha = 0.08f)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { player.playList(songs) }
                    .padding(16.dp)
            ) {
                AlbumCover(
                    seed = selected.length,
                    title = selected,
                    modifier = Modifier
                        .width(72.dp)
                        .height(72.dp)
                )
                Spacer(Modifier.width(12.dp))
                Column {
                    Text("$selected · Top 8", style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(6.dp))
                    Text(
                        "点击播放全部 · ${songs.size} 首",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        SectionHeader("榜单曲目", subtitle = selected)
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
            item { Spacer(Modifier.height(12.dp)) }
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
