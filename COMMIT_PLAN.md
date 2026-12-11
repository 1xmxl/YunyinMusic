# 27 批次手动提交清单（按天：每天三人各一次）

> 仓库已经执行 `git init`。**当前状态：G01 已在本地提交（8cc6225，作者龚涛），尚未推送到 GitHub；其余 26 个批次未提交。**
>
> **提交节奏**：连续 9 天，每天按 **龚涛 → 兰天浩 → 李易凡** 的顺序各提交 1 次。
> 第 1 天交 G01 / L01 / Y01，第 2 天交 G02 / L02 / Y02 …… 第 9 天交 G09 / L09 / Y09。
> 9 天 × 3 人 = 27 次提交，每人 9 次。
>
> 工作目录：`C:\Users\29914\WorkBuddy\2026-12-03-17-38-08\YunyinMusic`
>
> 建议：每天交完 3 次后执行 `git log --oneline -6` 核对；9 天全部完成后 `git status --short` 应为空。

---

## 成员信息

| 成员 | 学号 | 提交邮箱 | 每天批次 |
| --- | --- | --- | --- |
| 龚涛 | 2024110509 | `2024110509@users.noreply.gitee.com` | G01～G09 |
| 兰天浩 | 2024110515 | `2024110515@users.noreply.gitee.com` | L01～L09 |
| 李易凡 | 2024110517 | `2024110517@users.noreply.gitee.com` | Y01～Y09 |

> 邮箱可替换为成员在 Gitee 上实际使用的提交邮箱，以便贡献记录正确关联账号。
>
> **日期对照表**（把“第 N 天”换成实际日期即可写进作业文档）：

| 天数 | 龚涛 | 兰天浩 | 李易凡 |
| --- | --- | --- | --- |
| 第 1 天 | G01 项目骨架 | L01 公共组件 | Y01 偏好存储 |
| 第 2 天 | G02 主题资源 | L02 发现页 | Y02 我的/歌单 |
| 第 3 天 | G03 数据/歌词 | L03 搜索页 | Y03 收藏页 |
| 第 4 天 | G04 入口/导航 | L04 排行榜 | Y04 最近播放 |
| 第 5 天 | G05 首页 | L05 评论页 | Y05 本地音乐 |
| 第 6 天 | G06 播放引擎 | L06 歌单广场 | Y06 设置页 |
| 第 7 天 | G07 播放/歌词页 | L07 需求文档 | Y07 登录页 |
| 第 8 天 | G08 详情/队列页 | L08 设计文档 | Y08 分工文档 |
| 第 9 天 | G09 README/实现 | L09 测试文档 | Y09 运行/演示/预览 |

---

# 第 1 天

## G01 龚涛：初始化 Android 项目骨架与 Gradle 配置（已本地提交 8cc6225，勿重复执行）

```bash
git config user.name "龚涛"
git config user.email "2024110509@users.noreply.gitee.com"
git add .gitignore settings.gradle.kts build.gradle.kts gradle.properties gradlew gradlew.bat gradle/wrapper/gradle-wrapper.jar gradle/wrapper/gradle-wrapper.properties app/build.gradle.kts app/proguard-rules.pro app/src/main/AndroidManifest.xml
git commit -m "G01 龚涛: 初始化 Android 项目骨架与 Gradle 配置"
```

## L01 兰天浩：升级公共 UI 组件库

```bash
git config user.name "兰天浩"
git config user.email "2024110515@users.noreply.gitee.com"
git add app/src/main/java/com/gongtao/yunyin/ui/components/CommonComponents.kt
git commit -m "L01 兰天浩: 升级公共 UI 组件库"
```

## Y01 李易凡：扩展 DataStore 偏好与历史存储

```bash
git config user.name "李易凡"
git config user.email "2024110517@users.noreply.gitee.com"
git add app/src/main/java/com/gongtao/yunyin/data/UserPreferences.kt
git commit -m "Y01 李易凡: 扩展 DataStore 偏好与历史存储"
```

---

# 第 2 天

## G02 龚涛：升级主题配色、字符串与应用图标资源

