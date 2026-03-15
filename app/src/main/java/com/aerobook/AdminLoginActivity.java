package com.aerobook;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;

public class AdminLoginActivity extends AppCompatActivity {

    // Views
    ImageButton btnBack;
    EditText    etUsername;
    EditText    etPassword;
    EditText    etSecret;
    TextView    tvError;
    Button      btnAdminLogin;

    // DB
    DatabaseHelper db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_login);

        db = new DatabaseHelper(this);

        bindViews();
        setListeners();
    }

    // ── Bind Views ────────────────────────────────────────────────────
    private void bindViews() {
        btnBack      = findViewById(R.id.btnBack);
        etUsername   = findViewById(R.id.etUsername);
        etPassword   = findViewById(R.id.etPassword);
        etSecret     = findViewById(R.id.etSecret);
        tvError      = findViewById(R.id.tvError);
        btnAdminLogin= findViewById(R.id.btnAdminLogin);
    }

    // ── Listeners ─────────────────────────────────────────────────────
    private void setListeners() {

        btnBack.setOnClickListener(v -> finish());

        btnAdminLogin.setOnClickListener(v -> {
            if (validateInputs()) {
                attemptLogin();
            }
        });
    }

    // ── Validate fields ───────────────────────────────────────────────
    private boolean validateInputs() {
        hideError();

        String username = etUsername.getText().toString().trim();
        String password = etPassword.getText().toString().trim();
        String secret   = etSecret.getText().toString().trim();

        if (TextUtils.isEmpty(username) ||
                TextUtils.isEmpty(password) ||
                TextUtils.isEmpty(secret)) {
            showError("All fields are required");
            return false;
        }

        return true;
    }

    // ── Attempt admin login ───────────────────────────────────────────
    private void attemptLogin() {
        String username = etUsername.getText().toString().trim();
        String password = etPassword.getText().toString().trim();
        String secret   = etSecret.getText().toString().trim();

        // Disable button while checking
        btnAdminLogin.setEnabled(false);
        btnAdminLogin.setAlpha(0.6f);

        boolean valid = db.adminLogin(username, password, secret);

        if (valid) {
            saveAdminSession(username);
            Intent intent = new Intent(this, AdminDashboardActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP |
                    Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(intent);
            finish();
        } else {
            showError("Invalid credentials or secret code");
            btnAdminLogin.setEnabled(true);
            btnAdminLogin.setAlpha(1f);
        }
    }

    // ── Save admin session ────────────────────────────────────────────
    private void saveAdminSession(String username) {
        SharedPreferences prefs = getSharedPreferences("AeroSession", MODE_PRIVATE);
        prefs.edit()
                .putBoolean("is_admin",     true)
                .putString("admin_username", username)
                .apply();
    }

    // ── Show / hide error ─────────────────────────────────────────────
    private void showError(String message) {
        tvError.setText(message);
        tvError.setVisibility(View.VISIBLE);
    }

    private void hideError() {
        tvError.setVisibility(View.GONE);
    }
}