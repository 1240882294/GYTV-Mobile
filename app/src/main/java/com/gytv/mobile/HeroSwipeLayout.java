package com.gytv.mobile;

import android.content.Context;
import android.util.AttributeSet;
import android.view.MotionEvent;
import android.view.VelocityTracker;
import android.view.View;
import android.view.ViewConfiguration;
import android.view.ViewParent;
import android.widget.FrameLayout;

/**
 * V1.5.30 首页 Hero 轮播容器：支持左右滑动手动翻页（重写触摸分发，解决 V1.5.29 滑动迟钝/滑不动）。
 *  - 首页 Hero 位于纵向 ScrollView 内：一旦判定为水平手势，立即 requestDisallowInterceptTouchEvent(true)，
 *    避免纵向 ScrollView 在手指轻微上下抖动时抢走手势；
 *  - 拖动时整块内容跟随手指位移（有限位阻尼），松手按「滑动距离或快速甩动」触发翻页；
 *  - 点击不受影响：未超过 touchSlop 的轻触仍交给内部按钮（立即播放 / 详情 / 顶栏图标）；
 *  - 左滑回调 onSwipeLeft（下一张），右滑回调 onSwipeRight（上一张）。
 */
public class HeroSwipeLayout extends FrameLayout {

    public interface OnSwipeListener {
        void onSwipeLeft();
        void onSwipeRight();
    }

    private final int touchSlop;
    private final int minFlingVelocity;
    private float downX;
    private float downY;
    private boolean allowedDisallow;
    private boolean dragging;
    private VelocityTracker velocityTracker;
    private OnSwipeListener listener;

    public HeroSwipeLayout(Context context) {
        super(context);
        ViewConfiguration vc = ViewConfiguration.get(context);
        touchSlop = vc.getScaledTouchSlop();
        minFlingVelocity = vc.getScaledMinimumFlingVelocity();
    }

    public HeroSwipeLayout(Context context, AttributeSet attrs) {
        super(context, attrs);
        ViewConfiguration vc = ViewConfiguration.get(context);
        touchSlop = vc.getScaledTouchSlop();
        minFlingVelocity = vc.getScaledMinimumFlingVelocity();
    }

    public HeroSwipeLayout(Context context, AttributeSet attrs, int defStyle) {
        super(context, attrs, defStyle);
        ViewConfiguration vc = ViewConfiguration.get(context);
        touchSlop = vc.getScaledTouchSlop();
        minFlingVelocity = vc.getScaledMinimumFlingVelocity();
    }

    public void setOnSwipeListener(OnSwipeListener l) {
        listener = l;
    }

