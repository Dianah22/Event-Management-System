package com.example.macambule2333603;

import android.database.Cursor;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;
import java.util.List;

public class EventRegistrationActivity extends AppCompatActivity {

    private Spinner spinnerEvents;
    private Button btnRegister;
    private DatabaseHelper dbHelper;
    private List<String> eventNames = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_event_registration);

        dbHelper = new DatabaseHelper(this);
        spinnerEvents = findViewById(R.id.spinnerEvents);
        btnRegister = findViewById(R.id.btnRegister);

        loadFutureEvents();

        btnRegister.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (spinnerEvents.getSelectedItem() != null) {
                    String selectedEvent = spinnerEvents.getSelectedItem().toString();
                    register(selectedEvent);
                } else {
                    Toast.makeText(EventRegistrationActivity.this, "No events available to register", Toast.LENGTH_SHORT).show();
                }
            }
        });
    }

    private void loadFutureEvents() {
        eventNames.clear();
        Cursor cursor = dbHelper.getAllEvents();
        if (cursor != null && cursor.moveToFirst()) {
            do {
                String name = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_EVENT_NAME));
                // Only allow registration for events that are tagged as (Future)
                if (name.contains("(Future)")) {
                    eventNames.add(name);
                }
            } while (cursor.moveToNext());
            cursor.close();
        }

        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, eventNames);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerEvents.setAdapter(adapter);
    }

    private void register(String eventName) {
        if (MainActivity.loggedInUserId == -1) {
            Toast.makeText(this, "Error: User not logged in", Toast.LENGTH_SHORT).show();
            return;
        }

        long result = dbHelper.registerForEvent(MainActivity.loggedInUserId, eventName);

        if (result == -2) {
            Toast.makeText(this, "You are already registered for: " + eventName, Toast.LENGTH_SHORT).show();
        } else if (result != -1) {
            Toast.makeText(this, "Successfully registered for: " + eventName, Toast.LENGTH_LONG).show();
            finish(); // Go back to dashboard to see updated list
        } else {
            Toast.makeText(this, "Registration failed. Database error.", Toast.LENGTH_SHORT).show();
        }
    }
}
