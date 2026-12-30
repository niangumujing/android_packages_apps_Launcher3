/*
 * Copyright (C) 2026 The Android Open Source Project
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package com.android.quickstep.views;

import android.content.Context;
import android.content.res.Resources;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.ColorFilter;
import android.graphics.LinearGradient;
import android.graphics.Outline;
import android.graphics.Paint;
import android.graphics.PixelFormat;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.drawable.Drawable;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.android.launcher3.R;

/**
 * Translucent liquid-glass pill drawable for the Overview Clear All action button when window blur
 * is active. Layers a translucent Monet glass fill, a vertical top-to-bottom specular sheen, and a
 * directional luminous gradient rim without interior stroke bleed.
 */
final class OverviewGlassPillDrawable extends Drawable {
    private static final float[] SHEEN_POSITIONS = {0f, 0.28f, 0.62f, 1f};
    private static final float[] RIM_POSITIONS = {0f, 0.45f, 1f};
    private static final float OUTLINE_ALPHA = 0.85f;

    private final Paint mFillPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint mSheenPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint mRimPaint = new Paint(Paint.ANTI_ALIAS_FLAG);

    private final RectF mFillRect = new RectF();
    private final RectF mRimRect = new RectF();

    private final float mCornerRadiusPx;
    private final float mRimWidthPx;
    private final int mFillColor;
    private final int[] mSheenColors;
    private final int[] mRimColors;

    private float mRadius;
    private float mRimRadius;
    private int mAlpha = 255;

    OverviewGlassPillDrawable(@NonNull Context context) {
        Resources res = context.getResources();
        mCornerRadiusPx = res.getDimension(R.dimen.overview_actions_button_radius);
        mRimWidthPx = res.getDimension(R.dimen.overview_actions_clear_all_rim_width);

        mFillColor = context.getColor(R.color.overview_clear_all_glass_fill);
        mSheenColors = new int[] {
                context.getColor(R.color.overview_clear_all_glass_sheen_top),
                context.getColor(R.color.overview_clear_all_glass_sheen_mid),
                Color.TRANSPARENT,
                context.getColor(R.color.overview_clear_all_glass_sheen_bottom)
        };
        mRimColors = new int[] {
                context.getColor(R.color.overview_clear_all_glass_rim_top),
                context.getColor(R.color.overview_clear_all_glass_rim_mid),
                context.getColor(R.color.overview_clear_all_glass_rim_bottom)
        };

        mFillPaint.setStyle(Paint.Style.FILL);
        mFillPaint.setColor(mFillColor);

        mSheenPaint.setStyle(Paint.Style.FILL);

        mRimPaint.setStyle(Paint.Style.STROKE);
        mRimPaint.setStrokeWidth(mRimWidthPx);
    }

    @Override
    protected void onBoundsChange(@NonNull Rect bounds) {
        super.onBoundsChange(bounds);
        mFillRect.set(bounds);
        if (mFillRect.isEmpty()) {
            mSheenPaint.setShader(null);
            mRimPaint.setShader(null);
            return;
        }

        mRadius = computePillRadius(bounds);
        float rimInset = mRimWidthPx * 0.5f;
        mRimRect.set(
                bounds.left + rimInset,
                bounds.top + rimInset,
                bounds.right - rimInset,
                bounds.bottom - rimInset);
        mRimRadius = Math.max(0f, mRadius - rimInset);

        mSheenPaint.setShader(new LinearGradient(
                0f, mFillRect.top,
                0f, mFillRect.bottom,
                mSheenColors,
                SHEEN_POSITIONS,
                Shader.TileMode.CLAMP));

        mRimPaint.setShader(new LinearGradient(
                0f, mRimRect.top,
                0f, mRimRect.bottom,
                mRimColors,
                RIM_POSITIONS,
                Shader.TileMode.CLAMP));
    }

    @Override
    public void draw(@NonNull Canvas canvas) {
        if (mFillRect.isEmpty()) {
            return;
        }
        canvas.drawRoundRect(mFillRect, mRadius, mRadius, mFillPaint);
        canvas.drawRoundRect(mFillRect, mRadius, mRadius, mSheenPaint);
        canvas.drawRoundRect(mRimRect, mRimRadius, mRimRadius, mRimPaint);
    }

    @Override
    public void setAlpha(int alpha) {
        if (mAlpha == alpha) {
            return;
        }
        mAlpha = alpha;
        float scale = alpha / 255f;
        mFillPaint.setAlpha(Math.round(Color.alpha(mFillColor) * scale));
        mSheenPaint.setAlpha(alpha);
        mRimPaint.setAlpha(alpha);
        invalidateSelf();
    }

    @Override
    public int getAlpha() {
        return mAlpha;
    }

    @Override
    public void setColorFilter(@Nullable ColorFilter colorFilter) {
        mFillPaint.setColorFilter(colorFilter);
        mSheenPaint.setColorFilter(colorFilter);
        mRimPaint.setColorFilter(colorFilter);
        invalidateSelf();
    }

    @Override
    @SuppressWarnings("deprecation")
    public int getOpacity() {
        return PixelFormat.TRANSLUCENT;
    }

    @Override
    public void getOutline(@NonNull Outline outline) {
        Rect bounds = getBounds();
        if (bounds.isEmpty()) {
            outline.setEmpty();
            return;
        }
        outline.setRoundRect(bounds, computePillRadius(bounds));
        outline.setAlpha(OUTLINE_ALPHA * (mAlpha / 255f));
    }

    private float computePillRadius(@NonNull Rect bounds) {
        return Math.min(mCornerRadiusPx, Math.min(bounds.width(), bounds.height()) * 0.5f);
    }
}
