package com.gytv.mobile;

import android.content.Context;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.DecelerateInterpolator;

/**
 * 手机端统一 UI 动效工具（纯平台 View 属性动画，API 21+）：
 *  - fadeInUp / fadeIn：页面与卡片进入动画；
 *  - pressScale：卡片/按钮按下缩放反馈（不拦截 click）；
 *  - stagger：容器内子视图依次淡入上移。
 */
final class UiAnim {

    private UiAnim() {
    }

    static int dp(Context context, int value) {
        return (int) (value * context.getResources().getDisplayMetrics().density + 0.5f);
    }

    static void fadeInUp(View view, long delay) {
        if (view == null) {
            return;
        }
        view.setAlpha(0f);
        view.setTranslationY(dp(view.getContext(), 14));
        view.animate()
                .alpha(1f)
                .translationY(0f)
                .setStartDelay(delay)
                .setDuration(260)
                .setInterpolator(new DecelerateInterpolator())
                .start();
    }

    static void fadeIn(View view, long delay, long duration) {
        if (view == null) {
            return;
        }
        view.setAlpha(0f);
        view.animate()
                .alpha(1f)
                .setStartDelay(delay)
                .setDuration(duration)
                .setInterpolator(new DecelerateInterpolator())
                .start();
    }

    static void popIn(View view) {
        if (view == null) {
            return;
        }
        view.setScaleX(0.94f);
        view.setScaleY(0.94f);
        view.setAlpha(0f);
        view.animate()
                .scaleX(1f)
                .scaleY(1f)
                .alpha(1f)
                .setDuration(200)
                .setInterpolator(new DecelerateInterpolator())
                .start();
    }

    /** 按下缩小、松手恢复；返回 false 保证 click 正常触发。 */
    static void pressScale(View view) {
        if (view == null) {
            return;
        }
        view.setOnTouchListener(new View.OnTouchListener() {
            @Override
            public boolean onTouch(View v, MotionEvent event) {
                switch (event.getActionMasked()) {
                    case MotionEvent.ACTION_DOWN:
                        v.animate().scaleX(0.96f).scaleY(0.96f).setDuration(80).start();
                        break;
                    case MotionEvent.ACTION_UP:
                    case MotionEvent.ACTION_CANCEL:
                        v.animate().scaleX(1f).scaleY(1f).setDuration(130).start();
                        break;
                    default:
                        break;
                }
                return false;
            }
        });
    }

    /** 容器内可见子视图依次淡入上移。 */
    static void stagger(ViewGroup container) {
        if (container == null) {
            return;
        }
        int count = container.getChildCount();
        for (int i = 0; i < count; i++) {
            View child = container.getChildAt(i);
            if (child.getVisibility() == View.VISIBLE) {
                fadeInUp(child, Math.min(i * 45L, 300L));
            }
        }
    }
}