```bash
git config user.name "龚涛"
git config user.email "2024110509@users.noreply.gitee.com"
git add app/src/main/java/com/gongtao/yunyin/ui/theme/Color.kt app/src/main/java/com/gongtao/yunyin/ui/theme/Type.kt app/src/main/java/com/gongtao/yunyin/ui/theme/Theme.kt app/src/main/res/values/strings.xml app/src/main/res/values/themes.xml app/src/main/res/values/ic_launcher_background.xml app/src/main/res/drawable/ic_launcher_foreground.xml app/src/main/res/mipmap/ic_launcher.xml app/src/main/res/mipmap/ic_launcher_round.xml app/src/main/res/mipmap-anydpi-v26/ic_launcher.xml app/src/main/res/mipmap-anydpi-v26/ic_launcher_round.xml
git commit -m "G02 龚涛: 升级主题配色、字符串与应用图标资源"
```

## L02 兰天浩：重做发现音乐页

```bash
git config user.name "兰天浩"
git config user.email "2024110515@users.noreply.gitee.com"
git add app/src/main/java/com/gongtao/yunyin/ui/screen/DiscoverScreen.kt
git commit -m "L02 兰天浩: 重做发现音乐页"
```

## Y02 李易凡：重做个人中心与我的歌单

```bash
git config user.name "李易凡"
git config user.email "2024110517@users.noreply.gitee.com"
git add app/src/main/java/com/gongtao/yunyin/ui/screen/ProfileScreen.kt app/src/main/java/com/gongtao/yunyin/ui/screen/FavoritePlaylistsScreen.kt
git commit -m "Y02 李易凡: 重做个人中心与我的歌单"
```

---

# 第 3 天

## G03 龚涛：实现曲库仓库与同步歌词数据

```bash
git config user.name "龚涛"
git config user.email "2024110509@users.noreply.gitee.com"
git add app/src/main/java/com/gongtao/yunyin/data/MusicRepository.kt app/src/main/java/com/gongtao/yunyin/data/Lyrics.kt
git commit -m "G03 龚涛: 实现曲库仓库与同步歌词数据"
```

## L03 兰天浩：实现搜索与持久化历史

```bash
git config user.name "兰天浩"
git config user.email "2024110515@users.noreply.gitee.com"
git add app/src/main/java/com/gongtao/yunyin/ui/screen/SearchScreen.kt
git commit -m "L03 兰天浩: 实现搜索与持久化历史"
```

## Y03 李易凡：重做我喜欢的音乐页

```bash
git config user.name "李易凡"
git config user.email "2024110517@users.noreply.gitee.com"
git add app/src/main/java/com/gongtao/yunyin/ui/screen/FavoriteScreen.kt
git commit -m "Y03 李易凡: 重做我喜欢的音乐页"
```

---

# 第 4 天

## G04 龚涛：实现应用入口与全局导航图

```bash
git config user.name "龚涛"
git config user.email "2024110509@users.noreply.gitee.com"
git add app/src/main/java/com/gongtao/yunyin/MainActivity.kt app/src/main/java/com/gongtao/yunyin/navigation/AppNavigation.kt
git commit -m "G04 龚涛: 实现应用入口与全局导航图"
```

## L04 兰天浩：重做排行榜页

```bash
git config user.name "兰天浩"
git config user.email "2024110515@users.noreply.gitee.com"
git add app/src/main/java/com/gongtao/yunyin/ui/screen/RankingScreen.kt
git commit -m "L04 兰天浩: 重做排行榜页"
```

## Y04 李易凡：重做最近播放页

```bash
git config user.name "李易凡"
git config user.email "2024110517@users.noreply.gitee.com"
git add app/src/main/java/com/gongtao/yunyin/ui/screen/RecentScreen.kt
git commit -m "Y04 李易凡: 重做最近播放页"
```

---

# 第 5 天

## G05 龚涛：重做首页视觉与推荐模块

```bash
git config user.name "龚涛"
git config user.email "2024110509@users.noreply.gitee.com"
git add app/src/main/java/com/gongtao/yunyin/ui/screen/HomeScreen.kt
git commit -m "G05 龚涛: 重做首页视觉与推荐模块"
```

## L05 兰天浩：实现评论页与点赞

```bash
git config user.name "兰天浩"
git config user.email "2024110515@users.noreply.gitee.com"
git add app/src/main/java/com/gongtao/yunyin/ui/screen/CommentScreen.kt
git commit -m "L05 兰天浩: 实现评论页与点赞"
```

## Y05 李易凡：重做本地音乐页

```bash
git config user.name "李易凡"
git config user.email "2024110517@users.noreply.gitee.com"
git add app/src/main/java/com/gongtao/yunyin/ui/screen/LocalMusicScreen.kt
git commit -m "Y05 李易凡: 重做本地音乐页"
```

---

# 第 6 天

