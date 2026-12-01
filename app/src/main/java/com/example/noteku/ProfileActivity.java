package com.example.noteku;

import android.content.Intent;
import android.database.Cursor;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class ProfileActivity extends AppCompatActivity {

    private TextView tvUsername, tvNama, tvEmail, tvTelepon;
    private Button btnEdit, btnLogout;

    private DatabaseHelper databaseHelper;
    private SessionManager sessionManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        databaseHelper = new DatabaseHelper(this);
        sessionManager = new SessionManager(this);

        tvUsername = findViewById(R.id.tvUsername);
        tvNama = findViewById(R.id.tvNama);
        tvEmail = findViewById(R.id.tvEmail);
        tvTelepon = findViewById(R.id.tvTelepon);

        btnEdit = findViewById(R.id.btnEdit);
        btnLogout = findViewById(R.id.btnLogout);

        btnEdit.setOnClickListener(v -> {
            startActivity(new Intent(this, EditProfileActivity.class));
        });

        btnLogout.setOnClickListener(v -> {
            sessionManager.logout();

            Intent intent = new Intent(this, LoginActivity.class);
            intent.setFlags(
                    Intent.FLAG_ACTIVITY_NEW_TASK |
                            Intent.FLAG_ACTIVITY_CLEAR_TASK
            );

            startActivity(intent);
            finish();
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadProfile();
    }

    private void loadProfile() {
        String username = sessionManager.getUsername();

        Cursor cursor = databaseHelper.getUser(username);

        if (cursor != null && cursor.moveToFirst()) {
            int userIdx = cursor.getColumnIndex("username");
            if (userIdx != -1) {
                tvUsername.setText(cursor.getString(userIdx));
            }

            int namaIdx = cursor.getColumnIndex("nama");
            if (namaIdx == -1 || cursor.isNull(namaIdx) || cursor.getString(namaIdx).isEmpty()) {
                namaIdx = cursor.getColumnIndex("name");
            }
            if (namaIdx != -1 && !cursor.isNull(namaIdx)) {
                tvNama.setText(cursor.getString(namaIdx));
            }

            int emailIdx = cursor.getColumnIndex("email");
            if (emailIdx != -1 && !cursor.isNull(emailIdx)) {
                tvEmail.setText(cursor.getString(emailIdx));
            }

            int phoneIdx = cursor.getColumnIndex("nomor_telepon");
            if (phoneIdx == -1 || cursor.isNull(phoneIdx) || cursor.getString(phoneIdx).isEmpty()) {
                phoneIdx = cursor.getColumnIndex("phone");
            }
            if (phoneIdx != -1 && !cursor.isNull(phoneIdx)) {
                tvTelepon.setText(cursor.getString(phoneIdx));
            }

            cursor.close();
        } else {
            if (cursor != null) cursor.close();
            Toast.makeText(this, "Data profil tidak ditemukan",
                    Toast.LENGTH_SHORT).show();
        }
    }
}
