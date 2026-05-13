package com.example.macambule2333603;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class CreateEventActivity extends AppCompatActivity {

    private EditText etName, etDate, etLocation, etVideo, etImage;
    private Button btnCreate;
    private DatabaseHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_create_event);

        dbHelper = new DatabaseHelper(this);
        etName = findViewById(R.id.etCreateEventName);
        etDate = findViewById(R.id.etCreateEventDate);
        etLocation = findViewById(R.id.etCreateEventLocation);
        etImage = findViewById(R.id.etCreateEventImage);
        etVideo = findViewById(R.id.etCreateEventVideo);
        btnCreate = findViewById(R.id.btnCreateEventSubmit);

        btnCreate.setOnClickListener(v -> createEvent());
    }

    private void createEvent() {
        String name = etName.getText().toString().trim();
        String date = etDate.getText().toString().trim();
        String location = etLocation.getText().toString().trim();
        String image = etImage.getText().toString().trim();
        String video = etVideo.getText().toString().trim();

        if (name.isEmpty() || date.isEmpty() || location.isEmpty()) {
            Toast.makeText(this, "Name, Date and Location are required", Toast.LENGTH_SHORT).show();
            return;
        }

        // We pass an empty string for the description as it was removed from the UI
        long id = dbHelper.insertEvent(name, date, location, "", video, image);

        if (id != -1) {
            Toast.makeText(this, "Event created successfully!", Toast.LENGTH_SHORT).show();
            finish();
        } else {
            Toast.makeText(this, "Failed to create event", Toast.LENGTH_SHORT).show();
        }
    }
}
