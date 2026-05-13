package com.example.macambule2333603;

import android.content.Context;
import android.database.Cursor;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.Button;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;
import java.util.List;

public class RegisteredEventsActivity extends AppCompatActivity {

    private ListView lvRegisteredEvents;
    private DatabaseHelper dbHelper;
    private List<EventSummary> registeredList;
    private RegisteredEventsAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_registered_events);

        dbHelper = new DatabaseHelper(this);
        lvRegisteredEvents = findViewById(R.id.lvRegisteredEvents);

        loadRegisteredEvents();
    }

    private void loadRegisteredEvents() {
        registeredList = new ArrayList<>();
        Cursor cursor = dbHelper.getRegisteredEvents(MainActivity.loggedInUserId);

        if (cursor != null && cursor.moveToFirst()) {
            do {
                int id = cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_EVENT_ID));
                String name = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_EVENT_NAME));
                String date = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_EVENT_DATE));
                registeredList.add(new EventSummary(id, name, date));
            } while (cursor.moveToNext());
            cursor.close();
        }

        adapter = new RegisteredEventsAdapter(this, registeredList);
        lvRegisteredEvents.setAdapter(adapter);

        if (registeredList.isEmpty()) {
            Toast.makeText(this, "You haven't registered for any events yet.", Toast.LENGTH_SHORT).show();
        }
    }

    private static class EventSummary {
        int id;
        String name;
        String date;

        EventSummary(int id, String name, String date) {
            this.id = id;
            this.name = name;
            this.date = date;
        }
    }

    private class RegisteredEventsAdapter extends BaseAdapter {
        private Context context;
        private List<EventSummary> items;

        RegisteredEventsAdapter(Context context, List<EventSummary> items) {
            this.context = context;
            this.items = items;
        }

        @Override
        public int getCount() { return items.size(); }
        @Override
        public Object getItem(int position) { return items.get(position); }
        @Override
        public long getItemId(int position) { return position; }

        @Override
        public View getView(int position, View convertView, ViewGroup parent) {
            if (convertView == null) {
                convertView = LayoutInflater.from(context).inflate(R.layout.item_registered_event, parent, false);
            }

            TextView tvName = convertView.findViewById(R.id.tvRegEventName);
            TextView tvDate = convertView.findViewById(R.id.tvRegEventDate);
            Button btnWithdraw = convertView.findViewById(R.id.btnWithdraw);

            EventSummary event = items.get(position);
            tvName.setText(event.name);
            tvDate.setText(event.date);

            btnWithdraw.setOnClickListener(v -> {
                // Requirement: Confirmation Dialog
                new AlertDialog.Builder(context)
                        .setTitle("Withdrawal Confirmation")
                        .setMessage("Are you sure you want to withdraw from '" + event.name + "'?")
                        .setPositiveButton("Yes, Withdraw", (dialog, which) -> {
                            if (dbHelper.withdrawFromEvent(MainActivity.loggedInUserId, event.id)) {
                                Toast.makeText(context, "Successfully withdrawn from " + event.name, Toast.LENGTH_SHORT).show();
                                items.remove(position);
                                notifyDataSetChanged();
                            } else {
                                Toast.makeText(context, "Withdrawal failed", Toast.LENGTH_SHORT).show();
                            }
                        })
                        .setNegativeButton("No, Stay", (dialog, which) -> dialog.dismiss())
                        .setIcon(android.R.drawable.ic_dialog_alert)
                        .show();
            });

            return convertView;
        }
    }
}
