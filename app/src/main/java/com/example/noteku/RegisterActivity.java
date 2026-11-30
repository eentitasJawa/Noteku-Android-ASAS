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

    private EditText etName, etUsername, etEmail;
    private EditText etPassword, etConfirmPassword;
    private Button btnRegister;
    private TextView tvLogin;

    private DatabaseHelper databaseHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        databaseHelper = new DatabaseHelper(this);

        etName = findViewById(R.id.etName);
        etUsername = findViewById(R.id.etUsername);
        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        etConfirmPassword = findViewById(R.id.etConfirmPassword);

        btnRegister = findViewById(R.id.btnRegister);
        tvLogin = findViewById(R.id.tvLogin);

        btnRegister.setOnClickListener(v -> registerUser());

        tvLogin.setOnClickListener(v -> {
            startActivity(new Intent(this, LoginActivity.class));
            finish();
        });
    }

    private void registerUser() {
        String name = etName.getText().toString().trim();
        String username = etUsername.getText().toString().trim();
        String email = etEmail.getText().toString().trim().toLowerCase();
        String password = etPassword.getText().toString();
        String confirmPassword = etConfirmPassword.getText().toString();

        if (name.isEmpty() || username.isEmpty() ||
                email.isEmpty() || password.isEmpty() ||
                confirmPassword.isEmpty()) {
            Toast.makeText(this,
                    "Semua kolom wajib diisi",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        if (username.contains(" ")) {
            etUsername.setError("Username tidak boleh memakai spasi");
            return;
        }

        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()
                || !email.endsWith("@email.com")) {
            etEmail.setError("Email harus menggunakan @email.com");
            return;
        }

        if (password.length() < 8) {
            etPassword.setError("Password minimal 8 karakter");
            return;
        }

        if (!password.equals(confirmPassword)) {
            etConfirmPassword.setError("Password tidak cocok");
            return;
        }

        if (databaseHelper.isEmailRegistered(email)) {
            etEmail.setError("Email sudah terdaftar");
            return;
        }

        if (databaseHelper.isUsernameRegistered(username)) {
            etUsername.setError("Username sudah digunakan");
            return;
        }

        String passwordHash = DatabaseHelper.hashPassword(password);

        boolean success = databaseHelper.registerUser(
                name,
                username,
                email,
                passwordHash
        );

        if (success) {
            Toast.makeText(this,
                    "Registrasi berhasil! Silakan login.",
                    Toast.LENGTH_LONG).show();

            startActivity(new Intent(this, LoginActivity.class));
            finish();

        } else {
            Toast.makeText(this,
                    "Registrasi gagal. Silakan coba lagi.",
                    Toast.LENGTH_SHORT).show();
        }
    }
}
