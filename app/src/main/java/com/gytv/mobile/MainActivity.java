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
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import org.json.JSONObject;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

/**
 * GYTV Android 手机 客户端 V1.3.5（V 前缀版本线 / 固定发布签名）
 *  - 首页（V1.5.29/V1.5.30）：Hero 轮播可左右滑手动翻页（V1.5.30 重写触摸分发，修复滑动迟钝）；下方「热门电影 / 热门剧集 / 热门综艺」各 2 行横滑海报（无动漫）；
 *    底部导航 首页 / 电影 / 剧集 / 综艺，电影/剧集/综艺及最近播放仍以三列海报墙展示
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
    private static final int TAB_HOME = 0;
    private static final int TAB_MOVIES = 1;
    private static final int TAB_TV = 2;
    private static final int TAB_VARIETY = 3;
    private static final int TAB_RECORDS = 4;

    private ScrollView svHome;
    private View heroBox;
    private View continueSection;
    private ImageView ivHero;
    private ImageView ivHeroPeekPrev;
    private ImageView ivHeroPeekNext;
    private TextView tvHeroEyebrow;
    private TextView tvHeroTitle;
    private TextView tvHeroMeta;
    private TextView tvHeroDesc;
    private TextView tvHeroPlay;
    private TextView tvHeroDetail;
    private View heroInfo;
    private LinearLayout llHeroDots;
    private LinearLayout llContinue;
    private LinearLayout llGrid;
    private LinearLayout llHomeSections;
    private View listSection;
    private TextView tvEmpty;
    private View[] dockItems;
    private GlyphView[] dockIcons;
    private TextView[] dockLabels;
    private View[] dockInds;
    private TextView tvSectionTitle;
    private TextView tvSectionCount;
    private TextView tvSectionTip;
    private TextView tvContinueMore;
    private int activeTab = TAB_HOME;
    private final List<GridEntry> gridItems = new ArrayList<GridEntry>();

    private final List<WatchRecord> records = new ArrayList<WatchRecord>();
    private HomeRepository.Page homePage;
    private boolean otaChecked = false;
    private boolean loadingRecords = false;
    private boolean loadingHome = false;
    /** 会话代次：切换账号/登录/退出时递增，旧会话的异步结果一律丢弃，避免串号与旧海报残留 */
    private int sessionGeneration = 0;
    private final Handler main = new Handler(Looper.getMainLooper());

    /** Hero 轮播：从热播剧集随机抽取若干部，自动切换 */
    private static final long HERO_AUTO_INTERVAL_MS = 5000L;
    private static final int HERO_SLIDE_COUNT = 5;
    private final List<HomeRepository.Item> heroItems = new ArrayList<HomeRepository.Item>();
    private int heroIndex = 0;
    private HomeRepository.Item currentHeroItem;
    private String heroEyebrow = "本周热播 · 热播剧集";
    private String heroSignature = "";
    private String heroPosterUrl = "";
    private final Runnable heroAutoTask = new Runnable() {
        @Override
        public void run() {
            if (heroItems.size() <= 1 || activeTab != TAB_HOME || heroBox == null
                    || heroBox.getVisibility() != View.VISIBLE
                    || (mainPanel != null && mainPanel.getVisibility() != View.VISIBLE)) {
                return;
            }
            showHero(heroIndex + 1, true);
            main.postDelayed(this, HERO_AUTO_INTERVAL_MS);
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        AppLog.init(this, ApiClient.versionName(this));
        client = new ApiClient(this);
                setContentView(R.layout.activity_main);
        UiInsets.apply(this, findViewById(R.id.root_main));

        setupPanel = findViewById(R.id.setup_panel);
        mainPanel = findViewById(R.id.main_panel);
        svHome = (ScrollView) findViewById(R.id.sv_home);
        etUsername = (EditText) findViewById(R.id.et_username);
        etPassword = (EditText) findViewById(R.id.et_password);
        tvSetupMessage = (TextView) findViewById(R.id.tv_setup_message);
        tvEmpty = (TextView) findViewById(R.id.tv_empty);
        tvSectionTitle = (TextView) findViewById(R.id.tv_section_title);
        tvSectionCount = (TextView) findViewById(R.id.tv_section_count);
        tvSectionTip = (TextView) findViewById(R.id.tv_section_tip);
        tvContinueMore = (TextView) findViewById(R.id.tv_continue_more);
        llGrid = (LinearLayout) findViewById(R.id.ll_grid);
        llHomeSections = (LinearLayout) findViewById(R.id.ll_home_sections);
        if (llHomeSections != null) {
            llHomeSections.addOnLayoutChangeListener(new View.OnLayoutChangeListener() {
                private int lastWidth = 0;

                @Override
                public void onLayoutChange(View v, int left, int top, int right, int bottom,
                                           int oldLeft, int oldTop, int oldRight, int oldBottom) {
                    int w = right - left;
                    if (w > 0 && w != lastWidth) {
                        lastWidth = w;
                        if (activeTab == TAB_HOME) {
                            renderHomeSections();
                        }
                    }
                }
            });
        }
        listSection = findViewById(R.id.list_section);
        llContinue = (LinearLayout) findViewById(R.id.ll_continue);
        heroBox = findViewById(R.id.hero_box);
        continueSection = findViewById(R.id.continue_section);
        ivHero = (ImageView) findViewById(R.id.iv_hero);
        ivHeroPeekPrev = (ImageView) findViewById(R.id.iv_hero_peek_prev);
        ivHeroPeekNext = (ImageView) findViewById(R.id.iv_hero_peek_next);
        tvHeroEyebrow = (TextView) findViewById(R.id.tv_hero_eyebrow);
        tvHeroTitle = (TextView) findViewById(R.id.tv_hero_title);
        tvHeroMeta = (TextView) findViewById(R.id.tv_hero_meta);
        tvHeroDesc = (TextView) findViewById(R.id.tv_hero_desc);
        tvHeroPlay = (TextView) findViewById(R.id.btn_hero_play);
        tvHeroDetail = (TextView) findViewById(R.id.btn_hero_detail);
        heroInfo = findViewById(R.id.hero_info);
        llHeroDots = (LinearLayout) findViewById(R.id.ll_hero_dots);
        if (heroBox instanceof HeroSwipeLayout) {
            HeroSwipeLayout heroSwipe = (HeroSwipeLayout) heroBox;
            // 仅当前海报与文案层跟手平移；顶栏、scrim 保持固定，两侧预览层（上一张/下一张）由容器联动
            heroSwipe.setDragViews(ivHero, heroInfo);
            heroSwipe.setPeekViews(ivHeroPeekPrev, ivHeroPeekNext);
            heroSwipe.setFadeView(heroInfo);
            heroSwipe.setOnSwipeListener(new HeroSwipeLayout.OnSwipeListener() {
                @Override
                public void onSwipeLeft() {
                    swipeHero(1);
                }

                @Override
                public void onSwipeRight() {
                    swipeHero(-1);
                }

                @Override
                public void onDragStart() {
                    stopHeroAuto();
                    // 手指按下即对齐当前帧数据（若自动轮播淡入淡出尚未结束，避免拖动时画面与数据不一致）
                    if (heroBox != null && heroBox.getVisibility() == View.VISIBLE
                            && !heroItems.isEmpty()) {
                        showHero(heroIndex, false);
                    }
                }

                @Override
                public void onDragEnd() {
                    startHeroAuto();
                }
            });
        }

        GlyphView brandGlyph = (GlyphView) findViewById(R.id.brand_glyph);
        brandGlyph.setIcon(GlyphView.ICON_PLAY);
        GlyphView loginGlyph = (GlyphView) findViewById(R.id.brand_glyph_login);
        loginGlyph.setIcon(GlyphView.ICON_PLAY);
        GlyphView recordsIcon = (GlyphView) findViewById(R.id.btn_top_records);
        recordsIcon.setIcon(GlyphView.ICON_CLOCK);
        GlyphView searchIcon = (GlyphView) findViewById(R.id.btn_search_box);
        searchIcon.setIcon(GlyphView.ICON_SEARCH);
        GlyphView settingsBtn = (GlyphView) findViewById(R.id.btn_settings);
        settingsBtn.setIcon(GlyphView.ICON_GEAR);
        GlyphView usersBtn = (GlyphView) findViewById(R.id.btn_users);
        usersBtn.setIcon(GlyphView.ICON_USER);

        dockItems = new View[] {
                findViewById(R.id.dock_home), findViewById(R.id.dock_movies),
                findViewById(R.id.dock_tv), findViewById(R.id.dock_variety)
        };
        dockIcons = new GlyphView[] {
                (GlyphView) findViewById(R.id.dock_icon_home), (GlyphView) findViewById(R.id.dock_icon_movies),
                (GlyphView) findViewById(R.id.dock_icon_tv), (GlyphView) findViewById(R.id.dock_icon_variety)
        };
        dockLabels = new TextView[] {
                (TextView) findViewById(R.id.dock_label_home), (TextView) findViewById(R.id.dock_label_movies),
                (TextView) findViewById(R.id.dock_label_tv), (TextView) findViewById(R.id.dock_label_variety)
        };
        dockInds = new View[] {
                findViewById(R.id.dock_ind_home), findViewById(R.id.dock_ind_movies),
                findViewById(R.id.dock_ind_tv), findViewById(R.id.dock_ind_variety)
        };
        int[] dockIconIds = {GlyphView.ICON_HOME, GlyphView.ICON_FILM, GlyphView.ICON_TV,
                GlyphView.ICON_MIC};
        for (int i = 0; i < dockItems.length; i++) {
            dockIcons[i].setIcon(dockIconIds[i]);
            dockInds[i].setBackground(ThemeManager.shape(this, ThemeManager.accent(this), 2f, 0f, 0));
            final int index = i;
            dockItems[i].setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    selectTab(index);
                }
            });
        }
        applyThemeChrome();

        tvHeroPlay.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                openHero();
            }
        });
        tvHeroDetail.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                openHero();
            }
        });
        findViewById(R.id.btn_top_records).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                selectTab(TAB_RECORDS);
            }
        });
        if (tvContinueMore != null) {
            tvContinueMore.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    selectTab(TAB_RECORDS);
                }
            });
        }
        if (tvSectionTip != null) {
            tvSectionTip.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    if (activeTab == TAB_HOME) {
                        selectTab(TAB_MOVIES);
                    }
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
        // 回到首页恢复 Hero 轮播（离开期间已暂停）
        if (mainPanel != null && mainPanel.getVisibility() == View.VISIBLE && activeTab == TAB_HOME) {
            startHeroAuto();
        }
    }

    @Override
    protected void onPause() {
        super.onPause();
        stopHeroAuto();
    }

    @Override
    protected void onDestroy() {
        AppLog.i("Main", "onDestroy finishing=" + isFinishing()
                + " changingConfigurations=" + isChangingConfigurations());
        stopHeroAuto();
        super.onDestroy();
    }

    @Override
    public void onConfigurationChanged(android.content.res.Configuration newConfig) {
        super.onConfigurationChanged(newConfig);
        // 旋转/分屏等尺寸变化（Activity 不重建）：按新宽度重排首页横滑栏目与 Hero
        if (mainPanel != null && mainPanel.getVisibility() == View.VISIBLE && activeTab == TAB_HOME) {
            renderActiveTab();
        }
    }

    private int dp(int value) {
        return (int) (value * getResources().getDisplayMetrics().density + 0.5f);
    }

    private void showSetup(String message) {
        stopHeroAuto();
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
                + "/综艺" + page.hotVarietyShows.size();
    }

    private static String tabName(int tab) {
        switch (tab) {
            case TAB_HOME:
                return "首页";
            case TAB_MOVIES:
                return "热门电影";
            case TAB_TV:
                return "热门剧集";
            case TAB_VARIETY:
                return "热门综艺";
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
                            if (activeTab == TAB_RECORDS || activeTab == TAB_HOME) {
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

    /** 公共首页（电影/剧集/综艺）海报后台预热固化到公共目录，切换账号/标签直接读本地。 */
    private void prefetchHomePosters(HomeRepository.Page page) {
        if (page == null) {
            return;
        }
        List<String> urls = new ArrayList<String>();
        collectPosterUrls(page.hotMovies, urls);
        collectPosterUrls(page.hotTvShows, urls);
        collectPosterUrls(page.hotVarietyShows, urls);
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
        /** V1.5.38：右上角标（最近播放记录显示总集数，如「全 32 集」） */
        String badge = "";
        int progress = -1;
        WatchRecord record;
        HomeRepository.Item item;
    }

    private void selectTab(int index) {
        if (index < 0 || index > TAB_RECORDS) {
            return;
        }
        activeTab = index;
        AppLog.i("Main", "切换栏目 -> " + tabName(index));
        updateDock();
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
        if (svHome != null) {
            svHome.post(new Runnable() {
                @Override
                public void run() {
                    svHome.scrollTo(0, 0);
                }
            });
        }
    }

    /** 底部胶囊导航选中态：白色高亮 + 顶部青绿短线 */
    private void updateDock() {
        if (dockItems == null) {
            return;
        }
        for (int i = 0; i < dockItems.length; i++) {
            boolean selected = activeTab == i;
            dockIcons[i].setIconColor(selected ? 0xFFFFFFFF : 0x73FFFFFF);
            dockLabels[i].setTextColor(selected ? 0xFFFFFFFF : 0x73FFFFFF);
            dockLabels[i].setTypeface(null, selected ? Typeface.BOLD : Typeface.NORMAL);
            dockInds[i].setVisibility(selected ? View.VISIBLE : View.INVISIBLE);
        }
    }

    private void renderActiveTab() {
        if (llGrid == null) {
            return;
        }
        gridItems.clear();
        boolean home = activeTab == TAB_HOME;
        heroBox.setVisibility(home ? View.VISIBLE : View.GONE);
        if (!home) {
            stopHeroAuto();
        }
        if (home) {
            renderHero();
            renderContinue();
            if (listSection != null) {
                listSection.setVisibility(View.GONE);
            }
            if (llHomeSections != null) {
                llHomeSections.setVisibility(View.VISIBLE);
            }
            if (tvEmpty != null) {
                tvEmpty.setVisibility(View.GONE);
            }
            renderHomeSections();
            AppLog.i("Main", "渲染栏目 首页 横滑区 3 个 " + (homePage == null ? "无数据"
                    : "电影" + homePage.hotMovies.size() + "/剧集" + homePage.hotTvShows.size()
                    + "/综艺" + homePage.hotVarietyShows.size()));
            return;
        }
        continueSection.setVisibility(View.GONE);
        if (llHomeSections != null) {
            llHomeSections.setVisibility(View.GONE);
        }
        if (listSection != null) {
            listSection.setVisibility(View.VISIBLE);
        }
        if (activeTab == TAB_RECORDS) {
            for (int i = 0; i < records.size() && i < 60; i++) {
                WatchRecord r = records.get(i);
                GridEntry entry = new GridEntry();
                entry.title = r.title == null ? "" : r.title;
                // V1.5.38：角标显示总集数，底部显示看到第几集 + 观看百分比进度
                entry.badge = "全 " + Math.max(1, r.totalEpisodes) + " 集";
                StringBuilder meta = new StringBuilder();
                meta.append("看到第 ").append(Math.max(1, r.index)).append(" 集");
                int percent = -1;
                if (r.totalTime > 0) {
                    percent = (int) Math.min(100, r.playTime * 100L / Math.max(1, r.totalTime));
                    meta.append(" · ").append(percent).append("%");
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
                }
            }
            if (list != null) {
                for (int i = 0; i < list.size(); i++) {
                    gridItems.add(buildGridEntry(list.get(i)));
                }
            }
            String tip = (homePage == null && loadingHome) ? "正在加载…" : "暂无数据";
            showEmpty(gridItems.isEmpty(), tip);
        }
        updateSectionHeader();
        renderGrid();
        AppLog.i("Main", "渲染栏目 " + tabName(activeTab) + " " + gridItems.size() + " 项");
    }

    /** V1.5.29 首页栏目：热门电影 / 热门剧集 / 热门综艺 各 2 行横滑海报（不再展示动漫/今日新番） */
    private void renderHomeSections() {
        if (llHomeSections == null) {
            return;
        }
        if (llHomeSections.getWidth() <= 0) {
            // 等首次布局完成拿到真实可用宽度后再建卡片，避免旋转/配置变化后沿用旧宽度
            llHomeSections.post(new Runnable() {
                @Override
                public void run() {
                    if (activeTab == TAB_HOME && llHomeSections != null) {
                        renderHomeSections();
                    }
                }
            });
            return;
        }
        AppLog.i("Home", "首页横滑栏目宽度=" + llHomeSections.getWidth()
                + " 屏幕宽=" + getResources().getDisplayMetrics().widthPixels);
        llHomeSections.removeAllViews();
        List<HomeRepository.Item> movies = homePage == null ? null : homePage.hotMovies;
        List<HomeRepository.Item> tv = homePage == null ? null : homePage.hotTvShows;
        List<HomeRepository.Item> variety = homePage == null ? null : homePage.hotVarietyShows;
        addHomeSection(R.string.title_hot_movies, movies, TAB_MOVIES);
        addHomeSection(R.string.title_hot_tv, tv, TAB_TV);
        addHomeSection(R.string.title_hot_variety, variety, TAB_VARIETY);
    }

    /** 单个首页栏目：标题 + 共 N 部 + 查看全部 + 两行横滑海报（上下两行各约一半条目；仅 1 条时隐藏第二行） */
    private void addHomeSection(int titleRes, List<HomeRepository.Item> list, final int targetTab) {
        View section = getLayoutInflater().inflate(R.layout.item_home_section, llHomeSections, false);
        TextView title = (TextView) section.findViewById(R.id.tv_home_section_title);
        TextView count = (TextView) section.findViewById(R.id.tv_home_section_count);
        TextView more = (TextView) section.findViewById(R.id.tv_home_section_more);
        LinearLayout row1 = (LinearLayout) section.findViewById(R.id.ll_home_row1);
        LinearLayout row2 = (LinearLayout) section.findViewById(R.id.ll_home_row2);
        View row2Scroll = section.findViewById(R.id.hs_home_row2);
        title.setText(titleRes);
        title.setTextColor(ThemeManager.textPrimary(this));
        title.setTypeface(ThemeManager.titleTypeface(this, true));
        count.setTextColor(ThemeManager.accent(this));
        more.setTextColor(ThemeManager.textMuted(this));
        more.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                selectTab(targetTab);
            }
        });
        List<GridEntry> entries = new ArrayList<GridEntry>();
        if (list != null) {
            for (int i = 0; i < list.size(); i++) {
                entries.add(buildGridEntry(list.get(i)));
            }
        }
        if (entries.isEmpty()) {
            count.setVisibility(View.GONE);
            TextView hint = new TextView(this);
            hint.setText(homePage == null && loadingHome ? "正在加载…" : "暂无数据");
            hint.setTextColor(ThemeManager.textMuted(this));
            hint.setTextSize(12f);
            hint.setPadding(0, dp(4), 0, dp(10));
            row1.addView(hint);
            row2Scroll.setVisibility(View.GONE);
        } else {
            count.setText("共 " + entries.size() + " 部");
            count.setVisibility(View.VISIBLE);
            int widthPx = llHomeSections.getWidth();
            if (widthPx <= 0) {
                widthPx = getResources().getDisplayMetrics().widthPixels;
            }
            int contentW = widthPx - dp(40);
            int cardW = Math.max(dp(72), Math.round(contentW * 0.30f));
            int posterH = Math.round(cardW * 1.72f); // V1.5.37：卡片统一 1.72:1 竖版比例，整墙等高（cover 铺满，不再随原图高低错落）
            int gap = dp(10);
            int mid = (entries.size() + 1) / 2;
            for (int i = 0; i < entries.size(); i++) {
                View card = buildGridCard(entries.get(i), cardW, posterH);
                LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(cardW,
                        LinearLayout.LayoutParams.WRAP_CONTENT);
                lp.rightMargin = gap;
                if (i < mid) {
                    row1.addView(card, lp);
                } else {
                    row2.addView(card, lp);
                }
            }
            if (entries.size() <= 1) {
                row2Scroll.setVisibility(View.GONE);
            }
        }
        section.setPadding(0, 0, 0, dp(4));
        llHomeSections.addView(section);
    }

    private GridEntry buildGridEntry(HomeRepository.Item item) {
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
        return entry;
    }

    /**
     * 首页 Hero：从「热播剧集」随机抽取若干部自动轮播（无剧集时取热门电影）。
     * 每次启动 / 数据变化重新洗牌随机；同一批数据刷新（如从详情返回）保持当前顺序与进度。
     */
    private void renderHero() {
        List<HomeRepository.Item> source = null;
        String eyebrow = "本周热播 · 热播剧集";
        if (homePage != null) {
            if (!homePage.hotTvShows.isEmpty()) {
                source = homePage.hotTvShows;
            } else if (!homePage.hotMovies.isEmpty()) {
                source = homePage.hotMovies;
                eyebrow = "本周热播 · 热门电影";
            }
        }
        if (source == null || source.isEmpty()) {
            stopHeroAuto();
            heroItems.clear();
            heroSignature = "";
            currentHeroItem = null;
            heroBox.setVisibility(View.GONE);
            return;
        }
        heroEyebrow = eyebrow;
        String sig = heroSourceSignature(source, eyebrow);
        if (!sig.equals(heroSignature) || heroItems.isEmpty()) {
            List<HomeRepository.Item> pool = new ArrayList<HomeRepository.Item>();
            for (int i = 0; i < source.size(); i++) {
                HomeRepository.Item item = source.get(i);
                if (item != null && item.title != null && item.title.length() > 0) {
                    pool.add(item);
                }
            }
            if (pool.isEmpty()) {
                stopHeroAuto();
                heroItems.clear();
                heroSignature = "";
                currentHeroItem = null;
                heroBox.setVisibility(View.GONE);
                return;
            }
            Collections.shuffle(pool, new Random());
            heroItems.clear();
            int count = Math.min(HERO_SLIDE_COUNT, pool.size());
            for (int i = 0; i < count; i++) {
                heroItems.add(pool.get(i));
            }
            heroSignature = sig;
            heroIndex = 0;
            AppLog.i("Home", "Hero 随机轮播 " + heroItems.size() + " 部：" + heroTitles());
        } else {
            // 同一批热播剧集（从详情返回 / 定时刷新）：保持当前顺序与进度，仅刷新条目引用
            for (int i = 0; i < heroItems.size(); i++) {
                HomeRepository.Item old = heroItems.get(i);
                for (int j = 0; j < source.size(); j++) {
                    HomeRepository.Item cand = source.get(j);
                    if (cand != null && old.title != null && old.title.equals(cand.title)) {
                        heroItems.set(i, cand);
                        break;
                    }
                }
            }
            if (heroIndex >= heroItems.size()) {
                heroIndex = 0;
            }
        }
        heroBox.setVisibility(View.VISIBLE);
        showHero(heroIndex, false);
        startHeroAuto();
    }

    /** 热播列表成员签名（排序后拼接，忽略顺序差异）：成员不变则不重新洗牌 */
    private static String heroSourceSignature(List<HomeRepository.Item> source, String eyebrow) {
        List<String> names = new ArrayList<String>();
        for (int i = 0; i < source.size(); i++) {
            HomeRepository.Item item = source.get(i);
            if (item != null && item.title != null && item.title.length() > 0) {
                names.add(item.title);
            }
        }
        Collections.sort(names);
        StringBuilder sb = new StringBuilder(eyebrow).append('#');
        for (int i = 0; i < names.size(); i++) {
            sb.append(names.get(i)).append('|');
        }
        return sb.toString();
    }

    private String heroTitles() {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < heroItems.size(); i++) {
            if (i > 0) {
                sb.append("、");
            }
            sb.append(heroItems.get(i).title);
        }
        return sb.toString();
    }

    /** 展示第 index 个 Hero（animate=true 时背景与文案先淡出再淡入） */
    private void showHero(final int index, boolean animate) {
        if (heroItems.isEmpty() || heroBox == null) {
            return;
        }
        int n = heroItems.size();
        heroIndex = ((index % n) + n) % n;
        final HomeRepository.Item item = heroItems.get(heroIndex);
        currentHeroItem = item;
        if (heroBox instanceof HeroSwipeLayout) {
            ((HeroSwipeLayout) heroBox).setPagingEnabled(n > 1);
        }
        updateHeroDots();
        bindHeroPeek();
        if (!animate) {
            if (ivHero != null) {
                ivHero.animate().cancel();
                ivHero.setAlpha(1f);
            }
            if (heroInfo != null) {
                heroInfo.animate().cancel();
                heroInfo.setAlpha(1f);
            }
            bindHeroText(item);
            bindHeroImage(item);
            return;
        }
        if (ivHero != null) {
            ivHero.animate().cancel();
            ivHero.animate().alpha(0f).setDuration(140).withEndAction(new Runnable() {
                @Override
                public void run() {
                    bindHeroImage(item);
                    ivHero.animate().alpha(1f).setDuration(280).start();
                }
            }).start();
        }
        if (heroInfo != null) {
            heroInfo.animate().cancel();
            heroInfo.animate().alpha(0.35f).setDuration(140).withEndAction(new Runnable() {
                @Override
                public void run() {
                    bindHeroText(item);
                    heroInfo.animate().alpha(1f).setDuration(260).start();
                }
            }).start();
        }
    }

    private void bindHeroText(HomeRepository.Item item) {
        if (item == null) {
            return;
        }
        tvHeroEyebrow.setText(heroEyebrow);
        tvHeroTitle.setText(item.title);
        StringBuilder meta = new StringBuilder();
        if (item.rate != null && item.rate.length() > 0) {
            meta.append("★ ").append(item.rate);
        }
        if (item.year != null && item.year.length() > 0) {
            if (meta.length() > 0) {
                meta.append("  ·  ");
            }
            meta.append(item.year);
        }
        tvHeroMeta.setText(meta.toString());
        tvHeroMeta.setVisibility(meta.length() > 0 ? View.VISIBLE : View.GONE);
        tvHeroDesc.setVisibility(View.GONE);
    }

    private void bindHeroImage(HomeRepository.Item item) {
        if (item == null || ivHero == null) {
            return;
        }
        String url = item.bestPoster() == null ? "" : item.bestPoster();
        if (url.equals(heroPosterUrl) && ivHero.getDrawable() != null) {
            return;
        }
        heroPosterUrl = url;
        int w = getResources().getDisplayMetrics().widthPixels;
        PosterLoader.load(MainActivity.this, client, client.getSavedUsername(),
                url, "", ivHero, w, dp(300));
    }

    /** 加载左右相邻页海报（上一张 / 下一张）到预览层，供拖动时与当前页无缝衔接 */
    private void bindHeroPeek() {
        if (ivHeroPeekPrev == null || ivHeroPeekNext == null) {
            return;
        }
        int n = heroItems.size();
        if (n <= 1) {
            ivHeroPeekPrev.setImageDrawable(null);
            ivHeroPeekNext.setImageDrawable(null);
            return;
        }
        HomeRepository.Item prevItem = heroItems.get((heroIndex - 1 + n) % n);
        HomeRepository.Item nextItem = heroItems.get((heroIndex + 1) % n);
        int w = getResources().getDisplayMetrics().widthPixels;
        int h = dp(300);
        String prevUrl = prevItem.bestPoster() == null ? "" : prevItem.bestPoster();
        String nextUrl = nextItem.bestPoster() == null ? "" : nextItem.bestPoster();
        String user = client.getSavedUsername();
        // 与当前海报同尺寸 / 同地址，切页时 PosterLoader 内存缓存可同步命中，避免闪黑
        PosterLoader.load(MainActivity.this, client, user, prevUrl, "", ivHeroPeekPrev, w, h);
        PosterLoader.load(MainActivity.this, client, user, nextUrl, "", ivHeroPeekNext, w, h);
    }

    /** 轮播指示点：当前项白色放大，其余半透明小点 */
    private void updateHeroDots() {
        if (llHeroDots == null) {
            return;
        }
        int n = heroItems.size();
        if (n <= 1) {
            llHeroDots.removeAllViews();
            llHeroDots.setVisibility(View.GONE);
            return;
        }
        llHeroDots.setVisibility(View.VISIBLE);
        if (llHeroDots.getChildCount() != n) {
            llHeroDots.removeAllViews();
            for (int i = 0; i < n; i++) {
                View dot = new View(this);
                LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(dp(5), dp(5));
                lp.leftMargin = dp(5);
                dot.setLayoutParams(lp);
                llHeroDots.addView(dot);
            }
        }
        for (int i = 0; i < n; i++) {
            View dot = llHeroDots.getChildAt(i);
            boolean selected = i == heroIndex;
            int size = dp(selected ? 6 : 5);
            ViewGroup.LayoutParams lp = dot.getLayoutParams();
            if (lp.width != size || lp.height != size) {
                lp.width = size;
                lp.height = size;
                dot.setLayoutParams(lp);
            }
            dot.setBackground(ThemeManager.shape(this, selected ? 0xFFFFFFFF : 0x59FFFFFF,
                    selected ? 3f : 2.5f, 0f, 0));
        }
    }

    private void startHeroAuto() {
        main.removeCallbacks(heroAutoTask);
        if (heroItems.size() <= 1 || activeTab != TAB_HOME || heroBox == null
                || heroBox.getVisibility() != View.VISIBLE
                || (mainPanel != null && mainPanel.getVisibility() != View.VISIBLE)) {
            return;
        }
        main.postDelayed(heroAutoTask, HERO_AUTO_INTERVAL_MS);
    }

    private void stopHeroAuto() {
        main.removeCallbacks(heroAutoTask);
    }

    /**
     * Hero 手动翻页：左滑下一张、右滑上一张（循环），翻页后重置自动轮播计时。
     * V1.5.31：滑动 / 回弹 / 邻页衔接由 HeroSwipeLayout 完成，这里在滑动动画结束时同步切换数据；
     * 新海报与预览层同为内存命中，切页同帧完成不闪旧图；新文案做一次淡入。
     */
    private void swipeHero(int delta) {
        if (heroItems.size() <= 1 || heroBox == null || heroBox.getVisibility() != View.VISIBLE) {
            return;
        }
        showHero(heroIndex + delta, false);
        if (heroInfo != null) {
            heroInfo.animate().cancel();
            heroInfo.setAlpha(0f);
            heroInfo.animate().alpha(1f).setDuration(180).start();
        }
        AppLog.i("Home", "Hero 手动翻页 -> 第 " + (heroIndex + 1) + "/" + heroItems.size()
                + " 部 " + (currentHeroItem != null ? currentHeroItem.title : ""));
        startHeroAuto();
    }

    private void openHero() {
        HomeRepository.Item heroItem = currentHeroItem;
        if (heroItem == null && homePage != null) {
            if (!homePage.hotTvShows.isEmpty()) {
                heroItem = homePage.hotTvShows.get(0);
            } else if (!homePage.hotMovies.isEmpty()) {
                heroItem = homePage.hotMovies.get(0);
            }
        }
        if (heroItem != null) {
            openProgram(heroItem);
        }
    }

    /** 继续观看：最近播放横滑卡（16:9 封面 + 集数角标 + 青绿进度条） */
    private void renderContinue() {
        if (llContinue == null) {
            return;
        }
        llContinue.removeAllViews();
        if (records.isEmpty()) {
            continueSection.setVisibility(View.GONE);
            return;
        }
        continueSection.setVisibility(View.VISIBLE);
        int widthPx = getResources().getDisplayMetrics().widthPixels;
        int cardW = Math.round(widthPx * 0.36f);
        int thumbH = Math.round(cardW * 9f / 16f);
        int max = Math.min(records.size(), 8);
        for (int i = 0; i < max; i++) {
            final WatchRecord r = records.get(i);
            View card = getLayoutInflater().inflate(R.layout.item_continue, llContinue, false);
            ViewGroup.LayoutParams lp = card.getLayoutParams();
            if (lp != null) {
                lp.width = cardW;
                card.setLayoutParams(lp);
            }
            View thumb = card.findViewById(R.id.continue_thumb);
            ViewGroup.LayoutParams tlp = thumb.getLayoutParams();
            if (tlp != null) {
                tlp.height = thumbH;
                thumb.setLayoutParams(tlp);
            }
            ThemeManager.clipRounded(thumb, 14f);
            ImageView iv = (ImageView) card.findViewById(R.id.iv_continue);
            PosterLoader.load(MainActivity.this, client, client.getSavedUsername(),
                    r.preferredCover(), r.cover, iv, cardW, thumbH);
            TextView ep = (TextView) card.findViewById(R.id.tv_continue_ep);
            // V1.5.38：角标显示总集数（如「全 32 集」）
            ep.setText("全 " + Math.max(1, r.totalEpisodes) + " 集");
            ep.setBackground(ThemeManager.shape(this, 0x9905070B, 8f, 0f, 0));
            ep.setPadding(dp(6), dp(2), dp(6), dp(2));
            int percent = 0;
            if (r.totalTime > 0) {
                percent = (int) Math.min(100, r.playTime * 100 / r.totalTime);
            }
            View fill = card.findViewById(R.id.continue_progress_fill);
            View rest = card.findViewById(R.id.continue_progress_rest);
            fill.setBackgroundColor(ThemeManager.accent(this));
            LinearLayout.LayoutParams flp = (LinearLayout.LayoutParams) fill.getLayoutParams();
            flp.weight = Math.max(1, percent);
            fill.setLayoutParams(flp);
            LinearLayout.LayoutParams rlp = (LinearLayout.LayoutParams) rest.getLayoutParams();
            rlp.weight = Math.max(1, 100 - percent);
            rest.setLayoutParams(rlp);
            ((TextView) card.findViewById(R.id.tv_continue_title)).setText(r.title == null ? "" : r.title);
            // V1.5.38：底部显示看到第几集 + 观看百分比进度
            String sub = "看到第 " + Math.max(1, r.index) + " 集";
            if (r.totalTime > 0) {
                sub += " · " + percent + "%";
            }
            ((TextView) card.findViewById(R.id.tv_continue_sub)).setText(sub);
            UiAnim.pressScale(card);
            card.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    openRecord(r);
                }
            });
            card.setOnLongClickListener(new View.OnLongClickListener() {
                @Override
                public boolean onLongClick(View v) {
                    confirmDeleteRecord(r);
                    return true;
                }
            });
            llContinue.addView(card);
        }
    }

    /** 栏目标题行：栏目名 + 数量 + 右侧提示 */
    private void updateSectionHeader() {
        String title;
        String tip;
        switch (activeTab) {
            case TAB_HOME:
                title = getString(R.string.title_hot_movies);
                tip = "查看全部 ›";
                break;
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
                tvSectionCount.setText("共 " + count + (activeTab == TAB_RECORDS ? " 条" : " 部"));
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
        if (llGrid != null) {
            llGrid.setVisibility(empty ? View.GONE : View.VISIBLE);
        }
    }

    /** 3 列 1.72:1 海报墙（深空极简：透明留白 + 圆角海报 + 评分胶囊，整墙等高） */
    private void renderGrid() {
        if (llGrid == null) {
            return;
        }
        llGrid.removeAllViews();
        int contentW = getResources().getDisplayMetrics().widthPixels - dp(40);
        int gap = dp(12);
        int colW = Math.max(dp(70), (contentW - gap * 2) / 3);
        int posterH = Math.round(colW * 1.72f); // V1.5.37：卡片统一 1.72:1 竖版比例，整墙等高（cover 铺满，不再随原图高低错落）
        int total = gridItems.size();
        for (int rowStart = 0; rowStart < total; rowStart += 3) {
            LinearLayout row = new LinearLayout(this);
            row.setOrientation(LinearLayout.HORIZONTAL);
            LinearLayout.LayoutParams rowLp = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
            rowLp.bottomMargin = dp(15);
            for (int c = 0; c < 3; c++) {
                int index = rowStart + c;
                if (index < total) {
                    View card = buildGridCard(gridItems.get(index), colW, posterH);
                    LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                            0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
                    lp.rightMargin = c == 2 ? 0 : gap;
                    row.addView(card, lp);
                } else {
                    View space = new View(this);
                    LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, 1, 1f);
                    lp.rightMargin = c == 2 ? 0 : gap;
                    row.addView(space, lp);
                }
            }
            llGrid.addView(row, rowLp);
        }
    }

    private View buildGridCard(final GridEntry entry, int colW, int posterH) {
        View card = getLayoutInflater().inflate(R.layout.item_poster_a, llGrid, false);
        final TextView tvTitle = (TextView) card.findViewById(R.id.tv_poster_title);
        TextView tvMeta = (TextView) card.findViewById(R.id.tv_poster_meta);
        ImageView ivPoster = (ImageView) card.findViewById(R.id.iv_poster);
        View posterBox = card.findViewById(R.id.poster_box);
        // V1.5.37：去掉外框后统一卡片比例，整墙等高齐平（cover 铺满，9:16 主流剧集海报仅上下微裁，文字完整）
        ThemeManager.clipRounded(posterBox, 8f);
        ViewGroup.LayoutParams boxLp = posterBox.getLayoutParams();
        boxLp.height = Math.max(1, posterH);
        posterBox.setLayoutParams(boxLp);
        tvTitle.setText(entry.title);
        tvMeta.setText(entry.meta);
        tvMeta.setVisibility(entry.meta == null || entry.meta.length() == 0 ? View.GONE : View.VISIBLE);
        // V1.5.38：最近播放记录海报右上角标显示总集数
        TextView tvBadge = (TextView) card.findViewById(R.id.tv_poster_badge);
        if (entry.badge != null && entry.badge.length() > 0) {
            tvBadge.setText(entry.badge);
            tvBadge.setBackground(ThemeManager.shape(this, 0x9905070B, 8f, 0f, 0));
            tvBadge.setPadding(dp(6), dp(2), dp(6), dp(2));
            tvBadge.setVisibility(View.VISIBLE);
        } else {
            tvBadge.setVisibility(View.GONE);
        }
        View progressTrack = card.findViewById(R.id.poster_progress_track);
        View progressFill = card.findViewById(R.id.poster_progress_fill);
        View progressRest = card.findViewById(R.id.poster_progress_rest);
        progressTrack.setBackgroundColor(0x33FFFFFF);
        progressFill.setBackgroundColor(ThemeManager.accent(this));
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
                entry.poster, entry.fallbackPoster, ivPoster, colW, posterH);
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

    /** V1.5.26：深空极简主题 —— 主界面静态视图样式 */
    private void applyThemeChrome() {
        ThemeManager.applyBackground(this, findViewById(R.id.root_main));

        View brandBox = findViewById(R.id.brand_box);
        if (brandBox != null) {
            brandBox.setBackground(ThemeManager.brandMarkBackground(this));
        }
        View loginBrand = findViewById(R.id.login_brand_box);
        if (loginBrand != null) {
            loginBrand.setBackground(ThemeManager.brandMarkBackground(this));
        }
        GlyphView brandGlyph = (GlyphView) findViewById(R.id.brand_glyph);
        if (brandGlyph != null) {
            brandGlyph.setIconColor(ThemeManager.inkOnWhite(this));
        }
        GlyphView loginGlyph = (GlyphView) findViewById(R.id.brand_glyph_login);
        if (loginGlyph != null) {
            loginGlyph.setIconColor(ThemeManager.inkOnWhite(this));
        }
        TextView brandName = (TextView) findViewById(R.id.tv_brand_name);
        if (brandName != null) {
            brandName.setTextColor(ThemeManager.textPrimary(this));
            brandName.setTypeface(ThemeManager.titleTypeface(this, true));
        }

        int[] iconBtns = {R.id.btn_top_records, R.id.btn_search_box, R.id.btn_users, R.id.btn_settings};
        for (int id : iconBtns) {
            View btn = findViewById(id);
            ThemeManager.applyIconButton(this, btn);
            if (btn instanceof GlyphView) {
                ((GlyphView) btn).setIconColor(ThemeManager.textPrimary(this));
            }
        }

        ThemeManager.applyPrimaryButton(this, tvHeroPlay);
        if (tvHeroPlay != null) {
            tvHeroPlay.setTextColor(ThemeManager.inkOnWhite(this));
            tvHeroPlay.setTypeface(ThemeManager.titleTypeface(this, true));
        }
        ThemeManager.applySecondaryButton(this, tvHeroDetail);
        if (tvHeroDetail != null) {
            tvHeroDetail.setTextColor(ThemeManager.textPrimary(this));
        }
        if (tvHeroEyebrow != null) {
            tvHeroEyebrow.setTextColor(ThemeManager.accent(this));
        }
        if (tvHeroTitle != null) {
            tvHeroTitle.setTextColor(ThemeManager.textPrimary(this));
            tvHeroTitle.setTypeface(ThemeManager.titleTypeface(this, true));
        }
        if (tvHeroMeta != null) {
            tvHeroMeta.setTextColor(ThemeManager.textSecondary(this));
        }
        if (tvHeroDesc != null) {
            tvHeroDesc.setTextColor(ThemeManager.textSecondary(this));
        }

        if (tvSectionTitle != null) {
            tvSectionTitle.setTextColor(ThemeManager.textPrimary(this));
            tvSectionTitle.setTypeface(ThemeManager.titleTypeface(this, true));
        }
        if (tvSectionCount != null) {
            tvSectionCount.setTextColor(ThemeManager.accent(this));
        }
        if (tvSectionTip != null) {
            tvSectionTip.setTextColor(ThemeManager.textMuted(this));
        }
        if (tvEmpty != null) {
            tvEmpty.setTextColor(ThemeManager.textMuted(this));
        }
        if (tvContinueMore != null) {
            tvContinueMore.setTextColor(ThemeManager.textMuted(this));
        }

        View setupCard = findViewById(R.id.setup_card);
        if (setupCard != null) {
            ThemeManager.applyCard(this, setupCard, true);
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
                ((TextView) loginBtn).setTextColor(ThemeManager.inkOnWhite(this));
                ((TextView) loginBtn).setTypeface(ThemeManager.titleTypeface(this, true));
            }
        }
        if (etUsername != null) {
            etUsername.setTextColor(ThemeManager.textPrimary(this));
        }
        if (etPassword != null) {
            etPassword.setTextColor(ThemeManager.textPrimary(this));
        }
        updateDock();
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
                            renderActiveTab();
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
                            renderActiveTab();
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
                            if (activeTab == TAB_RECORDS || activeTab == TAB_HOME) {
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
