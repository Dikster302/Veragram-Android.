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
    private static final int APP_ICON = 1;
    private static final int STORY_RING = 2;
    private static final int STORIES_NON_PREMIUM = 3;
    private static final int TOP_BACKGROUND = 4;
    private static final int THEME_TEMPLATES = 5;
    private static final int MUTE_COMMAND = 6;
    private static final int ROW_COUNT = 7;

    private RecyclerListView listView;
    private SharedPreferences preferences;

    // Use the standard fragment ActionBar. This screen is a regular settings page,
    // not a simple-glass page; mixing the simple header with a plain RecyclerView
    // lets the previous settings content show through underneath.
    @Override
    public View createView(Context context) {
        setHasOwnBackground(true);
        preferences = ApplicationLoader.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        actionBar.setBackButtonImage(R.drawable.ic_ab_back);
        actionBar.setTitle("Veragram");
        actionBar.setActionBarMenuOnItemClick(new ActionBar.ActionBarMenuOnItemClick() {
            @Override
            public void onItemClick(int id) {
                if (id == -1) finishFragment();
            }
        });

        FrameLayout frame = new FrameLayout(context);
        frame.setBackgroundColor(0xFF0F1115);
        fragmentView = frame;
        listView = new RecyclerListView(context);
        listView.setBackgroundColor(0xFF0F1115);
        listView.setLayoutManager(new LinearLayoutManager(context));
        listView.setAdapter(new Adapter(context));
        listView.setOnItemClickListener((view, position) -> onRowClick(position));
        frame.addView(listView, LayoutHelper.createFrame(LayoutHelper.MATCH_PARENT, LayoutHelper.MATCH_PARENT));
        return fragmentView;
    }

    private void onRowClick(int position) {
        switch (position) {
            case APP_ICON:
                showOption("Veragram app icon", new String[]{"Default", "Premium", "Aqua", "Turbo", "Nox"}, "premium_emoji_icon_style");
                break;
            case STORY_RING:
                presentFragment(new ThemeActivity(ThemeActivity.THEME_TYPE_BASIC));
                break;
            case STORIES_NON_PREMIUM:
                toggle("stories_non_premium", position);
                break;
            case TOP_BACKGROUND:
                showOption("Top background", new String[]{"Cosmic", "Aurora", "Deep space", "Solid dark"}, "top_background_style");
                break;
            case THEME_TEMPLATES:
                showOption("Veragram theme template", new String[]{"Midnight", "Cosmic blue", "Aurora", "Minimal"}, "theme_template");
                break;
            case MUTE_COMMAND:
                toggle("mute_command", position);
                break;
        }
        listView.getAdapter().notifyDataSetChanged();
    }

    private void toggle(String key, int position) {
        preferences.edit().putBoolean(key, !preferences.getBoolean(key, false)).apply();
    }

    private void showOption(String title, String[] options, String preferenceKey) {
        new AlertDialog.Builder(getParentActivity())
            .setTitle(title)
            .setItems(options, (dialog, which) -> {
                preferences.edit().putInt(preferenceKey, which).apply();
                if ("premium_emoji_icon_style".equals(preferenceKey)) {
                    preferences.edit().putBoolean("premium_emoji_icon", which != 0).apply();
                    LauncherIconController.LauncherIcon[] icons = {
                        LauncherIconController.LauncherIcon.DEFAULT,
                        LauncherIconController.LauncherIcon.PREMIUM,
                        LauncherIconController.LauncherIcon.AQUA,
                        LauncherIconController.LauncherIcon.TURBO,
                        LauncherIconController.LauncherIcon.NOX
                    };
                    LauncherIconController.setIcon(icons[which]);
                } else if ("top_background_style".equals(preferenceKey)) {
                    preferences.edit().putBoolean("custom_background", true).apply();
                } else if ("theme_template".equals(preferenceKey)) {
                    preferences.edit().putBoolean("custom_themes", true).apply();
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
            View view = type == 0 ? new HeaderCell(context)
                : type == 1 ? new TextSettingsCell(context) : new TextCheckCell(context);
            view.setLayoutParams(new RecyclerView.LayoutParams(
                RecyclerView.LayoutParams.MATCH_PARENT, RecyclerView.LayoutParams.WRAP_CONTENT));
            return new RecyclerListView.Holder(view);
        }

        @Override
        public int getItemViewType(int position) {
            if (position == 0) return 0;
            if (position == APP_ICON || position == STORY_RING || position == TOP_BACKGROUND || position == THEME_TEMPLATES) return 1;
            return 2;
        }

        @Override
        public void onBindViewHolder(@NonNull RecyclerView.ViewHolder holder, int position) {
            if (position == 0) {
                ((HeaderCell) holder.itemView).setText("My features");
            } else if (position == APP_ICON) {
                ((TextSettingsCell) holder.itemView).setTextAndValue("Custom app icon",
                    preferences.getBoolean("premium_emoji_icon", false) ? "Selected" : "Default", true);
            } else if (position == STORY_RING) {
                ((TextSettingsCell) holder.itemView).setTextAndValue(
                    "Gradient story avatar ring", "Appearance settings", true);
            } else if (position == TOP_BACKGROUND) {
                ((TextSettingsCell) holder.itemView).setTextAndValue("Custom top background",
                    preferences.getBoolean("custom_background", false) ? "Enabled" : "Choose", true);
            } else if (position == THEME_TEMPLATES) {
                ((TextSettingsCell) holder.itemView).setTextAndValue("Veragram theme templates",
                    preferences.getBoolean("custom_themes", false) ? "Enabled" : "Choose", true);
            } else if (position == STORIES_NON_PREMIUM) {
                ((TextCheckCell) holder.itemView).setTextAndCheck("Stories for non-Premium users",
                    preferences.getBoolean("stories_non_premium", false), true);
            } else if (position == MUTE_COMMAND) {
                ((TextCheckCell) holder.itemView).setTextAndCheck("Auto-delete incoming messages (./mute)",
                    preferences.getBoolean("mute_command", false), false);
            }
        }
    }
}
