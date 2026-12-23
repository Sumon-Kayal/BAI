package com.sumon.bundleapp.installer.viewmodels;

import android.content.Context;
import android.net.Uri;

import com.sumon.bundleapp.installer.installer2.impl.BaseSaiPackageInstaller;
import com.sumon.bundleapp.installer.installer2.impl.FlexSaiPackageInstaller;
import com.sumon.bundleapp.installer.installerx.common.SplitApkSourceMeta;
import com.sumon.bundleapp.installer.installerx.resolver.appmeta.AppMeta;
import com.sumon.bundleapp.installer.installerx.resolver.urimess.SourceType;
import com.sumon.bundleapp.installer.installerx.resolver.urimess.UriMessResolutionError;
import com.sumon.bundleapp.installer.installerx.resolver.urimess.UriMessResolutionResult;
import com.sumon.bundleapp.installer.utils.PreferencesHelper;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;
import org.robolectric.util.ReflectionHelpers;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static java.util.Collections.emptyList;
import static java.util.Collections.singletonList;
import static org.junit.Assert.assertEquals;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 34, manifest = Config.NONE)
public class InstallerXDialogViewModelTest {
    @Test
    public void batchUsesEachResolvedPackageAndSkipsUninstallableFiles() {
        Context context = RuntimeEnvironment.getApplication();
        List<String> queued = new ArrayList<>();
        int testInstaller = -1;
        FlexSaiPackageInstaller.getInstance(context).addInstaller(testInstaller, new BaseSaiPackageInstaller(context) {
            @Override
            public void enqueueSession(String sessionId) {
                queued.add(takeCreatedSession(sessionId).packageName());
            }

            @Override
            protected String tag() {
                return "TestInstaller";
            }
        });
        PreferencesHelper.getInstance(context).setInstaller(testInstaller);

        InstallerXDialogViewModel model = new InstallerXDialogViewModel(context, null);
        ReflectionHelpers.setField(model, "mResolutionResults", Arrays.asList(
                resolved(SourceType.ZIP, "first.apks", "org.example.first"),
                UriMessResolutionResult.failure(SourceType.UNKNOWN, emptyList(),
                        new UriMessResolutionError("Unsupported", false)),
                UriMessResolutionResult.failure(SourceType.ZIP, singletonList(Uri.parse("file:///unknown.zip")),
                        new UriMessResolutionError("Unknown package", true)),
                resolved(SourceType.APK_FILES, "last.apk", "org.example.last")));

        model.enqueueInstallation();
        assertEquals(Arrays.asList("org.example.first", null, "org.example.last"), queued);
    }

    private static UriMessResolutionResult resolved(SourceType type, String file, String packageName) {
        AppMeta app = new AppMeta.Builder().setPackageName(packageName).build();
        SplitApkSourceMeta meta = new SplitApkSourceMeta(app, emptyList(), emptyList(), emptyList());
        return UriMessResolutionResult.success(type, singletonList(Uri.parse("file:///" + file)), meta);
    }
}
