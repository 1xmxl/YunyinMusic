package com.gongtao.yunyin.ui.screen

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Alarm
import androidx.compose.material.icons.filled.Comment
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Lyrics
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.QueueMusic
import androidx.compose.material.icons.filled.Repeat
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.gongtao.yunyin.data.formatDuration
import com.gongtao.yunyin.data.paletteFor
import com.gongtao.yunyin.player.PlayerViewModel
import com.gongtao.yunyin.ui.components.AlbumCover
import com.gongtao.yunyin.ui.components.AppTopBar

@Composable
fun PlayerScreen(navController: NavController, player: PlayerViewModel) {
    val song by player.currentSong.collectAsState()
    val playing by player.isPlaying.collectAsState()
    val progress by player.progress.collectAsState()
    val favorites by player.favorites.collectAsState()
    val sleepRemaining by player.sleepRemainingMs.collectAsState()
    var showSleepDialog by remember { mutableStateOf(false) }
    val isFavorite = favorites.contains(song.id)

    val transition = rememberInfiniteTransition(label = "coverRotation")
    val rotation by transition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(14_000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "rotation"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.linearGradient(paletteFor(song.coverSeed).map { Color(it) }))
    ) {
        Box(Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.42f)))

        Column(modifier = Modifier.fillMaxSize()) {
            AppTopBar(
                title = "正在播放",
                subtitle = "${song.artist} · ${song.album}",
                onBack = { navController.popBackStack() },
                actions = {
                    IconButton(onClick = { navController.navigate("queue") }) {
                        Icon(Icons.Filled.QueueMusic, contentDescription = "播放队列", tint = Color.White)
                    }
                    IconButton(onClick = { navController.navigate("lyrics") }) {
                        Icon(Icons.Filled.Lyrics, contentDescription = "歌词", tint = Color.White)
                    }
                    IconButton(onClick = { navController.navigate("comments/${song.id}") }) {
                        Icon(Icons.Filled.Comment, contentDescription = "评论", tint = Color.White)
                    }
                }
            )

            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(horizontal = 28.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Spacer(Modifier.height(10.dp))
                Box(
                    modifier = Modifier
                        .size(270.dp)
                        .rotate(if (playing) rotation else 0f),
                    contentAlignment = Alignment.Center
                ) {
                    AlbumCover(
                        seed = song.coverSeed,
                        title = song.title,
                        modifier = Modifier
                            .size(250.dp)
                            .clip(CircleShape),
                        shape = CircleShape
                    )
                    Box(
                        Modifier
                            .size(58.dp)
                            .clip(CircleShape)
                            .background(Color.Black.copy(alpha = 0.25f))
                    )
                    Box(
                        Modifier
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(Color.White)
                    )
                }

                Spacer(Modifier.height(30.dp))
                Text(
                    song.title,
                    color = Color.White,
                    style = MaterialTheme.typography.headlineLarge,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    "${song.artist} · ${song.album}",
                    color = Color.White.copy(alpha = 0.8f),
                    style = MaterialTheme.typography.bodyMedium
                )

                Spacer(Modifier.height(26.dp))
                Slider(
                    value = progress,
                    onValueChange = { player.seek(it) },
                    modifier = Modifier.fillMaxWidth(),
                    colors = SliderDefaults.colors(
                        thumbColor = Color.White,
                        activeTrackColor = Color.White,
                        inactiveTrackColor = Color.White.copy(alpha = 0.3f)
                    )
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = androidx.compose.foundation.layout.Arrangement.SpaceBetween
                ) {
                    Text(formatDuration((progress * song.durationMs).toLong()), color = Color.White.copy(alpha = 0.85f), style = MaterialTheme.typography.labelSmall)
                    Text(formatDuration(song.durationMs), color = Color.White.copy(alpha = 0.85f), style = MaterialTheme.typography.labelSmall)
                }

                Spacer(Modifier.height(18.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = androidx.compose.foundation.layout.Arrangement.SpaceEvenly
                ) {
                    IconButton(onClick = { player.cycleMode() }) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(Icons.Filled.Repeat, contentDescription = "播放模式", tint = Color.White)
                            Text(player.modeName, color = Color.White.copy(alpha = 0.8f), style = MaterialTheme.typography.labelSmall)
                        }
                    }
                    IconButton(onClick = { player.prev() }, modifier = Modifier.size(56.dp)) {
                        Icon(Icons.Filled.SkipPrevious, contentDescription = "上一首", tint = Color.White, modifier = Modifier.size(36.dp))
                    }
                    IconButton(
                        onClick = { player.togglePlay() },
                        modifier = Modifier
                            .size(72.dp)
                            .clip(CircleShape)
                            .background(Color.White)
                    ) {
                        Icon(
                            imageVector = if (playing) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                            contentDescription = "播放或暂停",
                            tint = Color(0xFFE62429),
                            modifier = Modifier.size(40.dp)
                        )
                    }
                    IconButton(onClick = { player.next() }, modifier = Modifier.size(56.dp)) {
                        Icon(Icons.Filled.SkipNext, contentDescription = "下一首", tint = Color.White, modifier = Modifier.size(36.dp))
                    }
                    IconButton(onClick = { player.toggleFavorite(song.id) }) {
                        Icon(
                            imageVector = if (isFavorite) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                            contentDescription = "收藏",
                            tint = if (isFavorite) Color(0xFFFFD1D1) else Color.White
                        )
                    }
                }

                Spacer(Modifier.height(10.dp))
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(20.dp))
                        .background(Color.Black.copy(alpha = 0.22f))
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = { showSleepDialog = true }) {
                        Icon(Icons.Filled.Alarm, contentDescription = "睡眠定时", tint = Color.White)
                    }
                    Text(
                        if (sleepRemaining > 0) "定时关闭 ${sleepRemaining / 60_000} 分钟" else "睡眠定时",
                        color = Color.White,
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Spacer(Modifier.width(12.dp))
                    IconButton(onClick = { navController.navigate("lyrics") }) {
                        Icon(Icons.Filled.Lyrics, contentDescription = "查看歌词", tint = Color.White)
                    }
                    Text("查看歌词", color = Color.White, style = MaterialTheme.typography.bodyMedium)
                }
            }
        }
    }

    if (showSleepDialog) {
        AlertDialog(
            onDismissRequest = { showSleepDialog = false },
            title = { Text("睡眠定时") },
            text = {
                Column {
                    Text("到时间后自动暂停播放")
                    Spacer(Modifier.height(8.dp))
                    listOf(0, 15, 30, 45, 60).forEach { minutes ->
                        TextButton(onClick = {
                            player.setSleepMinutes(minutes)
                            showSleepDialog = false
                        }) {
                            Text(if (minutes == 0) "关闭定时" else "$minutes 分钟后暂停")
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showSleepDialog = false }) { Text("取消") }
            }
        )
    }
}
