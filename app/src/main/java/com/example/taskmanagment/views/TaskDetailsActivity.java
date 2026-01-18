package com.example.taskmanagment.views;

import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.content.ContextCompat;

import com.example.taskmanagment.R;
import com.example.taskmanagment.controllers.AuthController;
import com.example.taskmanagment.controllers.TaskController;
import com.example.taskmanagment.controllers.UserController;
import com.example.taskmanagment.models.Task;
import com.example.taskmanagment.models.TaskPriority;
import com.example.taskmanagment.models.TaskStatus;
import com.example.taskmanagment.models.User;
import com.example.taskmanagment.utils.LanguageManager;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

/**
 * Activity to display detailed information about a task
 * Allows task status updates, editing, and deletion
 */
public class TaskDetailsActivity extends AppCompatActivity {

    // UI Components
    private TextView tvTaskTitle;
    private TextView tvStatus;
    private TextView tvPriority;
    private TextView tvTaskDescription;
    private TextView tvCreatedDate;
    private TextView tvDueDate;
    private TextView tvCompletedDate;
    private TextView tvAssignedTo;
    private TextView tvCreatedBy;

    private Button btnStartTask;
    private Button btnCompleteTask;
    private Button btnCancelTask;
    private Button btnEditTask;
    private Button btnDeleteTask;

    // Controllers
    private TaskController taskController;
    private AuthController authController;
    private UserController userController;

