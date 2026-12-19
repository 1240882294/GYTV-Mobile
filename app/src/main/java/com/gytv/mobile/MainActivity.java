package com.gytv.mobile;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.InputType;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.BaseAdapter;
import android.widget.Button;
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
 * GYTV Android 手机 客户端 V1.3.3（V 前缀版本线 / 固定发布签名）
 *  - 首页：顶栏为应用名 + 搜索框（紧邻设置/用户）；下方为「最近播放 / 热门电影 / 热门剧集 / 热门综艺 / 今日新番」功能按键，
 *    点击按键切换对应入口数据（最近播放走 /api/playrecords，其余走 /api/home），海报以三列网格展示
 *  - 登录页固定服务器 https://tv.jypp.top:6433，仅需输入用户名和密码
 *  - 右上角：设置（版本/服务器/账号/海报缓存/缓冲模式、清理缓存、切换账号、检查更新）与用户管理（点击切换 / 长按删除 / 添加）
 *  - 海报本地缓存（PosterStore，容量上限自动淘汰最旧海报），最近观看海报自动预取
 *  - 启动自动检查远程更新（/api/ota/check），以后全部通过服务器 OTA 推送
 */
public class MainActivity extends Activity {

    private ApiClient client;
    private View setupPanel;
    private View mainPanel;
    private EditText etUsername;
    private EditText etPassword;
    private TextView tvSetupMessage;
    private static final int TAB_RECORDS = 0;
    private static final int TAB_MOVIES = 1;
    private static final int TAB_TV = 2;
    private static final int TAB_VARIETY = 3;
    private static final int TAB_BANGUMI = 4;

    private GridView gvContent;
    private TextView tvEmpty;
    private Button[] tabButtons;
    private int activeTab = TAB_RECORDS;
    private PosterGridAdapter gridAdapter;
    private final List<GridEntry> gridItems = new ArrayList<GridEntry>();

    private final List<WatchRecord> records = new ArrayList<WatchRecord>();
    private HomeRepository.Page homePage;
    private boolean otaChecked = false;
    private boolean loadingRecords = false;
    private boolean loadingHome = false;
    private final Handler main = new Handler(Looper.getMainLooper());

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        client = new ApiClient(this);
        setContentView(R.layout.activity_main);

