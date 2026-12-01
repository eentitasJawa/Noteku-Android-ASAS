package com.example.noteku;

import android.database.Cursor;
import android.os.Bundle;
import android.util.Patterns;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class EditProfileActivity extends AppCompatActivity {

    private EditText etUsername, etNama, etTelepon, etEmail;
    private Button btnSave;

    private DatabaseHelper databaseHelper;
    private SessionManager sessionManager;

    private String oldUsername;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_profile);

        databaseHelper = new DatabaseHelper(this);
        sessionManager = new SessionManager(this);

        etUsername = findViewById(R.id.etUsername);
        etNama = findViewById(R.id.etNama);
        etTelepon = findViewById(R.id.etTelepon);
        etEmail = findViewById(R.id.etEmail);
        btnSave = findViewById(R.id.btnSave);

        loadProfile();

        btnSave.setOnClickListener(v -> saveProfile());
    }

    private void loadProfile() {
        oldUsername = sessionManager.getUsername();

        Cursor cursor = databaseHelper.getUser(oldUsername);

        if (cursor != null && cursor.moveToFirst()) {
            int userIdx = cursor.getColumnIndex("username");
            if (userIdx != -1) {
                etUsername.setText(cursor.getString(userIdx));
            }

            int namaIdx = cursor.getColumnIndex("nama");
            if (namaIdx == -1 || cursor.isNull(namaIdx) || cursor.getString(namaIdx).isEmpty()) {
                namaIdx = cursor.getColumnIndex("name");
            }
            if (namaIdx != -1 && !cursor.isNull(namaIdx)) {
                etNama.setText(cursor.getString(namaIdx));
            }

            int phoneIdx = cursor.getColumnIndex("nomor_telepon");
            if (phoneIdx == -1 || cursor.isNull(phoneIdx) || cursor.getString(phoneIdx).isEmpty()) {
                phoneIdx = cursor.getColumnIndex("phone");
            }
            if (phoneIdx != -1 && !cursor.isNull(phoneIdx)) {
                etTelepon.setText(cursor.getString(phoneIdx));
            }

            int emailIdx = cursor.getColumnIndex("email");
            if (emailIdx != -1 && !cursor.isNull(emailIdx)) {
                etEmail.setText(cursor.getString(emailIdx));
            }

            cursor.close();
        } else if (cursor != null) {
            cursor.close();
        }
    }

    private void saveProfile() {
        String username = etUsername.getText().toString().trim();
        String nama = etNama.getText().toString().trim();
        String telepon = etTelepon.getText().toString().trim();
        String email = etEmail.getText().toString().trim();

        if (username.isEmpty() || nama.isEmpty() || telepon.isEmpty() || email.isEmpty()) {
            Toast.makeText(this, "Semua kolom wajib diisi", Toast.LENGTH_SHORT).show();
            return;
        }

        if (username.contains(" ")) {
            etUsername.setError("Username tidak boleh mengandung spasi");
            return;
        }

        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            etEmail.setError("Format email tidak valid");
            return;
        }

        if (telepon.length() < 9) {
            etTelepon.setError("Nomor telepon minimal 9 digit");
            return;
        }

        boolean success = databaseHelper.updateProfile(
                oldUsername, username, nama, email, telepon
        );

        if (success) {
            long userId = databaseHelper.getUserId(username);
            sessionManager.createSession(userId, username);

            Toast.makeText(this, "Profil berhasil diperbarui", Toast.LENGTH_SHORT).show();
            finish();
        } else {
            Toast.makeText(this,
                    "Gagal memperbarui profil. Silakan coba lagi.",
                    Toast.LENGTH_SHORT).show();
        }
    }
}
