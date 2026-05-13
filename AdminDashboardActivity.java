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

public class AdminDashboardActivity extends AppCompatActivity {

    private GridView gvAdminActions;
    private String[] actions = {"Create Event", "Manage Events", "View Campus Map", "Registered Students"};
    private String[] colors = {"#3F51B5", "#4CAF50", "#9C27B0", "#FF5722"}; // Indigo, Green, Purple, Orange

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_dashboard);

        gvAdminActions = findViewById(R.id.gvAdminActions);
        DashboardAdapter adapter = new DashboardAdapter(this, actions, colors);
        gvAdminActions.setAdapter(adapter);

        gvAdminActions.setOnItemClickListener((parent, view, position, id) -> {
            switch (position) {
                case 0:
                    startActivity(new Intent(AdminDashboardActivity.this, CreateEventActivity.class));
                    break;
                case 1:
                    startActivity(new Intent(AdminDashboardActivity.this, ManageEventsActivity.class));
                    break;
                case 2:
                    startActivity(new Intent(AdminDashboardActivity.this, MapActivity.class));
                    break;
                case 3:
                    startActivity(new Intent(AdminDashboardActivity.this, ViewAllRegistrationsActivity.class));
                    break;
                default:
                    Toast.makeText(AdminDashboardActivity.this, "Action: " + actions[position], Toast.LENGTH_SHORT).show();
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
