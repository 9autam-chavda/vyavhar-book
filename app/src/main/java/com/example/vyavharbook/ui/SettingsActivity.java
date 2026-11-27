package com.errorlab.vyavharbook.ui;

import android.net.Uri;
import android.os.Bundle;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.core.os.LocaleListCompat;

import com.errorlab.vyavharbook.R;
import com.errorlab.vyavharbook.data.AppDatabase;
import com.errorlab.vyavharbook.data.AppRepository;
import com.errorlab.vyavharbook.databinding.ActivitySettingsBinding;
import com.errorlab.vyavharbook.util.BackupUtils;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class SettingsActivity extends BaseActivity {

    private ActivitySettingsBinding binding;
    private AppRepository repository;

    private final ActivityResultLauncher<String> createBackupLauncher = registerForActivityResult(
            new ActivityResultContracts.CreateDocument("application/json"),
            uri -> {
                if (uri != null) {
                    performBackup(uri);
                }
            }
    );

    private final ActivityResultLauncher<String[]> restoreBackupLauncher = registerForActivityResult(
            new ActivityResultContracts.OpenDocument(),
            uri -> {
                if (uri != null) {
                    confirmRestore(uri);
                }
            }
    );

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivitySettingsBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        repository = new AppRepository(getApplication());

        setSupportActionBar(binding.toolbar);
        binding.toolbar.setNavigationOnClickListener(v -> finish());

        setupAppInfo();
        setupLanguageSelection();
        setupThemeSelection();
        setupBackupRestore();
    }

    private void setupAppInfo() {
        try {
            String versionName = getPackageManager().getPackageInfo(getPackageName(), 0).versionName;
            binding.tvAppVersion.setText(getString(R.string.app_version, versionName));
        } catch (Exception e) {
            binding.tvAppVersion.setText(getString(R.string.app_version, "1.0"));
        }
    }

    private void setupLanguageSelection() {
        String currentLang = AppCompatDelegate.getApplicationLocales().toLanguageTags();
        
        if (currentLang.contains("gu")) {
            binding.rbGu.setChecked(true);
        } else if (currentLang.contains("hi")) {
            binding.rbHi.setChecked(true);
        } else {
            binding.rbEn.setChecked(true);
        }

        binding.rgLanguage.setOnCheckedChangeListener((group, checkedId) -> {
            String langTag = "en";
            if (checkedId == R.id.rbGu) {
                langTag = "gu";
            } else if (checkedId == R.id.rbHi) {
                langTag = "hi";
            }
            
            LocaleListCompat appLocale = LocaleListCompat.forLanguageTags(langTag);
            AppCompatDelegate.setApplicationLocales(appLocale);
        });
    }

    private void setupThemeSelection() {
        int mode = getSharedPreferences(BaseActivity.PREFS_UI, MODE_PRIVATE)
                .getInt(BaseActivity.KEY_THEME_MODE, AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM);
        if (mode == AppCompatDelegate.MODE_NIGHT_NO) binding.rbThemeLight.setChecked(true);
        else if (mode == AppCompatDelegate.MODE_NIGHT_YES) binding.rbThemeDark.setChecked(true);
        else binding.rbThemeSystem.setChecked(true);

        binding.rgTheme.setOnCheckedChangeListener((group, checkedId) -> {
            int selectedMode = AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM;
            if (checkedId == R.id.rbThemeLight) selectedMode = AppCompatDelegate.MODE_NIGHT_NO;
            else if (checkedId == R.id.rbThemeDark) selectedMode = AppCompatDelegate.MODE_NIGHT_YES;

            getSharedPreferences(BaseActivity.PREFS_UI, MODE_PRIVATE).edit()
                    .putInt(BaseActivity.KEY_THEME_MODE, selectedMode).apply();
            AppCompatDelegate.setDefaultNightMode(selectedMode);
        });
    }

    private void setupBackupRestore() {
        binding.layoutBackup.setOnClickListener(v -> {
            String timeStamp = new SimpleDateFormat("yyyyMMdd_HHmm", Locale.getDefault()).format(new Date());
            createBackupLauncher.launch("VyavharBook_Backup_" + timeStamp + ".json");
        });

        binding.layoutRestore.setOnClickListener(v -> 
            restoreBackupLauncher.launch(new String[]{"application/json", "application/octet-stream"}));
    }

    private void performBackup(Uri uri) {
        AppRepository.databaseWriteExecutor.execute(() -> {
            try {
                BackupUtils.exportBackup(this, uri,
                        repository.getAllEventsSync(),
                        repository.getAllPersonsSync(),
                        repository.getAllEntriesSync(),
                        repository.getAllKhataTransactionsSync());
                runOnUiThread(() -> Toast.makeText(this, R.string.msg_backup_success, Toast.LENGTH_LONG).show());
            } catch (Exception e) {
                runOnUiThread(() -> Toast.makeText(this, getString(R.string.msg_backup_failed, e.getMessage()), Toast.LENGTH_LONG).show());
            }
        });
    }

    private void confirmRestore(Uri uri) {
        new AlertDialog.Builder(this)
                .setTitle(R.string.dialog_restore_title)
                .setMessage(R.string.dialog_restore_message)
                .setPositiveButton(R.string.menu_restore, (dialog, which) -> performRestore(uri))
                .setNegativeButton(R.string.btn_cancel, null)
                .show();
    }

    private void performRestore(Uri uri) {
        AppRepository.databaseWriteExecutor.execute(() -> {
            try {
                AppDatabase db = AppDatabase.getDatabase(this);
                BackupUtils.restoreBackup(this, uri, db);
                runOnUiThread(() -> Toast.makeText(this, R.string.msg_restore_success, Toast.LENGTH_LONG).show());
            } catch (Exception e) {
                runOnUiThread(() -> Toast.makeText(this, getString(R.string.msg_restore_failed, e.getMessage()), Toast.LENGTH_LONG).show());
            }
        });
    }
}