    @Override
    public boolean dispatchTouchEvent(MotionEvent ev) {
        final int action = ev.getActionMasked();
        if (action == MotionEvent.ACTION_DOWN) {
            resetTranslation();
            downX = ev.getX();
            downY = ev.getY();
            allowedDisallow = false;
            dragging = false;
            if (velocityTracker == null) {
                velocityTracker = VelocityTracker.obtain();
            } else {
                velocityTracker.clear();
            }
            velocityTracker.addMovement(ev);
            super.dispatchTouchEvent(ev);
            // 必须返回 true：即使子视图不消费，也要让本容器持续收到 MOVE/UP（否则手势根本进不来）
            return true;
        }

        if (action == MotionEvent.ACTION_MOVE) {
            float x = ev.getX();
            float y = ev.getY();
            float dx = x - downX;
            float dy = y - downY;
            float absDx = Math.abs(dx);
            float absDy = Math.abs(dy);
            if (velocityTracker != null) {
                velocityTracker.addMovement(ev);
            }
            if (!dragging) {
                // 阶段一：水平占优就立刻禁止外层 ScrollView 拦截（抢占手势，避免被纵向滚动吃掉）
                if (!allowedDisallow && absDx > touchSlop * 0.5f && absDx >= absDy) {
                    allowedDisallow = true;
                    ViewParent parent = getParent();
                    if (parent != null) {
                        parent.requestDisallowInterceptTouchEvent(true);
                    }
                } else if (allowedDisallow && absDy > touchSlop && absDy > absDx) {
                    // 后续明显转为纵向：交还给外层 ScrollView 滚动
                    allowedDisallow = false;
                    ViewParent parent = getParent();
                    if (parent != null) {
                        parent.requestDisallowInterceptTouchEvent(false);
                    }
                }
                // 阶段二：超过 touchSlop 才真正进入拖动，并把子视图的按压状态取消，防止误触按钮
                if (absDx > touchSlop && absDx > absDy) {
                    dragging = true;
                    allowedDisallow = true;
                    ViewParent parent = getParent();
                    if (parent != null) {
                        parent.requestDisallowInterceptTouchEvent(true);
                    }
                    sendCancelToChildren(ev);
                } else {
                    super.dispatchTouchEvent(ev);
                    return true;
                }
            }
            if (dragging) {
                applyDragOffset(dx);
                return true;
            }
        }

        if (action == MotionEvent.ACTION_UP) {
            if (dragging) {
                if (velocityTracker != null) {
                    velocityTracker.addMovement(ev);
                    velocityTracker.computeCurrentVelocity(1000);
                }
                float vx = velocityTracker != null ? velocityTracker.getXVelocity() : 0f;
                float dx = ev.getX() - downX;
                float dy = ev.getY() - downY;
                float distThreshold = Math.max(touchSlop * 2f, getWidth() * 0.06f);
                boolean horizontal = Math.abs(dx) >= Math.abs(dy);
                boolean byDistance = Math.abs(dx) >= distThreshold;
                boolean byFling = Math.abs(vx) > Math.max(minFlingVelocity, touchSlop * 4f)
                        && Math.abs(dx) > touchSlop;
                dragging = false;
                allowedDisallow = false;
                resetTranslation();
                recycleVelocity();
                if (listener != null && horizontal && (byDistance || byFling)) {
                    AppLog.i("Home", "Hero 手势翻页 dx=" + Math.round(dx) + " vx=" + Math.round(vx)
                            + " 距离阈值=" + Math.round(distThreshold));
                    if (dx < 0) {
                        listener.onSwipeLeft();
                    } else {
                        listener.onSwipeRight();
                    }
                }
                return true;
            }
            recycleVelocity();
            super.dispatchTouchEvent(ev);
            return true;
        }

        if (action == MotionEvent.ACTION_CANCEL) {
            boolean wasDragging = dragging;
            dragging = false;
            allowedDisallow = false;
            resetTranslation();
            recycleVelocity();
            if (wasDragging) {
                return true;
            }
            super.dispatchTouchEvent(ev);
            return true;
        }

        if (action == MotionEvent.ACTION_POINTER_DOWN || action == MotionEvent.ACTION_POINTER_UP) {
            if (dragging) {
                return true;
            }
        }
        super.dispatchTouchEvent(ev);
        return true;
    }

    private void applyDragOffset(float dx) {
        float max = getWidth() * 0.32f;
        if (max <= 0) {
            max = 200f;
        }
        float clamped = dx > max ? max : (dx < -max ? -max : dx);
        float offset = clamped * 0.85f;
        int count = getChildCount();
        for (int i = 0; i < count; i++) {
            View child = getChildAt(i);
            if (child != null) {
                child.setTranslationX(offset);
            }
        }
    }

    private void resetTranslation() {
        int count = getChildCount();
        for (int i = 0; i < count; i++) {
            View child = getChildAt(i);
            if (child != null) {
                child.setTranslationX(0f);
            }
        }
    }

    private void sendCancelToChildren(MotionEvent ev) {
        MotionEvent cancel = MotionEvent.obtain(ev);
        cancel.setAction(MotionEvent.ACTION_CANCEL);
        super.dispatchTouchEvent(cancel);
        cancel.recycle();
    }

    private void recycleVelocity() {
        if (velocityTracker != null) {
            velocityTracker.recycle();
            velocityTracker = null;
        }
    }
}
