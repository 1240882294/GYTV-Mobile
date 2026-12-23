package com.gytv.mobile;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.util.AttributeSet;
import android.view.View;

/**
 * 手机端播放器矢量图标（Canvas 自绘，零图片/零第三方依赖）：
 * 播放、暂停、上一集/下一集、返回、设置、锁、音量、列表、线路、关闭、加载、亮度、快进/快退等。
 */
public class GlyphView extends View {

    public static final int ICON_PLAY = 1;
    public static final int ICON_PAUSE = 2;
    public static final int ICON_NEXT = 3;
    public static final int ICON_PREV = 4;
    public static final int ICON_BACK = 5;
    public static final int ICON_GEAR = 6;
    public static final int ICON_LOCK = 7;
    public static final int ICON_UNLOCK = 8;
    public static final int ICON_VOLUME = 9;
    public static final int ICON_MUTE = 10;
    public static final int ICON_LIST = 11;
    public static final int ICON_SOURCE = 12;
    public static final int ICON_CLOSE = 13;
    public static final int ICON_LOADING = 14;
    public static final int ICON_CHECK = 15;
    public static final int ICON_BRIGHTNESS = 16;
    public static final int ICON_REPLAY = 17;
    public static final int ICON_FF = 18;
    public static final int ICON_REW = 19;
    public static final int ICON_SEARCH = 20;
    public static final int ICON_USER = 21;
    public static final int ICON_HOME = 22;
    public static final int ICON_FILM = 23;
    public static final int ICON_TV = 24;
    public static final int ICON_MIC = 25;
    public static final int ICON_SPARK = 26;
    public static final int ICON_CLOCK = 27;

    private int icon = ICON_PLAY;
    private int iconColor = Color.WHITE;
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path path = new Path();
    private final RectF rect = new RectF();

    public GlyphView(Context context) {
        super(context);
        init();
    }

    public GlyphView(Context context, AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    public GlyphView(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init();
    }

    private void init() {
        paint.setStyle(Paint.Style.FILL);
        paint.setStrokeCap(Paint.Cap.ROUND);
        paint.setStrokeJoin(Paint.Join.ROUND);
    }

    public void setIcon(int icon) {
        if (this.icon != icon) {
            this.icon = icon;
            invalidate();
        }
    }

    public int getIcon() {
        return icon;
    }

    public void setIconColor(int color) {
        if (this.iconColor != color) {
            this.iconColor = color;
            invalidate();
        }
    }

    @Override
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        int dw = (int) (40 * getResources().getDisplayMetrics().density + 0.5f);
        setMeasuredDimension(resolveSize(dw, widthMeasureSpec), resolveSize(dw, heightMeasureSpec));
    }

