package com.gongtao.yunyin.player

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.gongtao.yunyin.data.Comment
import com.gongtao.yunyin.data.LyricsRepository
import com.gongtao.yunyin.data.MusicRepository
import com.gongtao.yunyin.data.Song
import com.gongtao.yunyin.data.UserPreferences
import com.gongtao.yunyin.data.remote.ApiClient
import com.gongtao.yunyin.data.remote.ApiException
import com.gongtao.yunyin.data.remote.YunyinApi
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private val MODE_NAMES = listOf("列表循环", "单曲循环", "随机播放")

/** 与后端的连接状态，界面用它显示「已连接 / 离线」。 */
enum class ServerStatus { UNKNOWN, CHECKING, ONLINE, OFFLINE }

data class ServerState(
    val status: ServerStatus = ServerStatus.UNKNOWN,
    val message: String = "尚未连接服务器",
    val songCount: Int = 0
) {
    val online: Boolean get() = status == ServerStatus.ONLINE
}

/**
 * 全应用共享的播放器状态 + 服务端数据同步。
 *
 * <p>播放相关逻辑保持纯本地（演示时不断网也能放），
 * 曲库 / 评论 / 收藏 / 登录则走后端接口：
 * 后端可用时用服务器数据覆盖内置数据，不可用时自动退回离线模式。
 */
class PlayerViewModel : ViewModel() {

    private val _currentSong = MutableStateFlow(MusicRepository.songs.first())
    val currentSong: StateFlow<Song> = _currentSong.asStateFlow()

    private val _isPlaying = MutableStateFlow(false)
    val isPlaying: StateFlow<Boolean> = _isPlaying.asStateFlow()

    private val _progress = MutableStateFlow(0f)
    val progress: StateFlow<Float> = _progress.asStateFlow()

    private val _queue = MutableStateFlow(MusicRepository.songs.map { it.id })
    val queue: StateFlow<List<String>> = _queue.asStateFlow()

    private val _favorites = MutableStateFlow<Set<String>>(LinkedHashSet(listOf("s01", "s04", "s11")))
    val favorites: StateFlow<Set<String>> = _favorites.asStateFlow()

    private val _favoritePlaylists = MutableStateFlow<Set<String>>(LinkedHashSet(listOf("p01", "p03")))
    val favoritePlaylists: StateFlow<Set<String>> = _favoritePlaylists.asStateFlow()

    private val _recent = MutableStateFlow(listOf("s01", "s02", "s03", "s05"))
    val recent: StateFlow<List<String>> = _recent.asStateFlow()

    private val _playMode = MutableStateFlow(0)
    val playMode: StateFlow<Int> = _playMode.asStateFlow()

    private val _comments = MutableStateFlow(MusicRepository.comments)
    val comments: StateFlow<List<Comment>> = _comments.asStateFlow()

    private val _likedComments = MutableStateFlow<Set<String>>(emptySet())
    val likedComments: StateFlow<Set<String>> = _likedComments.asStateFlow()

    private val _sleepRemainingMs = MutableStateFlow(0L)
    val sleepRemainingMs: StateFlow<Long> = _sleepRemainingMs.asStateFlow()

    private val _autoPlayNext = MutableStateFlow(true)
    val autoPlayNext: StateFlow<Boolean> = _autoPlayNext.asStateFlow()

    // ---------------- 服务端状态 ----------------

    private val _serverState = MutableStateFlow(ServerState())
    val serverState: StateFlow<ServerState> = _serverState.asStateFlow()

    private val _syncing = MutableStateFlow(false)
    val syncing: StateFlow<Boolean> = _syncing.asStateFlow()

    private val _userId = MutableStateFlow(0L)
    val userId: StateFlow<Long> = _userId.asStateFlow()

    private val _userName = MutableStateFlow("")
    val userName: StateFlow<String> = _userName.asStateFlow()

    private lateinit var preferences: UserPreferences
    private var attached = false

    val modeName: String get() = MODE_NAMES[_playMode.value]

    val queueSongs: List<Song> get() = _queue.value.map { MusicRepository.getSong(it) }

    val currentPositionMs: Long get() = (_progress.value * _currentSong.value.durationMs).toLong()

    /** 评论时展示的昵称：已登录用账号昵称，否则用游客名。 */
    val commentAuthor: String get() = _userName.value.ifBlank { "龚涛2024110509" }

    fun lyricsOfCurrent(): List<com.gongtao.yunyin.data.LyricLine> =
        LyricsRepository.of(_currentSong.value.id)

    init {
        startTicker()
    }

    // ---------------- 初始化与同步 ----------------

