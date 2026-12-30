package com.gytv.mobile;

import android.animation.ValueAnimator;
import android.app.Activity;
import android.content.Context;
import android.content.pm.ActivityInfo;
import android.media.AudioManager;
import android.media.MediaPlayer;
import android.net.TrafficStats;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.SurfaceHolder;
import android.view.SurfaceView;
import android.view.View;
import android.view.ViewConfiguration;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.view.animation.Animation;
import android.view.animation.DecelerateInterpolator;
import android.view.animation.LinearInterpolator;
import android.view.animation.RotateAnimation;
import android.widget.BaseAdapter;
import android.widget.FrameLayout;
import android.widget.GridView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;

import org.json.JSONObject;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/**
 * 手机端播放页（V1.5.21：详情返回即探测当前源并并行搜索（流水线）、沿用线路不可用自动补搜其它片源、补全起播/失败/重试日志；
 * V1.5.20：自动播放下一集/切换选集沿用当前线路，最近播放/继续播放优先沿用上一次线路；
 * V1.5.10-beta：修复线路气泡底部被裁切，气泡高度 54dp 与网格/字号对齐；
 * V1.5.9-beta：加载页移除 GYTV 绿色方块改为轨道弧段 + 光点脉冲动画、进度条加长至 248dp 并平滑过渡、加载层入场/退场过渡动画；
 * V1.5.6：横滑手势实时显示/更新底部进度条，松手才跳转；线路面板「搜索所有源并测速」按钮移到右侧；
 * V1.5.5 画面以原视频宽高比完整显示（letterbox / pillarbox），不拉伸、不裁切；
 * V1.5.4 横屏沉浸，Web 播放界面看齐 + 手势）：
 *  - UI 对齐 Web 端播放器：进入加载动画（Logo/圆环/进度条/「准备就绪，即将开始播放…」）、
 *    顶部标题 + 「播放中：线路 · 清晰度 · 速度 · 首片耗时」、底部玻璃拟态 dock（进度条 + 播放/暂停/上一集/下一集/音量/时间/倍速/选集/线路/设置）、
 *    左侧锁屏、缓冲提示「视频加载中…」、底部上滑面板（选集分组网格 / 线路气泡 / 播放设置）。
 *  - 手势：单击显隐控制栏；左右滑动快进/快退（松手跳转）；左半屏上下滑调亮度、右半屏上下滑调音量；
 *    双击播放/暂停；长按 2.0x 临时倍速（松手恢复）；锁屏后屏蔽手势，只保留锁按钮解锁。
 *  - 线路面板（V1.5.4）：气泡网格一行 4 个向下滑动，每个气泡显示源名 / 测速速度 / 清晰度与首片耗时；
 *    顶部「搜索所有源并测速」按钮仅在手动点击时触发全量搜索与并发测速（不影响起播速度），
 *    测速完成后按速度排序展示，用户点气泡即可切换线路。
 *  - 观看记录 15 秒防呆（V1.5.4 修复）：只有真正拿到首帧（MEDIA_INFO_VIDEO_RENDERING_START，
 *    或播放位置连续前进满 1 秒的兜底）后才开始累计观看时长；未出首帧时切换线路/超时重试
 *    不再清零续播位置，也不会把已有播放记录覆盖成 0 或从头播放。
 */
public class PlayerActivity extends Activity implements SurfaceHolder.Callback {

    private static final long MIN_WATCH_MS = 15000L;
    private static final long COMMIT_INTERVAL_MS = 15000L;
    private static final long AUTO_HIDE_MS = 3500L;
    /** V1.5.39：锁定屏幕后锁图标的自动隐藏时长（避免锁图标常驻遮挡画面） */
    private static final long LOCK_ICON_AUTO_HIDE_MS = 2200L;
    private static final long NET_SPEED_INTERVAL_MS = 900L;
    private static final long PREPARE_TIMEOUT_MS = 10000L;
    private static final long PREPARE_RETRY_TIMEOUT_MS = 6000L;

    private static final int PANEL_NONE = 0;
    private static final int PANEL_EPISODES = 1;
    private static final int PANEL_ROUTES = 2;
    private static final int PANEL_SETTINGS = 3;

    private static final int G_NONE = 0;
    private static final int G_SEEK = 1;
    private static final int G_VOLUME = 2;
    private static final int G_BRIGHTNESS = 3;

    private static final float[] SPEED_VALUES = new float[] { 0.5f, 0.75f, 1.0f, 1.25f, 1.5f, 2.0f, 3.0f };

    private ApiClient client;
    private AudioManager audioManager;

    // 视图
    private FrameLayout rootView;
    private SurfaceView surfaceView;
    private SurfaceHolder surfaceHolder;
    private boolean surfaceReady = false;
    // V1.5.5：以原视频比例显示 —— 记录视频宽高，按播放区域计算最大内接矩形并居中（黑边填充，不拉伸、不裁切）
    private int videoWidth = 0;
    private int videoHeight = 0;
    private View gestureLayer;
    private LinearLayout loadingOverlay;
    private ProgressBar loadingBar;
    private TextView loadingText;
    private TextView loadingSub;
    private LinearLayout bufferingBox;
    private GlyphView bufferingSpinner;
    private LinearLayout topBar;
    private LinearLayout bottomDock;
    private GlyphView btnBack;
    private GlyphView btnLock;
    private GlyphView btnPlay;
    private GlyphView btnPrev;
    private GlyphView btnNext;
    private GlyphView btnVolume;
    private GlyphView btnSettings;
    private GlyphView btnPanelClose;
    private LoadingAnimView loadingSpinner;
    private View loadingContent;
    private ValueAnimator loadingBarAnimator;
    private TextView tvTitle;
    private TextView tvMeta;
    private TextView tvTime;
    private TextView tvNetSpeed;
    private TextView btnSpeed;
    private TextView btnEpisodes;
    private TextView btnSource;
    private TextView btnPanelEpisodes;
    private TextView btnPanelSource;
    private PlayerSeekBar seekBar;
    private LinearLayout hudBox;
    private GlyphView hudIcon;
    private TextView hudText;
    private TextView hudSub;
    private View hudProgressTrack;
    private View hudProgressFill;
    private boolean hudShowing = false; // V1.5.12：HUD 当前处于展示态，连续手势更新时不再反复重置入场动画（避免一直透明）
    private View panelScrim;
    private LinearLayout panelSheet;
    private TextView tvPanelTitle;
    private LinearLayout panelEpisodesBox;
    private LinearLayout panelSettingsBox;
    private LinearLayout llEpisodeGroups;
    private LinearLayout llSpeeds;
    private LinearLayout panelRoutesBox;
    private GridView gvEpisodes;
    private GridView gvRoutes;
    private TextView btnSearchAllRoutes;
    private TextView tvRoutesHint;
    private RouteBubbleAdapter routeAdapter;

    // 播放参数
    private String source = "";
    private String id = "";
    /** V1.5.20：是否优先沿用上一次线路（最近播放/继续播放/自动下一集） */
    private boolean preferAnchorRoute = false;
    /** V1.5.21：沿用线路不可用且无其它候选时，是否已自动补搜其它片源（每集只触发一次） */
    private boolean autoFallbackTried = false;
    private String fallbackTitle = "";
    private String fallbackYear = "";
    private String searchTitle = "";
    private int episodeIndex = 1;
    private int initialPlayTime = 0;

    private String detailTitle = "";
    private String detailYear = "";
    private String detailCover = "";
    private int totalEpisodes = 1;

    private final List<SourceRouter.Route> routes = new ArrayList<SourceRouter.Route>();
    private SourceRouter.Route currentRoute;
    private SourceRouter.Route pendingRoute;
    private int pendingStartPos = 0;
    private boolean routeLoaded = false;
    private boolean initialStarted = false;
    private boolean playbackFailed = false;
    private boolean loadFailed = false;
    private int loadGeneration = 0;
    private int failoverSeq = 0;
    private boolean restartAfterSurface = false;
    private int restartPosSec = 0;
    private final Set<String> triedSources = new HashSet<String>();
    private boolean routesSearching = false;
    private boolean routesMeasured = false;
    private String routeSearchMessage = "";
    private int routeSearchSeq = 0;

    // 播放器
    private MediaPlayer player;
    private boolean prepared = false;
    private boolean renderingStarted = false;

    // 防呆计时
    private long watchedMs = 0L;
    private long lastTickElapsed = 0L;
    private long lastCommitElapsed = 0L;
    private long playStartedElapsed = 0L;
    private int lastPosSec = 0;
    private int lastDurSec = 0;
    private long seekGraceUntil = 0L;
    private int resumeBasePosSec = 0; // V1.5.4：本集续播基准位置（防呆保护，不被首帧前的 0 位置覆盖）
    private boolean userSeeked = false; // V1.5.4：本次播放中用户是否主动拖动/快进过
    private int lastTickPosMs = -1;    // V1.5.4：上一次 tick 读取到的播放位置（判断真实推进）
    private int advancedMs = 0;        // V1.5.4：首帧回调缺失时，播放位置连续前进的累计毫秒数

    // UI 状态
    private boolean controlsVisible = false;
    private long lastNetRxBytes = -1L;
    private long lastNetTimeMs = 0L;
    private boolean locked = false;
    private int panelMode = PANEL_NONE;
    private boolean scrubbing = false;
    private boolean loadingVisible = true;
    private boolean bufferingWanted = false;
    private boolean pausedByLifecycle = false;
    private float currentSpeed = 1.0f;
    private float brightness = 0.5f;
    private int muteSavedVolume = -1;

    // 手势状态
    private int touchSlop = 16;
    private float gDownX = 0f;
    private float gDownY = 0f;
    private long gDownTime = 0L;
    private int gMode = G_NONE;
    private boolean gMoved = false;
    private boolean gLongFired = false;
    private boolean gLongActive = false;
    private int gStartVol = 0;
    private float gStartBright = 0.5f;
    private int gSeekStart = 0;
    private int gSeekTarget = 0;
    private long gLastTapTime = 0L;

    private final Handler handler = new Handler(Looper.getMainLooper());

    private final Runnable autoHideRunnable = new Runnable() {
        @Override
        public void run() {
            if (!locked && panelMode == PANEL_NONE && !scrubbing) {
                hideControls(true);
            }
        }
    };

    /** V1.5.39：锁定状态下自动淡出锁图标，使锁定后画面无残留控件 */
    private final Runnable lockIconHideRunnable = new Runnable() {
        @Override
        public void run() {
            if (!locked || btnLock == null || btnLock.getVisibility() != View.VISIBLE) {
                return;
            }
            btnLock.animate().cancel();
            btnLock.animate().alpha(0f).setDuration(180).withEndAction(new Runnable() {
                @Override
                public void run() {
                    if (locked) {
                        btnLock.setVisibility(View.GONE);
                    }
                    btnLock.setAlpha(1f);
                }
            }).start();
        }
    };

    private final Runnable hudHideRunnable = new Runnable() {
        @Override
        public void run() {
            if (hudBox == null || hudBox.getVisibility() != View.VISIBLE) {
                hudShowing = false;
                return;
            }
            hudShowing = false;
            hudBox.animate().alpha(0f).setDuration(180).withEndAction(new Runnable() {
                @Override
                public void run() {
                    hudBox.setVisibility(View.GONE);
                    hudBox.setAlpha(1f);
                }
            }).start();
        }
    };

    private final Runnable singleTapRunnable = new Runnable() {
        @Override
        public void run() {
            if (locked) {
                return;
            }
            if (playbackFailed && (player == null || !prepared)) {
                retryPlayback();
                return;
            }
            if (controlsVisible) {
                hideControls(true);
            } else {
                showControls(true);
            }
        }
    };

    private final Runnable longPressRunnable = new Runnable() {
        @Override
        public void run() {
            if (locked || gMoved || player == null || !prepared) {
                return;
            }
            boolean playing = false;
            try {
                playing = player.isPlaying();
            } catch (Exception ignored) {
            }
            if (!playing) {
                return;
            }
            gLongFired = true;
            if (supportsSpeedControl()) {
                gLongActive = true;
                try {
                    applyPlayerSpeed(player, 2.0f);
                } catch (Exception ignored) {
                }
                showHud(GlyphView.ICON_FF, "2.0x 倍速中", "松手恢复 " + formatSpeedLabel(currentSpeed));
            }
        }
    };

    private final Runnable prepareTimeoutRunnable = new Runnable() {
        @Override
        public void run() {
            if (isFinishing() || player == null || prepared) {
                return;
            }
            AppLog.w("Player", "起播超时 第" + episodeIndex + "集 source="
                    + (currentRoute == null ? "" : currentRoute.source) + " 已试=" + triedSources.size()
                    + " 尝试备用线路");
            releasePlayer();
            showBuffering(false);
            if (tvMeta != null) {
                tvMeta.setText("线路起播超时，尝试备用线路…");
            }
            if (loadingSub != null && loadingVisible) {
                loadingSub.setText("起播超时，正在切换备用线路…");
            }
            postFailover(MobileSettings.failoverDelayMs(PlayerActivity.this));
        }
    };

