package com.sumon.bundleapp.installer.platform;

import android.content.pm.PackageInstaller;
import android.content.pm.PackageManager;
import android.os.Build;

/** Installer and process APIs available to the legacy build. */
public final class InstallerPlatform {
    private InstallerPlatform() {
    }

    public static void markUserInstall(PackageInstaller.SessionParams params) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O)
            params.setInstallReason(PackageManager.INSTALL_REASON_USER);
    }

    @SuppressWarnings("deprecation")
    public static String installerPackage(PackageManager pm, String packageName)
            throws PackageManager.NameNotFoundException {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.R)
            return pm.getInstallerPackageName(packageName);
        return pm.getInstallSourceInfo(packageName).getInstallingPackageName();
    }

    public static void terminate(Process process) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O)
            process.destroyForcibly();
        else
            process.destroy();
    }
}
