package com.gongtao.yunyin.data

/**
 * 演示用歌词行。timeMs 为该行开始显示的时间点，播放进度落到区间内时高亮。
 * 歌词为课程演示原创文本，不涉及版权音频或歌词内容。
 */
data class LyricLine(val timeMs: Long, val text: String)

object LyricsRepository {

    private val fallback = listOf(
        LyricLine(0, "— 音乐响起 —"),
        LyricLine(12_000, "把耳机戴上，世界安静下来"),
        LyricLine(26_000, "旋律经过的地方，都是旧时光"),
        LyricLine(42_000, "那些没说出口的话，交给风去讲"),
        LyricLine(60_000, "跟着节奏走，别急着到达"),
        LyricLine(80_000, "每一拍都藏着一个小秘密"),
        LyricLine(104_000, "当副歌再次升起，心事也变轻"),
        LyricLine(130_000, "再听一遍，就像回到那天"),
        LyricLine(160_000, "— 尾奏 —")
    )

    private val special: Map<String, List<LyricLine>> = mapOf(
        "s01" to listOf(
            LyricLine(0, "— 晴天 · 前奏 —"),
            LyricLine(11_000, "院墙边的风，吹过那年夏天"),
            LyricLine(24_000, "单车铃声远了，影子被拉得很长"),
            LyricLine(39_000, "课桌上刻着没说完的字"),
            LyricLine(56_000, "雨停之后，天空像洗过一样"),
            LyricLine(76_000, "你还记得吗，那场迟到的雨"),
            LyricLine(98_000, "故事在副歌里，慢慢变成秘密"),
            LyricLine(125_000, "如果时间会回答，请别太快"),
            LyricLine(155_000, "— 晴天 · 尾奏 —")
        ),
        "s02" to listOf(
            LyricLine(0, "— 起风了 · 前奏 —"),
            LyricLine(13_000, "风从窗边经过，翻动旧书页"),
            LyricLine(28_000, "我们都在等一个合适的季节"),
            LyricLine(45_000, "少年不害怕远方"),
            LyricLine(64_000, "把勇气折成纸飞机"),
            LyricLine(86_000, "越过山海，也越过犹豫"),
            LyricLine(112_000, "风起时，请记得回来"),
            LyricLine(145_000, "— 起风了 · 尾奏 —")
        ),
        "s04" to listOf(
            LyricLine(0, "— 孤勇者 · 前奏 —"),
            LyricLine(10_000, "都曾在深夜里，和自己较劲"),
            LyricLine(25_000, "把脆弱藏好，继续往前走"),
            LyricLine(42_000, "不完美的答案，也算一种勇敢"),
            LyricLine(62_000, "是谁在风里，不肯低头"),
            LyricLine(84_000, "光很微弱，但足够指路"),
            LyricLine(110_000, "献给每个不肯认输的普通名字"),
            LyricLine(140_000, "— 孤勇者 · 尾奏 —")
        ),
        "s08" to listOf(
            LyricLine(0, "— 平凡之路 · 前奏 —"),
            LyricLine(14_000, "走过的路，都长成了故事"),
            LyricLine(30_000, "十字路口的风，吹散了犹豫"),
            LyricLine(48_000, "平凡不是答案，是起点"),
            LyricLine(70_000, "把行囊放轻，把脚步放慢"),
            LyricLine(96_000, "远方的山，会在某个清晨出现"),
            LyricLine(126_000, "— 平凡之路 · 尾奏 —")
        )
    )

    fun of(songId: String): List<LyricLine> = special[songId] ?: fallback

    /** 返回当前时间所在歌词行的下标，未到第一行时返回 -1。 */
    fun currentIndex(lines: List<LyricLine>, positionMs: Long): Int {
        var index = -1
        for (i in lines.indices) {
            if (lines[i].timeMs <= positionMs) index = i else break
        }
        return index
    }
}
