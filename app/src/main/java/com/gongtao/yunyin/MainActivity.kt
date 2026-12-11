package com.gongtao.yunyin

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.ViewModelProvider
import com.gongtao.yunyin.data.AppSettings
import com.gongtao.yunyin.data.UserPreferences
import com.gongtao.yunyin.navigation.AppNavigation
import com.gongtao.yunyin.player.PlayerViewModel
import com.gongtao.yunyin.ui.theme.YunyinTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val player = ViewModelProvider(this)[PlayerViewModel::class.java]
        val preferences = UserPreferences(this)
        // 读取服务器地址与登录态，并异步同步后端曲库
        player.attach(preferences)

        setContent {
            val settings by preferences.settingsFlow.collectAsState(AppSettings())
            YunyinTheme(darkTheme = settings.darkMode) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    AppNavigation(player = player, preferences = preferences)
                }
            }
        }
    }
}
