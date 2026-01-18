package com.example.taskmanagment.views;

import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.example.taskmanagment.R;
import com.example.taskmanagment.controllers.AuthController;
import com.example.taskmanagment.controllers.TaskController;
import com.example.taskmanagment.database.TaskDAO;
import com.example.taskmanagment.models.User;
import com.example.taskmanagment.utils.LanguageManager;
import com.github.mikephil.charting.charts.PieChart;
import com.github.mikephil.charting.data.PieData;
import com.github.mikephil.charting.data.PieDataSet;
import com.github.mikephil.charting.data.PieEntry;
import com.github.mikephil.charting.formatter.PercentFormatter;
import com.google.android.material.button.MaterialButton;

import java.util.ArrayList;

/**
 * Employee Dashboard with Pie Chart
 */
public class EmployeeDashboardActivity extends AppCompatActivity {

    private TextView tvWelcome, tvUserInitials;
    private TextView tvMyTotalTasks, tvMyPendingTasks, tvMyInProgressTasks, tvMyCompletedTasks;
    private TextView tvOverdueTasks;
    private MaterialButton btnViewMyTasks, btnViewAllTasks;
    private PieChart pieChart;

    private AuthController authController;
    private TaskController taskController;
    private User currentUser;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        // Apply language
        LanguageManager.applyLanguage(this);

        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_employee_dashboard);

        // Initialize controllers
        authController = new AuthController(this);
        taskController = new TaskController(this);

        // Get current user
        currentUser = authController.getCurrentUser();
        if (currentUser == null || !currentUser.isEmployee()) {
            Intent intent = new Intent(this, LoginActivity.class);
            startActivity(intent);
            finish();
            return;
        }

        setupToolbar();
        initializeViews();
        displayUserInfo();
        loadStatistics();
        setupButtons();
    }

    @Override
    protected void onResume() {
        super.onResume();
        currentUser = authController.getCurrentUser();
        if (currentUser != null) {
            displayUserInfo();
        }
        loadStatistics();
    }

    private void setupToolbar() {
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle(R.string.dashboard);
        }
    }

    private void initializeViews() {
        tvWelcome = findViewById(R.id.tvWelcome);
        tvUserInitials = findViewById(R.id.tvUserInitials);
        tvMyTotalTasks = findViewById(R.id.tvMyTotalTasks);
        tvMyPendingTasks = findViewById(R.id.tvMyPendingTasks);
        tvMyInProgressTasks = findViewById(R.id.tvMyInProgressTasks);
        tvMyCompletedTasks = findViewById(R.id.tvMyCompletedTasks);
        tvOverdueTasks = findViewById(R.id.tvOverdueTasks);
        btnViewMyTasks = findViewById(R.id.btnViewMyTasks);
        btnViewAllTasks = findViewById(R.id.btnViewAllTasks);
        pieChart = findViewById(R.id.pieChart);
    }

    private void displayUserInfo() {
        tvWelcome.setText(currentUser.getFullName());
        String initials = getInitials(currentUser.getFullName());
        tvUserInitials.setText(initials);
    }

    private String getInitials(String fullName) {
        if (fullName == null || fullName.trim().isEmpty()) {
            return "U";
        }

        String[] parts = fullName.trim().split("\\s+");
        if (parts.length >= 2) {
            return (String.valueOf(parts[0].charAt(0)) + parts[1].charAt(0)).toUpperCase();
        } else if (parts.length == 1 && parts[0].length() >= 2) {
            return parts[0].substring(0, 2).toUpperCase();
        }
        return String.valueOf(fullName.charAt(0)).toUpperCase();
    }

    private void loadStatistics() {
        TaskDAO.TaskStatistics stats = taskController.getUserTaskStatistics(currentUser.getId());

        tvMyTotalTasks.setText(String.valueOf(stats.total));
        tvMyPendingTasks.setText(String.valueOf(stats.pending));
        tvMyInProgressTasks.setText(String.valueOf(stats.inProgress));
        tvMyCompletedTasks.setText(String.valueOf(stats.completed));
        tvOverdueTasks.setText(String.valueOf(stats.overdue));

        // Setup pie chart
        setupPieChart(stats);
    }

    private void setupPieChart(TaskDAO.TaskStatistics stats) {
        ArrayList<PieEntry> entries = new ArrayList<>();

        // Only add entries with non-zero values
        if (stats.pending > 0) {
            entries.add(new PieEntry(stats.pending, "En Attente"));
        }
        if (stats.inProgress > 0) {
            entries.add(new PieEntry(stats.inProgress, "En Cours"));
        }
        if (stats.completed > 0) {
            entries.add(new PieEntry(stats.completed, "Terminées"));
        }

        // If no tasks, show a message
        if (entries.isEmpty()) {
            entries.add(new PieEntry(1, "Aucune tâche"));
        }

        PieDataSet dataSet = new PieDataSet(entries, "");

        // Colors matching the theme
        ArrayList<Integer> colors = new ArrayList<>();
        if (stats.pending > 0) colors.add(Color.parseColor("#FF9800")); // Orange
        if (stats.inProgress > 0) colors.add(Color.parseColor("#2196F3")); // Blue
        if (stats.completed > 0) colors.add(Color.parseColor("#4CAF50")); // Green

        if (colors.isEmpty()) {
            colors.add(Color.parseColor("#E0E0E0")); // Gray for empty
        }

        dataSet.setColors(colors);
        dataSet.setValueTextSize(14f);
        dataSet.setValueTextColor(Color.WHITE);
        dataSet.setSliceSpace(3f);

        PieData data = new PieData(dataSet);
        data.setValueFormatter(new PercentFormatter(pieChart));

        // Configure pie chart
        pieChart.setData(data);
        pieChart.setUsePercentValues(true);
        pieChart.getDescription().setEnabled(false);
        pieChart.setDrawHoleEnabled(true);
        pieChart.setHoleColor(Color.WHITE);
        pieChart.setHoleRadius(40f);
        pieChart.setTransparentCircleRadius(45f);
        pieChart.setDrawCenterText(true);
        pieChart.setCenterText("Mes Tâches");
        pieChart.setCenterTextSize(16f);
        pieChart.setRotationEnabled(true);
        pieChart.setHighlightPerTapEnabled(true);
        pieChart.getLegend().setEnabled(false); // We have custom legend
        pieChart.setEntryLabelColor(Color.BLACK);
        pieChart.setEntryLabelTextSize(11f);

        pieChart.animateY(1000);
        pieChart.invalidate();
    }

    private void setupButtons() {
        btnViewMyTasks.setOnClickListener(v -> {
            Intent intent = new Intent(this, TaskListActivity.class);
            intent.putExtra("user_id", currentUser.getId());
            intent.putExtra("show_all", false);
            startActivity(intent);
        });

        btnViewAllTasks.setOnClickListener(v -> {
            Intent intent = new Intent(this, TaskListActivity.class);
            intent.putExtra("show_all", true);
            startActivity(intent);
        });
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_dashboard, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int id = item.getItemId();

        if (id == R.id.action_logout) {
            showLogoutDialog();
            return true;
        } else if (id == R.id.action_refresh) {
            loadStatistics();
            Toast.makeText(this, R.string.refresh, Toast.LENGTH_SHORT).show();
            return true;
        } else if (id == R.id.action_profile) {
            Intent intent = new Intent(this, ProfileActivity.class);
            startActivity(intent);
            return true;
        } else if (id == R.id.action_settings) {
            Intent intent = new Intent(this, SettingsActivity.class);
            startActivity(intent);
            return true;
        }

        return super.onOptionsItemSelected(item);
    }

    private void showLogoutDialog() {
        new AlertDialog.Builder(this)
                .setTitle(R.string.logout)
                .setMessage(R.string.confirm_logout)
                .setPositiveButton(R.string.yes, (dialog, which) -> {
                    authController.logout();
                    Intent intent = new Intent(this, LoginActivity.class);
                    intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                    startActivity(intent);
                    finish();
                })
                .setNegativeButton(R.string.no, null)
                .show();
    }
}