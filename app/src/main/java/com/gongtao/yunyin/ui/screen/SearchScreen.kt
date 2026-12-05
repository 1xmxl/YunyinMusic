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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.gongtao.yunyin.data.AppSettings
import com.gongtao.yunyin.data.MusicRepository
import com.gongtao.yunyin.data.UserPreferences
import com.gongtao.yunyin.player.PlayerViewModel
import com.gongtao.yunyin.ui.components.AppTopBar
import com.gongtao.yunyin.ui.components.EmptyHint
import com.gongtao.yunyin.ui.components.SectionHeader
import com.gongtao.yunyin.ui.components.SongRow
import kotlinx.coroutines.launch

@Composable
fun SearchScreen(
    navController: NavController,
    player: PlayerViewModel,
    preferences: UserPreferences
) {
    var query by remember { mutableStateOf("") }
    var submitted by remember { mutableStateOf("") }
    val settings by preferences.settingsFlow.collectAsState(AppSettings())
    val scope = rememberCoroutineScope()
    val hotWords = listOf("晴天", "孤勇者", "起风了", "Beyond", "民谣")
    val songs = MusicRepository.search(submitted)
    val playlists = MusicRepository.searchPlaylists(submitted)
    val favorites by player.favorites.collectAsState()
    val current by player.currentSong.collectAsState()
    val playing by player.isPlaying.collectAsState()

    fun doSearch(word: String) {
        val key = word.trim()
        if (key.isEmpty()) return
        query = key
        submitted = key
        scope.launch { preferences.addSearchHistory(key) }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        AppTopBar(title = "搜索", subtitle = "发现你想听的", onBack = { navController.popBackStack() })
        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
            placeholder = { Text("搜索音乐、歌手、歌单") },
            singleLine = true,
            shape = RoundedCornerShape(24.dp),
            keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(imeAction = ImeAction.Search),
            keyboardActions = androidx.compose.foundation.text.KeyboardActions(onSearch = { doSearch(query) }),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
        )
        Spacer(Modifier.height(6.dp))
        Button(
            onClick = { doSearch(query) },
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            shape = RoundedCornerShape(20.dp)
        ) { Text("搜索") }

        LazyColumn(modifier = Modifier.weight(1f)) {
            if (submitted.isBlank()) {
                item {
                    SectionHeader("热门搜索", subtitle = "大家都在听")
                    Row(
                        modifier = Modifier.padding(horizontal = 18.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        hotWords.forEach { word ->
                            Text(
                                text = word,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f))
                                    .clickable { doSearch(word) }
                                    .padding(horizontal = 12.dp, vertical = 7.dp),
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                    }
                }
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 18.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("搜索历史", style = MaterialTheme.typography.titleMedium)
                        if (settings.searchHistory.isNotEmpty()) {
                            TextButton(onClick = { scope.launch { preferences.clearSearchHistory() } }) {
                                Icon(Icons.Filled.Delete, contentDescription = null, modifier = Modifier.height(16.dp))
                                Text("清空")
                            }
                        }
                    }
                }
                items(settings.searchHistory, key = { it }) { word ->
                    Text(
                        text = word,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { doSearch(word) }
                            .padding(horizontal = 22.dp, vertical = 10.dp),
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            } else {
                item { SectionHeader("单曲 · ${songs.size} 首", subtitle = "点击即可播放") }
                if (songs.isEmpty()) {
                    item { EmptyHint("没有找到相关歌曲，换个关键词试试") }
                }
                items(songs, key = { it.id }) { song ->
                    SongRow(
                        song = song,
                        isFavorite = favorites.contains(song.id),
                        isCurrent = current.id == song.id,
                        isPlaying = playing,
                        onClick = { player.playSong(song, songs) },
                        onFavorite = { player.toggleFavorite(song.id) }
                    )
                }
                item { SectionHeader("相关歌单 · ${playlists.size} 个") }
                items(playlists, key = { it.id }) { playlist ->
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { navController.navigate("playlist/${playlist.id}") }
                            .padding(horizontal = 22.dp, vertical = 11.dp)
                    ) {
                        Text(playlist.name, style = MaterialTheme.typography.bodyLarge)
                        Spacer(Modifier.height(3.dp))
                        Text(
                            "${playlist.category} · ${playlist.playCount}人收藏",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}
