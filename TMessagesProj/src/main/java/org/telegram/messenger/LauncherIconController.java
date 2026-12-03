package org.telegram.messenger;

import android.content.ComponentName;
import android.content.Context;
import android.content.pm.PackageManager;

/** Switches the launcher activity alias without restarting the running app. */
public final class LauncherIconController {

    public enum LauncherIcon {
        DEFAULT("org.telegram.messenger.DefaultIcon"),
        PREMIUM("org.telegram.messenger.PremiumIcon"),
        AQUA("org.telegram.messenger.AquaIcon"),
        TURBO("org.telegram.messenger.TurboIcon"),
        NOX("org.telegram.messenger.NoxIcon");

        final String componentName;

        LauncherIcon(String componentName) {
            this.componentName = componentName;
        }
    }

    private LauncherIconController() {
    }

    public static void setIcon(LauncherIcon icon) {
        if (icon == null || ApplicationLoader.applicationContext == null) {
            return;
        }
        Context context = ApplicationLoader.applicationContext;
        PackageManager packageManager = context.getPackageManager();

        // Enable the target first so the launcher never sees the app with no launcher entry.
        packageManager.setComponentEnabledSetting(
                new ComponentName(context, icon.componentName),
                PackageManager.COMPONENT_ENABLED_STATE_ENABLED,
                PackageManager.DONT_KILL_APP);

        for (LauncherIcon candidate : LauncherIcon.values()) {
            if (candidate == icon) {
                continue;
            }
            packageManager.setComponentEnabledSetting(
                    new ComponentName(context, candidate.componentName),
                    PackageManager.COMPONENT_ENABLED_STATE_DISABLED,
                    PackageManager.DONT_KILL_APP);
        }
    }
}