    @Override
    protected void onDraw(Canvas canvas) {
        float w = getWidth();
        float h = getHeight();
        if (w <= 0 || h <= 0) {
            return;
        }
        float cx = w / 2f;
        float cy = h / 2f;
        float s = Math.min(w, h) * 0.30f;
        paint.setColor(iconColor);
        paint.setStyle(Paint.Style.FILL);
        paint.setStrokeWidth(s * 0.24f);
        path.reset();
        switch (icon) {
            case ICON_PLAY:
                path.moveTo(cx - s * 0.72f, cy - s);
                path.lineTo(cx + s * 0.95f, cy);
                path.lineTo(cx - s * 0.72f, cy + s);
                path.close();
                canvas.drawPath(path, paint);
                break;
            case ICON_PAUSE:
                rect.set(cx - s * 0.78f, cy - s, cx - s * 0.16f, cy + s);
                canvas.drawRoundRect(rect, s * 0.2f, s * 0.2f, paint);
                rect.set(cx + s * 0.16f, cy - s, cx + s * 0.78f, cy + s);
                canvas.drawRoundRect(rect, s * 0.2f, s * 0.2f, paint);
                break;
            case ICON_NEXT:
                path.moveTo(cx - s * 1.15f, cy - s * 0.9f);
                path.lineTo(cx - s * 0.05f, cy);
                path.lineTo(cx - s * 1.15f, cy + s * 0.9f);
                path.close();
                canvas.drawPath(path, paint);
                rect.set(cx + s * 0.25f, cy - s * 0.9f, cx + s * 0.68f, cy + s * 0.9f);
                canvas.drawRoundRect(rect, s * 0.12f, s * 0.12f, paint);
                break;
            case ICON_PREV:
                path.moveTo(cx + s * 1.15f, cy - s * 0.9f);
                path.lineTo(cx + s * 0.05f, cy);
                path.lineTo(cx + s * 1.15f, cy + s * 0.9f);
                path.close();
                canvas.drawPath(path, paint);
                rect.set(cx - s * 0.68f, cy - s * 0.9f, cx - s * 0.25f, cy + s * 0.9f);
                canvas.drawRoundRect(rect, s * 0.12f, s * 0.12f, paint);
                break;
            case ICON_BACK:
                paint.setStyle(Paint.Style.STROKE);
                paint.setStrokeWidth(s * 0.32f);
                path.moveTo(cx + s * 0.35f, cy - s * 0.82f);
                path.lineTo(cx - s * 0.45f, cy);
                path.lineTo(cx + s * 0.35f, cy + s * 0.82f);
                canvas.drawPath(path, paint);
                break;
            case ICON_GEAR:
                for (int i = 0; i < 8; i++) {
                    canvas.save();
                    canvas.rotate(i * 45f, cx, cy);
                    rect.set(cx - s * 0.18f, cy - s * 1.02f, cx + s * 0.18f, cy - s * 0.55f);
                    canvas.drawRoundRect(rect, s * 0.08f, s * 0.08f, paint);
                    canvas.restore();
                }
                paint.setStyle(Paint.Style.STROKE);
                paint.setStrokeWidth(s * 0.42f);
                canvas.drawCircle(cx, cy, s * 0.55f, paint);
                break;
            case ICON_LOCK:
            case ICON_UNLOCK:
                rect.set(cx - s * 0.75f, cy - s * 0.12f, cx + s * 0.75f, cy + s * 0.95f);
                canvas.drawRoundRect(rect, s * 0.22f, s * 0.22f, paint);
                paint.setStyle(Paint.Style.STROKE);
                paint.setStrokeWidth(s * 0.28f);
                if (icon == ICON_LOCK) {
                    rect.set(cx - s * 0.45f, cy - s * 1.0f, cx + s * 0.45f, cy - s * 0.05f);
                    canvas.drawArc(rect, 180, 180, false, paint);
                    canvas.drawLine(cx - s * 0.45f, cy - s * 0.52f, cx - s * 0.45f, cy - s * 0.1f, paint);
                    canvas.drawLine(cx + s * 0.45f, cy - s * 0.52f, cx + s * 0.45f, cy - s * 0.1f, paint);
                } else {
                    rect.set(cx - s * 0.18f, cy - s * 1.0f, cx + s * 0.72f, cy - s * 0.05f);
                    canvas.drawArc(rect, 180, 180, false, paint);
                    canvas.drawLine(cx - s * 0.18f, cy - s * 0.52f, cx - s * 0.18f, cy - s * 0.1f, paint);
                }
                break;
            case ICON_VOLUME:
            case ICON_MUTE:
                path.moveTo(cx - s * 1.05f, cy - s * 0.38f);
                path.lineTo(cx - s * 0.55f, cy - s * 0.38f);
                path.lineTo(cx - s * 0.05f, cy - s * 0.88f);
                path.lineTo(cx - s * 0.05f, cy + s * 0.88f);
                path.lineTo(cx - s * 0.55f, cy + s * 0.38f);
                path.lineTo(cx - s * 1.05f, cy + s * 0.38f);
                path.close();
                canvas.drawPath(path, paint);
                paint.setStyle(Paint.Style.STROKE);
                paint.setStrokeWidth(s * 0.22f);
                if (icon == ICON_VOLUME) {
                    rect.set(cx - s * 0.25f, cy - s * 0.5f, cx + s * 0.75f, cy + s * 0.5f);
                    canvas.drawArc(rect, -48, 96, false, paint);
                    rect.set(cx - s * 0.25f, cy - s * 0.85f, cx + s * 1.15f, cy + s * 0.85f);
                    canvas.drawArc(rect, -48, 96, false, paint);
                } else {
                    canvas.drawLine(cx + s * 0.25f, cy - s * 0.55f, cx + s * 1.0f, cy + s * 0.55f, paint);
                    canvas.drawLine(cx + s * 1.0f, cy - s * 0.55f, cx + s * 0.25f, cy + s * 0.55f, paint);
                }
                break;
            case ICON_LIST:
                paint.setStyle(Paint.Style.STROKE);
                paint.setStrokeWidth(s * 0.26f);
                canvas.drawLine(cx - s * 0.85f, cy - s * 0.65f, cx + s * 0.95f, cy - s * 0.65f, paint);
                canvas.drawLine(cx - s * 0.85f, cy, cx + s * 0.95f, cy, paint);
                canvas.drawLine(cx - s * 0.85f, cy + s * 0.65f, cx + s * 0.95f, cy + s * 0.65f, paint);
                break;
            case ICON_SOURCE:
                paint.setStyle(Paint.Style.STROKE);
                paint.setStrokeWidth(s * 0.24f);
                canvas.drawLine(cx - s * 0.95f, cy - s * 0.42f, cx + s * 0.9f, cy - s * 0.42f, paint);
                path.moveTo(cx + s * 0.35f, cy - s * 0.82f);
                path.lineTo(cx + s * 0.95f, cy - s * 0.42f);
                path.lineTo(cx + s * 0.35f, cy - s * 0.02f);
                canvas.drawPath(path, paint);
                path.reset();
                canvas.drawLine(cx + s * 0.95f, cy + s * 0.42f, cx - s * 0.9f, cy + s * 0.42f, paint);
                path.moveTo(cx - s * 0.35f, cy + s * 0.02f);
                path.lineTo(cx - s * 0.95f, cy + s * 0.42f);
                path.lineTo(cx - s * 0.35f, cy + s * 0.82f);
                canvas.drawPath(path, paint);
                break;
            case ICON_CLOSE:
                paint.setStyle(Paint.Style.STROKE);
                paint.setStrokeWidth(s * 0.28f);
                canvas.drawLine(cx - s * 0.7f, cy - s * 0.7f, cx + s * 0.7f, cy + s * 0.7f, paint);
                canvas.drawLine(cx + s * 0.7f, cy - s * 0.7f, cx - s * 0.7f, cy + s * 0.7f, paint);
                break;
            case ICON_LOADING:
                paint.setStyle(Paint.Style.STROKE);
                paint.setStrokeWidth(s * 0.3f);
                rect.set(cx - s * 0.85f, cy - s * 0.85f, cx + s * 0.85f, cy + s * 0.85f);
                canvas.drawArc(rect, -90, 280, false, paint);
                break;
            case ICON_CHECK:
                paint.setStyle(Paint.Style.STROKE);
                paint.setStrokeWidth(s * 0.3f);
                path.moveTo(cx - s * 0.8f, cy);
                path.lineTo(cx - s * 0.15f, cy + s * 0.65f);
                path.lineTo(cx + s * 0.85f, cy - s * 0.7f);
                canvas.drawPath(path, paint);
                break;
            case ICON_BRIGHTNESS:
                canvas.drawCircle(cx, cy, s * 0.42f, paint);
                paint.setStyle(Paint.Style.STROKE);
                paint.setStrokeWidth(s * 0.2f);
                for (int i = 0; i < 8; i++) {
                    double a = Math.toRadians(i * 45);
                    float x1 = cx + (float) Math.cos(a) * s * 0.68f;
                    float y1 = cy + (float) Math.sin(a) * s * 0.68f;
                    float x2 = cx + (float) Math.cos(a) * s * 0.98f;
                    float y2 = cy + (float) Math.sin(a) * s * 0.98f;
                    canvas.drawLine(x1, y1, x2, y2, paint);
                }
                break;
            case ICON_REPLAY:
                paint.setStyle(Paint.Style.STROKE);
                paint.setStrokeWidth(s * 0.26f);
                rect.set(cx - s * 0.85f, cy - s * 0.85f, cx + s * 0.85f, cy + s * 0.85f);
                canvas.drawArc(rect, -60, 300, false, paint);
                path.moveTo(cx + s * 0.25f, cy - s * 1.05f);
                path.lineTo(cx + s * 0.95f, cy - s * 0.55f);
                path.lineTo(cx + s * 0.12f, cy - s * 0.52f);
                path.close();
                paint.setStyle(Paint.Style.FILL);
                canvas.drawPath(path, paint);
                break;
            case ICON_FF:
                path.moveTo(cx - s * 1.1f, cy - s * 0.7f);
                path.lineTo(cx - s * 0.25f, cy);
                path.lineTo(cx - s * 1.1f, cy + s * 0.7f);
                path.close();
                canvas.drawPath(path, paint);
                path.reset();
                path.moveTo(cx + s * 0.05f, cy - s * 0.7f);
                path.lineTo(cx + s * 0.9f, cy);
                path.lineTo(cx + s * 0.05f, cy + s * 0.7f);
                path.close();
                canvas.drawPath(path, paint);
                break;
            case ICON_REW:
                path.moveTo(cx + s * 1.1f, cy - s * 0.7f);
                path.lineTo(cx + s * 0.25f, cy);
                path.lineTo(cx + s * 1.1f, cy + s * 0.7f);
                path.close();
                canvas.drawPath(path, paint);
                path.reset();
                path.moveTo(cx - s * 0.05f, cy - s * 0.7f);
                path.lineTo(cx - s * 0.9f, cy);
                path.lineTo(cx - s * 0.05f, cy + s * 0.7f);
                path.close();
                canvas.drawPath(path, paint);
                break;
            case ICON_SEARCH:
                paint.setStyle(Paint.Style.STROKE);
                paint.setStrokeWidth(s * 0.28f);
                canvas.drawCircle(cx - s * 0.14f, cy - s * 0.14f, s * 0.58f, paint);
                canvas.drawLine(cx + s * 0.28f, cy + s * 0.28f, cx + s * 0.85f, cy + s * 0.85f, paint);
                break;
            case ICON_USER:
                paint.setStyle(Paint.Style.FILL);
                canvas.drawCircle(cx, cy - s * 0.42f, s * 0.38f, paint);
                paint.setStyle(Paint.Style.STROKE);
                paint.setStrokeWidth(s * 0.32f);
                rect.set(cx - s * 0.78f, cy + s * 0.08f, cx + s * 0.78f, cy + s * 1.42f);
                canvas.drawArc(rect, 190, 160, false, paint);
                break;
            case ICON_HOME:
                paint.setStyle(Paint.Style.STROKE);
                paint.setStrokeWidth(s * 0.24f);
                path.moveTo(cx - s * 0.95f, cy - s * 0.05f);
                path.lineTo(cx, cy - s * 0.95f);
                path.lineTo(cx + s * 0.95f, cy - s * 0.05f);
                canvas.drawPath(path, paint);
                path.reset();
                path.moveTo(cx - s * 0.72f, cy - s * 0.12f);
                path.lineTo(cx - s * 0.72f, cy + s * 0.92f);
                path.lineTo(cx + s * 0.72f, cy + s * 0.92f);
                path.lineTo(cx + s * 0.72f, cy - s * 0.12f);
                canvas.drawPath(path, paint);
                path.reset();
                path.moveTo(cx - s * 0.2f, cy + s * 0.92f);
                path.lineTo(cx - s * 0.2f, cy + s * 0.32f);
                path.lineTo(cx + s * 0.2f, cy + s * 0.32f);
                path.lineTo(cx + s * 0.2f, cy + s * 0.92f);
                canvas.drawPath(path, paint);
                break;
            case ICON_FILM:
                paint.setStyle(Paint.Style.STROKE);
                paint.setStrokeWidth(s * 0.22f);
                rect.set(cx - s * 0.92f, cy - s * 0.82f, cx + s * 0.92f, cy + s * 0.82f);
                canvas.drawRoundRect(rect, s * 0.2f, s * 0.2f, paint);
                canvas.drawLine(cx - s * 0.34f, cy - s * 0.8f, cx - s * 0.34f, cy + s * 0.8f, paint);
                canvas.drawLine(cx + s * 0.34f, cy - s * 0.8f, cx + s * 0.34f, cy + s * 0.8f, paint);
                break;
            case ICON_TV:
                paint.setStyle(Paint.Style.STROKE);
                paint.setStrokeWidth(s * 0.22f);
                rect.set(cx - s * 0.9f, cy - s * 0.55f, cx + s * 0.9f, cy + s * 0.72f);
                canvas.drawRoundRect(rect, s * 0.2f, s * 0.2f, paint);
                canvas.drawLine(cx - s * 0.5f, cy - s * 0.95f, cx - s * 0.15f, cy - s * 0.55f, paint);
                canvas.drawLine(cx + s * 0.5f, cy - s * 0.95f, cx + s * 0.15f, cy - s * 0.55f, paint);
                canvas.drawLine(cx - s * 0.45f, cy + s * 0.95f, cx + s * 0.45f, cy + s * 0.95f, paint);
                break;
            case ICON_MIC:
                paint.setStyle(Paint.Style.STROKE);
                paint.setStrokeWidth(s * 0.24f);
                rect.set(cx - s * 0.36f, cy - s * 0.98f, cx + s * 0.36f, cy + s * 0.3f);
                canvas.drawRoundRect(rect, s * 0.36f, s * 0.36f, paint);
                rect.set(cx - s * 0.72f, cy - s * 0.42f, cx + s * 0.72f, cy + s * 0.52f);
                canvas.drawArc(rect, 0, 180, false, paint);
                canvas.drawLine(cx, cy + s * 0.52f, cx, cy + s * 0.95f, paint);
                break;
            case ICON_SPARK:
                paint.setStyle(Paint.Style.STROKE);
                paint.setStrokeWidth(s * 0.22f);
                path.moveTo(cx, cy - s);
                path.quadTo(cx + s * 0.18f, cy - s * 0.18f, cx + s, cy);
                path.quadTo(cx + s * 0.18f, cy + s * 0.18f, cx, cy + s);
                path.quadTo(cx - s * 0.18f, cy + s * 0.18f, cx - s, cy);
                path.quadTo(cx - s * 0.18f, cy - s * 0.18f, cx, cy - s);
                canvas.drawPath(path, paint);
                break;
            case ICON_CLOCK:
                paint.setStyle(Paint.Style.STROKE);
                paint.setStrokeWidth(s * 0.22f);
                canvas.drawCircle(cx, cy, s * 0.9f, paint);
                canvas.drawLine(cx, cy - s * 0.45f, cx, cy, paint);
                canvas.drawLine(cx, cy, cx + s * 0.38f, cy + s * 0.22f, paint);
                break;
            default:
                break;
        }
    }
}
