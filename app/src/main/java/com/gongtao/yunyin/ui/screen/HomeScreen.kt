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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Headphones
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Whatshot
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.gongtao.yunyin.data.MusicRepository
import com.gongtao.yunyin.player.PlayerViewModel
import com.gongtao.yunyin.ui.components.AppTopBar
import com.gongtao.yunyin.ui.components.GradientPanel
import com.gongtao.yunyin.ui.components.IconPill
import com.gongtao.yunyin.ui.components.MiniPlayer
import com.gongtao.yunyin.ui.components.PlaylistCard
import com.gongtao.yunyin.ui.components.SectionHeader
import com.gongtao.yunyin.ui.components.SongRow

@Composable
fun HomeScreen(navController: NavController, player: PlayerViewModel) {
    val current by player.currentSong.collectAsState()
    val playing by player.isPlaying.collectAsState()
    val progress by player.progress.collectAsState()
    val favorites by player.favorites.collectAsState()
    val recentIds by player.recent.collectAsState()
    val recentSongs = MusicRepository.songsOf(recentIds).take(5)
    val daily = MusicRepository.dailyPlaylist()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        AppTopBar(
            title = "云音",
            subtitle = "听见好音乐",
            actions = {
                IconButton(onClick = { navController.navigate("queue") }) {
                    Icon(Icons.Filled.List, contentDescription = "播放队列")
                }
                IconButton(onClick = { navController.navigate("search") }) {
                    Icon(Icons.Filled.Search, contentDescription = "搜索")
                }
            }
        )

        LazyColumn(modifier = Modifier.weight(1f)) {
            item {
                GradientPanel(
                    seed = 0,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 6.dp)
                ) {
                    Column {
                        Text(
                            "下午好，龚涛",
                            color = Color.White,
                            style = MaterialTheme.typography.headlineLarge,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            "音乐是生活的背景色",
                            color = Color.White.copy(alpha = 0.85f),
                            style = MaterialTheme.typography.bodyMedium
                        )
                        Spacer(Modifier.height(18.dp))
                        Surface(
                            shape = RoundedCornerShape(22.dp),
                            color = Color.White.copy(alpha = 0.92f),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(42.dp)
                                .clip(RoundedCornerShape(22.dp))
                                .clickable { navController.navigate("search") }
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    Icons.Filled.Search,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    "搜索音乐、歌手、歌单",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }

            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 18.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    IconPill(Icons.Filled.Whatshot, "每日推荐") {
                        player.playList(MusicRepository.songsOf(daily))
                        navController.navigate("player")
                    }
                    IconPill(Icons.Filled.List, "歌单广场") { navController.navigate("playlist_square") }
                    IconPill(Icons.Filled.Headphones, "排行榜") { navController.navigate("ranking") }
                    IconPill(Icons.Filled.Search, "发现") { navController.navigate("discover") }
                }
            }

            item {
                SectionHeader("推荐歌单", subtitle = "为你精选的好音乐", actionText = "更多") {
                    navController.navigate("discover")
                }
                Row(modifier = Modifier.padding(horizontal = 18.dp)) {
                    MusicRepository.playlists.take(3).forEach { playlist ->
                        PlaylistCard(playlist = playlist) {
                            navController.navigate("playlist/${playlist.id}")
                        }
                        Spacer(Modifier.width(12.dp))
                    }
                }
            }

            item {
                SectionHeader("最近播放", subtitle = "继续上次没听完的歌", actionText = "全部") {
                    navController.navigate("recent")
                }
            }

            items(recentSongs, key = { it.id }) { song ->
                SongRow(
                    song = song,
                    isFavorite = favorites.contains(song.id),
                    isCurrent = current.id == song.id,
                    isPlaying = playing,
                    onClick = { player.playSong(song, recentSongs) },
                    onFavorite = { player.toggleFavorite(song.id) }
                )
            }

            item { Spacer(Modifier.height(16.dp)) }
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
