package com.sumon.bundleapp.installer.installer2.impl.rootless;

import android.app.Application;
import android.app.PendingIntent;
import android.content.Intent;
import android.content.pm.PackageInstaller;
import android.os.Build;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;

import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.robolectric.Shadows.shadowOf;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = {28, 35})
public class RootlessSaiPackageInstallerTest {
    @Test
    public void callbackAcceptsConfirmationAndFinalStatusForItsSession() throws Exception {
        Application app = RuntimeEnvironment.getApplication();
        PendingIntent callback = RootlessSaiPackageInstaller.createStatusCallback(app, 41);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S)
            assertFalse(callback.isImmutable());

        for (int status : new int[]{PackageInstaller.STATUS_PENDING_USER_ACTION, PackageInstaller.STATUS_SUCCESS}) {
            Intent update = new Intent()
                    .putExtra(PackageInstaller.EXTRA_SESSION_ID, 41)
                    .putExtra(PackageInstaller.EXTRA_STATUS, status)
                    .putExtra(PackageInstaller.EXTRA_PACKAGE_NAME, "org.example.app");
            callback.send(app, 0, update);

            List<Intent> broadcasts = shadowOf(app).getBroadcastIntents();
            Intent delivered = broadcasts.get(broadcasts.size() - 1);
            assertEquals(app.getPackageName(), delivered.getPackage());
            assertEquals(RootlessSaiPiBroadcastReceiver.ACTION_DELIVER_PI_EVENT, delivered.getAction());
            assertEquals(41, delivered.getIntExtra(PackageInstaller.EXTRA_SESSION_ID, -1));
            assertEquals(status, delivered.getIntExtra(PackageInstaller.EXTRA_STATUS, Integer.MIN_VALUE));
            assertEquals("org.example.app", delivered.getStringExtra(PackageInstaller.EXTRA_PACKAGE_NAME));
        }

        assertNotEquals(callback, RootlessSaiPackageInstaller.createStatusCallback(app, 42));
    }
}