        setupPanel = findViewById(R.id.setup_panel);
        mainPanel = findViewById(R.id.main_panel);
        etUsername = (EditText) findViewById(R.id.et_username);
        etPassword = (EditText) findViewById(R.id.et_password);
        tvSetupMessage = (TextView) findViewById(R.id.tv_setup_message);
        gvContent = (GridView) findViewById(R.id.gv_content);
        tvEmpty = (TextView) findViewById(R.id.tv_empty);
        gridAdapter = new PosterGridAdapter();
        gvContent.setAdapter(gridAdapter);
        gvContent.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                if (position < 0 || position >= gridItems.size()) {
                    return;
                }
                GridEntry entry = gridItems.get(position);
                if (entry.record != null) {
                    openRecord(entry.record);
                } else if (entry.item != null) {
                    openProgram(entry.item);
                }
            }
        });
        tabButtons = new Button[] {
                (Button) findViewById(R.id.tab_records),
                (Button) findViewById(R.id.tab_movies),
                (Button) findViewById(R.id.tab_tv),
                (Button) findViewById(R.id.tab_variety),
                (Button) findViewById(R.id.tab_bangumi)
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
            }
        });
        findViewById(R.id.btn_settings).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showSettingsDialog();
            }
        });
        findViewById(R.id.btn_users).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showUsersDialog();
            }
        });

        PosterStore.trim(this, MobileSettings.posterCacheMaxBytes(this));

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
    protected void onResume() {
        super.onResume();
        UpdateManager.retryPendingInstall(this);
        if (client.hasSession() && mainPanel.getVisibility() == View.VISIBLE) {
            refreshAll(true);
        }
        if (!otaChecked) {
            checkUpdate(false);
            otaChecked = true;
        }
    }

    private int dp(int value) {
        return (int) (value * getResources().getDisplayMetrics().density + 0.5f);
    }

    private void showSetup(String message) {
        setupPanel.setVisibility(View.VISIBLE);
        mainPanel.setVisibility(View.GONE);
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
    }

    private String cacheSummary() {
        return PosterStore.formatSize(PosterStore.totalBytes(this)) + " / " + PosterStore.count(this)
                + " 张（上限 " + MobileSettings.posterCacheMb(this) + " MB）";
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
                    runOnUiThread(new Runnable() {
                        @Override
                        public void run() {
                            showMain();
                            refreshAll(false);
                            checkUpdate(false);
                            otaChecked = true;
                        }
                    });
                } catch (final Exception e) {
                    runOnUiThread(new Runnable() {
                        @Override
                        public void run() {
                            tvSetupMessage.setText("登录失败：" + (e.getMessage() == null ? "网络错误" : e.getMessage()));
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

    private void handleAuthExpired(Exception e) {
        if (e instanceof ApiClient.ApiException && ((ApiClient.ApiException) e).code == 401) {
            client.clearSession();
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
        new Thread(new Runnable() {
            @Override
            public void run() {
                try {
                    final JSONObject root = client.getJson("/api/playrecords");
                    final List<WatchRecord> parsed = WatchRecord.parseAll(root);
                    runOnUiThread(new Runnable() {
                        @Override
                        public void run() {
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
                    runOnUiThread(new Runnable() {
                        @Override
                        public void run() {
                            loadingRecords = false;
                            handleAuthExpired(e);
                            if (!silent) {
                                Toast.makeText(MainActivity.this, "加载观看记录失败：" + (e.getMessage() == null ? "网络错误" : e.getMessage()), Toast.LENGTH_SHORT).show();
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
            if (r.cover != null && r.cover.length() > 0) {
                urls.add(r.cover);
            }
        }
        if (!urls.isEmpty()) {
            PosterStore.prefetchRecent(getApplicationContext(), client, urls, 16);
        }
    }

    // ==================== 分类内容网格 ====================

    private static final class GridEntry {
        String title = "";
        String meta = "";
        String poster = "";
        WatchRecord record;
        HomeRepository.Item item;
    }

    private void selectTab(int index) {
        if (index < 0 || index >= tabButtons.length) {
            return;
        }
        activeTab = index;
        for (int i = 0; i < tabButtons.length; i++) {
            boolean selected = i == index;
            tabButtons[i].setBackgroundResource(selected ? R.drawable.tab_selected_bg : R.drawable.tab_bg);
            tabButtons[i].setTextColor(selected ? 0xFFFFFFFF : 0xFFD7E1EC);
        }
        if (index != TAB_RECORDS && homePage == null && !loadingHome) {
            loadHome(true);
        }
        renderActiveTab();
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
                if (r.totalTime > 0) {
                    int percent = (int) Math.min(100, r.playTime * 100 / Math.max(1, r.totalTime));
                    meta.append(" · ").append(percent).append("%");
                }
                if (r.sourceName != null && r.sourceName.length() > 0) {
                    meta.append(" · ").append(r.sourceName);
                }
                entry.meta = meta.toString();
                entry.poster = r.cover;
                entry.record = r;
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
                    entry.item = item;
                    gridItems.add(entry);
                }
            }
            String tip = (homePage == null && loadingHome) ? "正在加载…" : "暂无数据";
            showEmpty(gridItems.isEmpty(), tip);
        }
        gridAdapter.notifyDataSetChanged();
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
            }
            GridEntry entry = gridItems.get(position);
            TextView tvTitle = (TextView) card.findViewById(R.id.tv_poster_title);
            TextView tvMeta = (TextView) card.findViewById(R.id.tv_poster_meta);
            ImageView ivPoster = (ImageView) card.findViewById(R.id.iv_poster);
            tvTitle.setText(entry.title);
            tvMeta.setText(entry.meta);
            PosterLoader.load(MainActivity.this, client, entry.poster, ivPoster, dp(104), dp(144));
            return card;
        }
    }

    // ==================== 首页热门 ====================

    private void loadHome(final boolean silent) {
        if (!client.hasSession() || loadingHome) {
            return;
        }
        loadingHome = true;
        new Thread(new Runnable() {
            @Override
            public void run() {
                try {
                    final HomeRepository.Page page = HomeRepository.fetch(client, 20);
                    runOnUiThread(new Runnable() {
                        @Override
                        public void run() {
                            loadingHome = false;
                            homePage = page;
                            if (activeTab != TAB_RECORDS) {
                                renderActiveTab();
                            }
                        }
                    });
                } catch (final Exception e) {
                    runOnUiThread(new Runnable() {
                        @Override
                        public void run() {
                            loadingHome = false;
                            handleAuthExpired(e);
                            if (activeTab != TAB_RECORDS) {
                                renderActiveTab();
                            }
                            if (!silent) {
                                Toast.makeText(MainActivity.this, "加载首页热门失败：" + (e.getMessage() == null ? "网络错误" : e.getMessage()), Toast.LENGTH_SHORT).show();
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
    }

    // ==================== 设置 ====================

    private void showSettingsDialog() {
        final String bufferLabel = MobileSettings.bufferModeLabel(MobileSettings.bufferMode(this));
        String details = "版本：" + ApiClient.versionName(this)
                + "\n服务器：" + client.getBaseUrl()
                + "\n账号：" + (client.getSavedUsername().length() > 0 ? client.getSavedUsername() : "未登录")
                + "\n海报缓存：" + cacheSummary()
                + "\n缓冲模式：" + bufferLabel;
        final String[] items = new String[] {
                "切换缓冲模式",
                "设置海报缓存上限",
                "清理海报缓存",
                "切换账号 / 重新登录",
                "检查更新"
        };
        new AlertDialog.Builder(this)
                .setTitle("设置")
                .setMessage(details)
                .setItems(items, new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        if (which == 0) {
                            showBufferModeDialog();
                        } else if (which == 1) {
                            showCacheLimitDialog();
                        } else if (which == 2) {
                            confirmClearCache();
                        } else if (which == 3) {
                            client.clearSession();
                            showSetup("请重新登录");
                        } else if (which == 4) {
                            checkUpdate(true);
                        }
                    }
                })
                .setNegativeButton("关闭", null)
                .show();
    }

    private void showBufferModeDialog() {
        final String[] modes = new String[] { MobileSettings.BUFFER_STANDARD, MobileSettings.BUFFER_ENHANCED, MobileSettings.BUFFER_MAX };
        final String[] labels = new String[] {
                "默认模式（标准缓冲，适合大多数网络）",
                "增强模式（1.5 倍缓冲，适合普通家庭网络）",
                "强力模式（3 倍大缓冲，适合不稳定网络）"
        };
        int checked = 0;
        String current = MobileSettings.bufferMode(this);
        for (int i = 0; i < modes.length; i++) {
            if (modes[i].equals(current)) {
                checked = i;
            }
        }
        new AlertDialog.Builder(this)
                .setTitle("播放缓冲模式")
                .setSingleChoiceItems(labels, checked, new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        MobileSettings.setBufferMode(MainActivity.this, modes[which]);
                        dialog.dismiss();
                        Toast.makeText(MainActivity.this, "已切换为" + MobileSettings.bufferModeLabel(modes[which]), Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("取消", null)
                .show();
    }

    private void showCacheLimitDialog() {
        final int[] choices = MobileSettings.CACHE_MB_CHOICES;
        final String[] labels = new String[choices.length];
        int checked = 0;
        int current = MobileSettings.posterCacheMb(this);
        for (int i = 0; i < choices.length; i++) {
            labels[i] = choices[i] + " MB";
            if (choices[i] == current) {
                checked = i;
            }
        }
        new AlertDialog.Builder(this)
                .setTitle("海报缓存上限（超出后自动删除最久未使用的海报）")
                .setSingleChoiceItems(labels, checked, new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        MobileSettings.setPosterCacheMb(MainActivity.this, choices[which]);
                        PosterStore.trim(MainActivity.this, MobileSettings.posterCacheMaxBytes(MainActivity.this));
                        dialog.dismiss();
                        Toast.makeText(MainActivity.this, "海报缓存上限已设为 " + choices[which] + " MB", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("取消", null)
                .show();
    }

    private void confirmClearCache() {
        new AlertDialog.Builder(this)
                .setTitle("清理海报缓存")
                .setMessage("将删除本地已缓存的 " + PosterStore.count(this) + " 张海报（"
                        + PosterStore.formatSize(PosterStore.totalBytes(this)) + "），下次浏览时会重新下载。")
                .setPositiveButton("清理", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        PosterStore.clear(MainActivity.this);
                        Toast.makeText(MainActivity.this, "海报缓存已清空", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("取消", null)
                .show();
    }

    // ==================== 用户管理 ====================

    private void showUsersDialog() {
        new Thread(new Runnable() {
            @Override
            public void run() {
                try {
                    final UserManager.Snapshot snapshot = UserManager.fetch(client);
                    runOnUiThread(new Runnable() {
                        @Override
                        public void run() {
                            displayUsersDialog(snapshot);
                        }
                    });
                } catch (final Exception e) {
                    runOnUiThread(new Runnable() {
                        @Override
                        public void run() {
                            handleAuthExpired(e);
                            Toast.makeText(MainActivity.this, "读取用户列表失败：" + (e.getMessage() == null ? "网络错误" : e.getMessage()), Toast.LENGTH_LONG).show();
                        }
                    });
                }
            }
        }).start();
    }

    private void displayUsersDialog(final UserManager.Snapshot snapshot) {
        final List<UserManager.User> users = snapshot.users;
        ListView lv = new ListView(this);
        lv.setAdapter(new UserAdapter(users));
        lv.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                if (position < 0 || position >= users.size()) {
                    return;
                }
                switchToUser(users.get(position));
            }
        });
        lv.setOnItemLongClickListener(new AdapterView.OnItemLongClickListener() {
            @Override
            public boolean onItemLongClick(AdapterView<?> parent, View view, int position, long id) {
                if (position < 0 || position >= users.size()) {
                    return true;
                }
                confirmDeleteUser(users.get(position));
                return true;
            }
        });
        new AlertDialog.Builder(this)
                .setTitle("用户管理（点击切换账号 · 长按用户删除）")
                .setView(lv)
                .setPositiveButton("添加用户", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        showAddUserDialog();
                    }
                })
                .setNegativeButton("关闭", null)
                .show();
    }

    private class UserAdapter extends BaseAdapter {
        private final List<UserManager.User> list;

        UserAdapter(List<UserManager.User> list) {
            this.list = list;
        }

        @Override
        public int getCount() {
            return list.size();
        }

        @Override
        public Object getItem(int position) {
            return list.get(position);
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
                tv = new TextView(MainActivity.this);
                tv.setBackgroundResource(R.drawable.poster_card_bg);
                tv.setFocusable(true);
                tv.setFocusableInTouchMode(true);
                tv.setPadding(dp(18), dp(14), dp(18), dp(14));
                tv.setTextSize(18);
                tv.setTextColor(0xFFFFFFFF);
            }
            tv.setText(list.get(position).label());
            return tv;
        }
    }

    private void switchToUser(final UserManager.User user) {
        if (user.isCurrent) {
            Toast.makeText(this, "当前已是用户 " + user.username, Toast.LENGTH_SHORT).show();
            return;
        }
        final EditText et = new EditText(this);
        et.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
        et.setHint("输入 " + user.username + " 的密码");
        et.setSingleLine(true);
        new AlertDialog.Builder(this)
                .setTitle("切换到用户 " + user.username)
                .setView(et)
                .setPositiveButton("登录切换", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        final String password = et.getText().toString();
                        if (password.length() == 0) {
                            Toast.makeText(MainActivity.this, "请输入密码", Toast.LENGTH_SHORT).show();
                            return;
                        }
                        doSwitchUser(user.username, password);
                    }
                })
                .setNegativeButton("取消", null)
                .show();
    }

    private void doSwitchUser(final String targetUsername, final String password) {
        final String oldUsername = client.getSavedUsername();
        client.configure(client.getBaseUrl(), targetUsername);
        new Thread(new Runnable() {
            @Override
            public void run() {
                try {
                    client.login(targetUsername, password);
                    runOnUiThread(new Runnable() {
                        @Override
                        public void run() {
                            showMain();
                            refreshAll(true);
                            Toast.makeText(MainActivity.this, "已切换到用户 " + targetUsername, Toast.LENGTH_SHORT).show();
                        }
                    });
                } catch (final Exception e) {
                    client.configure(client.getBaseUrl(), oldUsername);
                    runOnUiThread(new Runnable() {
                        @Override
                        public void run() {
                            Toast.makeText(MainActivity.this, "切换失败：" + (e.getMessage() == null ? "网络错误" : e.getMessage()), Toast.LENGTH_LONG).show();
                        }
                    });
                }
            }
        }).start();
    }

    private void confirmDeleteUser(final UserManager.User user) {
        if (user.isCurrent) {
            Toast.makeText(this, "不能删除当前登录用户，请先切换到其它账号", Toast.LENGTH_LONG).show();
            return;
        }
        new AlertDialog.Builder(this)
                .setTitle("删除用户")
                .setMessage("确定删除用户「" + user.username + "」吗？该操作不可恢复。")
                .setPositiveButton("删除", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        doDeleteUser(user.username);
                    }
                })
                .setNegativeButton("取消", null)
                .show();
    }

    private void doDeleteUser(final String username) {
        new Thread(new Runnable() {
            @Override
            public void run() {
                try {
                    UserManager.deleteUser(client, username);
                    runOnUiThread(new Runnable() {
                        @Override
                        public void run() {
                            Toast.makeText(MainActivity.this, "已删除用户 " + username, Toast.LENGTH_SHORT).show();
                            showUsersDialog();
                        }
                    });
                } catch (final Exception e) {
                    runOnUiThread(new Runnable() {
                        @Override
                        public void run() {
                            Toast.makeText(MainActivity.this, "删除失败：" + UserManager.friendlyError(e, "操作失败"), Toast.LENGTH_LONG).show();
                        }
                    });
                }
            }
        }).start();
    }

    private void showAddUserDialog() {
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(dp(24), dp(12), dp(24), dp(4));
        final EditText etName = new EditText(this);
        etName.setHint("新用户名");
        etName.setSingleLine(true);
        final EditText etPwd = new EditText(this);
        etPwd.setHint("新用户密码");
        etPwd.setSingleLine(true);
        etPwd.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
        box.addView(etName);
        box.addView(etPwd);
        new AlertDialog.Builder(this)
                .setTitle("添加用户（仅站长/管理员可用）")
                .setView(box)
                .setPositiveButton("创建", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        final String name = etName.getText().toString().trim();
                        final String pwd = etPwd.getText().toString();
                        if (name.length() == 0 || pwd.length() == 0) {
                            Toast.makeText(MainActivity.this, "请填写用户名和密码", Toast.LENGTH_SHORT).show();
                            return;
                        }
                        new Thread(new Runnable() {
                            @Override
                            public void run() {
                                try {
                                    UserManager.addUser(client, name, pwd);
                                    runOnUiThread(new Runnable() {
                                        @Override
                                        public void run() {
                                            Toast.makeText(MainActivity.this, "已添加用户 " + name, Toast.LENGTH_SHORT).show();
                                            showUsersDialog();
                                        }
                                    });
                                } catch (final Exception e) {
                                    runOnUiThread(new Runnable() {
                                        @Override
                                        public void run() {
                                            Toast.makeText(MainActivity.this, "添加失败：" + UserManager.friendlyError(e, "操作失败"), Toast.LENGTH_LONG).show();
                                        }
                                    });
                                }
                            }
                        }).start();
                    }
                })
                .setNegativeButton("取消", null)
                .show();
    }

    // ==================== 更新与播放 ====================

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

    private void openRecord(WatchRecord record) {
        Intent intent = new Intent(this, PlayerActivity.class);
        intent.putExtra("source", record.source);
        intent.putExtra("id", record.id);
        intent.putExtra("title", record.title);
        intent.putExtra("year", record.year);
        intent.putExtra("episode_index", record.index);
        intent.putExtra("play_time", record.playTime);
        intent.putExtra("search_title", record.searchTitle);
        startActivity(intent);
    }
}