    private void postFailover(long delayMs) {
        final int gen = loadGeneration;
        final int seq = ++failoverSeq;
        handler.postDelayed(new Runnable() {
            @Override
            public void run() {
                if (isFinishing() || gen != loadGeneration || seq != failoverSeq) {
                    return;
                }
                tryNextRoute();
            }
        }, delayMs);
    }

    private final Runnable ticker = new Runnable() {
        @Override
        public void run() {
            handler.postDelayed(this, 500L);
            try {
                updateNetSpeed();
                if (player == null || !prepared) {
                    return;
                }
                boolean playing = false;
                try {
                    playing = player.isPlaying();
                } catch (Exception ignored) {
                }
                long now = SystemClock.elapsedRealtime();
                int posMs = -1;
                try {
                    posMs = player.getCurrentPosition();
                } catch (Exception ignored) {
                }
                // V1.5.4：用「播放位置是否连续前进」判断真实播放，替代墙钟 1.5s 伪渲染判断
                int deltaMs = 0;
                if (posMs >= 0 && lastTickPosMs >= 0 && posMs > lastTickPosMs) {
                    deltaMs = posMs - lastTickPosMs;
                    if (deltaMs > 4000) {
                        // 一次性跳变（如续播 seek 完成）不算连续播放
                        deltaMs = 0;
                    }
                }
                lastTickPosMs = posMs;
                if (playing) {
                    // 防呆（V1.5.4）：只有拿到首帧（MEDIA_INFO_VIDEO_RENDERING_START）才开始累计观看时长；
                    // 个别机型不回调首帧时，以「播放位置连续前进满 1 秒」作为兜底，绝不在未出画面时计时。
                    if (!renderingStarted && deltaMs > 0) {
                        advancedMs += deltaMs;
                        if (advancedMs >= 1000) {
                            markRenderingStarted();
                        }
                    }
                    if (renderingStarted) {
                        if (deltaMs > 0) {
                            if (lastTickElapsed > 0) {
                                watchedMs += Math.min(now - lastTickElapsed, 2500L);
                            }
                            lastTickElapsed = now;
                            if (watchedMs >= MIN_WATCH_MS
                                    && (lastCommitElapsed == 0 || now - lastCommitElapsed >= COMMIT_INTERVAL_MS)) {
                                lastCommitElapsed = now;
                                saveProgress(false);
                            }
                        } else {
                            // 卡顿/缓冲中播放位置没有前进，不累计观看时长
                            lastTickElapsed = 0;
                        }
                    }
                } else {
                    lastTickElapsed = 0;
                }
                updateProgressUi();
            } catch (Exception ignored) {
            }
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE);
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        enterImmersiveFullscreen();
        client = new ApiClient(this);
        audioManager = (AudioManager) getSystemService(Context.AUDIO_SERVICE);
        touchSlop = ViewConfiguration.get(this).getScaledTouchSlop();

        source = safe(getIntent().getStringExtra("source"));
        id = safe(getIntent().getStringExtra("id"));
        fallbackTitle = safe(getIntent().getStringExtra("title"));
        fallbackYear = safe(getIntent().getStringExtra("year"));
        searchTitle = safe(getIntent().getStringExtra("search_title"));
        if (searchTitle.length() == 0) {
            searchTitle = fallbackTitle;
        }
        episodeIndex = Math.max(1, getIntent().getIntExtra("episode_index", 1));
        initialPlayTime = Math.max(0, getIntent().getIntExtra("play_time", 0));
        preferAnchorRoute = getIntent().getBooleanExtra("prefer_route", false);
        String memTitle = fallbackTitle.length() > 0 ? fallbackTitle : searchTitle;
        RouteMemory.Entry remembered = RouteMemory.load(this, client.getSavedUsername(),
                memTitle, fallbackYear);
        if (remembered == null && searchTitle.length() > 0 && !searchTitle.equals(memTitle)) {
            remembered = RouteMemory.load(this, client.getSavedUsername(), searchTitle, fallbackYear);
        }
        if (remembered != null) {
            source = remembered.source;
            id = remembered.id;
            preferAnchorRoute = true;
        }
        AppLog.i("Player", "打开播放 title=" + fallbackTitle + " source=" + source + " id=" + id
                + " 集=" + episodeIndex + " 续播=" + initialPlayTime + "s"
                + " 沿用上次线路=" + preferAnchorRoute
                + (remembered != null ? "(" + remembered.sourceName + ")" : ""));

                setContentView(R.layout.activity_player);
        LiquidBackdropDrawable.apply(findViewById(R.id.loading_overlay));
        View glassDock = findViewById(R.id.bottom_dock);
        if (glassDock instanceof ViewGroup && ((ViewGroup) glassDock).getChildCount() > 0) {
            LiquidGlass.apply(((ViewGroup) glassDock).getChildAt(0), 24f, LiquidGlassDrawable.STYLE_GLASS, 8f, true);
        }
        LiquidGlass.apply(findViewById(R.id.panel_sheet), 26f, LiquidGlassDrawable.STYLE_GLASS, 10f, true);
        LiquidGlass.apply(findViewById(R.id.top_bar), 24f, LiquidGlassDrawable.STYLE_GLASS, 4f, true);
        LiquidGlass.circle(findViewById(R.id.btn_lock), LiquidGlassDrawable.STYLE_GLASS, 3f, true);
        bindViews();
        setupUi();
        initBrightness();
        updateTitleText();
        updateEpisodeButtons();

        handler.post(ticker);
        loadRoutesForEpisode(episodeIndex, initialPlayTime, true);
    }

    private static String safe(String v) {
        return v == null ? "" : v;
    }

    private int dp(int value) {
        return (int) (value * getResources().getDisplayMetrics().density + 0.5f);
    }

    private void bindViews() {
        rootView = (FrameLayout) findViewById(R.id.root_player);
        surfaceView = (SurfaceView) findViewById(R.id.surface);
        surfaceHolder = surfaceView.getHolder();
        surfaceHolder.addCallback(this);
        // V1.5.5：播放区域尺寸变化（首帧布局 / 横竖屏切换）时重新按原视频比例适配
        if (rootView != null) {
            rootView.addOnLayoutChangeListener(new View.OnLayoutChangeListener() {
                @Override
                public void onLayoutChange(View v, int left, int top, int right, int bottom,
                                           int oldLeft, int oldTop, int oldRight, int oldBottom) {
                    applyVideoFitLayout();
                }
            });
        }
        gestureLayer = findViewById(R.id.gesture_layer);
        loadingOverlay = (LinearLayout) findViewById(R.id.loading_overlay);
        loadingBar = (ProgressBar) findViewById(R.id.loading_bar);
        loadingText = (TextView) findViewById(R.id.loading_text);
        loadingSub = (TextView) findViewById(R.id.loading_sub);
        loadingSpinner = (LoadingAnimView) findViewById(R.id.loading_spinner);
        loadingContent = findViewById(R.id.loading_content);
        bufferingBox = (LinearLayout) findViewById(R.id.buffering_box);
        bufferingSpinner = (GlyphView) findViewById(R.id.buffering_spinner);
        topBar = (LinearLayout) findViewById(R.id.top_bar);
        bottomDock = (LinearLayout) findViewById(R.id.bottom_dock);
        tvTitle = (TextView) findViewById(R.id.tv_title);
        tvMeta = (TextView) findViewById(R.id.tv_meta);
        tvTime = (TextView) findViewById(R.id.tv_time);
        tvNetSpeed = (TextView) findViewById(R.id.tv_net_speed);
        btnBack = (GlyphView) findViewById(R.id.btn_back);
        btnLock = (GlyphView) findViewById(R.id.btn_lock);
        btnPlay = (GlyphView) findViewById(R.id.btn_play);
        btnPrev = (GlyphView) findViewById(R.id.btn_prev);
        btnNext = (GlyphView) findViewById(R.id.btn_next);
        btnVolume = (GlyphView) findViewById(R.id.btn_volume);
        btnSettings = (GlyphView) findViewById(R.id.btn_settings);
        btnSpeed = (TextView) findViewById(R.id.btn_speed);
        btnEpisodes = (TextView) findViewById(R.id.btn_episodes);
        btnSource = (TextView) findViewById(R.id.btn_source);
        seekBar = (PlayerSeekBar) findViewById(R.id.seek_bar);
        hudBox = (LinearLayout) findViewById(R.id.hud_box);
        hudIcon = (GlyphView) findViewById(R.id.hud_icon);
        hudText = (TextView) findViewById(R.id.hud_text);
        hudSub = (TextView) findViewById(R.id.hud_sub);
        hudProgressTrack = findViewById(R.id.hud_progress_track);
        hudProgressFill = findViewById(R.id.hud_progress_fill);
        panelScrim = findViewById(R.id.panel_scrim);
        panelSheet = (LinearLayout) findViewById(R.id.panel_sheet);
        tvPanelTitle = (TextView) findViewById(R.id.tv_panel_title);
        btnPanelClose = (GlyphView) findViewById(R.id.btn_panel_close);
        panelEpisodesBox = (LinearLayout) findViewById(R.id.panel_episodes_box);
        panelRoutesBox = (LinearLayout) findViewById(R.id.panel_routes_box);
        panelSettingsBox = (LinearLayout) findViewById(R.id.panel_settings_box);
        llEpisodeGroups = (LinearLayout) findViewById(R.id.ll_episode_groups);
        gvEpisodes = (GridView) findViewById(R.id.gv_episodes);
        gvRoutes = (GridView) findViewById(R.id.gv_routes);
        btnSearchAllRoutes = (TextView) findViewById(R.id.btn_search_all_routes);
        tvRoutesHint = (TextView) findViewById(R.id.tv_routes_hint);
        llSpeeds = (LinearLayout) findViewById(R.id.ll_speeds);
        btnPanelEpisodes = (TextView) findViewById(R.id.btn_panel_episodes);
        btnPanelSource = (TextView) findViewById(R.id.btn_panel_source);
    }

    // ==================== 初始化 ====================

