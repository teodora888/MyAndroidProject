package com.example.zadatak2.databases;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "shop.db";
    private static final int DATABASE_VERSION = 2; // incremented version

    public static final String TABLE_USERS = "users";
    public static final String TABLE_PRODUCTS = "products";
    public static final String TABLE_NOTES = "notes";

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        String createUsersTable = "CREATE TABLE " + TABLE_USERS + "(" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "firstName TEXT NOT NULL," +
                "lastName TEXT NOT NULL," +
                "birthYear INTEGER," +
                "email TEXT UNIQUE NOT NULL," +
                "password TEXT NOT NULL," +
                "role TEXT NOT NULL" +
                ")";
        db.execSQL(createUsersTable);

        String createProductsTable = "CREATE TABLE " + TABLE_PRODUCTS + "(" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "name TEXT," +
                "description TEXT," +
                "price REAL" +
                ")";
        db.execSQL(createProductsTable);

        String createNotesTable = "CREATE TABLE " + TABLE_NOTES + "(" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "userId INTEGER NOT NULL," +
                "text TEXT NOT NULL," +
                "dateCreated TEXT NOT NULL," +
                "FOREIGN KEY(userId) REFERENCES " + TABLE_USERS + "(id)" +
                ")";
        db.execSQL(createNotesTable);

        // Insert a default user
        db.execSQL("INSERT INTO " + TABLE_USERS +
                "(firstName, lastName, birthYear, email, password, role) " +
                "VALUES ('John', 'Doe', 1990, 'john@gmail.com', 'john', 'user')");

        // Insert 3 default notes
        db.execSQL("INSERT INTO " + TABLE_NOTES + "(userId, text, dateCreated) VALUES (1, 'Welcome note', '2025-08-30')");
        db.execSQL("INSERT INTO " + TABLE_NOTES + "(userId, text, dateCreated) VALUES (1, 'Remember to update profile', '2025-08-30')");
        db.execSQL("INSERT INTO " + TABLE_NOTES + "(userId, text, dateCreated) VALUES (1, 'Check notifications daily', '2025-08-30')");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_USERS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_PRODUCTS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_NOTES);
        onCreate(db);
    }
}
