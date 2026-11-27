
package com.mystudyspace.app;

import android.app.Activity;
import android.app.AlertDialog;
import android.os.Bundle;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.View;
import android.widget.*;
import java.util.ArrayList;
import org.json.JSONArray;
import org.json.JSONObject;

public class MainActivity extends Activity {

    LinearLayout layout;
    SharedPreferences prefs;
    ArrayList<String> notes = new ArrayList<>();

    int pink = Color.rgb(255, 225, 237);
    int purple = Color.rgb(238, 230, 255);
    int dark = Color.rgb(75, 55, 95);

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        prefs = getSharedPreferences("StudySpace", MODE_PRIVATE);
        loadNotes();
        home();
    }

    GradientDrawable shape(int color) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(color);
        d.setCornerRadius(28);
        return d;
    }

    TextView text(String value, int size) {
        TextView t = new TextView(this);
        t.setText(value);
        t.setTextSize(size);
        t.setTextColor(dark);
        t.setPadding(16, 12, 16, 12);
        return t;
    }

    Button button(String value, int color) {
        Button b = new Button(this);
        b.setText(value);
        b.setTextColor(dark);
        b.setTextSize(15);
        b.setAllCaps(false);
        b.setBackground(shape(color));
        return b;
    }

    void home() {
        ScrollView scroll = new ScrollView(this);
        layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(20, 25, 20, 25);
        layout.setBackgroundColor(Color.rgb(255, 247, 251));

        TextView title = text("My Study Space 🌷", 28);
        title.setTypeface(null, Typeface.BOLD);
        layout.addView(title);

        layout.addView(text("Your little corner for learning ✨", 16));

        addButton("📝 My Notes", pink, this::showNotes);
        addButton("📅 Attendance Tracker", purple,
                () -> message("Attendance Tracker"));
        addButton("⏳ Exam Countdown", pink,
                () -> message("Exam Countdown"));
        addButton("✅ To-do List", purple,
                () -> message("To-do List"));
        addButton("🍅 Pomodoro Timer", pink,
                () -> message("Pomodoro Timer"));
        addButton("📊 Marks & Grades", purple,
                () -> message("Marks & Grades"));
        addButton("🔔 Daily Reminders", pink,
                () -> message("Daily Reminders"));

        layout.addView(text("Believe in yourself. You can do it! 💜", 17));

        scroll.addView(layout);
        setContentView(scroll);
    }

    void addButton(String name, int color, Runnable action) {
        Button b = button(name, color);
        LinearLayout.LayoutParams p =
                new LinearLayout.LayoutParams(-1, -2);
        p.setMargins(0, 10, 0, 10);
        layout.addView(b, p);
        b.setOnClickListener(v -> action.run());
    }

    void message(String feature) {
        new AlertDialog.Builder(this)
                .setTitle(feature)
                .setMessage("This feature will be added in the next update. 💜")
                .setPositiveButton("OK", null)
                .show();
    }

    void showNotes() {
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(20, 15, 20, 15);
        box.setBackground(shape(purple));

        TextView heading = text("📝 My Notes", 24);
        heading.setTypeface(null, Typeface.BOLD);
        box.addView(heading);

        Button add = button("+ Create New Note", pink);
        box.addView(add);
        add.setOnClickListener(v -> createNote());

        for (int i = 0; i < notes.size(); i++) {
            final int index = i;
            TextView item = text(notes.get(i), 16);
            item.setBackground(shape(Color.WHITE));
            LinearLayout.LayoutParams p =
                    new LinearLayout.LayoutParams(-1, -2);
            p.setMargins(0, 8, 0, 8);
            box.addView(item, p);

            item.setOnClickListener(v -> new AlertDialog.Builder(this)
                    .setTitle("Your Note")
                    .setMessage(notes.get(index))
                    .setPositiveButton("Close", null)
                    .setNegativeButton("Delete", (d, w) -> {
                        notes.remove(index);
                        saveNotes();
                        showNotes();
                    }).show());
        }

        new AlertDialog.Builder(this)
                .setTitle("My Study Notes")
                .setView(box)
                .setPositiveButton("Done", (d, w) -> home())
                .show();
    }

    void createNote() {
        LinearLayout fields = new LinearLayout(this);
        fields.setOrientation(LinearLayout.VERTICAL);

        EditText subject = new EditText(this);
        subject.setHint("Subject name");
        fields.addView(subject);

        EditText content = new EditText(this);
        content.setHint("Write your notes here...");
        content.setMinLines(5);
        content.setGravity(Gravity.TOP);
        fields.addView(content);

        new AlertDialog.Builder(this)
                .setTitle("Create a Note 🌸")
                .setView(fields)
                .setNegativeButton("Cancel", null)
                .setPositiveButton("Save", (d, w) -> {
                    String s = subject.getText().toString().trim();
                    String c = content.getText().toString().trim();

                    if (!s.isEmpty() && !c.isEmpty()) {
                        notes.add(s + "\n" + c);
                        saveNotes();
                    }
                    showNotes();
                }).show();
    }

    void saveNotes() {
        JSONArray array = new JSONArray();
        for (String note : notes) {
            array.put(note);
        }
        prefs.edit().putString("notes", array.toString()).apply();
    }

    void loadNotes() {
        notes.clear();
        String saved = prefs.getString("notes", "[]");
        try {
            JSONArray array = new JSONArray(saved);
            for (int i = 0; i < array.length(); i++) {
                notes.add(array.getString(i));
            }
        } catch (Exception ignored) {
        }
    }
}
