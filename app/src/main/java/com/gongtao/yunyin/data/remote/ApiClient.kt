package com.gongtao.yunyin.data.remote

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.BufferedReader
import java.io.InputStreamReader
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder

/**
 * 简单的 HTTP 客户端。
 *
 * <p>刻意没有引入 Retrofit / OkHttp：课程作业里用 HttpURLConnection + org.json
 * 就够用，还能少下几个依赖，别人 clone 下来更容易跑起来。
 *
 * <p>后端所有接口统一返回 {code, msg, data}，code=0 表示成功。
 */
class ApiException(message: String, val offline: Boolean = false) : Exception(message)

object ApiClient {

    /** 默认地址是模拟器访问宿主机的 10.0.2.2，真机可在「设置-服务器地址」里改成电脑局域网 IP。 */
    @Volatile
    var baseUrl: String = "http://10.0.2.2:8080"

    /** 登录后拿到的 token，放在请求头里给后端识别身份。 */
    @Volatile
    var token: String? = null

    suspend fun get(path: String, query: Map<String, String> = emptyMap()): JSONObject =
        withContext(Dispatchers.IO) { execute("GET", path, query, null) }

    suspend fun post(path: String, body: JSONObject? = null): JSONObject =
        withContext(Dispatchers.IO) { execute("POST", path, emptyMap(), body) }

    suspend fun delete(path: String): JSONObject =
        withContext(Dispatchers.IO) { execute("DELETE", path, emptyMap(), null) }

    private fun execute(
        method: String,
        path: String,
        query: Map<String, String>,
        body: JSONObject?
    ): JSONObject {
        val url = buildUrl(path, query)
        var conn: HttpURLConnection? = null
        try {
            conn = (URL(url).openConnection() as HttpURLConnection).apply {
                requestMethod = method
                connectTimeout = 5_000
                readTimeout = 8_000
                setRequestProperty("Accept", "application/json")
                token?.let { setRequestProperty("Authorization", "Bearer $it") }
                if (body != null) {
                    doOutput = true
                    setRequestProperty("Content-Type", "application/json; charset=utf-8")
                }
            }

            if (body != null) {
                conn.outputStream.use { it.write(body.toString().toByteArray(Charsets.UTF_8)) }
            }

            val status = conn.responseCode
            val stream = if (status in 200..299) conn.inputStream else conn.errorStream
            val raw = stream?.let { s ->
                BufferedReader(InputStreamReader(s, Charsets.UTF_8)).use { it.readText() }
            }.orEmpty()

            if (raw.isBlank()) {
                if (status in 200..299) return JSONObject().put("code", 0)
                throw ApiException("服务器返回 ${status}")
            }

            val root = runCatching { JSONObject(raw) }
                .getOrElse { throw ApiException("返回数据格式异常") }

            val code = root.optInt("code", if (status in 200..299) 0 else status)
            if (code != 0) {
                throw ApiException(root.optString("msg", "请求失败（$status）"))
            }
            return root
        } catch (e: ApiException) {
            throw e
        } catch (e: Exception) {
            throw ApiException(
                "连接不上服务器（${e.javaClass.simpleName}），请确认后端已启动",
                offline = true
            )
        } finally {
            conn?.disconnect()
        }
    }

    private fun buildUrl(path: String, query: Map<String, String>): String {
        val base = baseUrl.trimEnd('/')
        val full = if (path.startsWith("http")) path else base + path
        if (query.isEmpty()) return full
        val qs = query.entries.joinToString("&") { (k, v) ->
            "${URLEncoder.encode(k, "UTF-8")}=${URLEncoder.encode(v, "UTF-8")}"
        }
        return "$full?$qs"
    }

    /** data 是对象或 null 时取对象。 */
    fun dataObject(root: JSONObject): JSONObject? = root.optJSONObject("data")

    /** data 是数组时取数组，缺省返回空数组。 */
    fun dataArray(root: JSONObject): JSONArray = root.optJSONArray("data") ?: JSONArray()
}

/** JSONArray → List<JSONObject>，省去各处重复写下标循环。 */
fun JSONArray.objects(): List<JSONObject> = (0 until length()).map { optJSONObject(it) ?: JSONObject() }

/** JSONArray → List<String>，用于分类标签这类字符串数组。 */
fun JSONArray.strings(): List<String> = (0 until length()).map { optString(it) }
