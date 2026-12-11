package com.gongtao.yunyin.data.remote

import com.gongtao.yunyin.data.Comment
import com.gongtao.yunyin.data.Playlist
import com.gongtao.yunyin.data.Song
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import org.json.JSONArray
import org.json.JSONObject

/**
 * 云音后端接口封装。
 *
 * <p>把后端返回的 JSON 直接转换成 APP 端已有的 Song / Playlist / Comment，
 * 这样界面层完全不用改，数据来自本地还是服务器对 UI 是透明的。
 */
object YunyinApi {

    data class LoginResult(
        val token: String,
        val userId: Long,
        val username: String,
        val nickname: String
    )

    suspend fun health(): Boolean {
        val root = ApiClient.get("/api/health")
        val data = ApiClient.dataObject(root) ?: return false
        return data.optString("status") == "UP"
    }

    suspend fun songs(): List<Song> =
        ApiClient.dataArray(ApiClient.get("/api/songs")).objects().map(::toSong)

    suspend fun song(id: String): Song =
        toSong(ApiClient.dataObject(ApiClient.get("/api/songs/$id")) ?: JSONObject())

    suspend fun categories(): List<String> {
        return ApiClient.dataArray(ApiClient.get("/api/categories")).strings()
    }

    /**
     * 歌单列表接口只返回概要，不带歌曲明细；
     * 这里对每个歌单再请求一次详情，拿到 songIds 与排序。
     */
    suspend fun playlists(): List<Playlist> = coroutineScope {
        val briefs = ApiClient.dataArray(ApiClient.get("/api/playlists")).objects().map(::toPlaylistBrief)
        briefs.map { brief ->
            async {
                runCatching { playlistDetail(brief.id) }.getOrElse { brief }
            }
        }.map { it.await() }
    }

    suspend fun playlistDetail(id: String): Playlist {
        val data = ApiClient.dataObject(ApiClient.get("/api/playlists/$id")) ?: JSONObject()
        val ids = (data.optJSONArray("songs") ?: JSONArray()).objects().map { it.optString("id") }
        return toPlaylistBrief(data).copy(songIds = ids)
    }

    suspend fun ranking(type: String): List<Song> =
        ApiClient.dataArray(ApiClient.get("/api/ranking", mapOf("type" to type))).objects().map(::toSong)

    suspend fun search(keyword: String): List<Song> =
        ApiClient.dataArray(ApiClient.get("/api/songs/search", mapOf("keyword" to keyword))).objects().map(::toSong)

    suspend fun comments(songId: String): List<Comment> =
        ApiClient.dataArray(ApiClient.get("/api/songs/$songId/comments")).objects().map(::toComment)

    suspend fun addComment(songId: String, content: String, userName: String): Comment {
        val body = JSONObject()
            .put("content", content)
            .put("userName", userName)
        val data = ApiClient.dataObject(ApiClient.post("/api/songs/$songId/comments", body))
            ?: throw ApiException("评论发表失败")
        return toComment(data)
    }

    suspend fun like(commentId: String, liked: Boolean): Comment {
        val root = if (liked) {
            ApiClient.post("/api/comments/$commentId/like")
        } else {
            ApiClient.delete("/api/comments/$commentId/like")
        }
        val data = ApiClient.dataObject(root) ?: throw ApiException("点赞失败")
        return toComment(data)
    }

    suspend fun login(username: String, password: String): LoginResult {
        val body = JSONObject().put("username", username).put("password", password)
        val data = ApiClient.dataObject(ApiClient.post("/api/auth/login", body))
            ?: throw ApiException("登录失败")
        return toLoginResult(data)
    }

    suspend fun register(username: String, password: String, nickname: String): LoginResult {
        val body = JSONObject()
            .put("username", username)
            .put("password", password)
            .put("nickname", nickname)
        val data = ApiClient.dataObject(ApiClient.post("/api/auth/register", body))
            ?: throw ApiException("注册失败")
        return toLoginResult(data)
    }

    suspend fun favorites(userId: Long): List<Song> =
        ApiClient.dataArray(ApiClient.get("/api/users/$userId/favorites")).objects().map(::toSong)

    suspend fun setFavorite(userId: Long, songId: String, favorite: Boolean) {
        if (favorite) {
            ApiClient.post("/api/users/$userId/favorites/$songId")
        } else {
            ApiClient.delete("/api/users/$userId/favorites/$songId")
        }
    }

    private fun toLoginResult(data: JSONObject): LoginResult {
        val user = data.optJSONObject("user") ?: JSONObject()
        return LoginResult(
            token = data.optString("token"),
            userId = user.optLong("id"),
            username = user.optString("username"),
            nickname = user.optString("nickname").ifBlank { user.optString("username") }
        )
    }

    private fun toSong(json: JSONObject): Song {
        val tags = json.optJSONArray("tags")
        return Song(
            id = json.optString("id"),
            title = json.optString("title"),
            artist = json.optString("artist"),
            album = json.optString("album"),
            durationMs = json.optLong("durationMs"),
            coverSeed = json.optInt("coverSeed"),
            tags = tags?.strings() ?: emptyList()
        )
    }

    private fun toPlaylistBrief(json: JSONObject): Playlist {
        val ids = (json.optJSONArray("songs") ?: JSONArray()).objects().map { it.optString("id") }
        return Playlist(
            id = json.optString("id"),
            name = json.optString("name"),
            subtitle = json.optString("subtitle"),
            songIds = ids,
            coverSeed = json.optInt("coverSeed"),
            playCount = json.optString("playCount"),
            category = json.optString("category")
        )
    }

    private fun toComment(json: JSONObject): Comment = Comment(
        id = json.optString("id"),
        songId = json.optString("songId"),
        user = json.optString("user"),
        avatarSeed = json.optInt("avatarSeed"),
        content = json.optString("content"),
        time = json.optString("time"),
        likes = json.optInt("likes")
    )
}
