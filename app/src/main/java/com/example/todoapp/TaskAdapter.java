package com.example.todoapp;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;

public class TaskAdapter extends RecyclerView.Adapter<TaskAdapter.TaskViewHolder> {

    private final List<Task> taskList;
    private final TaskDbHelper dbHelper;

    public TaskAdapter(List<Task> taskList, TaskDbHelper dbHelper) {
        this.taskList = taskList;
        this.dbHelper = dbHelper;
    }

    @NonNull
    @Override
    public TaskViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_task, parent, false);
        return new TaskViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull TaskViewHolder holder, int position) {
        Task task = taskList.get(position);
        holder.title.setText(task.getTitle());
        holder.description.setText(task.getDescription());

        //  чекбокс
        holder.checkbox.setOnCheckedChangeListener(null);
        holder.checkbox.setChecked(task.isCompleted());
        holder.checkbox.setOnCheckedChangeListener((buttonView, isChecked) -> {
            task.setCompleted(isChecked);
            dbHelper.updateTask(task);
        });

        // долгое нажатие для удаления
        holder.itemView.setOnLongClickListener(v -> {
            int adapterPosition = holder.getAdapterPosition();
            if (adapterPosition != RecyclerView.NO_POSITION) {
                Task taskToDelete = taskList.get(adapterPosition);

                new androidx.appcompat.app.AlertDialog.Builder(holder.itemView.getContext())
                        .setTitle("Удалить задачу?")
                        .setMessage("Вы уверены, что хотите удалить задачу \"" + taskToDelete.getTitle() + "\"?")
                        .setPositiveButton("Да", (dialog, which) -> {
                            dbHelper.deleteTask(taskToDelete.getId());
                            taskList.remove(adapterPosition);
                            notifyItemRemoved(adapterPosition);
                        })
                        .setNegativeButton("Нет", null)
                        .show();
            }
            return true;
        });
    }

    @Override
    public int getItemCount() {
        return taskList.size();
    }

    public void addTask(Task task) {
        taskList.add(0, task);
        notifyItemInserted(0);
    }

    static class TaskViewHolder extends RecyclerView.ViewHolder {
        TextView title, description;
        CheckBox checkbox;

        public TaskViewHolder(@NonNull View itemView) {
            super(itemView);
            title = itemView.findViewById(R.id.taskTitle);
            description = itemView.findViewById(R.id.taskDescription);
            checkbox = itemView.findViewById(R.id.taskCheckbox);
        }
    }
}
