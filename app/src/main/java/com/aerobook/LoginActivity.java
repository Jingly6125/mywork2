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
import android.database.Cursor;
import androidx.appcompat.app.AppCompatActivity;

public class LoginActivity extends AppCompatActivity {

    // Views
    ImageButton btnBack;
    EditText    etEmail;
    EditText    etPassword;
    TextView    tvError;
    Button      btnLogin;
    Button      btnGoToRegister;

    // DB
    DatabaseHelper db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        db = new DatabaseHelper(this);

        bindViews();
        setListeners();
    }

    // ── Bind Views ────────────────────────────────────────────────────
    private void bindViews() {
        btnBack         = findViewById(R.id.btnBack);
        etEmail         = findViewById(R.id.etEmail);
        etPassword      = findViewById(R.id.etPassword);
        tvError         = findViewById(R.id.tvError);
        btnLogin        = findViewById(R.id.btnLogin);
        btnGoToRegister = findViewById(R.id.btnGoToRegister);
    }

    // ── Listeners ─────────────────────────────────────────────────────
    private void setListeners() {

        btnBack.setOnClickListener(v -> finish());

        btnGoToRegister.setOnClickListener(v -> {
            startActivity(new Intent(this, RegisterActivity.class));
        });

        btnLogin.setOnClickListener(v -> {
            if (validateInputs()) {
                attemptLogin();
            }
        });
    }

    // ── Validate inputs ───────────────────────────────────────────────
    private boolean validateInputs() {
        hideError();

        String email    = etEmail.getText().toString().trim();
        String password = etPassword.getText().toString().trim();

        if (TextUtils.isEmpty(email)) {
            showError("Please enter your email address");
            return false;
        }

        if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            showError("Enter a valid email address");
            return false;
        }

        if (TextUtils.isEmpty(password)) {
            showError("Please enter your password");
            return false;
        }

        return true;
    }

    // ── Attempt login ─────────────────────────────────────────────────
    private void attemptLogin() {
        String email    = etEmail.getText().toString().trim();
        String password = etPassword.getText().toString().trim();

        // Disable button while checking
        btnLogin.setEnabled(false);
        btnLogin.setAlpha(0.6f);

        Cursor c = db.loginUser(email, password);

        if (c != null && c.moveToFirst()) {

            // Read user data
            int    userId   = c.getInt(c.getColumnIndexOrThrow(DatabaseHelper.COL_USER_ID));
            String userName = c.getString(c.getColumnIndexOrThrow(DatabaseHelper.COL_USER_NAME));
            String userEmail= c.getString(c.getColumnIndexOrThrow(DatabaseHelper.COL_USER_EMAIL));
            c.close();

            // Save session
            saveUserSession(userId, userName, userEmail);

            // Go to dashboard
            Intent intent = new Intent(this, DashboardActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP |
                    Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(intent);
            finish();

        } else {
            if (c != null) c.close();
            showError("Invalid email or password");
            btnLogin.setEnabled(true);
            btnLogin.setAlpha(1f);
        }
    }

    // ── Save user session to SharedPreferences ────────────────────────
    private void saveUserSession(int userId, String userName, String userEmail) {
        SharedPreferences prefs = getSharedPreferences("AeroSession", MODE_PRIVATE);
        prefs.edit()
                .putInt("user_id",      userId)
                .putString("user_name",  userName)
                .putString("user_email", userEmail)
                .putBoolean("is_admin",  false)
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