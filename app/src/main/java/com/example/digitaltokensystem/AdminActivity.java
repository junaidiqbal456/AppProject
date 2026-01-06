package com.example.digitaltokensystem;

import androidx.appcompat.app.AppCompatActivity;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.content.Intent;
import android.widget.Toast;

public class AdminActivity extends AppCompatActivity {
    DBHelper db;
    Button btnNextToken, btnBack;
    TextView tvCurrentToken;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin);

        // Initialize DB
        db = new DBHelper(this);

        // Initialize Views
        btnNextToken = findViewById(R.id.btnNextToken);
        btnBack = findViewById(R.id.btnBack);
        tvCurrentToken = findViewById(R.id.tvCurrentToken);

        // Next Patient Button
        btnNextToken.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                callNextPatient();
            }
        });

        // Back Button to MainActivity
        btnBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                startActivity(new Intent(AdminActivity.this, MainActivity.class));
                finish(); // closes AdminActivity
            }
        });
    }

    private void callNextPatient() {
        SQLiteDatabase database = db.getWritableDatabase();

        Cursor cursor = database.rawQuery(
                "SELECT id, tokenNo, patientName FROM tokens WHERE status='waiting' ORDER BY id LIMIT 1",
                null
        );

        if(cursor.moveToFirst()){
            int id = cursor.getInt(0);
            String token = cursor.getString(1);
            String name = cursor.getString(2);

            // Safe update using parameterized query
            database.execSQL("UPDATE tokens SET status='called' WHERE id=?", new Object[]{id});

            tvCurrentToken.setText("Calling Token: " + token + " (" + name + ")");
        } else {
            tvCurrentToken.setText("No patients in queue");
            Toast.makeText(this, "No patients in queue", Toast.LENGTH_SHORT).show();
        }

        cursor.close();
        database.close();
    }
}
