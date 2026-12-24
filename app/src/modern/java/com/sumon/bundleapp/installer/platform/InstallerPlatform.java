package com.sumon.bundleapp.installer.platform;

import android.content.pm.PackageInstaller;
import android.content.pm.PackageManager;

/** Installer and process APIs available to the modern build. */
public final class InstallerPlatform {
    private InstallerPlatform() {
    }

    public static void markUserInstall(PackageInstaller.SessionParams params) {
        params.setInstallReason(PackageManager.INSTALL_REASON_USER);
    }

    public static String installerPackage(PackageManager pm, String packageName)
            throws PackageManager.NameNotFoundException {
        return pm.getInstallSourceInfo(packageName).getInstallingPackageName();
    }

    public static void terminate(Process process) {
        process.destroyForcibly();
    }
}
