
package com.example.noteku;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import android.database.Cursor;

import androidx.appcompat.app.AppCompatActivity;

public class AddEditNoteActivity extends AppCompatActivity {

    private EditText etNoteTitle, etNoteContent;
    private TextView tvFormTitle;
    private Button btnSaveNote;

    private DatabaseHelper databaseHelper;
    private SessionManager sessionManager;

    private int userId;
    private int noteId = -1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_edit_note);

        databaseHelper = new DatabaseHelper(this);
        sessionManager = new SessionManager(this);

        if (!sessionManager.isLoggedIn()) {
            finish();
            return;
        }

        userId = sessionManager.getUserId();

        etNoteTitle = findViewById(R.id.etNoteTitle);
        etNoteContent = findViewById(R.id.etNoteContent);
        tvFormTitle = findViewById(R.id.tvFormTitle);
        btnSaveNote = findViewById(R.id.btnSaveNote);

        noteId = getIntent().getIntExtra("note_id", -1);

        if (noteId != -1) {
            loadNote();
            tvFormTitle.setText("Edit Note");
            btnSaveNote.setText("Update Note");
        }

        btnSaveNote.setOnClickListener(v -> saveNote());
    }

    private void loadNote() {

        Cursor cursor = databaseHelper.getNoteById(noteId, userId);

        try {
            if (cursor.moveToFirst()) {

                String title = cursor.getString(
                        cursor.getColumnIndexOrThrow("title")
                );

                String content = cursor.getString(
                        cursor.getColumnIndexOrThrow("content")
                );

                etNoteTitle.setText(title);
                etNoteContent.setText(content);
            } else {
                Toast.makeText(this,
                        "Catatan tidak ditemukan",
                        Toast.LENGTH_SHORT).show();
                finish();
            }
        } finally {
            cursor.close();
        }
    }

    private void saveNote() {

        String title = etNoteTitle.getText().toString().trim();
        String content = etNoteContent.getText().toString().trim();

        if (title.isEmpty()) {
            etNoteTitle.setError("Judul wajib diisi");
            etNoteTitle.requestFocus();
            return;
        }

        boolean success;

        if (noteId == -1) {

            success = databaseHelper.addNote(
                    userId,
                    title,
                    content
            ) != -1;

        } else {

            success = databaseHelper.updateNote(
                    noteId,
                    userId,
                    title,
                    content
            );
        }

        if (success) {
            Toast.makeText(this,
                    noteId == -1
                            ? "Catatan berhasil ditambahkan"
                            : "Catatan berhasil diperbarui",
                    Toast.LENGTH_SHORT).show();

            finish();

        } else {
            Toast.makeText(this,
                    "Gagal menyimpan catatan",
                    Toast.LENGTH_SHORT).show();
        }
    }
}
