package com.gytv.mobile;

import android.content.Context;
import android.view.View;
import android.view.ViewOutlineProvider;
import android.graphics.Outline;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.widget.TextView;

/**
 * 手机端 V1.5.26 唯一主题「深空极简」（与 TV 端 T2.4.17 极简桌面同源）：
 *  - 近纯黑底 + 极轻青绿/深蓝光晕（theme_bg_a）
 *  - 白色胶囊主按钮 / 白色胶囊选中态 + 青绿 #3FE0A0 点缀
 *  - 细描边深色卡片、透明留白、评分暖金 #FFCF6B
 * 原「暖金杂志」「流光玻璃」两套主题已移除。
 */
final class ThemeManager {

    private ThemeManager() {
    }

    // ==================== 调色板 ====================

    static int accent(Context c) {
        return 0xFF3FE0A0;
    }

    static int accent2(Context c) {
        return accent(c);
    }

    static int inkOnAccent(Context c) {
        return 0xFF052A18;
    }

    static int inkOnWhite(Context c) {
        return 0xFF05070B;
    }

    static int bg(Context c) {
        return 0xFF05070B;
    }

    static int textPrimary(Context c) {
        return 0xFFFFFFFF;
    }

    static int textSecondary(Context c) {
        return 0xB8FFFFFF;
    }

    static int textMuted(Context c) {
        return 0x80FFFFFF;
    }

    static int ratingColor(Context c) {
        return 0xFFFFCF6B;
    }

    static float cardRadiusDp(Context c) {
        return 14f;
    }

    static Typeface titleTypeface(Context c, boolean bold) {
        return Typeface.create("sans-serif", bold ? Typeface.BOLD : Typeface.NORMAL);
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
        root.setBackgroundResource(R.drawable.theme_bg_a);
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

    /** 品牌标：白色圆角方块 + 深色播放三角 */
    static GradientDrawable brandMarkBackground(Context c) {
        return shape(c, 0xFFFFFFFF, 9f, 0f, 0);
    }

    /** 搜索胶囊：半透明玻璃感深色 + 细白边 */
    static void applySearchBox(Context c, View v) {
        if (v == null) {
            return;
        }
        v.setBackground(shape(c, 0x14FFFFFF, 22f, 1f, 0x2EFFFFFF));
    }

    /** 圆形图标按钮 */
    static void applyIconButton(Context c, View v) {
        if (v == null) {
            return;
        }
        v.setBackground(shape(c, 0x1AFFFFFF, 999f, 1f, 0x29FFFFFF));
    }

    /** 深色细描边卡片 */
    static void applyCard(Context c, View v, boolean lift) {
        if (v == null) {
            return;
        }
        v.setBackground(shape(c, 0xCC111620, 18f, 1f, 0x26FFFFFF));
    }

    /** 设置页功能行 */
    static void applyRow(Context c, View v) {
        if (v == null) {
            return;
        }
        v.setBackground(shape(c, 0xCC111620, 14f, 1f, 0x1FFFFFFF));
    }

    /** 主按钮：白底胶囊 */
    static void applyPrimaryButton(Context c, View v) {
        if (v == null) {
            return;
        }
        v.setBackground(shape(c, 0xFFFFFFFF, 26f, 0f, 0));
    }

    /** 次按钮：半透明深底 + 细白描边胶囊 */
    static void applySecondaryButton(Context c, View v) {
        if (v == null) {
            return;
        }
        v.setBackground(shape(c, 0x1FFFFFFF, 26f, 1f, 0x33FFFFFF));
    }

    /** 分区 Tab（搜索聚合开关、详情选集分页等）：选中白胶囊 / 未选中半透明 */
    static void styleTab(Context c, TextView tab, boolean selected) {
        if (tab == null) {
            return;
        }
        tab.setBackground(selected
                ? shape(c, 0xFFFFFFFF, 18f, 0f, 0)
                : shape(c, 0x12FFFFFF, 18f, 0f, 0));
        tab.setTextColor(selected ? 0xFF05070B : 0xB3FFFFFF);
        tab.setTypeface(titleTypeface(c, selected));
    }

    /** 详情页选集方格 */
    static void applyEpisodeCell(Context c, TextView cell, boolean selected) {
        if (cell == null) {
            return;
        }
        cell.setBackground(selected
                ? shape(c, 0xFFFFFFFF, 12f, 0f, 0)
                : shape(c, 0x0EFFFFFF, 12f, 1f, 0x12FFFFFF));
        cell.setTextColor(selected ? 0xFF05070B : 0xD1FFFFFF);
        cell.setTypeface(titleTypeface(c, selected));
    }

    /** 详情页「收藏 / 已收藏」按钮 */
    static void applyFavoriteButton(Context c, TextView v, boolean fav) {
        if (v == null) {
            return;
        }
        v.setBackground(fav
                ? shape(c, 0xFF3FE0A0, 26f, 0f, 0)
                : shape(c, 0x1FFFFFFF, 26f, 1f, 0x33FFFFFF));
        v.setTextColor(fav ? 0xFF052A18 : 0xFFFFFFFF);
        v.setTypeface(null, Typeface.NORMAL);
    }

    /** 海报卡片（详情/搜索等沿用的通用样式） */
    static void applyPosterCard(Context c, View card, View posterBox, TextView title,
                                TextView meta, TextView rate, View progressFill,
                                View progressTrack) {
        if (card == null) {
            return;
        }
        card.setBackground(null);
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
            rate.setBackground(shape(c, 0x9905070B, 7f, 0f, 0));
        }
        if (progressFill != null) {
            progressFill.setBackgroundColor(accent(c));
        }
        if (progressTrack != null) {
            progressTrack.setBackgroundColor(0x33FFFFFF);
        }
    }

    /** 圆角裁剪（API 21+） */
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
