package com.example.todoapp;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class AddTaskActivity extends AppCompatActivity {

    private EditText editTitle, editDescription;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_task);

        editTitle = findViewById(R.id.editTitle);
        editDescription = findViewById(R.id.editDescription);
        Button saveButton = findViewById(R.id.saveButton);

        saveButton.setOnClickListener(v -> {
            String title = editTitle.getText().toString().trim();
            String desc = editDescription.getText().toString().trim();

            if (title.isEmpty()) {
                Toast.makeText(this, "Введите заголовок задачи", Toast.LENGTH_SHORT).show();
                return;
            }

            // возвращаем данные
            Intent intent = new Intent();
            intent.putExtra("title", title);
            intent.putExtra("description", desc);
            setResult(RESULT_OK, intent);
            finish();
        });
    }
}
