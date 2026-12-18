# GYTV-Mobile

GYTV 的 **Android 手机客户端**。与 TV 端仓库 `GYTV-TV` 完全隔离：独立仓库、独立版本线、独立包名（`com.gytv.mobile`）、零共享代码、零共享依赖。

## 兼容范围

- 最低 Android 5.0（API 21），向上兼容最新 Android
- 仅使用 Android 平台自带 API（`HttpURLConnection`、`org.json`、系统控件），不引入 AndroidX / Kotlin 等额外依赖
- 已声明 `usesCleartextTraffic=true`（允许局域网 HTTP 直连）

## 版本线（与 TV 端无关）

| 位置 | 当前值 |
| --- | --- |
| `app/build.gradle` → `versionName` | `1.0.0` |
| `app/build.gradle` → `versionCode` | `1` |
| Git tag | `v1.0.0` |

TV 端在 `GYTV-TV` 仓库独立维护自己的 `versionName` / `versionCode` / tag，两端互不约束。

## 云端构建环境

`.github/workflows/build.yml` 在 GitHub Actions 的 Ubuntu runner 上自动准备：JDK 17 + Android SDK（platform 35 / build-tools 35.0.0）+ Gradle 8.9，产出 `app-release.apk`：

- push 到 `main` / `pull_request`：仅构建并上传 artifact
- push tag `v*`（例如 `v1.0.1`）：构建后自动创建 GitHub Release，并上传资产 `gytv-mobile-<version>.apk`

发布步骤：修改 `app/build.gradle` 的 `versionName`/`versionCode` → 提交 → `git tag v1.0.1 && git push origin v1.0.1`。

## 与服务器对接

- 服务端仓库：`1240882294/GYTV`（API 参考见其 `docs/API.md`，OTA 见 `docs/OTA.md`）
- 启动后用 `GET /api` 探活，用 `GET /api/ota/check?platform=mobile&current=<version>` 检查手机端更新；下载走 `assets[].downloadUrl`（指向本机服务器，由服务器代理拉取 GitHub 安装包）
- 版本检查只认 `platform=mobile`；手机端安装包只发布在本仓库 Release 中，资产名 `gytv-mobile-<version>.apk`

## 本地构建

```bash
# 需 JDK 17 + Android SDK (platform 35, build-tools 35.0.0) + Gradle 8.9
gradle :app:assembleRelease
```

## 目录结构

```
app/src/main/java/com/gytv/mobile/MainActivity.java    入口（连通性 + 更新检查骨架）
app/src/main/java/com/gytv/mobile/ServerClient.java    独立网络层
app/src/main/res/                                      布局、主题、图标
.github/workflows/build.yml                            云端构建与 Release 发布
```
