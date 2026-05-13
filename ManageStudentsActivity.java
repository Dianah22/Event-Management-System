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
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;
import java.util.List;

public class ManageStudentsActivity extends AppCompatActivity {

    private ListView lvManageStudents;
    private DatabaseHelper dbHelper;
    private List<StudentSummary> studentList;
    private StudentManageAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_manage_students);

        dbHelper = new DatabaseHelper(this);
        lvManageStudents = findViewById(R.id.lvManageStudents);

        loadStudents();
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadStudents();
    }

    private void loadStudents() {
        studentList = new ArrayList<>();
        Cursor cursor = dbHelper.getAllStudents();

        if (cursor != null && cursor.moveToFirst()) {
            do {
                int id = cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_USER_ID));
                String fName = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_FIRST_NAME));
                String sName = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_SURNAME));
                String email = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_EMAIL));
                studentList.add(new StudentSummary(id, fName + " " + sName, email));
            } while (cursor.moveToNext());
            cursor.close();
        }

        adapter = new StudentManageAdapter(this, studentList);
        lvManageStudents.setAdapter(adapter);
    }

    private static class StudentSummary {
        int id;
        String name;
        String email;

        StudentSummary(int id, String name, String email) {
            this.id = id;
            this.name = name;
            this.email = email;
        }
    }

    private class StudentManageAdapter extends BaseAdapter {
        private Context context;
        private List<StudentSummary> items;

        StudentManageAdapter(Context context, List<StudentSummary> items) {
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
                convertView = LayoutInflater.from(context).inflate(R.layout.item_student_manage, parent, false);
            }

            TextView tvName = convertView.findViewById(R.id.tvStudentName);
            TextView tvEmail = convertView.findViewById(R.id.tvStudentEmail);
            Button btnEdit = convertView.findViewById(R.id.btnEditStudent);
            Button btnDelete = convertView.findViewById(R.id.btnDeleteStudent);

            StudentSummary student = items.get(position);
            tvName.setText(student.name);
            tvEmail.setText(student.email);

            btnEdit.setOnClickListener(v -> {
                Intent intent = new Intent(ManageStudentsActivity.this, EditStudentActivity.class);
                intent.putExtra("STUDENT_ID", student.id);
                startActivity(intent);
            });

            btnDelete.setOnClickListener(v -> {
                new AlertDialog.Builder(context)
                        .setTitle("Delete Student")
                        .setMessage("Are you sure you want to delete student '" + student.name + "'?")
                        .setPositiveButton("Delete", (dialog, which) -> {
                            if (dbHelper.deleteUser(student.id)) {
                                Toast.makeText(context, "Student deleted", Toast.LENGTH_SHORT).show();
                                items.remove(position);
                                notifyDataSetChanged();
                            }
                        })
                        .setNegativeButton("Cancel", null)
                        .show();
            });

            return convertView;
        }
    }
}
