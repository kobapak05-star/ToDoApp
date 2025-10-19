package com.example.todoapp;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.util.Log;
import android.widget.Toast;

import java.util.ArrayList;
import java.util.List;

public class TaskDbHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "tasks.db";
    private static final int DATABASE_VERSION = 3;
    public static final String TABLE_TASKS = "tasks";
    public static final String COLUMN_ID = "id";
    public static final String COLUMN_TITLE = "title";
    public static final String COLUMN_DESCRIPTION = "description";
    public static final String COLUMN_COMPLETED = "completed";

    private final Context context;

    public TaskDbHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
        this.context = context;
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        String createTable = "CREATE TABLE " + TABLE_TASKS + " (" +
                COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COLUMN_TITLE + " TEXT NOT NULL, " +
                COLUMN_DESCRIPTION + " TEXT, " +
                COLUMN_COMPLETED + " INTEGER DEFAULT 0)";
        db.execSQL(createTable);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_TASKS);
        onCreate(db);
    }

    // добавление задачи с проверкой на дубликаты
    public long addTask(String title, String description) {
        if (isTaskExists(title)) {
            Toast.makeText(context, "Задача с таким названием уже существует", Toast.LENGTH_SHORT).show();
            return -1;
        }

        long id = -1;
        SQLiteDatabase db = null;
        try {
            db = getWritableDatabase();
            ContentValues cv = new ContentValues();
            cv.put(COLUMN_TITLE, title);
            cv.put(COLUMN_DESCRIPTION, description);
            cv.put(COLUMN_COMPLETED, 0);
            id = db.insert(TABLE_TASKS, null, cv);
        } catch (Exception e) {
            Toast.makeText(context, "Ошибка при добавлении задачи: " + e.getMessage(), Toast.LENGTH_LONG).show();
            Log.e("DB_ERROR", "Ошибка при добавлении задачи", e);
        } finally {
            if (db != null) db.close();
        }
        return id;
    }

    public List<Task> getAllTasks() {
        List<Task> tasks = new ArrayList<>();
        SQLiteDatabase db = null;
        Cursor cursor = null;

        try {
            db = getReadableDatabase();
            cursor = db.rawQuery("SELECT * FROM " + TABLE_TASKS + " ORDER BY " + COLUMN_ID + " DESC", null);

            if (cursor != null && cursor.moveToFirst()) {
                do {
                    int id = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_ID));
                    String title = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_TITLE));
                    String desc = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_DESCRIPTION));
                    boolean completed = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_COMPLETED)) == 1;
                    tasks.add(new Task(id, title, desc, completed));
                } while (cursor.moveToNext());
            }
        } catch (Exception e) {
            Toast.makeText(context, "Ошибка при загрузке задач: " + e.getMessage(), Toast.LENGTH_LONG).show();
            Log.e("DB_ERROR", "Ошибка при загрузке задач", e);
        } finally {
            if (cursor != null) cursor.close();
            if (db != null) db.close();
        }

        return tasks;
    }

    public void updateTask(Task task) {
        SQLiteDatabase db = null;
        try {
            db = getWritableDatabase();
            ContentValues cv = new ContentValues();
            cv.put(COLUMN_COMPLETED, task.isCompleted() ? 1 : 0);
            db.update(TABLE_TASKS, cv, COLUMN_ID + "=?", new String[]{String.valueOf(task.getId())});
        } catch (Exception e) {
            Toast.makeText(context, "Ошибка при обновлении задачи: " + e.getMessage(), Toast.LENGTH_LONG).show();
            Log.e("DB_ERROR", "Ошибка при обновлении задачи", e);
        } finally {
            if (db != null) db.close();
        }
    }

    // удаление задачи
    public void deleteTask(int id) {
        SQLiteDatabase db = null;
        try {
            db = getWritableDatabase();
            db.delete(TABLE_TASKS, COLUMN_ID + "=?", new String[]{String.valueOf(id)});
        } catch (Exception e) {
            Toast.makeText(context, "Ошибка при удалении задачи: " + e.getMessage(), Toast.LENGTH_LONG).show();
            Log.e("DB_ERROR", "Ошибка при удалении задачи", e);
        } finally {
            if (db != null) db.close();
        }
    }

    // проверка существует задача с таким же названием
    public boolean isTaskExists(String title) {
        boolean exists = false;
        SQLiteDatabase db = null;
        Cursor cursor = null;
        try {
            db = getReadableDatabase();
            cursor = db.query(
                    TABLE_TASKS,
                    new String[]{COLUMN_ID},
                    COLUMN_TITLE + "=?",
                    new String[]{title},
                    null, null, null
            );
            exists = cursor != null && cursor.getCount() > 0;
        } catch (Exception e) {
            Toast.makeText(context, "Ошибка при проверке задачи: " + e.getMessage(), Toast.LENGTH_SHORT).show();
            Log.e("DB_ERROR", "Ошибка при проверке задачи", e);
        } finally {
            if (cursor != null) cursor.close();
            if (db != null) db.close();
        }
        return exists;
    }
}