    // Data
    private Task currentTask;
    private User currentUser;
    private boolean isAdmin;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        // Apply language
        LanguageManager.applyLanguage(this);

        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_task_details);

        // Initialize controllers
        taskController = new TaskController(this);
        authController = new AuthController(this);
        userController = new UserController(this);

        // Get current user
        String currentUserId = authController.getCurrentUserId();
        if (currentUserId != null) {
            currentUser = userController.getUserById(currentUserId);
            isAdmin = currentUser != null && currentUser.isAdmin();
        }

        // Setup toolbar
        setupToolbar();

        // Initialize views
        initViews();

        // Get task from intent
        currentTask = (Task) getIntent().getSerializableExtra("task");

        if (currentTask != null) {
            displayTaskDetails();
            setupActionButtons();
        } else {
            Toast.makeText(this, R.string.error_loading_task, Toast.LENGTH_SHORT).show();
            finish();
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Reload task data in case it was updated
        if (currentTask != null) {
            Task updatedTask = taskController.getTaskById(currentTask.getId());
            if (updatedTask != null) {
                currentTask = updatedTask;
                displayTaskDetails();
                setupActionButtons();
            }
        }
    }

    /**
     * Setup the toolbar
     */
    private void setupToolbar() {
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle(R.string.task_details);
        }
    }

    /**
     * Initialize all views
     */
    private void initViews() {
        // Text views
        tvTaskTitle = findViewById(R.id.tvTaskTitle);
        tvStatus = findViewById(R.id.tvStatus);
        tvPriority = findViewById(R.id.tvPriority);
        tvTaskDescription = findViewById(R.id.tvTaskDescription);
        tvCreatedDate = findViewById(R.id.tvCreatedDate);
        tvDueDate = findViewById(R.id.tvDueDate);
        tvCompletedDate = findViewById(R.id.tvCompletedDate);
        tvAssignedTo = findViewById(R.id.tvAssignedTo);
        tvCreatedBy = findViewById(R.id.tvCreatedBy);

        // Buttons
        btnStartTask = findViewById(R.id.btnStartTask);
        btnCompleteTask = findViewById(R.id.btnCompleteTask);
        btnCancelTask = findViewById(R.id.btnCancelTask);
        btnEditTask = findViewById(R.id.btnEditTask);
        btnDeleteTask = findViewById(R.id.btnDeleteTask);

        // Set button listeners
        btnStartTask.setOnClickListener(v -> startTask());
        btnCompleteTask.setOnClickListener(v -> completeTask());
        btnCancelTask.setOnClickListener(v -> cancelTask());
        btnEditTask.setOnClickListener(v -> editTask());
        btnDeleteTask.setOnClickListener(v -> confirmDeleteTask());
    }

    /**
     * Display task details in the UI
     */
    private void displayTaskDetails() {
        // Title
        tvTaskTitle.setText(currentTask.getTitle());

        // Status
        tvStatus.setText(getStatusText(currentTask.getStatus()));
        tvStatus.setTextColor(getStatusColor(currentTask.getStatus()));

        // Priority
        tvPriority.setText(getPriorityText(currentTask.getPriority()));
        tvPriority.setTextColor(getPriorityColor(currentTask.getPriority()));

        // Description
        if (currentTask.getDescription() != null && !currentTask.getDescription().isEmpty()) {
            tvTaskDescription.setText(currentTask.getDescription());
        } else {
            tvTaskDescription.setText(R.string.no_description);
            tvTaskDescription.setTextColor(ContextCompat.getColor(this, R.color.textSecondary));
        }

        // Dates
        tvCreatedDate.setText(currentTask.getFormattedCreatedDate());
        tvDueDate.setText(currentTask.getFormattedDueDate());

        // Check if task is overdue
        if (currentTask.isOverdue()) {
            tvDueDate.setTextColor(ContextCompat.getColor(this, R.color.error));
        } else {
            tvDueDate.setTextColor(ContextCompat.getColor(this, R.color.textPrimary));
        }

        // Completed date (only show if completed)
        if (currentTask.getStatus() == TaskStatus.COMPLETED && currentTask.getCompletedDate() > 0) {
            SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault());
            String completedDateStr = getString(R.string.completed_date) + ": " +
                    sdf.format(new Date(currentTask.getCompletedDate()));
            tvCompletedDate.setText(completedDateStr);
            tvCompletedDate.setVisibility(View.VISIBLE);
        } else {
            tvCompletedDate.setVisibility(View.GONE);
        }

        // Users
        displayUserInfo(tvAssignedTo, currentTask.getAssignedTo());
        displayUserInfo(tvCreatedBy, currentTask.getCreatedBy());
    }

    /**
     * Display user information (name or ID)
     */
    private void displayUserInfo(TextView textView, String userId) {
        if (userId != null) {
            User user = userController.getUserById(userId);
            if (user != null) {
                textView.setText(user.getFullName());
            } else {
                textView.setText(userId);
            }
        } else {
            textView.setText(R.string.unknown);
        }
    }

    /**
     * Setup action buttons based on task status and user permissions
     */
    private void setupActionButtons() {
        TaskStatus status = currentTask.getStatus();
        boolean isAssignedUser = currentUser != null &&
                currentTask.getAssignedTo() != null &&
                currentTask.getAssignedTo().equals(currentUser.getId());
        boolean canModify = isAdmin || isAssignedUser;

        // Status action buttons
        switch (status) {
            case PENDING:
                btnStartTask.setVisibility(canModify ? View.VISIBLE : View.GONE);
                btnCompleteTask.setVisibility(canModify ? View.VISIBLE : View.GONE);
                btnCancelTask.setVisibility(canModify ? View.VISIBLE : View.GONE);
                break;

            case IN_PROGRESS:
                btnStartTask.setVisibility(View.GONE);
                btnCompleteTask.setVisibility(canModify ? View.VISIBLE : View.GONE);
                btnCancelTask.setVisibility(canModify ? View.VISIBLE : View.GONE);
                break;

            case COMPLETED:
            case CANCELLED:
                btnStartTask.setVisibility(View.GONE);
                btnCompleteTask.setVisibility(View.GONE);
                btnCancelTask.setVisibility(View.GONE);
                break;
        }

        // Admin buttons
        btnEditTask.setVisibility(isAdmin ? View.VISIBLE : View.GONE);
        btnDeleteTask.setVisibility(isAdmin ? View.VISIBLE : View.GONE);
    }

    /**
     * Start the task (set status to IN_PROGRESS)
     */
    private void startTask() {
        if (taskController.startTask(currentTask.getId())) {
            currentTask.setStatus(TaskStatus.IN_PROGRESS);
            displayTaskDetails();
            setupActionButtons();
            Toast.makeText(this, R.string.task_started, Toast.LENGTH_SHORT).show();
        } else {
            Toast.makeText(this, R.string.error_updating_task, Toast.LENGTH_SHORT).show();
        }
    }

    /**
     * Complete the task (set status to COMPLETED)
     */
    private void completeTask() {
        new AlertDialog.Builder(this)
                .setTitle(R.string.complete_task)
                .setMessage(R.string.confirm_complete_task)
                .setPositiveButton(R.string.yes, (dialog, which) -> {
                    if (taskController.completeTask(currentTask.getId())) {
                        currentTask.setStatus(TaskStatus.COMPLETED);
                        displayTaskDetails();
                        setupActionButtons();
                        Toast.makeText(this, R.string.task_completed, Toast.LENGTH_SHORT).show();
                    } else {
                        Toast.makeText(this, R.string.error_updating_task, Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton(R.string.no, null)
                .show();
    }

    /**
     * Cancel the task (set status to CANCELLED)
     */
    private void cancelTask() {
        new AlertDialog.Builder(this)
                .setTitle(R.string.cancel_task)
                .setMessage(R.string.confirm_cancel_task)
                .setPositiveButton(R.string.yes, (dialog, which) -> {
                    if (taskController.cancelTask(currentTask.getId())) {
                        currentTask.setStatus(TaskStatus.CANCELLED);
                        displayTaskDetails();
                        setupActionButtons();
                        Toast.makeText(this, R.string.task_cancelled, Toast.LENGTH_SHORT).show();
                    } else {
                        Toast.makeText(this, R.string.error_updating_task, Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton(R.string.no, null)
                .show();
    }

    /**
     * Edit the task
     */
    private void editTask() {
        Intent intent = new Intent(this, CreateTaskActivity.class);
        intent.putExtra("task", currentTask);
        intent.putExtra("edit_mode", true);
        startActivity(intent);
    }

    /**
     * Confirm and delete the task
     */
    private void confirmDeleteTask() {
        new AlertDialog.Builder(this)
                .setTitle(R.string.delete_task)
                .setMessage(R.string.confirm_delete_task)
                .setPositiveButton(R.string.delete, (dialog, which) -> deleteTask())
                .setNegativeButton(R.string.cancel, null)
                .setIcon(android.R.drawable.ic_dialog_alert)
                .show();
    }

    /**
     * Delete the task
     */
    private void deleteTask() {
        if (taskController.deleteTask(currentTask.getId())) {
            Toast.makeText(this, R.string.task_deleted, Toast.LENGTH_SHORT).show();
            finish();
        } else {
            Toast.makeText(this, R.string.error_deleting_task, Toast.LENGTH_SHORT).show();
        }
    }

    /**
     * Get localized status text
     */
    private String getStatusText(TaskStatus status) {
        switch (status) {
            case PENDING:
                return getString(R.string.status_pending);
            case IN_PROGRESS:
                return getString(R.string.status_in_progress);
            case COMPLETED:
                return getString(R.string.status_completed);
            case CANCELLED:
                return getString(R.string.status_cancelled);
            default:
                return status.getDisplayName();
        }
    }

    /**
     * Get color for task status
     */
    private int getStatusColor(TaskStatus status) {
        switch (status) {
            case PENDING:
                return ContextCompat.getColor(this, R.color.statusPending);
            case IN_PROGRESS:
                return ContextCompat.getColor(this, R.color.statusInProgress);
            case COMPLETED:
                return ContextCompat.getColor(this, R.color.statusCompleted);
            case CANCELLED:
                return ContextCompat.getColor(this, R.color.statusCancelled);
            default:
                return ContextCompat.getColor(this, R.color.textPrimary);
        }
    }

    /**
     * Get localized priority text
     */
    private String getPriorityText(TaskPriority priority) {
        switch (priority) {
            case LOW:
                return getString(R.string.priority_low);
            case MEDIUM:
                return getString(R.string.priority_medium);
            case HIGH:
                return getString(R.string.priority_high);
            case URGENT:
                return getString(R.string.priority_urgent);
            default:
                return priority.getDisplayName();
        }
    }

    /**
     * Get color for task priority
     */
    private int getPriorityColor(TaskPriority priority) {
        switch (priority) {
            case LOW:
                return ContextCompat.getColor(this, R.color.priorityLow);
            case MEDIUM:
                return ContextCompat.getColor(this, R.color.priorityMedium);
            case HIGH:
                return ContextCompat.getColor(this, R.color.priorityHigh);
            case URGENT:
                return ContextCompat.getColor(this, R.color.priorityUrgent);
            default:
                return ContextCompat.getColor(this, R.color.textPrimary);
        }
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            finish();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}