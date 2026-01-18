package com.example.taskmanagment.views;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.MenuItem;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.SearchView;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.taskmanagment.R;
import com.example.taskmanagment.adapters.EmployeeAdapter;
import com.example.taskmanagment.controllers.UserController;
import com.example.taskmanagment.models.User;
import com.example.taskmanagment.models.UserType;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import java.util.ArrayList;
import java.util.List;

/**
 * Activité de gestion des employés
 * Permet de lister, ajouter, modifier et supprimer des employés
 */
public class ManageEmployeesActivity extends AppCompatActivity implements EmployeeAdapter.OnEmployeeClickListener {

    private RecyclerView recyclerView;
    private EmployeeAdapter adapter;
    private TextView tvEmptyState;
    private FloatingActionButton fabAddEmployee;
    private SearchView searchView;

    private UserController userController;
    private List<User> employeeList;
    private List<User> filteredList;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_manage_employees);

        userController = new UserController(this);

        setupToolbar();
        initializeViews();
        loadEmployees();
        setupRecyclerView();
        setupSearchView();
        setupFab();
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadEmployees();
    }

    private void setupToolbar() {
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle(R.string.manage_employees);
        }
    }

    private void initializeViews() {
        recyclerView = findViewById(R.id.recyclerViewEmployees);
        tvEmptyState = findViewById(R.id.tvEmptyState);
        fabAddEmployee = findViewById(R.id.fabAddEmployee);
        searchView = findViewById(R.id.searchView);
    }

    private void loadEmployees() {
        employeeList = userController.getAllEmployees();
        filteredList = new ArrayList<>(employeeList);
        updateUI();
    }

    private void setupRecyclerView() {
        adapter = new EmployeeAdapter(filteredList, this);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(adapter);
    }

    private void setupSearchView() {
        searchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override
            public boolean onQueryTextSubmit(String query) {
                return false;
            }

            @Override
            public boolean onQueryTextChange(String newText) {
                filterEmployees(newText);
                return true;
            }
        });
    }

    private void filterEmployees(String query) {
        filteredList.clear();

        if (query.isEmpty()) {
            filteredList.addAll(employeeList);
        } else {
            String lowerCaseQuery = query.toLowerCase();
            for (User employee : employeeList) {
                if (employee.getFullName().toLowerCase().contains(lowerCaseQuery) ||
                        employee.getUsername().toLowerCase().contains(lowerCaseQuery) ||
                        employee.getEmail().toLowerCase().contains(lowerCaseQuery)) {
                    filteredList.add(employee);
                }
            }
        }

        adapter.notifyDataSetChanged();
        updateUI();
    }

    private void setupFab() {
        fabAddEmployee.setOnClickListener(v -> showAddEmployeeDialog());
    }

    private void updateUI() {
        if (filteredList.isEmpty()) {
            recyclerView.setVisibility(View.GONE);
            tvEmptyState.setVisibility(View.VISIBLE);
        } else {
            recyclerView.setVisibility(View.VISIBLE);
            tvEmptyState.setVisibility(View.GONE);
        }
    }

    private void showAddEmployeeDialog() {
        View dialogView = getLayoutInflater().inflate(R.layout.dialog_add_employee, null);

        TextInputLayout tilFullName = dialogView.findViewById(R.id.tilFullName);
        TextInputLayout tilUsername = dialogView.findViewById(R.id.tilUsername);
        TextInputLayout tilEmail = dialogView.findViewById(R.id.tilEmail);
        TextInputLayout tilPassword = dialogView.findViewById(R.id.tilPassword);

        TextInputEditText etFullName = dialogView.findViewById(R.id.etFullName);
        TextInputEditText etUsername = dialogView.findViewById(R.id.etUsername);
        TextInputEditText etEmail = dialogView.findViewById(R.id.etEmail);
        TextInputEditText etPassword = dialogView.findViewById(R.id.etPassword);

        AlertDialog dialog = new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.add_employee)
                .setView(dialogView)
                .setPositiveButton(R.string.add, null)
                .setNegativeButton(R.string.cancel, null)
                .create();

        dialog.setOnShowListener(dialogInterface -> {
            MaterialButton positiveButton = (MaterialButton) dialog.getButton(AlertDialog.BUTTON_POSITIVE);
            positiveButton.setOnClickListener(v -> {
                String fullName = etFullName.getText().toString().trim();
                String username = etUsername.getText().toString().trim();
                String email = etEmail.getText().toString().trim();
                String password = etPassword.getText().toString().trim();

                // Clear errors
                tilFullName.setError(null);
                tilUsername.setError(null);
                tilEmail.setError(null);
                tilPassword.setError(null);

                // Validation
                if (fullName.isEmpty()) {
                    tilFullName.setError(getString(R.string.error_name_required));
                    return;
                }

                if (username.isEmpty()) {
                    tilUsername.setError(getString(R.string.error_username_required));
                    return;
                }

                if (userController.usernameExists(username)) {
                    tilUsername.setError(getString(R.string.error_username_exists));
                    return;
                }

                if (email.isEmpty()) {
                    tilEmail.setError(getString(R.string.error_email_required));
                    return;
                }

                if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                    tilEmail.setError(getString(R.string.error_email_invalid));
                    return;
                }

                if (userController.emailExists(email)) {
                    tilEmail.setError(getString(R.string.error_email_exists));
                    return;
                }

                if (password.isEmpty()) {
                    tilPassword.setError(getString(R.string.error_password_required));
                    return;
                }

                if (password.length() < 6) {
                    tilPassword.setError(getString(R.string.error_password_length));
                    return;
                }

                // Utiliser createEmployee de UserController
                if (userController.createEmployee(username, password, email, fullName)) {
                    Toast.makeText(this, R.string.employee_added_success, Toast.LENGTH_SHORT).show();
                    loadEmployees();
                    dialog.dismiss();
                } else {
                    Toast.makeText(this, R.string.employee_added_error, Toast.LENGTH_SHORT).show();
                }
            });
        });

        dialog.show();
    }

    private void showEditEmployeeDialog(User employee) {
        View dialogView = getLayoutInflater().inflate(R.layout.dialog_edit_employee, null);

        TextInputLayout tilFullName = dialogView.findViewById(R.id.tilFullName);
        TextInputLayout tilEmail = dialogView.findViewById(R.id.tilEmail);

        TextInputEditText etFullName = dialogView.findViewById(R.id.etFullName);
        TextInputEditText etEmail = dialogView.findViewById(R.id.etEmail);

        // Pre-fill data
        etFullName.setText(employee.getFullName());
        etEmail.setText(employee.getEmail());

        AlertDialog dialog = new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.edit_employee)
                .setView(dialogView)
                .setPositiveButton(R.string.save, null)
                .setNegativeButton(R.string.cancel, null)
                .create();

        dialog.setOnShowListener(dialogInterface -> {
            MaterialButton positiveButton = (MaterialButton) dialog.getButton(AlertDialog.BUTTON_POSITIVE);
            positiveButton.setOnClickListener(v -> {
                String fullName = etFullName.getText().toString().trim();
                String email = etEmail.getText().toString().trim();

                // Clear errors
                tilFullName.setError(null);
                tilEmail.setError(null);

                // Validation
                if (fullName.isEmpty()) {
                    tilFullName.setError(getString(R.string.error_name_required));
                    return;
                }

                if (email.isEmpty()) {
                    tilEmail.setError(getString(R.string.error_email_required));
                    return;
                }

                if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                    tilEmail.setError(getString(R.string.error_email_invalid));
                    return;
                }

                // Check if email exists for other users
                if (!email.equals(employee.getEmail()) && userController.emailExists(email)) {
                    tilEmail.setError(getString(R.string.error_email_exists));
                    return;
                }

                // Update employee using updateUserProfile
                if (userController.updateUserProfile(employee.getId(), email, fullName)) {
                    Toast.makeText(this, R.string.employee_updated_success, Toast.LENGTH_SHORT).show();
                    loadEmployees();
                    dialog.dismiss();
                } else {
                    Toast.makeText(this, R.string.employee_updated_error, Toast.LENGTH_SHORT).show();
                }
            });
        });

        dialog.show();
    }

    private void showDeleteConfirmationDialog(User employee) {
        new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.delete_employee)
                .setMessage(getString(R.string.delete_employee_confirmation, employee.getFullName()))
                .setPositiveButton(R.string.delete, (dialog, which) -> {
                    if (userController.deleteUser(employee.getId())) {
                        Toast.makeText(this, R.string.employee_deleted_success, Toast.LENGTH_SHORT).show();
                        loadEmployees();
                    } else {
                        Toast.makeText(this, R.string.employee_deleted_error, Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton(R.string.cancel, null)
                .show();
    }

    @Override
    public void onEmployeeClick(User employee) {
        showEditEmployeeDialog(employee);
    }

    @Override
    public void onEmployeeDeleteClick(User employee) {
        showDeleteConfirmationDialog(employee);
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            onBackPressed();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}