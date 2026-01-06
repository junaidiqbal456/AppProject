package com.example.digitaltokensystem;

import androidx.appcompat.app.AppCompatActivity;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

public class MainActivity extends AppCompatActivity {

    private DBHelper db;
    private EditText etPatientName, etCNIC, etDisease;
    private Button btnGetToken, btnAdmin, btnViewQueue;
    private TextView tvTokenNo;

    private ArrayList<String> tokenHistory;
    private Handler handler;
    private Runnable checkTokenRunnable;
    private static final int CHECK_INTERVAL = 5000; // Check every 5 seconds

    // Starting token number
    private int lastTokenNumber = 1999; // will increment to 2000 first

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Initialize database
        db = new DBHelper(this);

        // Initialize views
        etPatientName = findViewById(R.id.etPatientName);
        etCNIC = findViewById(R.id.etCNIC);
        etDisease = findViewById(R.id.etDisease);

        btnGetToken = findViewById(R.id.btnGetToken);
        tvTokenNo = findViewById(R.id.tvTokenNo);
        btnAdmin = findViewById(R.id.btnAdmin);
        btnViewQueue = findViewById(R.id.btnViewQueue);

        // Initialize token history
        tokenHistory = new ArrayList<>();

        // Load last token from database to continue increment
        loadLastTokenNumber();

        // Generate token
        btnGetToken.setOnClickListener(v -> generateToken());

        // Open AdminActivity
        btnAdmin.setOnClickListener(v -> startActivity(new Intent(MainActivity.this, AdminActivity.class)));

        // Open QueueActivity
        btnViewQueue.setOnClickListener(v -> startActivity(new Intent(MainActivity.this, QueueActivity.class)));

        // Handler to check token status periodically
        handler = new Handler();
        checkTokenRunnable = new Runnable() {
            @Override
            public void run() {
                checkTokenStatus();
                handler.postDelayed(this, CHECK_INTERVAL);
            }
        };
        handler.post(checkTokenRunnable);
    }

    private void loadLastTokenNumber() {
        // Get the last inserted token number from DB to continue increment
        SQLiteDatabase database = db.getReadableDatabase();
        Cursor cursor = database.rawQuery(
                "SELECT tokenNo FROM " + DBHelper.TABLE_TOKENS + " ORDER BY id DESC LIMIT 1",
                null
        );
        if (cursor.moveToFirst()) {
            String lastToken = cursor.getString(0); // e.g., "DT-2003"
            try {
                lastTokenNumber = Integer.parseInt(lastToken.replace("DT-", ""));
            } catch (NumberFormatException e) {
                lastTokenNumber = 1999; // default if parsing fails
            }
        }
        cursor.close();
        database.close();
    }

    private void generateToken() {
        String name = etPatientName.getText().toString().trim();
        String cnic = etCNIC.getText().toString().trim();
        String disease = etDisease.getText().toString().trim();

        if (name.isEmpty()) {
            etPatientName.setError("Please enter your name");
            etPatientName.requestFocus();
            return;
        }

        // Incremental token number starting from 2000
        lastTokenNumber++;
        String token = "DT-" + lastTokenNumber;

        // Current time
        String time = new SimpleDateFormat("hh:mm a").format(new Date());

        // Insert token into database
        boolean inserted = db.insertToken(token, name, "waiting", time);

        if (inserted) {
            tvTokenNo.setText("Your Token: " + token);
            Toast.makeText(this, "Token Generated Successfully!", Toast.LENGTH_SHORT).show();

            tokenHistory.add(token);

            // Clear all input fields
            etPatientName.setText("");
            etCNIC.setText("");
            etDisease.setText("");
        } else {
            tvTokenNo.setText("Error! Try again.");
            Toast.makeText(this, "Failed to generate token.", Toast.LENGTH_SHORT).show();
        }
    }

    // Periodically check if the user's token is called
    private void checkTokenStatus() {
        if (tokenHistory.isEmpty()) return;

        SQLiteDatabase database = db.getReadableDatabase();
        for (String token : tokenHistory) {
            Cursor cursor = database.rawQuery(
                    "SELECT status FROM " + DBHelper.TABLE_TOKENS +
                            " WHERE tokenNo=?",
                    new String[]{token}
            );

            if (cursor.moveToFirst()) {
                String status = cursor.getString(0);
                if ("called".equals(status)) {
                    Toast.makeText(this, "Your token " + token + " is now being called!", Toast.LENGTH_LONG).show();

                    // Remove from tokenHistory to avoid repeated notification
                    tokenHistory.remove(token);
                    cursor.close();
                    break; // Avoid ConcurrentModificationException
                }
            }
            cursor.close();
        }
        database.close();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        handler.removeCallbacks(checkTokenRunnable);
    }
}
