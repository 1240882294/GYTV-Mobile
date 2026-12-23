package com.gytv.mobile;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.Dialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.InputType;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.widget.AdapterView;
import android.widget.BaseAdapter;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import java.util.List;

/**
 * 手机端 V1.5.2 独立设置界面：
 *  - 顶部返回 + 标题；账号与版本卡片（版本号 / 当前账号 / 海报缓存 / 缓冲模式；V1.5.7 起不再显示服务器地址）
 *  - 功能模块：检查更新、切换缓冲模式、设置海报缓存上限、清理海报缓存
 *  - 页面最下方：退出登录（确认后清除会话并返回登录界面）
 */
public class SettingsActivity extends Activity {

    private ApiClient client;
    private String appliedThemeId;
    private TextView[] themeButtons;
    private TextView tvThemeDesc;
    private TextView tvVersion;
    private TextView tvAccount;
    private TextView tvCache;
    private TextView tvBuffer;

    private final Handler main = new Handler(Looper.getMainLooper());

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        AppLog.init(this, ApiClient.versionName(this));
        client = new ApiClient(this);
                setContentView(R.layout.activity_settings);
        UiInsets.apply(this, findViewById(R.id.root_settings));
        LinearLayout rootSettings = (LinearLayout) findViewById(R.id.root_settings);
        for (int i = 0; i < rootSettings.getChildCount(); i++) {
            UiAnim.fadeInUp(rootSettings.getChildAt(i), i * 60L);
        }

