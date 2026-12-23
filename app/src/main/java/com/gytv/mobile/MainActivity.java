package com.gytv.mobile;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.Dialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.Outline;
import android.graphics.drawable.ColorDrawable;
import android.graphics.Typeface;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.InputType;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewOutlineProvider;
import android.view.Window;
import android.view.WindowManager;
import android.widget.AdapterView;
import android.widget.BaseAdapter;
import android.widget.EditText;
import android.widget.GridView;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * GYTV Android 手机 客户端 V1.3.5（V 前缀版本线 / 固定发布签名）
 *  - 首页：顶栏为应用名 + 搜索框（紧邻设置/用户）；下方为「最近播放 / 热门电影 / 热门剧集 / 热门综艺 / 今日新番」功能按键，
 *    点击按键切换对应入口数据（最近播放走 /api/playrecords，其余走 /api/home），海报以三列网格展示
 *  - 适配 Android 15 edge-to-edge：根布局追加系统栏安全区内边距，顶栏与功能按键不再被状态栏遮挡
 *  - 登录页固定服务器 https://tv.jypp.top:6433，仅需输入用户名和密码
 *  - 右上角：设置（进入独立 SettingsActivity 界面：版本/服务器/账号/海报缓存/缓冲模式、检查更新、清理缓存、切换账号、账号管理、退出登录）
 *    与账号管理（本机账号列表：点击切换 / 长按删除 / 添加账号登录；不操作服务端后台用户）
 *  - 首页最近播放海报点击直接进入横屏播放页；热门/搜索海报点击先进入详情页，再由详情页进入播放页
 *  - 海报本地缓存（PosterStore，容量上限自动淘汰最旧海报），最近观看海报自动预取
 *  - 启动自动检查远程更新（/api/ota/check），以后全部通过服务器 OTA 推送
 */
public class MainActivity extends Activity {

    private static final int REQ_SETTINGS = 1001;

    private ApiClient client;
    private View setupPanel;
    private View mainPanel;
    private EditText etUsername;
    private EditText etPassword;
    private TextView tvSetupMessage;
    private String pendingSetupMessage;
    private static final int TAB_RECORDS = 0;
    private static final int TAB_MOVIES = 1;
    private static final int TAB_TV = 2;
    private static final int TAB_VARIETY = 3;
    private static final int TAB_BANGUMI = 4;

    private GridView gvContent;
    private TextView tvEmpty;
    private TextView[] tabButtons;
    private TextView tvSectionTitle;
    private TextView tvSectionCount;
    private TextView tvSectionTip;
    private ViewOutlineProvider posterClipProvider;
    private int activeTab = TAB_RECORDS;
    private PosterGridAdapter gridAdapter;
    private final List<GridEntry> gridItems = new ArrayList<GridEntry>();

    private final List<WatchRecord> records = new ArrayList<WatchRecord>();
    private HomeRepository.Page homePage;
    private String appliedThemeId;
    private float posterRadiusPx;
    private boolean otaChecked = false;
    private boolean loadingRecords = false;
    private boolean loadingHome = false;
    /** 会话代次：切换账号/登录/退出时递增，旧会话的异步结果一律丢弃，避免串号与旧海报残留 */
    private int sessionGeneration = 0;
    private final Handler main = new Handler(Looper.getMainLooper());

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        AppLog.init(this, ApiClient.versionName(this));
        client = new ApiClient(this);
                setContentView(R.layout.activity_main);
        LiquidBackdropDrawable.apply(findViewById(R.id.root_main));
        UiInsets.apply(this, findViewById(R.id.root_main));

