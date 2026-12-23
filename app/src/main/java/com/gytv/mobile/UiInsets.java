package com.gytv.mobile;

import android.app.Activity;
import android.graphics.Color;
import android.os.Build;
import android.view.View;
import android.view.Window;
import android.view.WindowInsets;
import android.view.WindowInsetsController;
import android.view.WindowManager;

/**
 * V1.3.4：Android 15 强制 edge-to-edge 后，页面内容会绘制到状态栏/导航栏下面，
 * 导致首页顶栏（搜索框、设置、用户）进入状态栏区域点不到。
 * 这里给页面根布局追加系统栏安全区内边距，把内容整体往下/往上让开系统栏。
 *
 * V1.5.24：部分机型（非强制 edge-to-edge 或系统导航栏对比度遮罩）底部导航栏区域
 * 会显示浅色/白色横条（手势提示条背景），在深色液态界面上非常突兀。
 * 统一把系统导航栏底色改成与液态背景一致的深空色、关闭系统对比度遮罩，
 * 并保证系统栏图标为浅色，消除底部白边。
 */
final class UiInsets {

    /** 与当前主题背景底色一致，作为系统导航栏区域兜底颜色。 */
    private static int navBarColor(Activity activity) {
        if (ThemeManager.isA(activity)) {
            return 0xFF05070B;
        }
        if (ThemeManager.isB(activity)) {
            return 0xFF0E0C0A;
        }
        return 0xFF060B16;
    }

    private UiInsets() {
    }

    static void apply(Activity activity, View root) {
        if (activity == null || root == null) {
            return;
        }
        styleSystemBars(activity);
        final int baseLeft = root.getPaddingLeft();
        final int baseTop = root.getPaddingTop();
        final int baseRight = root.getPaddingRight();
        final int baseBottom = root.getPaddingBottom();
        root.setOnApplyWindowInsetsListener(new View.OnApplyWindowInsetsListener() {
            @Override
            public WindowInsets onApplyWindowInsets(View v, WindowInsets insets) {
                int left = 0;
                int top = 0;
                int right = 0;
                int bottom = 0;
                if (Build.VERSION.SDK_INT >= 30) {
                    android.graphics.Insets bars = insets.getInsets(
                            WindowInsets.Type.systemBars() | WindowInsets.Type.displayCutout());
                    left = bars.left;
                    top = bars.top;
                    right = bars.right;
                    bottom = bars.bottom;
                } else {
                    left = insets.getSystemWindowInsetLeft();
                    top = insets.getSystemWindowInsetTop();
                    right = insets.getSystemWindowInsetRight();
                    bottom = insets.getSystemWindowInsetBottom();
                }
                v.setPadding(baseLeft + left, baseTop + top, baseRight + right, baseBottom + bottom);
                return insets;
            }
        });
        root.requestApplyInsets();
    }

    /** V1.5.24：统一深色系统导航栏样式，去掉底部浅色白边（兼容 Android 5.0 ~ 16）。 */
    private static void styleSystemBars(Activity activity) {
        Window window = activity.getWindow();
        if (window == null) {
            return;
        }
        if (Build.VERSION.SDK_INT >= 21) {
            window.addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS);
            window.setStatusBarColor(Color.TRANSPARENT);
            window.setNavigationBarColor(navBarColor(activity));
        }
        if (Build.VERSION.SDK_INT >= 29) {
            // 系统在深浅判断不一时会给导航栏叠加一层对比度遮罩（浅色机型上就是白边），关闭它。
            window.setNavigationBarContrastEnforced(false);
            window.setStatusBarContrastEnforced(false);
        }
        if (Build.VERSION.SDK_INT >= 30) {
            WindowInsetsController controller = window.getInsetsController();
            if (controller != null) {
                // 深色背景使用浅色图标（清除 LIGHT_* 标志）
                controller.setSystemBarsAppearance(0,
                        WindowInsetsController.APPEARANCE_LIGHT_STATUS_BARS
                                | WindowInsetsController.APPEARANCE_LIGHT_NAVIGATION_BARS);
            }
        } else if (Build.VERSION.SDK_INT >= 23) {
            View decor = window.getDecorView();
            int flags = decor.getSystemUiVisibility();
            flags &= ~View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR;
            if (Build.VERSION.SDK_INT >= 26) {
                flags &= ~View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR;
            }
            decor.setSystemUiVisibility(flags);
        }
    }
}
