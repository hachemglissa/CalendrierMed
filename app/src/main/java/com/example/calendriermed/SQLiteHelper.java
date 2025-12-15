package com.example.calendriermed;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.ArrayList;
import java.util.List;

public class SQLiteHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "med.db";
    private static final int DATABASE_VERSION = 1;

    // Table rendez-vous
    private static final String TABLE_APPOINTMENTS = "appointments";
    private static final String COLUMN_ID = "id";
    private static final String COLUMN_DATE = "date";
    private static final String COLUMN_TIME = "time";
    private static final String COLUMN_NAME = "name";

    // Table utilisateurs
    private static final String TABLE_USERS = "users";
    private static final String COLUMN_USER = "username";
    private static final String COLUMN_PASSWORD = "password";

    public SQLiteHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        // Création table appointments
        String createAppointments = "CREATE TABLE " + TABLE_APPOINTMENTS + " (" +
                COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT," +
                COLUMN_DATE + " TEXT," +
                COLUMN_TIME + " TEXT," +
                COLUMN_NAME + " TEXT)";
        db.execSQL(createAppointments);

        // Création table users
        String createUsers = "CREATE TABLE " + TABLE_USERS + " (" +
                COLUMN_USER + " TEXT PRIMARY KEY," +
                COLUMN_PASSWORD + " TEXT)";
        db.execSQL(createUsers);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_APPOINTMENTS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_USERS);
        onCreate(db);
    }

    // Ajouter un rendez-vous
    public void addAppointment(String date, String time, String name) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_DATE, date);
        values.put(COLUMN_TIME, time);
        values.put(COLUMN_NAME, name);
        db.insert(TABLE_APPOINTMENTS, null, values);
        db.close();
    }

    // Récupérer rendez-vous par date
    public List<String> getAppointments(String date) {
        List<String> appointments = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_APPOINTMENTS,
                new String[]{COLUMN_TIME, COLUMN_NAME},
                COLUMN_DATE + "=?",
                new String[]{date},
                null, null, COLUMN_TIME + " ASC");

        if (cursor.moveToFirst()) {
            do {
                String time = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_TIME));
                String name = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_NAME));
                appointments.add(time + " - " + name);
            } while (cursor.moveToNext());
        }
        cursor.close();
        db.close();
        return appointments;
    }

    // Ajouter un utilisateur
    public boolean addUser(String username, String password) {
        SQLiteDatabase db = this.getWritableDatabase();

        // Vérifier si utilisateur existe déjà
        Cursor cursor = db.query(TABLE_USERS,
                new String[]{COLUMN_USER},
                COLUMN_USER + "=?",
                new String[]{username},
                null, null, null);

        if (cursor.moveToFirst()) {
            cursor.close();
            db.close();
            return false; // utilisateur existe déjà
        }

        ContentValues values = new ContentValues();
        values.put(COLUMN_USER, username);
        values.put(COLUMN_PASSWORD, password);
        db.insert(TABLE_USERS, null, values);
        db.close();
        return true;
    }

    // Vérifier login
    public boolean checkUser(String username, String password) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_USERS,
                new String[]{COLUMN_USER},
                COLUMN_USER + "=? AND " + COLUMN_PASSWORD + "=?",
                new String[]{username, password},
                null, null, null);

        boolean exists = cursor.moveToFirst();
        cursor.close();
        db.close();
        return exists;
    }
    public boolean deleteAppointment(int id) {
        SQLiteDatabase db = this.getWritableDatabase();
        int result = db.delete(TABLE_APPOINTMENTS, COLUMN_ID + "=?", new String[]{String.valueOf(id)});
        db.close();
        return result > 0;
    }

    public boolean updateAppointment(int id, String date, String time, String name) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_DATE, date);
        values.put(COLUMN_TIME, time);
        values.put(COLUMN_NAME, name);
        int result = db.update(TABLE_APPOINTMENTS, values, COLUMN_ID + "=?", new String[]{String.valueOf(id)});
        db.close();
        return result > 0;
    }

}
