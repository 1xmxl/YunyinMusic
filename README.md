# 云音音乐 APP（龚涛2024110509）

> 课程期末作品 · 模拟主流音乐平台的 Android 应用
>
> 应用标题：**龚涛2024110509**（符合作业「姓名 + 学号」要求）

## 一、项目概览

| 项目 | 内容 |
| --- | --- |
| 项目名称 | 云音音乐（YunyinMusic） |
| 项目类型 | 模拟现有主流 APP（音乐平台） |
| 开发平台 | Android / Jetpack Compose / Material 3 |
| 远程仓库 | `https://gitee.com/<你的账号>/YunyinMusic`（创建仓库后替换） |
| 开发小组 | 龚涛（2024110509）、兰天浩（2024110515）、李易凡（2024110517） |
| 版本 | 1.0 |

## 二、已实现功能

1. **首页**：渐变头部、搜索入口、快捷分类、推荐歌单、最近播放、带进度指示的迷你播放条。
2. **发现音乐**：每日推荐 Banner、分类筛选、热门歌单网格。
3. **歌单广场**：按分类筛选歌单，支持收藏/取消收藏歌单。
4. **歌单详情**：渐变头图、一键播放全部、歌曲列表、收藏单曲与歌单。
5. **搜索**：单曲/歌单模糊匹配、热门搜索词、DataStore 持久化历史与一键清空、回车搜索。
6. **排行榜**：飙升榜 / 热歌榜 / 新歌榜切换，带名次播放列表。
7. **播放页**：渐变沉浸背景、旋转唱片、进度拖动、播放/暂停、上下首、三种播放模式、收藏、睡眠定时、歌词与队列入口。
8. **同步歌词页**：按进度高亮当前歌词行，点击歌词跳转到对应时间。
9. **播放队列页**：查看待播列表、点击切歌、移除单曲、从曲库添加歌曲、清空队列。
10. **评论页**：查看评论、发表评论、点赞/取消点赞。
11. **我的**：渐变个人卡片、昵称编辑、收藏/歌单/最近/本地统计入口、设置、关于、登录/退出。
12. **我的歌单**：查看已收藏歌单并跳转详情。
13. **我喜欢的音乐 / 最近播放 / 本地音乐**：三类歌曲列表，点歌即设定对应播放队列。
14. **设置**：自动播放下一首、高音质、消息通知、深色模式、睡眠定时、清空搜索历史（DataStore 保存）。
15. **登录**：账号密码校验、模拟登录/退出，昵称与登录状态本地保存。

## 三、技术架构

- **UI**：Jetpack Compose + Material 3 + Navigation Compose
- **架构**：单 Activity + 共享 `PlayerViewModel`（StateFlow 驱动 UI）
- **数据**：**前端已连接 Java 后端**（`YunyinMusic-Backend`，Spring Boot + MySQL）。APP 启动时请求 `/api/health` 与曲库接口，用服务器数据覆盖内置数据；后端没启动时自动退回内置演示数据（离线模式），保证演示不白屏。
- **网络层**：`data/remote/ApiClient.kt`（HttpURLConnection + org.json，零额外依赖）+ `YunyinApi.kt`（接口封装与 JSON→数据类映射）
- **持久化**：Jetpack DataStore Preferences（登录 token、服务器地址、偏好设置）
- **异步**：Kotlin Coroutines + Flow
- **构建**：Android Gradle Plugin 8.6.1 / Gradle 8.7 / Kotlin 2.0.20 / compileSdk 35

## 四、目录结构

```
YunyinMusic/
├── app/src/main/java/com/gongtao/yunyin/
│   ├── MainActivity.kt                 # 应用入口
│   ├── data/                           # 曲库、歌词与偏好数据
│   │   ├── MusicRepository.kt          # 曲库（内置数据 + 服务器数据覆盖）
│   │   ├── Lyrics.kt
│   │   ├── UserPreferences.kt          # DataStore：登录态 / 服务器地址 / 设置
│   │   └── remote/                     # 网络层
│   │       ├── ApiClient.kt            # HTTP 封装（{code,msg,data} 解析）
│   │       └── YunyinApi.kt            # 各接口调用与模型转换
│   ├── navigation/AppNavigation.kt     # 全局导航图（15 条路由）
│   ├── player/PlayerViewModel.kt       # 共享播放状态 + 后端同步 + 登录/收藏/评论
│   ├── ui/components/CommonComponents.kt
│   ├── ui/screen/                      # 15 个功能页面
│   └── ui/theme/                       # 颜色 / 字体 / 主题
├── app/src/main/res/                   # 字符串、主题、图标
├── docs/                               # 作业文档 01~07
├── demo/index.html                     # 浏览器界面预览（便于演示）
├── COMMIT_PLAN.md                      # 27 个手动提交批次清单
└── README.md
```

## 五、运行方式（含后端）

### 1. 先启动后端

```bash
cd YunyinMusic-Backend
# 需本机已装 JDK 17 与 MySQL 8，数据库密码在 application.yml 里改
mvn spring-boot:run
# 或直接跑已打好的包
java -jar target/yunyin-music-backend-1.0.0.jar
```

看到 `Started YunyinBackendApplication` 即成功，可浏览器访问
`http://localhost:8080/api/health` 自检。

### 2. 再运行 APP

1. 用 Android Studio 打开 `YunyinMusic` 根目录，等待 Gradle 同步。
2. 启动模拟器（或连真机），点击 `Run 'app'`。
3. APP 启动会自动请求后端：**「我的」页顶部有连接状态**（已连接 / 离线模式），
   也可在「设置 → 服务器地址」里改地址并测试连接。
   - 模拟器：默认 `http://10.0.2.2:8080`，无需修改
   - 真机：改成电脑局域网 IP，如 `http://192.168.1.8:8080`，手机与电脑连同一 WiFi
4. 登录测试账号：**gongtao / 123456**（也可在 App 内注册新账号）。
   登录后「我喜欢的音乐」读写后端 `user_favorite` 表，评论写入 `comment` 表。

> 后端没开也能演示：APP 会自动使用内置的 12 首歌 / 8 个歌单数据，
> 登录页可点「服务器没开？先离线体验」。

> 说明：`云音APP-debug.apk` 为已打包的 debug 安装包，可直接装到手机。

## 六、小组分工

| 成员 | 学号 | 主要职责 | 提交批次 |
| --- | --- | --- | --- |
| 龚涛 | 2024110509 | 组长、项目骨架、主题、曲库、导航、首页、播放核心、播放页、歌单详情 | G01–G09 |
| 兰天浩 | 2024110515 | 公共组件、发现、搜索、排行榜、评论、歌单广场、需求/设计/测试文档 | L01–L09 |
| 李易凡 | 2024110517 | 偏好存储、我的、收藏、最近播放、本地音乐、设置、登录、协作/运行文档 | Y01–Y09 |

共 **27 个提交批次**，每人 9 次。**提交节奏：连续 9 天，每天按龚涛 → 兰天浩 → 李易凡各交一次**（第 1 天 G01/L01/Y01，第 9 天 G09/L09/Y09）。具体文件与命令见 [`COMMIT_PLAN.md`](COMMIT_PLAN.md)。

## 七、文档索引

- [需求分析](docs/01-需求分析.md)
- [设计文档](docs/02-设计文档.md)
- [实现说明](docs/03-实现说明.md)
- [测试用例](docs/04-测试用例.md)
- [分工与协作记录](docs/05-分工与协作记录.md)
- [构建与运行说明](docs/06-构建与运行说明.md)
- [演示脚本](docs/07-演示脚本.md)
- [前后端联调说明](docs/08-前后端联调.md)
