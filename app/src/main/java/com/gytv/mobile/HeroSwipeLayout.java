package com.gytv.mobile;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.ValueAnimator;
import android.content.Context;
import android.util.AttributeSet;
import android.view.MotionEvent;
import android.view.VelocityTracker;
import android.view.View;
import android.view.ViewConfiguration;
import android.view.ViewParent;
import android.view.animation.DecelerateInterpolator;
import android.widget.FrameLayout;

/**
 * 首页 Hero 轮播容器（V1.5.31：按录屏问题重做滑动过渡）。
 *  - 只移动 setDragViews 指定的内容层（当前海报 + 文案按钮），顶部栏保持固定不动；
 *  - setPeekViews 指定的上一张 / 下一张预览海报放在最底层，拖动时与当前页左右无缝衔接，
 *    不再出现「整块 Hero 被拖出屏幕、露出大片黑底」；
 *  - 松手后按滑动距离（屏宽 14%）或甩动速度平滑翻页，未达阈值则回弹；
 *    翻页动画结束后先回调 onSwipeLeft/Right 让 Activity 同步切换数据，再复位位移，避免闪回旧画面；
 *  - 首页 Hero 位于纵向 ScrollView 内：水平手势立即禁止父容器拦截，明显转纵向时释放、交还页面滚动；
 *  - 轻触（未超过 touchSlop）仍交给内部按钮（立即播放 / 详情 / 顶栏图标）。
 */
public class HeroSwipeLayout extends FrameLayout {

    public interface OnSwipeListener {
        /** 左滑：下一张 */
        void onSwipeLeft();

        /** 右滑：上一张 */
        void onSwipeRight();

        /** 手指按下 / 开始手势：暂停自动轮播 */
        void onDragStart();

        /** 手势结束（含翻页 / 回弹动画结束）：恢复自动轮播 */
        void onDragEnd();
    }

    private final int touchSlop;
    private final int minFlingVelocity;
    private float downX;
    private float downY;
    private boolean allowedDisallow;
    private boolean dragging;
    private boolean settling;
    private float currentOffset;
    private VelocityTracker velocityTracker;
    private ValueAnimator animator;
    private OnSwipeListener listener;
    private View[] dragViews = new View[0];
    private View peekPrev;
    private View peekNext;
    private View fadeView;
    private boolean pagingEnabled = true;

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

    /** 跟随手指平移的视图（当前海报 + 文案层）；顶栏等不在此列的视图保持不动 */
    public void setDragViews(View... views) {
        dragViews = views == null ? new View[0] : views;
    }

    /** 上一张 / 下一张预览海报（位于最底层，拖动时从左右两侧进入） */
    public void setPeekViews(View prev, View next) {
        peekPrev = prev;
        peekNext = next;
        applyOffset(currentOffset);
    }

    /** 随滑动淡出的视图（文案层）；翻页完成后由 Activity 负责淡入 */
    public void setFadeView(View v) {
        fadeView = v;
    }

    /** 仅 1 张海报时关闭翻页拖动（点击与纵向滚动不受影响） */
    public void setPagingEnabled(boolean enabled) {
        pagingEnabled = enabled;
        if (!enabled && !dragging && !settling) {
            applyOffset(0f);
        }
    }

    @Override
    protected void onSizeChanged(int w, int h, int oldw, int oldh) {
        super.onSizeChanged(w, h, oldw, oldh);
        if (!dragging && !settling) {
            currentOffset = 0f;
        }
        applyOffset(currentOffset);
    }

