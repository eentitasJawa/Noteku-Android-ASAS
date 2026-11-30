package com.example.noteku;

import android.content.Intent;
import android.database.Cursor;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    private SessionManager sessionManager;
    private DatabaseHelper databaseHelper;

    private int userId;

    private LinearLayout notesContainer;
    private TextView tvEmpty;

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

        Button btnLogout = findViewById(R.id.btnLogout);
        Button btnAddNote = findViewById(R.id.btnAddNote);

        notesContainer = findViewById(R.id.notesContainer);
        tvEmpty = findViewById(R.id.tvEmpty);

        btnAddNote.setOnClickListener(v -> {
            Intent intent = new Intent(
                    MainActivity.this,
                    AddEditNoteActivity.class
            );
            startActivity(intent);
        });

        btnLogout.setOnClickListener(v -> {
            sessionManager.logout();
            openLogin();
        });

        loadNotes();
    }

    @Override
    protected void onResume() {
        super.onResume();

        if (notesContainer != null) {
            loadNotes();
        }
    }

    private void loadNotes() {

        notesContainer.removeAllViews();

        Cursor cursor = databaseHelper.getNotes(userId);

        try {
            if (cursor.getCount() == 0) {
                tvEmpty.setVisibility(View.VISIBLE);
                return;
            }

            tvEmpty.setVisibility(View.GONE);

            while (cursor.moveToNext()) {

                int noteId = cursor.getInt(
                        cursor.getColumnIndexOrThrow("id")
                );

                String title = cursor.getString(
                        cursor.getColumnIndexOrThrow("title")
                );

                String content = cursor.getString(
                        cursor.getColumnIndexOrThrow("content")
                );

                addNoteItem(noteId, title, content);
            }

        } finally {
            cursor.close();
        }
    }

    private void addNoteItem(int noteId, String title, String content) {

        View item = getLayoutInflater().inflate(
                R.layout.item_note,
                notesContainer,
                false
        );

        TextView tvNoteTitle = item.findViewById(R.id.tvNoteTitle);
        TextView tvNoteContent = item.findViewById(R.id.tvNoteContent);

        Button btnEdit = item.findViewById(R.id.btnEdit);
        Button btnDelete = item.findViewById(R.id.btnDelete);

        tvNoteTitle.setText(title);
        tvNoteContent.setText(content);

        btnEdit.setOnClickListener(v -> {
            Intent intent = new Intent(
                    MainActivity.this,
                    AddEditNoteActivity.class
            );

            intent.putExtra("note_id", noteId);
            startActivity(intent);
        });

        btnDelete.setOnClickListener(v -> {

            new AlertDialog.Builder(this)
                    .setTitle("Hapus Catatan")
                    .setMessage("Yakin ingin menghapus catatan ini?")
                    .setNegativeButton("Batal", null)
                    .setPositiveButton("Hapus", (dialog, which) -> {

                        boolean success = databaseHelper.deleteNote(
                                noteId,
                                userId
                        );

                        if (success) {
                            Toast.makeText(
                                    this,
                                    "Catatan berhasil dihapus",
                                    Toast.LENGTH_SHORT
                            ).show();

                            loadNotes();
                        } else {
                            Toast.makeText(
                                    this,
                                    "Gagal menghapus catatan",
                                    Toast.LENGTH_SHORT
                            ).show();
                        }
                    })
                    .show();
        });

        notesContainer.addView(item);
    }

    private void openLogin() {
        Intent intent = new Intent(this, LoginActivity.class);

        intent.setFlags(
                Intent.FLAG_ACTIVITY_NEW_TASK |
                        Intent.FLAG_ACTIVITY_CLEAR_TASK
        );

        startActivity(intent);
        finish();
    }
}
