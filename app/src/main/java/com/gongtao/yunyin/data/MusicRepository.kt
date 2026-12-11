package com.gongtao.yunyin.data

import androidx.compose.runtime.mutableStateOf
import com.gongtao.yunyin.ui.theme.CoverPalettes
import java.util.Calendar

/** 歌曲实体。coverSeed 决定渐变封面配色，tags 用于搜索匹配。 */
data class Song(
    val id: String,
    val title: String,
    val artist: String,
    val album: String,
    val durationMs: Long,
    val coverSeed: Int,
    val tags: List<String> = emptyList()
)

/** 歌单实体。songIds 顺序即播放顺序。 */
data class Playlist(
    val id: String,
    val name: String,
    val subtitle: String,
    val songIds: List<String>,
    val coverSeed: Int,
    val playCount: String,
    val category: String
)

/** 评论实体。likes 为点赞数，liked 状态由 ViewModel 维护。 */
data class Comment(
    val id: String,
    val songId: String,
    val user: String,
    val avatarSeed: Int,
    val content: String,
    val time: String,
    val likes: Int
)

fun paletteFor(seed: Int): List<Long> = CoverPalettes[Math.abs(seed) % CoverPalettes.size]

fun formatDuration(ms: Long): String {
    val total = (ms / 1000).coerceAtLeast(0)
    return String.format("%02d:%02d", total / 60, total % 60)
}

/**
 * 曲库仓库。
 *
 * <p>数据有两份来源：
 * <ol>
 *   <li>内置演示数据（下面的 defaultXxx），后端没启动时 APP 仍然能完整演示；</li>
 *   <li>后端 REST 接口拉回来的数据，由 PlayerViewModel 在启动时调用 [install] 覆盖。</li>
 * </ol>
 *
 * <p>内部用 Compose 的 mutableStateOf 保存，所以换成服务器数据后，
 * 所有读 [songs] / [playlists] 的界面会自动重组刷新，界面层不需要额外改动。
 */
object MusicRepository {

    val defaultSongs: List<Song> = listOf(
        Song("s01", "晴天", "周杰伦", "叶惠美", 269_000, 0, listOf("华语", "经典", "青春")),
        Song("s02", "起风了", "买辣椒也用券", "起风了", 325_000, 1, listOf("华语", "热门", "治愈")),
        Song("s03", "海阔天空", "Beyond", "乐与怒", 326_000, 2, listOf("粤语", "摇滚", "经典")),
        Song("s04", "孤勇者", "陈奕迅", "孤勇者", 251_000, 3, listOf("华语", "热门", "励志")),
        Song("s05", "稻香", "周杰伦", "魔杰座", 223_000, 4, listOf("华语", "治愈", "童年")),
        Song("s06", "夜曲", "周杰伦", "十一月的萧邦", 228_000, 5, listOf("华语", "经典")),
        Song("s07", "无乐不作", "范逸臣", "无乐不作", 240_000, 6, listOf("华语", "摇滚")),
        Song("s08", "平凡之路", "朴树", "猎户星座", 305_000, 7, listOf("华语", "民谣", "励志")),
        Song("s09", "光年之外", "邓紫棋", "光年之外", 235_000, 2, listOf("华语", "热门")),
        Song("s10", "我怀念的", "孙燕姿", "逆光", 282_000, 0, listOf("华语", "经典", "治愈")),
        Song("s11", "成都", "赵雷", "无法长大", 328_000, 4, listOf("民谣", "治愈", "城市")),
        Song("s12", "蓝白红", "张学友", "蓝白红", 264_000, 1, listOf("粤语", "经典"))
    )

    val defaultPlaylists: List<Playlist> = listOf(
        Playlist("p01", "每日推荐", "根据你的口味实时生成", defaultSongs.map { it.id }, 0, "128.6万", "推荐"),
        Playlist("p02", "华语经典：那些循环过的歌", "一代人的旋律记忆", listOf("s01", "s05", "s06", "s10", "s12"), 1, "89.2万", "华语"),
        Playlist("p03", "深夜emo研究所", "戴上耳机，和自己待一会", listOf("s02", "s08", "s11", "s09"), 4, "64.7万", "心情"),
        Playlist("p04", "摇滚不死", "把音量调到最大", listOf("s03", "s04", "s07"), 2, "42.1万", "摇滚"),
        Playlist("p05", "通勤路上的BGM", "让路上不再无聊", listOf("s02", "s04", "s09", "s01"), 3, "77.3万", "场景"),
        Playlist("p06", "民谣里的故事", "总有一句唱到你", listOf("s08", "s11", "s02"), 7, "35.9万", "民谣"),
        Playlist("p07", "粤语金曲收藏夹", "听懂已是曲中人", listOf("s03", "s12"), 5, "28.4万", "粤语"),
        Playlist("p08", "专注学习白噪音歌单", "安静但不孤单", listOf("s05", "s11", "s06"), 6, "51.6万", "场景")
    )

    val defaultCategories: List<String> = listOf("推荐", "华语", "心情", "摇滚", "场景", "民谣", "粤语")

    private val defaultComments = listOf(
        Comment("c01", "s01", "小桥流水", 1, "前奏一响，整个夏天都回来了。", "2小时前", 128),
        Comment("c02", "s01", "听见风", 2, "这首歌陪我走过了整个高三。", "5小时前", 86),
        Comment("c03", "s01", "MOS", 3, "歌词本翻到泛黄，还是会跟着唱。", "昨天", 45),
        Comment("c04", "s02", "一只小海豚", 4, "风起的时候，就想听这首歌。", "1小时前", 233),
        Comment("c05", "s02", "星河", 5, "副歌部分真的太顶了！", "3天前", 67),
        Comment("c06", "s04", "打工人", 6, "每次想放弃的时候都会听一遍。", "今天", 302),
        Comment("c07", "s08", "路过的风", 7, "平凡才是唯一的答案。", "昨天", 91),
        Comment("c08", "s11", "小酒馆", 0, "成都，带不走的只有你。", "4天前", 154)
    )

