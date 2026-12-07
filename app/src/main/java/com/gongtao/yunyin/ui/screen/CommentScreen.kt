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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Send
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.gongtao.yunyin.data.MusicRepository
import com.gongtao.yunyin.player.PlayerViewModel
import com.gongtao.yunyin.ui.components.AlbumCover
import com.gongtao.yunyin.ui.components.AppTopBar
import com.gongtao.yunyin.ui.components.EmptyHint
import com.gongtao.yunyin.ui.components.SectionHeader

@Composable
fun CommentScreen(navController: NavController, player: PlayerViewModel, songId: String) {
    var text by remember { mutableStateOf("") }
    val allComments by player.comments.collectAsState()
    val liked by player.likedComments.collectAsState()
    val comments = allComments.filter { it.songId == songId }
    val song = MusicRepository.getSong(songId)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        AppTopBar(title = "评论", subtitle = "${comments.size} 条评论", onBack = { navController.popBackStack() })
        Row(modifier = Modifier.padding(horizontal = 18.dp, vertical = 10.dp)) {
            AlbumCover(seed = song.coverSeed, title = song.title, modifier = Modifier.size(56.dp))
            Spacer(Modifier.width(12.dp))
            Column {
                Text(song.title, style = MaterialTheme.typography.titleMedium)
                Text(
                    "${song.artist} · ${song.album}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        SectionHeader("精彩评论", subtitle = "点击爱心点赞")
        LazyColumn(modifier = Modifier.weight(1f)) {
            if (comments.isEmpty()) {
                item { EmptyHint("还没有评论，来说第一句吧") }
            }
            items(comments, key = { it.id }) { comment ->
                val isLiked = liked.contains(comment.id)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 18.dp, vertical = 10.dp)
                ) {
                    AlbumCover(
                        seed = comment.avatarSeed,
                        title = comment.user.take(1),
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape),
                        shape = CircleShape
                    )
                    Spacer(Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(comment.user, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.primary)
                        Spacer(Modifier.height(4.dp))
                        Text(comment.content, style = MaterialTheme.typography.bodyLarge)
                        Spacer(Modifier.height(6.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                comment.time,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(Modifier.width(12.dp))
                            IconButton(
                                onClick = { player.toggleCommentLike(comment.id) },
                                modifier = Modifier.height(28.dp)
                            ) {
                                Icon(
                                    imageVector = if (isLiked) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                                    contentDescription = "点赞",
                                    tint = if (isLiked) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            Text(
                                "${comment.likes}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = text,
                onValueChange = { text = it },
                placeholder = { Text("留下你的评论…") },
                modifier = Modifier.weight(1f),
                singleLine = true,
                shape = CircleShape
            )
            Spacer(Modifier.width(8.dp))
            IconButton(onClick = {
                if (text.isNotBlank()) {
                    player.addComment(songId, text)
                    text = ""
                }
            }) {
                Icon(Icons.Filled.Send, contentDescription = "发送评论", tint = MaterialTheme.colorScheme.primary)
            }
        }
    }
}
