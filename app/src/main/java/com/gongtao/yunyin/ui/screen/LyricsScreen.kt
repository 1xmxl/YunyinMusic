package com.gongtao.yunyin.ui.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.gongtao.yunyin.data.LyricsRepository
import com.gongtao.yunyin.data.formatDuration
import com.gongtao.yunyin.data.paletteFor
import com.gongtao.yunyin.player.PlayerViewModel
import com.gongtao.yunyin.ui.components.AppTopBar

@Composable
fun LyricsScreen(navController: NavController, player: PlayerViewModel) {
    val song by player.currentSong.collectAsState()
    val progress by player.progress.collectAsState()
    val playing by player.isPlaying.collectAsState()
    val lines = player.lyricsOfCurrent()
    val positionMs = (progress * song.durationMs).toLong()
    val currentIndex = LyricsRepository.currentIndex(lines, positionMs)
    val listState = rememberLazyListState()

    LaunchedEffect(currentIndex) {
        if (currentIndex >= 0) {
            listState.animateScrollToItem(currentIndex, scrollOffset = -160)
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.linearGradient(paletteFor(song.coverSeed).map { Color(it) }))
    ) {
        Box(Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.45f)))
        Column(modifier = Modifier.fillMaxSize()) {
            AppTopBar(
                title = "歌词",
                subtitle = "${song.title} · ${song.artist}",
                onBack = { navController.popBackStack() }
            )
            LazyColumn(
                state = listState,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                item { Spacer(Modifier.height(140.dp)) }
                itemsIndexed(lines, key = { _, line -> line.timeMs }) { index, line ->
                    val active = index == currentIndex
                    Text(
                        text = line.text,
                        color = if (active) Color.White else Color.White.copy(alpha = 0.45f),
                        style = if (active) MaterialTheme.typography.titleLarge else MaterialTheme.typography.bodyLarge,
                        fontWeight = if (active) FontWeight.Bold else FontWeight.Normal,
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { player.seekTo(line.timeMs) }
                            .padding(horizontal = 28.dp, vertical = 12.dp)
                    )
                }
                item { Spacer(Modifier.height(140.dp)) }
            }
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                contentAlignment = Alignment.Center
            ) {
                IconButton(onClick = { player.togglePlay() }) {
                    Icon(
                        imageVector = if (playing) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                        contentDescription = "播放或暂停",
                        tint = Color.White,
                        modifier = Modifier.size(40.dp)
                    )
                }
            }
            Text(
                "${formatDuration(positionMs)} / ${formatDuration(song.durationMs)} · 点击歌词可跳转到该句",
                color = Color.White.copy(alpha = 0.7f),
                style = MaterialTheme.typography.labelSmall,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp),
                textAlign = TextAlign.Center
            )
        }
    }
}
