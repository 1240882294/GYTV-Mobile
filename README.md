# GYTV-Mobile

GYTV 的 **Android 手机客户端**。与 TV 端仓库 `GYTV-TV` 完全隔离：独立仓库、独立版本线、独立包名（`com.gytv.mobile`）、独立签名密钥、零共享代码、零共享依赖。

> **命名与版本线规范（防远端推送 / 安装包混淆）**：手机端应用名 `GYTV-V`，版本线固定为 **`V1.x.y`**，版本号、tag、安装包一律以 **V** 开头（如 `V1.5.7`、tag `V1.5.7`、`gytv-mobile-V1.5.7.apk`）；TV 端版本线为 **`T2.x.y`**（自 `T2.0.0` 起，如 `gytv-tv-T2.1.0.apk`）。**两端数字段不重叠**（手机 `1.x` / TV `2.x`），服务端 OTA 强制只认本端前缀 `V*`/`T*`，资产必须精确为 `gytv-mobile-<tag>.apk` / `gytv-tv-<tag>.apk`，历史 `v1.x` 旧调试签名 Release 不参与 OTA。

## ⬇️ 下载安装包（Android 手机端）

> 直接点击下方链接即可下载安装包（进入 GitHub Release 后点击 Assets 里的 `.apk`）：
>
> ### 👉 [下载最新手机端 `gytv-mobile-V1.5.39.apk`（240,590 字节，已发布 GitHub Release）](https://github.com/1240882294/GYTV-Mobile/releases/download/V1.5.39/gytv-mobile-V1.5.39.apk)
>
> 全部版本列表：[Releases 页面](https://github.com/1240882294/GYTV-Mobile/releases)
>
> ℹ️ **V1.5.39（播放页锁定屏幕后锁图标自动淡出隐藏：锁定后约 2.2 秒自动消失，锁定状态下点击屏幕重新唤出锁图标与提示，点击图标解锁恢复控制栏；已正式发布）**，Release 资产 `gytv-mobile-V1.5.39.apk`（240,590 字节，SHA256 `155fe9def3c6ae7f6ed79c3b054b1b9d1cf17dd3f0d3180c6b56904bc325c4df`）。
> ℹ️ **V1.5.38（继续观看与总播放记录卡片：右上角标显示总集数「全 N 集」，底部显示「看到第 N 集 · P%」观看百分比进度，保留进度条；同步 TV 端 T2.4.28）已正式发布**，Release 资产 `gytv-mobile-V1.5.38.apk`（240,219 字节，SHA256 `6c7283ee5731944e0626104e840e8a664311ec148cda98aa518080bbfe5c6c03`）。
> ℹ️ **V1.5.37（统一海报卡片比例为 1.72:1、centerCrop 铺满，整墙等高齐平：修复「有的海报高有的低」；9:16 主流剧集海报仅上下微裁约 1.6%，自带文字完整；同步 TV 端 T2.4.24）已正式发布**，Release 资产 `gytv-mobile-V1.5.37.apk`（240,025 字节，SHA256 `d93a18f45045cad1c50f86f3188c1c928bf2a0683d983d36ee8970f5ad038695`）。
> ℹ️ **V1.5.36（上一版本：去掉海报外框与内边距，只保留海报本身：`poster_box` 不再用 `poster_card_bg` 描边底与 1dp 留白，8dp 小圆角保留；海报按原比例铺满列宽；同步 TV 端 T2.4.23）已正式发布**，Release 资产 `gytv-mobile-V1.5.36.apk`（240,046 字节，SHA256 `614171c258dfc443561713fb4aff3c1d0f2f5914d8afab3cf4a39168204020f0`）。
> ℹ️ **V1.5.35（上一版本：海报自带文字完整显示：根因是豆瓣 ratio 海报是 2:3 裁剪版，改为取原图 `/view/photo/l/...`；去掉 12/16dp 大留白改 1dp 描边、8dp 小圆角，卡片高度按海报原始比例自适应铺满；同步 TV 端 T2.4.22）已正式发布**，Release 资产 `gytv-mobile-V1.5.35.apk`（240,109 字节，SHA256 `ff441771330df8dae740207a8785cb195102dde69027aaaf42d4e83d4e082c85`）。
>
> ℹ️ **V1.5.34（上一版本：海报继续缩小——卡框内边距加大到左右 12dp / 上下 16dp，卡片框高比例 1.45→1.40；同步 TV 端 T2.4.21）已正式发布**，Release 资产 `gytv-mobile-V1.5.34.apk`（239,898 字节，SHA256 `bcf674d92fddac3575d2df03ef0de5fe9336b7bac50a18d8ba6b91d65761479b`）。
>
> ℹ️ **V1.5.33（上一版本：海报再缩小一圈——四周内边距留白（左右 5dp / 上下 10dp）+ 取消容器 13dp 圆角裁剪，海报四角与自带文字不再被切；同步 TV 端 T2.4.20）已正式发布**，Release 资产 `gytv-mobile-V1.5.33.apk`（239,916 字节，SHA256 `07d21a73703b0b9ec673d4c7cd4e995a262b3c1343d42edcad6da48f33148e5c`）。
>
> ℹ️ **V1.5.32（上一版本：海报缩小完整显示——`fitCenter` 不裁切海报自带文字；移除压在海报左上角的评分胶囊，评分保留在标题下方元信息；同步 TV 端 T2.4.19）已正式发布**，Release 资产 `gytv-mobile-V1.5.32.apk`（239,815 字节，SHA256 `7485fb64a5fe6d9cf56751c43d81c16f9e52093ee5c6bc87b402a9c329ef5e92`）。
>
> ℹ️ **V1.5.31（上一版本：按录屏重做首页 Hero 滑动过渡——仅当前海报与文案跟手平移，顶栏固定不动；左右相邻海报预览无缝衔接、不再整块拖出露黑底；松手平滑翻页或回弹，翻页动画完成同帧切换新海报/新文案）已正式发布**，Release 资产 `gytv-mobile-V1.5.31.apk`（239,942 字节，SHA256 `027316be71f9d7a8c3b9a520bdec84a1d441bad9fb0f94d537934e939304ccde`）。
>
> ℹ️ **V1.5.30（上一版本：修复首页最上方 Hero 海报左右滑动迟钝/滑不动——重写触摸分发、水平手势抢占并禁止外层 ScrollView 拦截、拖动跟随与快速甩动翻页）已正式发布**，Release 资产 `gytv-mobile-V1.5.30.apk`（238,347 字节，SHA256 `7f837d8b08b70fcc9952c9db8be4ece6254acbe62a589045a64b9903d7fd7930`）。
>
> ℹ️ **V1.5.29（上一版本：首页改版——Hero 可左右滑手动翻页；热门电影 / 热门剧集 / 热门综艺各占 2 行横向滑动海报；移除动漫栏目与底部动漫入口）已正式发布**，Release 资产 `gytv-mobile-V1.5.29.apk`（237,455 字节，SHA256 `387937e4a45e58569302464035794bcb702d8ec3e6295a726acb9de87d251e67`）。
>
> ℹ️ **V1.5.28（上一版本：首页 Hero 随机轮播 + 热门电影/剧集仅取豆瓣中国大陆条目：请求 `/api/home?region=cn`，排除美剧/韩剧/日剧等；需服务端 v2.3.8 同步上线）已正式发布**，Release 资产 `gytv-mobile-V1.5.28.apk`（234,336 字节，SHA256 `e116168173e6381c3aafee6b4d2d16e158c5ee0dae08d9347f36a98fae8e05e2`）。
>
> ℹ️ **V1.5.26（方案 A 深空极简唯一主题，完整重做手机端 UI；已移除暖金杂志 / 流光玻璃两套主题）已正式发布**，Release 资产 `gytv-mobile-V1.5.26.apk`（232,056 字节，SHA256 `5aef6dd940d2717a409ef7cbb6563b60fd7f433f900ec2b56cf07561b72d6b26`）。
>
> ✅ 发布状态：V1.5.39（用户反馈「安卓端播放界面锁定屏幕后锁定屏幕图标不会消失」：`PlayerActivity` 锁定后锁图标常驻——`hideControls` 的 locked 分支强制 `btnLock` 可见、`scheduleAutoHide` 在 locked 时直接 return；修复：新增 `LOCK_ICON_AUTO_HIDE_MS = 2200L` 与 `lockIconHideRunnable`，锁定后锁图标短暂展示约 2.2 秒再淡出并置 `GONE`；新增 `showLockIcon/scheduleLockIconHide` 统一管理；`hideControls` 的 locked 分支改为已可见时重新计时自动隐藏；`showControls` 在 locked 状态只短暂显示锁图标并返回；锁定状态点击屏幕（`GestureListener`）重新显示锁图标并重计时，HUD 改为「屏幕已锁定 / 点击锁图标解锁」；点击锁图标解锁后恢复控制栏；`onDestroy` 清理回调；版本 `V1.5.39`（`versionCode 51`）；仅手机端改动，TV 端保持 T2.4.28，服务端 v2.3.8 未动）已推送 main / tag `V1.5.39`，GitHub Actions 构建并发布 Release（main 运行 `52750504916`、tag 运行 `52750505027` 均 success；Release 非草稿、非预发布）；GitHub Release 资产 240,590 字节 / SHA256 `155fe9def3c6ae7f6ed79c3b054b1b9d1cf17dd3f0d3180c6b56904bc325c4df`（本地正式签名构建 240,586 字节，仅构建元数据差异，版本与签名一致），固定发布签名 `CN=GYTV Mobile`（versionCode 51 / versionName V1.5.39，Android 5.1.1 模拟器端到端实测通过，锁定后图标自动消失、点击屏幕重新唤出、解锁恢复控制栏，Release 资产复测通过，logcat 无 FATAL）。V1.5.38 归档为上一版本；回滚标签 `rollback-V1.5.38-official`（→ `ae2cf72`）已推送。
> 上一版 ✅ 发布状态：V1.5.38（用户反馈「将手机端/TV端截图中圈出的继续观看位置：角标显示总集数，底部显示观看到多少集以及观看百分比进度，在总播放记录里也这样显示」：手机端 `item_poster_a.xml` 新增海报右上角总集数角标 `tv_poster_badge`（仅观看记录显示）；`MainActivity.renderContinue` 继续观看卡片角标「第 N 集」→「全 N 集」（总集数）、底部「看到 mm:ss / 总时长」→「看到第 N 集 · P%」，进度条保留；`renderActiveTab` 的最近播放记录条目增加 badge「全 N 集」，meta 由「第 N 集 / 共 M 集 · P%」改为「看到第 N 集 · P%」，`buildGridCard` 绑定角标并隐藏普通电影/剧集/综艺海报的角标；版本 `V1.5.38`（`versionCode 50`）；同步 TV 端 T2.4.28，服务端 v2.3.8 未动）已推送 main / tag `V1.5.38`，GitHub Actions 构建并发布 Release（main 运行 `51896987858`、tag 运行 `51896987853` 均 success；Release 非草稿、非预发布）；GitHub Release 资产 240,219 字节 / SHA256 `6c7283ee5731944e0626104e840e8a664311ec148cda98aa518080bbfe5c6c03`（本地正式签名构建 240,225 字节，仅构建元数据差异，版本与签名一致），固定发布签名 `CN=GYTV Mobile`（versionCode 50 / versionName V1.5.38，Android 5.1.1 模拟器 + 360dp 窄屏端到端实测通过，首页继续观看与总播放记录角标/底部进度完整无截断、普通海报不显示角标、logcat 无 FATAL）。V1.5.37 归档为上一版本；回滚标签 `rollback-V1.5.37-official`（→ `a5d147b`）已推送。
> 上一版 ✅ 发布状态：V1.5.37（用户反馈「为什么有的海报高有的低，修复一下，手机TV端」：V1.5.36 按原图比例自适应高度，线上剧集原图多为 9:16（约 1.78）、电影/综艺多为 1.4~1.5，混排导致同排卡片高矮不一；`item_poster_a.xml` 的 `iv_poster` 改为 `match_parent` + `scaleType="centerCrop"`，`MainActivity` 中卡片高度统一为 `round(卡片宽 × 1.72)`（`buildGridCard` 把 `poster_box` 高度设为 `posterH`，首页两行横滑与三列海报墙同用 1.72 比例）；`PosterLoader` 透明占位固有尺寸同步 1080×1858；海报仍取豆瓣 `/view/photo/l/` 原图；版本 `V1.5.37`（`versionCode 49`）；仅手机端，TV 端同步 T2.4.24，服务端 v2.3.8 未动）已推送 main / tag `V1.5.37`，GitHub Actions 构建并发布 Release（main 运行 `51765503519`、tag 运行 `51765503554` 均 success；Release 非草稿、非预发布）；GitHub Release 资产 240,025 字节 / SHA256 `d93a18f45045cad1c50f86f3188c1c928bf2a0683d983d36ee8970f5ad038695`（本地正式签名构建 240,040 字节 / SHA256 `a6ce7cccc133dbac4f4bee889cc7d122153769abfb07eb3765f2b090f16e95ae`，仅构建元数据差异，版本与签名一致），固定发布签名 `CN=GYTV Mobile`（versionCode 49 / versionName V1.5.37，Android 5.1.1 模拟器端到端实测通过）。V1.5.36 归档为上一版本；回滚标签 `rollback-V1.5.36-official`（→ `58b7b53`）已推送。
> 上一版 ✅ 发布状态：V1.5.36（用户反馈「手机端和电视端直接去掉外面的边框，只保留海报」：`item_poster_a.xml` 的 `poster_box` 去掉 `android:background="@drawable/poster_card_bg"`（1dp 白色描边 + 深色渐变底）与四周 1dp 内边距，海报直接铺满列宽；`buildGridCard` 保留 `ThemeManager.clipRounded(posterBox, 8dp)` 轻微圆角；海报地址仍走 V1.5.35 的 `PosterStore.uncropPosterUrl()` 原图（`/view/photo/l/`）保证自带文字完整；版本 `V1.5.36`（`versionCode 48`）；仅手机端，TV 端同步 T2.4.23，服务端 v2.3.8 未动）已推送 main / tag `V1.5.36`，GitHub Actions 构建并发布 Release（main 运行 `51758510281`、tag 运行 `51758510502` 均 success；Release 非草稿、非预发布）；GitHub Release 资产 240,046 字节 / SHA256 `614171c258dfc443561713fb4aff3c1d0f2f5914d8afab3cf4a39168204020f0`（本地正式签名构建 240,042 字节 / SHA256 `e5b58f35461bdef389e2285ba788bfa6193fa77df096201ddc2710d47a7dd2a5`，仅构建元数据差异，版本与签名一致），固定发布签名 `CN=GYTV Mobile`（versionCode 48 / versionName V1.5.36，Android 5.1.1 模拟器端到端实测通过）。V1.5.35 归档为上一版本；回滚标签 `rollback-V1.5.35-official`（→ `e18200b`）已推送。
> 上一版 ✅ 发布状态：V1.5.35（用户反馈「为什么黑边越来越多…我说的是海报有字体遮挡…让字体可以完全展示出来，且海报与边框不要留那么多黑边」：根因是服务端下发的豆瓣海报地址为 `s/m/l_ratio_poster`（豆瓣 2:3 裁剪版，实测同一张海报裁剪版 1080x1619、原图 1080x1920，顶部「优酷出品」与底部「今日开播/优酷/酷喵TV/出品方」等自带文字在源图里已被裁掉）；`PosterStore.normalizeUrl()` 新增 `uncropPosterUrl()` 把 `s/m/l_ratio_poster` 统一改写为 `l` 原图（明文与 image-proxy 的 %2F 编码均命中，无需改服务端）；`item_poster_a.xml` 去掉左右 12dp/上下 16dp 大留白改 1dp 描边，`poster_box` 与 `iv_poster` 高度 `wrap_content` + `adjustViewBounds` 跟随原图比例铺满、无黑边无裁切；`poster_card_bg` 圆角 14→8dp 并恢复 `clipRounded(posterBox, 8dp)` 轻微收边；`PosterLoader` 增加透明占位比例避免高度塌陷；版本 `V1.5.35`（`versionCode 47`）；仅手机端，TV 端同步 T2.4.22，服务端 v2.3.8 未动）已推送 main / tag `V1.5.35`，GitHub Actions 构建并发布 Release（main 运行 `51755185971`、tag 运行 `51755185861` 均 success；Release 非草稿、非预发布）；GitHub Release 资产 240,109 字节 / SHA256 `ff441771330df8dae740207a8785cb195102dde69027aaaf42d4e83d4e082c85`（本地正式签名构建 240,108 字节 / SHA256 `b0572c4f85c3500a14d61945adccce55a44f1b9805eab3c6def22a99b7928dba`，仅构建元数据差异，版本与签名一致），固定发布签名 `CN=GYTV Mobile`（versionCode 47 / versionName V1.5.35，Android 5.1.1 模拟器端到端实测通过）。V1.5.34 归档为上一版本；回滚标签 `rollback-V1.5.34-official`（→ `8207281`）已推送。
> 上一版 ✅ 发布状态：V1.5.34（用户反馈「继续缩小，依旧有遮挡」：`item_poster_a.xml` 的 `poster_box` 内边距由左右 5dp / 上下 10dp 加大到左右 12dp / 上下 16dp，海报在卡片内明显再缩小一圈、四周留白更宽；`MainActivity` 首页横滑栏目与海报墙卡片的框高比例由 1.45 调整为 1.40，卡片更矮一档；仍为 fitCenter 完整显示、不做圆角裁剪；版本 `V1.5.34`（`versionCode 46`）；仅手机端，TV 端同步 T2.4.21，服务端 v2.3.8 未动）已推送 main / tag `V1.5.34`，GitHub Actions 构建并发布 Release（main 运行 `51749425422`、tag 运行 `51749425026` 均 success；Release 非草稿、非预发布）；GitHub Release 资产 239,898 字节 / SHA256 `bcf674d92fddac3575d2df03ef0de5fe9336b7bac50a18d8ba6b91d65761479b`（本地正式签名构建 239,903 字节 / SHA256 `93a1977a505cb367ae3ef994f185d0034b641bc5b3cac44ef1251d8248b53404`，仅构建元数据差异，版本与签名一致），固定发布签名 `CN=GYTV Mobile`（versionCode 46 / versionName V1.5.34，Android 5.1.1 模拟器端到端实测通过）。V1.5.33 归档为上一版本；回滚标签 `rollback-V1.5.33-official`（→ `e546e73`）已推送。
> 上一版 ✅ 发布状态：V1.5.33（用户反馈海报再小一点仍有点遮挡：`item_poster_a.xml` 的 `poster_box` 增加四周内边距（左右 5dp / 上下 10dp），海报在框内再内缩一圈、四周均匀留白；`MainActivity.buildGridCard` 移除 `ThemeManager.clipRounded(posterBox, 13f)`，不再对海报容器做 13dp 圆角裁剪（此前 2:3 海报在 1.45 框内几乎贴满，圆角直接切入海报四角、切掉自带文字）；卡片圆角背景保留，标题/评分元信息不变；版本 `V1.5.33`（`versionCode 45`）；仅手机端，TV 端同步 T2.4.20，服务端 v2.3.8 未动）已推送 main / tag `V1.5.33`，GitHub Actions 构建并发布 Release（main 运行 `51746495917`、tag 运行 `51746495958` 均 success；Release 非草稿、非预发布）；GitHub Release 资产 239,916 字节 / SHA256 `07d21a73703b0b9ec673d4c7cd4e995a262b3c1343d42edcad6da48f33148e5c`（本地正式签名构建 239,912 字节 / SHA256 `1a8cf3212a295fe72d4e6ca880e74be5335bfbe760351460d66fec80f97a6877`，仅构建元数据差异，版本与签名一致），固定发布签名 `CN=GYTV Mobile`（versionCode 45 / versionName V1.5.33，Android 5.1.1 模拟器端到端实测通过）。V1.5.32 归档为上一版本；回滚标签 `rollback-V1.5.32-official`（→ `8e320d4`）已推送。
> 上一版 ✅ 发布状态：V1.5.32（按截图修复海报遮挡文字：`item_poster_a.xml` 的 `iv_poster` 由 `centerCrop` 改为 `fitCenter`，海报按原比例缩小完整显示在卡片框内，上下/左右不再裁切；移除压在海报左上角的评分胶囊 `tv_poster_rate` 与 `buildGridCard` 对应代码，海报自带片名/台标不再被遮挡；评分仍保留在标题下方元信息行（如「★ 8.8 · 2024」）；版本 `V1.5.32`（`versionCode 44`）；仅手机端，TV 端同步 T2.4.19，服务端 v2.3.8 未动）已推送 main / tag `V1.5.32`，GitHub Actions 构建并发布 Release（main 运行 `51732378221`、tag 运行 `51732378274` 均 success；Release 非草稿、非预发布）；GitHub Release 资产 239,815 字节 / SHA256 `7485fb64a5fe6d9cf56751c43d81c16f9e52093ee5c6bc87b402a9c329ef5e92`（本地正式签名构建 239,829 字节 / SHA256 `0720673f8c4ec2477fe78f84e0d235a6c29c3a9276ff09a5a6f0dd7771ae67db`，仅构建元数据差异，版本与签名一致），固定发布签名 `CN=GYTV Mobile`（versionCode 44 / versionName V1.5.32，Android 5.1.1 模拟器端到端实测通过）。V1.5.31 归档为上一版本；回滚标签 `rollback-V1.5.31-official`（→ `2ca780a`）已推送。
> 上一版 ✅ 发布状态：V1.5.31（按录屏重做首页 Hero 滑动：只平移当前海报+文案（`setDragViews`），顶部栏保持固定不再被拖出屏幕；hero_box 内新增 previous/next 相邻海报预览层（`iv_hero_peek_prev`/`iv_hero_peek_next`，置于最底层、与当前页共享固定压暗），拖动时从左右无缝进入，不再露大片黑底；拖动 1:1 跟手、文案随位移淡出；松手按位移 ≥ max(2×touchSlop, 屏宽 14%) 或水平速度 ≥ max(minFling, 600) 判定翻页，`ValueAnimator` 平滑滑到 ±W（110~240ms），未达阈值平滑回弹；翻页动画结束后同帧回调切换新海报/新文案/新邻页（PosterLoader 同尺寸同地址内存命中不闪黑）并复位位移；按下暂停自动轮播并对齐当前帧数据、手势结束恢复 5 秒轮播；仅 1 张关闭翻页；点击立即播放/详情/顶栏图标与纵向滚动页面不受影响；仅手机端，TV 端与服务端未动）已推送 main / tag `V1.5.31`，GitHub Actions 构建并发布 Release（main 运行 `51726401092`、tag 运行 `51726400685` 均 success；Release 非草稿、非预发布）；GitHub Release 资产 239,942 字节 / SHA256 `027316be71f9d7a8c3b9a520bdec84a1d441bad9fb0f94d537934e939304ccde`（本地正式签名构建 239,952 字节 / SHA256 `c3de195cc90476402839349b1d4d764b0c4345a7549a931481825e145b3e380d`，仅构建元数据差异，版本与签名一致），固定发布签名 `CN=GYTV Mobile`（versionCode 43 / versionName V1.5.31，Android 5.1.1 模拟器端到端实测通过）。V1.5.30 归档为上一版本；回滚标签 `rollback-V1.5.30-official`（→ `2701530`）已推送。
> 上一版 ✅ 发布状态：V1.5.30（修复首页最上方 Hero 海报左右滑动迟钝/滑不动：重写 HeroSwipeLayout 触摸分发——DOWN 必须消费才能持续收到 MOVE；水平占优即 requestDisallowInterceptTouchEvent(true) 抢占手势、防止外层纵向 ScrollView 抢走；拖动时内容跟随手指位移（限位阻尼），松手按滑动距离（≥ max(2×touchSlop, 屏宽 6%)）或快速甩动（速度）触发翻页；轻触仍可点击立即播放/详情/顶栏图标，纵向滑动仍交还页面滚动；仅手机端）已推送 main / tag `V1.5.30`，GitHub Actions 构建并发布 Release（main 运行 `51713834369`、tag 运行 `51713834674` 均 success；Release 非草稿、非预发布）；GitHub Release 资产 238,347 字节 / SHA256 `7f837d8b08b70fcc9952c9db8be4ece6254acbe62a589045a64b9903d7fd7930`（本地正式签名构建 238,358 字节 / SHA256 `5de67b60e28a620eee17e94d7786033de0e23ba82ed994e62d08685da539d4d1`，仅构建元数据差异，版本与签名一致），固定发布签名 `CN=GYTV Mobile`（versionCode 42 / versionName V1.5.30，Android 5.1.1 模拟器端到端实测通过）。V1.5.29 归档为上一版本；回滚标签 `rollback-V1.5.29-official`（→ `3ee0f01`）已推送。
> 上一版 ✅ 发布状态：V1.5.29（首页改版：Hero 可左右滑手动翻页；热门电影 / 热门剧集 / 热门综艺顺序排列，各占 2 行横向滑动海报（每行独立横滑、约 3.3 张可视）；移除动漫：底部导航 首页/电影/剧集/综艺 四项，首页不再展示今日新番；仅手机端，TV 端与服务端未动）Release 资产 237,455 字节 / SHA256 `387937e4a45e58569302464035794bcb702d8ec3e6295a726acb9de87d251e67`（main `51697818900`、tag `51697818828` success）。
> 上一版 ✅ 发布状态：V1.5.28（首页 Hero 改为热播剧集随机轮播 + 热门电影/热门剧集只取豆瓣中国大陆，手机端 `/api/home?limit=20&region=cn`；服务端 v2.3.8 翻页补齐）Release 资产 234,336 字节 / SHA256 `e116168173e6381c3aafee6b4d2d16e158c5ee0dae08d9347f36a98fae8e05e2`（main `51292988887`、tag `51292988374` success）。

| 版本 | 安装包 |
| --- | --- |
| **V1.5.39（线上最新）** | [gytv-mobile-V1.5.39.apk](https://github.com/1240882294/GYTV-Mobile/releases/download/V1.5.39/gytv-mobile-V1.5.39.apk)（240,590 字节，SHA256 `155fe9def3c6ae7f6ed79c3b054b1b9d1cf17dd3f0d3180c6b56904bc325c4df`） | 播放页锁定屏幕后锁图标不再常驻：锁定后约 2.2 秒自动淡出隐藏，锁定状态点击屏幕重新唤出锁图标与提示，点击图标解锁恢复控制栏；仅手机端，TV 端保持 T2.4.28，服务端未动；固定发布签名 `CN=GYTV Mobile` |
| V1.5.38（上一版本） | [gytv-mobile-V1.5.38.apk](https://github.com/1240882294/GYTV-Mobile/releases/download/V1.5.38/gytv-mobile-V1.5.38.apk)（240,219 字节，SHA256 `6c7283ee5731944e0626104e840e8a664311ec148cda98aa518080bbfe5c6c03`） | 继续观看与总播放记录卡片：右上角标显示总集数「全 N 集」，底部显示「看到第 N 集 · P%」观看百分比进度，保留底部进度条；普通电影/剧集/综艺海报不显示角标；同步 TV 端 T2.4.28，服务端未动；固定发布签名 `CN=GYTV Mobile` |
| V1.5.37（上一版本） | [gytv-mobile-V1.5.37.apk](https://github.com/1240882294/GYTV-Mobile/releases/download/V1.5.37/gytv-mobile-V1.5.37.apk)（240,025 字节，SHA256 `d93a18f45045cad1c50f86f3188c1c928bf2a0683d983d36ee8970f5ad038695`） | 海报卡片统一 1.72:1 等高齐平：`iv_poster` 改 `match_parent` + `centerCrop`，卡片高度 `round(宽 × 1.72)`，修复有的高有的低；9:16 海报上下仅微裁约 1.6%，自带文字完整；仅手机端，TV 端同步 T2.4.24，服务端未动；固定发布签名 `CN=GYTV Mobile` |
| V1.5.36（上一版本） | [gytv-mobile-V1.5.36.apk](https://github.com/1240882294/GYTV-Mobile/releases/download/V1.5.36/gytv-mobile-V1.5.36.apk)（240,046 字节，SHA256 `614171c258dfc443561713fb4aff3c1d0f2f5914d8afab3cf4a39168204020f0`） | 去掉海报外框与内边距，只保留海报本身：`poster_box` 去掉 `poster_card_bg` 描边底与 1dp 留白，8dp 小圆角保留，海报按原比例铺满列宽；仅手机端，TV 端同步 T2.4.23，服务端未动；固定发布签名 `CN=GYTV Mobile` |
| V1.5.35（上一版本） | [gytv-mobile-V1.5.35.apk](https://github.com/1240882294/GYTV-Mobile/releases/download/V1.5.35/gytv-mobile-V1.5.35.apk)（240,109 字节，SHA256 `ff441771330df8dae740207a8785cb195102dde69027aaaf42d4e83d4e082c85`） | 海报自带文字完整显示：豆瓣 `s/m/l_ratio_poster` 改写为 `l` 原图（去掉 2:3 源图裁剪）；去掉大留白改 1dp 描边 + 8dp 小圆角，卡片高度按海报原比例自适应铺满、无黑边无裁切；仅手机端，TV 端同步 T2.4.22，服务端未动；固定发布签名 `CN=GYTV Mobile` |
| V1.5.34（上一版本） | [gytv-mobile-V1.5.34.apk](https://github.com/1240882294/GYTV-Mobile/releases/download/V1.5.34/gytv-mobile-V1.5.34.apk)（239,898 字节，SHA256 `bcf674d92fddac3575d2df03ef0de5fe9336b7bac50a18d8ba6b91d65761479b`） | 海报继续缩小：`poster_box` 内边距加大到左右 12dp / 上下 16dp，卡片框高比例 1.45→1.40，海报在框内明显再缩小一圈、留白更宽；仍为 fitCenter 完整显示、不做圆角裁剪；仅手机端，TV 端同步 T2.4.21，服务端未动；固定发布签名 `CN=GYTV Mobile` |
| V1.5.33（上一版本） | [gytv-mobile-V1.5.33.apk](https://github.com/1240882294/GYTV-Mobile/releases/download/V1.5.33/gytv-mobile-V1.5.33.apk)（239,916 字节，SHA256 `07d21a73703b0b9ec673d4c7cd4e995a262b3c1343d42edcad6da48f33148e5c`） | 海报再缩小一圈：海报容器四周内边距留白（左右 5dp / 上下 10dp），海报在框内再内缩、四周均匀留白；取消容器 13dp 圆角裁剪（`clipRounded`），海报四角与自带文字不再被切；标题/评分元信息不变；仅手机端，TV 端同步 T2.4.20，服务端未动；固定发布签名 `CN=GYTV Mobile` |
| V1.5.32（上一版本） | [gytv-mobile-V1.5.32.apk](https://github.com/1240882294/GYTV-Mobile/releases/download/V1.5.32/gytv-mobile-V1.5.32.apk)（239,815 字节，SHA256 `7485fb64a5fe6d9cf56751c43d81c16f9e52093ee5c6bc87b402a9c329ef5e92`） | 海报缩小完整显示：`iv_poster` 改 `fitCenter`，按原比例完整显示不再裁切海报自带文字；移除压在海报左上角的评分胶囊（评分保留在标题下方「★ 评分 · 年份」）；仅手机端，TV 端同步 T2.4.19，服务端未动；固定发布签名 `CN=GYTV Mobile` |
| V1.5.31（上一版本） | [gytv-mobile-V1.5.31.apk](https://github.com/1240882294/GYTV-Mobile/releases/download/V1.5.31/gytv-mobile-V1.5.31.apk)（239,942 字节，SHA256 `027316be71f9d7a8c3b9a520bdec84a1d441bad9fb0f94d537934e939304ccde`） | 按录屏重做首页 Hero 滑动过渡：仅当前海报 + 文案跟手平移，顶栏固定不动；左右相邻海报预览从两侧无缝滑入（不再整块拖走露黑底、不闪旧图）；松手平滑翻页（位移 ≥ max(2×touchSlop, 屏宽 14%) 或甩动）或回弹，翻页动画完成同帧切换新海报/新文案；按下暂停自动轮播、结束恢复 5 秒；点击按钮与纵向滚动不受影响；仅手机端，服务端与 TV 端未动；固定发布签名 `CN=GYTV Mobile` |
| V1.5.30（上一版本） | [gytv-mobile-V1.5.30.apk](https://github.com/1240882294/GYTV-Mobile/releases/download/V1.5.30/gytv-mobile-V1.5.30.apk)（238,347 字节，SHA256 `7f837d8b08b70fcc9952c9db8be4ece6254acbe62a589045a64b9903d7fd7930`） | 修复首页最上方 Hero 海报左右滑动迟钝/滑不动：重写 HeroSwipeLayout 触摸分发（DOWN 消费、水平手势抢占并禁止外层 ScrollView 拦截、拖动跟随手指、松手按距离或甩动翻页）；轻触按钮与纵向滚动不受影响；仅手机端，服务端与 TV 端未动；固定发布签名 `CN=GYTV Mobile` |
| V1.5.29（上一版本） | [gytv-mobile-V1.5.29.apk](https://github.com/1240882294/GYTV-Mobile/releases/download/V1.5.29/gytv-mobile-V1.5.29.apk)（237,455 字节，SHA256 `387937e4a45e58569302464035794bcb702d8ec3e6295a726acb9de87d251e67`） | 首页改版：最上方 Hero 轮播支持左右滑动手动翻页（左滑下一张/右滑上一张、循环，翻页后重置 5 秒自动轮播）；继续观看保留；下方依次为热门电影、热门剧集、热门综艺，各占 2 行横向滑动海报（行内横滑，标题 + 共 N 部 + 查看全部）；移除动漫（底部导航 4 项：首页/电影/剧集/综艺；首页不再显示今日新番）；仅手机端，服务端与 TV 端未动；固定发布签名 `CN=GYTV Mobile` |
| V1.5.28（上一版本） | [gytv-mobile-V1.5.28.apk](https://github.com/1240882294/GYTV-Mobile/releases/download/V1.5.28/gytv-mobile-V1.5.28.apk)（234,336 字节，SHA256 `e116168173e6381c3aafee6b4d2d16e158c5ee0dae08d9347f36a98fae8e05e2`） | 首页 Hero 随机轮播（含 V1.5.27）+ 热门电影/热门剧集只取豆瓣中国大陆：手机端 `/api/home?limit=20&region=cn`，服务端按豆瓣卡片地区过滤「中国大陆」并翻页补齐；排除美剧、韩剧、日剧等；热门综艺/新番不变；TV 端自 T2.4.18 起同样请求 region=cn |
| V1.5.27（已并入 V1.5.28，未单独发布） | `/workspace/APK/gytv-mobile-V1.5.27.apk`（234,313 字节，SHA256 `c56f189cdb2e7c8f2710df53a736158ace2dd3f1d8e84b6ab05d8deb4ee033bc`） | 首页 Hero「本周热播 · 热播剧集」改为随机轮播：启动/数据变化时从热播剧集随机洗牌抽取 5 部（不足 5 部取全部，无剧集回退热门电影），每 5 秒自动切换（海报与文案淡出淡入），眉题旁 5 个轮播指示点；同一批数据刷新保持顺序与进度，点击播放/详情打开当前影片，切栏目/离开页面暂停、返回恢复；仅手机端，TV 端未动；固定发布签名 `CN=GYTV Mobile` |
| V1.5.26（上一版本） | [gytv-mobile-V1.5.26.apk](https://github.com/1240882294/GYTV-Mobile/releases/download/V1.5.26/gytv-mobile-V1.5.26.apk)（232,056 字节，SHA256 `5aef6dd940d2717a409ef7cbb6563b60fd7f433f900ec2b56cf07561b72d6b26`） | 按方案 A「深空极简」完整重做手机端 UI：沉浸 Hero + 继续观看横滑 + 3 列海报墙 + 底部胶囊导航（首页/电影/剧集/综艺/动漫），详情页沉浸头图 + 白胶囊播放 + 选集 + 短评 + 演职员；移除暖金杂志 / 流光玻璃两套主题与设置页主题切换；弹窗/账号行/输入框/更新弹窗统一深空极简；仅手机端，TV 端未动；固定发布签名 `CN=GYTV Mobile` |
| V1.5.25（已被 V1.5.26 取代） | `/workspace/APK/gytv-mobile-V1.5.25.apk`（231,136 字节，SHA256 `f4dc28a6107afc1e99d6bba60c2817453aeb5e87e3b351abb463b633bf8d5eee`） | 三套主题皮肤同时内置：深空极简（纯黑+白胶囊+青绿）、暖金杂志（暖黑+琥珀金+衬线+米白相框）、流光玻璃（极光+毛玻璃+青绿→天蓝渐变，默认延续 V1.5.24）；设置页新增「主题皮肤」三按钮直接切换并即时重建；首页/详情/搜索/设置全页套用，系统导航栏底色跟随主题；仅手机端改动，TV 端未动；固定发布签名 `CN=GYTV Mobile` |
| V1.5.24（上一版本） | [gytv-mobile-V1.5.24.apk](https://github.com/1240882294/GYTV-Mobile/releases/download/V1.5.24/gytv-mobile-V1.5.24.apk) | 修复底部系统导航栏浅色白边：页面统一深空色导航栏（#050A14）、关闭系统对比度遮罩、系统栏图标保持浅色，兼容 Android 5.0~16；仅系统栏适配，业务逻辑与播放链路不变；固定发布签名 `CN=GYTV Mobile` |
| V1.5.23（上一版本） | [gytv-mobile-V1.5.23.apk](https://github.com/1240882294/GYTV-Mobile/releases/download/V1.5.23/gytv-mobile-V1.5.23.apk) | 液态悬浮玻璃 UI：动态极光背景 + 带悬浮投影/镜面高光/流动光带/折射亮环的玻璃面板与圆角玻璃弹窗，覆盖首页/详情/搜索/设置/播放页/登录/更新弹窗；仅界面改动，业务逻辑与播放链路不变；固定发布签名 `CN=GYTV Mobile` |
| V1.5.21 | [gytv-mobile-V1.5.21.apk](https://github.com/1240882294/GYTV-Mobile/releases/download/V1.5.21/gytv-mobile-V1.5.21.apk) | 起播流水线化（detail 返回即探测当前源、搜索并行）；沿用上次线路可用提前结束、不可用自动等待其它候选并回退；已知线路全失败自动补搜其它片源；补齐失败路径日志；主界面配置变化不重建防重复请求；固定发布签名 `CN=GYTV Mobile` |
| V1.5.20（上一版本） | [gytv-mobile-V1.5.20.apk](https://github.com/1240882294/GYTV-Mobile/releases/download/V1.5.20/gytv-mobile-V1.5.20.apk) | 自动下一集/选集沿用当前线路 + 最近播放/继续播放优先沿用上次线路；含 V1.5.19 冷启动/首次切账号主界面海报黑屏优化与本地运行日志；固定发布签名 `CN=GYTV Mobile` |
| V1.5.18 | [gytv-mobile-V1.5.18.apk](https://github.com/1240882294/GYTV-Mobile/releases/download/V1.5.18/gytv-mobile-V1.5.18.apk) | 修复从热门电影/热门剧集海报进入详情页卡死、闪退及显示大段原始 JSON「乱码」：JSON 响应上限 2MB→16MB、超限不再静默截断而抛简短错误；解析异常不再携带原始响应体，错误提示统一清洗并限制显示行数；固定发布签名 `CN=GYTV Mobile` |
| V1.5.17 | [gytv-mobile-V1.5.17.apk](https://github.com/1240882294/GYTV-Mobile/releases/download/V1.5.17/gytv-mobile-V1.5.17.apk) | 公共/用户分层本地海报固化 + 首页公共数据本地快照，修复切换账号后栏目切换海报不刷新（公共海报落公共目录全账号共用，最近播放海报按用户隔离目录固化，内存位图缓存 + 会话代次防串号）；固定发布签名 `CN=GYTV Mobile` |
| V1.5.16 | [gytv-mobile-V1.5.16.apk](https://github.com/1240882294/GYTV-Mobile/releases/download/V1.5.16/gytv-mobile-V1.5.16.apk) | 最近播放海报优先从服务端持久化地址加载（解析 `cover_server`，`/api/playrecords/poster` 服务端已保存海报直接命中，失败自动回退原始 `cover`）；固定发布签名 `CN=GYTV Mobile` |
| V1.5.15 | [gytv-mobile-V1.5.15.apk](https://github.com/1240882294/GYTV-Mobile/releases/download/V1.5.15/gytv-mobile-V1.5.15.apk) | 首页「最近播放」长按海报弹出确认框删除观看记录（`DELETE /api/playrecords?key=`，成功即时移除并刷新网格计数）；固定发布签名 `CN=GYTV Mobile` |
| V1.5.14 | [gytv-mobile-V1.5.14.apk](https://github.com/1240882294/GYTV-Mobile/releases/download/V1.5.14/gytv-mobile-V1.5.14.apk) | 修复首次搜索总提示“搜索失败”、第二次才能搜到：`/api/search` 聚合请求超时 15s→45s + 超时/5xx 自动重试一次 + 请求序号防串结果 + 明确错误提示；固定发布签名 `CN=GYTV Mobile` |
| V1.5.13 | [gytv-mobile-V1.5.13.apk](https://github.com/1240882294/GYTV-Mobile/releases/download/V1.5.13/gytv-mobile-V1.5.13.apk) | 搜索页新增与 Web 一致的「聚合」开关（默认开启：相关性过滤 + 同名同年按标题/年份/类型分组 + 播放源列表/集数统计，点击聚合卡片按片名+年份优选播放源；关闭查看全部原始片源），搜索结果均展示海报；固定发布签名 `CN=GYTV Mobile` |
| V1.5.12 | [gytv-mobile-V1.5.12.apk](https://github.com/1240882294/GYTV-Mobile/releases/download/V1.5.12/gytv-mobile-V1.5.12.apk) | 正式版：首页海报卡片内缩留边不被圆角裁切 + 详情页改版（模糊海报头图/折叠简介/圆头像演员/金色继续播放/收藏/分段选集 8 列/上次看到定位）+ 播放页新加载动画 + 横滑 HUD 实时进度条 + 账号管理弹窗重做 + 设置退出按钮去红；固定发布签名 `CN=GYTV Mobile` |
| V1.5.7 | [gytv-mobile-V1.5.7.apk](https://github.com/1240882294/GYTV-Mobile/releases/download/V1.5.7/gytv-mobile-V1.5.7.apk) | 设置页移除「服务器地址」显示；播放页锁屏图标继续向右移（marginLeft 24dp→48dp）；固定发布签名 `CN=GYTV Mobile` |
| V1.5.6 | [gytv-mobile-V1.5.6.apk](https://github.com/1240882294/GYTV-Mobile/releases/download/V1.5.6/gytv-mobile-V1.5.6.apk) | 线路面板「搜索所有源并测速」按钮移到右侧；横滑手势实时显示并跟随底部进度条 |
| V1.5.5 | [gytv-mobile-V1.5.5.apk](https://github.com/1240882294/GYTV-Mobile/releases/download/V1.5.5/gytv-mobile-V1.5.5.apk) | 播放画面按原视频比例完整显示（letterbox / pillarbox），不拉伸不裁切 |
| V1.5.4 | [gytv-mobile-V1.5.4.apk](https://github.com/1240882294/GYTV-Mobile/releases/download/V1.5.4/gytv-mobile-V1.5.4.apk) |
| V1.5.3 | [gytv-mobile-V1.5.3.apk](https://github.com/1240882294/GYTV-Mobile/releases/download/V1.5.3/gytv-mobile-V1.5.3.apk) |
| V1.5.2 | [gytv-mobile-V1.5.2.apk](https://github.com/1240882294/GYTV-Mobile/releases/download/V1.5.2/gytv-mobile-V1.5.2.apk) |
| V1.5.1 | [gytv-mobile-V1.5.1.apk](https://github.com/1240882294/GYTV-Mobile/releases/download/V1.5.1/gytv-mobile-V1.5.1.apk) |
| V1.5.0 | [gytv-mobile-V1.5.0.apk](https://github.com/1240882294/GYTV-Mobile/releases/download/V1.5.0/gytv-mobile-V1.5.0.apk) |
| V1.4.0 | [gytv-mobile-V1.4.0.apk](https://github.com/1240882294/GYTV-Mobile/releases/download/V1.4.0/gytv-mobile-V1.4.0.apk) |
| V1.3.5 | [gytv-mobile-V1.3.5.apk](https://github.com/1240882294/GYTV-Mobile/releases/download/V1.3.5/gytv-mobile-V1.3.5.apk) |
| V1.3.4 | [gytv-mobile-V1.3.4.apk](https://github.com/1240882294/GYTV-Mobile/releases/download/V1.3.4/gytv-mobile-V1.3.4.apk) |
| V1.3.3 | [gytv-mobile-V1.3.3.apk](https://github.com/1240882294/GYTV-Mobile/releases/download/V1.3.3/gytv-mobile-V1.3.3.apk) |
| V1.3.2 | [gytv-mobile-V1.3.2.apk](https://github.com/1240882294/GYTV-Mobile/releases/download/V1.3.2/gytv-mobile-V1.3.2.apk) |

> TV 端安装包请到独立仓库下载：[GYTV-TV Releases](https://github.com/1240882294/GYTV-TV/releases)。

## 版本 V1.5.39（播放页锁定屏幕后锁图标自动隐藏；已发布 GitHub Release）

- **用户反馈**：「安卓端播放界面锁定屏幕后锁定屏幕图标不会消失」（附播放页截图，左侧锁图标持续显示）。
- **根因**：`PlayerActivity.hideControls` 的 `locked` 分支强制 `btnLock.setVisibility(VISIBLE)`，`scheduleAutoHide` 在 `locked` 时直接 return，锁图标没有任何自动隐藏逻辑，因此锁定后长期残留。
- **实现**（手机端 GYTV-Mobile 提交 `4d47efd`，版本 `V1.5.39` / `versionCode 51`；仅手机端，TV 端保持 T2.4.28，服务端 v2.3.8 未动）：
  - 新增 `LOCK_ICON_AUTO_HIDE_MS = 2200L` 与 `lockIconHideRunnable`：锁定状态下延时 180ms 淡出锁图标并置 `GONE`；
  - 新增 `showLockIcon(boolean autoHide)` / `scheduleLockIconHide()` 统一管理锁图标显示与定时隐藏；
  - `toggleLock`：锁定时 `showLockIcon(true)` 短暂显示后自动消失，解锁时清理定时并恢复控制栏；
  - `hideControls` 的 `locked` 分支不再强制可见，仅在已可见时重新计时自动隐藏；
  - `showControls` 在 `locked` 状态只调用 `showLockIcon(true)` 并返回，避免锁定期间起播/切集回调拉起控制栏；
  - 锁定状态点击屏幕（`GestureListener`）：重新显示锁图标并重新计时，HUD 改为「屏幕已锁定 / 点击锁图标解锁」；
  - `onDestroy` 清理 `lockIconHideRunnable`；版本号 `app/build.gradle` `versionCode 51` / `versionName 'V1.5.39'`，`ApiClient` 兜底版本串同步。
- **实测**（Android 5.1.1 / API 22 模拟器 + 本地 HTTPS Mock，正式签名包 240,586 字节，`CN=GYTV Mobile`，versionCode 51 / V1.5.39）：播放《三体》第 3 集，点击左侧锁图标后顶部/底部控制栏立即隐藏、锁图标短暂显示；约 2.2 秒后锁图标自动淡出消失；锁定状态点击屏幕锁图标重新出现（并显示「屏幕已锁定 / 点击锁图标解锁」提示），约 2.2 秒后再消失；点击该图标解锁，顶部标题栏与底部进度/控制栏恢复；更新弹窗当前版本 V1.5.39；Release 资产安装后复测通过；logcat 无 FATAL；截图 `/workspace/APK/手机端V1.5.39-锁屏图标自动隐藏/`（01 锁定后锁图标短暂显示、02 锁定约2.2秒后锁图标自动消失、03 锁定状态点击屏幕唤出锁图标与提示、04 点击锁图标解锁恢复控制栏）。
- **版本与发布**：`V1.5.39`（`versionCode 51`，tag `V1.5.39`，提交 `4d47efd`）已推送 main / tag 并发布 Release（Actions main `52750504916`、tag `52750505027` 均 success；Release 非草稿、非预发布，资产 `gytv-mobile-V1.5.39.apk` 240,590 字节 / SHA256 `155fe9def3c6ae7f6ed79c3b054b1b9d1cf17dd3f0d3180c6b56904bc325c4df`；本地正式签名构建 240,586 字节，仅构建元数据差异）；`apksigner` 校验 `CN=GYTV Mobile`，`aapt` 校验包名 `com.gytv.mobile`、versionCode 51、versionName `V1.5.39`；快照 `/workspace/rollback/V1.5.39-official/`，回滚标签 `rollback-V1.5.38-official`（→ `ae2cf72`）已推送。TV 端保持 T2.4.28。

## 版本 V1.5.38（继续观看与总播放记录显示总集数角标 + 看到第几集/观看百分比进度；已发布 GitHub Release）

- **用户反馈**：「将手机端TV端我截图中画圈的位置角标显示总集数，底部显示观看到多少集，以及观看百分比进度，在总播放记录里也这样显示」。
- **实现**（手机端 GYTV-Mobile 提交 `f255c20`，版本 `V1.5.38` / `versionCode 50`；同步 TV 端 T2.4.28，服务端 v2.3.8 未动）：
  - 继续观看卡片（`MainActivity.renderContinue`）：右上角标 `tv_continue_ep` 由「第 N 集」改为「全 N 集」（总集数 `totalEpisodes`），底部副标题由「看到 mm:ss / 总时长」改为「看到第 N 集 · P%」（`totalTime>0` 时显示观看百分比），底部青绿进度条保留。
  - 总播放记录/最近播放（`MainActivity.renderActiveTab` 的 `TAB_RECORDS`）：`GridEntry` 新增 `badge`，角标为「全 N 集」；meta 由「第 N 集 / 共 M 集 · P%」改为「看到第 N 集 · P%」，底部进度条保留；`item_poster_a.xml` 海报右上新增 `tv_poster_badge`（默认 `gone`），`buildGridCard` 仅对记录条目绑定角标与进度条，普通电影/剧集/综艺海报隐藏。
  - 版本号：`app/build.gradle` `versionCode 50` / `versionName 'V1.5.38'`；`ApiClient` 兜底版本串同步。
- **实测**（Android 5.1.1 / API 22 模拟器 + 本地 HTTPS Mock，正式签名包 240,225 字节，`CN=GYTV Mobile`，versionCode 50 / V1.5.38）：首页继续观看卡片显示「全 3 集 / 全 113 集 / 全 12 集」与「看到第 3 集 · 92% / 看到第 11 集 · 28% / 看到第 4 集 · 55%」，进度条按比例填充；总播放记录 3 列海报墙每张海报右上显示总集数，底部「看到第 N 集 · P%」，360dp 窄屏实测完整无省略号；普通电影/剧集/综艺海报不显示角标与进度条；更新弹窗当前版本 V1.5.38；Release 资产安装后复测通过；logcat 无 FATAL；截图 `/workspace/APK/手机端V1.5.38-总集数角标与观看进度/`（01 首页继续观看-总集数角标与看到集数百分比、02 总播放记录-总集数角标与看到集数百分比、03 Release资产更新弹窗-当前版本V1.5.38）。
- **版本与发布**：`V1.5.38`（`versionCode 50`，tag `V1.5.38`，提交 `f255c20`）已推送 main / tag 并发布 Release（Actions main `51896987858`、tag `51896987853` 均 success；Release 非草稿、非预发布，资产 `gytv-mobile-V1.5.38.apk` 240,219 字节 / SHA256 `6c7283ee5731944e0626104e840e8a664311ec148cda98aa518080bbfe5c6c03`；本地正式签名构建 240,225 字节，仅构建元数据差异）；`apksigner` 校验 `CN=GYTV Mobile`，`aapt` 校验包名 `com.gytv.mobile`、versionCode 50、versionName `V1.5.38`；快照 `/workspace/rollback/V1.5.38-official/`，回滚标签 `rollback-V1.5.37-official`（→ `a5d147b`）已推送。TV 端同步 T2.4.28。

## 版本 V1.5.37（海报卡片统一 1.72:1 比例，整墙等高齐平；已发布 GitHub Release）

- **需求/问题**：用户反馈「为什么有的海报高有的低，修复一下，手机TV端」（附首页截图）——V1.5.36 去掉边框后海报按原图比例自适应高度，线上剧集原图多为 9:16（约 1.78），电影/综艺多为 1.4~1.5，混排导致同一排卡片高矮不一。
- **实现**（仅手机端 GYTV-Mobile，提交 `0f66fb1`，版本 `V1.5.37` / `versionCode 49`；TV 端同步 T2.4.24，服务端 v2.3.8 未动）：
  - `item_poster_a.xml`：`iv_poster` 改为 `layout_height="match_parent"` + `scaleType="centerCrop"`（去掉 `adjustViewBounds`），海报铺满统一比例的卡片；
  - `MainActivity`：卡片比例统一为 1.72:1——`buildGridCard` 把 `poster_box` 高度设为 `posterH`，首页两行横滑与三列海报墙的 `posterH` 均改为 `Math.round(卡片宽 * 1.72f)`；
  - `PosterLoader`：透明占位 `PLACEHOLDER` 固有尺寸同步 1080×1858；
  - 海报仍取豆瓣 `/view/photo/l/` 原图（V1.5.35 的 `uncropPosterUrl`），9:16 海报仅上下各微裁约 1.6%，自带文字完整；
  - 版本 `V1.5.37`（`app/build.gradle` `versionCode 49` / `versionName 'V1.5.37'`；`ApiClient` 兜底版本串同步）。
- **实测**（Android 5.1.1 / API 22 模拟器 + 本地 HTTPS Mock 放置 9:16 / 1.5 / 1.48 / 1.4 / 1.57 真实豆瓣原图，正式签名包 240,040 字节 / SHA256 `a6ce7cccc133dbac4f4bee889cc7d122153769abfb07eb3765f2b090f16e95ae`，固定签名 `CN=GYTV Mobile`，versionCode 49 / V1.5.37）：首页热门电影、热门剧集、三列剧集页同排卡片完全等高齐平、无边框；9:16 剧集海报《紫色大丽花》顶部「优酷出品」、底部「今日开播 优酷 酷喵TV」及出品方小字完整，《云初令》顶部「爱奇艺出品」、底部「爱奇艺 奇异果TV」完整；1.4~1.5 电影/综艺海报左右各裁约 8~11%，画面居中未见关键文字被切；点击卡片进入 DetailActivity 正常；logcat 无 FATAL；Release 资产安装后复测首页/剧集页等高通过；截图 `/workspace/APK/手机端V1.5.37-海报等高统一/`（01~06）。
- **版本与发布**：`V1.5.37`（`versionCode 49`，tag `V1.5.37`，提交 `0f66fb1`）已推送 main / tag 并发布 Release（Actions main `51765503519`、tag `51765503554` 均 success；Release 非草稿、非预发布，资产 `gytv-mobile-V1.5.37.apk` 240,025 字节 / SHA256 `d93a18f45045cad1c50f86f3188c1c928bf2a0683d983d36ee8970f5ad038695`；本地正式签名构建 240,040 字节 / `a6ce7cccc133dbac4f4bee889cc7d122153769abfb07eb3765f2b090f16e95ae`，仅构建元数据差异）；`apksigner` 校验 `CN=GYTV Mobile`，`aapt` 校验包名 `com.gytv.mobile`、versionCode 49、versionName `V1.5.37`；快照 `/workspace/rollback/V1.5.37-official/`，回滚标签 `rollback-V1.5.36-official`（→ `58b7b53`）已推送。TV 端同步 T2.4.24。说明：统一等高后较宽的 3:2 / 4:5 海报左右裁 8%~11%，9:16 海报仅上下微裁约 1.6%。

## 版本 V1.5.36（去掉海报外框与内边距，只保留海报本身；已发布 GitHub Release）

- **需求/问题**：用户反馈「手机端和电视端直接去掉外面的边框，只保留海报。」——V1.5.35 虽已做到海报自带文字完整、无大黑边，但海报外层仍有 `poster_card_bg` 的 1dp 白色描边 + 深色渐变底与 1dp 内边距，用户希望外框彻底去掉。
- **实现**（仅手机端 GYTV-Mobile，提交 `ccfc2eb`，版本 `V1.5.36` / `versionCode 48`；TV 端同步 T2.4.23，服务端 v2.3.8 未动）：
  - `item_poster_a.xml`：`poster_box` 移除 `android:background="@drawable/poster_card_bg"` 与四周 1dp 内边距，宽度铺满列宽；
  - `iv_poster` 保持 `wrap_content` + `adjustViewBounds` + `fitCenter`，高度继续跟随海报原始比例（无裁切、无黑边）；
  - `MainActivity.buildGridCard`：保留 `ThemeManager.clipRounded(posterBox, 8f)` 轻微圆角（仅收四角，8dp，不切文字）；
  - 海报地址沿用 `PosterStore.uncropPosterUrl()` 原图（`/view/photo/l/`）；
  - 版本 `V1.5.36`（`app/build.gradle` `versionCode 48` / `versionName 'V1.5.36'`；`ApiClient` 兜底版本串同步）。
- **实测**（Android 5.1.1 / API 22 模拟器 + 本地 HTTPS Mock，正式签名包 240,042 字节 / SHA256 `e5b58f35461bdef389e2285ba788bfa6193fa77df096201ddc2710d47a7dd2a5`，固定签名 `CN=GYTV Mobile`，versionCode 48 / V1.5.36）：首页热门电影、剧集页、电影页海报四边无描边、无黑边，直接铺满列宽，仅保留 8dp 圆角；局部放大检查边缘无白色细线；《紫色大丽花》顶部「优酷出品」、底部「今日开播 优酷 酷喵TV」等自带文字仍完整；点击卡片进入 DetailActivity 正常；剧集页滚动到底标题在底部导航上方；logcat 无 FATAL；Release 资产安装后复测首页/剧集/电影页均无框铺满通过；截图 `/workspace/APK/手机端V1.5.36-去掉外框只保留海报/`（01~08）。
- **版本与发布**：`V1.5.36`（`versionCode 48`，tag `V1.5.36`，提交 `ccfc2eb`）已推送 main / tag 并发布 Release（Actions main `51758510281`、tag `51758510502` 均 success；Release 非草稿、非预发布，资产 `gytv-mobile-V1.5.36.apk` 240,046 字节 / SHA256 `614171c258dfc443561713fb4aff3c1d0f2f5914d8afab3cf4a39168204020f0`；本地正式签名构建 240,042 字节 / `e5b58f35461bdef389e2285ba788bfa6193fa77df096201ddc2710d47a7dd2a5`，仅构建元数据差异）；`apksigner` 校验 `CN=GYTV Mobile`，`aapt` 校验包名 `com.gytv.mobile`、versionCode 48、versionName `V1.5.36`；快照 `/workspace/rollback/V1.5.36-official/`，回滚标签 `rollback-V1.5.35-official`（→ `e18200b`）已推送。TV 端同步 T2.4.23。注意：卡片高度随海报原始比例自适应（9:16 与 2:3 混排时高矮略有差异），这是完整显示且无边框的结果。

## 版本 V1.5.35（海报自带文字完整显示：豆瓣原图 + 无大黑边、按原比例自适应铺满；已发布 GitHub Release）

- **需求/问题**：用户反馈「为什么你的黑边越来越多啊我说的是海报有字体遮挡，不是单纯的让海报整体缩小，而是让字体可以完全展示出来。且海报与边框不要留那么多黑边。手机和电视」。
- **根因**：服务端下发的海报地址是豆瓣 `s/m/l_ratio_poster`，这是豆瓣的 2:3 裁剪变体；实测同一张《紫色大丽花》海报：`l_ratio_poster` 为 1080x1619，而原图 `/view/photo/l/` 为 1080x1920（9:16），顶部「优酷出品」、底部「今日开播 / 优酷 / 酷喵TV / 出品方」等自带文字在源图中已被裁掉，客户端 `fitCenter`/缩小都无法显示完整；此前为“不裁切”不断加大内边距，反而让黑边越来越多。
- **实现**（仅手机端 GYTV-Mobile，提交 `0631941`，版本 `V1.5.35` / `versionCode 47`；TV 端同步 T2.4.22，服务端 v2.3.8 未动）：
  - `PosterStore.normalizeUrl()` 新增 `uncropPosterUrl()`：将 `s_ratio_poster` / `m_ratio_poster` / `l_ratio_poster` 统一替换为 `l`（`/view/photo/l/...` 原图，保留原始比例）；明文地址与 `image-proxy?url=` 的 `%2F` 编码地址均可命中，无需改动服务端；
  - `item_poster_a.xml`：去掉左右 12dp / 上下 16dp 大留白，改为 1dp 描边留白；`poster_box` 高度 `wrap_content`，`iv_poster` 高度 `wrap_content` + `adjustViewBounds` + `fitCenter`，卡片高度跟随海报原始比例，宽度铺满、无裁切无黑边；
  - `poster_card_bg.xml` 圆角 14dp→8dp；`buildGridCard` 以 `ThemeManager.clipRounded(posterBox, 8f)` 做轻微收边；
  - `PosterLoader`：加载中给透明占位画笔（1080x1700），避免自适应高度先塌成 0 再跳动；
  - 版本 `V1.5.35`（`app/build.gradle` `versionCode 47` / `versionName 'V1.5.35'`；`ApiClient` 兜底版本串同步）。
- **实测**（Android 5.1.1 / API 22 模拟器 + 本地 HTTPS Mock，正式签名包 240,108 字节 / SHA256 `b0572c4f85c3500a14d61945adccce55a44f1b9805eab3c6def22a99b7928dba`，固定签名 `CN=GYTV Mobile`，versionCode 47 / V1.5.35）：Mock 临时替换真实豆瓣原图（紫色大丽花 1080x1920、蒸蒸日上/云初令 9:16、喜人奇妙夜3 1080x1514、现在就出发 1080x2000）；启动更新弹窗显示当前版本 V1.5.35；首页与剧集页海报铺满卡片、仅 1dp 边框、无大黑边，紫色大丽花顶部「优酷出品」/底部「今日开播 优酷 酷喵TV」及出品方小字完整可见，云初令角标与底部文字完整，卡片高度随比例自适应；点击卡片正常进入 DetailActivity；剧集页滚动到底标题在底部导航上方；logcat 无 FATAL；Release 资产安装后复测通过；截图 `/workspace/APK/手机端V1.5.35-海报原图完整显示/`（01 Release资产首页-海报铺满无黑边、02 Release资产剧集页-9比16海报文字完整、03 剧集页底部-紫色大丽花文字完整）。
- **版本与发布**：`V1.5.35`（`versionCode 47`，tag `V1.5.35`，提交 `0631941`）已推送 main / tag 并发布 Release（Actions main `51755185971`、tag `51755185861` 均 success；Release 非草稿、非预发布，资产 `gytv-mobile-V1.5.35.apk` 240,109 字节 / SHA256 `ff441771330df8dae740207a8785cb195102dde69027aaaf42d4e83d4e082c85`；本地正式签名构建 240,108 字节，仅构建元数据差异）；`apksigner` 校验 `CN=GYTV Mobile`，`aapt` 校验包名 `com.gytv.mobile`、versionCode 47、versionName `V1.5.35`；快照 `/workspace/rollback/V1.5.35-official/`，回滚标签 `rollback-V1.5.34-official`（→ `8207281`）已推送。TV 端同步 T2.4.22。注意：卡片高度随海报原始比例自适应（9:16 与 2:3 混排时高矮略有差异），这是完整显示且无黑边的结果。

## 版本 V1.5.34（海报继续缩小：左右 12dp / 上下 16dp 留白 + 框高比例 1.40；已发布 GitHub Release）

- **需求/问题**：用户反馈「继续缩小，依旧有遮挡。手机电视。」——V1.5.33 只做了左右 5dp / 上下 10dp 内边距，海报在卡片里仍偏大、贴边，用户仍觉得被遮挡，要求继续缩小。
- **实现**（仅手机端 GYTV-Mobile，提交 `3631942`，版本 `V1.5.34` / `versionCode 46`；TV 端同步 T2.4.21，服务端 v2.3.8 未动）：
  - `item_poster_a.xml`：`poster_box` 内边距由左右 5dp / 上下 10dp 加大到左右 12dp / 上下 16dp，海报在卡片内明显再缩小一圈、四周留白更宽；
  - `MainActivity`：首页横滑栏目与海报墙卡片框高比例由 `1.45` 调整为 `1.40`，整张卡片更矮一档；仍为 `fitCenter` 完整显示、不做圆角裁剪，海报四角与自带文字不被切；
  - 版本 `V1.5.34`（`app/build.gradle` `versionCode 46` / `versionName 'V1.5.34'`；`ApiClient` 兜底版本串同步）。
- **实测**（Android 5.1.1 / API 22 模拟器 + 本地 HTTPS Mock，正式签名包 239,903 字节 / SHA256 `93a1977a505cb367ae3ef994f185d0034b641bc5b3cac44ef1251d8248b53404`，固定签名 `CN=GYTV Mobile`，versionCode 46 / V1.5.34）：启动更新弹窗显示当前版本 V1.5.34；首页横滑栏目海报较 V1.5.33 明显缩小、框内留白更宽，海报完整无裁切；剧集页 14 项海报缩小留白、完整显示，标题与「★ 8.8 · 2024」正常；logcat 无 FATAL；Release 资产安装后复测通过；截图 `/workspace/APK/手机端V1.5.34-海报继续缩小/`（01 首页横滑海报缩小留白、02 剧集页海报缩小留白、03 Release资产实测-剧集页）。
- **版本与发布**：`V1.5.34`（`versionCode 46`，tag `V1.5.34`，提交 `3631942`）已推送 main / tag 并发布 Release（Actions main `51749425422`、tag `51749425026` 均 success；Release 非草稿、非预发布，资产 `gytv-mobile-V1.5.34.apk` 239,898 字节 / SHA256 `bcf674d92fddac3575d2df03ef0de5fe9336b7bac50a18d8ba6b91d65761479b`；本地正式签名构建 239,903 字节 / `93a1977a…3404`，仅构建元数据差异）；`apksigner` 校验 `CN=GYTV Mobile`，`aapt` 校验包名 `com.gytv.mobile`、versionCode 46、versionName `V1.5.34`；快照 `/workspace/rollback/V1.5.34-official/`，回滚标签 `rollback-V1.5.33-official`（→ `e546e73`）已推送。TV 端同步 T2.4.21。

## 版本 V1.5.33（海报再缩小一圈：四周留白 + 取消圆角裁剪，四角与自带文字不再被切；已发布 GitHub Release）

- **需求/问题**：用户反馈「再小一点还是有点遮挡」（手机端与电视端）。V1.5.32 虽已改 `fitCenter`，但 `buildGridCard` 仍对 `poster_box` 执行 `ThemeManager.clipRounded(posterBox, 13f)`；2:3 海报在 1.45 比例框内几乎贴满（左右仅约 2dp），13dp 圆角直接切入海报四角，把贴角的海报自带片名/台标裁掉；海报上下也贴边，视觉上仍显过大。
- **实现**（仅手机端 GYTV-Mobile，提交 `b112374`，版本 `V1.5.33` / `versionCode 45`；TV 端同步 T2.4.20，服务端 v2.3.8 未动）：
  - `item_poster_a.xml`：`poster_box` 增加内边距（左右 5dp / 上下 10dp），海报在框内再内缩一圈，四周都有留白（2:3 海报在 1.45 框内上下约 10dp、左右约 4~5dp）；
  - `MainActivity.buildGridCard`：移除 `ThemeManager.clipRounded(posterBox, 13f)`，不再对海报容器做圆角裁剪，海报四角完整；卡片圆角背景保留；
  - 版本 `V1.5.33`（`app/build.gradle` `versionCode 45` / `versionName 'V1.5.33'`；`ApiClient` 兜底版本串同步）。
- **实测**（Android 5.1.1 / API 22 模拟器 + 本地 HTTPS Mock，正式签名包 239,912 字节 / SHA256 `1a8cf3212a295fe72d4e6ca880e74be5335bfbe760351460d66fec80f97a6877`，固定签名 `CN=GYTV Mobile`，versionCode 45 / V1.5.33）：首页横滑栏目（热门电影/剧集/综艺）海报四周留白、四角不裁切；剧集页 14 项海报四周均匀留白、完整显示，标题与「★ 8.8 · 2024」正常，滚动到底最后一行标题完整露出在底部导航上方；logcat 无 FATAL；Release 资产安装后复测通过；截图 `/workspace/APK/手机端V1.5.33-海报再缩小/`（01 首页横滑海报四周留白、02 剧集页海报四周留白、03 Release资产实测-剧集页）。
- **版本与发布**：`V1.5.33`（`versionCode 45`，tag `V1.5.33`，提交 `b112374`）已推送 main / tag 并发布 Release（Actions main `51746495917`、tag `51746495958` 均 success；Release 非草稿、非预发布，资产 `gytv-mobile-V1.5.33.apk` 239,916 字节 / SHA256 `07d21a73703b0b9ec673d4c7cd4e995a262b3c1343d42edcad6da48f33148e5c`；本地正式签名构建 239,912 字节 / `1a8cf321…a6877`，仅构建元数据差异）；`apksigner` 校验 `CN=GYTV Mobile`，`aapt` 校验包名 `com.gytv.mobile`、versionCode 45、versionName `V1.5.33`；快照 `/workspace/rollback/V1.5.33-official/`，回滚标签 `rollback-V1.5.32-official`（→ `8e320d4`）已推送。TV 端同步 T2.4.20。

## 版本 V1.5.32（海报缩小完整显示：不裁切海报自带文字，移除左上评分胶囊；已发布 GitHub Release）

- **需求/问题（截图）**：手机端和电视端海报太大且被裁切/遮挡，海报自带的部分文字看不到（截图示例：「嫁金钗」顶部金色书法片名被左上 ★6.7 评分胶囊盖住；「伟大的长征」顶部 CMG 台标行与底部小字被裁/被 ★8.8 遮挡）。
  根因：`item_poster_a.xml` 的 `iv_poster` 使用 `centerCrop`（2:3 海报在 1.45 框内被放大裁掉上下约 3%），且 `tv_poster_rate` 评分胶囊浮在海报左上角（`top|left`），直接盖住海报自带文字。
- **实现**（仅手机端 GYTV-Mobile，提交 `c1d32ce`，版本 `V1.5.32` / `versionCode 44`；TV 端同步 T2.4.19，服务端 v2.3.8 未动）：
  - `item_poster_a.xml`：`iv_poster` 由 `centerCrop` 改为 `fitCenter`，海报按原比例缩小完整显示在卡片框内，上下/左右不再裁切（2:3 海报在 1.45 框内宽度约 96.7%，两侧仅极窄暗边）；`background` 改透明露出卡片深色底；
  - 删除海报左上角 `tv_poster_rate` 浮层胶囊与 `MainActivity.buildGridCard` 中对应代码；评分仍显示在标题下方元信息行（如「★ 8.8 · 2024」），记录页显示集数/进度；
  - 版本 `V1.5.32`（`app/build.gradle` `versionCode 44` / `versionName 'V1.5.32'`；`ApiClient` 兜底版本串同步）。
- **实测**（Android 5.1.1 / API 22 模拟器 + 本地 HTTPS Mock，正式签名包 239,829 字节 / SHA256 `0720673f8c4ec2477fe78f84e0d235a6c29c3a9276ff09a5a6f0dd7771ae67db`，固定签名 `CN=GYTV Mobile`，versionCode 44 / V1.5.32）：首页 3 个横滑栏目（电影15/剧集14/综艺14）海报完整显示、无角标遮挡；剧集页 14 项海报按原比例完整显示，标题下方「★ 8.8 · 2024」正常；logcat 无 FATAL；Release 资产安装后复测通过；截图 `/workspace/APK/手机端V1.5.32-海报完整显示/`（01 剧集页海报完整无遮挡、02 首页横滑海报完整显示、03 Release资产实测-剧集页）。
- **版本与发布**：`V1.5.32`（`versionCode 44`，tag `V1.5.32`，提交 `c1d32ce`）已推送 main / tag 并发布 Release（Actions main `51732378221`、tag `51732378274` 均 success；Release 非草稿、非预发布，资产 `gytv-mobile-V1.5.32.apk` 239,815 字节 / SHA256 `7485fb64a5fe6d9cf56751c43d81c16f9e52093ee5c6bc87b402a9c329ef5e92`；本地正式签名构建 239,829 字节 / `0720673f…67db`，仅构建元数据差异）；`apksigner` 校验 `CN=GYTV Mobile`，`aapt` 校验包名 `com.gytv.mobile`、versionCode 44、versionName `V1.5.32`；快照 `/workspace/rollback/V1.5.32-official/`，回滚标签 `rollback-V1.5.31-official`（→ `2ca780a`）已推送。TV 端同步 T2.4.19。

## 版本 V1.5.31（按录屏重做 Hero 滑动：仅海报+文案跟手、顶栏固定、邻页预览无缝衔接、平滑翻页/回弹；已发布 GitHub Release）

- **需求/问题（录屏）**：手机端首页最上方 Hero 左右滑动时，整块 Hero（连同顶部品牌/搜索/设置等图标、文案按钮）被横向拖出屏幕，另一侧露出大片黑底与空白；松手后瞬间跳成下一张，没有相邻海报过渡，观感像“整块被拖走+闪跳”。
  根因：V1.5.30 的 `HeroSwipeLayout` 对 Hero 容器内全部子视图设置 `translationX`（包含顶栏），且只有当前页、没有相邻页预览，松手后直接 `showHero` 淡入淡出切换。
- **实现**（仅手机端 GYTV-Mobile，提交 `c68f32f`，版本 `V1.5.31` / `versionCode 43`；TV 端与服务端未动）：
  - `activity_main.xml`：`hero_box` 内新增两个相邻海报预览层 `iv_hero_peek_prev` / `iv_hero_peek_next`（位于最底层，被固定 scrim 压暗，与当前页观感一致）；顶部栏移到 `hero_box` 最上层，不再参与平移。层次（底→顶）：相邻预览层 → 当前海报 `iv_hero` → `hero_scrim_top/bottom`（固定）→ `hero_info` → 顶栏（固定）。
  - `HeroSwipeLayout`：
    - `setDragViews(ivHero, heroInfo)`：只平移当前海报与文案按钮，顶栏/压暗保持原位；
    - `setPeekViews(prev, next)`：prev 初始 -W、next 初始 +W，随当前 offset 联动（next = W+offset、prev = -W+offset），拖动时左右两侧无缝露出相邻海报；
    - 拖动 1:1 跟手（上限整屏宽）、`fadeView`（文案）alpha 随位移淡出；超过 touchSlop 判定与禁止外层 ScrollView 拦截沿用 V1.5.30；
    - 松手：位移 ≥ max(2×touchSlop, 屏宽 14%) 或水平速度 ≥ max(minFling, 600) 判定翻页（左滑下一张、右滑上一张，循环），`ValueAnimator` 平滑滑到 ±W（110~240ms，Decelerate 插值）；未达阈值平滑回弹到 0；翻页动画结束后先回调 Activity 同帧切换数据再复位位移，避免闪回旧画面；
    - 新增 `onDragStart` / `onDragEnd`：按下暂停自动轮播并对齐当前帧数据（避免自动轮播淡入淡出中途拖动错位），手势结束恢复 5 秒轮播；`setPagingEnabled(false)` 在仅 1 张时关闭翻页；
  - `MainActivity`：新增 `ivHeroPeekPrev` / `ivHeroPeekNext` 与 `bindHeroPeek()`（用 `PosterLoader` 按与当前海报相同尺寸/地址加载上一张、下一张，切页时内存缓存同步命中不闪黑）；`swipeHero` 改为 `showHero(index, false)` + 新文案 180ms 淡入；`showHero` 内同步 `setPagingEnabled` 与 `bindHeroPeek()`。
  - 版本 `V1.5.31`（`app/build.gradle` `versionCode 43` / `versionName 'V1.5.31'`；`ApiClient` 兜底版本串同步）。
- **实测**（Android 5.1.1 / API 22 模拟器 + 本地 HTTPS Mock，正式签名包 239,952 字节 / SHA256 `c3de195cc90476402839349b1d4d764b0c4345a7549a931481825e145b3e380d`，固定签名 `CN=GYTV Mobile`，versionCode 43 / V1.5.31）：
  - 左滑拖动中间态截屏：当前页左移、右侧相邻海报同屏无缝衔接、顶栏完全固定、无黑底；松手 `dx=-315, vx=-165` → 第 5/5 部「云上」（阈值 76px）；
  - 右滑 `dx=379, vx=633` → 第 4/5 部「三体 第3部」；短距离拖动 45px（< 76px）松手不翻页、平滑回弹；
  - 从 Hero 区向上滑正常滚动页面（`hero_box` 上移至 y=25..110），不误翻页；
  - 在「立即播放」按钮上横向拖动：翻页成功且不误触进入详情（焦点仍 `MainActivity`）；点击「立即播放」进入 `DetailActivity`（云上）；顶栏搜索图标点击进入 `SearchActivity`；
  - 手动翻页后 5 秒自动轮播恢复（无人区 → 5.5 秒后 一镜到底）；logcat 无 FATAL；
  - Release 资产安装后复测：启动 V1.5.31、左滑 `dx=-303` → 第 1/5 部「云上」，界面正常、无崩溃；截图 `/workspace/APK/手机端V1.5.31-滑动重做/`（01 首页总览、02 左滑拖动中-邻页无缝衔接顶栏固定、03 左滑松手翻页完成、04 回弹后正常显示、05 纵向滑动页面正常滚动、06 Release资产实测-翻页后）。
- **版本与发布**：`V1.5.31`（`versionCode 43`，tag `V1.5.31`，提交 `c68f32f`）已推送 main / tag 并发布 Release（Actions main `51726401092`、tag `51726400685` 均 success；Release 非草稿、非预发布，资产 `gytv-mobile-V1.5.31.apk` 239,942 字节 / SHA256 `027316be71f9d7a8c3b9a520bdec84a1d441bad9fb0f94d537934e939304ccde`；本地正式签名构建 239,952 字节 / SHA256 `c3de195cc90476402839349b1d4d764b0c4345a7549a931481825e145b3e380d`，仅构建元数据差异）；`apksigner` 校验 `CN=GYTV Mobile`，`aapt` 校验包名 `com.gytv.mobile`、versionCode 43、versionName `V1.5.31`；快照 `/workspace/rollback/V1.5.31-official/`，回滚标签 `rollback-V1.5.30-official`（→ `2701530`）已推送。

## 版本 V1.5.30（修复首页 Hero 海报左右滑动迟钝/滑不动；已发布 GitHub Release）

- **需求**：手机端最上方的海报左右滚动滑动特别迟钝，滑动不了。
- **原因**：Hero 位于首页纵向 `ScrollView` 内，V1.5.29 的 `HeroSwipeLayout` 未在识别到水平手势后禁止父容器拦截，手指横向滑动时的轻微上下抖动会被 `ScrollView` 抢走手势；同时拦截条件要求水平位移超过 `1.2×` 垂直位移、只在抬手时按 2×touchSlop 判定且拖动过程无任何跟随反馈，导致手感迟钝、经常滑不动。
- **实现**（仅手机端 GYTV-Mobile，提交 `ff2ab22`，版本 `V1.5.30` / `versionCode 42`；TV 端与服务端未动）：
  - 重写 `HeroSwipeLayout.dispatchTouchEvent`：`ACTION_DOWN` 始终返回 `true`（即使子视图不消费也能持续收到 MOVE/UP，这是 V1.5.29 之后排查到的关键点）；`ACTION_MOVE` 在水平位移超过 `0.5×touchSlop` 且水平 ≥ 垂直时立即 `getParent().requestDisallowInterceptTouchEvent(true)`，将手势从外层 `ScrollView` 抢过来；若后续转为明显纵向（垂直 > touchSlop 且 > 水平）则释放拦截，交还页面滚动；
  - 水平拖动：超过 `touchSlop` 后进入拖动状态，取消子视图按压状态（防误触按钮）；内容随手指位移（限位 32% 屏宽、0.85 阻尼）；抬手按「位移 ≥ max(2×touchSlop, 屏宽 6%)」或「水平速度 > max(minFling, 4×touchSlop/秒)」触发翻页，左滑下一张、右滑上一张，翻页后仍由 `swipeHero` 重置 5 秒自动轮播；
  - 轻触（未超过 touchSlop）继续交给「立即播放 / 详情 / 顶栏图标」；日志「Hero 手势翻页 dx=… vx=… 距离阈值=…」+「Hero 手动翻页 -> 第 N/5 部 片名」；
  - 版本 `V1.5.30`（`app/build.gradle` `versionCode 42` / `versionName 'V1.5.30'`；`ApiClient` 兜底版本串同步）。
- **实测**：Android 5.1.1（API 22）模拟器 + 本地 HTTPS Mock，正式签名包 238,358 字节 / SHA256 `5de67b60e28a620eee17e94d7786033de0e23ba82ed994e62d08685da539d4d1`（固定签名 `CN=GYTV Mobile`，versionCode 42 / V1.5.30）；左滑 `dx=-320, vx=-914` →「第 3/5 部 霓虹之下」，右滑 `dx=326, vx=914` →「第 2/5 部 三体 第5部」；短距离快速甩动（78px / 100ms）触发翻页成功；从 Hero 区域向上滑仍正常滚动页面（`hero_box` 上移至 y=25..137，不触发翻页）；点「立即播放」仍进入 `DetailActivity`；Release 资产安装后同样实测通过，无崩溃；截图 `/workspace/APK/手机端V1.5.30-滑动修复/`。
- **版本与发布**：`V1.5.30`（`versionCode 42`，tag `V1.5.30`，提交 `ff2ab22`）已推送 main / tag 并发布 Release（Actions main `51713834369`、tag `51713834674` 均 success；Release 非草稿、非预发布，资产 `gytv-mobile-V1.5.30.apk` 238,347 字节 / SHA256 `7f837d8b08b70fcc9952c9db8be4ece6254acbe62a589045a64b9903d7fd7930`；本地正式签名构建 238,358 字节 / SHA256 `5de67b60e28a620eee17e94d7786033de0e23ba82ed994e62d08685da539d4d1`，仅构建元数据差异）；`apksigner` 校验 `CN=GYTV Mobile`，`aapt` 校验包名 `com.gytv.mobile`、versionCode 42、versionName `V1.5.30`；快照 `/workspace/rollback/V1.5.30-official/`，回滚标签 `rollback-V1.5.29-official`（→ `3ee0f01`）已推送。

## 版本 V1.5.29（首页改版：Hero 可手动翻页 + 热门电影/剧集/综艺各两行横滑 + 移除动漫；已发布 GitHub Release）

- **需求**：手机端最上面的滚动海报可以手动翻页；热门电影占两横列，然后热门剧集占两横列，然后热门综艺两列；不需要动漫。
- **实现**（仅手机端 GYTV-Mobile，提交 `10c121a`，版本 `V1.5.29` / `versionCode 41`；TV 端与服务端未动）：
  - Hero 手动翻页：新增 `HeroSwipeLayout`（`hero_box` 由 FrameLayout 改为该自定义容器），`onInterceptTouchEvent` 仅在水平位移超过系统 touchSlop 且明显大于垂直位移（1.2 倍）时拦截，普通点击仍交给「立即播放 / 详情 / 顶栏图标」；`onTouchEvent` 抬手左滑回调下一张、右滑回调上一张（循环），`swipeHero(±1)` 调用 `showHero(heroIndex ± 1, true)` 并 `startHeroAuto()` 重置 5 秒计时，日志「Hero 手动翻页 -> 第 N/5 部 片名」；
  - 首页栏目重构：新增 `ll_home_sections` 容器与 `item_home_section.xml` 模板；`renderActiveTab()` 首页分支改为隐藏原 `list_section` 3 列海报墙，依次渲染 **热门电影 → 热门剧集 → 热门综艺** 三个栏目；每栏为 标题 + 共 N 部 + 「查看全部 ›」（切到对应 Tab） + 两行 `HorizontalScrollView`（每行独立横向滑动，条目按顺序前半置第一行、后半置第二行，单条时隐藏第二行）；卡片复用 `item_poster_a` / `buildGridCard`（宽 = 栏目宽度约 30%，2:3 圆角海报 + 评分胶囊 + 片名 + 评分/年份），行内可视约 3.3 张；
  - 移除动漫：删除 `TAB_BANGUMI` 常量、tabName / 渲染分支 / 栏目标题分支（`TAB_RECORDS` 编号 5→4）；底部 `dockItems/dockIcons/dockLabels/dockInds` 改为 4 项（首页/电影/剧集/综艺），删除 `activity_main.xml` 的 `dock_bangumi` 布局块，图标数组移除 `ICON_SPARK`；首页不再展示「今日新番」，`prefetchHomePosters` / `pageSummary` 不再包含 `bangumiToday`；电影/剧集/综艺 Tab 与右上角时钟最近播放保持原 3 列海报墙；
  - 布局适配：新增 `onConfigurationChanged` 在旋转/分屏等尺寸变化时重排首页；`llHomeSections` 添加 `OnLayoutChangeListener`（宽度变化时按真实宽度重建横滑栏目），`renderHomeSections` 在未布局完成时 `post` 重试，确保旋转后卡片宽度正确；
  - 版本 `V1.5.29`（`app/build.gradle` `versionCode 41` / `versionName 'V1.5.29'`；`ApiClient` 兜底版本串同步）。
- **实测**：Android 5.1.1（API 22）模拟器 + 本地 HTTPS Mock，正式签名包 237,459 字节 / SHA256 `ea1394b45cec35a0ea72fd0597eeb0548f35fabfe3045c83d9387aa58016761b`（固定签名 `CN=GYTV Mobile`，versionCode 41 / V1.5.29）；日志确认 `GET /api/home?limit=20&region=cn -> 200`、`Hero 随机轮播 5 部`、`首页横滑栏目宽度=540 屏幕宽=540`、`渲染栏目 首页 横滑区 3 个 电影15/剧集14/综艺14`；底部导航 4 项（首页/电影/剧集/综艺，无动漫）；Hero 左滑「山鸣」→「三体 第2部」、右滑回「山鸣」（日志 `Hero 手动翻页 -> 第 2/5 部 三体 第2部` / `第 1/5 部 山鸣`），停止操作 6 秒后自动轮播继续切换至「三体 第5部」；热门电影 15 部呈 2 行横滑（8+7，卡片宽 150px / 高 218px），第一行左滑后滚动露出 `测试电影3/4/5` 且第二行保持不动；向下滚动依次为热门剧集 14 部、热门综艺 14 部（均为 2 行横滑），无动漫区块；点击海报正常进入 `DetailActivity`，返回首页正常；底部电影/剧集/综艺/首页切换日志依次 `渲染栏目 热门电影 15 项`、`热门剧集 14 项`、`热门综艺 14 项`、`首页 横滑区 3 个`，均无崩溃；截图 `/workspace/APK/手机端V1.5.29-首页改版/`（`01-首页与四项导航.png`、`02-Hero手动左滑翻页.png`、`03-热门电影与热门剧集两行横滑.png`、`04-热门综艺两行横滑.png`、`05-热门电影行内横滑.png`、`06-返回首页.png`、`07-电影Tab.png`）。
- **版本与发布**：`V1.5.29`（`versionCode 41`，tag `V1.5.29`，提交 `10c121a`）已推送 main / tag 并发布 Release（Actions main `51697818900`、tag `51697818828` 均 success；Release 非草稿、非预发布，资产 `gytv-mobile-V1.5.29.apk` 237,455 字节 / SHA256 `387937e4a45e58569302464035794bcb702d8ec3e6295a726acb9de87d251e67`；本地正式签名构建 237,459 字节 / SHA256 `ea1394b45cec35a0ea72fd0597eeb0548f35fabfe3045c83d9387aa58016761b`，仅构建元数据差异）；`apksigner` 校验 `CN=GYTV Mobile`，`aapt` 校验包名 `com.gytv.mobile`、versionCode 41、versionName `V1.5.29`；快照 `/workspace/rollback/V1.5.29-official/`，回滚标签 `rollback-V1.5.28-official`（→ `4decafe`）已推送。

## 版本 V1.5.28（热门电影/热门剧集仅取豆瓣中国大陆 + 首页 Hero 随机轮播；已发布 GitHub Release）

- **需求**：手机端热门剧集和热门电影从豆瓣挑选时只拉取中国大陆，不要美剧、韩剧；仅手机端，TV 端不动。
- **实现**：
  - **服务端**（仓库 GYTV，本地提交 `8c7b685`，版本暂仍 v2.3.7，待发布为 v2.3.8）：豆瓣 `recent_hot` 接口本身不支持地区参数，改为在 `/api/home` 新增可选 `region=cn`：按条目 `card_subtitle` 地区字段（如 `2026 / 中国大陆 / 剧情`）只保留含「中国大陆」的电影/剧集；因大陆电影在豆瓣热门榜占比低（前 50 仅 8 部），按豆瓣热度顺序以每页 50 条、每批 3 页并发翻页补齐 `limit`（最多扫描 400 条）；热门综艺、新番不参与过滤；不传 `region` 或其它值行为完全不变（TV 端/旧客户端不受影响）；缓存键升级为 `home:v2:{region}:{limit}:{weekday}`，磁盘快照 `home-v2-{region}-{limit}.json`；
  - **手机端**：`HomeRepository.fetch()` 请求 `/api/home?limit=20&region=cn`；本地快照文件改名 `home_snapshot_v2.json`（丢弃旧版含美剧/韩剧的 v1 快照）；版本 `V1.5.28`（`versionCode 40`，`app/build.gradle`、`ApiClient` 兜底版本串）；其余 UI/播放链路不变。
  - **兼容**：手机端 V1.5.28 在尚未升级的服务端（v2.3.7）上会忽略 `region=cn`，仍显示完整榜单，不会报错；服务端更新后自动生效。
- **实测**：
  - 服务端：`pnpm jest __tests__/home-data-snapshot.test.js` 3/3 通过（新增 `region=cn` 只保留中国大陆、翻页补齐、不传 region 仍为完整榜单断言），`pnpm typecheck` 通过；
  - 真实豆瓣接口（`limit=24&region=cn`，耗时约 1.76s）：`hotMovies` 24 部全部中国大陆（去你的岛、想你了、心迷宫之三重罪、欢迎来龙餐馆、八仙！、金哲、空枪、杯雪·一战成名…），`hotTvShows` 24 部全部中国大陆（云初令、此刻的生活、心诉、两京十五日、新聊斋、疾风劲草…），`hotVarietyShows` 仍 24 部不过滤；
  - 手机端：Android 5.1.1（API 22）模拟器 + 本地 HTTPS Mock，正式签名包 234,343 字节 / SHA256 `754bed285fd0408d2dd9e7d00af9a95b86e19d7da884ae1eed32f77731284063`（`apksigner` `CN=GYTV Mobile`，`aapt` `com.gytv.mobile` / versionCode 40 / V1.5.28）；Mock 日志确认请求 `GET /api/home?limit=20&region=cn`，首页 Hero 轮播 + 继续观看 + 海报墙正常渲染（日志「渲染栏目 首页 15 项」），无崩溃；截图 `/workspace/APK/手机端V1.5.28-中国大陆筛选/`；
  - 回滚快照 `/workspace/rollback/V1.5.28-official/`（APK + 源码 tar.gz + ROLLBACK.txt）。
- **发布状态**：已发布（2026-12-23 17:05）。手机端本地提交 `114c8c8`（功能）+ `4decafe`（文档）；main、tag `V1.5.28`、回滚标签 `rollback-V1.5.26-official`（→ `35a3545`）已推送 GitHub，Actions main `51292988887` / tag `51292988374` 均 success，Release 非草稿、非预发布，资产 `gytv-mobile-V1.5.28.apk` 234,336 字节 / SHA256 `e116168173e6381c3aafee6b4d2d16e158c5ee0dae08d9347f36a98fae8e05e2`（本地构建 234,343 字节 / SHA256 `754bed285fd0408d2dd9e7d00af9a95b86e19d7da884ae1eed32f77731284063`，仅构建元数据差异），`apksigner` 校验 `CN=GYTV Mobile`、`aapt` 校验 `com.gytv.mobile` / versionCode 40 / V1.5.28；`/workspace/APK/gytv-mobile-V1.5.28.apk` 与回滚快照 `/workspace/rollback/V1.5.28-official/` 已替换为 Release 资产副本。**服务端 v2.3.8 已同步发布**：main / tag `v2.3.8` 已推送 GitHub（提交 `b29d386`），Actions 镜像 `51292939803` success，GHCR `ghcr.io/1240882294/gytv:v2.3.8` 与 `latest` 为同一多架构清单（linux/amd64 + linux/arm64，digest `sha256:26d0d591f7b24e17524aba52aa131bd8bfb207629afa75642b8af95d6ae50be2`）。线上最新：手机端 V1.5.28、服务端 v2.3.8、TV 端 T2.4.17。回滚到 V1.5.26 用 tag `V1.5.26`。

## 版本 V1.5.27（首页 Hero 改为热播剧集随机轮播；本地，已并入 V1.5.28）

- **需求**：将手机端最上面的「本周热播 · 热播剧集」改为轮播，从热播剧集里自动获取、随机获取；仅手机端，TV 端不动。
- **实现**（`MainActivity.java`、`activity_main.xml`；业务逻辑、接口、播放链路不变）：
  - **随机取材**：`renderHero()` 从 `homePage.hotTvShows` 随机洗牌后取前 5 部（不足 5 部取全部，热播剧集为空回退热门电影首位来源）；每次冷启动 / 首页数据变化（成员签名 `heroSourceSignature` 变化）重新洗牌随机；同一批数据刷新（从详情/设置返回、onResume 刷新）保持当前顺序与轮播进度，仅刷新条目引用；
  - **自动轮播**：`HERO_AUTO_INTERVAL_MS = 5000`，`heroAutoTask` 每 5 秒 `showHero(heroIndex + 1, true)`；切换时背景海报与文案（`hero_info`）先 140ms 淡出、绑定新片后淡入（280ms / 260ms）；切到其它栏目（`renderActiveTab` 非首页）、`onPause`、切后台时 `stopHeroAuto()`，返回首页 / `onResume` 恢复（`startHeroAuto()`），登录页显示时停止；
  - **指示点**：`activity_main.xml` 眉题行新增 `ll_hero_dots`，`updateHeroDots()` 动态生成 5 个小圆点（当前项白色 6dp 放大，其余半透明 5dp；仅 1 部时隐藏）；
  - **点击行为**：`openHero()` 改用 `currentHeroItem`，`立即播放`/`详情` 打开当前轮播显示的影片（未就绪时回退原首位逻辑）；
  - 版本 `V1.5.27`（`versionCode 39`，`app/build.gradle`、`ApiClient` 兜底版本串）。
- **实测**（Android 5.1.1 / API 22 模拟器 + 本地 HTTPS Mock，正式签名包 234,313 字节 / SHA256 `c56f189cdb2e7c8f2710df53a736158ace2dd3f1d8e84b6ab05d8deb4ee033bc`）：
  - 应用日志：`Hero 随机轮播 5 部：三体、三体 第8部、霓虹之下、三体 第4部、三体 第7部`；
  - 间隔 6 秒连续截图：Hero 依次显示「三体 第7部」→「三体」→「霓虹之下」，指示点同步移动到第 5 / 第 1 / 第 3 个圆点，海报与文案正常淡入淡出；
  - 点击「详情」打开当前轮播影片（三体）详情页，返回首页后顺序与进度保持（日志无重新洗牌）；切到电影栏目 11 秒再切回首页，Hero 仍为离开时的「霓虹之下」并按原进度继续；无崩溃；
  - `apksigner` 校验 `CN=GYTV Mobile`；`aapt` 校验 `com.gytv.mobile` / versionCode 39 / versionName `V1.5.27`；
  - 截图 `/workspace/APK/手机端V1.5.27-英雄轮播/`（总览 + 三张轮播画面）；安装包 `/workspace/APK/gytv-mobile-V1.5.27.apk`；回滚快照 `/workspace/rollback/V1.5.27-official/`。
- **发布状态**：未单独发布，功能已并入 V1.5.28（已随 V1.5.28 发布）；本地提交 `caa195b`（功能）+ 文档提交保留在历史中。TV 端无改动（仍为 T2.4.17）。

## 版本 V1.5.26（方案 A「深空极简」完整重做手机端 UI，移除其余两套主题；已发布 GitHub Release）

- **需求**：手机端按照 A 方案「深空极简」做完整的 UI 处理，移除另两套 UI（暖金杂志 / 流光玻璃）；仅手机端，TV 端不动。
- **实现**（仅手机端 `GYTV-Mobile`；业务逻辑、接口、播放链路不变）：
  - **唯一主题**：`ThemeManager` 重写为深空极简单主题（近纯黑 `#05070B` 底 + 极轻青绿/深蓝光晕 + 白胶囊 + 青绿 `#3FE0A0` 点缀 + 细描边深色卡片）；删除 `theme_bg_b.xml`、主题持久化/切换逻辑，首页/详情/搜索/设置不再检测主题重建；设置页「主题皮肤」三按钮与说明整块移除；
  - **主界面竖屏重做**（`activity_main.xml` 重写 + 新增 `item_poster_a.xml`、`item_continue.xml`、`hero_scrim_top/bottom.xml`、`dock_bg.xml`）：沉浸 Hero（海报 + 眉题「本周热播 · 热播剧集/热门电影」+ 大标题 + ★评分·年份 + 白色胶囊「立即播放」/ 描边「详情」）→「继续观看」16:9 横滑卡（集数角标 + 青绿进度条 + 看到 mm:ss）→ 栏目标题（栏目名 + 共 N 部 + 查看全部 ›）+ 3 列 2:3 海报墙（圆角海报 + 左上金色评分胶囊 + 进度条）→ 底部悬浮胶囊导航（首页/电影/剧集/综艺/动漫，5 项，选中白色高亮 + 顶部青绿短线，GlyphView 新增 HOME/FILM/TV/MIC/SPARK/CLOCK 图标）；最近播放通过「继续观看 · 最近播放 ›」与顶栏时钟进入（栏目内保留长按删除、进度条），旧顶栏搜索胶囊改为顶栏圆形图标（时钟/搜索/账号/设置）；
  - **详情页重做**（`activity_detail.xml` 重写）：沉浸头图（清晰海报 + 上下渐变遮罩 + 返回圆钮）+ 绿色眉题（年份/类型/时长）+ 大标题 + 金色评分 + 简介折叠（3 行/展开全文）→ 白色胶囊「继续播放 / 从第 1 集择优播放」+ 从头播放 + 收藏 + 上次看到 → 选集（5 列、分段折叠、选中白底反色）→ 精彩短评（半透明圆角引用卡）→ 演职员横滑；移除原小海报卡与模糊背景；
  - **其余页面与弹窗**：搜索页顶栏改为「返回 + 搜索」、输入框与按钮统一白胶囊/深底描边；设置页卡片/功能行/返回按钮深空极简；弹窗面板、主/次按钮、账号行（当前账号青绿描边高亮）、头像、当前徽标、输入框、更新/退出确认 AlertDialog 全部改为深空极简配色（白色主按钮 + 深色细描边卡片 + 青绿强调）；
  - 版本 `V1.5.26`（`versionCode 38`，`app/build.gradle`、`ApiClient` 兜底版本串）。
- **实测**（Android 5.1.1 / API 22 模拟器 + 本地 HTTPS Mock，正式签名包 232,054 字节 / SHA256 `1d31fec2c90d11b159629d232f2e34bf9533b63c0d0a757f3b251db57749ae3b`）：
  - 首页 Hero（三体 + 立即播放/详情）、继续观看 7 条横滑卡、热门电影 3 列海报墙、底部胶囊 5 项导航与选中态正常；切换电影/剧集/综艺/动漫栏目、顶栏时钟进入最近播放、查看全部跳转均正常；
  - 详情页（三体）：沉浸头图/眉题/标题/评分/简介/白色播放按钮/从头播放/收藏/上次看到/选集 3 格/短评 2 条/演职员 2 人逐项正常，无重叠裁切；
  - 搜索页、设置页（无主题区块）、登录页（清数据后重新登录 tester 成功）、账号管理弹窗、退出登录确认弹窗均正常，无崩溃；
  - `apksigner` 校验 `CN=GYTV Mobile`；`aapt2` 校验 `com.gytv.mobile` / versionCode 38 / versionName `V1.5.26`；
  - 截图 `/workspace/APK/手机端V1.5.26-深空极简/`（总览 + 首页/电影/最近播放/详情/搜索/设置/登录 7 张）；安装包 `/workspace/APK/gytv-mobile-V1.5.26.apk`；回滚快照 `/workspace/rollback/V1.5.26-official/`。
- **发布状态**：已发布。本地提交 `b9db37b`（功能）+ `35a3545`（文档）；main、tag `V1.5.26`、回滚标签 `rollback-V1.5.24-official`（→ `76fc34c`）已推送 GitHub；GitHub Actions main `51283106701` / tag `51283107841` 均 success；Release 非草稿、非预发布，资产 `gytv-mobile-V1.5.26.apk` 232,056 字节 / SHA256 `5aef6dd940d2717a409ef7cbb6563b60fd7f433f900ec2b56cf07561b72d6b26`（本地构建 232,054 字节 / SHA256 `1d31fec2c90d11b159629d232f2e34bf9533b63c0d0a757f3b251db57749ae3b`，仅构建元数据差异）；`apksigner` 校验 Release 资产 `CN=GYTV Mobile`，`aapt2` 校验 `com.gytv.mobile` / versionCode 38 / versionName `V1.5.26`；`/workspace/APK/gytv-mobile-V1.5.26.apk` 与回滚快照 `/workspace/rollback/V1.5.26-official/` 已替换为 Release 资产副本。TV 端无改动（仍为 T2.4.17）。

## 版本 V1.5.25（三套主题皮肤 + 设置页主题切换；已被 V1.5.26 取代，未发布）

- **需求**：把已出的三套手机端 UI 主题（深空极简 / 暖金杂志 / 流光玻璃 2.0）同时做进手机端 APP，在设置页提供主题切换按钮，可随时切换三种界面；仅限手机端，TV 端不动。
- **实现**（仅手机端 `GYTV-Mobile`，TV 端零改动；业务逻辑/播放链路/接口不变）：
  - 新增 `ThemeManager`：`ui_theme` 偏好（`a`/`b`/`c`，默认 `c` 流光玻璃延续原界面）；统一提供调色板（强调色/文字/评分/圆角/字体）、背景（A `theme_bg_a` 近纯黑+淡青绿/深蓝光晕；B `theme_bg_b` 暖黑+琥珀金光晕；C 沿用 `LiquidBackdropDrawable` 动态极光）、形状与组件样式（品牌标/搜索胶囊/圆形图标按钮/卡片/功能行/主次按钮/Tab/选集格/收藏/海报卡/主题选择按钮）；
  - 主界面 `MainActivity`：按主题套用品牌标、搜索框、设置/用户按钮、5 个分区 Tab（A 白胶囊、B 金块、C 青绿→天蓝渐变）、栏目标题（B 衬线）、数量徽标、海报卡片（A 深色细描边、B 暖黑金边+米白相框+金色评分、C 原玻璃卡）、登录面板与主按钮；
  - 详情页 `DetailActivity`：返回按钮、海报框（B 米白相框）、播放主按钮（A 白胶囊 / B 金块 / C 渐变）、从头播放/收藏、选集分页 Tab 与 5 列选集格（选中态随主题）、短评卡片、演职员文字随主题；
  - 搜索页 `SearchActivity`：搜索框、搜索/聚合按钮、历史/联想/结果列表文字配色；设置页 `SettingsActivity`：新增「主题皮肤」三按钮（深空极简 / 暖金杂志 / 流光玻璃）+ 当前主题说明，点击即写入偏好并重建页面；
  - 首页/详情/搜索/设置 `onResume` 检测主题变化自动 `recreate()`；`UiInsets` 系统导航栏底色跟随主题（A `#05070B` / B `#0E0C0A` / C `#060B16`）；播放页保持中性深色；
  - 版本 `V1.5.25`（`versionCode 37`，`app/build.gradle`、`ApiClient` 兜底版本串）。
- **实测**（Android 5.1.1 / API 22 模拟器 + 本地 HTTPS Mock，正式签名包 231,136 字节 / SHA256 `f4dc28a6107afc1e99d6bba60c2817453aeb5e87e3b351abb463b633bf8d5eee`）：
  - 设置页主题三按钮切换 A/B/C 均即时重建，选中态与说明同步；
  - 三套主题首页、设置页、详情页（长剧测试：头图/简介/演职员/继续播放/收藏/选集/分页）逐页截图验证配色、字体、卡片边框、按钮与选中态正常，无崩溃、无重叠；
  - 搜索页、热门电影网格（评分徽章）、最近播放详情跳播放页正常；`apksigner` 校验 `CN=GYTV Mobile`，`aapt2` 校验 `com.gytv.mobile` / versionCode 37 / versionName `V1.5.25`；
  - 截图 `/workspace/APK/手机端V1.5.25-三主题/`（三主题首页/设置/详情 9 张 + `00-三主题切换总览.png`）；安装包 `/workspace/APK/gytv-mobile-V1.5.25.apk`；回滚快照 `/workspace/rollback/V1.5.25-official/`。
- **发布状态**：未单独发布——已被 V1.5.26 取代（V1.5.26 已移除三主题切换并只保留深空极简）；提交 `8aa8d22` 保留在历史中，不单独打 tag / 发 Release。

## 版本 V1.5.24（修复底部系统导航栏浅色白边；已发布 GitHub Release）

- **问题现象**：用户截图反馈手机端页面底部有一条浅色横条（内含系统手势导航条），深色液态界面上非常突兀，要求调整 UI 消除白边。
- **原因**：截图底部浅色条为系统手势导航栏区域。`AppTheme` 未指定导航栏颜色，在非强制 edge-to-edge 机型 / 系统导航栏对比度遮罩生效时，系统以浅色绘制导航栏背景，露出白边。
- **修复**（仅系统栏适配，不改业务逻辑/播放链路/接口）：
  - `UiInsets.apply` 新增 `styleSystemBars`：API 21+ 设置 `navigationBarColor=#050A14`（与 `liquid_bg` 深空底色一致）与状态栏透明；API 29+ 关闭 `setNavigationBarContrastEnforced(false)` / `setStatusBarContrastEnforced(false)` 去掉系统对比度遮罩；API 30+ 通过 `WindowInsetsController.setSystemBarsAppearance` 清除 `APPEARANCE_LIGHT_*` 保持浅色图标，API 23~29 清除 `SYSTEM_UI_FLAG_LIGHT_STATUS_BAR` /（API 26+）`SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR`；
  - `styles.xml` `AppTheme` 增加 `statusBarColor=@android:color/transparent`、`navigationBarColor=#050A14`、`windowLightStatusBar=false`、`windowLightNavigationBar=false` 作为所有窗口（含弹窗）兜底；
  - 首页 / 详情 / 搜索 / 设置页均通过 `UiInsets.apply` 统一生效。
- **验证**：Android 5.1.1（API 22）模拟器 + 本地 HTTPS Mock 用正式签名包实测首页、设置页、搜索页（含软键盘）、播放页显示正常，无 FATAL；截图见 `/workspace/APK/gytv-mobile-V1.5.24-修复首页截图.png`。
- **版本与发布**：`V1.5.24`（`versionCode 36`，tag `V1.5.24`）已推送 main / tag 并发布 Release（Actions main `51029890747`、tag `51029890449` 均 success；Release 非草稿、非预发布，资产 `gytv-mobile-V1.5.24.apk` 223,616 字节 / SHA256 `f99214d060b051da2fc392d8b8bc8036b6e7bbd215c7883de713205f75af7c91`；本地正式签名构建 223,621 字节 / SHA256 `1001c37f6747f744d764aebc3a205f50ff2b72247e8057f00f772f3fc00c6ea7`，仅构建元数据差异）；`apksigner` 校验 `CN=GYTV Mobile`，`aapt2` 校验包名 `com.gytv.mobile`、versionCode 36、versionName `V1.5.24`、minSdk 21 / targetSdk 35；快照 `/workspace/rollback/V1.5.24-official/`，回滚标签 `rollback-V1.5.23-official` 已推送。

## 版本 V1.5.23（液态悬浮玻璃 UI：动态极光背景 + 悬浮投影/镜面高光/流动光带/折射亮环；已发布 GitHub Release）

- **需求**：将手机端界面升级为液态毛玻璃效果，并在毛玻璃基础上增加类似液态悬浮的质感（悬浮投影、玻璃高光、流动光带、折射亮环）；先出测试版截图验收，确认后合并发布正式版。
- **实现**（含测试版 V1.5.22-beta 液态毛玻璃 + V1.5.23-beta 液态悬浮玻璃，仅界面改动，不改业务逻辑/播放链路/接口）：
  - 新增 `LiquidBackdropDrawable`：5 团极光光斑缓慢漂移呼吸的动态液态背景（40ms 共享调度，页面不可见自动停止），根布局与窗口背景改为 `liquid_bg`；
  - 新增 `LiquidGlassDrawable`：自绘有厚度的多段渐变玻璃本体、顶部亮线、斜向流光带、左上镜面高光、右下主题色焦散、折射亮环；选中/聚焦/按下时亮环加粗为主题色并充入主题色雾光；
  - 新增 `LiquidGlass` / `LiquidGlassOutline`：统一入口一行代码替换任意控件背景；API 21+ 使用圆角 outline + elevation 生成贴合圆角的悬浮投影；卡片列表为静态玻璃不启用流光以保证滑动流畅；
  - 页面应用：首页顶栏搜索胶囊/圆形按钮/5 个分区 Tab/登录面板与主按钮/海报卡片与网格；详情页返回按钮/悬浮海报框/金色主按钮/收藏胶囊/评论卡片/选集格（选中金色高亮）；搜索页输入框/搜索与聚合按钮；设置页账号卡片与 6 个功能行；播放页底部 dock/顶部标题/选集面板/线路气泡/锁屏按钮；OTA 更新与确认弹窗改圆角玻璃面板；详情页头图底部 44% 渐隐；
  - 两轮测试版（V1.5.22-beta、V1.5.23-beta）已在 Android 5.1.1（API 22）模拟器 + 本地 HTTPS Mock 用正式签名包逐页实测并截屏：首页/热门网格/详情/选集/搜索/设置/播放控制栏/更新弹窗显示正常，无崩溃，液态背景与流光动画运行正常；截屏保留于 `/workspace/液态毛玻璃测试版-截屏/`、`/workspace/液态悬浮玻璃测试版-截屏/`。
- **版本与发布**：`V1.5.23`（`versionCode 35`，tag `V1.5.23`）已推送 main / tag 并发布 Release（Actions main `51022955431`、tag `51022955694` 均 success；Release 非草稿、非预发布，资产 `gytv-mobile-V1.5.23.apk` 223,078 字节 / SHA256 `b25b90855aaeb23d35a74f79c0491c1dbec5268a935113412709f7b9283c6280`；本地正式签名构建 223,084 字节 / SHA256 `86934797296b5d10795d7e60c5936919bee7f5da5103065f2707491d54efea4c`，仅构建元数据差异）；`apksigner` 校验 `CN=GYTV Mobile`，`aapt2` 校验包名 `com.gytv.mobile`、versionCode 35、versionName `V1.5.23`、minSdk 21 / targetSdk 35；快照 `/workspace/rollback/V1.5.23-official/`，回滚标签 `rollback-V1.5.21-official` 已推送。

## 版本 V1.5.21（起播流水线化：detail 返回即探测当前源 + 沿用线路不可用自动回退 + 全线路失败自动补搜其它片源；已发布 GitHub Release）

- **问题现象**（V1.5.20 真实运行日志，Android 16）：打开最近播放后起播慢 6.7~8.6s（detail ~1s → `/api/search` 3.5s 超时 → `/api/playback/probe` 5s 超时串行叠加）；修改线路参数后若沿用上一条线路无法起播，会直接提示所有线路不可用/报错；从播放页返回主界面时 `MainActivity` 连续两次 `onCreate` + `onResume`，首页/记录/更新接口与海报预热重复请求；`prepareTimeoutRunnable / onError / tryNextRoute / showPlaybackError / 重试` 等失败路径无日志无法排查。
- **实现**：
  - `SourceRouter.find`（流水线）：`/api/search?...&budgetMs=2500` 与 `/api/detail` 并行，detail 返回立即探测当前源（日志「detail就绪 第N集 立即探测当前源 source=… 并行搜索=true」）；搜索返回后新候选追加到同一完成队列并发探测；沿用上次线路探测可用立即提前结束等待（「沿用上次线路可用 … 提前结束等待」），不可用继续等待其它候选并按测速择优回退（「上次线路不可用 … 继续等待其它候选」）；探测 HTTP 超时 = 线路预算 + 800ms，取消后静默被中断探测的失败日志；`searchAllAndProbe` 同步带 `budgetMs`；
  - `PlayerActivity`：`startPlayback` 改为首帧渲染确认后才 `rememberRoute`（错误线路不再污染本机记忆）；起播超时 / `onError` / `onPrepared start` 异常 / 初始化异常统一走 `tryNextRoute` 切备用线路；已知线路全部失败时每集自动补搜一次其它片源（`autoFallbackSearch` → `searchAllAndProbe`），有新可用线路则切换起播，否则提示「所有线路均不可用」；补齐「起播超时 / 播放失败 onError / 起播失败(onPrepared start) / 切换备用线路 / 自动补搜 / 自动补搜无结果 / 所有线路均不可用 / 点击重试 / 首帧渲染 / 加载线路失败」日志；
  - `MainActivity`：清单增加 `configChanges`（orientation/screenSize/keyboardHidden/screenLayout/smallestScreenSize/uiMode/density/fontScale）防止旋转或从播放页返回时重建，新增 `onDestroy finishing=… changingConfigurations=…` 日志；
  - 配套服务端 v2.3.7：`/api/search` 默认 3s 总预算（到点返回 partial + 完整 60s / partial 8s 聚合缓存），`/api/playback/probe` 整体预算到点返回 `status=partial` 不判死线路。
- **实测**（Android 5.1.1 模拟器 + 本地 mock，账号 alice，正式签名 V1.5.21 包）：
  - 搜索挂起 8s：打开《三体》第 2 集沿用上次线路 alpha，detail 151ms、探测 119ms，「沿用上次线路可用 … 提前结束等待」→ 起播约 0.7s；搜索 3.5s 超时发生在起播之后，不再阻塞起播；
  - 沿用线路探测失败（`gamma_probe_fail`）：「上次线路不可用 -> gamma … 继续等待其它候选」→ 并行搜索新增 5 候选、6 源并发探测 446ms → 按测速择优 mock 起播；
  - 沿用线路视频 404：起播超时后「切换备用线路 -> alpha/Alpha源」→「首帧渲染 第2集 source=alpha 已确认线路并记住」；
  - 全部线路失败（`all_fail`）：依次尝试 6 条线路后「已知线路均已尝试，自动补搜其它片源」仅触发一次、「自动补搜后仍无未尝试的可用线路」→「所有线路均不可用」提示，点击屏幕重试记录「点击重试」；不再循环补搜；
  - 全部探测挂起 12s（`probe_hang`）：客户端按探测预算（HTTP 4.3s）超时后兜底起播，整体约 4.8s 不再等满 12s；
  - 旋转与播放返回主界面：`MainActivity onCreate` 仅 1 次、返回后 `onResume` 1 次，无重建、无重复首页/记录请求；正常早停无 `InterruptedIOException` 噪音日志；自动下一集第 3 集继续沿用 mock 线路。
- **版本与发布**：`V1.5.21`（`versionCode 33`，tag `V1.5.21`，提交 `07b758b`）已推送 GitHub `main` 与 tag，Actions（main 运行 `50601385296` / tag 运行 `50601500979`）构建并发布 Release（非草稿、非预发布）；正式签名校验 `CN=GYTV Mobile`，`aapt` 校验包名 `com.gytv.mobile`、versionCode 33、versionName `V1.5.21`、minSdk 21 / targetSdk 35；GitHub Release 资产 `gytv-mobile-V1.5.21.apk` 196,104 字节 / SHA256 `5c6564084c928fedc8dadd76d934ec81e162349e985539cc6e8a1390e3bca90d`（本地正式签名构建 196,108 字节 / SHA256 `297507e672a7623fea18708aa8fae322cdeadf1214345f5ce403547a1158afe3`，仅签名块/构建元数据差异）；快照 `/workspace/rollback/V1.5.21-official/`，回滚标签 `rollback-V1.5.20-official`、`rollback-V1.5.19-official`、`rollback-V1.5.18-official` 均已推送。

## 版本 V1.5.20（自动下一集/选集沿用当前线路 + 最近播放优先沿用上次线路；含 V1.5.19 海报优化与本地运行日志，已发布 GitHub Release）

- **需求**：视频播放结束自动下一集时继续沿用之前的线路；从「最近播放」界面观看影片时也优先使用上一次线路（同时保留 V1.5.19 的主界面海报优化与日志功能）。
- **实现**：
  - 新增 `RouteMemory`（按账号 + 内容规范化标题/年份记录 `source / id / sourceName`，最多 120 条，独立 SharedPreferences `gytv_route_memory`）；每次起播线路立即写入本机记忆；
  - `PlayerActivity`：启动时优先读取 `RouteMemory` 恢复上次线路（日志「打开播放 … 沿用上次线路=true(Gamma源)」）；`startPlayback` 更新当前线路 `source/id` 并置 `preferAnchorRoute=true`，后续自动下一集、上一集、手动选集均以当前线路为基准查询详情与线路；`MainActivity.openRecord`、`DetailActivity.openPlayerFromRecord` 传入 `prefer_route=true`；
  - `SourceRouter.find` 新增 `preferSavedSource` 重载：传入源（上次线路）探测可用时优先选择该源，`hasError/failed` 不可用时才回退到按测速排序的最优线路；`AppLog` 记录「线路选择 / 起播线路 / 自动播放下一集」等关键日志便于排查。
- **实测**（Android 5.1.1 模拟器 + 本地 mock，账号 alice）：从最近播放打开《三体》恢复本机记忆 `gamma`（id=4001），日志「优先沿用上次线路 -> gamma」「线路选择 第3集 best=gamma 共6条 沿用=true」（mock 源测速更快仍优先 gamma）；选集第 2 集起播 gamma，播完自动下一集日志「自动播放下一集 第3集 沿用线路=gamma/gamma源」→ 第 3 集仍以 `source=gamma&id=4001` 请求详情/探测并起播 gamma；线路面板 gamma 气泡标「当前 · 上次源」。
- **同时包含 V1.5.19（未单独发布，随本版交付）**：`PosterLoader/PosterStore` 分层线程池（磁盘命中 `DISK_POOL(3)`、网络下载 `NET_POOL(6)`、后台预取 `PREFETCH_POOL(2)`）+ 冷启动首页快照后立即 `prefetchHomePosters` + HTTP 成功读完响应保留连接复用，修复冷启动/首次切换账号主界面海报约 30 秒黑屏；新增本地运行日志 `files/logs/gytv.log`（512KB 轮转 `.1`、崩溃捕获、设置页「运行日志（查看 / 复制 / 清空）」弹窗）。
- **版本与发布**：`V1.5.20`（`versionCode 32`，tag `V1.5.20`，提交 `32eea8e`）已推送 GitHub，Actions 运行 main `50591922384`、tag `50591922457` 均 success，Release `V1.5.20` 已发布（非草稿、非预发布），资产 `gytv-mobile-V1.5.20.apk` 192,882 字节 / SHA256 `e517f2a1ce211a4ea6fa76c179ffdef4c841ac7b0e19f7bcb0481a55350c71a6`（`apksigner` 校验 `CN=GYTV Mobile`，`aapt` 校验包名 `com.gytv.mobile`、versionCode 32、versionName `V1.5.20`、minSdk 21 / targetSdk 35）；本地同源码构建 192,868 字节 / SHA256 `ee5fc318ff23bedbffa8d223ca2397a9e7cb83331e5d510a20bff100eee177f8`，仅签名块/构建元数据差异，交付包与 Release 资产一致；发布前回滚标签 `rollback-V1.5.19-official` / `rollback-V1.5.18-official` 已推送，快照 `/workspace/rollback/V1.5.19-official/`、`/workspace/rollback/V1.5.20-official/` 保留。

## 版本 V1.5.18（修复海报进入详情页卡死/闪退/原始 JSON 乱码）

- **问题现象**：在热门电影、热门剧集等栏目从海报进入详情页后，页面卡死、闪退并出现大段“乱码”；重新打开应用再次进入仍复现，且重进后海报加载很慢。
- **根因**：部分源站详情接口的剧集地址列表很大，`/api/detail` 响应超过 2MB；`ApiClient.readText` 上限为 2MB 且超限时只 `break` 静默截断，截断后的 JSON 触发 Android `JSONException`，其 `getMessage()` 会附带整段原始响应体；`DetailActivity` 将异常原文直接 `setText` 到 `tvStatus`，巨大 `TextView` 导致布局卡死/内存溢出闪退，界面显示的即截断的原始 JSON。
- **实现**：
  - `ApiClient`：新增 `MAX_JSON_BYTES = 16MB` 与 `readTextStrict`（超过上限抛简短 `ApiException(413, "服务器返回数据过大")`，不再静默截断）；`getJson`/`postJson`/`deleteJson` 统一经 `parseJsonObject` 解析，解析失败只抛「服务器返回数据格式异常」；新增 `describeError` 去除换行并限制 120 字符；
  - `DetailActivity`：`/api/detail` 请求超时提升至 30 秒；`postStatus` 增加 `cleanStatus`（单行、最多 160 字符）；详情页 `tv_status` 布局增加 `maxLines=4` + `ellipsize=end`；
  - 详情、搜索、播放、登录、收藏/删除、首页/记录加载、线路发现等界面错误提示统一改用 `ApiClient.describeError`，彻底避免原始响应体/异常堆栈直接上屏。
- **实测**（Android 5.1.1 模拟器 + 本地 mock，详情响应 >2MB）：从热门电影海报进入详情正常显示标题、海报、简介、演员与播放按钮，无原始 JSON、无卡死无闪退；返回与再次进入正常。
- **版本与发布**：`V1.5.18`（`versionCode 30`，tag `V1.5.18`，安装包 `gytv-mobile-V1.5.18.apk` 180,987 字节 / SHA256 `7de170313fa20d863c8a39063cc3e4898df7de8a4893ac2ee938a3abbea12061`，固定发布签名 `CN=GYTV Mobile`），已推送 GitHub Actions 发布 Release 供 OTA（main 构建 `50585835269`、tag 发布 `50585837463` 均 success）；发布前回滚标签 `rollback-V1.5.17-official`，新版回滚快照见 `/workspace/rollback/V1.5.18-official/`。

## 版本 V1.5.17（公共/用户分层本地海报固化 + 首页公共数据快照，修复切换账号后栏目切换海报不刷新）

- **问题现象**：切换账号后，在「最近播放 / 热门电影 / 热门剧集 / 热门综艺」之间切换时海报偶发刷新不出来。
- **根因**：① 旧实现只有全局共享的磁盘海报缓存（不区分公共与用户、没有内存位图缓存），切换栏目/账号时海报需重新读盘解码，容易闪白；② 首页 `/api/home` 与公共海报此前只在服务端内存缓存，服务重启即失，客户端也没有首页本地快照，每次启动都要等网络；③ 切换账号时加载状态（`loadingRecords`/`loadingHome`）与旧账号异步回调没有代次隔离，可能被旧任务覆盖或卡住；④ 同一张海报被网格渲染与后台预取同时下载时共用一个 `.part` 临时文件，互相覆盖导致写入失败。
- **实现**：
  - `PosterStore`：拆分为公共目录 `files/posters/`（所有账号共用：热门电影/剧集/综艺/新番、搜索、详情等公共海报）与用户目录 `files/posters/users/<md5("user:"+username)>/`（`/api/playrecords/poster` 观看记录海报按用户隔离）；新增 `isUserScopedUrl`、`userDir`、`getCachedNormalized`、`fetchNormalized`、`prefetchUserRecords`；`trim`/`count`/`totalBytes`/`clear` 递归覆盖公共与所有用户目录；同图并发下载按目标路径加锁（`FETCH_LOCKS`）并在锁内复检已存在，临时文件使用唯一名写入；
  - `PosterLoader`：新增内存位图 `LruCache`（key `scopeUser@url|w x h`，切换栏目/账号命中即显示不闪白），新增 `load(context, client, username, url, fallbackUrl, target, w, h)` 重载，主地址失败自动回退 `fallbackUrl`（公共目录）；
  - `HomeRepository`：`fetch` 成功后将 `/api/home` 原始 JSON 原子写入 `files/home_snapshot_v1.json`，新增 `loadLocal` 启动先读本地快照秒开；首页加载成功后后台 `prefetchHomePosters` 把四个分类公共海报写入公共目录；
  - `MainActivity`：新增 `sessionGeneration` 会话代次与 `beginSessionChange()`（切账号/登录成功/401 过期/退出登录/`onResume` 未登录时递增代次、重置加载标记、清空旧记录并恢复本地首页快照），异步回调按代次丢弃旧账号结果；`selectTab` 非最近播放时先用本地快照/缓存填充再请求；切换账号自动调取各用户自己的本地固化海报，公共目录共用不清除。
- **配合服务端（v2.3.6）**：`/api/image-proxy` 公共海报落盘 `.cache/shared-posters`（所有终端/用户共用同一份），`/api/home` 写磁盘快照 `.cache/home-data` 并后台预热四个分类公共海报；首次登录/新设备从服务端拉取后固化到本机，之后优先读本地内存/磁盘，本地没有的再向服务端获取。
- **实测**（Android 5.1.1 模拟器 + 本地 mock）：tester 首次登录每张海报仅请求一次（公共 2 张 + 用户目录 3 张）且 `home_snapshot_v1.json` 落盘，四个标签切换海报正常；切 alice 仅拉取 alice 自己的 2 张并写入 `users/<alice>`、公共目录不变；alice 下切换四标签无新网络请求；切回 tester 仅 `POST /api/login`、`GET /api/home`、`GET /api/playrecords` 无海报请求，3 张海报本地命中正常显示。
- **版本与发布**：`V1.5.17`（`versionCode 29`，tag `V1.5.17`，安装包 `gytv-mobile-V1.5.17.apk` 180,563 字节 / SHA256 `7b7aa6338e936511bc10049b284fc008c89df26b889f17e4d0e8630695d7ab4c`，固定发布签名 `CN=GYTV Mobile`），已推送 GitHub Actions 发布 Release 供 OTA（main 构建 `50581361865`、tag 发布 `50581373930` 均 success）；发布前回滚标签 `rollback-V1.5.16-official`，新版回滚快照见 `/workspace/rollback/V1.5.17-official/`。

## 版本 V1.5.16（最近播放海报优先从服务端持久化地址加载）

- **需求**：换新设备后首次进入首页「最近播放」时，海报需要逐张向原图床/图片代理回源，加载时间特别长；要求把各用户观看记录海报保存到服务端，新设备直接从服务端获取。
- **客户端实现**：
  - `WatchRecord` 解析 `/api/playrecords` 新增的 `cover_server` 字段并新增 `preferredCover()`：优先返回服务端海报地址 `/api/playrecords/poster?key=<key>&v=<cover版本>`，服务端未返回时回退原 `cover`（兼容旧服务端）；
  - 最近播放网格渲染与 `prefetchRecordPosters` 后台预取改用 `preferredCover()`；
  - `PosterLoader.load` 新增 `fallbackUrl` 重载：服务端海报请求失败/为空时自动回退加载原始 `cover`，本地 `PosterStore` 磁盘 LRU 缓存策略不变。
- **配合服务端（v2.3.5）**：`/api/playrecords` 保存记录时异步抓取海报落盘、读取列表时后台回填历史记录海报，新增 `GET /api/playrecords/poster` 直接返回服务端已保存图片（按用户鉴权，默认持久化目录 `.cache/playrecord-posters`）；删除记录同步清理对应海报文件。
- **实测**（Android 5.1.1 模拟器 + 本地 mock，清空 App 本地海报缓存模拟新设备，mock 令原始 `/poster/` 延迟 6 秒）：手机端启动后仅请求 `/api/playrecords/poster?...`（1 秒内返回，原图床 `/poster/` 请求 0 次），3 张海报正常显示；将服务端海报接口模拟为 404 后，客户端自动回退请求原始 `/poster/` 且 3 张海报仍正常显示。真实 Next 服务端 v2.3.5 联调通过：POST 记录后海报落盘并命中、GET 列表带 `cover_server`、未登录 401、DELETE 后文件清理且海报接口返回 404。
- **版本与发布**：`V1.5.16`（`versionCode 28`，tag `V1.5.16`，安装包 `gytv-mobile-V1.5.16.apk` 177,787 字节 / SHA256 `cde4cfe6d644e2b7d634d27328e9397f003d05ff72b5412951c56f5ed715ea02`，固定发布签名 `CN=GYTV Mobile`），已推送 GitHub Actions 发布 Release 供 OTA；发布前回滚标签 `rollback-V1.5.15-official`，新版回滚快照见 `/workspace/rollback/V1.5.16-official/`。

## 版本 V1.5.15（最近播放长按海报弹出确认框删除观看记录）

- **需求**：手机端首页「最近播放」界面长按海报弹出操作，删除该条观看记录。
- **实现**：
  - 首页海报卡片新增 `OnLongClickListener`：仅「最近播放」卡片长按弹出深色圆角确认框「删除观看记录 / 确定删除《片名》的观看记录吗？/ 取消 · 删除」，热门栏目卡片长按不响应；
  - `ApiClient` 新增 `deleteJson`（`DELETE /api/playrecords?key=<URL 编码 source+id>`）；确认后调用接口删除，成功后立即从本地列表移除该记录并刷新网格与顶部计数，提示「已删除观看记录」；失败（含登录过期）保留记录并提示「删除失败：…」；
  - 最近播放栏目标题右侧提示语改为「长按海报可删除记录」。
- **实测**（Android 5.1.1 模拟器 + 本地 mock）：长按第一张海报弹出确认框，点「删除」后请求 `DELETE /api/playrecords?key=mock%2B3001` 返回成功，列表即时由 3 条变为 2 条并提示「已删除观看记录」，服务端 `GET /api/playrecords` 已无该记录。
- **版本与发布**：`V1.5.15`（`versionCode 27`，tag `V1.5.15`，安装包 `gytv-mobile-V1.5.15.apk` 177,447 字节 / SHA256 `287a91f9ed49203a4efc57b713e6ab1269771e2f97550c2dc01ad25c166dacf9`，固定发布签名 `CN=GYTV Mobile`），已推送 GitHub Actions 发布 Release 供 OTA；发布前回滚标签 `rollback-V1.5.14-official`，新版回滚快照见 `/workspace/rollback/V1.5.15-official/`。

## 版本 V1.5.14（修复首次搜索总提示“搜索失败”，第二次才能搜到）

- **问题现象**：手机端与 TV 端搜索页第 1 次搜索都会显示“搜索失败”，再次搜索才能返回结果。
- **原因**：`/api/search` 需要服务端并发聚合全部可用片源，首次冷请求遇到慢源时经常超过 15 秒；搜索页复用普通接口 15 秒读超时且没有重试，第 1 次请求在客户端超时被当作失败，而服务端/CDN 缓存完成后第 2 次很快返回，表现为“第一次失败、第二次成功”。
- **修复**：
  - 搜索页 `/api/search` 单独使用 45 秒超时；详情页 `resolveByTitle` 按片名搜索同步改为 45 秒；
  - 超时/网络异常/5xx/408/429 自动重试一次（30 秒超时、间隔 600ms），重试时状态栏提示“首次搜索响应较慢，正在自动重试…”；401/403/404 不重试；
  - 增加请求序号 `searchSeq`，多次点击或重试时丢弃过期响应，避免旧结果覆盖新结果；
  - 超时、登录过期给出明确提示（“服务器聚合片源超时，请检查网络后重试”/“登录已过期，请重新登录”）。
- **实测**（Android 5.1.1 模拟器 + 本地 mock，`santi` → 三体）：mock 令首次 `/api/search` 延迟 18 秒（超过旧 15 秒超时）时，手机端第 1 次点击搜索直接成功显示 3 组聚合结果；mock 令首次返回 HTTP 500 时，TV 端自动重试并成功显示结果。
- **版本与发布**：`V1.5.14`（`versionCode 26`，tag `V1.5.14`，安装包 `gytv-mobile-V1.5.14.apk` 176,104 字节 / SHA256 `da1741ef81b2fe795cd68e61166fb0bfd666cc40630954a1d7b8c2f448aaa7b6`，固定发布签名 `CN=GYTV Mobile`），已推送 GitHub Actions 发布 Release 供 OTA；发布前回滚点 `/workspace/rollback/V1.5.13-official/`，新版回滚快照见 `/workspace/rollback/V1.5.14-official/`。

## 版本 V1.5.13（搜索页新增与 Web 端一致的聚合按钮 + 搜索结果海报）

- **需求**：搜索页缺少 Web 端同款聚合能力，希望新增「聚合」按钮并复用 Web 端相同的聚合功能（搜索结果均显示海报）。
- **实现（与 Web `src/app/search/page.tsx` 相同规则）**：
  - 搜索页状态行右侧新增「聚合：开 / 聚合：关」按钮，默认开启（持久化至 `default_aggregate_search`，与 Web 默认 `defaultAggregateSearch=true` 一致），点击即切换，无需重新搜索；
  - 聚合模式先做相关性过滤：标题包含搜索词（含服务端返回的 `normalizedQuery` 简繁转换词）或标题按顺序包含关键词全部字符；再按「标题（去空格）- 年份 - 类型（1 集为电影，否则剧集）」分组并保持首次出现顺序；
  - 组内统计与 Web 相同：集数取出现次数最多的非零集数、播放源按出现顺序去重、豆瓣 ID 取出现次数最多的有效值，海报取组内首个有效地址；
  - 聚合卡片展示海报、标题、`年份 · N 个播放源 · 共 X 集` 与 `播放源：…` 列表；点击后携带片名/年份/海报进入详情页，由详情页按片名聚合匹配并优选播放源（对应 Web `prefer=true`）；
  - 关闭聚合后展示全部原始结果（每条含海报缩略图、来源、年份、清晰度、备注与集数），点击按指定源与 ID 进入详情。
- **版本与发布**：`V1.5.13`（`versionCode 25`，tag `V1.5.13`，安装包 `gytv-mobile-V1.5.13.apk` 175,421 字节 / SHA256 `8b19ea34b4e6d2fd33279d4d7fe3e5f87823615d1262060cf1cb1083e6cf9f11`，固定发布签名 `CN=GYTV Mobile`），已推送 GitHub Actions 发布 Release 供 OTA；发布前回滚点保留 `/workspace/rollback/V1.5.12-official/`，新版回滚快照见 `/workspace/rollback/V1.5.13-official/`。

## 版本 V1.5.12（正式版：海报卡片防裁切 + 详情页/播放页/账号弹窗全面改版）

- **本轮修复（海报不再被圆角卡片裁切）**：
  - 首页海报卡片（`item_poster.xml` + `MainActivity`）根布局增加 6dp 内缩留边，圆角 14dp 裁剪只作用于卡片背景与留边区域，海报四边四角均完整显示在圆角以内；海报区高度改按「卡片内宽 - 12dp」的 2:3 计算（`fitCenter`），不再因容器比例差异被裁切或拉伸；
  - 详情页小海报框改为 84×126dp（2:3）并使用 `fitCenter`（原 `centerCrop` 会裁掉 2:3 海报上下边缘）；搜索结果海报改为 60×90dp + `fitCenter`。
- **本版还包含 V1.5.8-beta ~ V1.5.12-beta 全部测试版改动**：详情页改版（模糊海报头图 + 小海报 + 金色评分 + 4 行折叠简介「展开全文」+ 横向圆头像演员 + 金色继续播放/从头播放/收藏 + 上次看到第 N 集自动定位 + 分段选集标签 8 列网格 + 评论卡片）、播放页 dock 子菜单高度减半、播放页加载动画重做（圆环旋转/绿色进度条/过渡动画，去除 GYTV 方块）、主界面美化（品牌 Logo + 胶囊搜索框 + 圆形按钮 + 胶囊分区 Tab + 栏目标题行 + 6 列/3 列卡片网格 + 评分徽章 + 底部观看进度条）、线路气泡面板防裁切、横滑快进/快退 HUD 实时进度条（`hudShowing` 保持可见 + 168×5dp 绿色进度条随目标时间更新）、账号管理/切换深色弹窗重做、设置页退出登录按钮去红。
- **版本与发布**：`V1.5.12`（`versionCode 24`，tag `V1.5.12`，正式版已推送 GitHub；安装包 `gytv-mobile-V1.5.12.apk` 172,433 字节 / SHA256 `4edddc5b9b674b624b3936ef6a83e13be11808b0f588aaf0be83295872684c0c`，固定发布签名 `CN=GYTV Mobile`）。`V1.5.7` 回滚快照保留于 `/workspace/rollback/V1.5.7-official/`，新版回滚快照见 `/workspace/rollback/V1.5.12-official/`。

## 版本 V1.5.7（设置页移除服务器地址 + 播放页锁图标继续右移）

- **设置页移除服务器地址**：`activity_settings.xml` 删除「服务器地址」整行（`label_server` + `tv_server`），`SettingsActivity` 移除 `tvServer` 字段、绑定与 `refreshSummary()` 中的赋值；账号与版本卡片现在只显示 版本号 / 当前账号 / 海报缓存 / 缓冲模式；登录地址仍固定为云端主服务器，仅不在界面显示。
- **播放页锁图标继续右移**：`activity_player.xml` 中 `btn_lock`（锁屏/解锁按钮）`layout_marginLeft` 由 `24dp` 调整为 `48dp`（垂直居中位置不变），在左侧更靠右、进一步避开挖孔与边缘误触，点击锁屏/解锁、自动隐藏逻辑不变。
- 版本号升至 `V1.5.7`（`versionCode 18`，tag `V1.5.7`，安装包 `gytv-mobile-V1.5.7.apk` 136,263 字节 / SHA256 `a3d57dd5e067095367b1ccbe0de0df46a0dfa4529a27b300f975a306a8acaa4c`）。TV 端同步升至 `T2.3.2`（仅设置移除服务器地址），服务端保持 `v2.3.4` 不变。

## 版本 V1.5.6（线路面板按钮右移 + 横滑手势实时进度条）

- **线路面板**：`activity_player.xml` 中 `panel_routes_box` 顶部行调整顺序——提示文案 `tv_routes_hint` 在左（`layout_weight=1`），「搜索所有源并测速」按钮 `btn_search_all_routes` 移到最右侧（方便右手拇指点击），点名/测速逻辑与布局尺寸不变。
- **横滑手势实时进度条（`PlayerActivity.java`）**：
  - 原问题：手势层横滑只在屏幕中央用 HUD 显示 ±秒数和时间，底部进度条不出现/不跟随，松手调用 `seekToTarget` 后才闪一下；
  - 修复：横滑识别为 `G_SEEK` 时立即调用 `beginGestureSeekPreview()`——拉起底部控制栏（`showControls`，取消残留隐藏动画并强制进度条可见）、置 `scrubbing=true` 阻止 ticker 回写、移除自动隐藏定时；拖动过程中每次 `ACTION_MOVE` 调 `updateGestureSeekPreview(target, dur)` 实时更新 `seekBar` 的 `maxValue/progressValue` 与 `tvTime` 时间文本并续期（拖动期间不自动隐藏）；
  - 松手才真正 `seekToTarget(gSeekTarget)` 跳转，随后 `scheduleAutoHide()` 正常 4 秒后自动隐藏；取消手势调 `endGestureSeekPreview()` 恢复真实进度显示。
- 版本号升至 `V1.5.6`（`versionCode 17`，tag `V1.5.6`，安装包 `gytv-mobile-V1.5.6.apk` 136,394 字节 / SHA256 `b6e911e6804f9e92e521c5dc2518fa54ffa304bdeb894e052bb9db3a6fb0d558`）。仅手机端升级，TV 端保持 `T2.3.1`、服务端保持 `v2.3.4` 不变。

## 版本 V1.5.5（播放画面按原视频比例显示）

- **问题原因**：播放页 `activity_player.xml` 的 `SurfaceView` 为 `match_parent` 铺满全屏，`PlayerActivity` 只把 `MediaPlayer` 绑到该 Surface，既未处理 `onVideoSizeChanged` 也未设置等比缩放，播放器默认把视频帧拉伸（部分机型为裁切放大）铺满整个 Surface。横屏全屏下 4:3、2.35:1 电影及竖版短剧等非 16:9 片源的宽高比被强行改成屏幕比例，看起来被放大/变形。
- **修复（`PlayerActivity.java`）**：
  - 新增 `rootView`（绑定 `root_player`）与 `videoWidth` / `videoHeight` 记录视频原始分辨率；在 `startPlayback` 中为每个 `MediaPlayer` 注册 `setOnVideoSizeChangedListener`（主路径），并在 `onPrepared` 用 `getVideoWidth()/getVideoHeight()` 兜底调用 `applyVideoAspect(m, w, h)`；
  - `applyVideoAspect` 同时显式 `mp.setVideoScalingMode(MediaPlayer.VIDEO_SCALING_MODE_SCALE_TO_FIT)`（API 16+，完整适配不裁切）；
  - `applyVideoFitLayout()` 按根容器实际宽高计算与视频等比例的最大内接矩形（`scale = min(cw/videoW, ch/videoH)`），把 `SurfaceView` 设为该尺寸并以 `Gravity.CENTER` 居中，剩余区域由根布局黑色背景填充（letterbox / pillarbox），画面严格保持原始宽高比完整显示；手势层、顶部栏、dock、锁屏、网速等覆盖层保持全屏不变；
  - `rootView.addOnLayoutChangeListener` 在首次布局与横竖屏旋转（`sensorLandscape`）后重新计算，`videoWidth/videoHeight` 跨线路、跨集保留，换源/切集后新视频尺寸变化会重新适配。
- 版本号升至 `V1.5.5`（`versionCode 16`，tag `V1.5.5`，安装包 `gytv-mobile-V1.5.5.apk` 136,123 字节 / SHA256 `1c466db4dddd26b193c7623a20914af27b82f56010628d4ded0d55c594be332b`）。与 TV 端 `T2.3.1` 同步修改（两端同轮修复），服务端保持 `v2.3.4` 不变。

## 版本 V1.5.4（线路气泡面板 + 手动全源测速 + 修复重试后播放记录被清零）

- **锁屏按钮再向右移**：`activity_player.xml` 中 `btn_lock` 的 `layout_marginLeft` 由 `12dp` 调整为 `24dp`（仍在屏幕左侧垂直居中），比 V1.5.3 再右移一点。
- **线路面板改版（气泡 + 手动全源测速）**：
  - 线路列表由「一行一条文字」改为**气泡网格**（`GridView` 4 列，一行 4 个，向下滑动，`item_route_bubble.xml` + `player_bubble_bg.xml`）：每个气泡显示 源名（当前线路标「· 当前」并高亮描边）/ **实时测速值**（如 `2.05MB/s`，不可用显示红色「不可用」，未测速显示「未测速」）/ 清晰度 · 首片耗时 · 上次源；点击气泡即可切换线路并保持当前进度。
  - 面板顶部新增 **「搜索所有源并测速」** 按钮（`SourceRouter.searchAllAndProbe`）：只在手动点击时触发，不影响 V1.5.3 的快速起播流程；该路径搜索等待放宽到 8 秒、不做 6 条截断（上限 30 条）、4 线程并发探测且不早停，完成后按测速结果排序展示，并提示「测速完成 · 共 N 条 · 推荐：…」，方便自己挑选最快的线路。
  - 起播时的 `SourceRouter.find` 仍保持快速路径（搜索最多等 3 秒、并发早停、最多 6 条），解决 V1.5.3「只剩一条线路」的场景改由手动测速按钮兜底。
- **修复：起播失败重试后播放记录被覆盖为 0、从零开始播放**（`PlayerActivity`）：
  - 原因一：`resetGate()` / `startPlayback` 在切换备用源时把 `lastPosSec` 清零；首帧渲染前 `updateProgressUi()` 又用 `player.getCurrentPosition()` 的 0 回写 `lastPosSec`，导致超时 → 切备用源 → 点重试时 `retryPlayback()` 取到 `resume = 0` 从零起播；
  - 原因二：`ticker` 用「`isPlaying()` 且已过 1.5 秒」的墙钟兜底当作已开始渲染，未真正拿到首帧就开始累计 15 秒并 `saveProgress()`，位置仍为 0/极小值时仍可能覆盖旧记录；
  - 修复：新增 `resumeBasePosSec`（本集续播基准）、`userSeeked`、`lastTickPosMs`、`advancedMs`；`resetGate()` 不再清空续播位置，`startPlayback` 显式 `lastPosSec = startPosSec`，`onPrepared` 续播 seek 后设 3 秒位置保护窗口，首帧前禁止把位置回写为更小的值；`ticker` 改为**只在收到 `MEDIA_INFO_VIDEO_RENDERING_START` 首帧后才开始计时**（个别机型不回调时以「播放位置连续前进满 1 秒」兜底，且位置不前进不累计）；`saveProgress()` 增加 `renderingStarted` 门槛，并在未主动拖动且位置明显早于续播基准时拒绝覆盖旧记录。
- 版本号升至 `V1.5.4`（`versionCode 15`，tag `V1.5.4`，安装包 `gytv-mobile-V1.5.4.apk` 135,369 字节 / SHA256 `58cf82778525a10cfb4a3eae3e67c50fa375320c1c501c282c61a2e378344efd`）。仅手机端升级，TV 端 `GYTV-TV` 保持 `T2.2.0` 未改动，服务端保持 `v2.3.4`。

## 版本 V1.5.3（锁屏按钮回到左侧垂直居中 + 起播流程提速）

- **锁屏按钮位置**：`activity_player.xml` 中 `btn_lock` 改为 `layout_gravity="left|center_vertical"`、`layout_marginLeft="12dp"`（左侧垂直居中，即用户截图绿圈位置），不再位于屏幕顶部中央。
- **起播流程提速**：
  - `SourceRouter`：`/api/detail` 与 `/api/search` 改为**并行**发起（搜索最多等待 3 秒，超时直接使用当前源，不再阻塞起播）；候选解析兼容搜索词与详情标题双重匹配；
  - 线路探测 `probeAll` 改为**并发 + 整体截止时间**（`probeTimeoutMs + 1.5s`），并加入**早停**：一旦已有可播线路，其余线路最多再等 0.7 秒即结束，超时任务立即取消；
  - 每条线路预置原地址兜底 `playbackUrl = episodeUrl`；最佳线路选择改为「未失败线路 → 上次观看源 → 第一条」，保证超时也能起播；
  - 探测超时从 6s / 7.5s / 9s 压缩为 **3.5s / 4.5s / 5.5s**（默认 / 增强 / 强力模式），`ApiClient.getJson` 新增带超时参数的重载；
  - `PlayerActivity`：`prepareAsync` 增加 **10 秒**起播超时（备用线路 6 秒），超时或播放报错自动释放并切换下一条线路（`failoverSeq` 防重复切换）；全部线路不可用时退出加载遮罩并显示「所有线路均不可用 · 点击屏幕重试」，点击屏幕即可重新加载线路；加载失败遮罩支持点击重试；播放状态文案不再对已起播的回退线路显示「不可用」。
- 版本号升至 `V1.5.3`（`versionCode 14`，tag `V1.5.3`，安装包 `gytv-mobile-V1.5.3.apk` 129,632 字节 / SHA256 `98326b6af3cf2d0df73365a6aebead3a58ea93eab521fbd965fd14f52065facc`）。仅手机端升级，TV 端 `GYTV-TV` 保持 `T2.2.0` 未改动，服务端保持 `v2.3.4`。

## 版本 V1.5.2（锁屏按钮移至屏幕水平居中 + 设置页精简账号入口）

- **锁屏按钮向右移至屏幕中间**：`activity_player.xml` 中 `btn_lock` 的 `layout_gravity` 由 `left|top`（左上角）改为 `top|center_horizontal`（水平居中、距顶 74dp），避开横屏时屏幕左侧（及左侧中部）的挖孔摄像头，同时不再紧贴左上返回键。
- **设置页删除账号相关入口**：`activity_settings.xml` 移除「切换账号 / 重新登录」（`btn_switch_account`）与「账号管理（添加 / 切换 / 长按删除）」（`btn_users_manage`）两行；`SettingsActivity` 同步删除 `confirmSwitchAccount()`、`showAccountsDialog()` 及其点击监听。保留「退出登录」按钮与首页顶栏的账号管理入口（本机账号列表逻辑不变）。
- 版本号升至 `V1.5.2`（`versionCode 13`，tag `V1.5.2`，安装包 `gytv-mobile-V1.5.2.apk` 127,444 字节 / SHA256 `1b8e79dbe472dfe4089174607d3deb1c5698492255f20efa7721c58117d80994`）。仅手机端升级，TV 端 `GYTV-TV` 保持 `T2.2.0` 未改动，服务端保持 `v2.3.4`。

## 版本 V1.5.1（播放页锁屏按钮避开挖孔摄像头 + 右上角常显实时网速）

- **锁屏按钮避开挖孔屏摄像头**：横屏时部分手机屏幕左侧中部的挖孔摄像头会与 `btn_lock` 重叠；将锁屏按钮由「左侧垂直居中」（`left|center_vertical`，marginLeft 12dp）移至「左上角返回键下方」（`left|top`，marginLeft 12dp / marginTop 74dp），避开左侧中部挖孔区；锁屏后仍常驻可见，提示文案与解锁手势不变。
- **播放右上角实时网速（纯文字、常显示、无胶囊）**：`activity_player.xml` 最上层新增 `tv_net_speed`（`top|right`，无背景胶囊，12sp 白色加阴影文字）；`PlayerActivity` 每秒用 `TrafficStats.getUidRxBytes(Process.myUid())`（不可用时回退 `getTotalRxBytes()`）计算接收速率，格式化为 `0KB/s` / `512KB/s` / `0.36MB/s` / `2.05MB/s`，位于 `top_bar` 外层，不随控制栏及顶部信息栏自动隐藏；`onResume` 重置采样基线避免误报。
- 版本号升至 `V1.5.1`（`versionCode 12`，tag `V1.5.1`，安装包 `gytv-mobile-V1.5.1.apk` 128,061 字节 / SHA256 `1283f95df5045f9fb130db2b134b6cb70e414407b417e7d5a31b38991f70171a`）。仅手机端升级，TV 端 `GYTV-TV` 保持 `T2.2.0` 未改动，服务端保持 `v2.3.4`。

## 版本 V1.5.0（Web 风格播放器 UI + 手势控制 + 联想搜索 + 全局动效）

- **播放页对齐 Web 端视觉**：重做 `PlayerActivity`（零第三方依赖），顶栏为返回 + 标题 + 来源信息（半透明渐变遮罩）；底部为玻璃拟态 dock（播放/暂停、上一集、下一集、音量、当前时间/总时长、倍速胶囊、选集胶囊、换源胶囊、设置、锁屏）；图标全部改为自绘 `GlyphView`（Canvas 矢量，无位图资源），进度条改为自绘 `PlayerSeekBar`（青色已播放进度 `#06B6D4` + 白色圆点滑块，拖动实时预览时间）。
- **加载 / 缓冲 / HUD 动效**：加载遮罩为 GYTV 青色徽标 + 旋转圆环 + 青色进度条 + 主文案（`正在准备第 N 集…`）+ 副文案（`测速择优（N 条线路）…`）；缓冲提示为绿色旋转圆环；HUD 提示统一圆角暗色卡片（倍速、快进/快退秒数与目标时间、亮度/音量百分比、已暂停/继续播放、已锁定屏幕、已恢复倍速）。
- **播放设置面板（对齐 Web 播放页）**：dock「1.0x」打开「播放设置」——倍速 0.5x / 0.75x / 1.0x / 1.25x / 1.5x / 2.0x / 3.0x（Android 6.0+ 生效，低版本选择时提示「当前系统不支持倍速播放，需要 Android 6.0 及以上系统」）、快捷操作「选集 / 换源」、手势说明；「选集」面板按 1-50 / 51-100… 分组、当前集高亮、点击切集（切集保持当前线路并回到加载遮罩）；「换源」面板列出全部线路（当前线路 `●` 标记）并保持进度切换。
- **手势控制（V1.5.0 新增）**：
  - 单击：显示 / 隐藏控制栏（4 秒无操作自动隐藏）；
  - 双击：播放 / 暂停（300ms 内两次点击）；
  - 左右横向滑动：快进 / 快退（全屏宽度折算 90 秒，滑动过程实时显示「快进 +N 秒 · 目标时间」，松手 seek）；
  - 左半屏上下滑：调整屏幕亮度（2%–100%，HUD 显示百分比）；右半屏上下滑：调整媒体音量（HUD 显示百分比 / 静音）；
  - 长按（420ms）：按住期间 2.0x 倍速（HUD 显示「2.0x 倍速中 · 松手恢复 1.0x」，Android 6.0+ 生效），松手恢复当前倍速；
  - 锁屏：点击 dock 锁图标锁定屏幕，锁屏后除左侧锁图标外屏蔽全部手势，点击屏幕提示「屏幕已锁定 · 点击左侧锁图标解锁」，再点锁图标解锁。
- **搜索页联想搜索**：输入 300ms 防抖请求 `/api/search/suggestions?q=`，下方展示「联想搜索」下拉列表，点击联想词直接搜索；按返回键先收起联想列表（与 TV 端联想搜索对齐，原「最近搜索」列表保留）。
- **全局动效**：新增 `UiAnim`（`fadeIn` / `fadeInUp` / `stagger` / `pressScale`）与 `res/anim` 页面转场：登录卡片与主面板淡入、分类按键切换缩放反馈 + 网格淡入、海报卡片按压缩放、首页→搜索 / 详情 / 设置 / 播放页转场动画、设置页条目逐项上浮入场、详情页淡入。
- **播放稳定性**：新增 900ms seek 宽限期（`seekGraceUntil`），避免 `MediaPlayer.seekTo` 尚未生效时进度条/时间回跳、连点只生效一次；倍速统一封装 `applyPlayerSpeed`（公开 API `PlaybackParams.setSpeed`，置于独立静态类 `SpeedApi23` 中仅在 API 23+ 加载，兼容低版本系统）；续播 / 切集后自动恢复当前倍速。
- 版本号升至 `V1.5.0`（`versionCode 11`，tag `V1.5.0`，安装包 `gytv-mobile-V1.5.0.apk`）。仅手机端升级，TV 端由 `GYTV-TV` 独立发布 `T2.1.0`。

## 版本 V1.4.0（版本线隔离 + OTA 防串端加固）

- **版本线彻底拆分**：手机端固定使用 **`V1.x.y`**（主版本 1），TV 端自 `T2.0.0` 起固定使用 **`T2.x.y`**（主版本 2），两端数字段不再重叠（此前 `V1.3.x` 与 `T1.3.1` 数字同为 1.3.x 容易混淆/被误认为联动）。本版为 `V1.4.0`（`versionCode 10`，tag `V1.4.0`）。
- **OTA 三重防串端校验**（客户端 `UpdateManager`）：
  1. `check` 返回的 `latestVersion` / `tag` / `version` 必须以 **`V`** 开头，否则报“平台校验失败”拒绝更新（不接受电视端 `T*` 或历史 `v*`）；
  2. 安装包资产只接受与 tag 精确对应的 `gytv-mobile-<tag>.apk`，**移除“取第一个资产”的兜底逻辑**，缺失/错挂资产直接拒绝；
  3. 安装前用 `PackageManager.getPackageArchiveInfo` 校验 APK 包名必须为 `com.gytv.mobile` 且 `versionName` 以 `V` 开头，不匹配立即删除并提示“安装包校验失败”，绝不把电视端包装进手机。
- **服务端 OTA 配合 v2.3.4**：`/api/ota/check` 只挑选 `GYTV-Mobile` 仓库中 `V*` 前缀的正式 Release，只返回 `gytv-mobile-<tag>.apk`；`/api/ota/download` 拒绝非 `gytv-mobile-` 前缀资产与不匹配 tag；上报 `T*` 版本到 `platform=mobile` 直接返回 `OTA_PLATFORM_MISMATCH`。
- 仅手机端升至 `V1.4.0`；TV 端独立版本线由 `GYTV-TV` 单独维护（当前 `T2.0.0`），两端互不联动。

## 版本 V1.3.5（搜索海报 + 本机账号管理 + 海报点击修复）

- **搜索结果显示海报**：新增 `item_search_result.xml`，搜索列表由纯文字改为左侧海报（64×90dp，走 `PosterLoader` 海报缓存）+ 右侧片名、来源/年份/清晰度/备注/集数；点击结果携带海报地址进入影片详情页。
- **「用户管理」改为「账号管理」（本机账号）**：移除服务端 `/api/users`、`/api/admin/user` 后台用户管理调用（删除 `UserManager.java`），新增 `AccountManager.java` 在本机保存登录过的账号；首页右上角按钮改为「账号」，设置页入口为「账号管理（添加 / 切换 / 长按删除）」。点击账号直接切换登录；「添加账号」输入新账号密码，登录成功后保存到本机账号列表并切换；长按可删除本机保存的非当前账号（不影响服务端账号）。
- **修复海报点击无响应**：`item_poster.xml` 根布局去掉 `clickable/focusable`（此前拦截了 GridView 条目点击），改由海报卡片直接设置点击事件：最近播放海报点击直接进入横屏播放页 `PlayerActivity`；热门电影/剧集/综艺/新番海报点击先进入影片详细介绍页 `DetailActivity`，再由详情页进入播放页。
- 版本号升至 `V1.3.5`（`versionCode 9`，tag `V1.3.5`，安装包 `gytv-mobile-V1.3.5.apk`）。仅手机端升级，TV 端 `T1.3.1` 未改动。

## 版本 V1.3.4（状态栏适配 + 独立设置界面）

- **修复状态栏遮挡顶栏与功能按键点击不到**：`targetSdk 35` 在 Android 15 上强制 edge-to-edge，根布局内容绘制到状态栏下方；新增 `UiInsets` 统一监听 `WindowInsets`，按系统栏 + 刘海安全区给根布局追加内边距（顶栏下移状态栏高度、底部避开导航条），首页顶栏的搜索框 / 设置 / 用户以及顶部分类按键全部可正常显示与点击；`MainActivity`、`SearchActivity`、`DetailActivity`、`SettingsActivity` 均接入。
- **设置改为独立界面**：点击首页右上角「设置」进入独立 `SettingsActivity`（不再弹对话框），顶部为「返回 + 设置」标题；上方「账号与版本」卡片展示版本号 / 服务器 / 当前账号 / 海报缓存占用与上限 / 缓冲模式。
- **功能模块集中到设置页**：`检查更新`、`切换缓冲模式`、`设置海报缓存上限`、`清理海报缓存`、`切换账号 / 重新登录`、`用户管理（切换 / 添加 / 长按删除）` 全部移入设置界面；首页右上角仍保留「用户」快捷入口。
- **设置页最下方新增「退出登录」**：独立红色按钮，二次确认后清除本地会话并返回首页登录界面（带「已退出登录」提示）；设置页「切换账号 / 重新登录」同样清除会话返回登录页。
- 版本号升至 `V1.3.4`（`versionCode 8`，tag `V1.3.4`，安装包 `gytv-mobile-V1.3.4.apk`）。仅手机端升级，TV 端 `T1.3.1` 未改动。

## 版本 V1.3.3（首页改版 / 播放横屏）

- **首页搜索框移至顶栏**：去掉通栏「搜索」大按钮，顶栏改为 `GYTV-V + 搜索框 + 设置 + 用户`；搜索框紧邻设置按钮，点击直接进入搜索页并自动弹出输入法。
- **顶部功能按键（如图三样式）**：`最近播放 / 热门电影 / 热门剧集 / 热门综艺 / 今日新番` 横向排列在内容区上方，选中项绿色高亮、未选中深灰圆角；点击按键切换下方内容并分别对应入口数据：最近播放走 `/api/playrecords`，热门电影/剧集/综艺/今日新番走 `/api/home`。
- **内容区改为三列海报网格**：当前分类内容以 3 列 `GridView` 展示海报卡片（标题+评分/年份或集数进度），点击最近播放卡片按云端记录续播，点击热门分类卡片进入详情页（豆瓣条目带 `douban_id`，今日新番按片名匹配片源）。
- **播放界面对齐横屏**：`PlayerActivity` 固定 `sensorLandscape` 横屏并进入沉浸全屏（隐藏状态栏/导航栏，可随传感器左右翻转），视频按横屏比例自适应显示；顶部/底部悬浮条与按钮尺寸同步缩小。
- **UI 尺寸微调**：顶栏按钮 36dp、分类按键 40dp、海报网格间距与卡片比例适配手机宽度；版本号升至 `V1.3.3`（`versionCode 7`，tag `V1.3.3`，安装包 `gytv-mobile-V1.3.3.apk`）。仅手机端升级，TV 端 `T1.3.1` 未改动。

## 版本 V1.3.2（手机端命名规范：V 前缀版本线）

- **版本号 / 应用名以 V 开头**：`versionName` 由 `1.3.1` 调整为 `V1.3.2`（`versionCode 6`，tag `V1.3.2`），应用名改为 `GYTV-V`，安装包命名为 `gytv-mobile-V1.3.2.apk`；版本提示文案去掉额外的 `v` 前缀，直接显示 `V1.3.2`。
- **构建工作流**：仅响应 `V*` tag 发布 Release，资产名取 tag 原值（`gytv-mobile-V1.3.2.apk`），发布前继续校验固定签名证书 `CN=GYTV Mobile`。
- **与 TV 端完全独立**：TV 端在 `GYTV-TV` 仓库单独维护 T 开头版本线（当前 `T1.3.1`），两端版本号、tag、安装包、签名密钥互不共用；哪个端有问题只改哪个端。
- 其余功能与 v1.3.1 一致；手机端固定签名密钥沿用 `CN=GYTV Mobile`，已装 v1.3.1 的用户可直接覆盖升级至 V1.3.2（签名一致）。

## 版本 v1.3.1（仅修复手机端：固定发布签名，解决 OTA「签名不一致」）

- **问题原因**：此前 release 构建使用 `signingConfigs.debug`，GitHub Actions 每次构建都会生成一把新的临时调试密钥，导致每个版本的签名证书都不同，覆盖安装 / OTA 升级时系统提示「更新包与已安装应用的签名不一致」。
- **修复方式**：手机端新增固定的发布签名密钥（`CN=GYTV Mobile`，RSA 2048，有效期 30 年），密钥库以 Base64 存放在本仓库 Actions Secrets（`SIGNING_KEYSTORE_BASE64` / `SIGNING_KEYSTORE_PASSWORD` / `SIGNING_KEY_ALIAS` / `SIGNING_KEY_PASSWORD`）。`app/build.gradle` 在检测到 `GYTV_KEYSTORE_FILE` 时使用 `signingConfigs.release` 签名（v1 + v2），工作流在构建前解码密钥、构建后通过 `apksigner` 校验证书 DN，tag 发布包若非该固定签名会直接失败。
- **一次性处理**：已安装的旧版（v1.3.0 及更早，调试密钥签名）无法直接覆盖为固定签名包，需**卸载旧版后安装 v1.3.1**；从 v1.3.1 起后续所有 OTA 更新共享同一签名，不再出现签名不一致。
- **版本号独立**：本次仅修复手机端，手机端版本线独立升至 `1.3.1`（`versionCode 5`，tag `v1.3.1`）；TV 端仓库 `GYTV-TV` 的版本线独立维护（仍为 `1.3.0`），两端此后各自按需单独升版本、单独发版，互不联动、互不混用版本号。

## 版本 v1.3.0（本轮新增 / UI 优化）

- **首页精简**：主界面移除版本号、检查更新按钮、服务器账号、海报缓存信息以及底部「云端观看记录」小字；顶栏仅保留 设置 / 用户，主面板顶部改为通栏蓝色「搜索」主按钮，底部不再显示调试性状态文字（加载失败改用 Toast 提示）。
- **设置集中展示**：右上角「设置」弹窗顶部集中展示 版本号 / 服务器地址 / 当前账号 / 海报缓存占用与上限 / 当前缓冲模式，下方功能项：切换缓冲模式、设置海报缓存上限、清理海报缓存、切换账号 / 重新登录、检查更新。
- **登录页重构**：服务器地址固定为 `https://tv.jypp.top:6433`，登录界面不再显示服务器地址输入框/标签，仅需输入用户名和密码；深色圆角卡片 + 圆角输入框 + 蓝色主按钮。
- **播放页精简**：底部只显示 `当前时间 / 总时长`，去掉「已观看 Ns（满15秒后写入观看记录…）」防呆提示小字；15 秒防呆写入、切换源覆盖逻辑保持不变。底部按钮改为半透明圆角样式。
- **新增「最近搜索」**：搜索页本地保存最近 12 条搜索词（`search_history`），输入为空时展示最近搜索列表（点击直接搜索、长按清空）。
- **新增「相关推荐」**：详情页新增横向海报推荐区（来自 `/api/media/info` 的 `recommends`，最多 10 条），点击相关推荐海报直接进入对应节目详情页。
- **UI 优化**：统一深蓝黑配色（`#0B1118`）、卡片圆角与描边、输入框/按钮圆角化、海报卡片间距与字号优化；手机端不启用联想搜索（TV 端专属）。

## 版本 v1.2.0


- **首页热门聚合**：接入服务端 `/api/home?limit=20`（服务端内存缓存 5 分钟，热门电影 / 热门剧集 / 热门综艺 / 今日新番），与「最近观看」一起以横向海报卡片展示，点击海报直接进入节目详情页；「最近观看」点击后仍从云端记录续播。
- **主界面右上角入口**：顶栏右侧新增「设置」与「用户」按钮（`btn_settings` / `btn_users`）。
- **节目信息 + 演职员 + 短评**：详情页调用 `/api/media/info`（豆瓣优先、TMDB 兜底、服务端缓存 30 分钟），展示评分/评价人数/类型标签/导演/主演/简介与最多 8 条热门短评（作者、星级、日期、有用数）；下方保留剧集列表与「从第 1 集择优播放 / 选集播放」；详情接口返回 `douban_id`/`tmdb_id` 时自动补齐重拉。
- **用户管理**：调用 `/api/users` 列出账号（当前用户标记）；点击条目输入密码切换用户（失败自动还原原账号会话）；长按条目确认删除（当前用户不可删，需站长/管理员权限）；支持弹窗添加新用户。
- **海报磁盘缓存（LRU）**：`PosterStore` 将首页、最近观看、详情页海报下载到 `files/posters/`（MD5 文件名，`lastModified` 作为最近使用时间），默认上限 30MB，可在「设置 → 海报缓存上限」选择 10/20/30/50 MB，超限自动按最久未使用顺序删除；进入首页时后台预取最近观看海报（最多 16 张），播放页加载线路后同步缓存当前节目海报。
- **设置面板**：缓冲模式（默认 / 增强 / 强力，对应探测超时 6000/7500/9000ms、切源失败重试延迟 400/700/1200ms）、海报缓存上限、清理海报缓存、修改服务器地址/重新登录、检查更新。
- **播放页接入设置**：`SourceRouter.find(..., probeTimeoutMs)` 按缓冲模式传 `/api/playback/probe?timeoutMs=`，播放失败切换下一线路的延迟取 `MobileSettings.failoverDelayMs()`；15 秒观看记录防呆逻辑保持不变。
- 说明：联想搜索为 TV 端专属功能，手机端仍为直接聚合搜索（输入关键词点击搜索）。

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
| 应用名 | `GYTV-V` |
| `app/build.gradle` → `versionName` | `V1.5.20`（手机端固定 `V1.x.y`） |
| `app/build.gradle` → `versionCode` | `32` |
| Git tag | `V1.5.20` |
| 安装包命名 | `gytv-mobile-V1.5.20.apk` |
| 发布签名证书 | `CN=GYTV Mobile`（SHA-256 `5A:C1:7C:99:20:29:42:7E:7E:85:0A:3D:F4:CF:2C:98:10:05:6E:E9:D8:39:3C:43:41:D5:7C:2E:3B:5B:DD:7E`） |

TV 端在 `GYTV-TV` 仓库独立维护自己的应用名（`GYTV-T`）/ `versionName`（`T` 开头）/ `versionCode` / tag / 签名密钥，两端互不约束、互不共用：哪个端出问题只改哪个端并只在该端升版本，不再两端一起改同一个版本号。

## 云端构建环境

`.github/workflows/build.yml` 在 GitHub Actions 的 Ubuntu runner 上自动准备：JDK 17 + Android SDK（platform 35 / build-tools 35.0.0）+ Gradle 8.9，产出 `app-release.apk`：

- push 到 `main` / `pull_request`：仅构建并上传 artifact
- push tag `V*`（例如 `V1.5.7`）：构建后自动创建 GitHub Release，并上传资产 `gytv-mobile-V<version>.apk`
- 发布签名：工作流从 Secrets 解码固定发布密钥库后签名，并校验发布包证书为 `CN=GYTV Mobile`；未配置密钥的临时构建会回退调试签名（不会用于 tag 发布）

发布步骤：修改 `app/build.gradle` 的 `versionName`/`versionCode` → 提交 → `git tag V1.5.7 && git push origin V1.5.7`（手机端版本号只由手机端自己递增）。

## 与服务端对接

- 服务端仓库：`1240882294/GYTV`（API 参考见 `docs/API.md`，OTA 见 `docs/OTA.md`，播放链路见 `docs/PLAYBACK.md`）
- 登录：`POST /api/login`（`{username,password}`），保存 `Set-Cookie: auth=...`，后续请求带 `Cookie: auth=<value>`
- 搜索/详情追加 `adfilter=server` 强制走服务端去广告代理
- 版本检查只认 `platform=mobile`；手机端安装包只发布在本仓库 Release 中，资产名 `gytv-mobile-V<version>.apk`

## 本地构建

```bash
# 需 JDK 17 + Android SDK (platform 35, build-tools 35.0.0) + Gradle 8.9
gradle :app:assembleRelease
```

## 目录结构

```
app/src/main/java/com/gytv/mobile/
  MainActivity.java      登录 / 首页热门 + 最近观看海报 / 用户管理 / 更新入口
  SettingsActivity.java  独立设置页（账号与版本 / 检查更新 / 缓冲模式 / 缓存 / 切换账号 / 用户管理 / 退出登录）
  UiInsets.java          系统栏安全区内边距适配（edge-to-edge 不遮挡顶栏）
  SearchActivity.java    聚合搜索（手机端不启用联想搜索）
  DetailActivity.java    节目信息(演职员/短评) + 剧集列表
  PlayerActivity.java    原生播放 + 按原视频比例完整显示 + 择优起播 + 换源 + 15 秒记录防呆 + 缓冲模式
  MobileSettings.java    本地设置（缓冲模式 / 海报缓存上限）
  HomeRepository.java    首页热门数据模型与解析
  MediaDetailInfo.java   节目信息/演职员/短评模型与解析
  AccountManager.java    本机账号列表（点击切换 / 添加账号登录 / 长按删除）
  PosterStore.java       海报磁盘缓存（LRU 容量控制）
  PosterLoader.java      海报异步加载与预取
  SourceRouter.java      多源候选聚合与探测排序
  UpdateManager.java     OTA 检查 / 下载 / 安装
  WatchRecord.java       观看记录模型与 content_key 归一化
  ApiClient.java         独立网络层（Cookie / JSON / 二进制 / 下载）
  ApkFileProvider.java   本地 APK content:// 授权
app/src/main/res/                                    布局、主题、图标
.github/workflows/build.yml                          云端构建与 Release 发布
```
