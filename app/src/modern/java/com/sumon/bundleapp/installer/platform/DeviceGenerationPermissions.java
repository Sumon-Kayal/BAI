package com.sumon.bundleapp.installer.platform;

import android.Manifest;
import android.app.Activity;
import android.content.Context;
import android.content.pm.PackageManager;
import android.os.Build;

import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;

import com.sumon.bundleapp.installer.utils.PermissionsUtils;

/** Modern uses user-selected SAF grants. A URI grant is checked when opening the document. */
public class DeviceGenerationPermissions implements PlatformPermissions {

    @Override
    public boolean hasStorageAccess(Context context) {
        return true;
    }

    @Override
    public boolean requestStorageAccess(Fragment fragment) {
        // No broad storage permission is required to launch the system picker.
        return true;
    }

    @Override
    public boolean hasNotificationAccess(Context context) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) {
            return true;
        }
        return ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS)
                == PackageManager.PERMISSION_GRANTED;
    }

    @Override
    public boolean requestNotificationAccess(Fragment fragment) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) {
            return true;
        }
        return PermissionsUtils.checkAndRequestPermissions(fragment,
                new String[]{Manifest.permission.POST_NOTIFICATIONS}, PermissionsUtils.REQUEST_CODE_NOTIFICATIONS);
    }

    @Override
    public boolean requestNotificationAccess(Activity activity) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) {
            return true;
        }
        return PermissionsUtils.checkAndRequestPermissions(activity,
                new String[]{Manifest.permission.POST_NOTIFICATIONS}, PermissionsUtils.REQUEST_CODE_NOTIFICATIONS);
    }
}