        setupPanel = findViewById(R.id.setup_panel);
        mainPanel = findViewById(R.id.main_panel);
        etUsername = (EditText) findViewById(R.id.et_username);
        etPassword = (EditText) findViewById(R.id.et_password);
        tvSetupMessage = (TextView) findViewById(R.id.tv_setup_message);
        gvContent = (GridView) findViewById(R.id.gv_content);
        tvEmpty = (TextView) findViewById(R.id.tv_empty);
        gridAdapter = new PosterGridAdapter();
        gvContent.setAdapter(gridAdapter);
        tvSectionTitle = (TextView) findViewById(R.id.tv_section_title);
        tvSectionCount = (TextView) findViewById(R.id.tv_section_count);
        tvSectionTip = (TextView) findViewById(R.id.tv_section_tip);
        tabButtons = new TextView[] {
                (TextView) findViewById(R.id.tab_records),
                (TextView) findViewById(R.id.tab_movies),
                (TextView) findViewById(R.id.tab_tv),
                (TextView) findViewById(R.id.tab_variety),
                (TextView) findViewById(R.id.tab_bangumi)
        };
        GlyphView brandGlyph = (GlyphView) findViewById(R.id.brand_glyph);
        brandGlyph.setIcon(GlyphView.ICON_PLAY);
        GlyphView searchIcon = (GlyphView) findViewById(R.id.iv_search_icon);
        searchIcon.setIcon(GlyphView.ICON_SEARCH);
        GlyphView settingsBtn = (GlyphView) findViewById(R.id.btn_settings);
        settingsBtn.setIcon(GlyphView.ICON_GEAR);
        GlyphView usersBtn = (GlyphView) findViewById(R.id.btn_users);
        usersBtn.setIcon(GlyphView.ICON_USER);
        applyThemeChrome();
        brandGlyph.setIconColor(ThemeManager.inkOnAccent(this));
        searchIcon.setIconColor(ThemeManager.textMuted(this));
        settingsBtn.setIconColor(ThemeManager.textPrimary(this));
        usersBtn.setIconColor(ThemeManager.textPrimary(this));
        final float posterRadius = posterRadiusPx;
        posterClipProvider = new ViewOutlineProvider() {
            @Override
            public void getOutline(View view, Outline outline) {
                outline.setRoundRect(0, 0, view.getWidth(), view.getHeight(), posterRadius);
            }
        };
        for (int i = 0; i < tabButtons.length; i++) {
            final int index = i;
            tabButtons[i].setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    selectTab(index);
                }
            });
        }

        etUsername.setText(client.getSavedUsername());

        findViewById(R.id.btn_login).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                doLogin();
            }
        });
        findViewById(R.id.btn_search_box).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(MainActivity.this, SearchActivity.class)
                        .putExtra("auto_focus", true));
                overridePendingTransition(R.anim.page_in, R.anim.page_out);
            }
        });
        findViewById(R.id.btn_settings).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivityForResult(new Intent(MainActivity.this, SettingsActivity.class), REQ_SETTINGS);
                overridePendingTransition(R.anim.page_in, R.anim.page_out);
            }
        });
        findViewById(R.id.btn_users).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                AccountManager.showDialog(MainActivity.this, client, new AccountManager.Listener() {
                    @Override
                    public void onAccountSwitched(String username) {
                        AppLog.i("Session", "账号切换完成 -> " + username);
                        if (client.hasSession()) {
                            // 切换账号：清空上一账号的内存记录并递增会话代次，公共缓存继续复用
                            beginSessionChange();
                            showMain();
                            renderActiveTab();
                            refreshAll(true);
                        }
                    }
                });
            }
        });

        PosterStore.trimAsync(this, MobileSettings.posterCacheMaxBytes(this));
        // 公共首页数据（热门电影/剧集/综艺/新番）同一份数据所有账号共用：先读本地固化快照秒开
        homePage = HomeRepository.loadLocal(this);
        AppLog.i("Main", "onCreate user=" + client.getSavedUsername() + " session=" + client.hasSession()
                + " 本地首页快照=" + pageSummary(homePage));
        if (homePage != null) {
            // 冷启动先从快照提前预热公共海报，等用户切到热门栏目时尽量直接磁盘命中
            prefetchHomePosters(homePage);
        }

        if (client.hasSession()) {
            showMain();
            refreshAll(true);
            checkUpdate(false);
            otaChecked = true;
        } else {
            showSetup("请先登录 GYTV 服务器");
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == REQ_SETTINGS && resultCode == RESULT_OK && data != null) {
            String message = data.getStringExtra("logout_message");
            if (message != null && message.length() > 0) {
                pendingSetupMessage = message;
            }
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (appliedThemeId != null && !appliedThemeId.equals(ThemeManager.id(this))) {
            AppLog.i("Theme", "主题切换 " + appliedThemeId + " -> " + ThemeManager.id(this) + "，重建首页");
            recreate();
            return;
        }
        AppLog.i("Main", "onResume session=" + client.hasSession() + " mainVisible="
                + (mainPanel != null && mainPanel.getVisibility() == View.VISIBLE) + " tab=" + tabName(activeTab));
        UpdateManager.retryPendingInstall(this);
        if (!client.hasSession()) {
            if (mainPanel.getVisibility() == View.VISIBLE || pendingSetupMessage != null) {
                beginSessionChange();
                showSetup(pendingSetupMessage != null ? pendingSetupMessage : "请登录 GYTV 服务器");
            }
            pendingSetupMessage = null;
        } else if (mainPanel.getVisibility() == View.VISIBLE) {
            refreshAll(true);
        }
        if (!otaChecked) {
            checkUpdate(false);
            otaChecked = true;
        }
    }

    @Override
    protected void onDestroy() {
        AppLog.i("Main", "onDestroy finishing=" + isFinishing()
                + " changingConfigurations=" + isChangingConfigurations());
        super.onDestroy();
    }

    private int dp(int value) {
        return (int) (value * getResources().getDisplayMetrics().density + 0.5f);
    }

    private void showSetup(String message) {
        setupPanel.setVisibility(View.VISIBLE);
        mainPanel.setVisibility(View.GONE);
        UiAnim.fadeInUp(setupPanel, 0L);
        tvSetupMessage.setText(message);
        etUsername.setText(client.getSavedUsername().length() > 0 ? client.getSavedUsername() : etUsername.getText().toString());
        etPassword.setText("");
        if (etUsername.getText().length() > 0) {
            etPassword.requestFocus();
        } else {
            etUsername.requestFocus();
        }
    }

    private void showMain() {
        setupPanel.setVisibility(View.GONE);
        mainPanel.setVisibility(View.VISIBLE);
        UiAnim.fadeIn(mainPanel, 0L, 240L);
    }

    private void doLogin() {
        // 登录地址固定为云端主服务器，登录页不再展示服务器地址输入框
        final String server = ApiClient.DEFAULT_SERVER;
        final String username = etUsername.getText().toString().trim();
        final String password = etPassword.getText().toString();
        if (username.length() == 0) {
            tvSetupMessage.setText("请填写用户名");
            return;
        }
        if (password.length() == 0) {
            tvSetupMessage.setText("请填写密码");
            return;
        }
        client.configure(server, username);
        tvSetupMessage.setText("正在登录…");
        new Thread(new Runnable() {
            @Override
            public void run() {
                try {
                    client.login(username, password);
                    AppLog.i("Session", "登录成功 user=" + username);
                    runOnUiThread(new Runnable() {
                        @Override
                        public void run() {
                            AccountManager.addOrUpdate(MainActivity.this, username, password);
                            beginSessionChange();
                            showMain();
                            renderActiveTab();
                            refreshAll(false);
                            checkUpdate(false);
                            otaChecked = true;
                        }
                    });
                } catch (final Exception e) {
                    AppLog.w("Session", "登录失败 user=" + username + ": " + ApiClient.describeError(e, "网络错误"));
                    runOnUiThread(new Runnable() {
                        @Override
                        public void run() {
                            tvSetupMessage.setText("登录失败：" + ApiClient.describeError(e, "网络错误"));
                        }
                    });
                }
            }
        }).start();
    }

    private void refreshAll(final boolean silent) {
        loadRecords(silent);
        loadHome(silent);
    }

    /**
     * 会话变化（登录 / 切换账号 / 退出 / 登录过期）：
     *  - 递增代次，让上一账号仍在进行的异步请求结果全部失效
     *  - 重置加载标记与内存观看记录，避免 loading 卡住新账号刷新
     *  - 公共首页数据从本地快照恢复（所有账号共用），最近播放海报按新账号自己的目录读取
     */
    private void beginSessionChange() {
        AppLog.i("Session", "会话重置 -> user=" + client.getSavedUsername() + " gen=" + (sessionGeneration + 1));
        sessionGeneration++;
        loadingRecords = false;
        loadingHome = false;
        records.clear();
        homePage = HomeRepository.loadLocal(this);
    }

    private static String pageSummary(HomeRepository.Page page) {
        if (page == null) {
            return "无";
        }
        return "电影" + page.hotMovies.size() + "/剧集" + page.hotTvShows.size()
                + "/综艺" + page.hotVarietyShows.size() + "/新番" + page.bangumiToday.size();
    }

    private static String tabName(int tab) {
        switch (tab) {
            case TAB_MOVIES:
                return "热门电影";
            case TAB_TV:
                return "热门剧集";
            case TAB_VARIETY:
                return "热门综艺";
            case TAB_BANGUMI:
                return "今日新番";
            default:
                return "最近播放";
        }
    }

    private void handleAuthExpired(Exception e) {
        if (e instanceof ApiClient.ApiException && ((ApiClient.ApiException) e).code == 401) {
            client.clearSession();
            beginSessionChange();
            showSetup("登录已过期，请重新登录");
            return;
        }
    }

    // ==================== 最近观看 ====================

    private void loadRecords(final boolean silent) {
        if (!client.hasSession() || loadingRecords) {
            return;
        }
        loadingRecords = true;
        final int seq = sessionGeneration;
        final long startAt = System.currentTimeMillis();
        new Thread(new Runnable() {
            @Override
            public void run() {
                try {
                    final JSONObject root = client.getJson("/api/playrecords");
                    final List<WatchRecord> parsed = WatchRecord.parseAll(root);
                    AppLog.i("Home", "观看记录 " + parsed.size() + " 条 "
                            + (System.currentTimeMillis() - startAt) + "ms");
                    runOnUiThread(new Runnable() {
                        @Override
                        public void run() {
                            if (seq != sessionGeneration) {
                                return;
                            }
                            loadingRecords = false;
                            records.clear();
                            records.addAll(parsed);
                            if (activeTab == TAB_RECORDS) {
                                renderActiveTab();
                            }
                            prefetchRecordPosters();
                        }
                    });
                } catch (final Exception e) {
                    AppLog.w("Home", "加载观看记录失败 "
                            + (System.currentTimeMillis() - startAt) + "ms: "
                            + ApiClient.describeError(e, "网络错误"));
                    runOnUiThread(new Runnable() {
                        @Override
                        public void run() {
                            if (seq != sessionGeneration) {
                                return;
                            }
                            loadingRecords = false;
                            handleAuthExpired(e);
                            if (!silent) {
                                Toast.makeText(MainActivity.this, "加载观看记录失败：" + ApiClient.describeError(e, "网络错误"), Toast.LENGTH_SHORT).show();
                            }
                        }
                    });
                }
            }
        }).start();
    }

    private void prefetchRecordPosters() {
        List<String> urls = new ArrayList<String>();
        for (int i = 0; i < records.size() && i < 24; i++) {
            WatchRecord r = records.get(i);
            String cover = r.preferredCover();
            if (cover != null && cover.length() > 0) {
                urls.add(cover);
            }
        }
        if (!urls.isEmpty()) {
            // 最近播放海报按当前账号固化到各自本地目录
            AppLog.i("Home", "预热最近播放海报 " + urls.size() + " 张 user=" + client.getSavedUsername());
            PosterStore.prefetchUserRecords(getApplicationContext(), client,
                    client.getSavedUsername(), urls, 16);
        }
    }

    /** 公共首页（电影/剧集/综艺/新番）海报后台预热固化到公共目录，切换账号/标签直接读本地。 */
    private void prefetchHomePosters(HomeRepository.Page page) {
        if (page == null) {
            return;
        }
        List<String> urls = new ArrayList<String>();
        collectPosterUrls(page.hotMovies, urls);
        collectPosterUrls(page.hotTvShows, urls);
        collectPosterUrls(page.hotVarietyShows, urls);
        collectPosterUrls(page.bangumiToday, urls);
        if (!urls.isEmpty()) {
            AppLog.i("Home", "预热首页海报 " + urls.size() + " 张");
            PosterStore.prefetchRecent(getApplicationContext(), client, urls, 30);
        }
    }

    private static void collectPosterUrls(List<HomeRepository.Item> list, List<String> out) {
        if (list == null) {
            return;
        }
        for (int i = 0; i < list.size(); i++) {
            HomeRepository.Item item = list.get(i);
            String poster = item.bestPoster();
            if (poster != null && poster.length() > 0) {
                out.add(poster);
            }
        }
    }

    // ==================== 分类内容网格 ====================

    private static final class GridEntry {
        String title = "";
        String meta = "";
        String poster = "";
        /** 服务端海报加载失败时回退的原始 cover */
        String fallbackPoster = "";
        String rate = "";
        int progress = -1;
        WatchRecord record;
        HomeRepository.Item item;
    }

    private void selectTab(int index) {
        if (index < 0 || index >= tabButtons.length) {
            return;
        }
        activeTab = index;
        AppLog.i("Main", "切换栏目 -> " + tabName(index));
        for (int i = 0; i < tabButtons.length; i++) {
            boolean selected = i == index;
            tabButtons[i].setSelected(selected);
            ThemeManager.styleTab(this, tabButtons[i], selected);
        }
        if (index != TAB_RECORDS) {
            if (homePage == null) {
                // 本地固化的公共数据快照优先，缺失才向服务器请求
                homePage = HomeRepository.loadLocal(this);
            }
            if (homePage == null && !loadingHome) {
                loadHome(true);
            }
        }
        renderActiveTab();
        final TextView selected = tabButtons[index];
        selected.animate().scaleX(1.06f).scaleY(1.06f).setDuration(110).withEndAction(new Runnable() {
            @Override
            public void run() {
                selected.animate().scaleX(1f).scaleY(1f).setDuration(140).start();
            }
        }).start();
        UiAnim.fadeIn(gvContent, 0L, 220L);
    }

    private void renderActiveTab() {
        if (gvContent == null || gridAdapter == null) {
            return;
        }
        gridItems.clear();
        if (activeTab == TAB_RECORDS) {
            for (int i = 0; i < records.size() && i < 60; i++) {
                WatchRecord r = records.get(i);
                GridEntry entry = new GridEntry();
                entry.title = r.title == null ? "" : r.title;
                StringBuilder meta = new StringBuilder();
                meta.append("第 ").append(r.index).append(" 集");
                if (r.totalEpisodes > 1) {
                    meta.append(" / 共 ").append(r.totalEpisodes).append(" 集");
                }
                int percent = -1;
                if (r.totalTime > 0) {
                    percent = (int) Math.min(100, r.playTime * 100 / Math.max(1, r.totalTime));
                    meta.append(" · ").append(percent).append("%");
                }
                if (r.sourceName != null && r.sourceName.length() > 0) {
                    meta.append(" · ").append(r.sourceName);
                }
                entry.meta = meta.toString();
                entry.poster = r.preferredCover();
                entry.fallbackPoster = r.cover;
                entry.record = r;
                entry.progress = percent;
                gridItems.add(entry);
            }
            showEmpty(gridItems.isEmpty(), getString(R.string.tip_no_records));
        } else {
            List<HomeRepository.Item> list = null;
            if (homePage != null) {
                if (activeTab == TAB_MOVIES) {
                    list = homePage.hotMovies;
                } else if (activeTab == TAB_TV) {
                    list = homePage.hotTvShows;
                } else if (activeTab == TAB_VARIETY) {
                    list = homePage.hotVarietyShows;
                } else if (activeTab == TAB_BANGUMI) {
                    list = homePage.bangumiToday;
                }
            }
            if (list != null) {
                for (int i = 0; i < list.size(); i++) {
                    HomeRepository.Item item = list.get(i);
                    GridEntry entry = new GridEntry();
                    entry.title = item.title == null ? "" : item.title;
                    StringBuilder meta = new StringBuilder();
                    if (item.rate != null && item.rate.length() > 0) {
                        meta.append("★ ").append(item.rate);
                    }
                    if (item.year != null && item.year.length() > 0) {
                        if (meta.length() > 0) {
                            meta.append(" · ");
                        }
                        meta.append(item.year);
                    }
                    entry.meta = meta.toString();
                    entry.poster = item.bestPoster();
                    entry.rate = item.rate == null ? "" : item.rate;
                    entry.item = item;
                    gridItems.add(entry);
                }
            }
            String tip = (homePage == null && loadingHome) ? "正在加载…" : "暂无数据";
            showEmpty(gridItems.isEmpty(), tip);
        }
        updateSectionHeader();
        AppLog.i("Main", "渲染栏目 " + tabName(activeTab) + " " + gridItems.size() + " 项");
        gridAdapter.notifyDataSetChanged();
    }

    /** 栏目标题行：栏目名 + 数量徽标 + 右侧提示语 */
    private void updateSectionHeader() {
        String title;
        String tip;
        switch (activeTab) {
            case TAB_MOVIES:
                title = getString(R.string.title_hot_movies);
                tip = "高分佳片 · 每日更新";
                break;
            case TAB_TV:
                title = getString(R.string.title_hot_tv);
                tip = "热播好剧 · 一次看爽";
                break;
            case TAB_VARIETY:
                title = getString(R.string.title_hot_variety);
                tip = "下饭综艺 · 实时热播";
                break;
            case TAB_BANGUMI:
                title = getString(R.string.title_bangumi);
                tip = "新番速递 · 追番不迷路";
                break;
            default:
                title = getString(R.string.title_recent_play);
                tip = "长按海报可删除记录";
                break;
        }
        if (tvSectionTitle != null) {
            tvSectionTitle.setText(title);
        }
        if (tvSectionTip != null) {
            tvSectionTip.setText(tip);
        }
        if (tvSectionCount != null) {
            int count = gridItems.size();
            if (count > 0) {
                tvSectionCount.setText(count + (activeTab == TAB_RECORDS ? " 条" : " 部"));
                tvSectionCount.setVisibility(View.VISIBLE);
            } else {
                tvSectionCount.setVisibility(View.GONE);
            }
        }
    }

    private void showEmpty(boolean empty, String text) {
        if (tvEmpty != null) {
            tvEmpty.setText(text);
            tvEmpty.setVisibility(empty ? View.VISIBLE : View.GONE);
        }
        if (gvContent != null) {
            gvContent.setVisibility(empty ? View.GONE : View.VISIBLE);
        }
    }

    /** V1.5.25：按当前主题（深空极简 / 暖金杂志 / 流光玻璃）套用主界面视觉 */
    private void applyThemeChrome() {
        appliedThemeId = ThemeManager.id(this);
        boolean isB = ThemeManager.isB(this);
        ThemeManager.applyBackground(this, findViewById(R.id.root_main));
        posterRadiusPx = ThemeManager.cardRadiusDp(this) * getResources().getDisplayMetrics().density + 1f;

        View brandBox = (View) findViewById(R.id.brand_glyph).getParent();
        if (brandBox != null) {
            brandBox.setBackground(ThemeManager.brandMarkBackground(this));
        }
        TextView brandName = (TextView) findViewById(R.id.tv_brand_name);
        if (brandName != null) {
            brandName.setTextColor(ThemeManager.textPrimary(this));
            brandName.setTypeface(ThemeManager.titleTypeface(this, true));
            brandName.setLetterSpacing(isB ? 0.10f : 0.02f);
        }

        ThemeManager.applySearchBox(this, findViewById(R.id.btn_search_box));
        TextView searchHint = (TextView) findViewById(R.id.tv_search_hint);
        if (searchHint != null) {
            searchHint.setTextColor(ThemeManager.textMuted(this));
        }
        ThemeManager.applyIconButton(this, findViewById(R.id.btn_settings));
        ThemeManager.applyIconButton(this, findViewById(R.id.btn_users));

        for (int i = 0; i < tabButtons.length; i++) {
            tabButtons[i].setSelected(i == activeTab);
            ThemeManager.styleTab(this, tabButtons[i], i == activeTab);
        }

        View sectionAccent = findViewById(R.id.section_accent);
        if (sectionAccent != null) {
            sectionAccent.setBackgroundColor(ThemeManager.accent(this));
        }
        if (tvSectionTitle != null) {
            tvSectionTitle.setTextColor(ThemeManager.textPrimary(this));
            tvSectionTitle.setTypeface(ThemeManager.titleTypeface(this, true));
        }
        if (tvSectionCount != null) {
            tvSectionCount.setTextColor(ThemeManager.accent(this));
            if (ThemeManager.isA(this)) {
                tvSectionCount.setBackground(ThemeManager.shape(this, 0x1A3FE0A0, 8f, 0f, 0));
            } else if (ThemeManager.isB(this)) {
                tvSectionCount.setBackground(ThemeManager.shape(this, 0x1FD9A441, 2f, 1f, 0x4DD9A441));
            } else {
                tvSectionCount.setBackgroundResource(R.drawable.section_count_bg);
            }
        }
        if (tvSectionTip != null) {
            tvSectionTip.setTextColor(ThemeManager.textMuted(this));
        }
        if (tvEmpty != null) {
            tvEmpty.setTextColor(ThemeManager.textMuted(this));
        }

        if (setupPanel != null) {
            ThemeManager.applyCard(this, setupPanel, true);
        }
        TextView loginTitle = (TextView) findViewById(R.id.tv_login_title);
        if (loginTitle != null) {
            loginTitle.setTextColor(ThemeManager.textPrimary(this));
            loginTitle.setTypeface(ThemeManager.titleTypeface(this, true));
        }
        View loginBtn = findViewById(R.id.btn_login);
        if (loginBtn != null) {
            ThemeManager.applyPrimaryButton(this, loginBtn);
            if (loginBtn instanceof TextView) {
                ((TextView) loginBtn).setTextColor(ThemeManager.inkOnAccent(this));
            }
        }
        if (gvContent != null) {
            gvContent.setClipChildren(false);
            gvContent.setClipToPadding(false);
        }
    }

    private class PosterGridAdapter extends BaseAdapter {
        @Override
        public int getCount() {
            return gridItems.size();
        }

        @Override
        public Object getItem(int position) {
            return gridItems.get(position);
        }

        @Override
        public long getItemId(int position) {
            return position;
        }

        @Override
        public View getView(int position, View convertView, ViewGroup parent) {
            View card = convertView;
            if (card == null) {
                card = LayoutInflater.from(MainActivity.this).inflate(R.layout.item_poster, parent, false);
                LiquidGlass.apply(card, 16f, LiquidGlassDrawable.STYLE_GLASS, 4f, false);
            }
            final GridEntry entry = gridItems.get(position);
            TextView tvTitle = (TextView) card.findViewById(R.id.tv_poster_title);
            TextView tvMeta = (TextView) card.findViewById(R.id.tv_poster_meta);
            ImageView ivPoster = (ImageView) card.findViewById(R.id.iv_poster);
            tvTitle.setText(entry.title);
            tvMeta.setText(entry.meta);
            if (posterClipProvider != null) {
                // 圆角裁剪加在整张卡片上；卡片内缩 6dp 留边，海报四角完整落在圆角内不被裁切
                card.setClipToOutline(true);
                card.setOutlineProvider(posterClipProvider);
            }
            View posterBox = card.findViewById(R.id.poster_box);
            int gridWidth = gvContent != null && gvContent.getWidth() > 0
                    ? gvContent.getWidth()
                    : getResources().getDisplayMetrics().widthPixels - dp(24);
            int colWidth = Math.max(dp(80), (gridWidth - dp(16)) / 3);
            int posterWidth = Math.max(dp(60), colWidth - dp(12));
            int posterHeight = Math.round(posterWidth * 1.5f);
            ViewGroup.LayoutParams boxLp = posterBox.getLayoutParams();
            if (boxLp != null && boxLp.height != posterHeight) {
                boxLp.height = posterHeight;
                posterBox.setLayoutParams(boxLp);
            }
            TextView tvRate = (TextView) card.findViewById(R.id.tv_poster_rate);
            if (entry.rate != null && entry.rate.length() > 0) {
                tvRate.setText("★ " + entry.rate);
                tvRate.setVisibility(View.VISIBLE);
            } else {
                tvRate.setVisibility(View.GONE);
            }
            View progressTrack = card.findViewById(R.id.poster_progress_track);
            View progressFill = card.findViewById(R.id.poster_progress_fill);
            View progressRest = card.findViewById(R.id.poster_progress_rest);
            ThemeManager.applyPosterCard(MainActivity.this, card, posterBox, tvTitle, tvMeta, tvRate,
                    progressFill, progressTrack);
            if (entry.progress >= 0) {
                progressTrack.setVisibility(View.VISIBLE);
                int percent = Math.max(0, Math.min(100, entry.progress));
                LinearLayout.LayoutParams fillLp = (LinearLayout.LayoutParams) progressFill.getLayoutParams();
                fillLp.weight = percent;
                progressFill.setLayoutParams(fillLp);
                LinearLayout.LayoutParams restLp = (LinearLayout.LayoutParams) progressRest.getLayoutParams();
                restLp.weight = 100 - percent;
                progressRest.setLayoutParams(restLp);
            } else {
                progressTrack.setVisibility(View.GONE);
            }
            // 最近播放海报按当前账号读取本地固化目录；公共海报共用公共目录
            PosterLoader.load(MainActivity.this, client, client.getSavedUsername(),
                    entry.poster, entry.fallbackPoster, ivPoster, posterWidth, posterHeight);
            UiAnim.pressScale(card);
            card.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    // 最近播放：直接进入横屏播放页；热门海报：先进入影片详细介绍页（详情页再进入播放）
                    if (entry.record != null) {
                        openRecord(entry.record);
                    } else if (entry.item != null) {
                        openProgram(entry.item);
                    }
                }
            });
            card.setOnLongClickListener(new View.OnLongClickListener() {
                @Override
                public boolean onLongClick(View v) {
                    // 最近播放海报长按弹出删除观看记录确认框
                    if (entry.record != null) {
                        confirmDeleteRecord(entry.record);
                        return true;
                    }
                    return false;
                }
            });
            return card;
        }
    }

    // ==================== 首页热门 ====================

    private void loadHome(final boolean silent) {
        if (!client.hasSession() || loadingHome) {
            return;
        }
        loadingHome = true;
        final int seq = sessionGeneration;
        final long startAt = System.currentTimeMillis();
        new Thread(new Runnable() {
            @Override
            public void run() {
                try {
                    final HomeRepository.Page page = HomeRepository.fetch(MainActivity.this, client, 20);
                    AppLog.i("Home", "首页刷新成功 " + (System.currentTimeMillis() - startAt) + "ms "
                            + pageSummary(page));
                    runOnUiThread(new Runnable() {
                        @Override
                        public void run() {
                            if (seq != sessionGeneration) {
                                return;
                            }
                            loadingHome = false;
                            homePage = page;
                            if (activeTab != TAB_RECORDS) {
                                renderActiveTab();
                            }
                            prefetchHomePosters(page);
                        }
                    });
                } catch (final Exception e) {
                    AppLog.w("Home", "首页刷新失败 " + (System.currentTimeMillis() - startAt) + "ms: "
                            + ApiClient.describeError(e, "网络错误"));
                    runOnUiThread(new Runnable() {
                        @Override
                        public void run() {
                            if (seq != sessionGeneration) {
                                return;
                            }
                            loadingHome = false;
                            handleAuthExpired(e);
                            if (activeTab != TAB_RECORDS) {
                                renderActiveTab();
                            }
                            if (!silent) {
                                Toast.makeText(MainActivity.this, "加载首页热门失败：" + ApiClient.describeError(e, "网络错误"), Toast.LENGTH_SHORT).show();
                            }
                        }
                    });
                }
            }
        }).start();
    }

    private void openProgram(HomeRepository.Item item) {
        Intent intent = new Intent(this, DetailActivity.class);
        intent.putExtra("title", item.title);
        intent.putExtra("year", item.year);
        intent.putExtra("douban_id", item.fromDouban ? item.id : "");
        intent.putExtra("poster", item.bestPoster());
        startActivity(intent);
        overridePendingTransition(R.anim.page_in, R.anim.page_out);
    }

    // ==================== 更新 / 账号切换 / 播放 ====================

    private void checkUpdate(final boolean interactive) {
        final String current = ApiClient.versionName(this);
        UpdateManager.check(client, current, new UpdateManager.CheckCallback() {
            @Override
            public void onResult(final UpdateManager.UpdateInfo info, final String latestVersion) {
                runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        if (isFinishing()) {
                            return;
                        }
                        if (info != null) {
                            UpdateManager.showUpdateDialog(MainActivity.this, client, info);
                        } else if (interactive) {
                            Toast.makeText(MainActivity.this,
                                    latestVersion.length() == 0 ? "服务器上还没有手机端安装包"
                                            : "当前已是最新版本 " + latestVersion,
                                    Toast.LENGTH_LONG).show();
                        }
                    }
                });
            }

            @Override
            public void onError(final String message) {
                if (interactive) {
                    runOnUiThread(new Runnable() {
                        @Override
                        public void run() {
                            Toast.makeText(MainActivity.this, "检查更新失败：" + message, Toast.LENGTH_LONG).show();
                        }
                    });
                }
            }
        });
    }

    // ==================== 删除观看记录（长按海报） ====================

    /** 长按最近播放海报：弹出深色确认框，确认后调用 DELETE /api/playrecords?key= 删除记录。 */
    private void confirmDeleteRecord(final WatchRecord record) {
        if (record == null || record.key == null || record.key.length() == 0 || isFinishing()) {
            return;
        }
        View content = getLayoutInflater().inflate(R.layout.dialog_account_confirm, null, false);
        final Dialog dialog = new Dialog(this, R.style.AppDialog);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.setContentView(content);
        dialog.setCanceledOnTouchOutside(true);
        ((TextView) content.findViewById(R.id.tv_confirm_title)).setText("删除观看记录");
        ((TextView) content.findViewById(R.id.tv_confirm_message)).setText(
                "确定删除《" + record.title + "》的观看记录吗？\n\n删除后该片将从「最近播放」中移除，无法恢复。");
        ((TextView) content.findViewById(R.id.btn_confirm_ok)).setText("删除");
        View cancel = content.findViewById(R.id.btn_confirm_cancel);
        View ok = content.findViewById(R.id.btn_confirm_ok);
        UiAnim.pressScale(cancel);
        UiAnim.pressScale(ok);
        cancel.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                dialog.dismiss();
            }
        });
        ok.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                dialog.dismiss();
                deleteRecord(record);
            }
        });
        dialog.show();
        Window window = dialog.getWindow();
        if (window != null) {
            window.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            window.setLayout(WindowManager.LayoutParams.MATCH_PARENT, WindowManager.LayoutParams.WRAP_CONTENT);
            window.setGravity(Gravity.CENTER);
            WindowManager.LayoutParams lp = window.getAttributes();
            lp.dimAmount = 0.68f;
            window.setAttributes(lp);
            window.addFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND);
        }
        View card = content;
        if (content instanceof ViewGroup && ((ViewGroup) content).getChildCount() > 0) {
            card = ((ViewGroup) content).getChildAt(0);
        }
        UiAnim.popIn(card);
    }

    private void deleteRecord(final WatchRecord record) {
        final String key = record.key;
        new Thread(new Runnable() {
            @Override
            public void run() {
                try {
                    client.deleteJson("/api/playrecords?key=" + ApiClient.enc(key));
                    runOnUiThread(new Runnable() {
                        @Override
                        public void run() {
                            for (int i = records.size() - 1; i >= 0; i--) {
                                WatchRecord r = records.get(i);
                                if (key.equals(r.key)) {
                                    records.remove(i);
                                }
                            }
                            if (activeTab == TAB_RECORDS) {
                                renderActiveTab();
                            }
                            Toast.makeText(MainActivity.this, "已删除观看记录", Toast.LENGTH_SHORT).show();
                        }
                    });
                } catch (final Exception e) {
                    runOnUiThread(new Runnable() {
                        @Override
                        public void run() {
                            handleAuthExpired(e);
                            Toast.makeText(MainActivity.this,
                                    "删除失败：" + ApiClient.describeError(e, "网络错误"),
                                    Toast.LENGTH_SHORT).show();
                        }
                    });
                }
            }
        }).start();
    }

    private void openRecord(WatchRecord record) {
        Intent intent = new Intent(this, PlayerActivity.class);
        intent.putExtra("source", record.source);
        intent.putExtra("id", record.id);
        intent.putExtra("title", record.title);
        intent.putExtra("year", record.year);
        intent.putExtra("episode_index", record.index);
        intent.putExtra("play_time", record.playTime);
        intent.putExtra("search_title", record.searchTitle);
        intent.putExtra("prefer_route", true);
        startActivity(intent);
        overridePendingTransition(R.anim.page_in, R.anim.page_out);
    }
}
