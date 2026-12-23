package com.sumon.bundleapp.installer.ui.fragments;

import com.sumon.bundleapp.installer.R;
import com.sumon.bundleapp.installer.BuildConfig;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.text.TextUtils;
import android.view.View;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.core.os.LocaleListCompat;
import androidx.fragment.app.DialogFragment;
import androidx.preference.ListPreference;
import androidx.preference.Preference;
import androidx.preference.PreferenceFragmentCompat;
import androidx.preference.PreferenceManager;
import androidx.preference.SwitchPreference;

import com.sumon.bundleapp.installer.shell.SuShell;
import com.sumon.bundleapp.installer.ui.LauncherIcon;
import com.sumon.bundleapp.installer.platform.DeviceGenerationFilePicker;
import com.sumon.bundleapp.installer.platform.InternalPickerRequest;
import com.sumon.bundleapp.installer.platform.OnInternalFilesSelectedListener;
import com.sumon.bundleapp.installer.ui.activities.AboutActivity;
import com.sumon.bundleapp.installer.ui.activities.ApkActionViewProxyActivity;
import com.sumon.bundleapp.installer.ui.activities.BackupSettingsActivity;
import com.sumon.bundleapp.installer.signing.SigningKey;
import com.sumon.bundleapp.installer.signing.SigningKeyManager;
import com.sumon.bundleapp.installer.signing.SigningSchemes;
import com.sumon.bundleapp.installer.ui.dialogs.DarkLightThemeSelectionDialogFragment;
import com.sumon.bundleapp.installer.ui.dialogs.SignatureSchemesDialogFragment;
import com.sumon.bundleapp.installer.ui.dialogs.SigningKeyDialogFragment;
import com.sumon.bundleapp.installer.ui.dialogs.SimpleAlertDialogFragment;
import com.sumon.bundleapp.installer.ui.dialogs.SingleChoiceListDialogFragment;
import com.sumon.bundleapp.installer.ui.dialogs.ThemeSelectionDialogFragment;
import com.sumon.bundleapp.installer.ui.dialogs.base.BaseBottomSheetDialogFragment;
import com.sumon.bundleapp.installer.utils.AlertsUtils;
import com.sumon.bundleapp.installer.utils.PermissionsUtils;
import com.sumon.bundleapp.installer.utils.PreferencesHelper;
import com.sumon.bundleapp.installer.utils.PreferencesKeys;
import com.sumon.bundleapp.installer.utils.PreferencesValues;
import com.sumon.bundleapp.installer.utils.Theme;
import com.sumon.bundleapp.installer.utils.Utils;

import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import rikka.shizuku.Shizuku;

public class PreferencesFragment extends PreferenceFragmentCompat implements OnInternalFilesSelectedListener, SingleChoiceListDialogFragment.OnItemSelectedListener, BaseBottomSheetDialogFragment.OnDismissListener, SharedPreferences.OnSharedPreferenceChangeListener, DarkLightThemeSelectionDialogFragment.OnDarkLightThemesChosenListener, SigningKeyDialogFragment.OnSigningKeyChangedListener, SignatureSchemesDialogFragment.OnSchemesChangedListener, Shizuku.OnRequestPermissionResultListener {

    private PreferencesHelper mHelper;
    private PackageManager mPm;

    private Preference mHomeDirPref;
    private Preference mFilePickerSortPref;
    private Preference mInstallerPref;
    private Preference mThemePref;
    private Preference mAppLanguagePref;
    private Preference mSigningKeyPref;
    private Preference mSignatureSchemesPref;

    // Order must match R.array.app_language_names exactly. Empty string means
    // "System default" (clears the app-level locale override).
    private static final String[] APP_LANGUAGE_TAGS = {
            "", "en", "ar", "az", "bg", "de", "el", "es", "fr", "it", "ja",
            "ko", "pl", "pt-BR", "ru", "sv", "tr", "uk", "vi", "zh-CN", "zh-TW"
    };

    private SwitchPreference mAutoThemeSwitch;
    private Preference mAutoThemePicker;

    private DialogFragment mPendingFilePicker;