    private void setupUi() {
        btnBack.setIcon(GlyphView.ICON_BACK);
        btnLock.setIcon(GlyphView.ICON_UNLOCK);
        btnPlay.setIcon(GlyphView.ICON_PAUSE);
        btnPrev.setIcon(GlyphView.ICON_PREV);
        btnNext.setIcon(GlyphView.ICON_NEXT);
        btnVolume.setIcon(GlyphView.ICON_VOLUME);
        btnSettings.setIcon(GlyphView.ICON_GEAR);
        btnPanelClose.setIcon(GlyphView.ICON_CLOSE);
        loadingSpinner.start();
        bufferingSpinner.setIcon(GlyphView.ICON_LOADING);
        bufferingSpinner.setIconColor(0xFF06B6D4);
        hudIcon.setIcon(GlyphView.ICON_PLAY);
        startRotate(bufferingSpinner);

        btnBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });
        btnLock.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                toggleLock();
            }
        });
        btnPlay.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                togglePause();
            }
        });
        btnPrev.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                onPrevEpisode();
            }
        });
        btnNext.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                onNextEpisode();
            }
        });
        btnVolume.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                toggleMute();
            }
        });
        btnSpeed.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showPanel(PANEL_SETTINGS);
            }
        });
        btnEpisodes.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showPanel(PANEL_EPISODES);
            }
        });
        btnSource.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showPanel(PANEL_ROUTES);
            }
        });
        btnSettings.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showPanel(PANEL_SETTINGS);
            }
        });
        btnPanelClose.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                hidePanel();
            }
        });
        btnPanelEpisodes.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showPanel(PANEL_EPISODES);
            }
        });
        btnPanelSource.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showPanel(PANEL_ROUTES);
            }
        });
        panelScrim.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                hidePanel();
            }
        });
        loadingOverlay.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (loadFailed) {
                    retryPlayback();
                }
            }
        });
        if (btnSearchAllRoutes != null) {
            btnSearchAllRoutes.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    startSearchAllRoutes();
                }
            });
        }

        UiAnim.pressScale(btnBack);
        UiAnim.pressScale(btnPlay);
        UiAnim.pressScale(btnPrev);
        UiAnim.pressScale(btnNext);
        UiAnim.pressScale(btnVolume);
        UiAnim.pressScale(btnSettings);
        UiAnim.pressScale(btnLock);
        UiAnim.pressScale(btnSpeed);
        UiAnim.pressScale(btnEpisodes);
        UiAnim.pressScale(btnSource);
        UiAnim.pressScale(btnSearchAllRoutes);

        gestureLayer.setOnTouchListener(new GestureListener());
        seekBar.setListener(new PlayerSeekBar.Listener() {
            @Override
            public void onScrubStart() {
                scrubbing = true;
                handler.removeCallbacks(autoHideRunnable);
            }

            @Override
            public void onScrub(float fraction) {
                int dur = lastDurSec;
                if (dur <= 0) {
                    try {
                        if (player != null) {
                            dur = player.getDuration() / 1000;
                        }
                    } catch (Exception ignored) {
                    }
                }
                if (dur <= 0) {
                    return;
                }
                gSeekTarget = Math.max(0, Math.min(dur, Math.round(fraction * dur)));
                tvTime.setText(formatTime(gSeekTarget) + " / " + formatTime(dur));
                showHud(GlyphView.ICON_FF, "拖动到 " + formatTime(gSeekTarget), formatTime(gSeekTarget) + " / " + formatTime(dur), 700L);
            }

            @Override
            public void onScrubEnd(float fraction) {
                scrubbing = false;
                if (player != null && prepared) {
                    try {
                        int dur = player.getDuration();
                        if (dur > 0) {
                            int targetMs = Math.round(fraction * dur);
                            player.seekTo(targetMs);
                            seekGraceUntil = SystemClock.elapsedRealtime() + 900L;
                            lastPosSec = targetMs / 1000;
                            lastDurSec = dur / 1000;
                            userSeeked = true;
                        }
                    } catch (Exception ignored) {
                    }
                }
                updateProgressUi();
                scheduleAutoHide();
            }
        });

        buildSpeedChips();
        refreshSpeedChips();
        updatePlayButtonIcon();
        updateVolumeButton();
    }

    private void startRotate(View v) {
        if (v == null) {
            return;
        }
        RotateAnimation anim = new RotateAnimation(0f, 360f, Animation.RELATIVE_TO_SELF, 0.5f,
                Animation.RELATIVE_TO_SELF, 0.5f);
        anim.setDuration(900);
        anim.setRepeatCount(Animation.INFINITE);
        anim.setInterpolator(new LinearInterpolator());
        v.startAnimation(anim);
    }

    private void initBrightness() {
        try {
            WindowManager.LayoutParams lp = getWindow().getAttributes();
            brightness = lp.screenBrightness > 0f ? lp.screenBrightness : 0.5f;
        } catch (Exception ignored) {
        }
    }

    private void setBrightness(float value) {
        brightness = value;
        try {
            WindowManager.LayoutParams lp = getWindow().getAttributes();
            lp.screenBrightness = value;
            getWindow().setAttributes(lp);
        } catch (Exception ignored) {
        }
    }

    // ==================== 线路加载 ====================

    private void updateTitleText() {
        if (tvTitle == null) {
            return;
        }
        String t = detailTitle.length() > 0 ? detailTitle : fallbackTitle;
        if (t.length() == 0) {
            t = "正在播放";
        }
        boolean multi = totalEpisodes > 1 || episodeIndex > 1;
        tvTitle.setText(multi ? t + "  第" + episodeIndex + "集" : t);
    }

    private void updateEpisodeButtons() {
        if (btnPrev != null) {
            btnPrev.setAlpha(episodeIndex > 1 ? 1f : 0.35f);
        }
        if (btnNext != null) {
            btnNext.setAlpha(episodeIndex < totalEpisodes ? 1f : 0.35f);
        }
        if (btnEpisodes != null) {
            btnEpisodes.setText("选集" + (totalEpisodes > 1 ? "·" + episodeIndex : ""));
        }
    }

    private void loadRoutesForEpisode(final int epIndex, final int startPosSec, boolean showSplash) {
        episodeIndex = Math.max(1, epIndex);
        resumeBasePosSec = Math.max(0, startPosSec); // V1.5.4：记住本集续播基准，重试/切线路沿用它
        userSeeked = false;
        routeSearchSeq++;
        routesSearching = false;
        routesMeasured = false;
        routeSearchMessage = "";
        initialStarted = false;
        routeLoaded = false;
        loadFailed = false;
        playbackFailed = false;
        autoFallbackTried = false;
        loadGeneration++;
        handler.removeCallbacks(prepareTimeoutRunnable);
        pendingRoute = null;
        routes.clear();
        triedSources.clear();
        currentRoute = null;
        releasePlayer();
        resetGate();
        lastPosSec = resumeBasePosSec; // V1.5.4：保留续播位置，不再被 resetGate 清零
        lastDurSec = 0;
        if (showSplash) {
            showLoading("正在准备第 " + episodeIndex + " 集…", "正在优选播放线路…");
        }
        updateTitleText();
        updateEpisodeButtons();
        if (tvMeta != null) {
            tvMeta.setText("正在优选播放线路…");
        }
        final int timeout = MobileSettings.probeTimeoutMs(this);
        SourceRouter.find(client, source, id, fallbackTitle, fallbackYear, episodeIndex, searchTitle,
                timeout, preferAnchorRoute, new SourceRouter.Callback() {
                    @Override
                    public void onProgress(final String message) {
                        if (loadingSub != null && loadingVisible) {
                            loadingSub.setText(message);
                        }
                        if (loadingBar != null && loadingVisible) {
                            setLoadingProgress(Math.min(66, loadingBar.getProgress() + 12));
                        }
                        if (tvMeta != null) {
                            tvMeta.setText(message);
                        }
                    }

                    @Override
                    public void onDone(SourceRouter.Result result) {
                        if (isFinishing()) {
                            return;
                        }
                        if (result.error != null && result.error.length() > 0) {
                            AppLog.w("Player", "加载线路失败 第" + episodeIndex + "集：" + result.error);
                            showLoadFailed("加载失败", result.error);
                            return;
                        }
                        detailTitle = result.title;
                        detailYear = result.year;
                        detailCover = result.cover;
                        if (detailCover != null && detailCover.length() > 0) {
                            PosterLoader.prefetch(getApplicationContext(), client, detailCover);
                        }
                        totalEpisodes = Math.max(1, result.totalEpisodes);
                        routes.clear();
                        routes.addAll(result.routes);
                        routeLoaded = true;
                        if (episodeIndex > totalEpisodes) {
                            episodeIndex = totalEpisodes;
                        }
                        updateTitleText();
                        updateEpisodeButtons();
                        if (panelMode == PANEL_EPISODES) {
                            rebuildEpisodePanels();
                        } else if (panelMode == PANEL_ROUTES) {
                            rebuildRoutesPanel();
                        }
                        if (result.best == null) {
                            AppLog.w("Player", "没有可用播放线路 第" + episodeIndex + "集");
                            showLoadFailed("没有找到可用播放线路", "请切换其它片源或点击重试");
                            return;
                        }
                        AppLog.i("Player", "线路选择 第" + episodeIndex + "集 best=" + result.best.source
                                + " 共" + result.routes.size() + "条 沿用=" + preferAnchorRoute
                                + " title=" + result.title);
                        setLoadingProgress(72);
                        if (loadingSub != null && loadingVisible) {
                            loadingSub.setText("线路已就绪，正在起播…");
                        }
                        pendingRoute = result.best;
                        pendingStartPos = startPosSec;
                        tvMeta.setText("已优选线路：" + result.best.label(false));
                        maybeStartInitial();
                    }
                });
    }

    private void maybeStartInitial() {
        if (initialStarted || !surfaceReady || pendingRoute == null) {
            return;
        }
        initialStarted = true;
        SourceRouter.Route route = pendingRoute;
        int pos = pendingStartPos;
        pendingRoute = null;
        startPlayback(route, pos, true);
    }

    private void resetGate() {
        watchedMs = 0L;
        lastTickElapsed = 0L;
        lastCommitElapsed = 0L;
        playStartedElapsed = 0L;
        renderingStarted = false;
        prepared = false;
        lastTickPosMs = -1;
        advancedMs = 0;
        seekGraceUntil = 0L;
        // V1.5.4：不清空 lastPosSec / lastDurSec —— 续播位置由 startPlayback / loadRoutesForEpisode 显式设置，
        // 避免超时切备用源或点击重试时续播位置被重置为 0（从零开始播放）。
    }

    private void releasePlayer() {
        handler.removeCallbacks(prepareTimeoutRunnable);
        if (player != null) {
            try {
                player.reset();
            } catch (Exception ignored) {
            }
            try {
                player.release();
            } catch (Exception ignored) {
            }
            player = null;
        }
        prepared = false;
        renderingStarted = false;
        lastTickElapsed = 0L;
        playStartedElapsed = 0L;
    }

    private void startPlayback(final SourceRouter.Route route, final int startPosSec, boolean initial) {
        if (route == null) {
            return;
        }
        String url = route.playbackUrl;
        if (url == null || url.length() == 0) {
            url = route.episodeUrl;
        }
        if (url == null || url.length() == 0) {
            tvMeta.setText("该线路没有可用播放地址");
            return;
        }
        if (route.source != null && route.source.length() > 0
                && route.id != null && route.id.length() > 0) {
            source = route.source;
            id = route.id;
        }
        preferAnchorRoute = true;
        AppLog.i("Player", "起播线路 第" + episodeIndex + "集 source=" + route.source + " id=" + route.id
                + " name=" + route.sourceName + " 续播=" + startPosSec + "s");
        // 切换源：重置防呆计时（旧记录保留在服务端，直到新源拿到首帧并看满 15 秒才覆盖）
        failoverSeq++;
        releasePlayer();
        resetGate();
        lastPosSec = Math.max(0, startPosSec); // V1.5.4：切换/回退时保留续播位置，不再被清零
        currentRoute = route;
        restartAfterSurface = false;
        triedSources.add(route.source == null ? "" : route.source);
        tvMeta.setText("正在加载：" + route.label(false));
        showBuffering(true);
        if (!surfaceReady || surfaceHolder == null) {
            restartAfterSurface = true;
            restartPosSec = startPosSec;
            pendingRoute = route;
            initialStarted = false;
            return;
        }
        try {
            final MediaPlayer mp = new MediaPlayer();
            player = mp;
            mp.setAudioStreamType(AudioManager.STREAM_MUSIC);
            mp.setDisplay(surfaceHolder);
            // V1.5.5：拿到视频真实宽高后按原比例裁剪显示区域（默认全屏 Surface 会把画面拉伸铺满，导致视觉上被放大）
            mp.setOnVideoSizeChangedListener(new MediaPlayer.OnVideoSizeChangedListener() {
                @Override
                public void onVideoSizeChanged(MediaPlayer m, int width, int height) {
                    if (m != player) {
                        return;
                    }
                    applyVideoAspect(m, width, height);
                }
            });
            mp.setDataSource(url);
            mp.setOnPreparedListener(new MediaPlayer.OnPreparedListener() {
                @Override
                public void onPrepared(MediaPlayer m) {
                    if (m != player) {
                        return;
                    }
                    handler.removeCallbacks(prepareTimeoutRunnable);
                    prepared = true;
                    // V1.5.5：onVideoSizeChanged 为主路径，onPrepared 再按 getVideoWidth/Height 兜底一次
                    applyVideoAspect(m, m.getVideoWidth(), m.getVideoHeight());
                    int dur = 0;
                    try {
                        dur = m.getDuration();
                    } catch (Exception ignored) {
                    }
                    try {
                        if (startPosSec > 0 && dur > 0 && startPosSec * 1000 < dur - 3000) {
                            m.seekTo(startPosSec * 1000);
                            // V1.5.4：等续播 seek 生效后再读位置，避免 updateProgressUi 把 lastPosSec 回写成 0
                            seekGraceUntil = SystemClock.elapsedRealtime() + 3000L;
                        }
                    } catch (Exception ignored) {
                    }
                    lastPosSec = Math.max(0, startPosSec);
                    try {
                        m.start();
                    } catch (Exception e) {
                        AppLog.w("Player", "起播失败(onPrepared start) 第" + episodeIndex + "集 source="
                                + route.source + " : " + ApiClient.describeError(e, "未知错误"));
                        tvMeta.setText("起播失败：" + ApiClient.describeError(e, "未知错误"));
                        showBuffering(false);
                        releasePlayer();
                        postFailover(MobileSettings.failoverDelayMs(PlayerActivity.this));
                        return;
                    }
                    if (supportsSpeedControl() && Math.abs(currentSpeed - 1.0f) > 0.01f) {
                        try {
                            applyPlayerSpeed(m, currentSpeed);
                        } catch (Exception ignored) {
                        }
                    }
                    playStartedElapsed = SystemClock.elapsedRealtime();
                    renderingStarted = false;
                    watchedMs = 0L;
                    lastTickElapsed = 0L;
                    lastCommitElapsed = 0L;
                    if (dur > 0) {
                        lastDurSec = dur / 1000;
                        seekBar.setMaxValue(dur);
                        seekBar.setProgressValue(startPosSec > 0 ? startPosSec * 1000 : 0);
                        if (tvTime != null) {
                            tvTime.setText(formatTime(startPosSec) + " / " + formatTime(lastDurSec));
                        }
                    }
                    tvMeta.setText("缓冲画面中：" + route.label(false));
                    updatePlayButtonIcon();
                    updateVolumeButton();
                    hideLoading();
                    showBuffering(false);
                    showControls(true);
                    scheduleAutoHide();
                }
            });
            mp.setOnInfoListener(new MediaPlayer.OnInfoListener() {
                @Override
                public boolean onInfo(MediaPlayer m, int what, int extra) {
                    if (m != player) {
                        return false;
                    }
                    if (what == MediaPlayer.MEDIA_INFO_VIDEO_RENDERING_START) {
                        markRenderingStarted();
                    } else if (what == MediaPlayer.MEDIA_INFO_BUFFERING_START) {
                        if (prepared) {
                            showBuffering(true);
                        }
                    } else if (what == MediaPlayer.MEDIA_INFO_BUFFERING_END) {
                        showBuffering(false);
                    }
                    return false;
                }
            });
            mp.setOnCompletionListener(new MediaPlayer.OnCompletionListener() {
                @Override
                public void onCompletion(MediaPlayer m) {
                    if (m != player) {
                        return;
                    }
                    renderingStarted = false;
                    if (watchedMs >= MIN_WATCH_MS) {
                        saveProgress(true);
                    }
                    showBuffering(false);
                    if (episodeIndex < totalEpisodes) {
                        showHud(GlyphView.ICON_NEXT, "播放结束 · 自动播放下一集", "第 " + (episodeIndex + 1) + " / " + totalEpisodes + " 集");
                        AppLog.i("Player", "自动播放下一集 第" + (episodeIndex + 1) + "集 沿用线路="
                                + (currentRoute == null ? "" : currentRoute.source) + "/"
                                + (currentRoute == null ? "" : currentRoute.sourceName));
                        loadRoutesForEpisode(episodeIndex + 1, 0, true);
                    } else {
                        tvMeta.setText("播放结束 · " + (currentRoute == null ? "" : currentRoute.label(false)));
                        showHud(GlyphView.ICON_REPLAY, "播放结束", totalEpisodes > 1 ? "已播放到最后一集" : null);
                        updatePlayButtonIcon();
                        showControls(true);
                    }
                }
            });
            mp.setOnErrorListener(new MediaPlayer.OnErrorListener() {
                @Override
                public boolean onError(MediaPlayer m, int what, int extra) {
                    if (m != player) {
                        return true;
                    }
                    AppLog.w("Player", "播放失败 onError 第" + episodeIndex + "集 source="
                            + (currentRoute == null ? "" : currentRoute.source) + " what=" + what
                            + " extra=" + extra + " 尝试备用线路");
                    releasePlayer();
                    showBuffering(false);
                    tvMeta.setText("当前线路播放失败（" + what + "），尝试备用线路…");
                    postFailover(MobileSettings.failoverDelayMs(PlayerActivity.this));
                    return true;
                }
            });
            mp.prepareAsync();
            handler.removeCallbacks(prepareTimeoutRunnable);
            handler.postDelayed(prepareTimeoutRunnable, initial ? PREPARE_TIMEOUT_MS : PREPARE_RETRY_TIMEOUT_MS);
        } catch (Exception e) {
            AppLog.w("Player", "播放初始化异常 第" + episodeIndex + "集 source=" + route.source + " : "
                    + ApiClient.describeError(e, "未知错误"));
            tvMeta.setText("播放初始化失败：" + ApiClient.describeError(e, "未知错误"));
            releasePlayer();
            postFailover(MobileSettings.failoverDelayMs(this));
        }
    }

    /** 记住当前起播线路（按账号 + 内容维度），下次自动下一集或从最近播放进入时沿用 */
    private void rememberRoute(SourceRouter.Route route) {
        if (route == null) {
            return;
        }
        String s = safe(route.source);
        String rid = safe(route.id);
        if (s.length() == 0 || rid.length() == 0) {
            return;
        }
        String title = detailTitle.length() > 0 ? detailTitle : fallbackTitle;
        String year = detailYear.length() > 0 ? detailYear : fallbackYear;
        if (title.length() == 0) {
            return;
        }
        RouteMemory.save(this, client.getSavedUsername(), title, year, s, rid, safe(route.sourceName));
    }

    private void markRenderingStarted() {
        if (renderingStarted) {
            return;
        }
        renderingStarted = true;
        watchedMs = 0L;
        lastTickElapsed = SystemClock.elapsedRealtime();
        lastCommitElapsed = 0L;
        showBuffering(false);
        hideLoading();
        tvMeta.setText("播放中：" + (currentRoute == null ? "" : currentRoute.label(false)));
        rememberRoute(currentRoute);
        AppLog.i("Player", "首帧渲染 第" + episodeIndex + "集 source="
                + (currentRoute == null ? "" : currentRoute.source) + " 已确认线路并记住");
    }

    private void tryNextRoute() {
        for (SourceRouter.Route r : routes) {
            if (r == currentRoute || triedSources.contains(r.source == null ? "" : r.source)) {
                continue;
            }
            String url = (r.playbackUrl != null && r.playbackUrl.length() > 0) ? r.playbackUrl : r.episodeUrl;
            if (url != null && url.length() > 0) {
                AppLog.i("Player", "切换备用线路 -> " + r.source + "/" + r.sourceName
                        + " 第" + episodeIndex + "集");
                startPlayback(r, lastPosSec, false);
                return;
            }
        }
        if (!autoFallbackTried) {
            autoFallbackTried = true;
            AppLog.i("Player", "已知线路均已尝试，自动补搜其它片源 第" + episodeIndex + "集 已试="
                    + triedSources.size());
            autoFallbackSearch();
            return;
        }
        showPlaybackError();
    }

    /**
     * V1.5.21：当前线路（含沿用上次线路）无法起播且无其它已知候选时，自动做一次全源搜索 + 测速，
     * 找到可用线路后直接切换起播；仍然没有可用线路才提示“所有线路均不可用”。
     */
    private void autoFallbackSearch() {
        final int gen = loadGeneration;
        final int seq = ++routeSearchSeq;
        final int timeout = MobileSettings.probeTimeoutMs(this);
        routesSearching = true;
        routesMeasured = false;
        routeSearchMessage = "当前线路不可用，正在自动搜索其它片源…";
        updateRoutesHint();
        updateSearchAllButton();
        if (tvMeta != null) {
            tvMeta.setText("当前线路不可用，正在自动搜索其它片源…");
        }
        AppLog.i("Player", "自动补搜其它片源 第" + episodeIndex + "集 source=" + source
                + " id=" + id + " 已试=" + triedSources.size());
        final List<SourceRouter.Route> known = new ArrayList<SourceRouter.Route>(routes);
        SourceRouter.searchAllAndProbe(client, source, id, fallbackTitle, fallbackYear,
                episodeIndex, searchTitle, known, timeout, new SourceRouter.Callback() {
                    @Override
                    public void onProgress(final String message) {
                        if (seq != routeSearchSeq || gen != loadGeneration || isFinishing()) {
                            return;
                        }
                        routeSearchMessage = message;
                        updateRoutesHint();
                        if (tvMeta != null) {
                            tvMeta.setText(message);
                        }
                    }

                    @Override
                    public void onDone(final SourceRouter.Result result) {
                        if (seq != routeSearchSeq || gen != loadGeneration || isFinishing()) {
                            return;
                        }
                        routesSearching = false;
                        routeSearchMessage = "";
                        if (result.error != null && result.error.length() > 0) {
                            updateRoutesHint();
                            updateSearchAllButton();
                            AppLog.w("Player", "自动补搜失败 第" + episodeIndex + "集：" + result.error);
                            showPlaybackError();
                            return;
                        }
                        if (result.routes == null || result.routes.isEmpty()) {
                            updateRoutesHint();
                            updateSearchAllButton();
                            AppLog.w("Player", "自动补搜无结果 第" + episodeIndex + "集");
                            showPlaybackError();
                            return;
                        }
                        routesMeasured = true;
                        routeLoaded = true;
                        routes.clear();
                        routes.addAll(result.routes);
                        if (panelMode == PANEL_ROUTES) {
                            rebuildRoutesPanel();
                        }
                        updateRoutesHint();
                        updateSearchAllButton();
                        SourceRouter.Route next = null;
                        for (SourceRouter.Route r : routes) {
                            if (r == currentRoute || triedSources.contains(r.source == null ? "" : r.source)) {
                                continue;
                            }
                            if (r.hasError || "failed".equals(r.status)) {
                                continue;
                            }
                            String url = (r.playbackUrl != null && r.playbackUrl.length() > 0)
                                    ? r.playbackUrl : r.episodeUrl;
                            if (url != null && url.length() > 0) {
                                next = r;
                                break;
                            }
                        }
                        if (next == null) {
                            AppLog.w("Player", "自动补搜后仍无未尝试的可用线路 第" + episodeIndex
                                    + "集 共" + routes.size() + "条");
                            showPlaybackError();
                            return;
                        }
                        AppLog.i("Player", "自动补搜切换备用线路 -> " + next.source + "/" + next.sourceName
                                + " 第" + episodeIndex + "集");
                        startPlayback(next, lastPosSec, false);
                    }
                });
    }

    private void showPlaybackError() {
        AppLog.i("Player", "所有线路均不可用 第" + episodeIndex + "集 已试=" + triedSources.size()
                + " title=" + (detailTitle.length() > 0 ? detailTitle : fallbackTitle));
        playbackFailed = true;
        showBuffering(false);
        hideLoading();
        if (tvMeta != null) {
            tvMeta.setText("所有线路均不可用，点击屏幕重试");
        }
        showHud(GlyphView.ICON_REPLAY, "所有线路均不可用", "点击屏幕重试", 3000L);
        showControls(true);
    }

    private void showLoadFailed(String title, String detail) {
        loadFailed = true;
        showBuffering(false);
        String tip = detail == null ? "" : detail;
        if (loadingText != null) {
            loadingText.setText(title);
        }
        if (loadingSub != null) {
            loadingSub.setText(tip.length() > 0 ? tip + " · 点击此处重试" : "点击此处重试");
        }
        if (loadingBar != null) {
            setLoadingProgress(0);
        }
        if (tvMeta != null) {
            tvMeta.setText(tip.length() > 0 ? title + "：" + tip : title);
        }
        loadingVisible = true;
        if (loadingOverlay != null) {
            loadingOverlay.animate().cancel();
            loadingOverlay.setVisibility(View.VISIBLE);
            loadingOverlay.setAlpha(1f);
            loadingOverlay.setClickable(true);
        }
        showControls(false);
    }

    private void retryPlayback() {
        int resume = lastPosSec;
        AppLog.i("Player", "点击重试 第" + episodeIndex + "集 续播=" + resume + "s source=" + source
                + " 已试=" + triedSources.size());
        playbackFailed = false;
        loadFailed = false;
        triedSources.clear();
        handler.removeCallbacks(prepareTimeoutRunnable);
        loadRoutesForEpisode(episodeIndex, resume, true);
    }

    // ==================== 播放控制 ====================

    private boolean supportsSpeedControl() {
        return Build.VERSION.SDK_INT >= 23;
    }

    private void updatePlayButtonIcon() {
        boolean playing = false;
        try {
            playing = player != null && prepared && player.isPlaying();
        } catch (Exception ignored) {
        }
        if (btnPlay != null) {
            btnPlay.setIcon(playing ? GlyphView.ICON_PAUSE : GlyphView.ICON_PLAY);
        }
    }

    private void updateVolumeButton() {
        if (btnVolume == null || audioManager == null) {
            return;
        }
        try {
            boolean muted = audioManager.getStreamVolume(AudioManager.STREAM_MUSIC) == 0;
            btnVolume.setIcon(muted ? GlyphView.ICON_MUTE : GlyphView.ICON_VOLUME);
        } catch (Exception ignored) {
        }
    }

    private void togglePause() {
        if (player == null || !prepared) {
            return;
        }
        try {
            if (player.isPlaying()) {
                player.pause();
                lastTickElapsed = 0L;
                updatePlayButtonIcon();
                showHud(GlyphView.ICON_PAUSE, "已暂停", null);
                handler.removeCallbacks(autoHideRunnable);
                if (!controlsVisible) {
                    showControls(true);
                }
            } else {
                player.start();
                updatePlayButtonIcon();
                showHud(GlyphView.ICON_PLAY, "继续播放", null);
                scheduleAutoHide();
            }
        } catch (Exception ignored) {
        }
    }

    private void seekBy(int deltaSec) {
        if (player == null || !prepared) {
            return;
        }
        int cur = lastPosSec;
        int dur = lastDurSec;
        try {
            cur = player.getCurrentPosition() / 1000;
            dur = player.getDuration() / 1000;
        } catch (Exception ignored) {
        }
        if (dur <= 0) {
            return;
        }
        int target = Math.max(0, Math.min(dur, cur + deltaSec));
        seekToTarget(target);
        showHud(deltaSec >= 0 ? GlyphView.ICON_FF : GlyphView.ICON_REW,
                (deltaSec >= 0 ? "快进 " : "快退 ") + Math.abs(deltaSec) + " 秒",
                formatTime(target) + " / " + formatTime(dur));
        if (!controlsVisible) {
            showControls(true);
        } else {
            scheduleAutoHide();
        }
    }

    // ==================== 横滑手势实时进度条（V1.5.6） ====================

    /** 手势横滑开始：确保控制栏可见、暂停自动隐藏、标记 scrubbing 阻止 ticker 回写进度条 */
    private void beginGestureSeekPreview() {
        scrubbing = true;
        handler.removeCallbacks(autoHideRunnable);
        if (bottomDock == null || seekBar == null) {
            return;
        }
        if (!controlsVisible || bottomDock.getVisibility() != View.VISIBLE) {
            showControls(true);
            handler.removeCallbacks(autoHideRunnable);
        }
        // 取消可能残留的隐藏动画，保证进度条立即可见
        bottomDock.animate().cancel();
        topBar.animate().cancel();
        btnLock.animate().cancel();
        bottomDock.setVisibility(View.VISIBLE);
        bottomDock.setAlpha(1f);
        bottomDock.setTranslationY(0f);
        btnLock.setVisibility(View.VISIBLE);
        btnLock.setAlpha(1f);
    }

    /** 拖动中：进度条与时间文本实时跟随手指位置 */
    private void updateGestureSeekPreview(int targetSec, int durSec) {
        if (seekBar != null && durSec > 0) {
            seekBar.setMaxValue(durSec * 1000);
            seekBar.setProgressValue(targetSec * 1000);
        }
        if (tvTime != null) {
            tvTime.setText(formatTime(targetSec) + " / " + formatTime(durSec));
        }
        // 每次移动都续期，避免拖动途中控制栏自动隐藏
        handler.removeCallbacks(autoHideRunnable);
    }

    /** 手势取消：结束预览并恢复实际播放进度显示 */
    private void endGestureSeekPreview() {
        scrubbing = false;
        updateProgressUi();
        scheduleAutoHide();
    }

    private void seekToTarget(int sec) {
        if (player == null || !prepared) {
            return;
        }
        int dur = lastDurSec;
        try {
            dur = player.getDuration() / 1000;
        } catch (Exception ignored) {
        }
        int target = Math.max(0, Math.min(Math.max(0, dur), sec));
        try {
            player.seekTo(target * 1000);
        } catch (Exception ignored) {
        }
        seekGraceUntil = SystemClock.elapsedRealtime() + 900L;
        lastPosSec = target;
        userSeeked = true;
        if (seekBar != null) {
            seekBar.setProgressValue(target * 1000);
        }
        if (tvTime != null) {
            tvTime.setText(formatTime(target) + " / " + formatTime(dur));
        }
        float progress = dur > 0 ? Math.max(0f, Math.min(1f, target / (float) dur)) : -1f;
        showHudInternal(GlyphView.ICON_FF, "已跳转到 " + formatTime(target),
                formatTime(target) + " / " + formatTime(dur), 800L, progress);
        scheduleAutoHide();
    }

    private void toggleMute() {
        if (audioManager == null) {
            return;
        }
        try {
            int cur = audioManager.getStreamVolume(AudioManager.STREAM_MUSIC);
            int max = Math.max(1, audioManager.getStreamMaxVolume(AudioManager.STREAM_MUSIC));
            if (cur > 0) {
                muteSavedVolume = cur;
                audioManager.setStreamVolume(AudioManager.STREAM_MUSIC, 0, 0);
                updateVolumeButton();
                showHud(GlyphView.ICON_MUTE, "已静音", null);
            } else {
                int target = muteSavedVolume > 0 ? muteSavedVolume : Math.max(1, max / 3);
                audioManager.setStreamVolume(AudioManager.STREAM_MUSIC, target, 0);
                updateVolumeButton();
                showHud(GlyphView.ICON_VOLUME, "音量 " + Math.round(target * 100f / max) + "%", null);
            }
        } catch (Exception ignored) {
        }
        scheduleAutoHide();
    }

    private void onNextEpisode() {
        if (episodeIndex >= totalEpisodes || totalEpisodes <= 1) {
            showHud(GlyphView.ICON_NEXT, "已是最后一集", null);
            return;
        }
        if (watchedMs >= MIN_WATCH_MS) {
            saveProgress(true);
        }
        loadRoutesForEpisode(episodeIndex + 1, 0, true);
    }

    private void onPrevEpisode() {
        if (episodeIndex <= 1) {
            showHud(GlyphView.ICON_PREV, "已是第一集", null);
            return;
        }
        if (watchedMs >= MIN_WATCH_MS) {
            saveProgress(true);
        }
        loadRoutesForEpisode(episodeIndex - 1, 0, true);
    }

    private void selectEpisode(int ep) {
        if (ep < 1 || ep > totalEpisodes) {
            return;
        }
        hidePanel();
        if (ep == episodeIndex && currentRoute != null) {
            return;
        }
        if (watchedMs >= MIN_WATCH_MS) {
            saveProgress(true);
        }
        loadRoutesForEpisode(ep, 0, true);
    }

    // ==================== 倍速 ====================

    private static String formatSpeedLabel(float s) {
        String t = String.format(Locale.ROOT, "%.2f", s);
        while (t.endsWith("0") && !t.endsWith(".0")) {
            t = t.substring(0, t.length() - 1);
        }
        if (t.endsWith(".")) {
            t = t + "0";
        }
        return t + "x";
    }

    private void applySpeed(float speed) {
        currentSpeed = speed;
        if (btnSpeed != null) {
            btnSpeed.setText(formatSpeedLabel(speed));
        }
        if (player != null && prepared && supportsSpeedControl()) {
            try {
                applyPlayerSpeed(player, speed);
            } catch (Exception ignored) {
            }
        }
    }

    private void buildSpeedChips() {
        if (llSpeeds == null) {
            return;
        }
        llSpeeds.removeAllViews();
        for (int i = 0; i < SPEED_VALUES.length; i++) {
            final float speed = SPEED_VALUES[i];
            TextView tv = new TextView(this);
            tv.setText(formatSpeedLabel(speed));
            tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
            tv.setTextColor(0xFFFFFFFF);
            tv.setGravity(Gravity.CENTER);
            tv.setPadding(dp(11), dp(7), dp(11), dp(7));
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT);
            lp.rightMargin = dp(6);
            tv.setLayoutParams(lp);
            tv.setClickable(true);
            tv.setFocusable(true);
            tv.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    if (!supportsSpeedControl()) {
                        showHud(GlyphView.ICON_PLAY, "当前系统不支持倍速播放", "需要 Android 6.0 及以上系统");
                        return;
                    }
                    applySpeed(speed);
                    refreshSpeedChips();
                    showHud(GlyphView.ICON_FF, formatSpeedLabel(speed) + " 倍速", null);
                }
            });
            UiAnim.pressScale(tv);
            llSpeeds.addView(tv);
        }
    }

    private void refreshSpeedChips() {
        if (btnSpeed != null) {
            btnSpeed.setText(formatSpeedLabel(currentSpeed));
        }
        if (llSpeeds == null) {
            return;
        }
        for (int i = 0; i < llSpeeds.getChildCount() && i < SPEED_VALUES.length; i++) {
            View child = llSpeeds.getChildAt(i);
            boolean active = Math.abs(SPEED_VALUES[i] - currentSpeed) < 0.01f;
            child.setBackgroundResource(active ? R.drawable.player_pill_active_bg : R.drawable.player_pill_bg);
        }
    }

    // ==================== 面板（选集 / 换源 / 设置） ====================

    private void showPanel(int mode) {
        if (panelSheet == null) {
            return;
        }
        if (panelMode == mode && panelSheet.getVisibility() == View.VISIBLE) {
            hidePanel();
            return;
        }
        panelMode = mode;
        panelEpisodesBox.setVisibility(mode == PANEL_EPISODES ? View.VISIBLE : View.GONE);
        panelRoutesBox.setVisibility(mode == PANEL_ROUTES ? View.VISIBLE : View.GONE);
        panelSettingsBox.setVisibility(mode == PANEL_SETTINGS ? View.VISIBLE : View.GONE);
        if (mode == PANEL_EPISODES) {
            tvPanelTitle.setText("选集（第 " + episodeIndex + " / " + totalEpisodes + " 集）");
            rebuildEpisodePanels();
        } else if (mode == PANEL_ROUTES) {
            tvPanelTitle.setText("选择线路（看满 15 秒才覆盖旧记录）");
            rebuildRoutesPanel();
        } else {
            tvPanelTitle.setText("播放设置");
            refreshSpeedChips();
        }
        handler.removeCallbacks(autoHideRunnable);
        panelScrim.setVisibility(View.VISIBLE);
        panelScrim.setAlpha(0f);
        panelScrim.animate().alpha(1f).setDuration(180).start();
        panelSheet.setVisibility(View.VISIBLE);
        panelSheet.setAlpha(0f);
        panelSheet.setTranslationY(dp(240));
        panelSheet.animate()
                .alpha(1f)
                .translationY(0f)
                .setDuration(220)
                .setInterpolator(new DecelerateInterpolator())
                .start();
    }

    private void hidePanel() {
        if (panelMode == PANEL_NONE && (panelSheet == null || panelSheet.getVisibility() != View.VISIBLE)) {
            return;
        }
        panelMode = PANEL_NONE;
        if (panelSheet != null && panelSheet.getVisibility() == View.VISIBLE) {
            panelSheet.animate()
                    .alpha(0f)
                    .translationY(dp(240))
                    .setDuration(180)
                    .withEndAction(new Runnable() {
                        @Override
                        public void run() {
                            if (panelMode == PANEL_NONE) {
                                panelSheet.setVisibility(View.GONE);
                            }
                            panelSheet.setAlpha(1f);
                            panelSheet.setTranslationY(0f);
                        }
                    }).start();
        }
        if (panelScrim != null && panelScrim.getVisibility() == View.VISIBLE) {
            panelScrim.animate().alpha(0f).setDuration(150).withEndAction(new Runnable() {
                @Override
                public void run() {
                    if (panelMode == PANEL_NONE) {
                        panelScrim.setVisibility(View.GONE);
                    }
                    panelScrim.setAlpha(1f);
                }
            }).start();
        }
        if (controlsVisible) {
            scheduleAutoHide();
        } else if (!locked) {
            showControls(true);
        }
    }

    private void rebuildEpisodePanels() {
        if (llEpisodeGroups == null || gvEpisodes == null) {
            return;
        }
        llEpisodeGroups.removeAllViews();
        final int groups = Math.max(1, (totalEpisodes + 49) / 50);
        final int activeGroup = Math.max(0, (episodeIndex - 1) / 50);
        for (int i = 0; i < groups; i++) {
            final int start = i * 50 + 1;
            final int end = Math.min(totalEpisodes, (i + 1) * 50);
            TextView tv = new TextView(this);
            tv.setText(start + "-" + end);
            tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11);
            tv.setTextColor(0xFFFFFFFF);
            tv.setGravity(Gravity.CENTER);
            tv.setPadding(dp(10), dp(5), dp(10), dp(5));
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT);
            lp.rightMargin = dp(6);
            tv.setLayoutParams(lp);
            tv.setBackgroundResource(i == activeGroup ? R.drawable.player_pill_active_bg : R.drawable.player_pill_bg);
            tv.setClickable(true);
            tv.setFocusable(true);
            final int groupIndex = i;
            final int groupStart = start;
            tv.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    highlightEpisodeGroup(groupIndex);
                    gvEpisodes.setSelection(groupStart - 1);
                }
            });
            llEpisodeGroups.addView(tv);
        }
        gvEpisodes.setAdapter(new EpisodeAdapter());
        gvEpisodes.post(new Runnable() {
            @Override
            public void run() {
                gvEpisodes.setSelection(Math.max(0, episodeIndex - 1));
            }
        });
    }

    private void highlightEpisodeGroup(int activeGroup) {
        if (llEpisodeGroups == null) {
            return;
        }
        for (int i = 0; i < llEpisodeGroups.getChildCount(); i++) {
            View child = llEpisodeGroups.getChildAt(i);
            child.setBackgroundResource(i == activeGroup ? R.drawable.player_pill_active_bg : R.drawable.player_pill_bg);
        }
    }

    private class EpisodeAdapter extends BaseAdapter {
        @Override
        public int getCount() {
            return totalEpisodes;
        }

        @Override
        public Object getItem(int position) {
            return position + 1;
        }

        @Override
        public long getItemId(int position) {
            return position;
        }

        @Override
        public View getView(int position, View convertView, ViewGroup parent) {
            TextView tv;
            if (convertView instanceof TextView) {
                tv = (TextView) convertView;
            } else {
                tv = new TextView(PlayerActivity.this);
                tv.setLayoutParams(new GridView.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(36)));
                tv.setGravity(Gravity.CENTER);
                tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
                tv.setTextColor(0xFFFFFFFF);
                tv.setClickable(true);
                tv.setFocusable(true);
            }
            final int ep = position + 1;
            tv.setText(String.valueOf(ep));
            LiquidGlass.apply(tv, 12f, LiquidGlassDrawable.STYLE_GOLD_SOFT, 2f, false);
            tv.setSelected(ep == episodeIndex);
            tv.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    selectEpisode(ep);
                }
            });
            return tv;
        }
    }

    /** 线路面板（V1.5.4）：顶部手动测速按钮 + 一行 4 个的线路气泡网格 */
    private void rebuildRoutesPanel() {
        if (gvRoutes == null) {
            return;
        }
        if (routeAdapter == null) {
            routeAdapter = new RouteBubbleAdapter();
        }
        if (gvRoutes.getAdapter() != routeAdapter) {
            gvRoutes.setAdapter(routeAdapter);
        } else {
            routeAdapter.notifyDataSetChanged();
        }
        updateRoutesHint();
        updateSearchAllButton();
    }

    private void updateRoutesHint() {
        if (tvRoutesHint == null) {
            return;
        }
        if (routesSearching) {
            tvRoutesHint.setText(routeSearchMessage.length() > 0 ? routeSearchMessage : "正在搜索所有源并测速…");
            return;
        }
        if (!routeLoaded && routes.isEmpty()) {
            tvRoutesHint.setText("正在获取线路…");
            return;
        }
        if (routes.isEmpty()) {
            tvRoutesHint.setText("暂无线路，点击「搜索所有源并测速」");
            return;
        }
        if (routesMeasured) {
            tvRoutesHint.setText("共 " + routes.size() + " 条 · 已按测速排序 · 点击气泡切换");
        } else {
            tvRoutesHint.setText("当前 " + routes.size() + " 条 · 点按钮搜索所有源并测速");
        }
    }

    private void updateSearchAllButton() {
        if (btnSearchAllRoutes == null) {
            return;
        }
        btnSearchAllRoutes.setEnabled(!routesSearching);
        btnSearchAllRoutes.setAlpha(routesSearching ? 0.55f : 1f);
        btnSearchAllRoutes.setText(routesSearching ? "测速中…" : "搜索所有源并测速");
    }

    /** 手动全源搜索并测速（V1.5.4）：只有点击按钮才触发，不影响正常起播速度 */
    private void startSearchAllRoutes() {
        if (routesSearching) {
            return;
        }
        routesSearching = true;
        routesMeasured = false;
        routeSearchMessage = "正在搜索所有片源…";
        updateRoutesHint();
        updateSearchAllButton();
        final int seq = ++routeSearchSeq;
        final int timeout = MobileSettings.probeTimeoutMs(this);
        final List<SourceRouter.Route> known = new ArrayList<SourceRouter.Route>(routes);
        SourceRouter.searchAllAndProbe(client, source, id, fallbackTitle, fallbackYear,
                episodeIndex, searchTitle, known, timeout, new SourceRouter.Callback() {
                    @Override
                    public void onProgress(final String message) {
                        if (seq != routeSearchSeq) {
                            return;
                        }
                        routeSearchMessage = message;
                        updateRoutesHint();
                        if (tvMeta != null) {
                            tvMeta.setText(message);
                        }
                    }

                    @Override
                    public void onDone(final SourceRouter.Result result) {
                        if (seq != routeSearchSeq || isFinishing()) {
                            return;
                        }
                        routesSearching = false;
                        routeSearchMessage = "";
                        if (result.error != null && result.error.length() > 0) {
                            updateRoutesHint();
                            updateSearchAllButton();
                            showHud(GlyphView.ICON_SOURCE, "全源测速失败", result.error);
                            return;
                        }
                        if (result.routes.isEmpty()) {
                            updateRoutesHint();
                            updateSearchAllButton();
                            showHud(GlyphView.ICON_SOURCE, "没有找到可用线路", null);
                            return;
                        }
                        String curSource = currentRoute == null ? null : currentRoute.source;
                        routesMeasured = true;
                        routes.clear();
                        routes.addAll(result.routes);
                        currentRoute = null;
                        if (curSource != null) {
                            for (SourceRouter.Route r : routes) {
                                if (curSource.equals(r.source)) {
                                    currentRoute = r;
                                    break;
                                }
                            }
                        }
                        rebuildRoutesPanel();
                        SourceRouter.Route fastest = routes.get(0);
                        showHud(GlyphView.ICON_SOURCE, "测速完成 · 共 " + routes.size() + " 条",
                                "推荐：" + displaySourceName(fastest) + " " + routeSpeedText(fastest));
                    }
                });
    }

    private static String displaySourceName(SourceRouter.Route r) {
        if (r == null) {
            return "";
        }
        if (r.sourceName != null && r.sourceName.length() > 0) {
            return r.sourceName;
        }
        return r.source == null ? "" : r.source;
    }

    /** 气泡第二行：源速度 / 可用状态 */
    private static String routeSpeedText(SourceRouter.Route r) {
        if (r == null) {
            return "";
        }
        if (r.hasError || "failed".equals(r.status)) {
            return "不可用";
        }
        if (r.speedKBps > 0) {
            if (r.speedKBps >= 1024) {
                return String.format(Locale.ROOT, "%.2fMB/s", r.speedKBps / 1024.0);
            }
            return String.format(Locale.ROOT, "%.0fKB/s", r.speedKBps);
        }
        if ("ok".equals(r.status) && r.playable) {
            return "可播放";
        }
        if (r.pingTime > 0) {
            return "延迟 " + r.pingTime + "ms";
        }
        if (r.status != null && r.status.length() > 0 && !"unknown".equals(r.status)) {
            return r.status;
        }
        return "未测速";
    }

    private static int routeSpeedColor(SourceRouter.Route r) {
        if (r == null) {
            return 0xFF94A3B8;
        }
        if (r.hasError || "failed".equals(r.status)) {
            return 0xFFF87171;
        }
        if (r.speedKBps > 0 || ("ok".equals(r.status) && r.playable)) {
            return 0xFF22C55E;
        }
        return 0xFFFBBF24;
    }

    /** 气泡第三行：清晰度 · 首片耗时 · 来源标记 */
    private static String routeInfoText(SourceRouter.Route r, boolean measured) {
        if (r == null) {
            return "";
        }
        StringBuilder sb = new StringBuilder();
        if (r.quality != null && r.quality.length() > 0 && !"未知".equals(r.quality)) {
            sb.append(r.quality);
        }
        if (r.startupTimeMs > 0) {
            if (sb.length() > 0) {
                sb.append(" · ");
            }
            sb.append("首片").append(r.startupTimeMs).append("ms");
        }
        if (r.savedSource) {
            if (sb.length() > 0) {
                sb.append(" · ");
            }
            sb.append("上次源");
        }
        if (sb.length() == 0) {
            sb.append("点击切换");
        }
        return sb.toString();
    }

    /** 线路气泡固定高度（与 item_route_bubble / gv_routes 保持一致，避免底部被裁切） */
    private static final int ROUTE_BUBBLE_HEIGHT_DP = 54;

    private class RouteBubbleAdapter extends BaseAdapter {
        @Override
        public int getCount() {
            return routes.size();
        }

        @Override
        public Object getItem(int position) {
            return routes.get(position);
        }

        @Override
        public long getItemId(int position) {
            return position;
        }

        @Override
        public View getView(int position, View convertView, ViewGroup parent) {
            View v = convertView;
            if (v == null) {
                v = getLayoutInflater().inflate(R.layout.item_route_bubble, parent, false);
                LiquidGlass.apply(v, 16f, LiquidGlassDrawable.STYLE_GLASS, 2f, false);
                UiAnim.pressScale(v);
            }
            ViewGroup.LayoutParams lp = v.getLayoutParams();
            if (lp == null) {
                v.setLayoutParams(new GridView.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(ROUTE_BUBBLE_HEIGHT_DP)));
            } else if (lp.height != dp(ROUTE_BUBBLE_HEIGHT_DP) || lp.width != ViewGroup.LayoutParams.MATCH_PARENT) {
                lp.width = ViewGroup.LayoutParams.MATCH_PARENT;
                lp.height = dp(ROUTE_BUBBLE_HEIGHT_DP);
                v.setLayoutParams(lp);
            }
            if (position >= routes.size()) {
                return v;
            }
            final SourceRouter.Route route = routes.get(position);
            boolean current = route == currentRoute;
            TextView tvName = (TextView) v.findViewById(R.id.bubble_name);
            TextView tvSpeed = (TextView) v.findViewById(R.id.bubble_speed);
            TextView tvInfo = (TextView) v.findViewById(R.id.bubble_info);
            String name = displaySourceName(route);
            tvName.setText(current ? name + " · 当前" : name);
            tvSpeed.setText(routeSpeedText(route));
            tvSpeed.setTextColor(routeSpeedColor(route));
            tvInfo.setText(routeInfoText(route, routesMeasured));
            v.setSelected(current);
            v.setClickable(true);
            v.setFocusable(true);
            v.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    if (route == currentRoute) {
                        showHud(GlyphView.ICON_SOURCE, "当前已是该线路", route.label());
                        return;
                    }
                    int resume = lastPosSec;
                    hidePanel();
                    startPlayback(route, resume, false);
                    showHud(GlyphView.ICON_SOURCE, "已切换线路", route.label());
                }
            });
            return v;
        }
    }

    // ==================== 控制栏显示/隐藏 ====================

    private void showControls(boolean animated) {
        if (topBar == null || bottomDock == null) {
            return;
        }
        // V1.5.39：锁定状态下不恢复控制栏，只短暂显示锁图标用于解锁
        if (locked) {
            showLockIcon(true);
            return;
        }
        if (controlsVisible && topBar.getVisibility() == View.VISIBLE) {
            scheduleAutoHide();
            return;
        }
        controlsVisible = true;
        topBar.setVisibility(View.VISIBLE);
        bottomDock.setVisibility(View.VISIBLE);
        btnLock.setVisibility(View.VISIBLE);
        btnLock.setIcon(locked ? GlyphView.ICON_LOCK : GlyphView.ICON_UNLOCK);
        if (animated) {
            topBar.setAlpha(0f);
            topBar.setTranslationY(-dp(16));
            topBar.animate().alpha(1f).translationY(0f).setDuration(200).start();
            bottomDock.setAlpha(0f);
            bottomDock.setTranslationY(dp(28));
            bottomDock.animate().alpha(1f).translationY(0f).setDuration(220)
                    .setInterpolator(new DecelerateInterpolator()).start();
            btnLock.setAlpha(0f);
            btnLock.animate().alpha(1f).setDuration(200).start();
        } else {
            topBar.setAlpha(1f);
            topBar.setTranslationY(0f);
            bottomDock.setAlpha(1f);
            bottomDock.setTranslationY(0f);
            btnLock.setAlpha(1f);
        }
        scheduleAutoHide();
    }

    private void hideControls(boolean animated) {
        controlsVisible = false;
        handler.removeCallbacks(autoHideRunnable);
        if (topBar == null || bottomDock == null) {
            return;
        }
        if (locked) {
            topBar.setVisibility(View.GONE);
            bottomDock.setVisibility(View.GONE);
            // V1.5.39：锁定后锁图标不再常驻，已可见时重新计时自动淡出
            scheduleLockIconHide();
            return;
        }
        if (!animated || panelMode != PANEL_NONE) {
            topBar.setVisibility(View.GONE);
            bottomDock.setVisibility(View.GONE);
            btnLock.setVisibility(View.GONE);
            topBar.setAlpha(1f);
            topBar.setTranslationY(0f);
            bottomDock.setAlpha(1f);
            bottomDock.setTranslationY(0f);
            return;
        }
        btnLock.animate().alpha(0f).setDuration(160).start();
        topBar.animate().alpha(0f).translationY(-dp(16)).setDuration(160).withEndAction(new Runnable() {
            @Override
            public void run() {
                if (!controlsVisible && panelMode == PANEL_NONE) {
                    topBar.setVisibility(View.GONE);
                }
                topBar.setAlpha(1f);
                topBar.setTranslationY(0f);
            }
        }).start();
        bottomDock.animate().alpha(0f).translationY(dp(28)).setDuration(160).withEndAction(new Runnable() {
            @Override
            public void run() {
                if (!controlsVisible && panelMode == PANEL_NONE) {
                    bottomDock.setVisibility(View.GONE);
                }
                bottomDock.setAlpha(1f);
                bottomDock.setTranslationY(0f);
                if (!controlsVisible && !locked && panelMode == PANEL_NONE) {
                    btnLock.setVisibility(View.GONE);
                }
            }
        }).start();
    }

    private void scheduleAutoHide() {
        handler.removeCallbacks(autoHideRunnable);
        if (!controlsVisible || locked || panelMode != PANEL_NONE || scrubbing || player == null || !prepared) {
            return;
        }
        boolean playing = false;
        try {
            playing = player.isPlaying();
        } catch (Exception ignored) {
        }
        if (!playing) {
            return;
        }
        handler.postDelayed(autoHideRunnable, AUTO_HIDE_MS);
    }

    /** V1.5.39：显示锁图标；autoHide=true 时在锁定状态下延时自动淡出隐藏 */
    private void showLockIcon(boolean autoHide) {
        if (btnLock == null) {
            return;
        }
        handler.removeCallbacks(lockIconHideRunnable);
        btnLock.animate().cancel();
        btnLock.setVisibility(View.VISIBLE);
        btnLock.setAlpha(1f);
        btnLock.setIcon(locked ? GlyphView.ICON_LOCK : GlyphView.ICON_UNLOCK);
        if (autoHide && locked) {
            handler.postDelayed(lockIconHideRunnable, LOCK_ICON_AUTO_HIDE_MS);
        }
    }

    private void scheduleLockIconHide() {
        handler.removeCallbacks(lockIconHideRunnable);
        if (locked && btnLock != null && btnLock.getVisibility() == View.VISIBLE) {
            handler.postDelayed(lockIconHideRunnable, LOCK_ICON_AUTO_HIDE_MS);
        }
    }

    private void toggleLock() {
        locked = !locked;
        btnLock.setIcon(locked ? GlyphView.ICON_LOCK : GlyphView.ICON_UNLOCK);
        if (locked) {
            hidePanel();
            hideControls(true);
            seekBar.setTouchEnabled(false);
            // V1.5.39：锁图标短暂展示后自动消失，点击屏幕可再次唤出
            showLockIcon(true);
            showHud(GlyphView.ICON_LOCK, "已锁定屏幕", "点击屏幕显示解锁按钮");
        } else {
            handler.removeCallbacks(lockIconHideRunnable);
            btnLock.animate().cancel();
            btnLock.setAlpha(1f);
            seekBar.setTouchEnabled(true);
            showControls(true);
            showHud(GlyphView.ICON_UNLOCK, "已解锁", null);
        }
    }

    // ==================== HUD / 加载 / 缓冲 ====================

    private void showHud(int icon, String text, String sub) {
        showHud(icon, text, sub, 1000L);
    }

    private void showHud(int icon, String text, String sub, long durationMs) {
        showHudInternal(icon, text, sub, durationMs, -1f);
    }

    /** V1.5.12：横滑快进/快退专用 HUD，附带屏幕中央实时进度条（progress 0~1） */
    private void showSeekHud(int deltaSec, int targetSec, int durSec, long durationMs) {
        float progress = durSec > 0 ? Math.max(0f, Math.min(1f, targetSec / (float) durSec)) : 0f;
        showHudInternal(deltaSec >= 0 ? GlyphView.ICON_FF : GlyphView.ICON_REW,
                (deltaSec >= 0 ? "快进 +" : "快退 -") + Math.abs(deltaSec) + " 秒",
                formatTime(targetSec) + " / " + formatTime(durSec), durationMs, progress);
    }

    /**
     * @param progress 0~1 时在 HUD 内显示实时进度条；<0 时隐藏进度条
     */
    private void showHudInternal(int icon, String text, String sub, long durationMs, float progress) {
        if (hudBox == null) {
            return;
        }
        handler.removeCallbacks(hudHideRunnable);
        hudIcon.setIcon(icon);
        hudText.setText(text == null ? "" : text);
        if (sub != null && sub.length() > 0) {
            hudSub.setText(sub);
            hudSub.setVisibility(View.VISIBLE);
        } else {
            hudSub.setVisibility(View.GONE);
        }
        if (hudProgressTrack != null && hudProgressFill != null) {
            if (progress >= 0f) {
                hudProgressTrack.setVisibility(View.VISIBLE);
                int trackW = hudProgressTrack.getWidth();
                if (trackW <= 0) {
                    trackW = dp(168);
                }
                int fillW = Math.max(dp(3), Math.round(trackW * Math.max(0f, Math.min(1f, progress))));
                ViewGroup.LayoutParams lp = hudProgressFill.getLayoutParams();
                if (lp != null) {
                    lp.width = fillW;
                    hudProgressFill.setLayoutParams(lp);
                }
            } else {
                hudProgressTrack.setVisibility(View.GONE);
            }
        }
        hudBox.setVisibility(View.VISIBLE);
        if (hudShowing) {
            // 已经展示中：只更新内容，不再重播 alpha 0→1 放大动画（否则连续 MOVE 事件会把 HUD 一直压在透明态）
            hudBox.animate().cancel();
            hudBox.setAlpha(1f);
            hudBox.setScaleX(1f);
            hudBox.setScaleY(1f);
        } else {
            hudShowing = true;
            hudBox.animate().cancel();
            hudBox.setAlpha(0f);
            hudBox.setScaleX(0.92f);
            hudBox.setScaleY(0.92f);
            hudBox.animate().alpha(1f).scaleX(1f).scaleY(1f).setDuration(120).start();
        }
        handler.postDelayed(hudHideRunnable, durationMs);
    }

    /** 进度条平滑过渡：避免 35 → 47 → 59 的跳动生硬感（V1.5.9-beta） */
    private void setLoadingProgress(final int target) {
        if (loadingBar == null) {
            return;
        }
        final int value = Math.max(0, Math.min(100, target));
        if (loadingBarAnimator != null) {
            loadingBarAnimator.cancel();
            loadingBarAnimator = null;
        }
        int current = loadingBar.getProgress();
        if (Math.abs(value - current) <= 1) {
            loadingBar.setProgress(value);
            return;
        }
        loadingBarAnimator = ValueAnimator.ofInt(current, value);
        loadingBarAnimator.setDuration(240L);
        loadingBarAnimator.setInterpolator(new DecelerateInterpolator());
        loadingBarAnimator.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() {
            @Override
            public void onAnimationUpdate(ValueAnimator animation) {
                if (loadingBar != null) {
                    loadingBar.setProgress((Integer) animation.getAnimatedValue());
                }
            }
        });
        loadingBarAnimator.start();
    }

    private void showLoading(String title, String sub) {
        loadingVisible = true;
        handler.removeCallbacks(autoHideRunnable);
        if (controlsVisible) {
            hideControls(false);
        }
        if (loadingText != null) {
            loadingText.setText(title);
        }
        if (loadingSub != null) {
            loadingSub.setText(sub);
        }
        if (loadingBar != null) {
            setLoadingProgress(35);
        }
        loadFailed = false;
        if (loadingOverlay != null) {
            boolean appearing = loadingOverlay.getVisibility() != View.VISIBLE;
            loadingOverlay.animate().cancel();
            loadingOverlay.setClickable(false);
            loadingOverlay.setVisibility(View.VISIBLE);
            if (appearing) {
                // 入场过渡：整层淡入 + 内容轻微上浮放大
                loadingOverlay.setAlpha(0f);
                loadingOverlay.animate().alpha(1f).setDuration(220L).start();
                if (loadingContent != null) {
                    loadingContent.animate().cancel();
                    loadingContent.setAlpha(0f);
                    loadingContent.setScaleX(0.92f);
                    loadingContent.setScaleY(0.92f);
                    loadingContent.setTranslationY(dp(14));
                    loadingContent.animate()
                            .alpha(1f)
                            .scaleX(1f)
                            .scaleY(1f)
                            .translationY(0f)
                            .setDuration(340L)
                            .setInterpolator(new DecelerateInterpolator())
                            .start();
                }
            } else {
                loadingOverlay.setAlpha(1f);
            }
            if (loadingSpinner != null) {
                loadingSpinner.start();
            }
        }
    }

    private void hideLoading() {
        if (!loadingVisible) {
            return;
        }
        loadingVisible = false;
        if (loadingOverlay == null) {
            return;
        }
        loadingOverlay.animate().cancel();
        loadingOverlay.animate().alpha(0f).setDuration(240L).withEndAction(new Runnable() {
            @Override
            public void run() {
                if (!loadingVisible) {
                    loadingOverlay.setVisibility(View.GONE);
                }
                loadingOverlay.setAlpha(1f);
                if (loadingContent != null) {
                    loadingContent.setAlpha(1f);
                    loadingContent.setScaleX(1f);
                    loadingContent.setScaleY(1f);
                    loadingContent.setTranslationY(0f);
                }
            }
        }).start();
        // 退场过渡：内容轻微放大上移淡出，衔接视频画面
        if (loadingContent != null) {
            loadingContent.animate().cancel();
            loadingContent.animate()
                    .alpha(0f)
                    .scaleX(1.08f)
                    .scaleY(1.08f)
                    .translationY(-dp(10))
                    .setDuration(240L)
                    .start();
        }
    }

    private void showBuffering(boolean show) {
        if (bufferingBox == null) {
            return;
        }
        bufferingWanted = show;
        if (show) {
            if (bufferingBox.getVisibility() != View.VISIBLE) {
                bufferingBox.setVisibility(View.VISIBLE);
                bufferingBox.setAlpha(0f);
                bufferingBox.animate().alpha(1f).setDuration(160).start();
            }
        } else {
            if (bufferingBox.getVisibility() == View.VISIBLE) {
                bufferingBox.animate().alpha(0f).setDuration(140).withEndAction(new Runnable() {
                    @Override
                    public void run() {
                        if (!bufferingWanted) {
                            bufferingBox.setVisibility(View.GONE);
                            bufferingBox.setAlpha(1f);
                        }
                    }
                }).start();
            }
        }
    }

    // ==================== 进度 / 记录 ====================

    private void updateProgressUi() {
        if (player == null || !prepared) {
            return;
        }
        if (SystemClock.elapsedRealtime() < seekGraceUntil) {
            // 刚执行 seek 的短暂窗口内保持已设置的跳转进度，避免播放器尚未刷新位置时进度条与时间回到旧值
            return;
        }
        try {
            int posMs = player.getCurrentPosition();
            int durMs = player.getDuration();
            int posSec = Math.max(0, posMs / 1000);
            if (!renderingStarted && lastPosSec > 0 && posSec < lastPosSec) {
                // V1.5.4 防呆：首帧渲染前播放器位置可能仍是 0（续播 seek 尚未生效），
                // 不能把续播位置回写成 0，否则切换线路 / 点击重试会从 0 重新播放。
                if (durMs > 0) {
                    lastDurSec = Math.max(0, durMs / 1000);
                    if (!scrubbing && seekBar != null) {
                        seekBar.setMaxValue(Math.max(1, durMs));
                        seekBar.setProgressValue(lastPosSec * 1000);
                    }
                    if (!scrubbing && tvTime != null) {
                        tvTime.setText(formatTime(lastPosSec) + " / " + formatTime(lastDurSec));
                    }
                }
                return;
            }
            lastPosSec = posSec;
            lastDurSec = Math.max(0, durMs / 1000);
            if (!scrubbing && seekBar != null) {
                seekBar.setMaxValue(Math.max(1, durMs));
                seekBar.setProgressValue(posMs);
            }
        } catch (Exception ignored) {
        }
        if (!scrubbing && tvTime != null) {
            tvTime.setText(formatTime(lastPosSec) + " / " + formatTime(lastDurSec));
        }
    }

    private void saveProgress(boolean blocking) {
        // V1.5.4 防呆：必须已拿到首帧（renderingStarted）且真实观看满 15 秒才允许写入
        if (!renderingStarted || watchedMs < MIN_WATCH_MS) {
            return;
        }
        final String sSource = currentRoute != null ? safe(currentRoute.source) : source;
        final String sId = currentRoute != null ? safe(currentRoute.id) : id;
        if (sSource.length() == 0 || sId.length() == 0) {
            return;
        }
        int posSec = 0;
        int durSec = 0;
        try {
            if (player != null) {
                posSec = Math.max(0, player.getCurrentPosition() / 1000);
                durSec = Math.max(0, player.getDuration() / 1000);
            }
        } catch (Exception ignored) {
        }
        if (posSec < 1 || durSec <= 0) {
            return;
        }
        // V1.5.4 防呆：用户本次未主动拖动过进度、读到的位置却明显早于本集续播基准时，
        // 判定为续播 seek 未生效（从 0 播放），拒绝覆盖已有的旧记录。
        if (!userSeeked && resumeBasePosSec > 5 && posSec + 5 < resumeBasePosSec) {
            return;
        }
        final String sName = currentRoute != null ? safe(currentRoute.sourceName) : "";
        final String title = detailTitle.length() > 0 ? detailTitle : fallbackTitle;
        final String year = detailYear.length() > 0 ? detailYear : fallbackYear;
        try {
            JSONObject record = WatchRecord.buildRecord(title, sName, detailCover, year, episodeIndex,
                    totalEpisodes, posSec, durSec, searchTitle);
            final JSONObject body = new JSONObject();
            body.put("key", sSource + "+" + sId);
            body.put("record", record);
            Runnable task = new Runnable() {
                @Override
                public void run() {
                    try {
                        client.postJson("/api/playrecords", body);
                    } catch (Exception ignored) {
                    }
                }
            };
            if (blocking) {
                Thread t = new Thread(task);
                t.start();
                try {
                    t.join(2500L);
                } catch (InterruptedException ignored) {
                }
            } else {
                new Thread(task).start();
            }
        } catch (Exception ignored) {
        }
    }


    /** 设置倍速（MediaPlayer.setPlaybackRate 为隐藏 API，公开 API 为 PlaybackParams，仅 Android 6.0+ 可用）。 */
    private static void applyPlayerSpeed(MediaPlayer mp, float speed) {
        if (mp == null || Build.VERSION.SDK_INT < 23) {
            return;
        }
        try {
            SpeedApi23.apply(mp, speed);
        } catch (Exception ignored) {
        }
    }

    /** 独立静态类，仅在 API 23+ 才加载，避免低版本系统提前解析 PlaybackParams。 */
    private static final class SpeedApi23 {
        static void apply(MediaPlayer mp, float speed) {
            android.media.PlaybackParams params = new android.media.PlaybackParams();
            params.setSpeed(speed);
            mp.setPlaybackParams(params);
        }
    }

    private static String formatTime(int seconds) {
        if (seconds < 0) {
            seconds = 0;
        }
        int h = seconds / 3600;
        int m = (seconds % 3600) / 60;
        int s = seconds % 60;
        if (h > 0) {
            return String.format(Locale.ROOT, "%d:%02d:%02d", h, m, s);
        }
        return String.format(Locale.ROOT, "%02d:%02d", m, s);
    }

    // ==================== 实时网速（右上角常显纯文字） ====================

    private void updateNetSpeed() {
        if (tvNetSpeed == null) {
            return;
        }
        long now = SystemClock.elapsedRealtime();
        long rx = currentRxBytes();
        if (lastNetRxBytes < 0 || lastNetTimeMs == 0 || now < lastNetTimeMs) {
            lastNetRxBytes = rx;
            lastNetTimeMs = now;
            return;
        }
        long dt = now - lastNetTimeMs;
        if (dt < NET_SPEED_INTERVAL_MS) {
            return;
        }
        long delta = rx - lastNetRxBytes;
        if (delta < 0) {
            delta = 0;
        }
        double bps = delta * 1000.0 / (double) dt;
        tvNetSpeed.setText(formatNetSpeed(bps));
        lastNetRxBytes = rx;
        lastNetTimeMs = now;
    }

    private static long currentRxBytes() {
        long rx = TrafficStats.UNSUPPORTED;
        try {
            rx = TrafficStats.getUidRxBytes(android.os.Process.myUid());
        } catch (Throwable ignored) {
        }
        if (rx == TrafficStats.UNSUPPORTED || rx < 0) {
            try {
                rx = TrafficStats.getTotalRxBytes();
            } catch (Throwable ignored) {
            }
        }
        return rx < 0 ? 0 : rx;
    }

    private static String formatNetSpeed(double bytesPerSec) {
        if (bytesPerSec >= 1024.0 * 1024.0) {
            return String.format(Locale.ROOT, "%.2fMB/s", bytesPerSec / (1024.0 * 1024.0));
        }
        if (bytesPerSec >= 1024.0) {
            return String.format(Locale.ROOT, "%.0fKB/s", bytesPerSec / 1024.0);
        }
        if (bytesPerSec >= 100.0) {
            return String.format(Locale.ROOT, "%.1fKB/s", bytesPerSec / 1024.0);
        }
        return "0KB/s";
    }

    // ==================== 手势 ====================

    private final class GestureListener implements View.OnTouchListener {
        @Override
        public boolean onTouch(View v, MotionEvent event) {
            int action = event.getActionMasked();
            if (action == MotionEvent.ACTION_DOWN) {
                gDownX = event.getX();
                gDownY = event.getY();
                gDownTime = SystemClock.uptimeMillis();
                gMode = G_NONE;
                gMoved = false;
                gLongFired = false;
                gLongActive = false;
                handler.removeCallbacks(longPressRunnable);
                if (!locked && player != null && prepared) {
                    handler.postDelayed(longPressRunnable, 420L);
                }
                return true;
            }
            if (action == MotionEvent.ACTION_MOVE) {
                if (locked) {
                    return true;
                }
                float dx = event.getX() - gDownX;
                float dy = event.getY() - gDownY;
                if (gLongActive) {
                    return true;
                }
                if (!gMoved) {
                    if (Math.hypot(dx, dy) <= touchSlop) {
                        return true;
                    }
                    gMoved = true;
                    handler.removeCallbacks(longPressRunnable);
                    if (Math.abs(dx) > Math.abs(dy)) {
                        gMode = G_SEEK;
                        gSeekStart = lastPosSec;
                        gSeekTarget = gSeekStart;
                        // V1.5.6：横滑开始即拉起底部控制栏并显示进度条，拖动过程实时跟随（不自动隐藏）
                        beginGestureSeekPreview();
                    } else {
                        boolean leftHalf = gDownX < gestureLayer.getWidth() / 2f;
                        gMode = leftHalf ? G_BRIGHTNESS : G_VOLUME;
                        if (gMode == G_VOLUME && audioManager != null) {
                            gStartVol = audioManager.getStreamVolume(AudioManager.STREAM_MUSIC);
                        }
                        if (gMode == G_BRIGHTNESS) {
                            gStartBright = brightness;
                        }
                    }
                }
                if (gMode == G_SEEK) {
                    int w = Math.max(1, gestureLayer.getWidth());
                    int delta = Math.round(dx / (float) w * 90f);
                    int dur = lastDurSec;
                    if (dur <= 0) {
                        try {
                            dur = player == null ? 0 : player.getDuration() / 1000;
                        } catch (Exception ignored) {
                        }
                    }
                    int target = Math.max(0, Math.min(dur > 1 ? dur - 1 : 0, gSeekStart + delta));
                    gSeekTarget = target;
                    int realDelta = target - gSeekStart;
                    // V1.5.6：只更新预览进度（进度条 + 时间 + HUD），松手时才真正 seekTo
                    updateGestureSeekPreview(target, dur);
                    // V1.5.12：屏幕中央 HUD 附带实时进度条，拖动过程中持续可见
                    showSeekHud(realDelta, target, dur, 900L);
                } else if (gMode == G_VOLUME && audioManager != null) {
                    int max = Math.max(1, audioManager.getStreamMaxVolume(AudioManager.STREAM_MUSIC));
                    int h = Math.max(1, gestureLayer.getHeight());
                    int nv = Math.round(gStartVol - dy / (h * 0.55f) * max);
                    nv = Math.max(0, Math.min(max, nv));
                    try {
                        audioManager.setStreamVolume(AudioManager.STREAM_MUSIC, nv, 0);
                    } catch (Exception ignored) {
                    }
                    updateVolumeButton();
                    showHud(nv == 0 ? GlyphView.ICON_MUTE : GlyphView.ICON_VOLUME,
                            "音量 " + Math.round(nv * 100f / max) + "%", null, 900L);
                } else if (gMode == G_BRIGHTNESS) {
                    int h = Math.max(1, gestureLayer.getHeight());
                    float nb = gStartBright - dy / (h * 0.55f);
                    nb = Math.max(0.02f, Math.min(1f, nb));
                    setBrightness(nb);
                    showHud(GlyphView.ICON_BRIGHTNESS, "亮度 " + Math.round(nb * 100f) + "%", null, 900L);
                }
                return true;
            }
            if (action == MotionEvent.ACTION_UP || action == MotionEvent.ACTION_CANCEL) {
                boolean cancel = action == MotionEvent.ACTION_CANCEL;
                handler.removeCallbacks(longPressRunnable);
                if (locked) {
                    if (!cancel && !gMoved && SystemClock.uptimeMillis() - gDownTime < 300) {
                        // V1.5.39：锁定后点击屏幕重新显示锁图标（随后自动消失）
                        showLockIcon(true);
                        showHud(GlyphView.ICON_LOCK, "屏幕已锁定", "点击锁图标解锁");
                    }
                    gMode = G_NONE;
                    return true;
                }
                if (gLongActive) {
                    gLongActive = false;
                    gLongFired = false;
                    try {
                        if (player != null && prepared) {
                            applyPlayerSpeed(player, currentSpeed);
                        }
                    } catch (Exception ignored) {
                    }
                    showHud(GlyphView.ICON_FF, "已恢复 " + formatSpeedLabel(currentSpeed), null);
                    gMode = G_NONE;
                    return true;
                }
                if (gLongFired) {
                    gLongFired = false;
                    gMode = G_NONE;
                    return true;
                }
                if (cancel) {
                    if (gMode == G_SEEK) {
                        endGestureSeekPreview();
                    }
                    gMode = G_NONE;
                    return true;
                }
                if (gMode == G_SEEK) {
                    gMode = G_NONE;
                    scrubbing = false;
                    seekToTarget(gSeekTarget);
                    return true;
                }
                if (gMode == G_VOLUME || gMode == G_BRIGHTNESS) {
                    gMode = G_NONE;
                    scheduleAutoHide();
                    return true;
                }
                if (gMode == G_NONE && !gMoved) {
                    long pressDur = SystemClock.uptimeMillis() - gDownTime;
                    if (pressDur < 320) {
                        long now = SystemClock.uptimeMillis();
                        if (gLastTapTime > 0 && now - gLastTapTime < 300) {
                            gLastTapTime = 0;
                            handler.removeCallbacks(singleTapRunnable);
                            togglePause();
                        } else {
                            gLastTapTime = now;
                            handler.postDelayed(singleTapRunnable, 300);
                        }
                    }
                }
                return true;
            }
            return true;
        }
    }

    // ==================== 沉浸式全屏 ====================

    @SuppressWarnings("deprecation")
    private void enterImmersiveFullscreen() {
        try {
            if (Build.VERSION.SDK_INT >= 30) {
                getWindow().setDecorFitsSystemWindows(false);
                android.view.WindowInsetsController controller = getWindow().getInsetsController();
                if (controller != null) {
                    controller.hide(android.view.WindowInsets.Type.statusBars()
                            | android.view.WindowInsets.Type.navigationBars());
                    controller.setSystemBarsBehavior(
                            android.view.WindowInsetsController.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE);
                }
            } else {
                getWindow().getDecorView().setSystemUiVisibility(
                        View.SYSTEM_UI_FLAG_FULLSCREEN
                                | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                                | View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
                                | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
                                | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
                                | View.SYSTEM_UI_FLAG_LAYOUT_STABLE);
            }
        } catch (Exception ignored) {
        }
    }

    @Override
    public void onWindowFocusChanged(boolean hasFocus) {
        super.onWindowFocusChanged(hasFocus);
        if (hasFocus) {
            enterImmersiveFullscreen();
        }
    }

    // ==================== 原视频比例显示（V1.5.5） ====================

    /**
     * 记录视频原始宽高并按比例适配播放区域；同时显式设置缩放模式为「完整适配（不裁切）」。
     * 这里不依赖播放器的默认缩放行为（默认会把画面拉伸铺满整个 Surface，宽高比不同的片源看起来被放大），
     * 而是把 SurfaceView 本身缩到播放区域内与视频等比例的最大矩形并居中，剩余部分由黑色背景填充，
     * 这样无论机型默认是拉伸还是裁切，画面都严格保持原始比例完整显示。
     */
    private void applyVideoAspect(MediaPlayer mp, int width, int height) {
        if (mp != null && Build.VERSION.SDK_INT >= 16) {
            try {
                mp.setVideoScalingMode(MediaPlayer.VIDEO_SCALING_MODE_SCALE_TO_FIT);
            } catch (Exception ignored) {
            }
        }
        if (width <= 0 || height <= 0) {
            return;
        }
        videoWidth = width;
        videoHeight = height;
        applyVideoFitLayout();
    }

    private void applyVideoFitLayout() {
        if (videoWidth <= 0 || videoHeight <= 0 || rootView == null || surfaceView == null) {
            return;
        }
        int cw = rootView.getWidth();
        int ch = rootView.getHeight();
        if (cw <= 0 || ch <= 0) {
            return;
        }
        float scale = Math.min((float) cw / (float) videoWidth, (float) ch / (float) videoHeight);
        int targetW = Math.max(1, Math.round(videoWidth * scale));
        int targetH = Math.max(1, Math.round(videoHeight * scale));
        ViewGroup.LayoutParams lp = surfaceView.getLayoutParams();
        if (!(lp instanceof FrameLayout.LayoutParams)) {
            return;
        }
        FrameLayout.LayoutParams flp = (FrameLayout.LayoutParams) lp;
        if (flp.width == targetW && flp.height == targetH && flp.gravity == Gravity.CENTER) {
            return;
        }
        flp.width = targetW;
        flp.height = targetH;
        flp.gravity = Gravity.CENTER;
        surfaceView.setLayoutParams(flp);
    }

    // ==================== 生命周期 ====================

    @Override
    public void surfaceCreated(SurfaceHolder holder) {
        surfaceReady = true;
        if (restartAfterSurface && currentRoute != null) {
            int resume = restartPosSec;
            restartAfterSurface = false;
            pendingRoute = null;
            initialStarted = true;
            startPlayback(currentRoute, resume, false);
        } else {
            maybeStartInitial();
        }
    }

    @Override
    public void surfaceChanged(SurfaceHolder holder, int format, int width, int height) {
    }

    @Override
    public void surfaceDestroyed(SurfaceHolder holder) {
        surfaceReady = false;
        if (player != null) {
            try {
                lastPosSec = Math.max(0, player.getCurrentPosition() / 1000);
            } catch (Exception ignored) {
            }
            if (currentRoute != null) {
                pendingRoute = currentRoute;
                initialStarted = false;
            }
            releasePlayer();
            restartAfterSurface = true;
            restartPosSec = lastPosSec;
        }
    }

    @Override
    protected void onPause() {
        super.onPause();
        if (watchedMs >= MIN_WATCH_MS) {
            saveProgress(true);
        }
        handler.removeCallbacks(autoHideRunnable);
        pausedByLifecycle = false;
        try {
            if (player != null && player.isPlaying()) {
                player.pause();
                pausedByLifecycle = true;
                updatePlayButtonIcon();
            }
        } catch (Exception ignored) {
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        try {
            if (pausedByLifecycle && player != null && prepared && renderingStarted && !player.isPlaying()) {
                player.start();
                updatePlayButtonIcon();
            }
        } catch (Exception ignored) {
        }
        pausedByLifecycle = false;
        lastNetTimeMs = 0L;
        updateVolumeButton();
    }

    @Override
    public void onBackPressed() {
        if (panelMode != PANEL_NONE) {
            hidePanel();
            return;
        }
        if (controlsVisible && !locked) {
            hideControls(true);
            return;
        }
        super.onBackPressed();
    }

    @Override
    protected void onDestroy() {
        handler.removeCallbacks(ticker);
        handler.removeCallbacks(autoHideRunnable);
        handler.removeCallbacks(lockIconHideRunnable);
        handler.removeCallbacks(hudHideRunnable);
        handler.removeCallbacks(singleTapRunnable);
        handler.removeCallbacks(longPressRunnable);
        if (watchedMs >= MIN_WATCH_MS) {
            saveProgress(true);
        }
        releasePlayer();
        super.onDestroy();
    }
}
