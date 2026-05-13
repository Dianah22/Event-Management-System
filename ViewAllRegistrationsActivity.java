package com.example.macambule2333603;

import android.database.Cursor;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;
import java.util.List;

public class ViewAllRegistrationsActivity extends AppCompatActivity {

    private ListView lvAllRegistrations;
    private DatabaseHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_view_all_registrations);

        dbHelper = new DatabaseHelper(this);
        lvAllRegistrations = findViewById(R.id.lvAllRegistrations);

        loadAllRegistrations();
    }
                                                        
    private void loadAllRegistrations() {
        List<String> registrations = new ArrayList<>();
        // Query to get User names and the Events they registered for
        String query = "SELECT u." + DatabaseHelper.COL_FIRST_NAME + ", u." + DatabaseHelper.COL_SURNAME + 
                       ", e." + DatabaseHelper.COL_EVENT_NAME + 
                       " FROM " + DatabaseHelper.TABLE_USERS + " u " +
                       " INNER JOIN " + DatabaseHelper.TABLE_REGISTRATIONS + " r ON u." + DatabaseHelper.COL_USER_ID + " = r." + DatabaseHelper.COL_REG_USER_ID +
                       " INNER JOIN " + DatabaseHelper.TABLE_EVENTS + " e ON e." + DatabaseHelper.COL_EVENT_ID + " = r." + DatabaseHelper.COL_REG_EVENT_ID;
        
        // FIXED: Changed 'registrations' (the list) to 'query' (the SQL string)
        Cursor cursor = dbHelper.getReadableDatabase().rawQuery(query, null);

        if (cursor != null && cursor.moveToFirst()) {
            do {
                String name = cursor.getString(0) + " " + cursor.getString(1);
                String event = cursor.getString(2);
                registrations.add("Student: " + name + "\nRegistered for: " + event);
            } while (cursor.moveToNext());
            cursor.close();
        }

        if (registrations.isEmpty()) {
            Toast.makeText(this, "No registrations found.", Toast.LENGTH_SHORT).show();
        }

        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, registrations);
        lvAllRegistrations.setAdapter(adapter);
    }
}
