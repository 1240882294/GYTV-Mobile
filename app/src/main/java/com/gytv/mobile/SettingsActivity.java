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
 * 手机端 V1.3.4 独立设置界面：
 *  - 顶部返回 + 标题；账号与版本卡片（版本号 / 服务器 / 当前账号 / 海报缓存 / 缓冲模式）
 *  - 功能模块：检查更新、切换缓冲模式、设置海报缓存上限、清理海报缓存、切换账号 / 重新登录、用户管理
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
                showUsersDialog();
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
                            Toast.makeText(SettingsActivity.this, "读取用户列表失败：" + (e.getMessage() == null ? "网络错误" : e.getMessage()), Toast.LENGTH_LONG).show();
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
                tv = new TextView(SettingsActivity.this);
                tv.setBackgroundResource(R.drawable.poster_card_bg);
                tv.setFocusable(true);
                tv.setFocusableInTouchMode(true);
                tv.setPadding(dp(18), dp(14), dp(18), dp(14));
                tv.setTextSize(17);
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
                            Toast.makeText(SettingsActivity.this, "请输入密码", Toast.LENGTH_SHORT).show();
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
                            refreshSummary();
                            Toast.makeText(SettingsActivity.this, "已切换到用户 " + targetUsername, Toast.LENGTH_SHORT).show();
                        }
                    });
                } catch (final Exception e) {
                    client.configure(client.getBaseUrl(), oldUsername);
                    runOnUiThread(new Runnable() {
                        @Override
                        public void run() {
                            Toast.makeText(SettingsActivity.this, "切换失败：" + (e.getMessage() == null ? "网络错误" : e.getMessage()), Toast.LENGTH_LONG).show();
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
                            Toast.makeText(SettingsActivity.this, "已删除用户 " + username, Toast.LENGTH_SHORT).show();
                            showUsersDialog();
                        }
                    });
                } catch (final Exception e) {
                    runOnUiThread(new Runnable() {
                        @Override
                        public void run() {
                            Toast.makeText(SettingsActivity.this, "删除失败：" + UserManager.friendlyError(e, "操作失败"), Toast.LENGTH_LONG).show();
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
                            Toast.makeText(SettingsActivity.this, "请填写用户名和密码", Toast.LENGTH_SHORT).show();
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
                                            Toast.makeText(SettingsActivity.this, "已添加用户 " + name, Toast.LENGTH_SHORT).show();
                                            showUsersDialog();
                                        }
                                    });
                                } catch (final Exception e) {
                                    runOnUiThread(new Runnable() {
                                        @Override
                                        public void run() {
                                            Toast.makeText(SettingsActivity.this, "添加失败：" + UserManager.friendlyError(e, "操作失败"), Toast.LENGTH_LONG).show();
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
}
