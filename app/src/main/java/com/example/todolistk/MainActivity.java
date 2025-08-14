package com.example.todolistk;

import android.graphics.Color;
import android.os.Build;
import android.os.Bundle;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.text.SpannableStringBuilder;
import android.view.View;
import android.view.Window;
import android.view.animation.AlphaAnimation;
import android.widget.CheckBox;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import android.animation.ArgbEvaluator;
import android.animation.ObjectAnimator;
import android.app.AlertDialog;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.InputType;
import android.view.animation.AlphaAnimation;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import org.json.JSONArray;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import android.text.style.ForegroundColorSpan;

public class MainActivity extends AppCompatActivity {

    LinearLayout pendingContainer, completedContainer;
    ImageButton addBtn, trashBtn;
    TextView titleText;

    private Handler handler = new Handler();
    private String text = "To Do ListK";
    private int typingSpeed = 200; // ms per character
    private int pauseBetweenLoops = 1000; // ms pause before restarting

    // Array of soft colors
    private int[] softColors = {
            Color.parseColor("#8B0000"), // dark red
            Color.parseColor("#006400"), // dark green
            Color.parseColor("#483D8B"), // dark slate blue
            Color.parseColor("#8B4513"), // saddle brown
            Color.parseColor("#2F4F4F"), // dark slate gray
            Color.parseColor("#800000"), // maroon
            Color.parseColor("#4B0082"), // indigo
            Color.parseColor("#556B2F"), // dark olive green
            Color.parseColor("#708090"), // slate gray
            Color.parseColor("#5D3FD3"), // calm purple
            Color.parseColor("#6B4226")  // earthy brown
    };

    private int index = 0;
    private SpannableStringBuilder builder = new SpannableStringBuilder();
    private Random random = new Random();

    List<String> pendingTasks = new ArrayList<>();
    List<String> completedTasks = new ArrayList<>();

    SharedPreferences prefs;
    static final String PREFS_NAME = "todo_prefs";
    static final String KEY_PENDING = "pending_list";
    static final String KEY_COMPLETED = "completed_list";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Set status bar color
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            Window window = getWindow();
            window.setStatusBarColor(getResources().getColor(android.R.color.white));
        }


        pendingContainer = findViewById(R.id.pending_task_container);
        completedContainer = findViewById(R.id.completed_task_container);
        addBtn = findViewById(R.id.btn_add);
        trashBtn = findViewById(R.id.btn_trash);
        titleText = findViewById(R.id.title_text);

        prefs = getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);

        // Info icon click
        findViewById(R.id.info_icon).setOnClickListener(v -> {
            startActivity(new Intent(MainActivity.this, InfoActivity.class));
        });

        // Load tasks from preferences
        loadTasks();
        renderTasks();

        // Title animation loop
        startInfiniteTyping();

        // Add button
        addBtn.setOnClickListener(v -> showAddTaskDialog());

        // Trash button
        trashBtn.setOnClickListener(v -> {
            showDeleteTaskDialog();
        });
    }

    private void startInfiniteTyping() {
        index = 0;
        builder.clear();
        handler.postDelayed(typingRunnable, typingSpeed);
    }

    private Runnable typingRunnable = new Runnable() {
        @Override
        public void run() {
            if (index < text.length()) {
                char c = text.charAt(index);
                builder.append(c);

                int color = softColors[random.nextInt(softColors.length)];
                builder.setSpan(new ForegroundColorSpan(color),
                        index, index + 1, 0);

                titleText.setText(builder);
                index++;
                handler.postDelayed(this, typingSpeed);
            } else {
                // Pause before restarting typing
                handler.postDelayed(() -> {
                    builder.clear();
                    titleText.setText("");
                    index = 0;
                    handler.postDelayed(typingRunnable, typingSpeed);
                }, pauseBetweenLoops);
            }
        }
    };

    private void showAddTaskDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Add Task");

        final EditText input = new EditText(this);
        input.setInputType(InputType.TYPE_CLASS_TEXT);
        input.setHint("Enter task name");
        builder.setView(input);

        builder.setPositiveButton("OK", (dialog, which) -> {
            String taskName = input.getText().toString().trim();
            if (!taskName.isEmpty()) {
                pendingTasks.add(taskName);
                saveTasks();
                renderTasks();
            }
        });

        builder.setNegativeButton("Cancel", (dialog, which) -> dialog.dismiss());
        builder.show();
    }

    private void showDeleteTaskDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Delete All Task");

        builder.setMessage("Are you ready to clear the every task from both pending and completed sections ?");

        builder.setPositiveButton("Clear All", (dialog, which) -> {
            pendingTasks.clear();
            completedTasks.clear();
            saveTasks();
            renderTasks();
        });

        builder.setNegativeButton("Cancel", (dialog, which) -> dialog.dismiss());
        builder.show();
    }


    private void renderTasks() {
        pendingContainer.removeAllViews();
        completedContainer.removeAllViews();

        // Render pending
        for (int i = 0; i < pendingTasks.size(); i++) {
            String displayText = (i + 1) + ". " + pendingTasks.get(i);
            LinearLayout taskLayout = new LinearLayout(this);
            taskLayout.setOrientation(LinearLayout.HORIZONTAL);
            taskLayout.setPadding(8, 8, 8, 8);

            CheckBox checkBox = new CheckBox(this);
            TextView taskText = new TextView(this);
            taskText.setText(displayText);
            taskText.setTextSize(16);
            taskText.setTextColor(Color.BLACK);
            taskText.setPadding(16, 0, 0, 0);

            taskLayout.addView(checkBox);
            taskLayout.addView(taskText);
            pendingContainer.addView(taskLayout);

            AlphaAnimation anim = new AlphaAnimation(0.0f, 1.0f);
            anim.setDuration(500);
            taskLayout.startAnimation(anim);

            final int index = i;
            checkBox.setOnCheckedChangeListener((buttonView, isChecked) -> {
                if (isChecked) {
                    String movedTask = pendingTasks.remove(index);
                    completedTasks.add(movedTask);
                    saveTasks();
                    renderTasks();
                }
            });
        }

        // Render completed
        for (int i = 0; i < completedTasks.size(); i++) {
            String displayText = (i + 1) + ". " + completedTasks.get(i) + " ✅";
            TextView taskText = new TextView(this);
            taskText.setText(displayText);
            taskText.setTextSize(16);
            taskText.setTextColor(Color.BLACK);
            taskText.setPadding(16, 8, 0, 8);

            completedContainer.addView(taskText);

            AlphaAnimation anim = new AlphaAnimation(0.0f, 1.0f);
            anim.setDuration(500);
            taskText.startAnimation(anim);
        }
    }

    private void saveTasks() {
        try {
            JSONArray pendingArray = new JSONArray(pendingTasks);
            JSONArray completedArray = new JSONArray(completedTasks);
            prefs.edit()
                    .putString(KEY_PENDING, pendingArray.toString())
                    .putString(KEY_COMPLETED, completedArray.toString())
                    .apply();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void loadTasks() {
        try {
            String pendingJson = prefs.getString(KEY_PENDING, "[]");
            String completedJson = prefs.getString(KEY_COMPLETED, "[]");

            JSONArray pendingArray = new JSONArray(pendingJson);
            JSONArray completedArray = new JSONArray(completedJson);

            pendingTasks.clear();
            completedTasks.clear();

            for (int i = 0; i < pendingArray.length(); i++) {
                pendingTasks.add(pendingArray.getString(i));
            }
            for (int i = 0; i < completedArray.length(); i++) {
                completedTasks.add(completedArray.getString(i));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

}
