package com.example.taskmanagment.views;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.MenuItem;
import android.view.View;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.example.taskmanagment.R;
import com.example.taskmanagment.controllers.AuthController;
import com.example.taskmanagment.database.XMLDatabaseManager;
import com.example.taskmanagment.models.User;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

/**
 * Professional Profile Activity
 * Features: View profile, Edit profile, Change password, Account security
 * Architecture: Clean code with proper separation of concerns
 */
public class ProfileActivity extends AppCompatActivity {

    // View Components
    private View layoutViewMode, layoutEditMode;
    private TextInputEditText etViewFullName, etViewEmail, etViewUsername;
    private TextInputEditText etEditFullName, etEditEmail;
    private TextInputLayout tilEditFullName, tilEditEmail;
    private MaterialButton btnEdit, btnSave, btnCancel, btnChangePassword, btnSecurity;

    // Data & Controllers
    private AuthController authController;
    private XMLDatabaseManager databaseManager;
    private User currentUser;
    private boolean hasUnsavedChanges = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        initializeControllers();

        if (!validateUserSession()) {
            return;
        }

        setupToolbar();
        initializeViews();
        setupTextWatchers();
        setupButtons();
        displayProfileData();
    }

    /**
     * Initialize controllers and database manager
     */
    private void initializeControllers() {
        authController = new AuthController(this);
        databaseManager = XMLDatabaseManager.getInstance(this);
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
     * Setup toolbar with back navigation
     */
    private void setupToolbar() {
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle(R.string.my_profile);
            getSupportActionBar().setElevation(0);
        }
    }

    /**
     * Initialize all view components
     */
    private void initializeViews() {
        // Layouts
        layoutViewMode = findViewById(R.id.layoutViewMode);
        layoutEditMode = findViewById(R.id.layoutEditMode);

        // View mode fields
        etViewFullName = findViewById(R.id.etViewFullName);
        etViewEmail = findViewById(R.id.etViewEmail);
        etViewUsername = findViewById(R.id.etViewUsername);

        // Edit mode fields
        etEditFullName = findViewById(R.id.etEditFullName);
        etEditEmail = findViewById(R.id.etEditEmail);
        tilEditFullName = findViewById(R.id.tilEditFullName);
        tilEditEmail = findViewById(R.id.tilEditEmail);

        // Buttons
        btnEdit = findViewById(R.id.btnEdit);
        btnSave = findViewById(R.id.btnSave);
        btnCancel = findViewById(R.id.btnCancel);
        btnChangePassword = findViewById(R.id.btnChangePassword);
        btnSecurity = findViewById(R.id.btnSecurity);

        // Make view mode fields non-editable but selectable for copy
        etViewFullName.setFocusable(false);
        etViewEmail.setFocusable(false);
        etViewUsername.setFocusable(false);
        etViewFullName.setTextIsSelectable(true);
        etViewEmail.setTextIsSelectable(true);
        etViewUsername.setTextIsSelectable(true);
    }

    /**
     * Setup text watchers for edit mode
     */
    private void setupTextWatchers() {
        TextWatcher changeDetector = new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                hasUnsavedChanges = true;
            }

            @Override
            public void afterTextChanged(Editable s) {}
        };

        etEditFullName.addTextChangedListener(changeDetector);
        etEditEmail.addTextChangedListener(changeDetector);
    }

    /**
     * Setup button click listeners
     */
    private void setupButtons() {
        btnEdit.setOnClickListener(v -> switchToEditMode());
        btnSave.setOnClickListener(v -> saveProfileChanges());
        btnCancel.setOnClickListener(v -> handleCancelEdit());
        btnChangePassword.setOnClickListener(v -> showChangePasswordDialog());
        btnSecurity.setOnClickListener(v -> showSecurityInfo());
    }

    /**
     * Display current user profile data
     */
    private void displayProfileData() {
        // View mode
        etViewFullName.setText(currentUser.getFullName());
        etViewEmail.setText(currentUser.getEmail());
        etViewUsername.setText(currentUser.getUsername());

        // Edit mode
        etEditFullName.setText(currentUser.getFullName());
        etEditEmail.setText(currentUser.getEmail());
    }

    /**
     * Switch to edit mode
     */
    private void switchToEditMode() {
        layoutViewMode.setVisibility(View.GONE);
        layoutEditMode.setVisibility(View.VISIBLE);
        btnEdit.setVisibility(View.GONE);
        btnChangePassword.setVisibility(View.GONE);
        btnSecurity.setVisibility(View.GONE);
        hasUnsavedChanges = false;
    }

    /**
     * Switch to view mode
     */
    private void switchToViewMode() {
        layoutEditMode.setVisibility(View.GONE);
        layoutViewMode.setVisibility(View.VISIBLE);
        btnEdit.setVisibility(View.VISIBLE);
        btnChangePassword.setVisibility(View.VISIBLE);
        btnSecurity.setVisibility(View.VISIBLE);
        clearErrors();
        hasUnsavedChanges = false;
    }

    /**
     * Handle cancel edit action
     */
    private void handleCancelEdit() {
        if (hasUnsavedChanges) {
            new MaterialAlertDialogBuilder(this)
                    .setTitle(R.string.unsaved_changes)
                    .setMessage(R.string.unsaved_changes_message)
                    .setPositiveButton(R.string.discard, (dialog, which) -> {
                        displayProfileData();
                        switchToViewMode();
                    })
                    .setNegativeButton(R.string.keep_editing, null)
                    .show();
        } else {
            switchToViewMode();
        }
    }

    /**
     * Validate and save profile changes
     */
    private void saveProfileChanges() {
        if (!validateInputs()) {
            return;
        }

        String newFullName = etEditFullName.getText().toString().trim();
        String newEmail = etEditEmail.getText().toString().trim();

        // Check if email changed and is already in use
        if (!newEmail.equals(currentUser.getEmail())) {
            if (isEmailInUse(newEmail)) {
                tilEditEmail.setError(getString(R.string.error_email_exists));
                return;
            }
        }

        // Update user object
        currentUser.setFullName(newFullName);
        currentUser.setEmail(newEmail);

        // Save to database
        if (databaseManager.updateUser(currentUser)) {
            displayProfileData();
            switchToViewMode();
            Toast.makeText(this, R.string.profile_updated_successfully, Toast.LENGTH_SHORT).show();
        } else {
            Toast.makeText(this, R.string.error_update_failed, Toast.LENGTH_SHORT).show();
        }
    }

    /**
     * Validate input fields
     */
    private boolean validateInputs() {
        boolean isValid = true;
        clearErrors();

        String fullName = etEditFullName.getText().toString().trim();
        String email = etEditEmail.getText().toString().trim();

        if (fullName.isEmpty()) {
            tilEditFullName.setError(getString(R.string.error_name_required));
            isValid = false;
        } else if (fullName.length() < 3) {
            tilEditFullName.setError(getString(R.string.error_name_too_short));
            isValid = false;
        }

        if (email.isEmpty()) {
            tilEditEmail.setError(getString(R.string.error_email_required));
            isValid = false;
        } else if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            tilEditEmail.setError(getString(R.string.error_email_invalid));
            isValid = false;
        }

        return isValid;
    }

    /**
     * Check if email is already in use by another user
     */
    private boolean isEmailInUse(String email) {
        for (User user : databaseManager.getAllUsers()) {
            if (user.getEmail().equalsIgnoreCase(email) &&
                    !user.getId().equals(currentUser.getId())) {
                return true;
            }
        }
        return false;
    }

    /**
     * Clear all error messages
     */
    private void clearErrors() {
        tilEditFullName.setError(null);
        tilEditEmail.setError(null);
    }

    /**
     * Show change password dialog
     */
    private void showChangePasswordDialog() {
        View dialogView = getLayoutInflater().inflate(R.layout.dialog_change_password_pro, null);

        TextInputLayout tilCurrentPassword = dialogView.findViewById(R.id.tilCurrentPassword);
        TextInputLayout tilNewPassword = dialogView.findViewById(R.id.tilNewPassword);
        TextInputLayout tilConfirmPassword = dialogView.findViewById(R.id.tilConfirmPassword);

        TextInputEditText etCurrentPassword = dialogView.findViewById(R.id.etCurrentPassword);
        TextInputEditText etNewPassword = dialogView.findViewById(R.id.etNewPassword);
        TextInputEditText etConfirmPassword = dialogView.findViewById(R.id.etConfirmPassword);

        AlertDialog dialog = new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.change_password)
                .setView(dialogView)
                .setPositiveButton(R.string.change, null)
                .setNegativeButton(R.string.cancel, null)
                .create();

        dialog.setOnShowListener(dialogInterface -> {
            MaterialButton positiveButton = (MaterialButton) dialog.getButton(AlertDialog.BUTTON_POSITIVE);
            positiveButton.setOnClickListener(v -> {
                String currentPassword = etCurrentPassword.getText().toString();
                String newPassword = etNewPassword.getText().toString();
                String confirmPassword = etConfirmPassword.getText().toString();

                // Clear previous errors
                tilCurrentPassword.setError(null);
                tilNewPassword.setError(null);
                tilConfirmPassword.setError(null);

                // Validate
                if (currentPassword.isEmpty()) {
                    tilCurrentPassword.setError(getString(R.string.error_password_required));
                    return;
                }

                if (!currentUser.getPassword().equals(currentPassword)) {
                    tilCurrentPassword.setError(getString(R.string.error_password_incorrect));
                    return;
                }

                if (newPassword.isEmpty()) {
                    tilNewPassword.setError(getString(R.string.error_password_required));
                    return;
                }

                if (newPassword.length() < 6) {
                    tilNewPassword.setError(getString(R.string.error_password_length));
                    return;
                }

                if (!newPassword.equals(confirmPassword)) {
                    tilConfirmPassword.setError(getString(R.string.error_password_mismatch));
                    return;
                }

                if (currentPassword.equals(newPassword)) {
                    tilNewPassword.setError(getString(R.string.error_password_same));
                    return;
                }

                // Update password
                currentUser.setPassword(newPassword);
                if (databaseManager.updateUser(currentUser)) {
                    Toast.makeText(this, R.string.password_changed_successfully, Toast.LENGTH_SHORT).show();
                    dialog.dismiss();
                } else {
                    Toast.makeText(this, R.string.error_password_change_failed, Toast.LENGTH_SHORT).show();
                }
            });
        });

        dialog.show();
    }

    /**
     * Show security information dialog
     */
    private void showSecurityInfo() {
        String userType = currentUser.getUserType().getDisplayName();
        String userId = currentUser.getId();

        new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.account_security)
                .setMessage(getString(R.string.security_info_message, userType, userId))
                .setPositiveButton(R.string.ok, null)
                .show();
    }

    /**
     * Navigate to login activity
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

    @Override
    public void onBackPressed() {
        if (layoutEditMode.getVisibility() == View.VISIBLE && hasUnsavedChanges) {
            handleCancelEdit();
        } else {
            super.onBackPressed();
        }
    }
}