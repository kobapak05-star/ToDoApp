package com.example.todoapp;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class MainActivity extends AppCompatActivity {

    private TaskAdapter adapter;
    private TaskDbHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        dbHelper = new TaskDbHelper(this);

        RecyclerView recyclerView = findViewById(R.id.recyclerView);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        List<Task> tasks = dbHelper.getAllTasks();
        adapter = new TaskAdapter(tasks, dbHelper);
        recyclerView.setAdapter(adapter);

        Button addButton = findViewById(R.id.addTaskButton);

        ActivityResultLauncher<Intent> launcher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                        String title = result.getData().getStringExtra("title");
                        String desc = result.getData().getStringExtra("description");

                        if (title != null && !title.isEmpty()) {
                            // проверка на дубликаты
                            if (dbHelper.isTaskExists(title)) {
                                Toast.makeText(this, "Задача с таким названием уже существует", Toast.LENGTH_SHORT).show();
                                return;
                            }

                            long id = dbHelper.addTask(title, desc);
                            if (id != -1) {
                                adapter.addTask(new Task((int) id, title, desc, false));
                            }
                        }
                    }
                }
        );

        addButton.setOnClickListener(v -> launcher.launch(new Intent(MainActivity.this, AddTaskActivity.class)));
    }
}
