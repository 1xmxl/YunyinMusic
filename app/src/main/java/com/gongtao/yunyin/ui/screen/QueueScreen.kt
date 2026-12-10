package com.gongtao.yunyin.ui.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import com.gongtao.yunyin.ui.components.EmptyHint
import com.gongtao.yunyin.ui.components.SectionHeader
import com.gongtao.yunyin.ui.components.SongRow

@Composable
fun QueueScreen(navController: NavController, player: PlayerViewModel) {
    val current by player.currentSong.collectAsState()
    val playing by player.isPlaying.collectAsState()
    val queueIds by player.queue.collectAsState()
    val queueSongs = MusicRepository.songsOf(queueIds)
    val candidates = MusicRepository.songs.filter { it.id !in queueIds }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        AppTopBar(
            title = "播放队列",
            subtitle = "${queueSongs.size} 首待播放",
            onBack = { navController.popBackStack() },
            actions = {
                TextButton(onClick = { player.clearQueue() }) { Text("清空") }
            }
        )
        SectionHeader("即将播放", subtitle = "点击歌曲立即播放")
        LazyColumn(modifier = Modifier.weight(1f)) {
            if (queueSongs.isEmpty()) {
                item { EmptyHint("队列为空，去曲库添加歌曲吧") }
            }
            itemsIndexed(queueSongs, key = { _, song -> song.id }) { index, song ->
                Row(verticalAlignment = Alignment.CenterVertically) {
                    SongRow(
                        song = song,
                        modifier = Modifier.weight(1f),
                        index = index,
                        isCurrent = current.id == song.id,
                        isPlaying = playing,
                        onClick = { player.playSong(song, queueSongs) }
                    )
                    IconButton(onClick = { player.removeFromQueue(song.id) }) {
                        Icon(
                            Icons.Filled.Close,
                            contentDescription = "从队列移除",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
            item {
                SectionHeader("添加到队列", subtitle = "${candidates.size} 首未加入")
            }
            itemsIndexed(candidates, key = { _, song -> song.id }) { _, song ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 2.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    SongRow(
                        song = song,
                        modifier = Modifier.weight(1f),
                        onClick = { player.playSong(song, queueSongs + song) }
                    )
                    IconButton(onClick = { player.addToQueue(song) }) {
                        Icon(Icons.Filled.Add, contentDescription = "加入队列", tint = MaterialTheme.colorScheme.primary)
                    }
                }
            }
            item { Spacer(Modifier.height(16.dp)) }
        }
    }
}
