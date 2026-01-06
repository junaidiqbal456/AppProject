package com.example.digitaltokensystem; // Must match your app package

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import android.os.Bundle;
import android.widget.Button;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import java.util.ArrayList;

public class QueueActivity extends AppCompatActivity {

    private RecyclerView rvQueue;
    private QueueAdapter adapter;
    private ArrayList<TokenModel> tokenList;
    private DBHelper db;
    private Button btnBack; // Back button

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_queue);

        // Initialize DB
        db = new DBHelper(this);

        // Initialize RecyclerView
        rvQueue = findViewById(R.id.rvQueue);
        rvQueue.setLayoutManager(new LinearLayoutManager(this));

        // Initialize Back button
        btnBack = findViewById(R.id.btnBack);
        btnBack.setOnClickListener(v -> finish()); // Close QueueActivity and return to MainActivity

        // Load tokens from DB
        loadTokens();
    }

    private void loadTokens() {
        tokenList = new ArrayList<>();
        SQLiteDatabase database = db.getReadableDatabase();

        // Select all tokens from DB
        Cursor cursor = database.rawQuery(
                "SELECT " + DBHelper.COLUMN_TOKEN_NO + ", " +
                        DBHelper.COLUMN_PATIENT_NAME + ", " +
                        DBHelper.COLUMN_STATUS +
                        " FROM " + DBHelper.TABLE_TOKENS +
                        " ORDER BY " + DBHelper.COLUMN_ID + " ASC",
                null
        );

        if (cursor.moveToFirst()) {
            do {
                String token = cursor.getString(0);
                String name = cursor.getString(1);
                String status = cursor.getString(2);

                // Add each token to the list
                tokenList.add(new TokenModel(token, name, status));
            } while (cursor.moveToNext());
        }

        cursor.close();
        database.close();

        // Initialize adapter and attach to RecyclerView
        adapter = new QueueAdapter(tokenList);
        rvQueue.setAdapter(adapter);
    }
}