    /**
     * MainActivity 创建 DataStore 后调用一次：读取服务器地址 / 登录态，
     * 然后立刻拉一次服务器数据。
     */
    fun attach(prefs: UserPreferences) {
        if (attached) return
        attached = true
        preferences = prefs
        viewModelScope.launch {
            val settings = prefs.settingsFlow.first()
            ApiClient.baseUrl = settings.serverUrl.ifBlank { com.gongtao.yunyin.data.DEFAULT_SERVER_URL }
            ApiClient.token = settings.token.ifBlank { null }
            _userId.value = settings.userId
            _userName.value = if (settings.loggedIn) settings.nickname else ""

            syncFromServer()
            if (settings.loggedIn && settings.userId > 0) loadFavorites()
        }
    }

    /** 全量同步：健康检查 → 歌曲 / 歌单 / 分类 / 榜单 / 评论。 */
    fun syncFromServer() {
        viewModelScope.launch {
            if (_syncing.value) return@launch
            _syncing.value = true
            _serverState.value = ServerState(ServerStatus.CHECKING, "正在连接服务器…")
            try {
                val healthy = YunyinApi.health()
                if (!healthy) throw ApiException("服务器返回状态异常")

                val songs = YunyinApi.songs()
                val playlists = YunyinApi.playlists()
                val categories = runCatching { YunyinApi.categories() }
                    .getOrDefault(MusicRepository.defaultCategories)
                val rankings = loadRankings()
                val comments = loadAllComments(songs)

                withContext(Dispatchers.Main) {
                    MusicRepository.install(
                        newSongs = songs,
                        newPlaylists = playlists,
                        newCategories = categories,
                        newRankings = rankings,
                        newComments = comments
                    )
                    _comments.value = MusicRepository.comments
                    // 内置歌曲对象已被替换成服务器对象，按 id 重新取一次，播放进度不受影响
                    _currentSong.value = MusicRepository.getSong(_currentSong.value.id)
                    _queue.value = _queue.value.filter { id -> MusicRepository.songs.any { it.id == id } }
                        .ifEmpty { MusicRepository.songs.map { it.id } }
                    _serverState.value = ServerState(
                        ServerStatus.ONLINE,
                        "已连接服务器 · ${songs.size} 首歌曲",
                        songs.size
                    )
                }
            } catch (e: ApiException) {
                _serverState.value = ServerState(
                    ServerStatus.OFFLINE,
                    e.message ?: "服务器不可用，当前为离线演示模式"
                )
            } catch (e: Exception) {
                _serverState.value = ServerState(
                    ServerStatus.OFFLINE,
                    "同步失败：${e.message ?: e.javaClass.simpleName}"
                )
            } finally {
                _syncing.value = false
            }
        }
    }

    private suspend fun loadRankings(): Map<String, List<String>> = coroutineScope {
        val hot = async { runCatching { YunyinApi.ranking("hot") }.getOrDefault(emptyList()) }
        val soaring = async { runCatching { YunyinApi.ranking("soaring") }.getOrDefault(emptyList()) }
        val fresh = async { runCatching { YunyinApi.ranking("new") }.getOrDefault(emptyList()) }
        mapOf(
            "热歌榜" to hot.await().map { it.id },
            "飙升榜" to soaring.await().map { it.id },
            "新歌榜" to fresh.await().map { it.id }
        ).filterValues { it.isNotEmpty() }
    }

    private suspend fun loadAllComments(songs: List<Song>): List<Comment> = coroutineScope {
        songs.map { song ->
            async { runCatching { YunyinApi.comments(song.id) }.getOrDefault(emptyList()) }
        }.flatMap { it.await() }
    }

    // ---------------- 账号 ----------------

    /** 登录。成功返回昵称，失败抛出 ApiException（message 可直接提示用户）。 */
    suspend fun login(username: String, password: String): String {
        val result = YunyinApi.login(username.trim(), password)
        ApiClient.token = result.token
        _userId.value = result.userId
        _userName.value = result.nickname
        preferences.saveSession(result.token, result.userId, result.username, result.nickname)
        loadFavoritesNow()
        return result.nickname
    }

    /** 注册并直接登录。 */
    suspend fun register(username: String, password: String, nickname: String): String {
        val result = YunyinApi.register(username.trim(), password, nickname.ifBlank { username.trim() })
        ApiClient.token = result.token
        _userId.value = result.userId
        _userName.value = result.nickname
        preferences.saveSession(result.token, result.userId, result.username, result.nickname)
        loadFavoritesNow()
        return result.nickname
    }

    /** 离线演示用：不连后端，仅在本机标记登录。 */
    fun loginOffline(nickname: String) {
        _userName.value = nickname
        viewModelScope.launch { preferences.setNickname(nickname) }
    }

