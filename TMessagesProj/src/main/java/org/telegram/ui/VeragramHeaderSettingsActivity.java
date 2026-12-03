package org.telegram.ui;

import android.animation.ValueAnimator;
import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.Shader;
import android.view.Gravity;
import android.view.View;
import android.view.ViewParent;
import android.view.ViewGroup;
import android.view.animation.LinearInterpolator;
import android.widget.FrameLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import org.telegram.messenger.ApplicationLoader;
import org.telegram.messenger.R;
import org.telegram.ui.ActionBar.ActionBar;
import org.telegram.ui.ActionBar.AlertDialog;
import org.telegram.ui.ActionBar.BaseFragment;
import org.telegram.ui.Components.LayoutHelper;
import org.telegram.ui.Components.RecyclerListView;

/**
 * Veragram animated home-header presets. Selection is stored independently from Telegram themes.
 * Rendering is vector-based and scales to the available display size; no large bitmap is decoded.
 */
public class VeragramHeaderSettingsActivity extends BaseFragment {
    public static final String PREFS = "veragram_features";
    public static final String KEY_HEADER_STYLE = "home_header_style";
    private static final String[] NAMES = {
        "Красная пиксельная луна",
        "Чёрно-белая сакура",
        "Фиолетовая пиксельная ночь",
        "Северное сияние",
        "Волк воет на луну"
    };

    private SharedPreferences preferences;
    private HeaderPreview preview;
    private RecyclerListView listView;

    @Override
    protected boolean useSimpleActionBar() {
        return true;
    }

    @Override
    public View createView(Context context) {
        setHasOwnBackground(true);
        preferences = ApplicationLoader.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        simpleActionBar.setBackButtonImage(R.drawable.ic_ab_back);
        simpleActionBar.setTitle("Шапка Veragram");
        simpleActionBar.setActionBarMenuOnItemClick(new ActionBar.ActionBarMenuOnItemClick() {
            @Override public void onItemClick(int id) {
                if (id == -1) finishFragment();
            }
        });

        FrameLayout root = new FrameLayout(context);
        fragmentView = root;
        preview = new HeaderPreview(context);
        preview.setStyle(preferences.getInt(KEY_HEADER_STYLE, 0));
        root.addView(preview, LayoutHelper.createFrame(LayoutHelper.MATCH_PARENT, 196, Gravity.TOP));

        listView = new RecyclerListView(context);
        listView.setLayoutManager(new LinearLayoutManager(context));
        listView.setBackgroundColor(Color.TRANSPARENT);
        listView.setAdapter(new PresetAdapter(context));
        listView.setOnItemClickListener((view, position) -> {
            preferences.edit().putInt(KEY_HEADER_STYLE, position).apply();
            preview.setStyle(position);
            listView.getAdapter().notifyDataSetChanged();
        });
        FrameLayout.LayoutParams listParams = LayoutHelper.createFrame(
            LayoutHelper.MATCH_PARENT, LayoutHelper.MATCH_PARENT, Gravity.TOP, 0, 204, 0, 0
        );
        root.addView(listView, listParams);
        return fragmentView;
    }

    private class PresetAdapter extends RecyclerListView.SelectionAdapter {
        private final Context context;
        PresetAdapter(Context context) { this.context = context; }
        @Override public int getItemCount() { return NAMES.length; }
        @Override public boolean isEnabled(RecyclerView.ViewHolder holder) { return true; }

