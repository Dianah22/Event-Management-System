package com.example.macambule2333603;

import android.database.Cursor;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class ProfileActivity extends AppCompatActivity {

    private EditText etFirstName, etSurname, etEmail, etStudentId;
    private RadioGroup rgGender;
    private RadioButton rbMale, rbFemale, rbOther;
    private Button btnUpdateProfile;
    private DatabaseHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        dbHelper = new DatabaseHelper(this);
        etFirstName = findViewById(R.id.etProfileFirstName);
        etSurname = findViewById(R.id.etProfileSurname);
        rgGender = findViewById(R.id.rgProfileGender);
        rbMale = findViewById(R.id.rbProfileMale);
        rbFemale = findViewById(R.id.rbProfileFemale);
        rbOther = findViewById(R.id.rbProfileOther);
        etEmail = findViewById(R.id.etProfileEmail);
        etStudentId = findViewById(R.id.etProfileStudentId);
        btnUpdateProfile = findViewById(R.id.btnUpdateProfile);

        loadProfileData();

        btnUpdateProfile.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                updateProfile();
            }
        });
    }

    private void loadProfileData() {
        if (MainActivity.loggedInUserId != -1) {
            Cursor cursor = dbHelper.getUserById(MainActivity.loggedInUserId);
            if (cursor != null && cursor.moveToFirst()) {
                etFirstName.setText(cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_FIRST_NAME)));
                etSurname.setText(cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_SURNAME)));
                etEmail.setText(cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_EMAIL)));
                etStudentId.setText(cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_STUDENT_ID)));
                
                String gender = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_GENDER));
                if ("Male".equals(gender)) rbMale.setChecked(true);
                else if ("Female".equals(gender)) rbFemale.setChecked(true);
                else if ("Other".equals(gender)) rbOther.setChecked(true);
                
                cursor.close();
            }
        }
    }

    private void updateProfile() {
        String fName = etFirstName.getText().toString().trim();
        String sName = etSurname.getText().toString().trim();
        String email = etEmail.getText().toString().trim();
        String studentId = etStudentId.getText().toString().trim();

        int selectedGenderId = rgGender.getCheckedRadioButtonId();
        String gender = "Other";
        if (selectedGenderId == R.id.rbProfileMale) gender = "Male";
        else if (selectedGenderId == R.id.rbProfileFemale) gender = "Female";

        if (fName.isEmpty() || sName.isEmpty() || email.isEmpty()) {
            Toast.makeText(this, "Name and Email cannot be empty", Toast.LENGTH_SHORT).show();
            return;
        }

        boolean success = dbHelper.updateProfile(MainActivity.loggedInUserId, fName, sName, gender, email, studentId);
        if (success) {
            Toast.makeText(this, "Profile updated successfully", Toast.LENGTH_SHORT).show();
            // Update session name
            MainActivity.loggedInUserName = fName + " " + sName;
            finish();
        } else {
            Toast.makeText(this, "Update failed", Toast.LENGTH_SHORT).show();
        }
    }
}
