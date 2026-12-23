package com.gytv.mobile;

import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Outline;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.View;
import android.view.ViewOutlineProvider;
import android.widget.TextView;

/**
 * 手机端 V1.5.25 三套主题皮肤统一入口：
 *  - THEME_A 深空极简：纯黑底 + 白胶囊 + 青绿点缀（与 TV 端 T2.4.17 同源）
 *  - THEME_B 暖金杂志：暖黑底 + 琥珀金 + 衬线标题 + 米白相框
 *  - THEME_C 流光玻璃 2.0：极光动态底 + 毛玻璃卡片 + 青绿→天蓝渐变（默认，延续 V1.5.24）
 * 设置页「主题皮肤」切换，所有页面在 onResume 检测到变化后重建生效；播放器保持中性深色。
 */
final class ThemeManager {

    static final String THEME_A = "a";
    static final String THEME_B = "b";
    static final String THEME_C = "c";
    static final String DEFAULT_THEME = THEME_C;

    private static final String PREFS = "gytv_mobile_prefs";
    private static final String KEY_THEME = "ui_theme";

    private ThemeManager() {
    }

    // ==================== 读写 ====================

    static String id(Context context) {
        SharedPreferences p = context.getApplicationContext()
                .getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        String id = p.getString(KEY_THEME, DEFAULT_THEME);
        if (THEME_A.equals(id) || THEME_B.equals(id) || THEME_C.equals(id)) {
            return id;
        }
        return DEFAULT_THEME;
    }

    static void setTheme(Context context, String id) {
        if (!THEME_A.equals(id) && !THEME_B.equals(id) && !THEME_C.equals(id)) {
            id = DEFAULT_THEME;
        }
        context.getApplicationContext().getSharedPreferences(PREFS, Context.MODE_PRIVATE)
                .edit().putString(KEY_THEME, id).commit();
    }

    static boolean isA(Context c) {
        return THEME_A.equals(id(c));
    }

    static boolean isB(Context c) {
        return THEME_B.equals(id(c));
    }

    static boolean isC(Context c) {
        return THEME_C.equals(id(c));
    }

    static String label(String id) {
        if (THEME_A.equals(id)) {
            return "深空极简";
        }
        if (THEME_B.equals(id)) {
            return "暖金杂志";
        }
        return "流光玻璃";
    }

    static String label(Context c) {
        return label(id(c));
    }

    static String tagline(String id) {
        if (THEME_A.equals(id)) {
            return "纯黑留白 · 白胶囊 · 青绿点缀，与电视端极简桌面同源";
        }
        if (THEME_B.equals(id)) {
            return "暖黑纸感 · 琥珀金 · 衬线标题，像一本电影杂志";
        }
        return "极光动态背景 · 毛玻璃卡片 · 青绿到天蓝渐变";
    }

    // ==================== 调色板 ====================

    static int accent(Context c) {
        if (isA(c)) {
            return 0xFF3FE0A0;
        }
        if (isB(c)) {
            return 0xFFD9A441;
        }
        return 0xFF2EE6B6;
    }

    static int accent2(Context c) {
        if (isC(c)) {
            return 0xFF3FA8FF;
        }
        return accent(c);
    }

    static int inkOnAccent(Context c) {
        if (isA(c)) {
            return 0xFF052A18;
        }
        if (isB(c)) {
            return 0xFF17110A;
        }
        return 0xFF04131D;
    }

    static int textPrimary(Context c) {
        if (isB(c)) {
            return 0xFFF4ECDD;
        }
        return 0xFFFFFFFF;
    }

    static int textSecondary(Context c) {
        if (isA(c)) {
            return 0xB8FFFFFF;
        }
        if (isB(c)) {
            return 0xB8F4ECDD;
        }
        return 0xFFC7D2DE;
    }

    static int textMuted(Context c) {
        if (isA(c)) {
            return 0x80FFFFFF;
        }
        if (isB(c)) {
            return 0xFF9C8E7A;
        }
        return 0xFF8FA3B8;
    }

    static int ratingColor(Context c) {
        if (isA(c)) {
            return 0xFFFFCF6B;
        }
        if (isB(c)) {
            return 0xFFE2B25C;
        }
        return 0xFFFFD166;
    }

    static float cardRadiusDp(Context c) {
        if (isB(c)) {
            return 4f;
        }
        if (isA(c)) {
            return 14f;
        }
        return 16f;
    }

    static Typeface titleTypeface(Context c, boolean bold) {
        int style = bold ? Typeface.BOLD : Typeface.NORMAL;
        if (isB(c)) {
            return Typeface.create("serif", style);
        }
        return Typeface.create("sans-serif", style);
    }

