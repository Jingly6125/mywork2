package com.aerobook;

import android.app.AlertDialog;
import android.database.Cursor;
import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

public class ManageFlightsActivity extends AppCompatActivity {

    // Views
    ImageButton  btnBack;
    TextView     tvTotalCount;
    TextView     tvScheduledCount;
    TextView     tvFlightCount;
    LinearLayout layoutFlights;
    LinearLayout layoutEmpty;

    // DB
    DatabaseHelper db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_manage_flights);

        db = new DatabaseHelper(this);

        bindViews();
        setListeners();
        loadFlights();
    }

    // ── Refresh when returning from another screen ────────────────────
    @Override
    protected void onResume() {
        super.onResume();
        loadFlights();
    }

    // ── Bind Views ────────────────────────────────────────────────────
    private void bindViews() {
        btnBack          = findViewById(R.id.btnBack);
        tvTotalCount     = findViewById(R.id.tvTotalCount);
        tvScheduledCount = findViewById(R.id.tvScheduledCount);
        tvFlightCount    = findViewById(R.id.tvFlightCount);
        layoutFlights    = findViewById(R.id.layoutFlights);
        layoutEmpty      = findViewById(R.id.layoutEmpty);
    }

    // ── Listeners ─────────────────────────────────────────────────────
    private void setListeners() {
        btnBack.setOnClickListener(v -> finish());
    }

    // ── Load all flights from DB ──────────────────────────────────────
    private void loadFlights() {
        layoutFlights.removeAllViews();
        layoutEmpty.setVisibility(View.GONE);

        Cursor c = db.getAllFlights();

        if (c == null || c.getCount() == 0) {
            layoutEmpty.setVisibility(View.VISIBLE);
            tvTotalCount.setText("0");
            tvScheduledCount.setText("0");
            tvFlightCount.setText("");
            if (c != null) c.close();
            return;
        }

        int total     = c.getCount();
        int scheduled = 0;

        while (c.moveToNext()) {
            int    flightId = c.getInt(c.getColumnIndexOrThrow(DatabaseHelper.COL_FLIGHT_ID));
            String flightNo = c.getString(c.getColumnIndexOrThrow(DatabaseHelper.COL_FLIGHT_NO));
            String from     = c.getString(c.getColumnIndexOrThrow(DatabaseHelper.COL_FLIGHT_FROM));
            String to       = c.getString(c.getColumnIndexOrThrow(DatabaseHelper.COL_FLIGHT_TO));
            String date     = c.getString(c.getColumnIndexOrThrow(DatabaseHelper.COL_FLIGHT_DATE));
            String dep      = c.getString(c.getColumnIndexOrThrow(DatabaseHelper.COL_FLIGHT_DEP));
            String arr      = c.getString(c.getColumnIndexOrThrow(DatabaseHelper.COL_FLIGHT_ARR));
            int    seats    = c.getInt(c.getColumnIndexOrThrow(DatabaseHelper.COL_FLIGHT_SEATS));
            double price    = c.getDouble(c.getColumnIndexOrThrow(DatabaseHelper.COL_FLIGHT_PRICE));
            String status   = c.getString(c.getColumnIndexOrThrow(DatabaseHelper.COL_FLIGHT_STATUS));

            if ("SCHEDULED".equals(status)) scheduled++;

            addFlightCard(flightId, flightNo, from, to,
                    date, dep, arr, seats, price, status);
        }
        c.close();

        tvTotalCount.setText(String.valueOf(total));
        tvScheduledCount.setText(String.valueOf(scheduled));
        tvFlightCount.setText(total + " flights");
    }

    // ── Build flight card dynamically ─────────────────────────────────
    private void addFlightCard(int flightId, String flightNo, String from,
                               String to, String date, String dep, String arr,
                               int seats, double price, String status) {

        // Card container
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setBackgroundResource(R.drawable.card_bg);
        card.setPadding(dp(16), dp(16), dp(16), dp(16));
        LinearLayout.LayoutParams cardParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT);
        cardParams.setMargins(0, 0, 0, dp(12));
        card.setLayoutParams(cardParams);

        // ── Flight No + status badge row ──────────────────────────────
        LinearLayout topRow = new LinearLayout(this);
        topRow.setOrientation(LinearLayout.HORIZONTAL);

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
        tvStatus.setPadding(dp(12), dp(4), dp(12), dp(4));
        applyStatusColor(tvStatus, status);
        topRow.addView(tvStatus);

        card.addView(topRow);

        // ── Route ─────────────────────────────────────────────────────
        TextView tvRoute = new TextView(this);
        tvRoute.setText(from + "  \u2708  " + to);
        tvRoute.setTextColor(getColor(R.color.white));
        tvRoute.setTextSize(18);
        tvRoute.setTypeface(null, android.graphics.Typeface.BOLD);
        tvRoute.setPadding(0, dp(6), 0, 0);
        card.addView(tvRoute);

        // ── Date + times ──────────────────────────────────────────────
        LinearLayout metaRow = new LinearLayout(this);
        metaRow.setOrientation(LinearLayout.HORIZONTAL);
        metaRow.setPadding(0, dp(8), 0, 0);

        TextView tvDate = new TextView(this);
        tvDate.setText(date);
        tvDate.setTextColor(getColor(R.color.sky_light));
        tvDate.setTextSize(12);
        LinearLayout.LayoutParams dateParams = new LinearLayout.LayoutParams(
                0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
        tvDate.setLayoutParams(dateParams);
        metaRow.addView(tvDate);

        TextView tvTimes = new TextView(this);
        tvTimes.setText(dep + " – " + arr);
        tvTimes.setTextColor(getColor(R.color.sky_light));
        tvTimes.setTextSize(12);
        metaRow.addView(tvTimes);

        card.addView(metaRow);

        // ── Seats row ─────────────────────────────────────────────────
        LinearLayout seatsRow = new LinearLayout(this);
        seatsRow.setOrientation(LinearLayout.HORIZONTAL);
        seatsRow.setPadding(0, dp(6), 0, 0);

        TextView tvSeatsLabel = new TextView(this);
        tvSeatsLabel.setText("Seats");
        tvSeatsLabel.setTextColor(getColor(R.color.gray_mid));
        tvSeatsLabel.setTextSize(12);
        LinearLayout.LayoutParams slParams = new LinearLayout.LayoutParams(
                0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
        tvSeatsLabel.setLayoutParams(slParams);
        seatsRow.addView(tvSeatsLabel);

        TextView tvSeats = new TextView(this);
        tvSeats.setText(String.valueOf(seats));
        tvSeats.setTextColor(getColor(R.color.success));
        tvSeats.setTextSize(12);
        tvSeats.setTypeface(null, android.graphics.Typeface.BOLD);
        seatsRow.addView(tvSeats);

        card.addView(seatsRow);

        // ── Price row ─────────────────────────────────────────────────
        LinearLayout priceRow = new LinearLayout(this);
        priceRow.setOrientation(LinearLayout.HORIZONTAL);
        priceRow.setPadding(0, dp(4), 0, 0);

        TextView tvPriceLabel = new TextView(this);
        tvPriceLabel.setText("Price per Seat");
        tvPriceLabel.setTextColor(getColor(R.color.gray_mid));
        tvPriceLabel.setTextSize(12);
        LinearLayout.LayoutParams plParams = new LinearLayout.LayoutParams(
                0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
        tvPriceLabel.setLayoutParams(plParams);
        priceRow.addView(tvPriceLabel);

        TextView tvPrice = new TextView(this);
        tvPrice.setText("KES " + String.format("%,.0f", price));
        tvPrice.setTextColor(getColor(R.color.gold));
        tvPrice.setTextSize(12);
        tvPrice.setTypeface(null, android.graphics.Typeface.BOLD);
        priceRow.addView(tvPrice);

        card.addView(priceRow);

        // ── Divider ───────────────────────────────────────────────────
        View divider = new View(this);
        divider.setBackgroundColor(getColor(R.color.divider));
        LinearLayout.LayoutParams divParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, dp(1));
        divParams.setMargins(0, dp(14), 0, dp(12));
        divider.setLayoutParams(divParams);
        card.addView(divider);

        // ── Action buttons row ────────────────────────────────────────
        LinearLayout btnRow = new LinearLayout(this);
        btnRow.setOrientation(LinearLayout.HORIZONTAL);

        // Update Status button
        Button btnUpdate = new Button(this);
        btnUpdate.setText("Update Status");
        btnUpdate.setTextColor(getColor(R.color.sky_blue));
        btnUpdate.setTextSize(13);
        btnUpdate.setBackgroundResource(R.drawable.btn_outline_bg);
        btnUpdate.setStateListAnimator(null);
        LinearLayout.LayoutParams updateParams = new LinearLayout.LayoutParams(
                0, dp(40), 1f);
        updateParams.setMargins(0, 0, dp(8), 0);
        btnUpdate.setLayoutParams(updateParams);
        btnUpdate.setOnClickListener(v ->
                showUpdateStatusDialog(flightId, flightNo, tvStatus));
        btnRow.addView(btnUpdate);

        // Delete button
        Button btnDelete = new Button(this);
        btnDelete.setText("Delete");
        btnDelete.setTextColor(Color.parseColor("#EF476F"));
        btnDelete.setTextSize(13);
        btnDelete.setBackgroundResource(R.drawable.btn_outline_danger_bg);
        btnDelete.setStateListAnimator(null);
        LinearLayout.LayoutParams deleteParams = new LinearLayout.LayoutParams(
                0, dp(40), 1f);
        deleteParams.setMargins(dp(8), 0, 0, 0);
        btnDelete.setLayoutParams(deleteParams);
        btnDelete.setOnClickListener(v ->
                showDeleteDialog(flightId, flightNo, card));
        btnRow.addView(btnDelete);

        card.addView(btnRow);

        layoutFlights.addView(card);
    }

    // ── Update status dialog ──────────────────────────────────────────
    private void showUpdateStatusDialog(int flightId, String flightNo,
                                        TextView tvStatus) {
        String[] options = {"SCHEDULED", "DELAYED", "LANDED", "CANCELLED"};

        new AlertDialog.Builder(this)
                .setTitle("Update Status — " + flightNo)
                .setItems(options, (dialog, which) -> {
                    String newStatus = options[which];
                    boolean updated  = db.updateFlightStatus(flightId, newStatus);
                    if (updated) {
                        tvStatus.setText(newStatus);
                        applyStatusColor(tvStatus, newStatus);
                        Toast.makeText(this,
                                flightNo + " status updated to " + newStatus,
                                Toast.LENGTH_SHORT).show();
                    } else {
                        Toast.makeText(this,
                                "Failed to update status",
                                Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    // ── Delete confirmation dialog ────────────────────────────────────
    private void showDeleteDialog(int flightId, String flightNo,
                                  LinearLayout card) {
        new AlertDialog.Builder(this)
                .setTitle("Delete Flight")
                .setMessage("Are you sure you want to delete flight " +
                        flightNo + "? This cannot be undone.")
                .setPositiveButton("Delete", (dialog, which) -> {
                    boolean deleted = db.deleteFlight(flightId);
                    if (deleted) {
                        layoutFlights.removeView(card);
                        Toast.makeText(this,
                                "Flight " + flightNo + " deleted",
                                Toast.LENGTH_SHORT).show();
                        loadFlights();
                    } else {
                        Toast.makeText(this,
                                "Failed to delete flight",
                                Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    // ── Apply status badge colour ─────────────────────────────────────
    private void applyStatusColor(TextView tvStatus, String status) {
        switch (status) {
            case "DELAYED":
                tvStatus.setBackgroundColor(Color.parseColor("#7A4A00"));
                break;
            case "LANDED":
                tvStatus.setBackgroundColor(Color.parseColor("#1A5A3A"));
                break;
            case "CANCELLED":
                tvStatus.setBackgroundColor(Color.parseColor("#5A1A2A"));
                break;
            default:
                tvStatus.setBackgroundColor(Color.parseColor("#1A4A7A"));
                break;
        }
    }

    // ── dp helper ─────────────────────────────────────────────────────
    private int dp(int value) {
        float density = getResources().getDisplayMetrics().density;
        return Math.round(value * density);
    }
}