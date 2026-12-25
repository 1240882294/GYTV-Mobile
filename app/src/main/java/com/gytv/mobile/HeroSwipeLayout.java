package com.gytv.mobile;

import android.content.Context;
import android.util.AttributeSet;
import android.view.MotionEvent;
import android.view.ViewConfiguration;
import android.widget.FrameLayout;

/**
 * V1.5.29 首页 Hero 轮播容器：支持左右滑动手动翻页。
 *  - 仅当水平位移超过系统 touchSlop 且明显大于垂直位移时拦截手势，避免影响页面纵向滚动；
 *  - 普通点击不拦截，仍交给内部按钮（立即播放 / 详情 / 顶栏图标）处理；
 *  - 左滑回调 onSwipeLeft（下一张），右滑回调 onSwipeRight（上一张）。
 */
public class HeroSwipeLayout extends FrameLayout {

    public interface OnSwipeListener {
        void onSwipeLeft();
        void onSwipeRight();
    }

    private final int touchSlop;
    private float downX;
    private float downY;
    private boolean swiping;
    private OnSwipeListener listener;

    public HeroSwipeLayout(Context context) {
        super(context);
        touchSlop = ViewConfiguration.get(context).getScaledTouchSlop();
    }

    public HeroSwipeLayout(Context context, AttributeSet attrs) {
        super(context, attrs);
        touchSlop = ViewConfiguration.get(context).getScaledTouchSlop();
    }

    public HeroSwipeLayout(Context context, AttributeSet attrs, int defStyle) {
        super(context, attrs, defStyle);
        touchSlop = ViewConfiguration.get(context).getScaledTouchSlop();
    }

    public void setOnSwipeListener(OnSwipeListener l) {
        listener = l;
    }

    @Override
    public boolean onInterceptTouchEvent(MotionEvent ev) {
        switch (ev.getActionMasked()) {
            case MotionEvent.ACTION_DOWN:
                downX = ev.getX();
                downY = ev.getY();
                swiping = false;
                break;
            case MotionEvent.ACTION_MOVE:
                float dx = ev.getX() - downX;
                float dy = ev.getY() - downY;
                if (!swiping && Math.abs(dx) > touchSlop && Math.abs(dx) > Math.abs(dy) * 1.2f) {
                    swiping = true;
                    return true;
                }
                break;
            case MotionEvent.ACTION_UP:
            case MotionEvent.ACTION_CANCEL:
                swiping = false;
                break;
            default:
                break;
        }
        return false;
    }

    @Override
    public boolean onTouchEvent(MotionEvent ev) {
        switch (ev.getActionMasked()) {
            case MotionEvent.ACTION_MOVE:
                return true;
            case MotionEvent.ACTION_UP:
                float dx = ev.getX() - downX;
                float dy = ev.getY() - downY;
                if (listener != null && Math.abs(dx) > touchSlop * 2 && Math.abs(dx) > Math.abs(dy)) {
                    if (dx < 0) {
                        listener.onSwipeLeft();
                    } else {
                        listener.onSwipeRight();
                    }
                }
                swiping = false;
                return true;
            case MotionEvent.ACTION_CANCEL:
                swiping = false;
                return true;
            default:
                return true;
        }
    }
}
