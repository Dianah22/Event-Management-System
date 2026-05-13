package com.example.macambule2333603;

import android.database.Cursor;
import android.net.Uri;
import android.os.Bundle;
import android.widget.ImageView;
import android.widget.MediaController;
import android.widget.TextView;
import android.widget.VideoView;

import androidx.appcompat.app.AppCompatActivity;

public class EventDetailsActivity extends AppCompatActivity {

    private TextView tvName, tvDate, tvLocation, tvDescription;
    private ImageView ivEventImage;
    private VideoView vvEventVideo;
    private DatabaseHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_event_details);

        dbHelper = new DatabaseHelper(this);
        tvName = findViewById(R.id.tvDetailName);
        tvDate = findViewById(R.id.tvDetailDate);
        tvLocation = findViewById(R.id.tvDetailLocation);
        tvDescription = findViewById(R.id.tvDetailDescription);
        ivEventImage = findViewById(R.id.ivEventImage);
        vvEventVideo = findViewById(R.id.vvEventVideo);

        // This helps the video surface appear on top of other layout layers
        vvEventVideo.setZOrderMediaOverlay(true);

        int eventId = getIntent().getIntExtra("EVENT_ID", -1);
        if (eventId != -1) {
            loadEventDetails(eventId);
        }
    }

    private void loadEventDetails(int id) {
        Cursor cursor = dbHelper.getEventById(id);
        if (cursor != null && cursor.moveToFirst()) {
            String name = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_EVENT_NAME));
            String date = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_EVENT_DATE));
            String location = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_EVENT_LOCATION));
            String desc = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_EVENT_DESCRIPTION));
            String videoName = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_EVENT_VIDEO));
            String imageName = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_EVENT_IMAGE));

            tvName.setText(name);
            tvDate.setText("Date: " + date);
            tvLocation.setText("Location: " + location);
            tvDescription.setText(desc);

            // Load Image from drawable
            if (imageName != null && !imageName.isEmpty()) {
                int imgResId = getResources().getIdentifier(imageName, "drawable", getPackageName());
                if (imgResId != 0) {
                    ivEventImage.setImageResource(imgResId);
                }
            }

            // Load Video from raw
            if (videoName != null && !videoName.isEmpty()) {
                int vidResId = getResources().getIdentifier(videoName, "raw", getPackageName());
                if (vidResId != 0) {
                    Uri videoUri = Uri.parse("android.resource://" + getPackageName() + "/" + vidResId);
                    
                    // Setup MediaController
                    MediaController mediaController = new MediaController(this);
                    mediaController.setAnchorView(vvEventVideo);
                    vvEventVideo.setMediaController(mediaController);
                    
                    vvEventVideo.setVideoURI(videoUri);
                    
                    // Critical for visual playback: wait for the video to be ready
                    vvEventVideo.setOnPreparedListener(mp -> {
                        // Sometimes seeking to 1ms helps trigger the visual frame
                        mp.seekTo(1);
                        vvEventVideo.start();
                    });
                    
                    vvEventVideo.requestFocus();
                }
            }
            cursor.close();
        }
    }
}
