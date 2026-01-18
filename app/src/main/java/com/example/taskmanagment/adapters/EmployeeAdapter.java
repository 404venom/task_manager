package com.example.taskmanagment.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.taskmanagment.R;
import com.example.taskmanagment.models.User;

import java.util.List;

/**
 * Adaptateur pour afficher la liste des employés dans un RecyclerView
 */
public class EmployeeAdapter extends RecyclerView.Adapter<EmployeeAdapter.EmployeeViewHolder> {

    private List<User> employees;
    private OnEmployeeClickListener listener;

    public interface OnEmployeeClickListener {
        void onEmployeeClick(User employee);
        void onEmployeeDeleteClick(User employee);
    }

    public EmployeeAdapter(List<User> employees, OnEmployeeClickListener listener) {
        this.employees = employees;
        this.listener = listener;
    }

    @NonNull
    @Override
    public EmployeeViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_employee, parent, false);
        return new EmployeeViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull EmployeeViewHolder holder, int position) {
        User employee = employees.get(position);
        holder.bind(employee, listener);
    }

    @Override
    public int getItemCount() {
        return employees.size();
    }

    static class EmployeeViewHolder extends RecyclerView.ViewHolder {
        TextView tvInitials, tvFullName, tvUsername, tvEmail;
        ImageButton btnDelete;

        public EmployeeViewHolder(@NonNull View itemView) {
            super(itemView);
            tvInitials = itemView.findViewById(R.id.tvInitials);
            tvFullName = itemView.findViewById(R.id.tvFullName);
            tvUsername = itemView.findViewById(R.id.tvUsername);
            tvEmail = itemView.findViewById(R.id.tvEmail);
            btnDelete = itemView.findViewById(R.id.btnDelete);
        }

        public void bind(User employee, OnEmployeeClickListener listener) {
            tvFullName.setText(employee.getFullName());
            tvUsername.setText("@" + employee.getUsername());
            tvEmail.setText(employee.getEmail());

            // Set initials
            String initials = getInitials(employee.getFullName());
            tvInitials.setText(initials);

            // Click listeners
            itemView.setOnClickListener(v -> listener.onEmployeeClick(employee));
            btnDelete.setOnClickListener(v -> listener.onEmployeeDeleteClick(employee));
        }

        private String getInitials(String fullName) {
            if (fullName == null || fullName.trim().isEmpty()) {
                return "E";
            }

            String[] parts = fullName.trim().split("\\s+");
            if (parts.length >= 2) {
                return (String.valueOf(parts[0].charAt(0)) + parts[1].charAt(0)).toUpperCase();
            } else if (parts.length == 1 && parts[0].length() >= 2) {
                return parts[0].substring(0, 2).toUpperCase();
            }
            return String.valueOf(fullName.charAt(0)).toUpperCase();
        }
    }
}
