package org.telegram.ui;

import android.content.Context;
import android.content.SharedPreferences;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import org.telegram.messenger.ApplicationLoader;
import org.telegram.messenger.LauncherIconController;
import org.telegram.messenger.NotificationCenter;
import org.telegram.messenger.R;
import org.telegram.messenger.UserConfig;
import org.telegram.ui.ActionBar.ActionBar;
import org.telegram.ui.ActionBar.AlertDialog;
import org.telegram.ui.ActionBar.BaseFragment;
import org.telegram.ui.Cells.HeaderCell;
import org.telegram.ui.Cells.TextCheckCell;
import org.telegram.ui.Cells.TextInfoPrivacyCell;
import org.telegram.ui.Cells.TextSettingsCell;
import org.telegram.ui.Components.LayoutHelper;
import org.telegram.ui.Components.RecyclerListView;
import org.telegram.ui.Stories.StoriesUtilities;

/** Settings for Veragram-only features. Feature switches are opt-in and persisted locally. */
public class VeragramFeaturesActivity extends BaseFragment {
    private static final String PREFS = "veragram_features";
    private static final int PROGRESSIVE_SEND = 0;
    private static final int PREMIUM_EMOJI_ICON = 1;
    private static final int STORY_GRADIENT_RING = 2;
    private static final int STORIES_NON_PREMIUM = 3;
    private static final int CUSTOM_BACKGROUND = 4;
    private static final int CUSTOM_THEMES = 5;
    private static final int MUTE_COMMAND = 6;
    private static final int ROW_COUNT = 9;

    private RecyclerListView listView;
    private SharedPreferences preferences;

    private static final String[] TITLES = {
        "Progressive text sending (40 ms)",
        "Custom app icon",
        "Gradient story avatar ring",
        "Stories for non-Premium users",
        "Custom top background",
        "Veragram theme templates",
        "Auto-delete incoming messages (./mute)"
    };

    private static final String[] KEYS = {
        "progressive_send", "premium_emoji_icon", "story_gradient_ring",
        "stories_non_premium", "custom_background", "custom_themes", "mute_command"
    };

    @Override
    protected boolean useSimpleActionBar() {
        return true;
    }

    @Override
    public View createView(Context context) {
        setHasOwnBackground(true);
        preferences = ApplicationLoader.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        simpleActionBar.setBackButtonImage(R.drawable.ic_ab_back);
        simpleActionBar.setTitle("Veragram");
        simpleActionBar.setActionBarMenuOnItemClick(new ActionBar.ActionBarMenuOnItemClick() {
            @Override
            public void onItemClick(int id) {
                if (id == -1) finishFragment();
            }
        });

        FrameLayout frame = new FrameLayout(context);
        fragmentView = frame;
        listView = new RecyclerListView(context);
        listView.setLayoutManager(new LinearLayoutManager(context));
        listView.setAdapter(new Adapter(context));
        listView.setOnItemClickListener((view, position) -> onRowClick(position));
        frame.addView(listView, LayoutHelper.createFrame(LayoutHelper.MATCH_PARENT, LayoutHelper.MATCH_PARENT));
        return fragmentView;
    }