    static void styleTitle(Context c, TextView tv, int color, float sizeSp) {
        if (tv == null) {
            return;
        }
        tv.setTextColor(color);
        tv.setTypeface(titleTypeface(c, true));
        if (sizeSp > 0f) {
            tv.setTextSize(sizeSp);
        }
    }

    // ==================== 背景 ====================

    static void applyBackground(Context c, View root) {
        if (root == null) {
            return;
        }
        if (isC(c)) {
            // 流光玻璃：沿用动态极光底
            LiquidBackdropDrawable.apply(root);
        } else {
            root.setBackgroundResource(isB(c) ? R.drawable.theme_bg_b : R.drawable.theme_bg_a);
        }
    }

    // ==================== 形状工具 ====================

    private static int dp(Context c, float v) {
        return (int) (v * c.getResources().getDisplayMetrics().density + 0.5f);
    }

    static GradientDrawable shape(Context c, int color, float radiusDp,
                                          float strokeDp, int strokeColor) {
        GradientDrawable g = new GradientDrawable();
        g.setShape(GradientDrawable.RECTANGLE);
        g.setColor(color);
        g.setCornerRadius(dp(c, radiusDp));
        if (strokeDp > 0f) {
            g.setStroke(Math.max(1, dp(c, strokeDp)), strokeColor);
        }
        return g;
    }

    static GradientDrawable gradient(Context c, float radiusDp) {
        GradientDrawable g = new GradientDrawable(
                GradientDrawable.Orientation.LEFT_RIGHT,
                new int[] {accent(c), accent2(c)});
        g.setShape(GradientDrawable.RECTANGLE);
        g.setCornerRadius(dp(c, radiusDp));
        return g;
    }

    // ==================== 组件样式 ====================

    static GradientDrawable brandMarkBackground(Context c) {
        if (isA(c)) {
            return shape(c, 0xFFFFFFFF, 9f, 0f, 0);
        }
        if (isB(c)) {
            return shape(c, 0xFFD9A441, 3f, 0f, 0);
        }
        return gradient(c, 9f);
    }

    static void applySearchBox(Context c, View v) {
        if (v == null) {
            return;
        }
        if (isA(c)) {
            v.setBackground(shape(c, 0x14FFFFFF, 22f, 1f, 0x2EFFFFFF));
        } else if (isB(c)) {
            v.setBackground(shape(c, 0xFF15110D, 3f, 1f, 0x66D9A441));
        } else {
            LiquidGlass.apply(v, 22f, LiquidGlassDrawable.STYLE_GLASS, 5f, true);
        }
    }

    static void applyIconButton(Context c, View v) {
        if (v == null) {
            return;
        }
        if (isA(c)) {
            v.setBackground(shape(c, 0x14FFFFFF, 999f, 1f, 0x26FFFFFF));
        } else if (isB(c)) {
            v.setBackground(shape(c, 0x00000000, 999f, 1f, 0x59D9A441));
        } else {
            LiquidGlass.circle(v, LiquidGlassDrawable.STYLE_GLASS, 4f, true);
        }
    }

    static void applyCard(Context c, View v, boolean lift) {
        if (v == null) {
            return;
        }
        if (isA(c)) {
            v.setBackground(shape(c, 0xCC121822, 16f, 1f, 0x26FFFFFF));
        } else if (isB(c)) {
            v.setBackground(shape(c, 0xFF15110D, 6f, 1f, 0x33D9A441));
        } else {
            LiquidGlass.apply(v, 22f, LiquidGlassDrawable.STYLE_GLASS, 8f, true);
        }
    }

    static void applyRow(Context c, View v) {
        if (v == null) {
            return;
        }
        if (isA(c)) {
            v.setBackground(shape(c, 0xCC121822, 14f, 1f, 0x1FFFFFFF));
        } else if (isB(c)) {
            v.setBackground(shape(c, 0xFF15110D, 3f, 1f, 0x33D9A441));
        } else {
            LiquidGlass.apply(v, 16f, LiquidGlassDrawable.STYLE_GLASS, 3f, false);
        }
    }

    static void applyPrimaryButton(Context c, View v) {
        if (v == null) {
            return;
        }
        if (isA(c)) {
            v.setBackground(shape(c, 0xFFFFFFFF, 26f, 0f, 0));
        } else if (isB(c)) {
            v.setBackground(shape(c, 0xFFD9A441, 3f, 0f, 0));
        } else {
            v.setBackground(gradient(c, 26f));
        }
    }

