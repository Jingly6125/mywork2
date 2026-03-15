package com.aerobook;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;

public class FlightConfirmationActivity extends AppCompatActivity {

    // Views
    TextView tvBookingRef;
    TextView tvFrom;
    TextView tvTo;
    TextView tvDepTime;
    TextView tvArrTime;
    TextView tvFlightNo;
    TextView tvDate;
    TextView tvSeats;
    TextView tvPhone;
    TextView tvTotal;
    Button   btnGoToDashboard;
    Button   btnTrackFlight;

    // Data from MpesaPaymentActivity
    String bookingRef;
    String flightNo;
    String from;
    String to;
    String date;
    String dep;
    String arr;
    int    seats;
    String phone;
    double total;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_flight_confirmation);

        getIntentData();
        bindViews();
        populateData();
        setListeners();
    }

    // ── Get data passed from MpesaPaymentActivity ─────────────────────
    private void getIntentData() {
        Intent i  = getIntent();
        bookingRef = i.getStringExtra("booking_ref");
        flightNo   = i.getStringExtra("flight_no");
        from       = i.getStringExtra("from");
        to         = i.getStringExtra("to");
        date       = i.getStringExtra("date");
        dep        = i.getStringExtra("dep");
        arr        = i.getStringExtra("arr");
        seats      = i.getIntExtra("seats", 1);
        phone      = i.getStringExtra("phone");
        total      = i.getDoubleExtra("total", 0);
    }

    // ── Bind Views ────────────────────────────────────────────────────
    private void bindViews() {
        tvBookingRef     = findViewById(R.id.tvBookingRef);
        tvFrom           = findViewById(R.id.tvFrom);
        tvTo             = findViewById(R.id.tvTo);
        tvDepTime        = findViewById(R.id.tvDepTime);
        tvArrTime        = findViewById(R.id.tvArrTime);
        tvFlightNo       = findViewById(R.id.tvFlightNo);
        tvDate           = findViewById(R.id.tvDate);
        tvSeats          = findViewById(R.id.tvSeats);
        tvPhone          = findViewById(R.id.tvPhone);
        tvTotal          = findViewById(R.id.tvTotal);
        btnGoToDashboard = findViewById(R.id.btnGoToDashboard);
        btnTrackFlight   = findViewById(R.id.btnTrackFlight);
    }

    // ── Populate all views with booking data ──────────────────────────
    private void populateData() {
        tvBookingRef.setText(bookingRef);
        tvFrom.setText(from);
        tvTo.setText(to);
        tvDepTime.setText(dep);
        tvArrTime.setText(arr);
        tvFlightNo.setText(flightNo);
        tvDate.setText(date);
        tvSeats.setText(String.valueOf(seats));
        tvPhone.setText(phone);
        tvTotal.setText("KES " + String.format("%,.0f", total));
    }

    // ── Listeners ─────────────────────────────────────────────────────
    private void setListeners() {

        // Go to Dashboard — clear back stack so user cannot go back to payment
        btnGoToDashboard.setOnClickListener(v -> {
            Intent intent = new Intent(this, DashboardActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP |
                    Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(intent);
            finish();
        });

        // Track this flight
        btnTrackFlight.setOnClickListener(v -> {
            Intent intent = new Intent(this, FlightTrackingActivity.class);
            intent.putExtra("flight_no", flightNo);
            startActivity(intent);
        });
    }

    // ── Prevent going back to payment screen ──────────────────────────
    @SuppressLint("GestureBackNavigation")
    @Override
    public void onBackPressed() {
        super.onBackPressed();
        Intent intent = new Intent(this, DashboardActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP |
                Intent.FLAG_ACTIVITY_NEW_TASK);
        startActivity(intent);
        finish();
    }
}