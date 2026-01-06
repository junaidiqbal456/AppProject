package com.example.digitaltokensystem;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.content.ContentValues;

/**
 * DBHelper for Hospital Token System
 * - Handles tokens and user authentication (admin & patient)
 */
public class DBHelper extends SQLiteOpenHelper {

    // Database Name and Version
    private static final String DATABASE_NAME = "HospitalTokens.db";
    private static final int DATABASE_VERSION = 1;

    // Table Names
    public static final String TABLE_TOKENS = "tokens";
    public static final String TABLE_USERS = "users";

    // Tokens Table Columns
    public static final String COLUMN_ID = "id";
    public static final String COLUMN_TOKEN_NO = "tokenNo";
    public static final String COLUMN_PATIENT_NAME = "patientName";
    public static final String COLUMN_STATUS = "status";
    public static final String COLUMN_TIMESTAMP = "timeStamp";

    // Users Table Columns
    public static final String COLUMN_USERNAME = "username";
    public static final String COLUMN_PASSWORD = "password";
    public static final String COLUMN_ROLE = "role"; // "admin" or "user"

    public DBHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        // Create Tokens Table
        String createTokensTable = "CREATE TABLE " + TABLE_TOKENS + "("
                + COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + COLUMN_TOKEN_NO + " TEXT, "
                + COLUMN_PATIENT_NAME + " TEXT, "
                + COLUMN_STATUS + " TEXT, "
                + COLUMN_TIMESTAMP + " TEXT"
                + ")";
        db.execSQL(createTokensTable);

        // Create Users Table
        String createUsersTable = "CREATE TABLE " + TABLE_USERS + "("
                + COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + COLUMN_USERNAME + " TEXT UNIQUE, "
                + COLUMN_PASSWORD + " TEXT, "
                + COLUMN_ROLE + " TEXT"
                + ")";
        db.execSQL(createUsersTable);

        // Insert default admin account
        ContentValues cv = new ContentValues();
        cv.put(COLUMN_USERNAME, "admin");
        cv.put(COLUMN_PASSWORD, "admin123");
        cv.put(COLUMN_ROLE, "admin");
        db.insert(TABLE_USERS, null, cv);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        // Drop old tables and recreate
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_TOKENS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_USERS);
        onCreate(db);
    }

    /**
     * Insert a new token into the database
     */
    public boolean insertToken(String token, String name, String status, String time) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_TOKEN_NO, token);
        values.put(COLUMN_PATIENT_NAME, name);
        values.put(COLUMN_STATUS, status);
        values.put(COLUMN_TIMESTAMP, time);

        long result = db.insert(TABLE_TOKENS, null, values);
        db.close();
        return result != -1;
    }

    /**
     * Register a new user (patient)
     */
    public boolean registerUser(String username, String password) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put(COLUMN_USERNAME, username);
        cv.put(COLUMN_PASSWORD, password);
        cv.put(COLUMN_ROLE, "user"); // new users are always patients

        long result = db.insert(TABLE_USERS, null, cv);
        db.close();
        return result != -1;
    }

    /**
     * Check login credentials and return role
     * @return "admin", "user", or null if not found
     */
    public String checkUser(String username, String password) {
        SQLiteDatabase db = this.getReadableDatabase();
        String role = null;

        android.database.Cursor cursor = db.rawQuery(
                "SELECT " + COLUMN_ROLE + " FROM " + TABLE_USERS +
                        " WHERE " + COLUMN_USERNAME + "=? AND " + COLUMN_PASSWORD + "=?",
                new String[]{username, password}
        );

        if (cursor.moveToFirst()) {
            role = cursor.getString(0); // returns role if user exists
        }

        cursor.close();
        db.close();
        return role; // returns "admin", "user", or null
    }
}
