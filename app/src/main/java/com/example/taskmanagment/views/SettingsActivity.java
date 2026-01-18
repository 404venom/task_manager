package com.example.taskmanagment.views;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.MenuItem;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.appcompat.widget.SwitchCompat;
import androidx.appcompat.widget.Toolbar;

import com.example.taskmanagment.R;
import com.example.taskmanagment.controllers.AuthController;
import com.example.taskmanagment.database.XMLDatabaseManager;
import com.example.taskmanagment.models.User;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

/**
 * Settings Activity
 * Manage app preferences, notifications, privacy, and account settings
 */
public class SettingsActivity extends AppCompatActivity {

    private static final String PREFS_NAME = "TaskManagementPrefs";
    private static final String KEY_NOTIFICATIONS = "notifications_enabled";
    private static final String KEY_DARK_MODE = "dark_mode_enabled";
    private static final String KEY_AUTO_REFRESH = "auto_refresh_enabled";
    private static final String KEY_SOUND = "sound_enabled";

    private SharedPreferences preferences;
    private AuthController authController;
    private User currentUser;

    // Switches
    private SwitchCompat switchNotifications;
    private SwitchCompat switchDarkMode;
    private SwitchCompat switchAutoRefresh;
    private SwitchCompat switchSound;

    // Cards
    private MaterialCardView cardLanguage;
    private MaterialCardView cardAbout;
    private MaterialCardView cardPrivacy;
    private MaterialCardView cardHelp;
    private MaterialCardView cardClearCache;
    private MaterialCardView cardDeleteAccount;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_settings);

        initializePreferences();
        initializeControllers();

        if (!validateUserSession()) {
            return;
        }

        setupToolbar();
        initializeViews();
        loadSettings();
        setupListeners();
    }

    /**
     * Initialize SharedPreferences
     */
    private void initializePreferences() {
        preferences = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
    }

    /**
     * Initialize controllers
     */
    private void initializeControllers() {
        authController = new AuthController(this);
    }

    /**
     * Validate user session
     */
    private boolean validateUserSession() {
        currentUser = authController.getCurrentUser();
        if (currentUser == null) {
            Toast.makeText(this, R.string.error_session_expired, Toast.LENGTH_SHORT).show();
            navigateToLogin();
            return false;
        }
        return true;
    }

    /**
     * Setup toolbar
     */
    private void setupToolbar() {
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle(R.string.settings);
            getSupportActionBar().setElevation(0);
        }
    }

    /**
     * Initialize all views
     */
    private void initializeViews() {
        // Switches
        switchNotifications = findViewById(R.id.switchNotifications);
        switchDarkMode = findViewById(R.id.switchDarkMode);
        switchAutoRefresh = findViewById(R.id.switchAutoRefresh);
        switchSound = findViewById(R.id.switchSound);

        // Cards
        cardLanguage = findViewById(R.id.cardLanguage);
        cardAbout = findViewById(R.id.cardAbout);
        cardPrivacy = findViewById(R.id.cardPrivacy);
        cardHelp = findViewById(R.id.cardHelp);
        cardClearCache = findViewById(R.id.cardClearCache);
        cardDeleteAccount = findViewById(R.id.cardDeleteAccount);
    }

    /**
     * Load saved settings
     */
    private void loadSettings() {
        switchNotifications.setChecked(preferences.getBoolean(KEY_NOTIFICATIONS, true));
        switchDarkMode.setChecked(preferences.getBoolean(KEY_DARK_MODE, false));
        switchAutoRefresh.setChecked(preferences.getBoolean(KEY_AUTO_REFRESH, true));
        switchSound.setChecked(preferences.getBoolean(KEY_SOUND, true));
    }

    /**
     * Setup all listeners
     */
    private void setupListeners() {
        // Switch listeners
        switchNotifications.setOnCheckedChangeListener((buttonView, isChecked) -> {
            saveSetting(KEY_NOTIFICATIONS, isChecked);
            Toast.makeText(this,
                    isChecked ? R.string.notifications_enabled : R.string.notifications_disabled,
                    Toast.LENGTH_SHORT).show();
        });

        switchDarkMode.setOnCheckedChangeListener((buttonView, isChecked) -> {
            saveSetting(KEY_DARK_MODE, isChecked);
            applyDarkMode(isChecked);
        });

        switchAutoRefresh.setOnCheckedChangeListener((buttonView, isChecked) -> {
            saveSetting(KEY_AUTO_REFRESH, isChecked);
            Toast.makeText(this,
                    isChecked ? R.string.auto_refresh_enabled : R.string.auto_refresh_disabled,
                    Toast.LENGTH_SHORT).show();
        });

        switchSound.setOnCheckedChangeListener((buttonView, isChecked) -> {
            saveSetting(KEY_SOUND, isChecked);
            Toast.makeText(this,
                    isChecked ? R.string.sound_enabled : R.string.sound_disabled,
                    Toast.LENGTH_SHORT).show();
        });

        // Card listeners
        cardLanguage.setOnClickListener(v -> showLanguageDialog());
        cardAbout.setOnClickListener(v -> showAboutDialog());
        cardPrivacy.setOnClickListener(v -> showPrivacyDialog());
        cardHelp.setOnClickListener(v -> showHelpDialog());
        cardClearCache.setOnClickListener(v -> showClearCacheDialog());
        cardDeleteAccount.setOnClickListener(v -> showDeleteAccountDialog());
    }

    /**
     * Save a setting to SharedPreferences
     */
    private void saveSetting(String key, boolean value) {
        preferences.edit().putBoolean(key, value).apply();
    }

    /**
     * Apply dark mode
     */
    private void applyDarkMode(boolean enabled) {
        if (enabled) {
            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES);
        } else {
            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);
        }
        Toast.makeText(this, R.string.dark_mode_applied, Toast.LENGTH_SHORT).show();
    }

    /**
     * Show language selection dialog
     */
    private void showLanguageDialog() {
        String[] languages = {"Français", "English", "العربية"};

        new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.select_language)
                .setItems(languages, (dialog, which) -> {
                    String selectedLanguage = languages[which];
                    Toast.makeText(this,
                            getString(R.string.language_changed) + ": " + selectedLanguage,
                            Toast.LENGTH_SHORT).show();
                    // Implement actual language change logic here
                })
                .setNegativeButton(R.string.cancel, null)
                .show();
    }

    /**
     * Show about dialog
     */
    private void showAboutDialog() {
        new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.about_app)
                .setMessage(R.string.about_message)
                .setPositiveButton(R.string.ok, null)
                .show();
    }

    /**
     * Show privacy policy dialog
     */
    private void showPrivacyDialog() {
        new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.privacy_policy)
                .setMessage(R.string.privacy_message)
                .setPositiveButton(R.string.ok, null)
                .show();
    }

    /**
     * Show help dialog
     */
    private void showHelpDialog() {
        new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.help_support)
                .setMessage(R.string.help_message)
                .setPositiveButton(R.string.ok, null)
                .setNeutralButton(R.string.contact_support, (dialog, which) -> {
                    Toast.makeText(this, R.string.contact_support_message, Toast.LENGTH_LONG).show();
                })
                .show();
    }

    /**
     * Show clear cache confirmation dialog
     */
    private void showClearCacheDialog() {
        new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.clear_cache)
                .setMessage(R.string.clear_cache_message)
                .setPositiveButton(R.string.clear, (dialog, which) -> {
                    clearCache();
                })
                .setNegativeButton(R.string.cancel, null)
                .show();
    }

    /**
     * Clear app cache
     */
    private void clearCache() {
        try {
            // Clear cache directory
            deleteDir(getCacheDir());

            Toast.makeText(this, R.string.cache_cleared, Toast.LENGTH_SHORT).show();
        } catch (Exception e) {
            Toast.makeText(this, R.string.cache_clear_failed, Toast.LENGTH_SHORT).show();
        }
    }

    /**
     * Delete directory recursively
     */
    private boolean deleteDir(java.io.File dir) {
        if (dir != null && dir.isDirectory()) {
            String[] children = dir.list();
            for (String child : children) {
                boolean success = deleteDir(new java.io.File(dir, child));
                if (!success) {
                    return false;
                }
            }
            return dir.delete();
        } else if (dir != null && dir.isFile()) {
            return dir.delete();
        }
        return false;
    }

    /**
     * Show delete account confirmation dialog
     */
    private void showDeleteAccountDialog() {
        new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.delete_account)
                .setMessage(R.string.delete_account_warning)
                .setPositiveButton(R.string.delete, (dialog, which) -> {
                    showFinalDeleteConfirmation();
                })
                .setNegativeButton(R.string.cancel, null)
                .show();
    }

    /**
     * Show final delete confirmation
     */
    private void showFinalDeleteConfirmation() {
        new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.confirm_delete)
                .setMessage(R.string.confirm_delete_message)
                .setPositiveButton(R.string.yes_delete, (dialog, which) -> {
                    deleteAccount();
                })
                .setNegativeButton(R.string.cancel, null)
                .show();
    }

    /**
     * Delete user account
     */
    private void deleteAccount() {
        XMLDatabaseManager dbManager = XMLDatabaseManager.getInstance(this);

        if (dbManager.deleteUser(currentUser.getId())) {
            Toast.makeText(this, R.string.account_deleted, Toast.LENGTH_SHORT).show();
            authController.logout();
            navigateToLogin();
        } else {
            Toast.makeText(this, R.string.account_delete_failed, Toast.LENGTH_SHORT).show();
        }
    }

    /**
     * Navigate to login
     */
    private void navigateToLogin() {
        Intent intent = new Intent(this, LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            onBackPressed();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    /**
     * Static helper methods to get settings from other activities
     */
    public static boolean isNotificationsEnabled(android.content.Context context) {
        return context.getSharedPreferences(PREFS_NAME, MODE_PRIVATE)
                .getBoolean(KEY_NOTIFICATIONS, true);
    }

    public static boolean isDarkModeEnabled(android.content.Context context) {
        return context.getSharedPreferences(PREFS_NAME, MODE_PRIVATE)
                .getBoolean(KEY_DARK_MODE, false);
    }

    public static boolean isAutoRefreshEnabled(android.content.Context context) {
        return context.getSharedPreferences(PREFS_NAME, MODE_PRIVATE)
                .getBoolean(KEY_AUTO_REFRESH, true);
    }

    public static boolean isSoundEnabled(android.content.Context context) {
        return context.getSharedPreferences(PREFS_NAME, MODE_PRIVATE)
                .getBoolean(KEY_SOUND, true);
    }
}