    fun logout() {
        viewModelScope.launch {
            preferences.clearSession()
            ApiClient.token = null
            _userId.value = 0
            _userName.value = ""
            _favorites.value = LinkedHashSet()
        }
    }

    fun updateServerUrl(url: String, onDone: (Boolean, String) -> Unit = { _, _ -> }) {
        val normalized = url.trim().trimEnd('/')
        if (!normalized.startsWith("http://") && !normalized.startsWith("https://")) {
            onDone(false, "地址需以 http:// 或 https:// 开头")
            return
        }
        viewModelScope.launch {
            preferences.setServerUrl(normalized)
            ApiClient.baseUrl = normalized
            val ok = runCatching { YunyinApi.health() }.getOrDefault(false)
            onDone(ok, if (ok) "连接成功" else "连接失败，请检查后端是否启动、地址是否正确")
            if (ok) syncFromServer()
        }
    }

    /** 服务器地址是否已配置（给设置页展示用）。 */
    fun currentBaseUrl(): String = ApiClient.baseUrl

    // ---------------- 收藏 ----------------

    private fun loadFavorites() {
        viewModelScope.launch { loadFavoritesNow() }
    }

    private suspend fun loadFavoritesNow() {
        val uid = _userId.value
        if (uid <= 0) return
        runCatching { YunyinApi.favorites(uid) }.onSuccess { list ->
            withContext(Dispatchers.Main) {
                _favorites.value = LinkedHashSet(list.map { it.id })
            }
        }
    }

    /** 手动刷新收藏（收藏页下拉 / 登录后）。 */
    fun refreshFavorites() = loadFavorites()

    fun toggleFavorite(id: String) {
        val adding = !_favorites.value.contains(id)
        _favorites.value = if (adding) {
            LinkedHashSet(_favorites.value + id)
        } else {
            LinkedHashSet(_favorites.value - id)
        }
        val uid = _userId.value
        if (uid <= 0) return
        viewModelScope.launch {
            runCatching { YunyinApi.setFavorite(uid, id, adding) }.onFailure {
                // 同步失败则回滚，避免本地与服务端不一致
                withContext(Dispatchers.Main) {
                    _favorites.value = if (adding) {
                        LinkedHashSet(_favorites.value - id)
                    } else {
                        LinkedHashSet(_favorites.value + id)
                    }
                }
            }
        }
    }

    fun togglePlaylistFavorite(id: String) {
        _favoritePlaylists.value = if (_favoritePlaylists.value.contains(id)) {
            LinkedHashSet(_favoritePlaylists.value - id)
        } else {
            LinkedHashSet(_favoritePlaylists.value + id)
        }
    }

    // ---------------- 评论 ----------------

    /** 先本地插入（界面立刻可见），已登录且在线时再提交到服务器并刷新该曲评论。 */
    fun addComment(songId: String, content: String, user: String = commentAuthor) {
        val text = content.trim()
        if (text.isEmpty()) return
        MusicRepository.addComment(songId, text, user)
        _comments.value = MusicRepository.comments

        if (_serverState.value.online) {
            viewModelScope.launch {
                runCatching { YunyinApi.addComment(songId, text, user) }
                    .onSuccess { refreshComments(songId) }
            }
        }
    }

    fun toggleCommentLike(commentId: String) {
        val liked = _likedComments.value.contains(commentId)
        MusicRepository.likeComment(commentId, if (liked) -1 else 1)
        _likedComments.value = if (liked) _likedComments.value - commentId else _likedComments.value + commentId
        _comments.value = MusicRepository.comments

        if (!_serverState.value.online) return
        viewModelScope.launch {
            runCatching { YunyinApi.like(commentId, !liked) }.onSuccess { fresh ->
                withContext(Dispatchers.Main) { MusicRepository.replaceComment(fresh) }
                _comments.value = MusicRepository.comments
            }
        }
    }

    /** 拉取某一首歌的最新评论并与其他歌曲的评论合并。 */
    fun refreshComments(songId: String) {
        if (!_serverState.value.online) return
        viewModelScope.launch {
            runCatching { YunyinApi.comments(songId) }.onSuccess { fresh ->
                withContext(Dispatchers.Main) {
                    val others = MusicRepository.comments.filter { it.songId != songId }
                    MusicRepository.setComments(fresh + others)
                    _comments.value = MusicRepository.comments
                }
            }
        }
    }

    // ---------------- 播放 ----------------