    static void applySecondaryButton(Context c, View v) {
        if (v == null) {
            return;
        }
        if (isA(c)) {
            v.setBackground(shape(c, 0x1FFFFFFF, 26f, 1f, 0x33FFFFFF));
        } else if (isB(c)) {
            v.setBackground(shape(c, 0x00000000, 3f, 1f, 0x8CD9A441));
        } else {
            LiquidGlass.apply(v, 14f, LiquidGlassDrawable.STYLE_GLASS, 3f, false);
        }
    }

    /** 功能分区 Tab：选中态高亮填充，未选中态低调玻璃/描边 */
    static void styleTab(Context c, TextView tab, boolean selected) {
        if (tab == null) {
            return;
        }
        if (isA(c)) {
            tab.setBackground(selected
                    ? shape(c, 0xFFFFFFFF, 18f, 0f, 0)
                    : shape(c, 0x12FFFFFF, 18f, 0f, 0));
            tab.setTextColor(selected ? 0xFF05070B : 0xB3FFFFFF);
            tab.setTypeface(titleTypeface(c, selected));
        } else if (isB(c)) {
            tab.setBackground(selected
                    ? shape(c, 0xFFD9A441, 3f, 0f, 0)
                    : shape(c, 0x00000000, 3f, 1f, 0x4DD9A441));
            tab.setTextColor(selected ? 0xFF17110A : 0xFFD9C8AD);
            tab.setTypeface(titleTypeface(c, selected));
        } else {
            if (selected) {
                tab.setBackground(gradient(c, 18f));
                tab.setTextColor(0xFF04131D);
                tab.setTypeface(null, Typeface.BOLD);
            } else {
                LiquidGlass.apply(tab, 18f, LiquidGlassDrawable.STYLE_TEAL, 2f, false);
                tab.setTextColor(0xFFC7D2DE);
                tab.setTypeface(null, Typeface.NORMAL);
            }
        }
    }

    /** 详情页选集方格 */
    static void applyEpisodeCell(Context c, TextView cell, boolean selected) {
        if (cell == null) {
            return;
        }
        if (isA(c)) {
            cell.setBackground(selected
                    ? shape(c, 0xFFFFFFFF, 12f, 0f, 0)
                    : shape(c, 0x0EFFFFFF, 12f, 1f, 0x12FFFFFF));
            cell.setTextColor(selected ? 0xFF05070B : 0xD1FFFFFF);
            cell.setTypeface(titleTypeface(c, selected));
        } else if (isB(c)) {
            cell.setBackground(selected
                    ? shape(c, 0xFFD9A441, 2f, 0f, 0)
                    : shape(c, 0x00000000, 2f, 1f, 0x3DD9A441));
            cell.setTextColor(selected ? 0xFF17110A : 0xCCF4ECDD);
            cell.setTypeface(titleTypeface(c, selected));
        } else {
            if (selected) {
                cell.setBackground(gradient(c, 14f));
                cell.setTextColor(0xFF04131D);
            } else {
                cell.setBackground(shape(c, 0x14FFFFFF, 14f, 1f, 0x26FFFFFF));
                cell.setTextColor(0xFFE5EAF2);
            }
            cell.setTypeface(null, selected ? Typeface.BOLD : Typeface.NORMAL);
        }
    }

    /** 详情页「收藏 / 已收藏」按钮 */
    static void applyFavoriteButton(Context c, TextView v, boolean fav) {
        if (v == null) {
            return;
        }
        if (isA(c)) {
            v.setBackground(fav
                    ? shape(c, 0xFF5EEAD4, 26f, 0f, 0)
                    : shape(c, 0x1FFFFFFF, 26f, 1f, 0x33FFFFFF));
            v.setTextColor(fav ? 0xFF052A18 : 0xFFFFFFFF);
            v.setTypeface(null, Typeface.NORMAL);
        } else if (isB(c)) {
            v.setBackground(fav
                    ? shape(c, 0xFFD9A441, 3f, 0f, 0)
                    : shape(c, 0x00000000, 3f, 1f, 0x8CD9A441));
            v.setTextColor(fav ? 0xFF17110A : 0xFFE2B25C);
            v.setTypeface(titleTypeface(c, false));
        } else {
            if (fav) {
                v.setBackground(gradient(c, 14f));
                v.setTextColor(0xFF04131D);
            } else {
                LiquidGlass.apply(v, 14f, LiquidGlassDrawable.STYLE_GLASS, 3f, false);
                v.setTextColor(0xFFFFFFFF);
            }
            v.setTypeface(null, Typeface.NORMAL);
        }
    }

