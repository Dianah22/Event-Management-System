package com.example.macambule2333603;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class EventMaintenanceActivity extends AppCompatActivity {

    private EditText etEventName, etEventDate, etEventLocation, etEventDescription, etEventVideo, etEventImage;
    private Button btnSaveEvent, btnDeleteEvent;
    private DatabaseHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_event_maintenance);

        dbHelper = new DatabaseHelper(this);
        etEventName = findViewById(R.id.etEventName);
        etEventDate = findViewById(R.id.etEventDate);
        etEventLocation = findViewById(R.id.etEventLocation);
        etEventDescription = findViewById(R.id.etEventDescription);
        etEventVideo = findViewById(R.id.etEventVideo);
        etEventImage = findViewById(R.id.etEventImage);
        btnSaveEvent = findViewById(R.id.btnSaveEvent);
        btnDeleteEvent = findViewById(R.id.btnDeleteEvent);

        btnSaveEvent.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                saveEvent();
            }
        });

        btnDeleteEvent.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Toast.makeText(EventMaintenanceActivity.this, "Delete functionality pending list implementation", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void saveEvent() {
        String name = etEventName.getText().toString();
        String date = etEventDate.getText().toString();
        String location = etEventLocation.getText().toString();
        String desc = etEventDescription.getText().toString();
        String video = etEventVideo.getText().toString();
        String image = etEventImage.getText().toString();

        if (name.isEmpty() || date.isEmpty()) {
            Toast.makeText(this, "Event name and date are required", Toast.LENGTH_SHORT).show();
            return;
        }

        long id = dbHelper.insertEvent(name, date, location, desc, video, image);
        if (id != -1) {
            Toast.makeText(this, "Event saved successfully", Toast.LENGTH_SHORT).show();
            finish();
        } else {
            Toast.makeText(this, "Failed to save event", Toast.LENGTH_SHORT).show();
        }
    }
}
