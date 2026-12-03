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
import android.view.ViewGroup;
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

        public HeaderPreview(Context context) {
            super(context);
            setLayerType(View.LAYER_TYPE_SOFTWARE, null);
            animator = ValueAnimator.ofFloat(0f, 1f);
            animator.setDuration(9000);
            animator.setRepeatCount(ValueAnimator.INFINITE);
            animator.addUpdateListener(a -> {
                phase = (float) a.getAnimatedValue();
                invalidate();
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

        @Override protected void onAttachedToWindow() {
            super.onAttachedToWindow();
            if (!animator.isStarted()) animator.start();
        }

        @Override protected void onDetachedFromWindow() {
            animator.cancel();
            super.onDetachedFromWindow();
        }

        @Override protected void onDraw(Canvas canvas) {
            super.onDraw(canvas);
            float w = getWidth(), h = getHeight();
            int[][] palettes = {
                {0xff180c18, 0xff8d1c2d},
                {0xff090b10, 0xff777777},
                {0xff100b2c, 0xff542c91},
                {0xff061a32, 0xff087e88},
                {0xff07101d, 0xff273d5a}
            };
            paint.setShader(new LinearGradient(0, 0, w, h, palettes[style][0], palettes[style][1], Shader.TileMode.CLAMP));
            canvas.drawRect(0, 0, w, h, paint);
            paint.setShader(null);

            float moonX = w * (0.72f + 0.035f * (float) Math.sin(phase * Math.PI * 2));
            float moonY = h * 0.42f;
            float radius = Math.min(w, h) * 0.22f;
            paint.setColor(style == 1 ? 0xffeeeeee : style == 0 ? 0xffe45b63 : 0xffd8e8ff);
            paint.setAlpha(210);
            canvas.drawCircle(moonX, moonY, radius, paint);
            paint.setAlpha(255);

            // Slow drifting particles / petals / aurora streaks provide motion without bitmap churn.
            for (int i = 0; i < 24; i++) {
                float x = ((i * 73f + phase * (style == 3 ? 210f : 95f)) % (w + 20)) - 10;
                float y = (i * 37f + (float) Math.sin((phase + i * .07f) * 6.28f) * 12f) % h;
                paint.setColor(style == 1 ? 0xfff4f0f0 : style == 3 ? 0xff73e6d3 : 0xffffd5dc);
                paint.setAlpha(100 + (i % 5) * 25);
                if (style == 1 || style == 0) {
                    canvas.save();
                    canvas.rotate((phase * 360f + i * 29f) % 360f, x, y);
                    canvas.drawOval(x - 3, y - 6, x + 3, y + 6, paint);
                    canvas.restore();
                } else {
                    canvas.drawCircle(x, y, 1.2f + (i % 3), paint);
                }
            }

            if (style == 3) {
                paint.setStyle(Paint.Style.STROKE);
                paint.setStrokeWidth(5f);
                paint.setColor(0x8878f5d8);
                Path aurora = new Path();
                aurora.moveTo(0, h * .65f);
                aurora.cubicTo(w * .28f, h * (float) (.2f + .08f * Math.sin(phase * 6.28f)),
                    w * .55f, h * (float) (.9f - .1f * Math.cos(phase * 6.28f)), w, h * .42f);
                canvas.drawPath(aurora, paint);
                paint.setStyle(Paint.Style.FILL);
            } else if (style == 4) {
                // Stylized wolf profile silhouette, intentionally drawn as vector geometry.
                paint.setColor(0xff080d16);
                Path wolf = new Path();
                wolf.moveTo(w * .18f, h);
                wolf.lineTo(w * .26f, h * .76f);
                wolf.lineTo(w * .37f, h * .63f);
                wolf.lineTo(w * .42f, h * .35f);
                wolf.lineTo(w * .49f, h * .49f);
                wolf.lineTo(w * .57f, h * .3f);
                wolf.lineTo(w * .61f, h * .55f);
                wolf.lineTo(w * .72f, h * .68f);
                wolf.lineTo(w * .84f, h);
                wolf.close();
                canvas.drawPath(wolf, paint);
            } else if (style == 0) {
                paint.setColor(0xff260d1b);
                for (int y = 0; y < 5; y++) {
                    for (int x = 0; x < 5; x++) {
                        if ((x + y) % 2 == 0) canvas.drawRect(moonX + x * 5, moonY + y * 5, moonX + x * 5 + 4, moonY + y * 5 + 4, paint);
                    }
                }
            }

            if (showBranding) {
                paint.setColor(0xffffffff);
                paint.setTextSize(17f * getResources().getDisplayMetrics().density);
                paint.setShadowLayer(5f, 0, 2f, 0xff000000);
                canvas.drawText("VERAGRAM", 20, h - 24, paint);
                paint.clearShadowLayer();
            }
        }
    }
}