    private final ExecutorService mBackgroundExecutor = Executors.newCachedThreadPool();
    private Boolean mShizukuAvailableCache = null;

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        mHelper = PreferencesHelper.getInstance(requireContext());
        mPm = requireContext().getPackageManager();

        //Inject some prefs
        //Inject current auto theme status since it isn't managed by PreferencesKeys.AUTO_THEME key
        SharedPreferences prefs = PreferenceManager.getDefaultSharedPreferences(requireContext());
        SharedPreferences.Editor prefsEditor = prefs.edit();
        prefsEditor.putBoolean(
                PreferencesKeys.AUTO_THEME,
                Theme.getInstance(requireContext()).getThemeMode() == Theme.Mode.AUTO_LIGHT_DARK
        ).apply();

        //Inject apk proxy activity state since there's no guarantee preference value matches actual state
        int apkProxyActivityState = mPm.getComponentEnabledSetting(
                ApkActionViewProxyActivity.getComponentName(requireContext()));

        boolean isApkProxyActivityEnabled;

        switch (apkProxyActivityState) {
            case PackageManager.COMPONENT_ENABLED_STATE_DEFAULT:
            case PackageManager.COMPONENT_ENABLED_STATE_ENABLED:
                isApkProxyActivityEnabled = true;
                break;

            case PackageManager.COMPONENT_ENABLED_STATE_DISABLED:
            case PackageManager.COMPONENT_ENABLED_STATE_DISABLED_USER:
            case PackageManager.COMPONENT_ENABLED_STATE_DISABLED_UNTIL_USED:
                isApkProxyActivityEnabled = false;
                break;

            default:
                throw new IllegalStateException(
                        String.format("ApkProxyActivity state is %d", apkProxyActivityState));
        }

        prefsEditor.putBoolean(
                PreferencesKeys.ENABLE_APK_ACTION_VIEW,
                isApkProxyActivityEnabled
        );

        prefsEditor.apply();

        if (Utils.apiIsAtLeast(Build.VERSION_CODES.M)) {
            Shizuku.addRequestPermissionResultListener(this);
        }