    @Override
    public boolean dispatchTouchEvent(MotionEvent ev) {
        final int action = ev.getActionMasked();
        if (action == MotionEvent.ACTION_DOWN) {
            cancelAnimation();
            if (currentOffset != 0f) {
                applyOffset(0f);
            }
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
            if (listener != null) {
                listener.onDragStart();
            }
            super.dispatchTouchEvent(ev);
            // 必须返回 true：即使子视图不消费，也要让本容器持续收到 MOVE/UP
            return true;
        }

        if (action == MotionEvent.ACTION_MOVE) {
            float dx = ev.getX() - downX;
            float dy = ev.getY() - downY;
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
                // 阶段二：超过 touchSlop 才真正进入拖动，并取消子视图按压状态（防止误触按钮）
                if (pagingEnabled && absDx > touchSlop && absDx > absDy) {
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
                int w = getWidth();
                float max = w > 0 ? w : 1f;
                applyOffset(clamp(dx, -max, max));
                return true;
            }
        }

        if (action == MotionEvent.ACTION_UP) {
            if (dragging) {
                dragging = false;
                if (velocityTracker != null) {
                    velocityTracker.addMovement(ev);
                    velocityTracker.computeCurrentVelocity(1000);
                }
                float vx = velocityTracker != null ? velocityTracker.getXVelocity() : 0f;
                float dx = ev.getX() - downX;
                float dy = ev.getY() - downY;
                float w = getWidth() > 0 ? getWidth() : 1f;
                float distThreshold = Math.max(touchSlop * 2f, w * 0.14f);
                float flingThreshold = Math.max(minFlingVelocity, 600f);
                boolean horizontal = Math.abs(dx) >= Math.abs(dy);
                boolean byDistance = horizontal && Math.abs(dx) >= distThreshold;
                boolean byFling = horizontal && Math.abs(vx) >= flingThreshold
                        && Math.abs(dx) > touchSlop;
                int direction = 0;
                if (byDistance) {
                    direction = dx < 0 ? 1 : -1;
                } else if (byFling) {
                    direction = vx < 0 ? 1 : -1;
                }
                allowedDisallow = false;
                recycleVelocity();
                if (direction != 0 && pagingEnabled) {
                    AppLog.i("Home", "Hero 手势翻页 dx=" + Math.round(dx) + " vx=" + Math.round(vx)
                            + " 距离阈值=" + Math.round(distThreshold));
                    settle(direction);
                } else {
                    settle(0);
                }
                return true;
            }
            recycleVelocity();
            if (listener != null) {
                listener.onDragEnd();
            }
            super.dispatchTouchEvent(ev);
            return true;
        }

        if (action == MotionEvent.ACTION_CANCEL) {
            boolean wasDragging = dragging;
            dragging = false;
            allowedDisallow = false;
            recycleVelocity();
            if (wasDragging) {
                settle(0);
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

    /** 松手后的动画：direction = 1 左滑翻到下一张，-1 右滑翻到上一张，0 回弹 */
    private void settle(final int direction) {
        final int w = getWidth();
        if (w <= 0 || direction == 0) {
            animateTo(0f, 0);
            return;
        }
        animateTo(direction > 0 ? -w : w, direction);
    }

    private void animateTo(final float target, final int direction) {
        cancelAnimation();
        final float from = currentOffset;
        if (Math.abs(target - from) < 1f) {
            onSettleEnd(direction);
            return;
        }
        settling = true;
        animator = ValueAnimator.ofFloat(from, target);
        float dist = Math.abs(target - from);
        long duration = (long) (110 + 150 * Math.min(1f, dist / Math.max(1, getWidth())));
        animator.setDuration(Math.max(110L, Math.min(240L, duration)));
        animator.setInterpolator(new DecelerateInterpolator(1.6f));
        animator.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() {
            @Override
            public void onAnimationUpdate(ValueAnimator a) {
                applyOffset((Float) a.getAnimatedValue());
            }
        });
        animator.addListener(new AnimatorListenerAdapter() {
            @Override
            public void onAnimationEnd(Animator a) {
                settling = false;
                onSettleEnd(direction);
            }

            @Override
            public void onAnimationCancel(Animator a) {
                settling = false;
            }
        });
        animator.start();
    }

    private void onSettleEnd(int direction) {
        if (direction != 0) {
            // 先让 Activity 同步切换新海报 / 新文案（同一帧内完成，避免闪回旧画面），再复位位移
            if (listener != null) {
                if (direction > 0) {
                    listener.onSwipeLeft();
                } else {
                    listener.onSwipeRight();
                }
            }
            currentOffset = 0f;
            applyOffsetInternal(0f, false);
            if (listener != null) {
                listener.onDragEnd();
            }
        } else {
            applyOffset(0f);
            if (listener != null) {
                listener.onDragEnd();
            }
        }
    }

    private void applyOffset(float offset) {
        applyOffsetInternal(offset, true);
    }

    private void applyOffsetInternal(float offset, boolean applyFade) {
        int w = getWidth();
        currentOffset = offset;
        for (int i = 0; i < dragViews.length; i++) {
            View v = dragViews[i];
            if (v != null) {
                v.setTranslationX(offset);
            }
        }
        if (w > 0) {
            if (peekNext != null) {
                peekNext.setTranslationX(w + offset);
            }
            if (peekPrev != null) {
                peekPrev.setTranslationX(-w + offset);
            }
        }
        if (applyFade && fadeView != null && w > 0) {
            float alpha = 1f - Math.min(1f, Math.abs(offset) / w * 1.7f);
            fadeView.setAlpha(Math.max(0f, alpha));
        }
    }

    private void cancelAnimation() {
        if (animator != null) {
            animator.removeAllListeners();
            animator.cancel();
            animator = null;
        }
        settling = false;
    }

    private static float clamp(float v, float min, float max) {
        return v < min ? min : (v > max ? max : v);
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