    private void onRowClick(int position) {
        if (position == 3) {
            presentFragment(new ThemeActivity(ThemeActivity.THEME_TYPE_BASIC));
        } else if (position == 2) {
            showOption("Veragram app icon", new String[]{"Default", "Premium", "Aqua", "Turbo", "Nox"}, "premium_emoji_icon_style");
            preferences.edit().putBoolean("premium_emoji_icon", true).apply();
            listView.getAdapter().notifyItemChanged(position);
        } else if (position == 5) {
            showOption("Top background", new String[]{"Cosmic", "Aurora", "Deep space", "Solid dark"}, "top_background_style");
            preferences.edit().putBoolean("custom_background", true).apply();
            listView.getAdapter().notifyItemChanged(position);
        } else if (position == 6) {
            showOption("Veragram theme template", new String[]{"Midnight", "Cosmic blue", "Aurora", "Minimal"}, "theme_template");
            preferences.edit().putBoolean("custom_themes", true).apply();
            listView.getAdapter().notifyItemChanged(position);
        } else if (position >= 1 && position <= 7) {
            int index = position - 1;
            String key = KEYS[index];
            boolean enabled = !preferences.getBoolean(key, false);
            preferences.edit().putBoolean(key, enabled).apply();
            if ("story_gradient_ring".equals(key)) {
                StoriesUtilities.updateColors();
                NotificationCenter.getInstance(UserConfig.selectedAccount)
                    .postNotificationName(NotificationCenter.updateInterfaces, 0);
            }
            listView.getAdapter().notifyItemChanged(position);
        } else if (position == 8) {
            new AlertDialog.Builder(getParentActivity())
                .setTitle("Progressive sending speed")
                .setItems(new CharSequence[]{"40 ms per character"}, (dialog, which) -> {
                    preferences.edit().putInt("progressive_send_delay_ms", 40).apply();
                }).show();
        }
    }

    private void showOption(String title, String[] options, String preferenceKey) {
        new AlertDialog.Builder(getParentActivity())
            .setTitle(title)
            .setItems(options, (dialog, which) -> {
                preferences.edit().putInt(preferenceKey, which).apply();
                if ("premium_emoji_icon_style".equals(preferenceKey)) {
                    LauncherIconController.LauncherIcon[] icons = {
                        LauncherIconController.LauncherIcon.DEFAULT,
                        LauncherIconController.LauncherIcon.PREMIUM,
                        LauncherIconController.LauncherIcon.AQUA,
                        LauncherIconController.LauncherIcon.TURBO,
                        LauncherIconController.LauncherIcon.NOX
                    };
                    LauncherIconController.setIcon(icons[which]);
                }
                listView.getAdapter().notifyDataSetChanged();
            }).show();
    }

    private class Adapter extends RecyclerListView.SelectionAdapter {
        private final Context context;
        Adapter(Context context) { this.context = context; }

        @Override public int getItemCount() { return ROW_COUNT; }
        @Override public boolean isEnabled(RecyclerView.ViewHolder holder) { return holder.getAdapterPosition() > 0; }

        @NonNull
        @Override
        public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int type) {
            View view;
            if (type == 0) view = new HeaderCell(context);
            else if (type == 1) view = new TextCheckCell(context);
            else if (type == 2) view = new TextSettingsCell(context);
            else view = new TextInfoPrivacyCell(context);
            view.setLayoutParams(new RecyclerView.LayoutParams(
                RecyclerView.LayoutParams.MATCH_PARENT, RecyclerView.LayoutParams.WRAP_CONTENT));
            return new RecyclerListView.Holder(view);
        }

        @Override
        public int getItemViewType(int position) {
            if (position == 0) return 0;
            if (position == 3 || position == 8) return 2;
            if (position >= 1 && position <= 7) return 1;
            return 3;
        }

        @Override
        public void onBindViewHolder(@NonNull RecyclerView.ViewHolder holder, int position) {
            if (position == 0) {
                ((HeaderCell) holder.itemView).setText("My features");
            } else if (position == 3) {
                ((TextSettingsCell) holder.itemView).setTextAndValue(
                    "Gradient story avatar ring", "Appearance settings", true);
            } else if (position >= 1 && position <= 7) {
                int index = position - 1;
                ((TextCheckCell) holder.itemView).setTextAndCheck(
                    TITLES[index], preferences.getBoolean(KEYS[index], false), position != 7);
            } else {
                ((TextSettingsCell) holder.itemView).setTextAndValue(
                    "Typing interval", preferences.getInt("progressive_send_delay_ms", 40) + " ms", false);
            }
        }
    }
}
