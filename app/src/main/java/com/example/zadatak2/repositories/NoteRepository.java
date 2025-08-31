package com.example.zadatak2.repositories;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.util.Log;

import com.example.zadatak2.databases.DatabaseHelper;
import com.example.zadatak2.models.Note;

import java.util.ArrayList;
import java.util.List;

public class NoteRepository {

    private static final String TAG = "NoteRepository";
    private final DatabaseHelper dbHelper;

    public NoteRepository(Context context) {
        dbHelper = new DatabaseHelper(context);
        Log.d(TAG, "NoteRepository initialized");
    }

    // CREATE
    public Note addNote(Note note) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();

        ContentValues values = new ContentValues();
        values.put("userId", note.getUserId());
        values.put("text", note.getText());
        values.put("dateCreated", note.getDateCreated());

        long id = db.insert(DatabaseHelper.TABLE_NOTES, null, values);
        db.close();

        note.setId((int) id);
        Log.d(TAG, "Added note: " + note);
        return note;
    }

    // READ ALL
    public List<Note> getAllNotes() {
        List<Note> notes = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();

        Cursor cursor = db.query(DatabaseHelper.TABLE_NOTES, null, null, null, null, null, "dateCreated DESC");
        if (cursor.moveToFirst()) {
            do {
                Note note = new Note(
                        cursor.getInt(cursor.getColumnIndexOrThrow("id")),
                        cursor.getInt(cursor.getColumnIndexOrThrow("userId")),
                        cursor.getString(cursor.getColumnIndexOrThrow("text")),
                        cursor.getString(cursor.getColumnIndexOrThrow("dateCreated"))
                );
                notes.add(note);
                Log.d(TAG, "Fetched note: " + note);
            } while (cursor.moveToNext());
        }

        cursor.close();
        db.close();
        Log.d(TAG, "Total notes fetched: " + notes.size());
        return notes;
    }

    // READ BY USER ID
    public List<Note> findNotesByUserId(int userId) {
        List<Note> notes = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();

        Cursor cursor = db.query(DatabaseHelper.TABLE_NOTES,
                null,
                "userId = ?",
                new String[]{String.valueOf(userId)},
                null,
                null,
                "dateCreated DESC");

        if (cursor.moveToFirst()) {
            do {
                Note note = new Note(
                        cursor.getInt(cursor.getColumnIndexOrThrow("id")),
                        cursor.getInt(cursor.getColumnIndexOrThrow("userId")),
                        cursor.getString(cursor.getColumnIndexOrThrow("text")),
                        cursor.getString(cursor.getColumnIndexOrThrow("dateCreated"))
                );
                notes.add(note);
                Log.d(TAG, "Fetched note for user " + userId + ": " + note);
            } while (cursor.moveToNext());
        }

        cursor.close();
        db.close();
        Log.d(TAG, "Total notes fetched for user " + userId + ": " + notes.size());
        return notes;
    }

    // UPDATE
    public int updateNote(int id, Note note) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();

        ContentValues values = new ContentValues();
        values.put("userId", note.getUserId());
        values.put("text", note.getText());
        values.put("dateCreated", note.getDateCreated());

        int rows = db.update(DatabaseHelper.TABLE_NOTES, values, "id = ?", new String[]{String.valueOf(note.getId())});
        db.close();
        Log.d(TAG, "Updated note id " + id + ", rows affected: " + rows);
        return rows;
    }

    // DELETE
    public int deleteNote(int id) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        int rows = db.delete(DatabaseHelper.TABLE_NOTES, "id = ?", new String[]{String.valueOf(id)});
        db.close();
        Log.d(TAG, "Deleted note id " + id + ", rows affected: " + rows);
        return rows;
    }
}
