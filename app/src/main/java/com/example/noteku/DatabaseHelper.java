
package com.example.noteku;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import android.database.SQLException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "noteku.db";
    private static final int DATABASE_VERSION = 3;

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL(
                "CREATE TABLE users (" +
                        "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                        "name TEXT NOT NULL, " +
                        "username TEXT UNIQUE, " +
                        "email TEXT NOT NULL UNIQUE, " +
                        "password_hash TEXT NOT NULL)"
        );

        db.execSQL(
                "CREATE TABLE notes (" +
                        "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                        "user_id INTEGER NOT NULL, " +
                        "title TEXT NOT NULL, " +
                        "content TEXT, " +
                        "created_at TEXT DEFAULT CURRENT_TIMESTAMP, " +
                        "updated_at TEXT DEFAULT CURRENT_TIMESTAMP, " +
                        "FOREIGN KEY(user_id) REFERENCES users(id) ON DELETE CASCADE)"
        );

        db.execSQL("CREATE INDEX idx_notes_user_id ON notes(user_id)");
    }

    @Override

    public void onConfigure(SQLiteDatabase db) {
        super.onConfigure(db);
        db.setForeignKeyConstraintsEnabled(true);
    }
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        if (oldVersion < 2) {
            db.execSQL("ALTER TABLE users ADD COLUMN username TEXT");
            db.execSQL(
                    "CREATE UNIQUE INDEX IF NOT EXISTS idx_users_username " +
                            "ON users(username)"
            );
        }
    }


    // CREATE: Menambahkan catatan
    public long addNote(int userId, String title, String content) {

        SQLiteDatabase db = getWritableDatabase();

        ContentValues values = new ContentValues();
        values.put("user_id", userId);
        values.put("title", title);
        values.put("content", content);

        return db.insert("notes", null, values);
    }

    // READ: Mengambil catatan milik pengguna
    public Cursor getNotes(int userId) {

        SQLiteDatabase db = getReadableDatabase();

        return db.rawQuery(
                "SELECT * FROM notes WHERE user_id = ? " +
                        "ORDER BY updated_at DESC, id DESC",
                new String[]{String.valueOf(userId)}
        );
    }

    // READ: Mengambil satu catatan berdasarkan ID
    public Cursor getNoteById(int noteId, int userId) {

        SQLiteDatabase db = getReadableDatabase();

        return db.rawQuery(
                "SELECT * FROM notes WHERE id = ? AND user_id = ?",
                new String[]{
                        String.valueOf(noteId),
                        String.valueOf(userId)
                }
        );
    }

    // UPDATE: Mengubah catatan
    public boolean updateNote(
            int noteId,
            int userId,
            String title,
            String content
    ) {

        SQLiteDatabase db = getWritableDatabase();

        ContentValues values = new ContentValues();
        values.put("title", title);
        values.put("content", content);

        int result = db.update(
                "notes",
                values,
                "id = ? AND user_id = ?",
                new String[]{
                        String.valueOf(noteId),
                        String.valueOf(userId)
                }
        );

        return result > 0;
    }

    // DELETE: Menghapus catatan
    public boolean deleteNote(int noteId, int userId) {

        SQLiteDatabase db = getWritableDatabase();

        int result = db.delete(
                "notes",
                "id = ? AND user_id = ?",
                new String[]{
                        String.valueOf(noteId),
                        String.valueOf(userId)
                }
        );

        return result > 0;
    }


    public boolean registerUser(
            String name,
            String username,
            String email,
            String passwordHash
    ) {
        SQLiteDatabase db = getWritableDatabase();

        ContentValues values = new ContentValues();
        values.put("name", name);
        values.put("username", username);
        values.put("email", email);
        values.put("password_hash", passwordHash);

        return db.insert("users", null, values) != -1;
    }

    public boolean isEmailRegistered(String email) {
        SQLiteDatabase db = getReadableDatabase();

        Cursor cursor = db.rawQuery(
                "SELECT id FROM users WHERE email = ?",
                new String[]{email}
        );

        boolean exists = cursor.moveToFirst();
        cursor.close();

        return exists;
    }

    public boolean isUsernameRegistered(String username) {
        SQLiteDatabase db = getReadableDatabase();

        Cursor cursor = db.rawQuery(
                "SELECT id FROM users WHERE username = ?",
                new String[]{username}
        );

        boolean exists = cursor.moveToFirst();
        cursor.close();

        return exists;
    }

    public int loginUser(String email, String passwordHash) {
        SQLiteDatabase db = getReadableDatabase();

        Cursor cursor = db.rawQuery(
                "SELECT id FROM users WHERE email = ? AND password_hash = ?",
                new String[]{email, passwordHash}
        );

        int userId = -1;

        if (cursor.moveToFirst()) {
            userId = cursor.getInt(0);
        }

        cursor.close();
        return userId;
    }

    // Untuk latihan lokal: SHA-256 sederhana.
    // Untuk aplikasi sungguhan, gunakan PBKDF2/Argon2 dengan salt unik.
    public static String hashPassword(String password) {
        try {
            MessageDigest digest =
                    MessageDigest.getInstance("SHA-256");

            byte[] hash = digest.digest(
                    password.getBytes(StandardCharsets.UTF_8)
            );

            StringBuilder hex = new StringBuilder();

            for (byte b : hash) {
                hex.append(String.format("%02x", b & 0xff));
            }

            return hex.toString();

        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException(e);


        }
    }
}