    /** 主界面海报卡片：卡片底、相框、标题/评分配色 */
    static void applyPosterCard(Context c, View card, View posterBox, TextView title,
                                TextView meta, TextView rate, View progressFill,
                                View progressTrack) {
        if (card == null) {
            return;
        }
        if (isA(c)) {
            card.setBackground(shape(c, 0xCC10141C, 14f, 1f, 0x1FFFFFFF));
            if (posterBox != null) {
                posterBox.setPadding(0, 0, 0, 0);
                posterBox.setBackground(shape(c, 0xFF11151D, 12f, 0f, 0));
            }
            if (title != null) {
                title.setTextColor(0xFFFFFFFF);
                title.setTypeface(titleTypeface(c, true));
            }
            if (meta != null) {
                meta.setTextColor(0xA6FFFFFF);
            }
            if (rate != null) {
                rate.setTextColor(ratingColor(c));
                rate.setBackground(shape(c, 0x9905070B, 7f, 1f, 0x33FFFFFF));
            }
            if (progressFill != null) {
                progressFill.setBackgroundColor(accent(c));
            }
            if (progressTrack != null) {
                progressTrack.setBackgroundColor(0x33FFFFFF);
            }
        } else if (isB(c)) {
            card.setBackground(shape(c, 0xFF15110D, 4f, 1f, 0x33D9A441));
            if (posterBox != null) {
                int pad = dp(c, 3f);
                posterBox.setPadding(pad, pad, pad, pad);
                posterBox.setBackground(shape(c, 0x00000000, 2f, 2f, 0xFFEFE6D4));
            }
            if (title != null) {
                title.setTextColor(0xFFF4ECDD);
                title.setTypeface(titleTypeface(c, true));
            }
            if (meta != null) {
                meta.setTextColor(0xFFA99C88);
            }
            if (rate != null) {
                rate.setTextColor(0xFFE2B25C);
                rate.setBackground(shape(c, 0xCC0E0C0A, 3f, 1f, 0x66D9A441));
            }
            if (progressFill != null) {
                progressFill.setBackgroundColor(0xFFD9A441);
            }
            if (progressTrack != null) {
                progressTrack.setBackgroundColor(0x33D9A441);
            }
        } else {
            card.setBackground(null);
            if (posterBox != null) {
                posterBox.setPadding(0, 0, 0, 0);
                posterBox.setBackground(null);
            }
            if (title != null) {
                title.setTextColor(0xFFFFFFFF);
                title.setTypeface(null, Typeface.BOLD);
            }
            if (meta != null) {
                meta.setTextColor(0xFF8B98A8);
            }
            if (rate != null) {
                rate.setTextColor(0xFFF5C451);
                rate.setBackgroundResource(R.drawable.poster_badge_bg);
            }
            if (progressFill != null) {
                progressFill.setBackgroundResource(R.drawable.poster_progress_fill);
            }
            if (progressTrack != null) {
                progressTrack.setBackgroundColor(0x33FFFFFF);
            }
        }
    }

    /** 设置页主题选择按钮（选中高亮 / 未选中描边） */
    static void styleThemeChoice(Context c, TextView btn, boolean selected) {
        if (btn == null) {
            return;
        }
        if (selected) {
            if (isC(c)) {
                btn.setBackground(gradient(c, 14f));
            } else {
                btn.setBackground(shape(c, accent(c), isB(c) ? 3f : 18f, 0f, 0));
            }
            btn.setTextColor(inkOnAccent(c));
            btn.setTypeface(titleTypeface(c, true));
        } else {
            if (isA(c)) {
                btn.setBackground(shape(c, 0x14FFFFFF, 18f, 1f, 0x2EFFFFFF));
            } else if (isB(c)) {
                btn.setBackground(shape(c, 0xFF15110D, 3f, 1f, 0x66D9A441));
            } else {
                LiquidGlass.apply(btn, 14f, LiquidGlassDrawable.STYLE_GLASS, 3f, false);
            }
            btn.setTextColor(textSecondary(c));
            btn.setTypeface(titleTypeface(c, false));
        }
    }

    /** 给卡片/玻璃视图设置圆角裁剪（API 21+） */
    static void clipRounded(View v, float radiusDp) {
        if (v == null) {
            return;
        }
        final float r = dp(v.getContext(), radiusDp);
        v.setClipToOutline(true);
        v.setOutlineProvider(new ViewOutlineProvider() {
            @Override
            public void getOutline(View view, Outline outline) {
                outline.setRoundRect(0, 0, view.getWidth(), view.getHeight(), r);
            }
        });
    }
}
