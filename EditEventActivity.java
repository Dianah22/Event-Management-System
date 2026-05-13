package com.example.macambule2333603;

import android.database.Cursor;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class EditEventActivity extends AppCompatActivity {

    private EditText etName, etDate, etLocation;
    private Button btnUpdate, btnDelete;
    private DatabaseHelper dbHelper;
    private int eventId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_event);

        dbHelper = new DatabaseHelper(this);
        etName = findViewById(R.id.etEditEventName);
        etDate = findViewById(R.id.etEditEventDate);
        etLocation = findViewById(R.id.etEditEventLocation);
        btnUpdate = findViewById(R.id.btnUpdateEvent);
        btnDelete = findViewById(R.id.btnDeleteEventSubmit);

        eventId = getIntent().getIntExtra("EVENT_ID", -1);
        if (eventId != -1) {
            loadEventData();
        }

        btnUpdate.setOnClickListener(v -> updateEvent());
        btnDelete.setOnClickListener(v -> deleteEvent());
    }

    private void loadEventData() {
        Cursor cursor = dbHelper.getEventById(eventId);
        if (cursor != null && cursor.moveToFirst()) {
            etName.setText(cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_EVENT_NAME)));
            etDate.setText(cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_EVENT_DATE)));
            etLocation.setText(cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_EVENT_LOCATION)));
            cursor.close();
        }
    }

    private void updateEvent() {
        String name = etName.getText().toString().trim();
        String date = etDate.getText().toString().trim();
        String location = etLocation.getText().toString().trim();

        if (name.isEmpty() || date.isEmpty() || location.isEmpty()) {
            Toast.makeText(this, "All fields are required", Toast.LENGTH_SHORT).show();
            return;
        }

        if (dbHelper.updateEvent(eventId, name, date, location)) {
            Toast.makeText(this, "Event updated successfully", Toast.LENGTH_SHORT).show();
            finish();
        } else {
            Toast.makeText(this, "Update failed", Toast.LENGTH_SHORT).show();
        }
    }

    private void deleteEvent() {
        if (dbHelper.deleteEvent(eventId)) {
            Toast.makeText(this, "Event deleted successfully", Toast.LENGTH_SHORT).show();
            finish();
        } else {
            Toast.makeText(this, "Delete failed", Toast.LENGTH_SHORT).show();
        }
    }
}