    /** 榜单：key 与界面上的 Tab 文案保持一致，value 是歌曲 id 顺序。 */
    private val defaultRankings: Map<String, List<String>> = mapOf(
        "飙升榜" to listOf("s02", "s04", "s09", "s01", "s08", "s11", "s03", "s05"),
        "新歌榜" to listOf("s09", "s04", "s02", "s07", "s12", "s08", "s01", "s11"),
        "热歌榜" to listOf("s01", "s04", "s02", "s03", "s09", "s05", "s11", "s06")
    )

    private val songState = mutableStateOf(defaultSongs)
    private val playlistState = mutableStateOf(defaultPlaylists)
    private val categoryState = mutableStateOf(defaultCategories)
    private val commentState = mutableStateOf(defaultComments)
    private val rankingState = mutableStateOf(defaultRankings)

    val songs: List<Song> get() = songState.value
    val playlists: List<Playlist> get() = playlistState.value
    val categories: List<String> get() = categoryState.value
    val comments: List<Comment> get() = commentState.value

    /** 用服务器数据整体替换曲库。songs 为空时保持内置数据，避免接口异常导致白屏。 */
    fun install(
        newSongs: List<Song> = emptyList(),
        newPlaylists: List<Playlist> = emptyList(),
        newCategories: List<String> = emptyList(),
        newRankings: Map<String, List<String>> = emptyMap(),
        newComments: List<Comment>? = null
    ) {
        if (newSongs.isNotEmpty()) songState.value = newSongs
        if (newPlaylists.isNotEmpty()) playlistState.value = newPlaylists
        if (newCategories.isNotEmpty()) categoryState.value = newCategories
        if (newRankings.isNotEmpty()) {
            // 服务器缺某个榜单时，保留内置的兜底顺序
            rankingState.value = defaultRankings + newRankings
        }
        if (newComments != null) commentState.value = newComments
    }

    fun setComments(list: List<Comment>) {
        commentState.value = list
    }

    fun getSong(id: String): Song =
        songs.firstOrNull { it.id == id } ?: defaultSongs.firstOrNull { it.id == id } ?: songs.firstOrNull() ?: defaultSongs.first()

    fun getPlaylist(id: String): Playlist =
        playlists.firstOrNull { it.id == id } ?: defaultPlaylists.first()

    fun songsOf(playlist: Playlist): List<Song> = playlist.songIds.map(::getSong)

    fun songsOf(ids: List<String>): List<Song> = ids.map(::getSong)

    /** 每日推荐：按星期几旋转歌曲顺序，保证每天打开看到的推荐不同。 */
    fun dailyPlaylist(): Playlist {
        val base = playlists.firstOrNull() ?: defaultPlaylists.first()
        if (base.songIds.isEmpty()) return base
        val offset = Calendar.getInstance().get(Calendar.DAY_OF_WEEK) % base.songIds.size
        val rotated = base.songIds.drop(offset) + base.songIds.take(offset)
        return base.copy(songIds = rotated)
    }

    fun search(query: String): List<Song> {
        val key = query.trim()
        if (key.isEmpty()) return emptyList()
        return songs.filter {
            it.title.contains(key, ignoreCase = true) ||
                it.artist.contains(key, ignoreCase = true) ||
                it.album.contains(key, ignoreCase = true) ||
                it.tags.any { tag -> tag.contains(key, ignoreCase = true) }
        }
    }

    fun searchPlaylists(query: String): List<Playlist> {
        val key = query.trim()
        if (key.isEmpty()) return emptyList()
        return playlists.filter {
            it.name.contains(key, ignoreCase = true) || it.category.contains(key, ignoreCase = true)
        }
    }

    fun commentsOf(songId: String): List<Comment> = comments.filter { it.songId == songId }

    /** 本地插入一条评论（离线模式或乐观更新时用），返回新评论。 */
    fun addComment(songId: String, content: String, user: String): Comment? {
        val text = content.trim()
        if (text.isEmpty()) return null
        val comment = Comment(
            id = "c${System.currentTimeMillis()}",
            songId = songId,
            user = user,
            avatarSeed = (text.length + songId.length) % CoverPalettes.size,
            content = text,
            time = "刚刚",
            likes = 0
        )
        commentState.value = listOf(comment) + commentState.value
        return comment
    }

    fun likeComment(commentId: String, delta: Int) {
        commentState.value = commentState.value.map {
            if (it.id == commentId) it.copy(likes = (it.likes + delta).coerceAtLeast(0)) else it
        }
    }

    /** 用服务器返回的最新评论覆盖本地某一条，保证点赞数准确。 */
    fun replaceComment(comment: Comment) {
        commentState.value = commentState.value.map { if (it.id == comment.id) comment else it }
    }

    fun ranking(type: String): List<Song> {
        val ids = rankingState.value[type] ?: defaultRankings[type] ?: defaultRankings.getValue("热歌榜")
        return ids.map(::getSong)
    }

    /** 本地音乐：用固定子集模拟已下载歌曲。 */
    val localSongs: List<Song> get() = listOf("s01", "s05", "s08", "s11", "s12").map(::getSong)
}
