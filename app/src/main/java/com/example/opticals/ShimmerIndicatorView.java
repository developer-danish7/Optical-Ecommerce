package com.example.opticals;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Shader;
import android.util.AttributeSet;
import android.view.View;

import androidx.annotation.Nullable;

public class ShimmerIndicatorView extends View {

    private Paint paint;
    private float progress = 0f;

    public ShimmerIndicatorView(Context context) {
        super(context);
        init();
    }

    public ShimmerIndicatorView(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    private void init() {
        paint = new Paint();
        paint.setStrokeWidth(12f);
        paint.setStyle(Paint.Style.STROKE);
        paint.setAntiAlias(true);
    }

    public void setProgress(int position, int total) {
        if (total <= 1) {
            progress = 1f;
        } else {
            progress = (position + 1f) / total;
        }
        invalidate();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);

        int width = getWidth();
        int height = getHeight();

        LinearGradient gradient = new LinearGradient(
                0, 0, width, 0,
                new int[]{0xFFE91E63, 0xFF9C27B0, 0xFF2196F3}, // pink → purple → blue
                null, Shader.TileMode.CLAMP);

        paint.setShader(gradient);

        canvas.drawLine(0, height / 2f, width * progress, height / 2f, paint);
    }
}
