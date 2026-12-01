package com.example.noteku;

import android.content.Intent;
import android.os.Bundle;
import android.util.Patterns;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class RegisterActivity extends AppCompatActivity {

    private EditText etUsername, etNama, etTelepon, etEmail, etPassword;
    private Button btnRegister;
    private TextView tvLogin;

    private DatabaseHelper databaseHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        databaseHelper = new DatabaseHelper(this);

        etUsername = findViewById(R.id.etUsername);
        etNama = findViewById(R.id.etNama);
        etTelepon = findViewById(R.id.etTelepon);
        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        btnRegister = findViewById(R.id.btnRegister);
        tvLogin = findViewById(R.id.tvLogin);

        btnRegister.setOnClickListener(v -> register());

        if (tvLogin != null) {
            tvLogin.setOnClickListener(v -> finish());
        }
    }

    private void register() {
        String username = etUsername.getText().toString().trim();
        String nama = etNama.getText().toString().trim();
        String telepon = etTelepon.getText().toString().trim();
        String email = etEmail.getText().toString().trim();
        String password = etPassword.getText().toString();

        if (username.isEmpty() || nama.isEmpty() || telepon.isEmpty() ||
                email.isEmpty() || password.isEmpty()) {

            Toast.makeText(this, "Semua kolom wajib diisi",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        if (username.contains(" ")) {
            etUsername.setError("Username tidak boleh mengandung spasi");
            etUsername.requestFocus();
            return;
        }

        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            etEmail.setError("Format email tidak valid");
            etEmail.requestFocus();
            return;
        }

        if (telepon.length() < 9) {
            etTelepon.setError("Nomor telepon minimal 9 digit");
            etTelepon.requestFocus();
            return;
        }

        if (password.length() < 4) {
            etPassword.setError("Password minimal 4 karakter");
            etPassword.requestFocus();
            return;
        }

        if (databaseHelper.isUsernameRegistered(username)) {
            etUsername.setError("Username sudah digunakan");
            etUsername.requestFocus();
            return;
        }

        if (databaseHelper.isEmailRegistered(email)) {
            etEmail.setError("Email sudah terdaftar");
            etEmail.requestFocus();
            return;
        }

        boolean success = databaseHelper.registerUser(
                username, nama, email, password, telepon
        );

        if (success) {
            Toast.makeText(this, "Registrasi berhasil! Silakan login.",
                    Toast.LENGTH_LONG).show();
            finish();
        } else {
            Toast.makeText(this,
                    "Registrasi gagal. Silakan coba lagi.",
                    Toast.LENGTH_SHORT).show();
        }
    }
}
