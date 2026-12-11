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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.gongtao.yunyin.data.AppSettings
import com.gongtao.yunyin.data.UserPreferences
import com.gongtao.yunyin.player.PlayerViewModel
import com.gongtao.yunyin.player.ServerStatus
import com.gongtao.yunyin.ui.components.AppTopBar
import com.gongtao.yunyin.ui.components.SectionHeader
import kotlinx.coroutines.launch

@Composable
fun SettingsScreen(
    navController: NavController,
    preferences: UserPreferences,
    player: PlayerViewModel
) {
    val settings by preferences.settingsFlow.collectAsState(AppSettings())
    val server by player.serverState.collectAsState()
    val scope = rememberCoroutineScope()
    var showServer by remember { mutableStateOf(false) }
    var urlDraft by remember { mutableStateOf("") }
    var testMessage by remember { mutableStateOf("") }
    var testing by remember { mutableStateOf(false) }

    LaunchedEffect(settings.autoPlayNext) {
        player.setAutoPlayNext(settings.autoPlayNext)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        AppTopBar(title = "设置", subtitle = "偏好设置保存在本机", onBack = { navController.popBackStack() })
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
        ) {
            SectionHeader("播放设置", subtitle = "影响当前播放行为")
            SettingSwitch(
                title = "自动播放下一首",
                subtitle = "当前歌曲结束后自动切歌",
                checked = settings.autoPlayNext,
                onCheckedChange = {
                    player.setAutoPlayNext(it)
                    scope.launch { preferences.setAutoPlayNext(it) }
                }
            )
            SettingSwitch(
                title = "高音质模式",
                subtitle = "演示开关，设置会本地保存",
                checked = settings.highQuality,
                onCheckedChange = { scope.launch { preferences.setHighQuality(it) } }
            )

            SectionHeader("睡眠定时", subtitle = "到时间自动暂停播放")
            Row(
                modifier = Modifier.padding(horizontal = 18.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf(0, 15, 30, 45, 60).forEach { minutes ->
                    val selected = settings.sleepMinutes == minutes
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier
                            .clickable {
                                player.setSleepMinutes(minutes)
                                scope.launch { preferences.setSleepMinutes(minutes) }
                            }
                    ) {
                        Text(
                            if (minutes == 0) "关闭" else "$minutes 分",
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            style = MaterialTheme.typography.bodyMedium,
                            color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }

            SectionHeader("服务器与数据", subtitle = "APP 通过 REST 接口读取后端数据")
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp)
                    .clickable {
                        urlDraft = settings.serverUrl
                        testMessage = ""
                        showServer = true
                    },
                shape = MaterialTheme.shapes.medium,
                color = MaterialTheme.colorScheme.surface
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("服务器地址", style = MaterialTheme.typography.bodyLarge)
                        Spacer(Modifier.height(3.dp))
                        Text(
                            settings.serverUrl,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(Modifier.height(3.dp))
                        Text(
                            when (server.status) {
                                ServerStatus.ONLINE -> "已连接 · ${server.message}"
                                ServerStatus.CHECKING -> "连接中…"
                                ServerStatus.OFFLINE -> "未连接：${server.message}"
                                ServerStatus.UNKNOWN -> "未检测"
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = if (server.status == ServerStatus.OFFLINE) {
                                MaterialTheme.colorScheme.error
                            } else {
                                MaterialTheme.colorScheme.primary
                            }
                        )
                    }
                    Text("›", style = MaterialTheme.typography.titleMedium)
                }
            }

            SectionHeader("外观与通用", subtitle = "个性化你的云音")
            SettingSwitch(
                title = "深色模式",
                subtitle = "全局切换明暗主题",
                checked = settings.darkMode,
                onCheckedChange = { scope.launch { preferences.setDarkMode(it) } }
            )
            SettingSwitch(
                title = "消息通知",
                subtitle = "接收新歌和评论提醒",
                checked = settings.notification,
                onCheckedChange = { scope.launch { preferences.setNotification(it) } }
            )

            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp)
                    .clickable { navController.navigate("login") },
                shape = MaterialTheme.shapes.medium,
                color = MaterialTheme.colorScheme.surface
            ) {
                Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text("账号与安全", style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
                    Text(
                        if (settings.loggedIn) "已登录" else "未登录",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.width(8.dp))
                    Text("›", style = MaterialTheme.typography.titleMedium)
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("搜索历史", style = MaterialTheme.typography.bodyLarge)
                TextButton(onClick = { scope.launch { preferences.clearSearchHistory() } }) { Text("清空") }
            }

            Spacer(Modifier.height(24.dp))
            Text(
                "云音音乐 v1.0 · 课程期末作品",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            )
        }
    }

    if (showServer) {
        AlertDialog(
            onDismissRequest = { showServer = false },
            title = { Text("服务器地址") },
            text = {
                Column {
                    Text(
                        "模拟器保持 10.0.2.2，真机改成电脑的局域网 IP（同一 WiFi）。",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(10.dp))
                    OutlinedTextField(
                        value = urlDraft,
                        onValueChange = { urlDraft = it; testMessage = "" },
                        label = { Text("例如 http://192.168.1.8:8080") },
                        singleLine = true
                    )
                    if (testMessage.isNotEmpty()) {
                        Spacer(Modifier.height(8.dp))
                        Text(
                            testMessage,
                            style = MaterialTheme.typography.labelSmall,
                            color = if (testMessage.contains("成功")) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                MaterialTheme.colorScheme.error
                            }
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(
                    enabled = !testing,
                    onClick = {
                        testing = true
                        player.updateServerUrl(urlDraft) { ok, msg ->
                            testing = false
                            testMessage = msg
                            if (ok) showServer = false
                        }
                    }
                ) { Text(if (testing) "测试中…" else "保存并测试") }
            },
            dismissButton = {
                TextButton(onClick = { showServer = false }) { Text("取消") }
            }
        )
    }
}

@Composable
private fun SettingSwitch(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 4.dp),
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surface
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.bodyLarge)
                Spacer(Modifier.height(3.dp))
                Text(
                    subtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Switch(checked = checked, onCheckedChange = onCheckedChange)
        }
    }
}
