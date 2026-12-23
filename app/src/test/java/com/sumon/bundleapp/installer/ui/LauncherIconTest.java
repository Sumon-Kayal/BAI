package com.sumon.bundleapp.installer.ui;

import android.content.ComponentName;
import android.content.Context;
import android.content.pm.PackageManager;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;

import static org.junit.Assert.*;
import static org.robolectric.Shadows.shadowOf;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = {28, 35})
public class LauncherIconTest {
    @Test
    public void switchingAndRestoringIconsKeepsOneLauncherAlias() {
        Context context = RuntimeEnvironment.getApplication();
        PackageManager pm = context.getPackageManager();
        for (LauncherIcon icon : LauncherIcon.values())
            shadowOf(pm).addActivityIfNotPresent(icon.component(context));
        ComponentName main = new ComponentName(context,
                "com.sumon.bundleapp.installer.ui.activities.MainActivity");
        shadowOf(pm).addActivityIfNotPresent(main);

        assertEquals(LauncherIcon.DEFAULT, LauncherIcon.selected(context));
        for (LauncherIcon selected : new LauncherIcon[]{LauncherIcon.NAVY, LauncherIcon.MINT, LauncherIcon.DEFAULT}) {
            assertTrue(selected.select(context));
            assertEquals(selected, LauncherIcon.selected(context));
            for (LauncherIcon icon : LauncherIcon.values())
                assertEquals(icon == selected ? PackageManager.COMPONENT_ENABLED_STATE_ENABLED
                        : PackageManager.COMPONENT_ENABLED_STATE_DISABLED,
                        pm.getComponentEnabledSetting(icon.component(context)));
            assertEquals(PackageManager.COMPONENT_ENABLED_STATE_DEFAULT, pm.getComponentEnabledSetting(main));
        }
    }
}
