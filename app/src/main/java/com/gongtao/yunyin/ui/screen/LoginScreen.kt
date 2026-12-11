package com.gongtao.yunyin.ui.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.gongtao.yunyin.data.AppSettings
import com.gongtao.yunyin.data.UserPreferences
import com.gongtao.yunyin.data.remote.ApiException
import com.gongtao.yunyin.player.PlayerViewModel
import com.gongtao.yunyin.player.ServerStatus
import com.gongtao.yunyin.ui.components.AppTopBar
import kotlinx.coroutines.launch

/**
 * 登录 / 注册页：直接调用后端 /api/auth/login 与 /api/auth/register。
 * 后端没启动时可以点「离线体验」继续用内置数据演示。
 */
@Composable
fun LoginScreen(
    navController: NavController,
    player: PlayerViewModel,
    preferences: UserPreferences
) {
    var account by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var nickname by remember { mutableStateOf("") }
    var isRegister by remember { mutableStateOf(false) }
    var loading by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf("") }
    val settings by preferences.settingsFlow.collectAsState(AppSettings())
    val server by player.serverState.collectAsState()
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        AppTopBar(title = if (isRegister) "注册云音" else "登录云音", onBack = { navController.popBackStack() })
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(horizontal = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(Modifier.height(36.dp))
            Icon(
                Icons.Filled.AccountCircle,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(76.dp)
            )
            Spacer(Modifier.height(20.dp))
            Text(if (isRegister) "创建你的账号" else "欢迎来到云音", style = MaterialTheme.typography.headlineLarge)
            Spacer(Modifier.height(8.dp))
            Text(
                "登录后歌单与收藏会同步到后端数据库",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(28.dp))
            OutlinedTextField(
                value = account,
                onValueChange = { account = it; error = "" },
                label = { Text("用户名") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text),
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(12.dp))
            OutlinedTextField(
                value = password,
                onValueChange = { password = it; error = "" },
                label = { Text("密码") },
                singleLine = true,
                visualTransformation = PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                modifier = Modifier.fillMaxWidth()
            )
            if (isRegister) {
                Spacer(Modifier.height(12.dp))
                OutlinedTextField(
                    value = nickname,
                    onValueChange = { nickname = it },
                    label = { Text("昵称（可选）") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            if (error.isNotEmpty()) {
                Spacer(Modifier.height(10.dp))
                Text(
                    error,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            Spacer(Modifier.height(22.dp))
            Button(
                onClick = {
                    when {
                        account.isBlank() || password.isBlank() -> {
                            error = "请填写用户名和密码"
                        }
                        password.length < 6 -> {
                            error = "密码至少 6 位"
                        }
                        else -> {
                            loading = true
                            error = ""
                            scope.launch {
                                try {
                                    if (isRegister) {
                                        player.register(account, password, nickname)
                                    } else {
                                        player.login(account, password)
                                    }
                                    snackbarHostState.showSnackbar("登录成功，数据已同步")
                                    navController.popBackStack()
                                } catch (e: ApiException) {
                                    error = e.message ?: "请求失败"
                                } catch (e: Exception) {
                                    error = "请求异常：${e.javaClass.simpleName}"
                                } finally {
                                    loading = false
                                }
                            }
                        }
                    }
                },
                enabled = !loading,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                shape = RoundedCornerShape(25.dp)
            ) {
                if (loading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        strokeWidth = 2.dp,
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                    Spacer(Modifier.size(10.dp))
                }
                Text(if (isRegister) "注册并登录" else "登录")
            }

            Spacer(Modifier.height(4.dp))
            TextButton(onClick = { isRegister = !isRegister; error = "" }) {
                Text(if (isRegister) "已有账号？去登录" else "还没有账号？注册一个")
            }

            Spacer(Modifier.weight(1f))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    when (server.status) {
                        ServerStatus.ONLINE -> "服务器已连接 · ${server.songCount} 首歌曲"
                        ServerStatus.OFFLINE -> "服务器未连接"
                        ServerStatus.CHECKING -> "正在连接服务器…"
                        ServerStatus.UNKNOWN -> settings.serverUrl
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = if (server.status == ServerStatus.OFFLINE) {
                        MaterialTheme.colorScheme.error
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    }
                )
                TextButton(onClick = { player.syncFromServer() }) { Text("重试") }
            }
            Text(
                "测试账号：gongtao / 123456",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            TextButton(
                onClick = {
                    scope.launch {
                        player.loginOffline(account.ifBlank { "龚涛2024110509" })
                        preferences.setLoggedIn(true)
                        snackbarHostState.showSnackbar("已进入离线演示模式")
                        navController.popBackStack()
                    }
                }
            ) { Text("服务器没开？先离线体验") }
            Spacer(Modifier.height(8.dp))
            if (settings.loggedIn) {
                TextButton(onClick = {
                    player.logout()
                    scope.launch { snackbarHostState.showSnackbar("已退出登录") }
                }) { Text("退出当前账号") }
            }
        }
        SnackbarHost(hostState = snackbarHostState)
    }
}
