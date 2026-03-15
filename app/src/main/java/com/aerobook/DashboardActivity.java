package com.aerobook;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import java.util.Calendar;

public class DashboardActivity extends AppCompatActivity {

    TextView tvGreeting, tvUserName, tvNoBookings;
    Button btnLogout, btnSearchFlight;
    LinearLayout cardSearch, cardTrack, bookingsContainer;
    DatabaseHelper db;
    SharedPreferences prefs;
    int userId;
    String userName;

    @SuppressLint("MissingInflatedId")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_dashboard);

        db            = new DatabaseHelper(this);
        prefs         = getSharedPreferences("AeroSession", MODE_PRIVATE);
        userId        = prefs.getInt("user_id", -1);
        userName      = prefs.getString("user_name", "Passenger");

        tvGreeting        = findViewById(R.id.tvGreeting);
        tvUserName        = findViewById(R.id.tvUserName);
        tvNoBookings      = findViewById(R.id.tvNoBookings);
        btnLogout         = findViewById(R.id.btnLogout);
        btnSearchFlight   = findViewById(R.id.btnSearchFlight);
        cardSearch        = findViewById(R.id.cardSearch);
        cardTrack         = findViewById(R.id.cardTrack);
        bookingsContainer = findViewById(R.id.bookingsContainer);

        // Set greeting based on time
        int hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY);
        String greeting = hour < 12 ? "Good Morning," : hour < 17 ? "Good Afternoon," : "Good Evening,";
        tvGreeting.setText(greeting);
        tvUserName.setText(userName);

        // Actions
        btnSearchFlight.setOnClickListener(v -> startActivity(new Intent(this, FlightSearchActivity.class)));
        cardSearch.setOnClickListener(v -> startActivity(new Intent(this, FlightSearchActivity.class)));
        cardTrack.setOnClickListener(v -> startActivity(new Intent(this, FlightTrackingActivity.class)));

        btnLogout.setOnClickListener(v -> {
            prefs.edit().clear().apply();
            Intent intent = new Intent(this, SplashActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
        });

        loadBookings();
    }

    @Override
    protected void onResume() {
        super.onResume();
        bookingsContainer.removeAllViews();
        loadBookings();
    }

    private void loadBookings() {
        Cursor c = db.getBookingsByUser(userId);
        if (c == null || c.getCount() == 0) {
            tvNoBookings.setVisibility(View.VISIBLE);
            return;
        }
        tvNoBookings.setVisibility(View.GONE);

        while (c.moveToNext()) {
            String ref       = c.getString(c.getColumnIndexOrThrow("booking_ref"));
            String flightNo  = c.getString(c.getColumnIndexOrThrow("flight_no"));
            String from      = c.getString(c.getColumnIndexOrThrow("origin"));
            String to        = c.getString(c.getColumnIndexOrThrow("destination"));
            String date      = c.getString(c.getColumnIndexOrThrow("flight_date"));
            String dep       = c.getString(c.getColumnIndexOrThrow("departure_time"));
            int    seats     = c.getInt(c.getColumnIndexOrThrow("seats_booked"));
            double total     = c.getDouble(c.getColumnIndexOrThrow("total_price"));
            String status    = c.getString(c.getColumnIndexOrThrow("payment_status"));

            View card = buildBookingCard(ref, flightNo, from, to, date, dep, seats, total, status);
            bookingsContainer.addView(card);
        }
        c.close();
    }

    private View buildBookingCard(String ref, String flightNo, String from, String to,
                                  String date, String dep, int seats, double total, String status) {
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(40, 32, 40, 32);
        card.setBackground(getDrawable(R.drawable.card_bg));
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        params.setMargins(0, 0, 0, 20);
        card.setLayoutParams(params);

        // Ref + status row
        LinearLayout row1 = new LinearLayout(this);
        row1.setOrientation(LinearLayout.HORIZONTAL);

        TextView tvRef = new TextView(this);
        tvRef.setText("Ref: " + ref);
        tvRef.setTextColor(Color.parseColor("#90E0EF"));
        tvRef.setTextSize(12);
        tvRef.setLayoutParams(new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1));
        row1.addView(tvRef);

        TextView tvStatus = new TextView(this);
        tvStatus.setText(status);
        tvStatus.setTextColor("PAID".equals(status) ? Color.parseColor("#06D6A0") : Color.parseColor("#FFD166"));
        tvStatus.setTextSize(12);
        row1.addView(tvStatus);
        card.addView(row1);

        // Route
        TextView tvRoute = new TextView(this);
        tvRoute.setText(from + "  →  " + to);
        tvRoute.setTextColor(Color.WHITE);
        tvRoute.setTextSize(18);
        tvRoute.setTypeface(null, android.graphics.Typeface.BOLD);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        lp.topMargin = 12;
        tvRoute.setLayoutParams(lp);
        card.addView(tvRoute);

        // Details
        TextView tvDetails = new TextView(this);
        tvDetails.setText(flightNo + " · " + date + " · " + dep + " · " + seats + " seat(s) · KES " + String.format("%.0f", total));
        tvDetails.setTextColor(Color.parseColor("#8899AA"));
        tvDetails.setTextSize(12);
        LinearLayout.LayoutParams lp2 = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        lp2.topMargin = 6;
        tvDetails.setLayoutParams(lp2);
        card.addView(tvDetails);

        return card;
    }
}