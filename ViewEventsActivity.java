package com.example.macambule2333603;

import android.content.Context;
import android.content.Intent;
import android.database.Cursor;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.GridView;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;
import java.util.List;

public class ViewEventsActivity extends AppCompatActivity {

    private GridView gvEvents;
    private DatabaseHelper dbHelper;
    private List<EventModel> eventList;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_view_events);

        dbHelper = new DatabaseHelper(this);
        gvEvents = findViewById(R.id.gvEvents);
        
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

        EventGridAdapter adapter = new EventGridAdapter(this, eventList);
        gvEvents.setAdapter(adapter);

        gvEvents.setOnItemClickListener((parent, view, position, id) -> {
            Intent intent = new Intent(ViewEventsActivity.this, EventDetailsActivity.class);
            intent.putExtra("EVENT_ID", eventList.get(position).getId());
            startActivity(intent);
        });
    }

    // Inner class for the model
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

    // Custom Adapter for GridView
    private class EventGridAdapter extends BaseAdapter {
        private Context context;
        private List<EventModel> events;

        public EventGridAdapter(Context context, List<EventModel> events) {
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
