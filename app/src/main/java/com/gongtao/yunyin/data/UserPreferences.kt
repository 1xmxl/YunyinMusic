package com.gongtao.yunyin.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.settingsDataStore by preferencesDataStore(name = "yunyin_settings")

/**
 * 默认后端地址。
 * 10.0.2.2 是 Android 模拟器访问「宿主机 localhost」的固定别名；
 * 用真机测试时在「设置 - 服务器地址」里改成电脑的局域网 IP，例如 http://192.168.1.8:8080。
 */
const val DEFAULT_SERVER_URL = "http://10.0.2.2:8080"

data class AppSettings(
    val loggedIn: Boolean = false,
    val nickname: String = "龚涛2024110509",
    val autoPlayNext: Boolean = true,
    val highQuality: Boolean = false,
    val notification: Boolean = true,
    val darkMode: Boolean = false,
    val sleepMinutes: Int = 0,
    val searchHistory: List<String> = emptyList(),
    /** 后端地址，可在设置里修改 */
    val serverUrl: String = DEFAULT_SERVER_URL,
    /** 登录后后端返回的 token 与用户 id */
    val token: String = "",
    val userId: Long = 0L,
    val username: String = ""
)

/** 使用 Jetpack DataStore 保存登录状态、设置项与搜索历史，退出应用后仍然保留。 */
class UserPreferences(context: Context) {

    private val dataStore = context.applicationContext.settingsDataStore

    val settingsFlow: Flow<AppSettings> = dataStore.data.map { prefs ->
        AppSettings(
            loggedIn = prefs[KEY_LOGGED_IN] ?: false,
            nickname = prefs[KEY_NICKNAME] ?: "龚涛2024110509",
            autoPlayNext = prefs[KEY_AUTO_PLAY] ?: true,
            highQuality = prefs[KEY_HIGH_QUALITY] ?: false,
            notification = prefs[KEY_NOTIFICATION] ?: true,
            darkMode = prefs[KEY_DARK_MODE] ?: false,
            sleepMinutes = prefs[KEY_SLEEP_MINUTES] ?: 0,
            searchHistory = prefs[KEY_SEARCH_HISTORY]?.split("||")?.filter { it.isNotBlank() } ?: emptyList(),
            serverUrl = prefs[KEY_SERVER_URL] ?: DEFAULT_SERVER_URL,
            token = prefs[KEY_TOKEN] ?: "",
            userId = prefs[KEY_USER_ID] ?: 0L,
            username = prefs[KEY_USERNAME] ?: ""
        )
    }

    suspend fun setLoggedIn(value: Boolean) = dataStore.edit { it[KEY_LOGGED_IN] = value }

    suspend fun setNickname(value: String) = dataStore.edit { it[KEY_NICKNAME] = value }

    suspend fun setAutoPlayNext(value: Boolean) = dataStore.edit { it[KEY_AUTO_PLAY] = value }

    suspend fun setHighQuality(value: Boolean) = dataStore.edit { it[KEY_HIGH_QUALITY] = value }

    suspend fun setNotification(value: Boolean) = dataStore.edit { it[KEY_NOTIFICATION] = value }

    suspend fun setDarkMode(value: Boolean) = dataStore.edit { it[KEY_DARK_MODE] = value }

    suspend fun setSleepMinutes(value: Int) = dataStore.edit { it[KEY_SLEEP_MINUTES] = value }

    suspend fun setServerUrl(value: String) = dataStore.edit { it[KEY_SERVER_URL] = value.trim() }

    /** 登录成功后保存会话，供后续请求带 token 与用户 id。 */
    suspend fun saveSession(token: String, userId: Long, username: String, nickname: String) {
        dataStore.edit { prefs ->
            prefs[KEY_TOKEN] = token
            prefs[KEY_USER_ID] = userId
            prefs[KEY_USERNAME] = username
            prefs[KEY_NICKNAME] = nickname
            prefs[KEY_LOGGED_IN] = true
        }
    }

    /** 退出登录：清掉 token 与用户 id，但保留昵称等本地偏好。 */
    suspend fun clearSession() {
        dataStore.edit { prefs ->
            prefs.remove(KEY_TOKEN)
            prefs.remove(KEY_USER_ID)
            prefs.remove(KEY_USERNAME)
            prefs[KEY_LOGGED_IN] = false
        }
    }

    /** 新关键词置顶、去重，最多保留 8 条。 */
    suspend fun addSearchHistory(keyword: String) {
        val word = keyword.trim()
        if (word.isEmpty()) return
        dataStore.edit { prefs ->
            val old = prefs[KEY_SEARCH_HISTORY]?.split("||")?.filter { it.isNotBlank() } ?: emptyList()
            prefs[KEY_SEARCH_HISTORY] = (listOf(word) + old.filter { it != word }).distinct().take(8).joinToString("||")
        }
    }

    suspend fun clearSearchHistory() = dataStore.edit { it.remove(KEY_SEARCH_HISTORY) }

    private companion object {
        val KEY_LOGGED_IN = booleanPreferencesKey("logged_in")
        val KEY_NICKNAME = stringPreferencesKey("nickname")
        val KEY_AUTO_PLAY = booleanPreferencesKey("auto_play_next")
        val KEY_HIGH_QUALITY = booleanPreferencesKey("high_quality")
        val KEY_NOTIFICATION = booleanPreferencesKey("notification")
        val KEY_DARK_MODE = booleanPreferencesKey("dark_mode")
        val KEY_SLEEP_MINUTES = intPreferencesKey("sleep_minutes")
        val KEY_SEARCH_HISTORY = stringPreferencesKey("search_history")
        val KEY_SERVER_URL = stringPreferencesKey("server_url")
        val KEY_TOKEN = stringPreferencesKey("auth_token")
        val KEY_USER_ID = longPreferencesKey("user_id")
        val KEY_USERNAME = stringPreferencesKey("username")
    }
}