        @NonNull
        @Override public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int type) {
            TextView row = new TextView(context);
            row.setTextSize(16);
            row.setTextColor(0xffeeeeee);
            row.setGravity(Gravity.CENTER_VERTICAL);
            row.setPadding(20, 0, 20, 0);
            row.setBackgroundColor(Color.TRANSPARENT);
            row.setLayoutParams(new RecyclerView.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, (int) (56 * context.getResources().getDisplayMetrics().density)
            ));
            return new RecyclerListView.Holder(row);
        }

        @Override public void onBindViewHolder(@NonNull RecyclerView.ViewHolder holder, int position) {
            TextView row = (TextView) holder.itemView;
            boolean selected = preferences.getInt(KEY_HEADER_STYLE, 0) == position;
            row.setText((selected ? "✓   " : "     ") + NAMES[position]);
            row.setTextColor(selected ? 0xff55aaff : 0xffeeeeee);
        }
    }

    /** Lightweight animated vector preview; animation stops automatically when detached. */
    public static class HeaderPreview extends View {
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final ValueAnimator animator;
        private int style;
        private float phase;
        private boolean showBranding = true;
        private boolean drawInView = true;

        public HeaderPreview(Context context) {
            super(context);
            // Keep the preview hardware accelerated; all primitives used below are GPU-supported.
            animator = ValueAnimator.ofFloat(0f, 1f);
            animator.setDuration(12000);
            animator.setInterpolator(new LinearInterpolator());
            animator.setRepeatCount(ValueAnimator.INFINITE);
            animator.addUpdateListener(a -> {
                phase = (float) a.getAnimatedValue();
                invalidate();
                // The expanded scene is drawn by DialogsActivity.ContentView, outside
                // this ActionBar child's bounds. Invalidate ancestors so stories and
                // folder-tab portions are animated on every frame as well.
                if (!drawInView) {
                    ViewParent parent = getParent();
                    while (parent != null) {
                        if (parent instanceof View) {
                            ((View) parent).invalidate();
                        }
                        parent = parent.getParent();
                    }
                }
            });
        }

        public void setStyle(int value) {
            style = Math.max(0, Math.min(4, value));
            invalidate();
        }

        public void setShowBranding(boolean show) {
            showBranding = show;
            invalidate();
        }

        /** Disables the compact preview when this instance only drives a larger backdrop. */
        public void setDrawInView(boolean draw) {
            drawInView = draw;
            invalidate();
        }

        @Override protected void onAttachedToWindow() {
            super.onAttachedToWindow();
            if (!animator.isStarted()) animator.start();
        }

        @Override protected void onDetachedFromWindow() {
            animator.cancel();
            super.onDetachedFromWindow();
        }

        @Override
        protected void onDraw(Canvas canvas) {
            super.onDraw(canvas);
            if (drawInView) {
                drawArtwork(canvas, getWidth(), getHeight());
            }
        }

        /** Draws the same animated scene into the larger home-header backdrop. */
        public void drawBackground(Canvas canvas, float width, float height) {
            drawArtwork(canvas, width, height);
        }

        private void drawArtwork(Canvas canvas, float width, float height) {
            final float w = width;
            final float h = height;
            if (w <= 0 || h <= 0) return;

            final float density = getResources().getDisplayMetrics().density;
            final float drift = (float) Math.sin(phase * Math.PI * 2.0);
            final int[][] palettes = {
                {0xff100913, 0xff8e2439},
                {0xff080b12, 0xff626b76},
                {0xff0a0825, 0xff4c2b83},
                {0xff04172d, 0xff087d83},
                {0xff07101c, 0xff34485e}
            };
            paint.setStyle(Paint.Style.FILL);
            paint.setShader(new LinearGradient(0, 0, w, h, palettes[style][0], palettes[style][1], Shader.TileMode.CLAMP));
            canvas.drawRect(0, 0, w, h, paint);
            paint.setShader(null);

            // Distant stars: a restrained parallax shimmer shared by the night scenes.
            for (int i = 0; i < 34; i++) {
                float x = (i * 97.31f + w * .013f * drift * (i % 3 + 1)) % w;
                float y = (i * 43.17f) % (h * .78f);
                int alpha = 75 + (int) (75 * (.5f + .5f * Math.sin(phase * 6.28f + i)));
                paint.setColor(style == 1 ? 0xffe9e9ed : 0xfff4f4ff);
                paint.setAlpha(alpha);
                float r = (i % 4 == 0 ? 1.5f : .75f) * density;
                canvas.drawCircle(x, y, r, paint);
            }
            paint.setAlpha(255);

            final float moonX = w * (style == 4 ? .76f : .73f) + w * .012f * drift;
            final float moonY = h * .39f;
            final float moonR = Math.min(w, h) * (style == 0 ? .27f : .235f);
            int moonColor = style == 0 ? 0xffff6470 : style == 1 ? 0xffe7e7e9 : 0xffe2edff;

            // Soft lunar halo.
            paint.setColor(moonColor);
            paint.setAlpha(24);
            canvas.drawCircle(moonX, moonY, moonR * 1.65f, paint);
            paint.setAlpha(42);
            canvas.drawCircle(moonX, moonY, moonR * 1.3f, paint);
            paint.setAlpha(245);
            canvas.drawCircle(moonX, moonY, moonR, paint);
            paint.setAlpha(255);

            if (style == 0) {
                // Pixel moon and distant block skyline.
                paint.setColor(0xff6d2035);
                float cell = Math.max(3f * density, moonR * .12f);
                for (int y = 0; y < 7; y++) {
                    for (int x = 0; x < 7; x++) {
                        if ((x * 3 + y * 5) % 4 == 0) {
                            float px = moonX - moonR * .72f + x * cell * .72f;
                            float py = moonY - moonR * .62f + y * cell * .72f;
                            canvas.drawRect(px, py, px + cell * .55f, py + cell * .55f, paint);
                        }
                    }
                }
                paint.setColor(0xff160d1a);
                Path skyline = new Path();
                skyline.moveTo(0, h);
                skyline.lineTo(0, h * .82f);
                skyline.lineTo(w * .12f, h * .82f);
                skyline.lineTo(w * .12f, h * .69f);
                skyline.lineTo(w * .19f, h * .69f);
                skyline.lineTo(w * .19f, h * .86f);
                skyline.lineTo(w * .29f, h * .86f);
                skyline.lineTo(w * .29f, h * .75f);
                skyline.lineTo(w * .38f, h * .75f);
                skyline.lineTo(w * .38f, h);
                skyline.close();
                canvas.drawPath(skyline, paint);
            } else if (style == 1) {
                // Ink-like sakura branches and drifting five-petal blossoms.
                paint.setColor(0xff17191e);
                paint.setStyle(Paint.Style.STROKE);
                paint.setStrokeWidth(3.2f * density);
                paint.setStrokeCap(Paint.Cap.ROUND);
                Path branch = new Path();
                branch.moveTo(-w * .04f, h * .92f);
                branch.cubicTo(w * .2f, h * .65f, w * .18f, h * .36f, w * .48f, h * .16f);
                branch.moveTo(w * .12f, h * .72f);
                branch.cubicTo(w * .3f, h * .62f, w * .42f, h * .62f, w * .58f, h * .49f);
                branch.moveTo(w * .3f, h * .43f);
                branch.cubicTo(w * .38f, h * .31f, w * .39f, h * .22f, w * .37f, h * .08f);
                canvas.drawPath(branch, paint);
                paint.setStyle(Paint.Style.FILL);
                for (int i = 0; i < 13; i++) {
                    float x = (i * 61f + drift * 10f) % (w + 24f) - 12f;
                    float y = (i * 29f + (float) Math.sin(phase * 6.28f + i) * 9f) % h;
                    drawBlossom(canvas, x, y, (2.2f + i % 3) * density, 0xfff0dce3);
                }
                paint.setColor(0xff11151d);
                Path ground = new Path();
                ground.moveTo(0, h * .92f);
                ground.quadTo(w * .5f, h * .82f, w, h * .94f);
                ground.lineTo(w, h);
                ground.lineTo(0, h);
                ground.close();
                canvas.drawPath(ground, paint);
            } else if (style == 2) {
                // Violet nebula ribbons and tiny luminous dust.
                paint.setStyle(Paint.Style.STROKE);
                paint.setStrokeCap(Paint.Cap.ROUND);
                for (int i = 0; i < 4; i++) {
                    paint.setStrokeWidth((7f - i) * density);
                    paint.setColor(i % 2 == 0 ? 0x447e5cff : 0x4455a8ff);
                    Path nebula = new Path();
                    nebula.moveTo(-w * .05f, h * (.3f + i * .13f));
                    nebula.cubicTo(w * .25f, h * (.05f + i * .12f + drift * .035f),
                            w * .62f, h * (.72f - i * .1f), w * 1.05f, h * (.28f + i * .1f));
                    canvas.drawPath(nebula, paint);
                }
                paint.setStyle(Paint.Style.FILL);
                for (int i = 0; i < 18; i++) {
                    float x = (i * 53f + drift * 14f + w) % w;
                    float y = (i * 31f) % h;
                    paint.setColor(i % 2 == 0 ? 0xffc7a5ff : 0xff8fb8ff);
                    paint.setAlpha(90 + (i % 4) * 35);
                    canvas.drawCircle(x, y, (1.2f + i % 3) * density, paint);
                }
                paint.setAlpha(255);
            } else if (style == 3) {
                // Layered flowing northern lights.
                paint.setStyle(Paint.Style.STROKE);
                paint.setStrokeCap(Paint.Cap.ROUND);
                for (int i = 0; i < 5; i++) {
                    paint.setStrokeWidth((11f - i * 1.5f) * density);
                    paint.setColor(i % 2 == 0 ? 0x3375f4d3 : 0x3355a9db);
                    Path aurora = new Path();
                    aurora.moveTo(-w * .08f, h * (.72f - i * .055f));
                    aurora.cubicTo(w * .24f, h * (.05f + i * .06f + drift * .08f),
                            w * .63f, h * (.88f - i * .08f - drift * .04f), w * 1.08f, h * (.24f + i * .07f));
                    canvas.drawPath(aurora, paint);
                }
                paint.setStyle(Paint.Style.FILL);
            } else {
                // Mountain ridge and a recognizable seated wolf howling toward the moon.
                paint.setColor(0xff111d2b);
                Path ridge = new Path();
                ridge.moveTo(0, h);
                ridge.lineTo(0, h * .88f);
                ridge.lineTo(w * .17f, h * .73f);
                ridge.lineTo(w * .31f, h * .86f);
                ridge.lineTo(w * .48f, h * .68f);
                ridge.lineTo(w * .67f, h * .87f);
                ridge.lineTo(w, h * .7f);
                ridge.lineTo(w, h);
                ridge.close();
                canvas.drawPath(ridge, paint);

                paint.setColor(0xff080e18);
                Path wolf = new Path();
                wolf.moveTo(w * .09f, h);
                wolf.cubicTo(w * .12f, h * .82f, w * .2f, h * .72f, w * .3f, h * .73f);
                wolf.cubicTo(w * .35f, h * .68f, w * .36f, h * .56f, w * .34f, h * .48f);
                wolf.lineTo(w * .31f, h * .34f);
                wolf.lineTo(w * .36f, h * .39f);
                wolf.lineTo(w * .4f, h * .27f);
                wolf.lineTo(w * .43f, h * .4f);
                wolf.cubicTo(w * .49f, h * .36f, w * .52f, h * .39f, w * .55f, h * .44f);
                wolf.lineTo(w * .61f, h * .42f);
                wolf.lineTo(w * .56f, h * .49f);
                wolf.cubicTo(w * .53f, h * .54f, w * .48f, h * .55f, w * .46f, h * .62f);
                wolf.cubicTo(w * .45f, h * .72f, w * .52f, h * .83f, w * .57f, h);
                wolf.close();
                canvas.drawPath(wolf, paint);
                // Raised muzzle and open howl silhouette.
                paint.setColor(0xff050a12);
                Path muzzle = new Path();
                muzzle.moveTo(w * .48f, h * .43f);
                muzzle.quadTo(w * .55f, h * .34f, w * .61f, h * .37f);
                muzzle.lineTo(w * .57f, h * .46f);
                muzzle.quadTo(w * .53f, h * .48f, w * .48f, h * .43f);
                muzzle.close();
                canvas.drawPath(muzzle, paint);
                paint.setColor(0xffc5d8e8);
                canvas.drawCircle(w * .445f, h * .435f, 1.2f * density, paint);
                paint.setColor(0xff080e18);
            }

            if (showBranding) {
                paint.setStyle(Paint.Style.FILL);
                paint.setColor(0xffffffff);
                paint.setTextSize(17f * density);
                paint.setShadowLayer(5f * density, 0, 2f * density, 0xff000000);
                canvas.drawText("VERAGRAM", 20f * density, h - 18f * density, paint);
                paint.clearShadowLayer();
            }
        }

        private void drawBlossom(Canvas canvas, float x, float y, float radius, int color) {
            paint.setStyle(Paint.Style.FILL);
            paint.setColor(color);
            paint.setAlpha(210);
            for (int i = 0; i < 5; i++) {
                canvas.save();
                canvas.rotate(i * 72f + phase * 25f, x, y);
                canvas.drawOval(x - radius * .42f, y - radius * 1.25f,
                        x + radius * .42f, y + radius * .25f, paint);
                canvas.restore();
            }
            paint.setColor(0xffb987a0);
            canvas.drawCircle(x, y, radius * .24f, paint);
            paint.setAlpha(255);
        }
    }
}
