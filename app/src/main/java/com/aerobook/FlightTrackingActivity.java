package com.aerobook;

import android.content.Intent;
import android.database.Cursor;
import android.graphics.Color;
import android.os.Bundle;
import android.os.Handler;
import android.text.TextUtils;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

public class FlightTrackingActivity extends AppCompatActivity {

    // Views
    ImageButton  btnBack;
    EditText     etFlightNo;
    Button       btnTrack;

    // Result card
    LinearLayout resultCard;
    TextView     tvTrackFlightNo;
    TextView     tvTrackStatus;
    TextView     tvTrackRoute;
    TextView     tvTrackFrom;
    TextView     tvTrackTo;
    TextView     tvTrackDep;
    TextView     tvTrackArr;
    TextView     tvTrackDate;
    TextView     tvTrackSeats;
    TextView     tvTrackPrice;

    // Not found
    LinearLayout layoutNotFound;
    TextView     tvNotFound;

    // Hold last found flight for booking
    int    lastFlightId    = -1;
    String lastFlightNoStr = "";
    String lastFrom        = "";
    String lastTo          = "";
    String lastDate        = "";
    String lastDep         = "";
    String lastArr         = "";
    int    lastSeats       = 0;
    double lastPrice       = 0;

    // DB
    DatabaseHelper db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_flight_tracking);

        db = new DatabaseHelper(this);

        bindViews();
        setListeners();
    }

    // ── Bind Views ────────────────────────────────────────────────────
    private void bindViews() {
        btnBack          = findViewById(R.id.btnBack);
        etFlightNo       = findViewById(R.id.etFlightNo);
        btnTrack         = findViewById(R.id.btnTrack);
        resultCard       = findViewById(R.id.resultCard);
        tvTrackFlightNo  = findViewById(R.id.tvTrackFlightNo);
        tvTrackStatus    = findViewById(R.id.tvTrackStatus);
        tvTrackRoute     = findViewById(R.id.tvTrackRoute);
        tvTrackFrom      = findViewById(R.id.tvTrackFrom);
        tvTrackTo        = findViewById(R.id.tvTrackTo);
        tvTrackDep       = findViewById(R.id.tvTrackDep);
        tvTrackArr       = findViewById(R.id.tvTrackArr);
        tvTrackDate      = findViewById(R.id.tvTrackDate);
        tvTrackSeats     = findViewById(R.id.tvTrackSeats);
        tvTrackPrice     = findViewById(R.id.tvTrackPrice);
        layoutNotFound   = findViewById(R.id.layoutNotFound);
        tvNotFound       = findViewById(R.id.tvNotFound);
    }

    // ── Listeners ─────────────────────────────────────────────────────
    private void setListeners() {

        btnBack.setOnClickListener(v -> finish());

        btnTrack.setOnClickListener(v -> {
            String flightNo = etFlightNo.getText().toString().trim();
            if (TextUtils.isEmpty(flightNo)) {
                Toast.makeText(this,
                        "Please enter a flight number",
                        Toast.LENGTH_SHORT).show();
                return;
            }
            trackFlight(flightNo.toUpperCase());
        });
    }

    // ── Track flight ──────────────────────────────────────────────────
    private void trackFlight(String flightNo) {

        // Hide previous results
        resultCard.setVisibility(View.GONE);
        layoutNotFound.setVisibility(View.GONE);

        // Disable button while searching
        btnTrack.setEnabled(false);
        btnTrack.setAlpha(0.6f);

        // Short delay for UX feel
        new Handler().postDelayed(() -> {
            doLookup(flightNo);
            btnTrack.setEnabled(true);
            btnTrack.setAlpha(1f);
        }, 500);
    }

    // ── Query database ────────────────────────────────────────────────
    private void doLookup(String flightNo) {
        Cursor c = db.getFlightByNo(flightNo);

        if (c == null || !c.moveToFirst()) {
            layoutNotFound.setVisibility(View.VISIBLE);
            tvNotFound.setText("No flight found for \"" + flightNo +
                    "\". Check the number and try again.");
            if (c != null) c.close();
            return;
        }

        // Read all columns
        lastFlightId    = c.getInt(c.getColumnIndexOrThrow(DatabaseHelper.COL_FLIGHT_ID));
        lastFlightNoStr = flightNo;
        lastFrom        = c.getString(c.getColumnIndexOrThrow(DatabaseHelper.COL_FLIGHT_FROM));
        lastTo          = c.getString(c.getColumnIndexOrThrow(DatabaseHelper.COL_FLIGHT_TO));
        lastDep         = c.getString(c.getColumnIndexOrThrow(DatabaseHelper.COL_FLIGHT_DEP));
        lastArr         = c.getString(c.getColumnIndexOrThrow(DatabaseHelper.COL_FLIGHT_ARR));
        lastDate        = c.getString(c.getColumnIndexOrThrow(DatabaseHelper.COL_FLIGHT_DATE));
        lastSeats       = c.getInt(c.getColumnIndexOrThrow(DatabaseHelper.COL_FLIGHT_SEATS));
        lastPrice       = c.getDouble(c.getColumnIndexOrThrow(DatabaseHelper.COL_FLIGHT_PRICE));
        String status   = c.getString(c.getColumnIndexOrThrow(DatabaseHelper.COL_FLIGHT_STATUS));
        c.close();

        populateResultCard(flightNo, lastFrom, lastTo, lastDep,
                lastArr, lastDate, lastSeats, lastPrice, status);
    }

    // ── Populate result card ──────────────────────────────────────────
    private void populateResultCard(String flightNo, String from, String to,
                                    String dep, String arr, String date,
                                    int seats, double price, String status) {

        tvTrackFlightNo.setText(flightNo);
        tvTrackRoute.setText(from + "  \u2708  " + to);
        tvTrackFrom.setText(from);
        tvTrackTo.setText(to);
        tvTrackDep.setText(dep);
        tvTrackArr.setText(arr);
        tvTrackDate.setText(date);
        tvTrackSeats.setText(String.valueOf(seats));
        tvTrackPrice.setText("KES " + String.format("%,.0f", price));

        applyStatusStyle(status);

        resultCard.setVisibility(View.VISIBLE);
    }

    // ── Apply colour to status badge ──────────────────────────────────
    private void applyStatusStyle(String status) {
        switch (status) {
            case "DELAYED":
                tvTrackStatus.setText("DELAYED");
                tvTrackStatus.setBackgroundColor(Color.parseColor("#7A4A00"));
                break;
            case "LANDED":
                tvTrackStatus.setText("LANDED");
                tvTrackStatus.setBackgroundColor(Color.parseColor("#1A5A3A"));
                break;
            case "CANCELLED":
                tvTrackStatus.setText("CANCELLED");
                tvTrackStatus.setBackgroundColor(Color.parseColor("#5A1A2A"));
                break;
            default:
                tvTrackStatus.setText("SCHEDULED");
                tvTrackStatus.setBackgroundColor(Color.parseColor("#1A4A7A"));
                break;
        }
    }
}