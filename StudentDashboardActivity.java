package com.example.macambule2333603;

import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.GridView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

public class StudentDashboardActivity extends AppCompatActivity {

    private GridView gvStudentActions;
    private TextView tvHeader;
    private String[] actions = {"Register for Event", "View Registered Events", "View Events", "Search Events", "My Profile", "Campus Map"};
    private String[] colors = {"#E91E63", "#FF5722", "#FF9800", "#4CAF50", "#2196F3", "#9C27B0"};

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_student_dashboard);

        tvHeader = findViewById(R.id.tvStudentDashboardHeader);
        gvStudentActions = findViewById(R.id.gvStudentActions);

        // Set personalized welcome message
        if (MainActivity.loggedInUserName != null && !MainActivity.loggedInUserName.isEmpty()) {
            tvHeader.setText("Welcome to " + MainActivity.loggedInUserName + "'s Dashboard");
        }

        DashboardAdapter adapter = new DashboardAdapter(this, actions, colors);
        gvStudentActions.setAdapter(adapter);

        gvStudentActions.setOnItemClickListener((parent, view, position, id) -> {
            switch (position) {
                case 0:
                    startActivity(new Intent(StudentDashboardActivity.this, EventRegistrationActivity.class));
                    break;
                case 1:
                    startActivity(new Intent(StudentDashboardActivity.this, RegisteredEventsActivity.class));
                    break;
                case 2:
                    startActivity(new Intent(StudentDashboardActivity.this, ViewEventsActivity.class));
                    break;
                case 3:
                    startActivity(new Intent(StudentDashboardActivity.this, SearchEventsActivity.class));
                    break;
                case 4:
                    startActivity(new Intent(StudentDashboardActivity.this, ProfileActivity.class));
                    break;
                case 5:
                    startActivity(new Intent(StudentDashboardActivity.this, MapActivity.class));
                    break;
                default:
                    Toast.makeText(StudentDashboardActivity.this, "Action: " + actions[position], Toast.LENGTH_SHORT).show();
            }
        });
    }

    private class DashboardAdapter extends BaseAdapter {
        private Context context;
        private String[] items;
        private String[] colors;

        public DashboardAdapter(Context context, String[] items, String[] colors) {
            this.context = context;
            this.items = items;
            this.colors = colors;
        }

        @Override
        public int getCount() { return items.length; }
        @Override
        public Object getItem(int position) { return items[position]; }
        @Override
        public long getItemId(int position) { return position; }

        @Override
        public View getView(int position, View convertView, ViewGroup parent) {
            if (convertView == null) {
                convertView = LayoutInflater.from(context).inflate(R.layout.item_dashboard_button, parent, false);
            }

            LinearLayout layout = convertView.findViewById(R.id.llDashboardBackground);
            TextView textView = convertView.findViewById(R.id.tvDashboardText);

            textView.setText(items[position]);
            layout.setBackgroundColor(Color.parseColor(colors[position]));

            return convertView;
        }
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        MenuInflater inflater = getMenuInflater();
        inflater.inflate(R.menu.main_menu, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if (item.getItemId() == R.id.menu_logout) {
            finish();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}
