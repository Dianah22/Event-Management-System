package com.example.macambule2333603;

import android.database.Cursor;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class EditStudentActivity extends AppCompatActivity {

    private EditText etFirstName, etSurname, etEmail, etStudentId;
    private RadioGroup rgGender;
    private RadioButton rbMale, rbFemale;
    private Button btnUpdate;
    private DatabaseHelper dbHelper;
    private int studentIdToEdit;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_student);

        dbHelper = new DatabaseHelper(this);
        etFirstName = findViewById(R.id.etEditStudentFirstName);
        etSurname = findViewById(R.id.etEditStudentSurname);
        rgGender = findViewById(R.id.rgEditStudentGender);
        rbMale = findViewById(R.id.rbEditMale);
        rbFemale = findViewById(R.id.rbEditFemale);
        etEmail = findViewById(R.id.etEditStudentEmail);
        etStudentId = findViewById(R.id.etEditStudentId);
        btnUpdate = findViewById(R.id.btnUpdateStudentSubmit);

        studentIdToEdit = getIntent().getIntExtra("STUDENT_ID", -1);
        if (studentIdToEdit != -1) {
            loadStudentData();
        }

        btnUpdate.setOnClickListener(v -> updateStudent());
    }

    private void loadStudentData() {
        Cursor cursor = dbHelper.getUserById(studentIdToEdit);
        if (cursor != null && cursor.moveToFirst()) {
            etFirstName.setText(cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_FIRST_NAME)));
            etSurname.setText(cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_SURNAME)));
            etEmail.setText(cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_EMAIL)));
            etStudentId.setText(cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_STUDENT_ID)));
            
            String gender = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_GENDER));
            if ("Male".equals(gender)) rbMale.setChecked(true);
            else if ("Female".equals(gender)) rbFemale.setChecked(true);
            
            cursor.close();
        }
    }

    private void updateStudent() {
        String fName = etFirstName.getText().toString().trim();
        String sName = etSurname.getText().toString().trim();
        String email = etEmail.getText().toString().trim();
        String sId = etStudentId.getText().toString().trim();

        int selectedGenderId = rgGender.getCheckedRadioButtonId();
        String gender = "Other";
        if (selectedGenderId == R.id.rbEditMale) gender = "Male";
        else if (selectedGenderId == R.id.rbEditFemale) gender = "Female";

        if (fName.isEmpty() || sName.isEmpty() || email.isEmpty()) {
            Toast.makeText(this, "Fields cannot be empty", Toast.LENGTH_SHORT).show();
            return;
        }

        if (dbHelper.updateProfile(studentIdToEdit, fName, sName, gender, email, sId)) {
            Toast.makeText(this, "Student updated successfully", Toast.LENGTH_SHORT).show();
            finish();
        } else {
            Toast.makeText(this, "Update failed", Toast.LENGTH_SHORT).show();
        }
    }
}
