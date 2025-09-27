package com.example.bantuyaallah.activity;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.example.bantuyaallah.R;
import com.example.bantuyaallah.database.DatabaseHelper;
import com.example.bantuyaallah.model.User;

public class RegisterActivity extends AppCompatActivity {
    private EditText etUsername, etPassword, etEmail, etConfirmPassword;
    private Button btnRegister;
    private TextView tvLogin;
    private DatabaseHelper databaseHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        databaseHelper = new DatabaseHelper(this);

        initViews();
        setupClickListeners();
    }

    private void initViews() {
        etUsername = findViewById(R.id.etUsername);
        etPassword = findViewById(R.id.etPassword);
        etConfirmPassword = findViewById(R.id.etConfirmPassword);
        etEmail = findViewById(R.id.etEmail);
        btnRegister = findViewById(R.id.btnRegister);
        tvLogin = findViewById(R.id.tvLogin);
    }

    private void setupClickListeners() {
        btnRegister.setOnClickListener(v -> registerUser());
        tvLogin.setOnClickListener(v -> {
            finish(); // Kembali ke LoginActivity
        });
    }

    private void registerUser() {
        String username = etUsername.getText().toString().trim();
        String password = etPassword.getText().toString().trim();
        String confirmPassword = etConfirmPassword.getText().toString().trim();
        String email = etEmail.getText().toString().trim();

        if (username.isEmpty() || password.isEmpty() || confirmPassword.isEmpty() || email.isEmpty()) {
            Toast.makeText(this, "Harap isi semua field", Toast.LENGTH_SHORT).show();
            return;
        }

        if (!password.equals(confirmPassword)) {
            Toast.makeText(this, "Password tidak cocok", Toast.LENGTH_SHORT).show();
            return;
        }

        if (databaseHelper.checkUsername(username)) {
            Toast.makeText(this, "Username sudah digunakan", Toast.LENGTH_SHORT).show();
            return;
        }

        User user = new User(username, password, email);
        if (databaseHelper.addUser(user)) {
            Toast.makeText(this, "Registrasi berhasil", Toast.LENGTH_SHORT).show();
            finish(); // Kembali ke LoginActivity setelah registrasi berhasil
        } else {
            Toast.makeText(this, "Registrasi gagal", Toast.LENGTH_SHORT).show();
        }
    }
}