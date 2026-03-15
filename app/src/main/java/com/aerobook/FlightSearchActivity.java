package com.aerobook;

import android.content.Intent;
import android.database.Cursor;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;

public class FlightSearchActivity extends AppCompatActivity {

    // Views
    ImageButton  btnBack;
    EditText     etFrom;
    EditText     etTo;
    EditText     etDate;
    Button       btnSearch;
    TextView     tvResultCount;
    LinearLayout layoutResults;
    LinearLayout layoutNoResults;

    // Popular route cards
    LinearLayout routeNboMba;
    LinearLayout routeMbaNbo;
    LinearLayout routeNboKis;
    LinearLayout routeNboEbb;

    // DB
    DatabaseHelper db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_flight_search);

        db = new DatabaseHelper(this);

        bindViews();
        setListeners();
    }

    // ── Bind Views ────────────────────────────────────────────────────
    private void bindViews() {
        btnBack        = findViewById(R.id.btnBack);
        etFrom         = findViewById(R.id.etFrom);
        etTo           = findViewById(R.id.etTo);
        etDate         = findViewById(R.id.etDate);
        btnSearch      = findViewById(R.id.btnSearch);
        tvResultCount  = findViewById(R.id.tvResultCount);
        layoutResults  = findViewById(R.id.layoutResults);
        layoutNoResults= findViewById(R.id.layoutNoResults);
        routeNboMba    = findViewById(R.id.routeNboMba);
        routeMbaNbo    = findViewById(R.id.routeMbaNbo);
        routeNboKis    = findViewById(R.id.routeNboKis);
        routeNboEbb    = findViewById(R.id.routeNboEbb);
    }

    // ── Listeners ─────────────────────────────────────────────────────
    private void setListeners() {

        btnBack.setOnClickListener(v -> finish());

        // Search button
        btnSearch.setOnClickListener(v -> {
            if (validateInputs()) {
                performSearch(
                        etFrom.getText().toString().trim().toUpperCase(),
                        etTo.getText().toString().trim().toUpperCase(),
                        etDate.getText().toString().trim()
                );
            }
        });

        // Popular route chips — auto fill fields and search
        routeNboMba.setOnClickListener(v -> quickSearch("NBO", "MBA"));
        routeMbaNbo.setOnClickListener(v -> quickSearch("MBA", "NBO"));
        routeNboKis.setOnClickListener(v -> quickSearch("NBO", "KIS"));
        routeNboEbb.setOnClickListener(v -> quickSearch("NBO", "EBB"));
    }

    // ── Quick search from popular route cards ─────────────────────────
    private void quickSearch(String from, String to) {
        etFrom.setText(from);
        etTo.setText(to);

        // If date is empty set today as default
        if (TextUtils.isEmpty(etDate.getText().toString().trim())) {
            String today = new java.text.SimpleDateFormat(
                    "yyyy-MM-dd", java.util.Locale.getDefault())
                    .format(new java.util.Date());
            etDate.setText(today);
        }

        if (validateInputs()) {
            performSearch(from, to, etDate.getText().toString().trim());
        }
    }

    // ── Validate inputs ───────────────────────────────────────────────
    private boolean validateInputs() {
        String from = etFrom.getText().toString().trim();
        String to   = etTo.getText().toString().trim();
        String date = etDate.getText().toString().trim();

        if (TextUtils.isEmpty(from) ||
                TextUtils.isEmpty(to)   ||
                TextUtils.isEmpty(date)) {
            showToast("Please fill in all fields");
            return false;
        }

        if (from.equalsIgnoreCase(to)) {
            showToast("Origin and destination cannot be the same");
            return false;
        }

        if (!date.matches("\\d{4}-\\d{2}-\\d{2}")) {
            showToast("Date must be in format YYYY-MM-DD");
            return false;
        }

        return true;
    }

    // ── Perform search ────────────────────────────────────────────────
    private void performSearch(String from, String to, String date) {

        // Clear previous results
        layoutResults.removeAllViews();
        layoutNoResults.setVisibility(View.GONE);
        tvResultCount.setText("");

        Cursor c = db.searchFlights(from, to, date);

        if (c == null || c.getCount() == 0) {
            layoutNoResults.setVisibility(View.VISIBLE);
            tvResultCount.setText("0 flights found");
            if (c != null) c.close();
            return;
        }

        tvResultCount.setText(c.getCount() + " flight(s) found");

        while (c.moveToNext()) {
            int    flightId = c.getInt(c.getColumnIndexOrThrow(DatabaseHelper.COL_FLIGHT_ID));
            String flightNo = c.getString(c.getColumnIndexOrThrow(DatabaseHelper.COL_FLIGHT_NO));
            String fFrom    = c.getString(c.getColumnIndexOrThrow(DatabaseHelper.COL_FLIGHT_FROM));
            String fTo      = c.getString(c.getColumnIndexOrThrow(DatabaseHelper.COL_FLIGHT_TO));
            String fDate    = c.getString(c.getColumnIndexOrThrow(DatabaseHelper.COL_FLIGHT_DATE));
            String dep      = c.getString(c.getColumnIndexOrThrow(DatabaseHelper.COL_FLIGHT_DEP));
            String arr      = c.getString(c.getColumnIndexOrThrow(DatabaseHelper.COL_FLIGHT_ARR));
            int    seats    = c.getInt(c.getColumnIndexOrThrow(DatabaseHelper.COL_FLIGHT_SEATS));
            double price    = c.getDouble(c.getColumnIndexOrThrow(DatabaseHelper.COL_FLIGHT_PRICE));
            String status   = c.getString(c.getColumnIndexOrThrow(DatabaseHelper.COL_FLIGHT_STATUS));

            addFlightCard(flightId, flightNo, fFrom, fTo,
                    fDate, dep, arr, seats, price, status);
        }

        c.close();
    }

    // ── Build and add a flight result card dynamically ─────────────────
    private void addFlightCard(int flightId, String flightNo, String from,
                               String to, String date, String dep, String arr,
                               int seats, double price, String status) {

        // Create card container
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setBackgroundResource(R.drawable.card_bg);
        card.setPadding(dp(16), dp(16), dp(16), dp(16));

        LinearLayout.LayoutParams cardParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT);
        cardParams.setMargins(0, 0, 0, dp(12));
        card.setLayoutParams(cardParams);

        // Flight No + status row
        LinearLayout topRow = new LinearLayout(this);
        topRow.setOrientation(LinearLayout.HORIZONTAL);
        topRow.setWeightSum(1);

        TextView tvNo = new TextView(this);
        tvNo.setText(flightNo);
        tvNo.setTextColor(getColor(R.color.sky_blue));
        tvNo.setTextSize(17);
        tvNo.setTypeface(null, android.graphics.Typeface.BOLD);
        LinearLayout.LayoutParams noParams = new LinearLayout.LayoutParams(
                0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
        tvNo.setLayoutParams(noParams);
        topRow.addView(tvNo);

        TextView tvStatus = new TextView(this);
        tvStatus.setText(status);
        tvStatus.setTextColor(getColor(R.color.white));
        tvStatus.setTextSize(11);
        tvStatus.setTypeface(null, android.graphics.Typeface.BOLD);
        tvStatus.setBackgroundResource(R.drawable.badge_info_bg);
        tvStatus.setPadding(dp(12), dp(4), dp(12), dp(4));
        topRow.addView(tvStatus);

        card.addView(topRow);

        // Route
        TextView tvRoute = new TextView(this);
        tvRoute.setText(from + "  \u2708  " + to);
        tvRoute.setTextColor(getColor(R.color.white));
        tvRoute.setTextSize(20);
        tvRoute.setTypeface(null, android.graphics.Typeface.BOLD);
        tvRoute.setPadding(0, dp(8), 0, 0);
        card.addView(tvRoute);

        // Date + times
        TextView tvMeta = new TextView(this);
        tvMeta.setText(date + "   |   " + dep + " – " + arr);
        tvMeta.setTextColor(getColor(R.color.sky_light));
        tvMeta.setTextSize(12);
        tvMeta.setPadding(0, dp(6), 0, 0);
        card.addView(tvMeta);

        // Seats + price row
        LinearLayout infoRow = new LinearLayout(this);
        infoRow.setOrientation(LinearLayout.HORIZONTAL);
        infoRow.setPadding(0, dp(10), 0, 0);

        TextView tvSeatsLabel = new TextView(this);
        tvSeatsLabel.setText("Seats available: ");
        tvSeatsLabel.setTextColor(getColor(R.color.gray_mid));
        tvSeatsLabel.setTextSize(12);
        infoRow.addView(tvSeatsLabel);

        TextView tvSeats = new TextView(this);
        tvSeats.setText(String.valueOf(seats));
        tvSeats.setTextColor(getColor(R.color.success));
        tvSeats.setTextSize(12);
        tvSeats.setTypeface(null, android.graphics.Typeface.BOLD);
        LinearLayout.LayoutParams seatsParams = new LinearLayout.LayoutParams(
                0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
        tvSeats.setLayoutParams(seatsParams);
        infoRow.addView(tvSeats);

        TextView tvPrice = new TextView(this);
        tvPrice.setText("KES " + String.format("%,.0f", price));
        tvPrice.setTextColor(getColor(R.color.gold));
        tvPrice.setTextSize(14);
        tvPrice.setTypeface(null, android.graphics.Typeface.BOLD);
        infoRow.addView(tvPrice);

        card.addView(infoRow);

        // Divider
        View divider = new View(this);
        divider.setBackgroundColor(getColor(R.color.divider));
        LinearLayout.LayoutParams divParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, dp(1));
        divParams.setMargins(0, dp(12), 0, dp(12));
        divider.setLayoutParams(divParams);
        card.addView(divider);

        // Book button
        Button btnBook = new Button(this);
        btnBook.setText("Book Flight");
        btnBook.setTextColor(getColor(R.color.navy_dark));
        btnBook.setTextSize(14);
        btnBook.setTypeface(null, android.graphics.Typeface.BOLD);
        btnBook.setBackgroundResource(R.drawable.btn_primary_bg);
        btnBook.setStateListAnimator(null);
        LinearLayout.LayoutParams btnParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, dp(48));
        btnBook.setLayoutParams(btnParams);

        // Book button click
        btnBook.setOnClickListener(v -> {
            Intent intent = new Intent(this, BookFlightActivity.class);
            intent.putExtra("flight_id", flightId);
            intent.putExtra("flight_no", flightNo);
            intent.putExtra("from",      from);
            intent.putExtra("to",        to);
            intent.putExtra("date",      date);
            intent.putExtra("dep",       dep);
            intent.putExtra("arr",       arr);
            intent.putExtra("seats",     seats);
            intent.putExtra("price",     price);
            startActivity(intent);
        });

        card.addView(btnBook);

        // Add card to list
        layoutResults.addView(card);
    }

    // ── dp helper ─────────────────────────────────────────────────────
    private int dp(int value) {
        float density = getResources().getDisplayMetrics().density;
        return Math.round(value * density);
    }

    // ── Toast helper ──────────────────────────────────────────────────
    private void showToast(String msg) {
        android.widget.Toast.makeText(this, msg,
                android.widget.Toast.LENGTH_SHORT).show();
    }
}