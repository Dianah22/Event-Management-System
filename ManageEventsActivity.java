package com.example.macambule2333603;

import android.content.Context;
import android.content.Intent;
import android.database.Cursor;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.Button;
import android.widget.GridView;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;
import java.util.List;

public class ManageEventsActivity extends AppCompatActivity {

    private GridView gvManageEvents;
    private Button btnViewVideos;
    private DatabaseHelper dbHelper;
    private List<EventModel> eventList;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_manage_events);

        dbHelper = new DatabaseHelper(this);
        gvManageEvents = findViewById(R.id.gvManageEvents);
        btnViewVideos = findViewById(R.id.btnViewVideos);

        btnViewVideos.setOnClickListener(v -> {
            startActivity(new Intent(ManageEventsActivity.this, SearchEventsActivity.class));
        });

        loadEvents();
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadEvents();
    }

    private void loadEvents() {
        eventList = new ArrayList<>();
        Cursor cursor = dbHelper.getAllEvents();
        if (cursor != null && cursor.moveToFirst()) {
            do {
                int id = cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_EVENT_ID));
                String name = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_EVENT_NAME));
                String imageName = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_EVENT_IMAGE));
                eventList.add(new EventModel(id, name, imageName));
            } while (cursor.moveToNext());
            cursor.close();
        }

        EventManageAdapter adapter = new EventManageAdapter(this, eventList);
        gvManageEvents.setAdapter(adapter);

        gvManageEvents.setOnItemClickListener((parent, view, position, id) -> {
            Intent intent = new Intent(ManageEventsActivity.this, EditEventActivity.class);
            intent.putExtra("EVENT_ID", eventList.get(position).getId());
            startActivity(intent);
        });
    }

    private static class EventModel {
        private int id;
        private String name;
        private String imageName;

        public EventModel(int id, String name, String imageName) {
            this.id = id;
            this.name = name;
            this.imageName = imageName;
        }
        public int getId() { return id; }
        public String getName() { return name; }
        public String getImageName() { return imageName; }
    }

    private class EventManageAdapter extends BaseAdapter {
        private Context context;
        private List<EventModel> events;

        public EventManageAdapter(Context context, List<EventModel> events) {
            this.context = context;
            this.events = events;
        }

        @Override
        public int getCount() { return events.size(); }
        @Override
        public Object getItem(int position) { return events.get(position); }
        @Override
        public long getItemId(int position) { return position; }

        @Override
        public View getView(int position, View convertView, ViewGroup parent) {
            if (convertView == null) {
                convertView = LayoutInflater.from(context).inflate(R.layout.item_event_grid, parent, false);
            }

            ImageView ivImage = convertView.findViewById(R.id.ivGridImage);
            TextView tvName = convertView.findViewById(R.id.tvGridName);

            EventModel currentEvent = events.get(position);
            tvName.setText(currentEvent.getName());

            if (currentEvent.getImageName() != null && !currentEvent.getImageName().isEmpty()) {
                int resId = context.getResources().getIdentifier(currentEvent.getImageName(), "drawable", context.getPackageName());
                if (resId != 0) {
                    ivImage.setImageResource(resId);
                } else {
                    ivImage.setImageResource(android.R.drawable.ic_menu_gallery);
                }
            }

            return convertView;
        }
    }
}