    /** 每秒推进进度；睡眠定时到点自动暂停。 */
    private fun startTicker() {
        viewModelScope.launch {
            while (true) {
                delay(1000L)
                if (!_isPlaying.value) continue

                val remaining = _sleepRemainingMs.value
                if (remaining > 0) {
                    val nextRemaining = remaining - 1000L
                    if (nextRemaining <= 0) {
                        _sleepRemainingMs.value = 0L
                        _isPlaying.value = false
                        continue
                    }
                    _sleepRemainingMs.value = nextRemaining
                }

                val duration = _currentSong.value.durationMs.coerceAtLeast(1000L).toFloat()
                val next = _progress.value + 1000f / duration
                if (next >= 1f) onTrackFinished() else _progress.value = next
            }
        }
    }

    private fun onTrackFinished() {
        when (_playMode.value) {
            1 -> _progress.value = 0f
            2 -> playRandom()
            else -> {
                if (_autoPlayNext.value) next() else {
                    _progress.value = 0f
                    _isPlaying.value = false
                }
            }
        }
    }

    private fun playRandom() {
        val ids = _queue.value
        if (ids.isEmpty()) return
        val currentIndex = ids.indexOf(_currentSong.value.id)
        val candidates = ids.indices.filter { it != currentIndex }
        val index = if (candidates.isNotEmpty()) candidates.random() else 0
        switchTo(MusicRepository.getSong(ids[index]))
    }

    private fun switchTo(song: Song) {
        _currentSong.value = song
        _progress.value = 0f
        _isPlaying.value = true
        _recent.value = (listOf(song.id) + _recent.value.filter { it != song.id }).distinct().take(20)
    }

    /**
     * 点击单曲播放。context 传入歌曲所在列表（歌单/搜索结果/收藏），
     * 这样“下一首”才会在当前列表内切歌。
     */
    fun playSong(song: Song, context: List<Song>? = null) {
        if (context != null && context.isNotEmpty()) {
            _queue.value = context.map { it.id }.distinct()
        } else if (!_queue.value.contains(song.id)) {
            _queue.value = _queue.value + song.id
        }
        switchTo(song)
    }

    fun playList(songs: List<Song>, startIndex: Int = 0) {
        if (songs.isEmpty()) return
        _queue.value = songs.map { it.id }.distinct()
        switchTo(songs[startIndex.coerceIn(songs.indices)])
    }

    fun togglePlay() {
        if (_queue.value.isEmpty()) return
        _isPlaying.value = !_isPlaying.value
    }

    fun next() {
        val ids = _queue.value
        if (ids.isEmpty()) return
        val index = ids.indexOf(_currentSong.value.id)
        val nextIndex = if (_playMode.value == 2 && ids.size > 1) {
            val candidates = ids.indices.filter { it != index }
            if (candidates.isNotEmpty()) candidates.random() else 0
        } else {
            (index + 1 + ids.size) % ids.size
        }
        switchTo(MusicRepository.getSong(ids[nextIndex]))
    }

    fun prev() {
        val ids = _queue.value
        if (ids.isEmpty()) return
        // 播放超过 3% 时，上一首先回到本曲开头（常见播放器行为）
        if (_progress.value > 0.03f) {
            _progress.value = 0f
            return
        }
        val index = ids.indexOf(_currentSong.value.id)
        val prevIndex = if (index <= 0) ids.lastIndex else index - 1
        switchTo(MusicRepository.getSong(ids[prevIndex]))
    }

    fun seek(fraction: Float) {
        _progress.value = fraction.coerceIn(0f, 1f)
    }

    fun seekTo(positionMs: Long) {
        val duration = _currentSong.value.durationMs.coerceAtLeast(1L)
        _progress.value = (positionMs.toFloat() / duration).coerceIn(0f, 1f)
    }

    fun cycleMode() {
        _playMode.value = (_playMode.value + 1) % MODE_NAMES.size
    }

    fun setAutoPlayNext(value: Boolean) {
        _autoPlayNext.value = value
    }

    /** minutes = 0 表示关闭定时。 */
    fun setSleepMinutes(minutes: Int) {
        _sleepRemainingMs.value = if (minutes > 0) minutes * 60_000L else 0L
    }

    fun addToQueue(song: Song) {
        if (!_queue.value.contains(song.id)) {
            _queue.value = _queue.value + song.id
        }
    }

    fun removeFromQueue(songId: String) {
        val ids = _queue.value.toMutableList()
        val wasCurrent = ids.firstOrNull() == songId || _currentSong.value.id == songId
        ids.remove(songId)
        if (ids.isEmpty()) {
            _queue.value = emptyList()
            _isPlaying.value = false
            return
        }
        _queue.value = ids
        if (wasCurrent) switchTo(MusicRepository.getSong(ids.first()))
    }

    fun clearQueue() {
        _queue.value = listOf(_currentSong.value.id)
    }
}