        tvVersion = (TextView) findViewById(R.id.tv_version);
        tvAccount = (TextView) findViewById(R.id.tv_account);
        tvCache = (TextView) findViewById(R.id.tv_cache);
        tvBuffer = (TextView) findViewById(R.id.tv_buffer);
        themeButtons = new TextView[] {
                (TextView) findViewById(R.id.btn_theme_a),
                (TextView) findViewById(R.id.btn_theme_b),
                (TextView) findViewById(R.id.btn_theme_c)
        };
        tvThemeDesc = (TextView) findViewById(R.id.tv_theme_desc);
        for (int i = 0; i < themeButtons.length; i++) {
            final String themeId = i == 0 ? ThemeManager.THEME_A
                    : (i == 1 ? ThemeManager.THEME_B : ThemeManager.THEME_C);
            themeButtons[i].setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    if (themeId.equals(ThemeManager.id(SettingsActivity.this))) {
                        return;
                    }
                    ThemeManager.setTheme(SettingsActivity.this, themeId);
                    AppLog.i("Theme", "设置主题 -> " + themeId);
                    recreate();
                }
            });
        }
        applyThemeChrome();
        updateThemeChoices();

        findViewById(R.id.btn_back).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });
        findViewById(R.id.btn_check_update).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                checkUpdate(true);
            }
        });
        findViewById(R.id.btn_buffer_mode).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showBufferModeDialog();
            }
        });
        findViewById(R.id.btn_cache_limit).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showCacheLimitDialog();
            }
        });
        findViewById(R.id.btn_clear_cache).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                confirmClearCache();
            }
        });
        findViewById(R.id.btn_logs).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showLogsDialog();
            }
        });
        findViewById(R.id.btn_logout).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                confirmLogout();
            }
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (appliedThemeId != null && !appliedThemeId.equals(ThemeManager.id(this))) {
            recreate();
            return;
        }
        refreshSummary();
    }

    /** V1.5.25：按当前主题套用设置页样式 */
    private void applyThemeChrome() {
        appliedThemeId = ThemeManager.id(this);
        ThemeManager.applyBackground(this, findViewById(R.id.root_settings));
        View back = findViewById(R.id.btn_back);
        if (back instanceof TextView) {
            ThemeManager.applySecondaryButton(this, back);
            ((TextView) back).setTextColor(ThemeManager.textPrimary(this));
        }
        View card = findViewById(R.id.settings_card);
        if (ThemeManager.isC(this)) {
            LiquidGlass.apply(card, 22f, LiquidGlassDrawable.STYLE_GLASS, 8f, true);
        } else {
            ThemeManager.applyCard(this, card, true);
        }
        if (card instanceof TextView) {
            ((TextView) card).setTextColor(ThemeManager.textPrimary(this));
        }
        int[] rows = {R.id.btn_check_update, R.id.btn_buffer_mode, R.id.btn_cache_limit,
                R.id.btn_clear_cache, R.id.btn_logs, R.id.btn_logout};
        for (int id : rows) {
            View row = findViewById(id);
            ThemeManager.applyRow(this, row);
            if (row instanceof TextView) {
                ((TextView) row).setTextColor(ThemeManager.textPrimary(this));
                ((TextView) row).setTypeface(ThemeManager.titleTypeface(this, false));
            }
        }
        int accent = ThemeManager.accent(this);
        int[] sectionIds = {R.id.tv_title_theme, R.id.tv_title_account_version, R.id.tv_title_features};
        for (int id : sectionIds) {
            TextView tv = (TextView) findViewById(id);
            if (tv != null) {
                tv.setTextColor(accent);
            }
        }
        if (tvThemeDesc != null) {
            tvThemeDesc.setTextColor(ThemeManager.textMuted(this));
        }
        if (tvVersion != null) {
            tvVersion.setTextColor(ThemeManager.textPrimary(this));
        }
        if (tvAccount != null) {
            tvAccount.setTextColor(ThemeManager.textPrimary(this));
        }
        if (tvCache != null) {
            tvCache.setTextColor(ThemeManager.textPrimary(this));
        }
        if (tvBuffer != null) {
            tvBuffer.setTextColor(ThemeManager.textPrimary(this));
        }
    }

    private void updateThemeChoices() {
        String current = ThemeManager.id(this);
        String[] ids = {ThemeManager.THEME_A, ThemeManager.THEME_B, ThemeManager.THEME_C};
        if (themeButtons != null) {
            for (int i = 0; i < themeButtons.length; i++) {
                ThemeManager.styleThemeChoice(this, themeButtons[i], ids[i].equals(current));
            }
        }
        if (tvThemeDesc != null) {
            tvThemeDesc.setText("当前：" + ThemeManager.label(current) + " · " + ThemeManager.tagline(current));
        }
    }

    private int dp(int value) {
        return (int) (value * getResources().getDisplayMetrics().density + 0.5f);
    }

    private String cacheSummary() {
        return PosterStore.formatSize(PosterStore.totalBytes(this)) + " / " + PosterStore.count(this)
                + " 张（上限 " + MobileSettings.posterCacheMb(this) + " MB）";
    }

    private void refreshSummary() {
        if (tvVersion != null) {
            tvVersion.setText(ApiClient.versionName(this));
        }
        if (tvAccount != null) {
            String user = client.getSavedUsername();
            tvAccount.setText(user.length() > 0 ? user : "未登录");
        }
        if (tvCache != null) {
            tvCache.setText(cacheSummary());
        }
        if (tvBuffer != null) {
            tvBuffer.setText(MobileSettings.bufferModeLabel(MobileSettings.bufferMode(this)));
        }
    }

    private void handleAuthExpired(Exception e) {
        if (e instanceof ApiClient.ApiException && ((ApiClient.ApiException) e).code == 401) {
            doLogout("登录已过期，请重新登录");
        }
    }

    private void doLogout(String message) {
        client.clearSession();
        Intent data = new Intent();
        data.putExtra("logout_message", message);
        setResult(RESULT_OK, data);
        finish();
    }

    // ==================== 检查更新 ====================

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
                            UpdateManager.showUpdateDialog(SettingsActivity.this, client, info);
                        } else if (interactive) {
                            Toast.makeText(SettingsActivity.this,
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
                            Toast.makeText(SettingsActivity.this, "检查更新失败：" + message, Toast.LENGTH_LONG).show();
                        }
                    });
                }
            }
        });
    }

    // ==================== 缓冲模式 / 海报缓存 ====================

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
                        MobileSettings.setBufferMode(SettingsActivity.this, modes[which]);
                        dialog.dismiss();
                        refreshSummary();
                        Toast.makeText(SettingsActivity.this, "已切换为" + MobileSettings.bufferModeLabel(modes[which]), Toast.LENGTH_SHORT).show();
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
                        MobileSettings.setPosterCacheMb(SettingsActivity.this, choices[which]);
                        PosterStore.trim(SettingsActivity.this, MobileSettings.posterCacheMaxBytes(SettingsActivity.this));
                        dialog.dismiss();
                        refreshSummary();
                        Toast.makeText(SettingsActivity.this, "海报缓存上限已设为 " + choices[which] + " MB", Toast.LENGTH_SHORT).show();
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
                        PosterStore.clear(SettingsActivity.this);
                        refreshSummary();
                        Toast.makeText(SettingsActivity.this, "海报缓存已清空", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("取消", null)
                .show();
    }

    // ==================== 运行日志 ====================

    private void showLogsDialog() {
        final View content = getLayoutInflater().inflate(R.layout.dialog_logs, null, false);
        final Dialog dialog = new Dialog(this, R.style.AppDialog);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.setContentView(content);
        dialog.setCanceledOnTouchOutside(true);

        final TextView tvContent = (TextView) content.findViewById(R.id.tv_logs_content);
        final TextView tvPath = (TextView) content.findViewById(R.id.tv_logs_path);
        final ScrollView scroll = (ScrollView) content.findViewById(R.id.scroll_logs);
        final Runnable refresh = new Runnable() {
            @Override
            public void run() {
                tvContent.setText(AppLog.readTail(SettingsActivity.this));
                tvPath.setText(AppLog.logDirPath(SettingsActivity.this) + "/gytv.log · "
                        + PosterStore.formatSize(AppLog.logSize(SettingsActivity.this)));
                scroll.post(new Runnable() {
                    @Override
                    public void run() {
                        scroll.fullScroll(View.FOCUS_DOWN);
                    }
                });
            }
        };
        refresh.run();

        content.findViewById(R.id.btn_logs_copy).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                boolean ok = AppLog.copyToClipboard(SettingsActivity.this,
                        AppLog.readTail(SettingsActivity.this));
                Toast.makeText(SettingsActivity.this,
                        ok ? "日志已复制到剪贴板" : "复制失败", Toast.LENGTH_SHORT).show();
            }
        });
        content.findViewById(R.id.btn_logs_clear).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                AppLog.clear(SettingsActivity.this);
                refresh.run();
                Toast.makeText(SettingsActivity.this, "日志已清空", Toast.LENGTH_SHORT).show();
            }
        });
        content.findViewById(R.id.btn_logs_close).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                dialog.dismiss();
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

    // ==================== 退出登录 ====================

    private void confirmLogout() {
        final String user = client.getSavedUsername();
        String message = user.length() > 0
                ? "确定退出账号「" + user + "」吗？退出后需要重新输入用户名和密码登录。"
                : "确定退出登录吗？";
        new AlertDialog.Builder(this)
                .setTitle("退出登录")
                .setMessage(message)
                .setPositiveButton("退出登录", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        doLogout("已退出登录");
                    }
                })
                .setNegativeButton("取消", null)
                .show();
    }
}
