package com.sumon.bundleapp.installer.ui;

import android.content.ComponentName;
import android.content.Context;
import android.content.pm.PackageManager;
import android.os.Build;
import android.util.Log;

import com.sumon.bundleapp.installer.R;

import java.util.ArrayList;
import java.util.List;

/** Launcher aliases own the icon independently of the install/VIEW entry point. */
public enum LauncherIcon {
    DEFAULT("Default", R.string.launcher_icon_default, R.mipmap.icon),
    NAVY("Navy", R.string.launcher_icon_navy, R.mipmap.icon_navy),
    MINT("Mint", R.string.launcher_icon_mint, R.mipmap.icon_mint);

    public final int labelRes;
    public final int iconRes;
    private final String alias;

    LauncherIcon(String alias, int labelRes, int iconRes) {
        this.alias = alias;
        this.labelRes = labelRes;
        this.iconRes = iconRes;
    }

    ComponentName component(Context context) {
        return new ComponentName(context, context.getPackageName() + ".launcher." + alias);
    }

    public static LauncherIcon selected(Context context) {
        PackageManager pm = context.getPackageManager();
        for (LauncherIcon icon : values()) {
            int state = pm.getComponentEnabledSetting(icon.component(context));
            if (state == PackageManager.COMPONENT_ENABLED_STATE_ENABLED
                    || (state == PackageManager.COMPONENT_ENABLED_STATE_DEFAULT && icon == DEFAULT))
                return icon;
        }
        return DEFAULT;
    }

    /** Persist through PackageManager state; never disable the actual MainActivity. */
    public boolean select(Context context) {
        PackageManager pm = context.getPackageManager();
        int flags = PackageManager.DONT_KILL_APP;
        try {
            if (Build.VERSION.SDK_INT >= 33) {
                List<PackageManager.ComponentEnabledSetting> changes = new ArrayList<>();
                for (LauncherIcon icon : values()) {
                    changes.add(new PackageManager.ComponentEnabledSetting(icon.component(context),
                            icon == this ? PackageManager.COMPONENT_ENABLED_STATE_ENABLED
                                    : PackageManager.COMPONENT_ENABLED_STATE_DISABLED, flags));
                }
                pm.setComponentEnabledSettings(changes);
            } else {
                // Enable first so there is always a launcher entry on older Android.
                pm.setComponentEnabledSetting(component(context),
                        PackageManager.COMPONENT_ENABLED_STATE_ENABLED, flags);
                for (LauncherIcon icon : values()) {
                    if (icon != this)
                        pm.setComponentEnabledSetting(icon.component(context),
                                PackageManager.COMPONENT_ENABLED_STATE_DISABLED, flags);
                }
            }
            return true;
        } catch (RuntimeException e) {
            Log.e("LauncherIcon", "Could not update launcher aliases", e);
            return false;
        }
    }
}
