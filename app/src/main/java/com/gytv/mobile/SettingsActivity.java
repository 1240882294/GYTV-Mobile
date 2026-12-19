package com.gytv.mobile;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.InputType;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.BaseAdapter;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import java.util.List;

/**
 * 手机端 V1.3.5 独立设置界面：
 *  - 顶部返回 + 标题；账号与版本卡片（版本号 / 服务器 / 当前账号 / 海报缓存 / 缓冲模式）
 *  - 功能模块：检查更新、切换缓冲模式、设置海报缓存上限、清理海报缓存、切换账号 / 重新登录、账号管理
 *  - 页面最下方：退出登录（确认后清除会话并返回登录界面）
 */
public class SettingsActivity extends Activity {

    private ApiClient client;
    private TextView tvVersion;
    private TextView tvServer;
    private TextView tvAccount;
    private TextView tvCache;
    private TextView tvBuffer;

    private final Handler main = new Handler(Looper.getMainLooper());

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        client = new ApiClient(this);
        setContentView(R.layout.activity_settings);
        UiInsets.apply(this, findViewById(R.id.root_settings));
        LinearLayout rootSettings = (LinearLayout) findViewById(R.id.root_settings);
        for (int i = 0; i < rootSettings.getChildCount(); i++) {
            UiAnim.fadeInUp(rootSettings.getChildAt(i), i * 60L);
        }

        tvVersion = (TextView) findViewById(R.id.tv_version);
        tvServer = (TextView) findViewById(R.id.tv_server);
        tvAccount = (TextView) findViewById(R.id.tv_account);
        tvCache = (TextView) findViewById(R.id.tv_cache);
        tvBuffer = (TextView) findViewById(R.id.tv_buffer);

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
        findViewById(R.id.btn_switch_account).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                confirmSwitchAccount();
            }
        });
        findViewById(R.id.btn_users_manage).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showAccountsDialog();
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
        refreshSummary();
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
        if (tvServer != null) {
            tvServer.setText(client.getBaseUrl());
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

    // ==================== 账号切换 / 退出登录 ====================

    private void confirmSwitchAccount() {
        new AlertDialog.Builder(this)
                .setTitle("切换账号 / 重新登录")
                .setMessage("将退出当前账号并返回登录界面，云端观看记录不会丢失。")
                .setPositiveButton("确定退出", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        doLogout("请重新登录");
                    }
                })
                .setNegativeButton("取消", null)
                .show();
    }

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

    // ==================== 账号管理（本机账号） ====================

    private void showAccountsDialog() {
        AccountManager.showDialog(this, client, new AccountManager.Listener() {
            @Override
            public void onAccountSwitched(String username) {
                refreshSummary();
            }
        });
    }
}
