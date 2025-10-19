package com.example.to_dolistappv5;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.ItemTouchHelper;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.Set;

public class MainActivity extends AppCompatActivity implements TaskAdapter.OnTaskCheckedChangeListener {

    private EditText editTextTask;
    private Button buttonAdd;
    private RecyclerView recyclerViewTasks;
    private ArrayList<Task> taskList;
    private TaskAdapter adapter;
    private SharedPreferences sharedPreferences;
    private static final String PREFS_NAME = "tasks_prefs";
    private static final String TASKS_KEY = "tasks";
    private static final String CHECKED_TASKS_KEY = "checked_tasks";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        editTextTask = findViewById(R.id.editTextTask);
        buttonAdd = findViewById(R.id.buttonAdd);
        recyclerViewTasks = findViewById(R.id.recyclerViewTasks);

        taskList = new ArrayList<>();
        adapter = new TaskAdapter(taskList, this);

        recyclerViewTasks.setLayoutManager(new LinearLayoutManager(this));
        recyclerViewTasks.setAdapter(adapter);

        loadTasks();

        buttonAdd.setOnClickListener(v -> {
            String taskText = editTextTask.getText().toString().trim();
            if (!taskText.isEmpty()) {
                taskList.add(new Task(taskText, false));
                adapter.notifyItemInserted(taskList.size() - 1);
                editTextTask.setText("");
                saveTasks();
            }
        });

        ItemTouchHelper.SimpleCallback simpleCallback = new ItemTouchHelper.SimpleCallback(0, ItemTouchHelper.RIGHT) {
            @Override
            public boolean onMove(@NonNull RecyclerView recyclerView, @NonNull RecyclerView.ViewHolder viewHolder, @NonNull RecyclerView.ViewHolder target) {
                return false;
            }

            @Override
            public void onSwiped(@NonNull RecyclerView.ViewHolder viewHolder, int direction) {
                int position = viewHolder.getAdapterPosition();
                taskList.remove(position);
                adapter.notifyItemRemoved(position);
                saveTasks();
                Toast.makeText(MainActivity.this, "Task deleted", Toast.LENGTH_SHORT).show();
            }
        };

        new ItemTouchHelper(simpleCallback).attachToRecyclerView(recyclerViewTasks);
    }

    @Override
    public void onTaskCheckedChanged(int position, boolean isChecked) {
        if (position >= 0 && position < taskList.size()) {
            taskList.get(position).setChecked(isChecked);
            if (isChecked) {
                Toast.makeText(MainActivity.this, "Hooray!", Toast.LENGTH_SHORT).show();
            }
            saveTasks();
        }
    }

    private void loadTasks() {
        sharedPreferences = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        Set<String> savedTasks = sharedPreferences.getStringSet(TASKS_KEY, new HashSet<>());
        Set<String> checkedTasks = sharedPreferences.getStringSet(CHECKED_TASKS_KEY, new HashSet<>());
        for (String taskText : savedTasks) {
            taskList.add(new Task(taskText, checkedTasks.contains(taskText)));
        }
        adapter.notifyDataSetChanged();
    }

    private void saveTasks() {
        sharedPreferences = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        SharedPreferences.Editor editor = sharedPreferences.edit();
        Set<String> savedTasks = new HashSet<>();
        Set<String> checkedTasks = new HashSet<>();
        for (Task task : taskList) {
            savedTasks.add(task.getText());
            if (task.isChecked()) {
                checkedTasks.add(task.getText());
            }
        }
        editor.putStringSet(TASKS_KEY, savedTasks);
        editor.putStringSet(CHECKED_TASKS_KEY, checkedTasks);
        editor.apply();
    }
}
