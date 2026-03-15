package com.aerobook;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Button;
import androidx.appcompat.app.AppCompatActivity;

public class AdminDashboardActivity extends AppCompatActivity {

    // Views
    TextView     tvTotalFlights;
    TextView     tvTotalBookings;
    LinearLayout cardAddFlight;
    LinearLayout cardViewBookings;
    LinearLayout cardManageFlights;
    Button       btnAdminLogout;

    // DB
    DatabaseHelper db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_dashboard);

        db = new DatabaseHelper(this);

        bindViews();
        setListeners();
        loadStats();
    }

    // ── Resume refresh stats when coming back ─────────────────────────
    @Override
    protected void onResume() {
        super.onResume();
        loadStats();
    }

    // ── Bind Views ────────────────────────────────────────────────────
    private void bindViews() {
        tvTotalFlights   = findViewById(R.id.tvTotalFlights);
        tvTotalBookings  = findViewById(R.id.tvTotalBookings);
        cardAddFlight    = findViewById(R.id.cardAddFlight);
        cardViewBookings = findViewById(R.id.cardViewBookings);
        cardManageFlights= findViewById(R.id.cardManageFlights);
        btnAdminLogout   = findViewById(R.id.btnAdminLogout);
    }

    // ── Listeners ─────────────────────────────────────────────────────
    private void setListeners() {

        // Add Flight
        cardAddFlight.setOnClickListener(v -> {
            startActivity(new Intent(this, AddFlightActivity.class));
        });

        // View Bookings
        cardViewBookings.setOnClickListener(v -> {
            startActivity(new Intent(this, ViewBookingsActivity.class));
        });

        // Manage Flights
        cardManageFlights.setOnClickListener(v -> {
            startActivity(new Intent(this, ManageFlightsActivity.class));
        });

        // Logout
        btnAdminLogout.setOnClickListener(v -> {
            clearAdminSession();
            Intent intent = new Intent(this, SplashActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP |
                    Intent.FLAG_ACTIVITY_NEW_TASK  |
                    Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
        });
    }

    // ── Load stats from DB ────────────────────────────────────────────
    private void loadStats() {
        int totalFlights  = db.getTotalFlights();
        int totalBookings = db.getTotalBookings();

        tvTotalFlights.setText(String.valueOf(totalFlights));
        tvTotalBookings.setText(String.valueOf(totalBookings));
    }

    // ── Clear admin session ───────────────────────────────────────────
    private void clearAdminSession() {
        SharedPreferences prefs = getSharedPreferences("AeroSession", MODE_PRIVATE);
        prefs.edit().clear().apply();
    }
}