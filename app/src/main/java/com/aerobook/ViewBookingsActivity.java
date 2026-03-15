package com.aerobook;

import android.annotation.SuppressLint;
import android.database.Cursor;
import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;

public class ViewBookingsActivity extends AppCompatActivity {

    LinearLayout bookingsContainer;
    TextView tvBookingCount, tvEmpty;
    ImageButton btnBack;
    DatabaseHelper db;

    @SuppressLint("MissingInflatedId")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_view_bookings);

        db                = new DatabaseHelper(this);
        bookingsContainer = findViewById(R.id.bookingsContainer);
        tvBookingCount    = findViewById(R.id.tvBookingCount);
        tvEmpty           = findViewById(R.id.tvEmpty);
        btnBack           = findViewById(R.id.btnBack);

        btnBack.setOnClickListener(v -> finish());
        loadBookings();
    }

    private void loadBookings() {
        Cursor c = db.getAllBookingsWithDetails();
        if (c == null || c.getCount() == 0) {
            tvEmpty.setVisibility(View.VISIBLE);
            tvBookingCount.setText("0 bookings");
            return;
        }

        tvBookingCount.setText(c.getCount() + " booking(s)");

        while (c.moveToNext()) {
            String ref       = c.getString(c.getColumnIndexOrThrow("booking_ref"));
            String passenger = c.getString(c.getColumnIndexOrThrow("passenger"));
            String flightNo  = c.getString(c.getColumnIndexOrThrow("flight_no"));
            String from      = c.getString(c.getColumnIndexOrThrow("origin"));
            String to        = c.getString(c.getColumnIndexOrThrow("destination"));
            String date      = c.getString(c.getColumnIndexOrThrow("flight_date"));
            int    seats     = c.getInt(c.getColumnIndexOrThrow("seats_booked"));
            double total     = c.getDouble(c.getColumnIndexOrThrow("total_price"));
            String status    = c.getString(c.getColumnIndexOrThrow("payment_status"));
            String mpesa     = c.getString(c.getColumnIndexOrThrow("mpesa_phone"));

            View card = buildBookingCard(ref, passenger, flightNo, from, to, date, seats, total, status, mpesa);
            bookingsContainer.addView(card);
        }
        c.close();
    }

    private View buildBookingCard(String ref, String passenger, String flightNo,
                                  String from, String to, String date,
                                  int seats, double total, String status, String mpesa) {

        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(36, 28, 36, 28);
        card.setBackground(getDrawable(R.drawable.card_bg));
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        params.setMargins(0, 0, 0, 16);
        card.setLayoutParams(params);

        // Header row
        LinearLayout row1 = new LinearLayout(this);
        row1.setOrientation(LinearLayout.HORIZONTAL);

        TextView tvRef = new TextView(this);
        tvRef.setText(ref);
        tvRef.setTextColor(Color.parseColor("#FFD166"));
        tvRef.setTextSize(14);
        tvRef.setTypeface(null, android.graphics.Typeface.BOLD);
        tvRef.setLayoutParams(new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1));
        row1.addView(tvRef);

        TextView tvStatus = new TextView(this);
        tvStatus.setText(status);
        tvStatus.setTextColor("PAID".equals(status) ? Color.parseColor("#06D6A0") : Color.parseColor("#EF476F"));
        tvStatus.setTextSize(12);
        row1.addView(tvStatus);
        card.addView(row1);

        // Passenger
        addRow(card, "Passenger", passenger, Color.WHITE);

        // Route
        TextView tvRoute = new TextView(this);
        tvRoute.setText(from + "  ✈  " + to);
        tvRoute.setTextColor(Color.WHITE);
        tvRoute.setTextSize(16);
        tvRoute.setTypeface(null, android.graphics.Typeface.BOLD);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        lp.topMargin = 8;
        tvRoute.setLayoutParams(lp);
        card.addView(tvRoute);

        addRow(card, "Flight", flightNo, Color.parseColor("#90E0EF"));
        addRow(card, "Date", date, Color.parseColor("#8899AA"));
        addRow(card, "Seats", String.valueOf(seats), Color.WHITE);
        addRow(card, "M-Pesa", mpesa, Color.parseColor("#8899AA"));
        addRow(card, "Total", "KES " + String.format("%.0f", total), Color.parseColor("#FFD166"));

        return card;
    }

    private void addRow(LinearLayout parent, String label, String value, int valueColor) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        lp.topMargin = 6;
        row.setLayoutParams(lp);

        TextView tvLabel = new TextView(this);
        tvLabel.setText(label);
        tvLabel.setTextColor(Color.parseColor("#8899AA"));
        tvLabel.setTextSize(12);
        tvLabel.setLayoutParams(new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1));
        row.addView(tvLabel);

        TextView tvValue = new TextView(this);
        tvValue.setText(value);
        tvValue.setTextColor(valueColor);
        tvValue.setTextSize(12);
        tvValue.setTypeface(null, android.graphics.Typeface.BOLD);
        row.addView(tvValue);

        parent.addView(row);
    }
}