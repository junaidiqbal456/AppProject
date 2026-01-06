package com.example.digitaltokensystem;

import androidx.appcompat.app.AppCompatActivity;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import android.content.ContentValues;
import android.database.sqlite.SQLiteDatabase;

public class SignupActivity extends AppCompatActivity {

    private EditText etUsername, etPassword;
    private Button btnRegister;
    private DBHelper db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_signup);

        db = new DBHelper(this);

        etUsername = findViewById(R.id.etUsername);
        etPassword = findViewById(R.id.etPassword);
        btnRegister = findViewById(R.id.btnSignup); // ✅ Correct button

        btnRegister.setOnClickListener(v -> registerUser());
    }

    private void registerUser() {
        String username = etUsername.getText().toString().trim();
        String password = etPassword.getText().toString().trim();

        if (username.isEmpty() || password.isEmpty()) {
            Toast.makeText(this, "Enter all fields", Toast.LENGTH_SHORT).show();
            return;
        }

        SQLiteDatabase database = db.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put("username", username);
        cv.put("password", password);
        cv.put("role", "user");

        long result = database.insert("users", null, cv);
        if (result != -1) {
            Toast.makeText(this, "Registered Successfully! Login now.", Toast.LENGTH_SHORT).show();
            finish(); // Close SignupActivity, go back to Login
        } else {
            Toast.makeText(this, "Username already exists", Toast.LENGTH_SHORT).show();
        }

        database.close();
    }
}
//finishes