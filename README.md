# GYTV-Mobile

GYTV 的 **Android 手机客户端**。与 TV 端仓库 `GYTV-TV` 完全隔离：独立仓库、独立版本线、独立包名（`com.gytv.mobile`）、零共享代码、零共享依赖。

## 版本 v1.1.0（第 1 版功能）

- **远程更新（OTA，必须）**：启动自动 + 手动检查 `/api/ota/check?platform=mobile`，通过本机服务器 `/api/ota/download` 下载 `gytv-mobile-<version>.apk`，校验大小后调起系统安装器（Android 7+ 通过内置 `ApkFileProvider` 授权 content:// URI，Android 8+ 引导开启未知来源安装权限）。以后版本推送全部走服务器 OTA。
- **云端最近观看起步**：登录后读取 `/api/playrecords`，按保存时间倒序展示；点击即可从云端记录的播放源、集数、进度续播。
- **原生择优线路**：整合 `/api/detail` + `/api/search`（`adfilter=server` 去广告代理）+ 并发 `/api/playback/probe`，按服务端同款规则（证据等级 > 启动耗时 > 速率 > 延迟）选最佳线路起播；播放页可随时「选线路」，展示各线路画质/速度/首片耗时。
- **原生搜索与详情**：聚合搜索全部片源（服务端相关性排序），详情页选择剧集起播。
- **观看记录防呆**：
  - 同一内容只保留一条记录，切换播放源后由服务端按 `content_key`（标题+年份）覆盖旧源记录，不会每切一个源多出一条；
  - 画面渲染后累计观看满 **15 秒**才首次写入记录，之后每 15 秒及暂停/退出时保存；
  - 切换源重置计时并保留旧记录，新源看满 15 秒后才覆盖；
  - 秒开秒退（未满 15 秒）不写入、不删除，避免旧观看记录丢失。
- **原生播放与去广告**：使用系统 `MediaPlayer` 播放服务端下发的 `/api/proxy/m3u8-filter` 签名地址，播放列表已剔除广告分段，分片走 `/api/proxy/m3u8-asset`；不依赖 WebView，零第三方依赖。

## 兼容范围

- 最低 Android 5.0（API 21），向上兼容最新 Android
- 仅使用 Android 平台自带 API（`HttpURLConnection`、`MediaPlayer`、`org.json`、系统控件），不引入 AndroidX / Kotlin
- 已声明 `usesCleartextTraffic=true`（允许局域网 HTTP 直连）

## 版本线（与 TV 端无关）

| 位置 | 当前值 |
| --- | --- |
| `app/build.gradle` → `versionName` | `1.1.0` |
| `app/build.gradle` → `versionCode` | `2` |
| Git tag | `v1.1.0` |

TV 端在 `GYTV-TV` 仓库独立维护自己的 `versionName` / `versionCode` / tag，两端互不约束。

## 云端构建环境

`.github/workflows/build.yml` 在 GitHub Actions 的 Ubuntu runner 上自动准备：JDK 17 + Android SDK（platform 35 / build-tools 35.0.0）+ Gradle 8.9，产出 `app-release.apk`：

- push 到 `main` / `pull_request`：仅构建并上传 artifact
- push tag `v*`（例如 `v1.1.0`）：构建后自动创建 GitHub Release，并上传资产 `gytv-mobile-<version>.apk`

发布步骤：修改 `app/build.gradle` 的 `versionName`/`versionCode` → 提交 → `git tag v1.1.0 && git push origin v1.1.0`。

## 与服务端对接

- 服务端仓库：`1240882294/GYTV`（API 参考见 `docs/API.md`，OTA 见 `docs/OTA.md`，播放链路见 `docs/PLAYBACK.md`）
- 登录：`POST /api/login`（`{username,password}`），保存 `Set-Cookie: auth=...`，后续请求带 `Cookie: auth=<value>`
- 搜索/详情追加 `adfilter=server` 强制走服务端去广告代理
- 版本检查只认 `platform=mobile`；手机端安装包只发布在本仓库 Release 中，资产名 `gytv-mobile-<version>.apk`

## 本地构建

```bash
# 需 JDK 17 + Android SDK (platform 35, build-tools 35.0.0) + Gradle 8.9
gradle :app:assembleRelease
```

## 目录结构

```
app/src/main/java/com/gytv/mobile/
  MainActivity.java      登录 / 云端最近观看列表 / 设置 / 更新入口
  SearchActivity.java    聚合搜索
  DetailActivity.java    详情与剧集列表
  PlayerActivity.java    原生播放 + 择优起播 + 选线路 + 15 秒记录防呆
  SourceRouter.java      多源候选聚合与探测排序
  UpdateManager.java     OTA 检查 / 下载 / 安装
  WatchRecord.java       观看记录模型与 content_key 归一化
  ApiClient.java         独立网络层（Cookie / JSON / 下载）
  ApkFileProvider.java   本地 APK content:// 授权
app/src/main/res/                                    布局、主题、图标
.github/workflows/build.yml                          云端构建与 Release 发布
```
