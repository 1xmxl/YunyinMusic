package com.gongtao.yunyin.player

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.gongtao.yunyin.data.Comment
import com.gongtao.yunyin.data.LyricsRepository
import com.gongtao.yunyin.data.MusicRepository
import com.gongtao.yunyin.data.Song
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

private val MODE_NAMES = listOf("列表循环", "单曲循环", "随机播放")

/**
 * 全应用共享的播放器状态。
 * 关键约定：点击歌曲一定切换并播放该曲；暂停/继续只能通过播放按钮，
 * 避免“点同一首歌却暂停”这种反直觉行为。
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

    val modeName: String get() = MODE_NAMES[_playMode.value]

    val queueSongs: List<Song> get() = _queue.value.map { MusicRepository.getSong(it) }

    val currentPositionMs: Long get() = (_progress.value * _currentSong.value.durationMs).toLong()

    fun lyricsOfCurrent(): List<com.gongtao.yunyin.data.LyricLine> =
        LyricsRepository.of(_currentSong.value.id)

    init {
        startTicker()
    }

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

    fun toggleFavorite(id: String) {
        _favorites.value = if (_favorites.value.contains(id)) {
            LinkedHashSet(_favorites.value - id)
        } else {
            LinkedHashSet(_favorites.value + id)
        }
    }

    fun togglePlaylistFavorite(id: String) {
        _favoritePlaylists.value = if (_favoritePlaylists.value.contains(id)) {
            LinkedHashSet(_favoritePlaylists.value - id)
        } else {
            LinkedHashSet(_favoritePlaylists.value + id)
        }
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

    fun addComment(songId: String, content: String, user: String = "龚涛2024110509") {
        if (MusicRepository.addComment(songId, content, user) != null) {
            _comments.value = MusicRepository.comments
        }
    }

    fun toggleCommentLike(commentId: String) {
        _likedComments.value = if (_likedComments.value.contains(commentId)) {
            MusicRepository.likeComment(commentId, -1)
            _likedComments.value - commentId
        } else {
            MusicRepository.likeComment(commentId, 1)
            _likedComments.value + commentId
        }
        _comments.value = MusicRepository.comments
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
