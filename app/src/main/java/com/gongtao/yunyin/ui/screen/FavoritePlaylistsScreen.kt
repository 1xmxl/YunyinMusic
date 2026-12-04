package com.gongtao.yunyin.ui.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
import com.gongtao.yunyin.ui.components.AlbumCover
import com.gongtao.yunyin.ui.components.AppTopBar
import com.gongtao.yunyin.ui.components.EmptyHint
import com.gongtao.yunyin.ui.components.SectionHeader

@Composable
fun FavoritePlaylistsScreen(navController: NavController, player: PlayerViewModel) {
    val favoriteIds by player.favoritePlaylists.collectAsState()
    val playlists = MusicRepository.playlists.filter { favoriteIds.contains(it.id) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        AppTopBar(
            title = "我的歌单",
            subtitle = "已收藏 ${playlists.size} 个歌单",
            onBack = { navController.popBackStack() }
        )
        SectionHeader("收藏的歌单", subtitle = "点击查看详情")
        LazyColumn(modifier = Modifier.weight(1f)) {
            if (playlists.isEmpty()) {
                item { EmptyHint("还没有收藏歌单，去歌单广场逛逛吧") }
            }
            items(playlists, key = { it.id }) { playlist ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 18.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    AlbumCover(
                        seed = playlist.coverSeed,
                        title = playlist.name,
                        modifier = Modifier.size(56.dp)
                    )
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(playlist.name, style = MaterialTheme.typography.bodyLarge)
                        Spacer(Modifier.height(3.dp))
                        Text(
                            "${playlist.category} · ${playlist.playCount}次播放",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    TextButton(onClick = { navController.navigate("playlist/${playlist.id}") }) { Text("查看") }
                }
            }
        }
    }
}
