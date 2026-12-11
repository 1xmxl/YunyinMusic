package com.gongtao.yunyin.ui.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.LibraryMusic
import androidx.compose.material.icons.filled.Logout
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.gongtao.yunyin.data.AppSettings
import com.gongtao.yunyin.data.UserPreferences
import com.gongtao.yunyin.player.PlayerViewModel
import com.gongtao.yunyin.player.ServerStatus
import com.gongtao.yunyin.ui.components.AlbumCover
import com.gongtao.yunyin.ui.components.AppTopBar
import com.gongtao.yunyin.ui.theme.BrandRed
import kotlinx.coroutines.launch

@Composable
fun ProfileScreen(
    navController: NavController,
    player: PlayerViewModel,
    preferences: UserPreferences
) {
    val settings by preferences.settingsFlow.collectAsState(AppSettings())
    val favorites by player.favorites.collectAsState()
    val favoritePlaylists by player.favoritePlaylists.collectAsState()
    val recent by player.recent.collectAsState()
    val server by player.serverState.collectAsState()
    val syncing by player.syncing.collectAsState()
    val scope = rememberCoroutineScope()
    var showAbout by remember { mutableStateOf(false) }
    var showEditName by remember { mutableStateOf(false) }
    var draftName by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        AppTopBar(title = "我的", subtitle = "音乐收藏与个人中心")

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp)
                    .clip(MaterialTheme.shapes.large)
                    .background(Brush.linearGradient(listOf(BrandRed, Color(0xFFFF8A65))))
            ) {
                Row(
                    modifier = Modifier.padding(20.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    AlbumCover(
                        seed = 4,
                        title = settings.nickname.take(1),
                        modifier = Modifier
                            .size(66.dp)
                            .clip(CircleShape),
                        shape = CircleShape
                    )
                    Spacer(Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            settings.nickname,
                            color = Color.White,
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            if (settings.loggedIn) "云音会员 · 音乐在路上" else "点击昵称可编辑资料",
                            color = Color.White.copy(alpha = 0.85f),
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                    Icon(
                        Icons.Filled.KeyboardArrowRight,
                        contentDescription = "编辑昵称",
                        tint = Color.White,
                        modifier = Modifier.clickable {
                            draftName = settings.nickname
                            showEditName = true
                        }
                    )
                }
            }

            // 后端连接状态：一眼看出数据来自服务器还是内置演示数据
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                shape = MaterialTheme.shapes.medium,
                color = MaterialTheme.colorScheme.surface
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(
                                when (server.status) {
                                    ServerStatus.ONLINE -> Color(0xFF34C759)
                                    ServerStatus.CHECKING -> Color(0xFFFFB300)
                                    ServerStatus.OFFLINE -> MaterialTheme.colorScheme.error
                                    ServerStatus.UNKNOWN -> Color(0xFFBDBDBD)
                                }
                            )
                    )
                    Spacer(Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            when (server.status) {
                                ServerStatus.ONLINE -> "已连接后端"
                                ServerStatus.CHECKING -> "正在同步数据"
                                ServerStatus.OFFLINE -> "离线模式"
                                ServerStatus.UNKNOWN -> "未连接"
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Medium
                        )
                        Text(
                            server.message,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    TextButton(onClick = { player.syncFromServer() }, enabled = !syncing) {
                        Text(if (syncing) "同步中" else "刷新")
                    }
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 18.dp),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                StatItem("收藏", favorites.size.toString()) { navController.navigate("favorites") }
                StatItem("歌单", favoritePlaylists.size.toString()) { navController.navigate("favorite_playlists") }
                StatItem("最近播放", recent.size.toString()) { navController.navigate("recent") }
                StatItem("本地", "5") { navController.navigate("local") }
            }

            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                shape = MaterialTheme.shapes.large,
                color = MaterialTheme.colorScheme.surface
            ) {
                Column {
                    ProfileItem(Icons.Filled.LibraryMusic, "我的歌单", "${favoritePlaylists.size} 个") { navController.navigate("favorite_playlists") }
                    ProfileItem(Icons.Filled.Favorite, "我喜欢的音乐", "${favorites.size} 首") { navController.navigate("favorites") }
                    ProfileItem(Icons.Filled.History, "最近播放", "${recent.size} 首") { navController.navigate("recent") }
                    ProfileItem(Icons.Filled.Download, "本地音乐", "5 首") { navController.navigate("local") }
                    ProfileItem(Icons.Filled.Settings, "设置", "播放与外观") { navController.navigate("settings") }
                    ProfileItem(Icons.Filled.Info, "关于云音", "版本 1.0") { showAbout = true }
                    if (settings.loggedIn) {
                        ProfileItem(Icons.Filled.Logout, "退出登录", settings.username) {
                            player.logout()
                        }
                    } else {
                        ProfileItem(Icons.Filled.AccountCircle, "登录 / 注册", "") { navController.navigate("login") }
                    }
                }
            }
        }
    }

    if (showAbout) {
        AlertDialog(
            onDismissRequest = { showAbout = false },
            title = { Text("关于云音") },
            text = {
                Text("云音音乐APP · 课程期末作品\n开发者：龚涛 2024110509\n小组成员：兰天浩、李易凡\n基于 Jetpack Compose 实现")
            },
            confirmButton = { TextButton(onClick = { showAbout = false }) { Text("知道了") } }
        )
    }

    if (showEditName) {
        AlertDialog(
            onDismissRequest = { showEditName = false },
            title = { Text("编辑昵称") },
            text = {
                OutlinedTextField(
                    value = draftName,
                    onValueChange = { draftName = it },
                    label = { Text("昵称") },
                    singleLine = true
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    if (draftName.isNotBlank()) {
                        scope.launch { preferences.setNickname(draftName.trim()) }
                    }
                    showEditName = false
                }) { Text("保存") }
            },
            dismissButton = { TextButton(onClick = { showEditName = false }) { Text("取消") } }
        )
    }
}

@Composable
private fun StatItem(label: String, value: String, onClick: () -> Unit) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.clickable { onClick() }
    ) {
        Text(value, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(2.dp))
        Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun ProfileItem(
    icon: ImageVector,
    label: String,
    trailing: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
        Spacer(Modifier.width(14.dp))
        Text(label, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
        if (trailing.isNotEmpty()) {
            Text(
                trailing,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Icon(
            Icons.Filled.KeyboardArrowRight,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
