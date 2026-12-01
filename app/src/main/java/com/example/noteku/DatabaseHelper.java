package com.example.noteku;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "noteku.db";
    private static final int DATABASE_VERSION = 5;

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        createUsersTable(db);
        createNotesTable(db);
        ensureTablesAndColumns(db);
    }

    private void createUsersTable(SQLiteDatabase db) {
        db.execSQL(
                "CREATE TABLE IF NOT EXISTS users (" +
                        "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                        "username TEXT UNIQUE," +
                        "nama TEXT," +
                        "name TEXT," +
                        "email TEXT," +
                        "password TEXT," +
                        "password_hash TEXT," +
                        "nomor_telepon TEXT)"
        );
    }

    private void createNotesTable(SQLiteDatabase db) {
        db.execSQL(
                "CREATE TABLE IF NOT EXISTS notes (" +
                        "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                        "user_id INTEGER NOT NULL," +
                        "title TEXT NOT NULL," +
                        "content TEXT," +
                        "created_at TEXT DEFAULT CURRENT_TIMESTAMP," +
                        "updated_at TEXT DEFAULT CURRENT_TIMESTAMP," +
                        "FOREIGN KEY(user_id) REFERENCES users(id) ON DELETE CASCADE)"
        );
    }


    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        ensureTablesAndColumns(db);
    }

    @Override
    public void onOpen(SQLiteDatabase db) {
        super.onOpen(db);
        ensureTablesAndColumns(db);
    }

    public void ensureTablesAndColumns(SQLiteDatabase db) {
        createUsersTable(db);
        createNotesTable(db);

        if (tableExists(db, "users")) {
            if (!columnExists(db, "users", "nama")) {
                db.execSQL("ALTER TABLE users ADD COLUMN nama TEXT DEFAULT ''");
            }
            if (!columnExists(db, "users", "name")) {
                db.execSQL("ALTER TABLE users ADD COLUMN name TEXT DEFAULT ''");
            }
            if (!columnExists(db, "users", "nomor_telepon")) {
                db.execSQL("ALTER TABLE users ADD COLUMN nomor_telepon TEXT DEFAULT ''");
            }
            if (!columnExists(db, "users", "password")) {
                db.execSQL("ALTER TABLE users ADD COLUMN password TEXT DEFAULT ''");
            }
            if (!columnExists(db, "users", "password_hash")) {
                db.execSQL("ALTER TABLE users ADD COLUMN password_hash TEXT DEFAULT ''");
            }
            if (!columnExists(db, "users", "username")) {
                db.execSQL("ALTER TABLE users ADD COLUMN username TEXT DEFAULT ''");
            }
            if (!columnExists(db, "users", "email")) {
                db.execSQL("ALTER TABLE users ADD COLUMN email TEXT DEFAULT ''");
            }

            // Sinkronisasi data antar kolom nama/name dan password/password_hash jika salah satunya kosong
            try {
                db.execSQL("UPDATE users SET nama = name WHERE (nama IS NULL OR nama = '') AND name IS NOT NULL AND name != ''");
                db.execSQL("UPDATE users SET name = nama WHERE (name IS NULL OR name = '') AND nama IS NOT NULL AND nama != ''");
                db.execSQL("UPDATE users SET password = password_hash WHERE (password IS NULL OR password = '') AND password_hash IS NOT NULL AND password_hash != ''");
                db.execSQL("UPDATE users SET password_hash = password WHERE (password_hash IS NULL OR password_hash = '') AND password IS NOT NULL AND password != ''");
            } catch (Exception ignored) {
            }
        }
    }

    private boolean tableExists(SQLiteDatabase db, String tableName) {
        Cursor cursor = db.rawQuery(
                "SELECT name FROM sqlite_master WHERE type='table' AND name=?",
                new String[]{tableName}
        );
        boolean exists = cursor.moveToFirst();
        cursor.close();
        return exists;
    }

    private boolean columnExists(SQLiteDatabase db, String table, String column) {
        Cursor cursor = db.rawQuery(
                "PRAGMA table_info(" + table + ")",
                null
        );

        boolean exists = false;
        while (cursor.moveToNext()) {
            int nameIndex = cursor.getColumnIndex("name");
            if (nameIndex != -1 && column.equalsIgnoreCase(cursor.getString(nameIndex))) {
                exists = true;
                break;
            }
        }
        cursor.close();
        return exists;
    }

    // =========================
    // USER
    // =========================

    public boolean registerUser(String username, String nama,
                                String email, String password,
                                String telepon) {

        SQLiteDatabase db = getWritableDatabase();
        ensureTablesAndColumns(db);

        ContentValues values = new ContentValues();
        values.put("username", username);
        values.put("nama", nama);
        values.put("name", nama); // Compatibility dengan schema lama
        values.put("email", email);
        values.put("password", password);
        values.put("password_hash", password); // Compatibility dengan schema lama
        values.put("nomor_telepon", telepon);

        long result = db.insert("users", null, values);
        return result != -1;
    }

    public boolean isUsernameRegistered(String username) {
        SQLiteDatabase db = getReadableDatabase();
        ensureTablesAndColumns(db);
        Cursor cursor = db.rawQuery(
                "SELECT id FROM users WHERE username = ?",
                new String[]{username}
        );
        boolean exists = cursor.moveToFirst();
        cursor.close();
        return exists;
    }

    public boolean isEmailRegistered(String email) {
        SQLiteDatabase db = getReadableDatabase();
        ensureTablesAndColumns(db);
        Cursor cursor = db.rawQuery(
                "SELECT id FROM users WHERE email = ?",
                new String[]{email}
        );
        boolean exists = cursor.moveToFirst();
        cursor.close();
        return exists;
    }

    public boolean checkLogin(String usernameOrEmail, String password) {
        SQLiteDatabase db = getReadableDatabase();
        ensureTablesAndColumns(db);

        String hash = hashPassword(password);
        Cursor cursor = db.rawQuery(
                "SELECT id FROM users WHERE (username=? OR email=?) AND " +
                        "(password=? OR password_hash=? OR password_hash=?)",
                new String[]{usernameOrEmail, usernameOrEmail, password, password, hash}
        );

        boolean result = cursor.moveToFirst();
        cursor.close();
        return result;
    }

    public Cursor getUser(String usernameOrEmail) {
        SQLiteDatabase db = getReadableDatabase();
        ensureTablesAndColumns(db);

        return db.rawQuery(
                "SELECT * FROM users WHERE username=? OR email=?",
                new String[]{usernameOrEmail, usernameOrEmail}
        );
    }

    public Cursor getUserById(long userId) {
        SQLiteDatabase db = getReadableDatabase();
        ensureTablesAndColumns(db);

        return db.rawQuery(
                "SELECT * FROM users WHERE id=?",
                new String[]{String.valueOf(userId)}
        );
    }

    public long getUserId(String usernameOrEmail) {
        SQLiteDatabase db = getReadableDatabase();
        ensureTablesAndColumns(db);

        Cursor cursor = db.rawQuery(
                "SELECT id FROM users WHERE username=? OR email=?",
                new String[]{usernameOrEmail, usernameOrEmail}
        );

        long userId = -1;
        if (cursor.moveToFirst()) {
            userId = cursor.getLong(0);
        }
        cursor.close();
        return userId;
    }

    public String getActualUsername(String usernameOrEmail) {
        SQLiteDatabase db = getReadableDatabase();
        ensureTablesAndColumns(db);

        Cursor cursor = db.rawQuery(
                "SELECT username FROM users WHERE username=? OR email=?",
                new String[]{usernameOrEmail, usernameOrEmail}
        );

        String username = usernameOrEmail;
        if (cursor.moveToFirst()) {
            String u = cursor.getString(0);
            if (u != null && !u.isEmpty()) {
                username = u;
            }
        }
        cursor.close();
        return username;
    }

    public boolean updateProfile(String oldUsername,
                                 String username,
                                 String nama,
                                 String email,
                                 String telepon) {

        SQLiteDatabase db = getWritableDatabase();
        ensureTablesAndColumns(db);

        ContentValues values = new ContentValues();
        values.put("username", username);
        values.put("nama", nama);
        values.put("name", nama);
        values.put("email", email);
        values.put("nomor_telepon", telepon);

        int result = db.update(
                "users",
                values,
                "username=? OR email=?",
                new String[]{oldUsername, oldUsername}
        );

        return result > 0;
    }

    public static String hashPassword(String password) {
        if (password == null) return "";
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(password.getBytes(StandardCharsets.UTF_8));
            StringBuilder hex = new StringBuilder();
            for (byte b : hash) {
                hex.append(String.format("%02x", b & 0xff));
            }
            return hex.toString();
        } catch (NoSuchAlgorithmException e) {
            return password;
        }
    }

    // =========================
    // NOTES
    // =========================

    public long addNote(long userId, String title, String content) {
        SQLiteDatabase db = getWritableDatabase();
        ensureTablesAndColumns(db);

        ContentValues values = new ContentValues();
        values.put("user_id", userId);
        values.put("title", title);
        values.put("content", content);

        return db.insert("notes", null, values);
    }

    public Cursor getNotes(long userId) {
        SQLiteDatabase db = getReadableDatabase();
        ensureTablesAndColumns(db);

        return db.rawQuery(
                "SELECT id, title, content FROM notes " +
                        "WHERE user_id=? ORDER BY id DESC",
                new String[]{String.valueOf(userId)}
        );
    }

    public Cursor getNoteById(int noteId, long userId) {
        SQLiteDatabase db = getReadableDatabase();
        ensureTablesAndColumns(db);

        return db.rawQuery(
                "SELECT id, title, content FROM notes " +
                        "WHERE id=? AND user_id=?",
                new String[]{
                        String.valueOf(noteId),
                        String.valueOf(userId)
                }
        );
    }

    public boolean updateNote(int noteId, long userId,
                              String title, String content) {

        SQLiteDatabase db = getWritableDatabase();
        ensureTablesAndColumns(db);

        ContentValues values = new ContentValues();
        values.put("title", title);
        values.put("content", content);

        int result = db.update(
                "notes",
                values,
                "id=? AND user_id=?",
                new String[]{
                        String.valueOf(noteId),
                        String.valueOf(userId)
                }
        );

        return result > 0;
    }

    public boolean deleteNote(int noteId, long userId) {
        SQLiteDatabase db = getWritableDatabase();
        ensureTablesAndColumns(db);

        int result = db.delete(
                "notes",
                "id=? AND user_id=?",
                new String[]{
                        String.valueOf(noteId),
                        String.valueOf(userId)
                }
        );

        return result > 0;
    }
}
