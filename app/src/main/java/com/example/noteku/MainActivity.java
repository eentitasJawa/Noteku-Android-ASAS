package com.example.noteku;

import android.content.Intent;
import android.database.Cursor;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.bottomnavigation.BottomNavigationView;

public class MainActivity extends AppCompatActivity {

    private SessionManager sessionManager;
    private DatabaseHelper databaseHelper;

    private long userId;

    // Tab Views
    private LinearLayout layoutNotes;
    private ScrollView layoutProfile;
    private BottomNavigationView bottomNavigation;

    // Notes tab views
    private LinearLayout notesContainer;
    private TextView tvEmpty;

    // Profile tab views
    private TextView tvProfileUsername, tvProfileNama, tvProfileTelepon, tvProfileEmail;
    private Button btnProfileEdit, btnProfileLogout;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        sessionManager = new SessionManager(this);
        databaseHelper = new DatabaseHelper(this);

        if (!sessionManager.isLoggedIn()) {
            openLogin();
            return;
        }

        userId = sessionManager.getUserId();

        setContentView(R.layout.activity_main);

        // Inisialisasi Tab Layout
        layoutNotes = findViewById(R.id.layoutNotes);
        layoutProfile = findViewById(R.id.layoutProfile);
        bottomNavigation = findViewById(R.id.bottomNavigation);

        // Notes Tab
        Button btnLogout = findViewById(R.id.btnLogout);
        Button btnAddNote = findViewById(R.id.btnAddNote);
        notesContainer = findViewById(R.id.notesContainer);
        tvEmpty = findViewById(R.id.tvEmpty);

        btnAddNote.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, AddEditNoteActivity.class);
            startActivity(intent);
        });

        btnLogout.setOnClickListener(v -> logout());

        // Profile Tab
        tvProfileUsername = findViewById(R.id.tvProfileUsername);
        tvProfileNama = findViewById(R.id.tvProfileNama);
        tvProfileTelepon = findViewById(R.id.tvProfileTelepon);
        tvProfileEmail = findViewById(R.id.tvProfileEmail);
        btnProfileEdit = findViewById(R.id.btnProfileEdit);
        btnProfileLogout = findViewById(R.id.btnProfileLogout);

        btnProfileEdit.setOnClickListener(v -> {
            startActivity(new Intent(MainActivity.this, EditProfileActivity.class));
        });

        btnProfileLogout.setOnClickListener(v -> logout());

        // Setup Bottom Navigation Tab switching
        bottomNavigation.setOnItemSelectedListener(item -> {
            int itemId = item.getItemId();
            if (itemId == R.id.nav_notes) {
                showNotesTab();
                return true;
            } else if (itemId == R.id.nav_profile) {
                showProfileTab();
                return true;
            }
            return false;
        });

        // Default view
        showNotesTab();
    }

    private void showNotesTab() {
        if (layoutNotes != null && layoutProfile != null) {
            layoutNotes.setVisibility(View.VISIBLE);
            layoutProfile.setVisibility(View.GONE);
            loadNotes();
        }
    }

    private void showProfileTab() {
        if (layoutNotes != null && layoutProfile != null) {
            layoutNotes.setVisibility(View.GONE);
            layoutProfile.setVisibility(View.VISIBLE);
            loadProfile();
        }
    }

    @Override
    protected void onResume() {
        super.onResume();

        if (!sessionManager.isLoggedIn()) {
            openLogin();
            return;
        }

        userId = sessionManager.getUserId();

        if (layoutProfile != null && layoutProfile.getVisibility() == View.VISIBLE) {
            loadProfile();
        } else if (notesContainer != null) {
            loadNotes();
        }
    }

    private void loadNotes() {
        if (notesContainer == null) return;
        notesContainer.removeAllViews();

        Cursor cursor = databaseHelper.getNotes(userId);

        try {
            if (cursor.getCount() == 0) {
                tvEmpty.setVisibility(View.VISIBLE);
                return;
            }

            tvEmpty.setVisibility(View.GONE);

            while (cursor.moveToNext()) {
                int noteId = cursor.getInt(cursor.getColumnIndexOrThrow("id"));
                String title = cursor.getString(cursor.getColumnIndexOrThrow("title"));
                String content = cursor.getString(cursor.getColumnIndexOrThrow("content"));

                addNoteItem(noteId, title, content);
            }
        } finally {
            cursor.close();
        }
    }

    private void addNoteItem(int noteId, String title, String content) {
        View item = getLayoutInflater().inflate(R.layout.item_note, notesContainer, false);

        TextView tvNoteTitle = item.findViewById(R.id.tvNoteTitle);
        TextView tvNoteContent = item.findViewById(R.id.tvNoteContent);
        Button btnEdit = item.findViewById(R.id.btnEdit);
        Button btnDelete = item.findViewById(R.id.btnDelete);

        tvNoteTitle.setText(title);
        tvNoteContent.setText(content);

        btnEdit.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, AddEditNoteActivity.class);
            intent.putExtra("note_id", noteId);
            startActivity(intent);
        });

        btnDelete.setOnClickListener(v -> {
            new AlertDialog.Builder(this)
                    .setTitle("Hapus Catatan")
                    .setMessage("Yakin ingin menghapus catatan ini?")
                    .setNegativeButton("Batal", null)
                    .setPositiveButton("Hapus", (dialog, which) -> {
                        boolean success = databaseHelper.deleteNote(noteId, userId);
                        if (success) {
                            Toast.makeText(this, "Catatan berhasil dihapus", Toast.LENGTH_SHORT).show();
                            loadNotes();
                        } else {
                            Toast.makeText(this, "Gagal menghapus catatan", Toast.LENGTH_SHORT).show();
                        }
                    })
                    .show();
        });

        notesContainer.addView(item);
    }

    private void loadProfile() {
        String username = sessionManager.getUsername();

        Cursor cursor = databaseHelper.getUser(username);

        if (cursor != null && cursor.moveToFirst()) {
            int userIdx = cursor.getColumnIndex("username");
            if (userIdx != -1) {
                tvProfileUsername.setText(cursor.getString(userIdx));
            }

            int namaIdx = cursor.getColumnIndex("nama");
            if (namaIdx == -1 || cursor.isNull(namaIdx) || cursor.getString(namaIdx).isEmpty()) {
                namaIdx = cursor.getColumnIndex("name");
            }
            if (namaIdx != -1 && !cursor.isNull(namaIdx)) {
                tvProfileNama.setText(cursor.getString(namaIdx));
            }

            int phoneIdx = cursor.getColumnIndex("nomor_telepon");
            if (phoneIdx == -1 || cursor.isNull(phoneIdx) || cursor.getString(phoneIdx).isEmpty()) {
                phoneIdx = cursor.getColumnIndex("phone");
            }
            if (phoneIdx != -1 && !cursor.isNull(phoneIdx)) {
                tvProfileTelepon.setText(cursor.getString(phoneIdx));
            }

            int emailIdx = cursor.getColumnIndex("email");
            if (emailIdx != -1 && !cursor.isNull(emailIdx)) {
                tvProfileEmail.setText(cursor.getString(emailIdx));
            }

            cursor.close();
        } else if (cursor != null) {
            cursor.close();
        }
    }

    private void logout() {
        sessionManager.logout();
        openLogin();
    }

    private void openLogin() {
        Intent intent = new Intent(this, LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
}
