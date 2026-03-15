package com.aerobook;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.animation.AlphaAnimation;
import android.view.animation.Animation;
import android.view.animation.TranslateAnimation;
import android.widget.Button;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;

public class SplashActivity extends AppCompatActivity {

    // Views
    TextView tvAppName;
    TextView tvTagline;
    Button   btnPassengerLogin;
    Button   btnCreateAccount;
    Button   btnAdminPortal;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);

        checkExistingSession();
        bindViews();
        startAnimations();
        setListeners();
    }

    // ── Check if user is already logged in ────────────────────────────
    private void checkExistingSession() {
        SharedPreferences prefs = getSharedPreferences("AeroSession", MODE_PRIVATE);

        boolean isAdmin  = prefs.getBoolean("is_admin",  false);
        int     userId   = prefs.getInt("user_id",       -1);

        if (isAdmin) {
            // Admin already logged in
            startActivity(new Intent(this, AdminDashboardActivity.class));
            finish();
            return;
        }

        if (userId != -1) {
            // Passenger already logged in
            startActivity(new Intent(this, DashboardActivity.class));
            finish();
        }
    }

    // ── Bind Views ────────────────────────────────────────────────────
    private void bindViews() {
        tvAppName         = findViewById(R.id.tvAppName);
        tvTagline         = findViewById(R.id.tvTagline);
        btnPassengerLogin = findViewById(R.id.btnPassengerLogin);
        btnCreateAccount  = findViewById(R.id.btnCreateAccount);
        btnAdminPortal    = findViewById(R.id.btnAdminPortal);
    }

    // ── Entrance animations ───────────────────────────────────────────
    private void startAnimations() {

        // App name — fade in + slide down
        AlphaAnimation fadeIn = new AlphaAnimation(0f, 1f);
        fadeIn.setDuration(800);
        fadeIn.setFillAfter(true);

        TranslateAnimation slideDown = new TranslateAnimation(0, 0, -60, 0);
        slideDown.setDuration(800);
        slideDown.setFillAfter(true);

        android.view.animation.AnimationSet nameAnim =
                new android.view.animation.AnimationSet(true);
        nameAnim.addAnimation(fadeIn);
        nameAnim.addAnimation(slideDown);
        tvAppName.startAnimation(nameAnim);

        // Tagline — fade in with delay
        AlphaAnimation taglineFade = new AlphaAnimation(0f, 1f);
        taglineFade.setDuration(800);
        taglineFade.setStartOffset(400);
        taglineFade.setFillAfter(true);
        tvTagline.startAnimation(taglineFade);

        // Buttons — fade in with longer delay
        AlphaAnimation btnFade = new AlphaAnimation(0f, 1f);
        btnFade.setDuration(600);
        btnFade.setStartOffset(700);
        btnFade.setFillAfter(true);
        btnPassengerLogin.startAnimation(btnFade);

        AlphaAnimation btnFade2 = new AlphaAnimation(0f, 1f);
        btnFade2.setDuration(600);
        btnFade2.setStartOffset(900);
        btnFade2.setFillAfter(true);
        btnCreateAccount.startAnimation(btnFade2);

        AlphaAnimation btnFade3 = new AlphaAnimation(0f, 1f);
        btnFade3.setDuration(600);
        btnFade3.setStartOffset(1100);
        btnFade3.setFillAfter(true);
        btnAdminPortal.startAnimation(btnFade3);
    }

    // ── Listeners ─────────────────────────────────────────────────────
    private void setListeners() {

        // Passenger Login
        btnPassengerLogin.setOnClickListener(v -> {
            startActivity(new Intent(this, LoginActivity.class));
        });

        // Create Account
        btnCreateAccount.setOnClickListener(v -> {
            startActivity(new Intent(this, RegisterActivity.class));
        });

        // Admin Portal
        btnAdminPortal.setOnClickListener(v -> {
            startActivity(new Intent(this, AdminLoginActivity.class));
        });
    }

    // ── Prevent going back to splash from dashboard ───────────────────
    @SuppressLint("GestureBackNavigation")
    @Override
    public void onBackPressed() {
        super.onBackPressed();
        finishAffinity();
    }
}