package com.gytv.mobile;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.InputMethodManager;
import android.widget.BaseAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

/**
 * 手机端聚合搜索：直接调用服务端 /api/search，按相关性排序结果，选择后进入详情；
 * v1.3.0 新增最近搜索历史（本地保存最多 12 条，输入为空时展示，长按清空）。
 */
public class SearchActivity extends Activity {

    static final class SearchItem {
        String source;
        String sourceName;
        String id;
        String title;
        String year;
        String resolution;
        String remarks;
        String poster;
        int episodesCount;
    }

    private static final String PREF_NAME = "gytv_mobile_prefs";
    private static final String KEY_SEARCH_HISTORY = "search_history";
    private static final int MAX_HISTORY = 12;

    private ApiClient client;
    private EditText etQuery;
    private TextView tvStatus;
    private ListView lvResults;
    private TextView tvHistoryTitle;
    private ListView lvHistory;
    private final List<SearchItem> items = new ArrayList<SearchItem>();
    private ItemAdapter adapter;
    private final List<String> history = new ArrayList<String>();
    private HistoryAdapter historyAdapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        client = new ApiClient(this);
        setContentView(R.layout.activity_search);
        UiInsets.apply(this, findViewById(R.id.root_search));

        etQuery = (EditText) findViewById(R.id.et_query);
        tvStatus = (TextView) findViewById(R.id.tv_status);
        lvResults = (ListView) findViewById(R.id.lv_results);
        tvHistoryTitle = (TextView) findViewById(R.id.tv_history_title);
        lvHistory = (ListView) findViewById(R.id.lv_history);
        Button btnSearch = (Button) findViewById(R.id.btn_do_search);
        adapter = new ItemAdapter();
        lvResults.setAdapter(adapter);
        historyAdapter = new HistoryAdapter();
        lvHistory.setAdapter(historyAdapter);
        lvHistory.setOnItemClickListener(new android.widget.AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(android.widget.AdapterView<?> parent, View view, int position, long id) {
                if (position < 0 || position >= history.size()) {
                    return;
                }
                etQuery.setText(history.get(position));
                etQuery.setSelection(etQuery.getText().length());
                runSearch();
            }
        });
        lvHistory.setOnItemLongClickListener(new android.widget.AdapterView.OnItemLongClickListener() {
            @Override
            public boolean onItemLongClick(android.widget.AdapterView<?> parent, View view, int position, long id) {
                history.clear();
                saveHistory();
                showHistory();
                Toast.makeText(SearchActivity.this, "已清空搜索历史", Toast.LENGTH_SHORT).show();
                return true;
            }
        });

        btnSearch.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                runSearch();
            }
        });
        findViewById(R.id.btn_back).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });
        etQuery.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }

            @Override
            public void afterTextChanged(Editable s) {
                String q = s == null ? "" : s.toString().trim();
                if (q.length() == 0) {
                    showHistory();
                } else {
                    hideHistory();
                }
            }
        });
        lvResults.setOnItemClickListener(new android.widget.AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(android.widget.AdapterView<?> parent, View view, int position, long id) {
                if (position < 0 || position >= items.size()) {
                    return;
                }
                SearchItem item = items.get(position);
                Intent intent = new Intent(SearchActivity.this, DetailActivity.class);
                intent.putExtra("source", item.source);
                intent.putExtra("id", item.id);
                intent.putExtra("title", item.title);
                intent.putExtra("year", item.year);
                intent.putExtra("poster", item.poster);
                startActivity(intent);
            }
        });
        etQuery.requestFocus();
        showHistory();
        if (getIntent().getBooleanExtra("auto_focus", false)) {
            etQuery.postDelayed(new Runnable() {
                @Override
                public void run() {
                    try {
                        InputMethodManager imm = (InputMethodManager) getSystemService(INPUT_METHOD_SERVICE);
                        if (imm != null) {
                            imm.showSoftInput(etQuery, InputMethodManager.SHOW_IMPLICIT);
                        }
                    } catch (Exception ignored) {
                    }
                }
            }, 150L);
        }
    }

    private int dp(int value) {
        return (int) (value * getResources().getDisplayMetrics().density + 0.5f);
    }

    private void loadHistory() {
        history.clear();
        try {
            SharedPreferences prefs = getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
            String raw = prefs.getString(KEY_SEARCH_HISTORY, "[]");
            JSONArray arr = new JSONArray(raw);
            for (int i = 0; i < arr.length() && history.size() < MAX_HISTORY; i++) {
                String term = arr.optString(i, "").trim();
                if (term.length() > 0 && !history.contains(term)) {
                    history.add(term);
                }
            }
        } catch (Exception ignored) {
        }
    }

    private void saveHistory() {
        try {
            JSONArray arr = new JSONArray();
            for (int i = 0; i < history.size() && i < MAX_HISTORY; i++) {
                arr.put(history.get(i));
            }
            getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE).edit()
                    .putString(KEY_SEARCH_HISTORY, arr.toString()).apply();
        } catch (Exception ignored) {
        }
    }

    private void rememberQuery(String query) {
        String term = query == null ? "" : query.trim();
        if (term.length() == 0) {
            return;
        }
        loadHistory();
        history.remove(term);
        history.add(0, term);
        while (history.size() > MAX_HISTORY) {
            history.remove(history.size() - 1);
        }
        saveHistory();
    }

    private void showHistory() {
        loadHistory();
        if (historyAdapter != null) {
            historyAdapter.notifyDataSetChanged();
        }
        if (history.isEmpty()) {
            hideHistory();
            return;
        }
        if (tvHistoryTitle != null) {
            tvHistoryTitle.setVisibility(View.VISIBLE);
        }
        if (lvHistory != null) {
            lvHistory.setVisibility(View.VISIBLE);
        }
    }

    private void hideHistory() {
        if (tvHistoryTitle != null) {
            tvHistoryTitle.setVisibility(View.GONE);
        }
        if (lvHistory != null) {
            lvHistory.setVisibility(View.GONE);
        }
    }

    private void runSearch() {
        hideHistory();
        final String q = etQuery.getText().toString().trim();
        if (q.length() == 0) {
            tvStatus.setText("请输入片名");
            return;
        }
        rememberQuery(q);
        try {
            InputMethodManager imm = (InputMethodManager) getSystemService(INPUT_METHOD_SERVICE);
            if (imm != null) {
                imm.hideSoftInputFromWindow(etQuery.getWindowToken(), 0);
            }
        } catch (Exception ignored) {
        }
        tvStatus.setText("正在聚合搜索所有片源…");
        items.clear();
        adapter.notifyDataSetChanged();
        new Thread(new Runnable() {
            @Override
            public void run() {
                try {
                    final JSONObject root = client.getJson("/api/search?q=" + ApiClient.enc(q) + "&adfilter=server");
                    final JSONArray results = root.optJSONArray("results");
                    final List<SearchItem> parsed = new ArrayList<SearchItem>();
                    if (results != null) {
                        for (int i = 0; i < results.length(); i++) {
                            JSONObject o = results.optJSONObject(i);
                            if (o == null) {
                                continue;
                            }
                            SearchItem item = new SearchItem();
                            item.source = o.optString("source", "");
                            item.sourceName = o.optString("source_name", item.source);
                            item.id = o.optString("id", "");
                            item.title = o.optString("title", "");
                            item.year = o.optString("year", "");
                            item.resolution = o.optString("resolution", "");
                            item.remarks = o.optString("remarks", "");
                            item.poster = o.optString("poster", "");
                            JSONArray eps = o.optJSONArray("episodes");
                            item.episodesCount = eps == null ? 0 : eps.length();
                            if (item.title.length() > 0) {
                                parsed.add(item);
                            }
                        }
                    }
                    runOnUiThread(new Runnable() {
                        @Override
                        public void run() {
                            items.clear();
                            items.addAll(parsed);
                            adapter.notifyDataSetChanged();
                            tvStatus.setText(items.isEmpty() ? "没有找到相关结果，换个关键词试试"
                                    : "已按相关性排序，共 " + items.size() + " 个结果（点击选择片源）");
                            if (!items.isEmpty()) {
                                lvResults.requestFocus();
                            }
                        }
                    });
                } catch (final Exception e) {
                    runOnUiThread(new Runnable() {
                        @Override
                        public void run() {
                            tvStatus.setText("搜索失败：" + (e.getMessage() == null ? "网络错误" : e.getMessage()));
                        }
                    });
                }
            }
        }).start();
    }

    private class HistoryAdapter extends BaseAdapter {
        @Override
        public int getCount() {
            return history.size();
        }

        @Override
        public Object getItem(int position) {
            return history.get(position);
        }

        @Override
        public long getItemId(int position) {
            return position;
        }

        @Override
        public View getView(int position, View convertView, ViewGroup parent) {
            View v = convertView;
            if (v == null) {
                v = LayoutInflater.from(SearchActivity.this).inflate(R.layout.item_simple, parent, false);
            }
            TextView title = (TextView) v.findViewById(R.id.tv_item_title);
            TextView meta = (TextView) v.findViewById(R.id.tv_item_meta);
            title.setText(history.get(position));
            meta.setText("点击搜索 · 长按清空历史");
            return v;
        }
    }

    private class ItemAdapter extends BaseAdapter {
        @Override
        public int getCount() {
            return items.size();
        }

        @Override
        public Object getItem(int position) {
            return items.get(position);
        }

        @Override
        public long getItemId(int position) {
            return position;
        }

        @Override
        public View getView(int position, View convertView, ViewGroup parent) {
            View v = convertView;
            if (v == null) {
                v = LayoutInflater.from(SearchActivity.this).inflate(R.layout.item_search_result, parent, false);
            }
            SearchItem item = items.get(position);
            TextView title = (TextView) v.findViewById(R.id.tv_item_title);
            TextView meta = (TextView) v.findViewById(R.id.tv_item_meta);
            ImageView poster = (ImageView) v.findViewById(R.id.iv_search_poster);
            title.setText(item.title);
            PosterLoader.load(SearchActivity.this, client, item.poster, poster, dp(64), dp(90));
            StringBuilder sb = new StringBuilder();
            sb.append(item.sourceName);
            if (item.year != null && item.year.length() > 0 && !"unknown".equals(item.year)) {
                sb.append(" · ").append(item.year);
            }
            if (item.resolution != null && item.resolution.length() > 0) {
                sb.append(" · ").append(item.resolution);
            }
            if (item.remarks != null && item.remarks.length() > 0) {
                sb.append(" · ").append(item.remarks);
            }
            sb.append(" · ").append(item.episodesCount).append(" 集");
            meta.setText(sb.toString());
            return v;
        }
    }
}
