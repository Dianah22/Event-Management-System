package com.example.macambule2333603;

import android.content.Intent;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    private EditText etEmail, etPassword;
    private RadioGroup rgRole;
    private Button btnLogin;
    private TextView tvRegisterLink;
    private DatabaseHelper dbHelper;

    public static int loggedInUserId = -1;
    public static String loggedInUserName = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        dbHelper = new DatabaseHelper(this);
        // Force the database to open so it appears in the App Inspector immediately
        try {
            SQLiteDatabase db = dbHelper.getWritableDatabase();
        } catch (Exception e) {
            e.printStackTrace();
        }

        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        rgRole = findViewById(R.id.rgRole);
        btnLogin = findViewById(R.id.btnLogin);
        tvRegisterLink = findViewById(R.id.tvRegisterLink);

        btnLogin.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                login();
            }
        });

        tvRegisterLink.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(MainActivity.this, RegisterActivity.class);
                startActivity(intent);
            }
        });
    }

    private void login() {
        String email = etEmail.getText().toString().trim();
        String password = etPassword.getText().toString().trim();
        int selectedRoleId = rgRole.getCheckedRadioButtonId();

        if (email.isEmpty() || password.isEmpty()) {
            Toast.makeText(this, "Please enter email and password", Toast.LENGTH_SHORT).show();
            return;
        }

        String role = (selectedRoleId == R.id.rbAdmin) ? "Administrator" : "Student";

        Cursor cursor = dbHelper.loginUser(email, password, role);
        if (cursor != null && cursor.moveToFirst()) {
            loggedInUserId = cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_USER_ID));
            loggedInUserName = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_FIRST_NAME)) + " " + 
                              cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_SURNAME));
            
            Intent intent;
            if (role.equals("Administrator")) {
                intent = new Intent(MainActivity.this, AdminDashboardActivity.class);
            } else {
                intent = new Intent(MainActivity.this, StudentDashboardActivity.class);
            }
            startActivity(intent);
            cursor.close();
        } else {
            Toast.makeText(this, "Invalid credentials or role. Please register first.", Toast.LENGTH_SHORT).show();
        }
    }
}