## G06 龚涛：修复播放引擎并支持定时与队列

```bash
git config user.name "龚涛"
git config user.email "2024110509@users.noreply.gitee.com"
git add app/src/main/java/com/gongtao/yunyin/player/PlayerViewModel.kt
git commit -m "G06 龚涛: 修复播放引擎并支持定时与队列"
```

## L06 兰天浩：实现歌单广场与歌单收藏

```bash
git config user.name "兰天浩"
git config user.email "2024110515@users.noreply.gitee.com"
git add app/src/main/java/com/gongtao/yunyin/ui/screen/PlaylistSquareScreen.kt
git commit -m "L06 兰天浩: 实现歌单广场与歌单收藏"
```

## Y06 李易凡：扩展设置页（深色模式/定时/历史）

```bash
git config user.name "李易凡"
git config user.email "2024110517@users.noreply.gitee.com"
git add app/src/main/java/com/gongtao/yunyin/ui/screen/SettingsScreen.kt
git commit -m "Y06 李易凡: 扩展设置页（深色模式/定时/历史）"
```

---

# 第 7 天

## G07 龚涛：实现播放页与同步歌词页

```bash
git config user.name "龚涛"
git config user.email "2024110509@users.noreply.gitee.com"
git add app/src/main/java/com/gongtao/yunyin/ui/screen/PlayerScreen.kt app/src/main/java/com/gongtao/yunyin/ui/screen/LyricsScreen.kt
git commit -m "G07 龚涛: 实现播放页与同步歌词页"
```

## L07 兰天浩：更新需求分析文档

```bash
git config user.name "兰天浩"
git config user.email "2024110515@users.noreply.gitee.com"
git add docs/01-需求分析.md
git commit -m "L07 兰天浩: 更新需求分析文档"
```

## Y07 李易凡：完善登录校验

```bash
git config user.name "李易凡"
git config user.email "2024110517@users.noreply.gitee.com"
git add app/src/main/java/com/gongtao/yunyin/ui/screen/LoginScreen.kt
git commit -m "Y07 李易凡: 完善登录校验"
```

---

# 第 8 天

## G08 龚涛：实现歌单详情与播放队列页

```bash
git config user.name "龚涛"
git config user.email "2024110509@users.noreply.gitee.com"
git add app/src/main/java/com/gongtao/yunyin/ui/screen/PlaylistDetailScreen.kt app/src/main/java/com/gongtao/yunyin/ui/screen/QueueScreen.kt
git commit -m "G08 龚涛: 实现歌单详情与播放队列页"
```

## L08 兰天浩：更新设计文档

```bash
git config user.name "兰天浩"
git config user.email "2024110515@users.noreply.gitee.com"
git add docs/02-设计文档.md
git commit -m "L08 兰天浩: 更新设计文档"
```

## Y08 李易凡：更新分工与协作记录

```bash
git config user.name "李易凡"
git config user.email "2024110517@users.noreply.gitee.com"
git add docs/05-分工与协作记录.md
git commit -m "Y08 李易凡: 更新分工与协作记录"
```

---

# 第 9 天

## G09 龚涛：完善 README、实现说明与提交计划

```bash
git config user.name "龚涛"
git config user.email "2024110509@users.noreply.gitee.com"
git add README.md docs/03-实现说明.md COMMIT_PLAN.md
git commit -m "G09 龚涛: 完善 README、实现说明与提交计划"
```

## L09 兰天浩：扩充测试用例文档

```bash
git config user.name "兰天浩"
git config user.email "2024110515@users.noreply.gitee.com"
git add docs/04-测试用例.md
git commit -m "L09 兰天浩: 扩充测试用例文档"
```

## Y09 李易凡：更新运行说明、演示脚本与界面预览

```bash
git config user.name "李易凡"
git config user.email "2024110517@users.noreply.gitee.com"
git add docs/06-构建与运行说明.md docs/07-演示脚本.md demo/index.html
git commit -m "Y09 李易凡: 更新运行说明、演示脚本与界面预览"
```

---

## 全部提交完成后

```bash
git status --short
git log --oneline
```

预期：`git status --short` 无输出，`git log` 显示 27 条提交，且按天呈 G→L→Y 交替。

推送到 Gitee（先在网页端创建空仓库）：

```bash
git remote add origin https://gitee.com/<你的账号>/YunyinMusic.git
git push -u origin HEAD
```

> 作业要求：给老师演示后方可提交期末作品文档。请先完成演示，再推送/提交文档。
