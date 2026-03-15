package com.aerobook;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;

public class RegisterActivity extends AppCompatActivity {

    // Views
    ImageButton btnBack;
    EditText    etFullName;
    EditText    etEmail;
    EditText    etPhone;
    EditText    etPassword;
    EditText    etConfirmPassword;
    TextView    tvError;
    Button      btnRegister;
    Button      btnGoToLogin;

    // DB
    DatabaseHelper db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        db = new DatabaseHelper(this);

        bindViews();
        setListeners();
    }

    // ── Bind Views ────────────────────────────────────────────────────
    private void bindViews() {
        btnBack           = findViewById(R.id.btnBack);
        etFullName        = findViewById(R.id.etFullName);
        etEmail           = findViewById(R.id.etEmail);
        etPhone           = findViewById(R.id.etPhone);
        etPassword        = findViewById(R.id.etPassword);
        etConfirmPassword = findViewById(R.id.etConfirmPassword);
        tvError           = findViewById(R.id.tvError);
        btnRegister       = findViewById(R.id.btnRegister);
        btnGoToLogin      = findViewById(R.id.btnGoToLogin);
    }

    // ── Listeners ─────────────────────────────────────────────────────
    private void setListeners() {

        btnBack.setOnClickListener(v -> finish());

        btnGoToLogin.setOnClickListener(v -> {
            startActivity(new Intent(this, LoginActivity.class));
            finish();
        });

        btnRegister.setOnClickListener(v -> {
            if (validateInputs()) {
                attemptRegister();
            }
        });
    }

    // ── Validate all fields ───────────────────────────────────────────
    private boolean validateInputs() {
        hideError();

        String name     = etFullName.getText().toString().trim();
        String email    = etEmail.getText().toString().trim();
        String phone    = etPhone.getText().toString().trim();
        String password = etPassword.getText().toString().trim();
        String confirm  = etConfirmPassword.getText().toString().trim();

        // Check empty fields
        if (TextUtils.isEmpty(name)  ||
                TextUtils.isEmpty(email) ||
                TextUtils.isEmpty(phone) ||
                TextUtils.isEmpty(password) ||
                TextUtils.isEmpty(confirm)) {
            showError("All fields are required");
            return false;
        }

        // Check name has at least 2 words
        if (!name.contains(" ")) {
            showError("Please enter your full name e.g. John Doe");
            return false;
        }

        // Check valid email
        if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            showError("Enter a valid email address");
            return false;
        }

        // Check phone length
        if (phone.length() < 10) {
            showError("Enter a valid phone number e.g. 07XXXXXXXX");
            return false;
        }

        // Check password length
        if (password.length() < 6) {
            showError("Password must be at least 6 characters");
            return false;
        }

        // Check passwords match
        if (!password.equals(confirm)) {
            showError("Passwords do not match");
            return false;
        }

        return true;
    }

    // ── Attempt registration ──────────────────────────────────────────
    private void attemptRegister() {
        String name     = etFullName.getText().toString().trim();
        String email    = etEmail.getText().toString().trim();
        String phone    = etPhone.getText().toString().trim();
        String password = etPassword.getText().toString().trim();

        // Disable button to prevent double submit
        btnRegister.setEnabled(false);
        btnRegister.setAlpha(0.6f);

        // Check if email already exists
        if (db.emailExists(email)) {
            showError("An account with this email already exists");
            btnRegister.setEnabled(true);
            btnRegister.setAlpha(1f);
            return;
        }

        // Register user
        boolean success = db.registerUser(name, email, phone, password);

        if (success) {
            android.widget.Toast.makeText(this,
                    "Account created successfully! Please sign in.",
                    android.widget.Toast.LENGTH_SHORT).show();

            Intent intent = new Intent(this, LoginActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
            startActivity(intent);
            finish();

        } else {
            showError("Registration failed. Please try again.");
            btnRegister.setEnabled(true);
            btnRegister.setAlpha(1f);
        }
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