        super.onCreate(savedInstanceState);
    }

    @SuppressLint("ApplySharedPref")
    @Override
    public void onCreatePreferences(Bundle savedInstanceState, String rootKey) {
        setPreferencesFromResource(R.xml.preferences_main, rootKey);
        configureLauncherIconPreference();

        mAppLanguagePref = findPreference("app_language");
        updateAppLanguageSummary();

        mAppLanguagePref.setOnPreferenceClickListener((p) -> {
            SingleChoiceListDialogFragment.newInstance(
                    getText(R.string.settings_main_app_language),
                    R.array.app_language_names,
                    getCurrentAppLanguageIndex()
            ).show(getChildFragmentManager(), "app_language");

            return true;
        });

        mHomeDirPref = findPreference("home_directory");
        updateHomeDirPrefSummary();

        mHomeDirPref.setOnPreferenceClickListener((p) -> {
            selectHomeDir();
            return true;
        });

        mFilePickerSortPref = findPreference("file_picker_sort");
        updateFilePickerSortSummary();

        if (!new DeviceGenerationFilePicker().offersInternalPicker()) {
            // Both settings only affect the internal file browser, which Modern doesn't offer —
            // see BAI-PHASE4-STORAGE-SAF.md. Showing them would just be two dead-end rows.
            mHomeDirPref.setVisible(false);
            mFilePickerSortPref.setVisible(false);
        }

        mFilePickerSortPref.setOnPreferenceClickListener((p) -> {
            SingleChoiceListDialogFragment.newInstance(
                    getText(R.string.settings_main_file_picker_sort),
                    R.array.file_picker_sort_variants,
                    mHelper.getFilePickerRawSort()
            ).show(getChildFragmentManager(), "sort");

            return true;
        });

        findPreference("about").setOnPreferenceClickListener((p) -> {
            startActivity(new Intent(getContext(), AboutActivity.class));
            return true;
        });

        mInstallerPref = findPreference("installer");
        updateInstallerSummary();

        mInstallerPref.setOnPreferenceClickListener((p) -> {
            SingleChoiceListDialogFragment.newInstance(
                    getText(R.string.settings_main_installer),
                    R.array.installers,
                    mHelper.getInstaller()
            ).show(getChildFragmentManager(), "installer");

            return true;
        });

        findPreference(PreferencesKeys.BACKUP_SETTINGS).setOnPreferenceClickListener(p -> {
            startActivity(new Intent(requireContext(), BackupSettingsActivity.class));
            return true;
        });

        mSigningKeyPref = findPreference("signing_key");
        updateSigningKeySummary();

        mSigningKeyPref.setOnPreferenceClickListener((p) -> {
            new SigningKeyDialogFragment().show(getChildFragmentManager(), "signing_key");
            return true;
        });

        mSignatureSchemesPref = findPreference("signature_schemes");
        updateSignatureSchemesSummary();

        mSignatureSchemesPref.setOnPreferenceClickListener((p) -> {
            new SignatureSchemesDialogFragment().show(getChildFragmentManager(), "signature_schemes");
            return true;
        });

        mThemePref = findPreference(PreferencesKeys.THEME);
        updateThemeSummary();

        mThemePref.setOnPreferenceClickListener(p -> {
            ThemeSelectionDialogFragment.newInstance(requireContext())
                    .show(getChildFragmentManager(), "theme");

            return true;
        });

        if (Theme.getInstance(requireContext()).getThemeMode() != Theme.Mode.CONCRETE) {
            mThemePref.setVisible(false);
        }

        mAutoThemeSwitch = Objects.requireNonNull(
                findPreference(PreferencesKeys.AUTO_THEME));

        mAutoThemePicker = findPreference(
                PreferencesKeys.AUTO_THEME_PICKER);

        updateAutoThemePickerSummary();

        mAutoThemeSwitch.setOnPreferenceChangeListener((preference, newValue) -> {
            boolean value = (boolean) newValue;

            if (value) {
                if (!Utils.apiIsAtLeast(Build.VERSION_CODES.Q)) {
                    SimpleAlertDialogFragment.newInstance(
                            requireContext(),
                            R.string.settings_main_auto_theme,
                            R.string.settings_main_auto_theme_pre_q_warning
                    ).show(getChildFragmentManager(), null);
                }

                Theme.getInstance(requireContext())
                        .setMode(Theme.Mode.AUTO_LIGHT_DARK);

            } else {
                Theme.getInstance(requireContext())
                        .setMode(Theme.Mode.CONCRETE);
            }

            //Hack to not mess with hiding/showing preferences manually
            requireActivity().recreate();

            return true;
        });

        mAutoThemePicker.setOnPreferenceClickListener(pref -> {
            DarkLightThemeSelectionDialogFragment.newInstance()
                    .show(getChildFragmentManager(), null);

            return true;
        });

        if (Theme.getInstance(requireContext()).getThemeMode()
                != Theme.Mode.AUTO_LIGHT_DARK) {
            mAutoThemePicker.setVisible(false);
        }

        SwitchPreference enableApkActionViewPref =
                findPreference(PreferencesKeys.ENABLE_APK_ACTION_VIEW);

        enableApkActionViewPref.setOnPreferenceChangeListener(
                (preference, newValue) -> {
                    boolean enabled = (boolean) newValue;

                    mPm.setComponentEnabledSetting(
                            ApkActionViewProxyActivity.getComponentName(requireContext()),
                            enabled
                                    ? PackageManager.COMPONENT_ENABLED_STATE_DEFAULT
                                    : PackageManager.COMPONENT_ENABLED_STATE_DISABLED,
                            PackageManager.DONT_KILL_APP
                    );

                    return true;
                }
        );

    }

    private void updateHomeDirPrefSummary() {
        String homeDir = mHelper.getHomeDirectory();

        if (homeDir == null || homeDir.isEmpty()) {
            homeDir = Environment.getExternalStorageDirectory().getAbsolutePath();
        }

        mHomeDirPref.setSummary(homeDir);
    }

    private void updateFilePickerSortSummary() {
        String[] sortVariants = getResources().getStringArray(
                R.array.file_picker_sort_variants
        );
        int sortIndex = mHelper.getFilePickerRawSort();

        // Clamp index to valid range
        if (sortIndex < 0 || sortIndex >= sortVariants.length) {
            sortIndex = 0;
            mHelper.setFilePickerRawSort(sortIndex);
        }

        mFilePickerSortPref.setSummary(
                getString(
                        R.string.settings_main_file_picker_sort_summary,
                        sortVariants[sortIndex]
                )
        );
    }

    private void updateInstallerSummary() {
        String[] installers = getResources().getStringArray(
                R.array.installers
        );
        int installerIndex = mHelper.getInstaller();

        // Clamp index to valid range
        if (installerIndex < 0 || installerIndex >= installers.length) {
            installerIndex = PreferencesValues.INSTALLER_ROOTLESS;
            mHelper.setInstaller(installerIndex);
        }

        mInstallerPref.setSummary(
                getString(
                        R.string.settings_main_installer_summary,
                        installers[installerIndex]
                )
        );
    }

    private void updateSigningKeySummary() {
        SigningKey key;

        try {
            key = SigningKeyManager.getInstance().get();
        } catch (Exception e) {
            key = null;
        }

        mSigningKeyPref.setSummary(
                key != null ? getString(R.string.signing_key_updated) : getString(R.string.signing_key_none)
        );
    }

    private void updateSignatureSchemesSummary() {
        SigningSchemes schemes = mHelper.getSigningSchemes();
        List<String> enabled = new ArrayList<>();

        if (schemes.has(SigningSchemes.SCHEME_V1))
            enabled.add(getString(R.string.signing_schemes_v1));
        if (schemes.has(SigningSchemes.SCHEME_V2))
            enabled.add(getString(R.string.signing_schemes_v2));
        if (schemes.has(SigningSchemes.SCHEME_V3))
            enabled.add(getString(R.string.signing_schemes_v3));

        mSignatureSchemesPref.setSummary(TextUtils.join(", ", enabled));
    }

    @Override
    public void onSigningKeyChanged() {
        updateSigningKeySummary();
    }

    @Override
    public void onSchemesChanged(SigningSchemes schemes) {
        updateSignatureSchemesSummary();
    }

    private void updateThemeSummary() {
        mThemePref.setSummary(
                Theme.getInstance(requireContext())
                        .getConcreteTheme()
                        .getName(requireContext())
        );
    }

    private void updateAutoThemePickerSummary() {
        Theme theme = Theme.getInstance(requireContext());

        mAutoThemePicker.setSummary(
                getString(
                        R.string.settings_main_auto_theme_picker_summary,
                        theme.getLightTheme().getName(requireContext()),
                        theme.getDarkTheme().getName(requireContext())
                )
        );
    }

    private void updateAppLanguageSummary() {
        if (mAppLanguagePref == null) {
            return;
        }

        int index = getCurrentAppLanguageIndex();

        String[] names = getResources()
                .getStringArray(R.array.app_language_names);

        if (index >= 0 && index < names.length) {
            mAppLanguagePref.setSummary(names[index]);
        }
    }

    private int getCurrentAppLanguageIndex() {
        LocaleListCompat locales =
                AppCompatDelegate.getApplicationLocales();

        if (locales.isEmpty()) {
            return 0;
        }

        Locale currentLocale = locales.get(0);
        if (currentLocale == null) {
            return 0;
        }

        for (int i = 1; i < APP_LANGUAGE_TAGS.length; i++) {
            LocaleListCompat tagLocales = LocaleListCompat.forLanguageTags(APP_LANGUAGE_TAGS[i]);
            if (!tagLocales.isEmpty()) {
                Locale tagLocale = tagLocales.get(0);
                if (tagLocale != null
                        && currentLocale.getLanguage().equals(tagLocale.getLanguage())
                        && (currentLocale.getCountry().isEmpty()
                            || tagLocale.getCountry().isEmpty()
                            || currentLocale.getCountry().equals(tagLocale.getCountry()))) {
                    return i;
                }
            }
        }

        return 0;
    }

    private void selectHomeDir() {
        InternalPickerRequest request = new InternalPickerRequest(
                "home",
                getString(R.string.settings_main_home_directory),
                InternalPickerRequest.SelectionMode.SINGLE,
                InternalPickerRequest.SelectionType.DIRECTORY,
                new File(
                        mHelper.getHomeDirectory() != null
                                ? mHelper.getHomeDirectory()
                                : Environment.getExternalStorageDirectory().getAbsolutePath()
                )
        );

        if (!Utils.apiIsAtLeast(Build.VERSION_CODES.M)
                || PermissionsUtils.checkAndRequestStoragePermissions(this)) {

            new DeviceGenerationFilePicker().createInternalPicker(request).show(getChildFragmentManager(), "file_picker");

        } else {
            mPendingFilePicker = new DeviceGenerationFilePicker().createInternalPicker(request);

            // checkAndRequestStoragePermissions(this) above has already
            // requested the permission when needed. Keep the picker pending.

        }
    }




    @Override
    public void onRequestPermissionsResult(
            int requestCode,
            @NonNull String[] permissions,
            @NonNull int[] grantResults) {

        super.onRequestPermissionsResult(
                requestCode,
                permissions,
                grantResults
        );

        if (requestCode == PermissionsUtils.REQUEST_CODE_STORAGE_PERMISSIONS) {
            boolean permissionsGranted = grantResults.length > 0;
            for (int result : grantResults) {
                if (result == PackageManager.PERMISSION_DENIED) {
                    permissionsGranted = false;
                    break;
                }
            }

            if (!permissionsGranted) {

                AlertsUtils.showAlert(
                        this,
                        R.string.error,
                        R.string.permissions_required_storage
                );

            } else {
                if (mPendingFilePicker != null) {
                    openFilePicker(mPendingFilePicker);
                    mPendingFilePicker = null;
                }
            }
        }
    }

    @Override
    public void onRequestPermissionResult(int requestCode, int grantResult) {
        if (requestCode == PermissionsUtils.REQUEST_CODE_SHIZUKU) {
            if (grantResult == PackageManager.PERMISSION_DENIED) {
                AlertsUtils.showAlert(
                        this,
                        R.string.error,
                        R.string.permissions_required_shizuku
                );
            } else {
                mHelper.setInstaller(
                        PreferencesValues.INSTALLER_SHIZUKU
                );

                updateInstallerSummary();
            }
        }
    }

    @Override
    public void onFilesSelected(
            String tag,
            List<File> files) {

        switch (tag) {
            case "home":
                mHelper.setHomeDirectory(
                        files.get(0).getAbsolutePath()
                );
                updateHomeDirPrefSummary();
                break;
        }
    }

    private void configureLauncherIconPreference() {
        ListPreference preference = findPreference("launcher_icon");
        LauncherIcon[] icons = LauncherIcon.values();
        CharSequence[] labels = new CharSequence[icons.length];
        CharSequence[] values = new CharSequence[icons.length];
        for (int i = 0; i < icons.length; i++) {
            labels[i] = getText(icons[i].labelRes);
            values[i] = icons[i].name();
        }
        preference.setEntries(labels);
        preference.setEntryValues(values);
        LauncherIcon selected = LauncherIcon.selected(requireContext());
        preference.setValue(selected.name());
        preference.setIcon(selected.iconRes);
        preference.setOnPreferenceChangeListener((p, value) -> {
            LauncherIcon icon = LauncherIcon.valueOf(value.toString());
            if (!icon.select(requireContext())) {
                Toast.makeText(requireContext(), R.string.launcher_icon_change_failed, Toast.LENGTH_SHORT).show();
                return false;
            }
            preference.setIcon(icon.iconRes);
            return true;
        });
    }

    @Override
    public void onItemSelected(
            String dialogTag,
            int selectedItemIndex) {

        switch (dialogTag) {
            case "app_language":
                LocaleListCompat newLocales =
                        selectedItemIndex == 0
                                ? LocaleListCompat.getEmptyLocaleList()
                                : LocaleListCompat.forLanguageTags(
                                        APP_LANGUAGE_TAGS[selectedItemIndex]
                                );

                AppCompatDelegate.setApplicationLocales(
                        newLocales
                );

                updateAppLanguageSummary();
                break;

            case "sort":
                mHelper.setFilePickerRawSort(selectedItemIndex);

                switch (selectedItemIndex) {
                    case 0:
                        mHelper.setFilePickerSortBy(
                                InternalPickerRequest.SORT_BY_NAME
                        );
                        mHelper.setFilePickerSortOrder(
                                InternalPickerRequest.SORT_ORDER_NORMAL
                        );
                        break;

                    case 1:
                        mHelper.setFilePickerSortBy(
                                InternalPickerRequest.SORT_BY_NAME
                        );
                        mHelper.setFilePickerSortOrder(
                                InternalPickerRequest.SORT_ORDER_REVERSE
                        );
                        break;

                    case 2:
                        mHelper.setFilePickerSortBy(
                                InternalPickerRequest.SORT_BY_LAST_MODIFIED
                        );
                        mHelper.setFilePickerSortOrder(
                                InternalPickerRequest.SORT_ORDER_NORMAL
                        );
                        break;

                    case 3:
                        mHelper.setFilePickerSortBy(
                                InternalPickerRequest.SORT_BY_LAST_MODIFIED
                        );
                        mHelper.setFilePickerSortOrder(
                                InternalPickerRequest.SORT_ORDER_REVERSE
                        );
                        break;
                }

                updateFilePickerSortSummary();
                break;

            case "installer":
                // Validate availability before persisting
                if (selectedItemIndex == PreferencesValues.INSTALLER_ROOTED) {
                    mBackgroundExecutor.execute(() -> {
                        boolean rootAvailable = SuShell.getInstance().isAvailable();
                        requireActivity().runOnUiThread(() -> {
                            if (!rootAvailable) {
                                SimpleAlertDialogFragment.newInstance(
                                        requireContext(),
                                        R.string.error,
                                        R.string.settings_main_root_unavailable
                                ).show(getChildFragmentManager(), null);
                            } else {
                                mHelper.setInstaller(selectedItemIndex);
                                updateInstallerSummary();
                            }
                        });
                    });
                } else if (selectedItemIndex == PreferencesValues.INSTALLER_SHIZUKU) {
                    mBackgroundExecutor.execute(() -> {
                        boolean shizukuAvailable = Shizuku.pingBinder();
                        requireActivity().runOnUiThread(() -> {
                            if (!shizukuAvailable) {
                                SimpleAlertDialogFragment.newInstance(
                                        requireContext(),
                                        R.string.error,
                                        R.string.settings_main_shizuku_unavailable
                                ).show(getChildFragmentManager(), null);
                            } else if (Shizuku.checkSelfPermission() != PackageManager.PERMISSION_GRANTED) {
                                Shizuku.requestPermission(
                                        PermissionsUtils.REQUEST_CODE_SHIZUKU
                                );
                            } else {
                                mHelper.setInstaller(selectedItemIndex);
                                updateInstallerSummary();
                            }
                        });
                    });
                } else {
                    mHelper.setInstaller(selectedItemIndex);
                    updateInstallerSummary();
                }
                break;
        }
    }

    @Override
    public void onSharedPreferenceChanged(
            SharedPreferences sharedPreferences,
            String key) {

        if (PreferencesKeys.THEME_MODE.equals(key)) {
            updateThemeSummary();
        }
    }

    @Override
    public void onDialogDismissed(@NonNull String dialogTag) {
        // No action is required for the current settings screen.
    }

    @Override
    public void onThemesChosen(
            @Nullable String tag,
            Theme.ThemeDescriptor lightTheme,
            Theme.ThemeDescriptor darkTheme) {

        Theme.getInstance(requireContext()).setLightTheme(lightTheme);
        Theme.getInstance(requireContext()).setDarkTheme(darkTheme);

        updateAutoThemePickerSummary();
    }

    @Override
    public void onResume() {
        super.onResume();

    }

    private void openFilePicker(
            DialogFragment fragment) {
        fragment.show(
                getChildFragmentManager(),
                "file_picker"
        );
    }

    @Override
    public void onDestroy() {
        if (Utils.apiIsAtLeast(Build.VERSION_CODES.M)) {
            Shizuku.removeRequestPermissionResultListener(this);
        }

        super.onDestroy();
    }

    @Override
    public void onStart() {
        super.onStart();

        PreferenceManager.getDefaultSharedPreferences(requireContext())
                .registerOnSharedPreferenceChangeListener(this);
    }

    @Override
    public void onStop() {
        PreferenceManager.getDefaultSharedPreferences(requireContext())
                .unregisterOnSharedPreferenceChangeListener(this);

        super.onStop();
    }
}
