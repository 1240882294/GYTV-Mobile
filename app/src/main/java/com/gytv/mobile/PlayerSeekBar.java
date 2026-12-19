package com.gytv.mobile;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.util.AttributeSet;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewParent;

/**
 * 手机端播放进度条（Canvas 自绘，Web 风格）：
 * 半透明圆角轨道 + 青色已播进度（#06B6D4）+ 白色圆形滑块；
 * 支持按住拖动并回调 onScrubStart / onScrub / onScrubEnd。
 */
public class PlayerSeekBar extends View {

    public interface Listener {
        void onScrubStart();

        void onScrub(float fraction);

        void onScrubEnd(float fraction);
    }

    private int max = 1000;
    private int progress = 0;
    private boolean dragging = false;
    private boolean touchEnabled = true;
    private Listener listener;

    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final float density;

    public PlayerSeekBar(Context context) {
        super(context);
        density = context.getResources().getDisplayMetrics().density;
    }

    public PlayerSeekBar(Context context, AttributeSet attrs) {
        super(context, attrs);
        density = context.getResources().getDisplayMetrics().density;
    }

    public void setListener(Listener listener) {
        this.listener = listener;
    }

    public void setMaxValue(int max) {
        int m = Math.max(1, max);
        if (this.max != m) {
            this.max = m;
            invalidate();
        }
    }

    public void setProgressValue(int value) {
        if (dragging) {
            return;
        }
        int v = Math.max(0, Math.min(max, value));
        if (progress != v) {
            progress = v;
            invalidate();
        }
    }

    public void setTouchEnabled(boolean enabled) {
        this.touchEnabled = enabled;
    }

    public boolean isDragging() {
        return dragging;
    }

    @Override
    protected void onDraw(Canvas canvas) {
        float w = getWidth();
        float h = getHeight();
        float cy = h / 2f;
        float pad = 8 * density;
        float left = pad;
        float right = Math.max(left + 1, w - pad);
        float span = right - left;

        float trackH = (dragging ? 5f : 4f) * density;
        paint.setColor(0x33FFFFFF);
        canvas.drawRoundRect(left, cy - trackH / 2f, right, cy + trackH / 2f, trackH / 2f, trackH / 2f, paint);

        float fraction = max > 0 ? (float) progress / (float) max : 0f;
        fraction = Math.max(0f, Math.min(1f, fraction));
        float playedRight = left + span * fraction;
        if (playedRight > left) {
            paint.setColor(0xFF06B6D4);
            canvas.drawRoundRect(left, cy - trackH / 2f, playedRight, cy + trackH / 2f, trackH / 2f, trackH / 2f, paint);
        }
        float thumbR = (dragging ? 8f : 6f) * density;
        paint.setColor(0x3306B6D4);
        canvas.drawCircle(playedRight, cy, thumbR + 4 * density, paint);
        paint.setColor(0xFFFFFFFF);
        canvas.drawCircle(playedRight, cy, thumbR, paint);
    }

    private float fractionAt(float x) {
        float pad = 8 * density;
        float left = pad;
        float right = Math.max(left + 1, getWidth() - pad);
        return Math.max(0f, Math.min(1f, (x - left) / (right - left)));
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        if (!touchEnabled) {
            return false;
        }
        switch (event.getActionMasked()) {
            case MotionEvent.ACTION_DOWN:
                dragging = true;
                ViewParent parent = getParent();
                if (parent != null) {
                    parent.requestDisallowInterceptTouchEvent(true);
                }
                progress = Math.round(fractionAt(event.getX()) * max);
                if (listener != null) {
                    listener.onScrubStart();
                    listener.onScrub((float) progress / max);
                }
                invalidate();
                return true;
            case MotionEvent.ACTION_MOVE:
                if (dragging) {
                    progress = Math.round(fractionAt(event.getX()) * max);
                    if (listener != null) {
                        listener.onScrub((float) progress / max);
                    }
                    invalidate();
                }
                return true;
            case MotionEvent.ACTION_UP:
            case MotionEvent.ACTION_CANCEL:
                if (dragging) {
                    dragging = false;
                    float fraction = fractionAt(event.getX());
                    if (listener != null) {
                        listener.onScrubEnd(fraction);
                    }
                    invalidate();
                }
                return true;
            default:
                return false;
        }
    }
}
