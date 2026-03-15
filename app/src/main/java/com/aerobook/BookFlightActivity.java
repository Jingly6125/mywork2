package com.aerobook;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;

public class BookFlightActivity extends AppCompatActivity {

    // Views
    ImageButton btnBack;
    TextView    tvFrom;
    TextView    tvTo;
    TextView    tvDepTime;
    TextView    tvArrTime;
    TextView    tvFlightNo;
    TextView    tvDate;
    TextView    tvAvailableSeats;
    TextView    tvPricePerSeat;
    TextView    tvTotalCost;
    TextView    tvError;
    EditText    etSeats;
    EditText    etPhone;
    Button      btnProceed;
    Button      btnCancel;

    // Data from FlightSearchActivity
    int    flightId;
    String flightNo;
    String from;
    String to;
    String date;
    String dep;
    String arr;
    int    availableSeats;
    double pricePerSeat;

    // Logged in user
    int    userId;
    String userName;

    // DB
    DatabaseHelper db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_book_flight);

        db = new DatabaseHelper(this);

        getIntentData();
        getUserSession();
        bindViews();
        populateFlightInfo();
        setListeners();
    }

    // ── Get data passed from FlightSearchActivity ─────────────────────
    private void getIntentData() {
        Intent i  = getIntent();
        flightId      = i.getIntExtra("flight_id", -1);
        flightNo      = i.getStringExtra("flight_no");
        from          = i.getStringExtra("from");
        to            = i.getStringExtra("to");
        date          = i.getStringExtra("date");
        dep           = i.getStringExtra("dep");
        arr           = i.getStringExtra("arr");
        availableSeats= i.getIntExtra("seats", 0);
        pricePerSeat  = i.getDoubleExtra("price", 0);
    }

    // ── Get logged in user from SharedPreferences ─────────────────────
    private void getUserSession() {
        SharedPreferences prefs = getSharedPreferences("AeroSession", MODE_PRIVATE);
        userId   = prefs.getInt("user_id",   -1);
        userName = prefs.getString("user_name", "Passenger");
    }

    // ── Bind Views ────────────────────────────────────────────────────
    private void bindViews() {
        btnBack         = findViewById(R.id.btnBack);
        tvFrom          = findViewById(R.id.tvFrom);
        tvTo            = findViewById(R.id.tvTo);
        tvDepTime       = findViewById(R.id.tvDepTime);
        tvArrTime       = findViewById(R.id.tvArrTime);
        tvFlightNo      = findViewById(R.id.tvFlightNo);
        tvDate          = findViewById(R.id.tvDate);
        tvAvailableSeats= findViewById(R.id.tvAvailableSeats);
        tvPricePerSeat  = findViewById(R.id.tvPricePerSeat);
        tvTotalCost     = findViewById(R.id.tvTotalCost);
        tvError         = findViewById(R.id.tvError);
        etSeats         = findViewById(R.id.etSeats);
        etPhone         = findViewById(R.id.etPhone);
        btnProceed      = findViewById(R.id.btnProceed);
        btnCancel       = findViewById(R.id.btnCancel);
    }

    // ── Populate flight info in hero card ─────────────────────────────
    private void populateFlightInfo() {
        tvFrom.setText(from);
        tvTo.setText(to);
        tvDepTime.setText(dep);
        tvArrTime.setText(arr);
        tvFlightNo.setText(flightNo);
        tvDate.setText(date);
        tvAvailableSeats.setText(String.valueOf(availableSeats));
        tvPricePerSeat.setText("KES " + String.format("%,.0f", pricePerSeat));
        tvTotalCost.setText("KES 0");
    }

    // ── Listeners ─────────────────────────────────────────────────────
    private void setListeners() {

        btnBack.setOnClickListener(v -> finish());

        btnCancel.setOnClickListener(v -> finish());

        // Auto calculate total as user types seats
        etSeats.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                calculateTotal();
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });

        // Proceed to payment
        btnProceed.setOnClickListener(v -> {
            if (validateInputs()) {
                goToPayment();
            }
        });
    }

    // ── Calculate and display total cost ──────────────────────────────
    private void calculateTotal() {
        String seatsStr = etSeats.getText().toString().trim();
        if (TextUtils.isEmpty(seatsStr)) {
            tvTotalCost.setText("KES 0");
            return;
        }
        try {
            int seats    = Integer.parseInt(seatsStr);
            double total = seats * pricePerSeat;
            tvTotalCost.setText("KES " + String.format("%,.0f", total));
        } catch (NumberFormatException e) {
            tvTotalCost.setText("KES 0");
        }
    }

    // ── Validate inputs ───────────────────────────────────────────────
    private boolean validateInputs() {
        hideError();

        String seatsStr = etSeats.getText().toString().trim();
        String phone    = etPhone.getText().toString().trim();

        // Check empty
        if (TextUtils.isEmpty(seatsStr)) {
            showError("Please enter number of seats");
            return false;
        }
        if (TextUtils.isEmpty(phone)) {
            showError("Please enter your M-Pesa phone number");
            return false;
        }

        // Check seats is valid number
        int seats;
        try {
            seats = Integer.parseInt(seatsStr);
        } catch (NumberFormatException e) {
            showError("Enter a valid number of seats");
            return false;
        }

        // Check seats is at least 1
        if (seats <= 0) {
            showError("Number of seats must be at least 1");
            return false;
        }

        // Check seats does not exceed available
        if (seats > availableSeats) {
            showError("Only " + availableSeats + " seats available on this flight");
            return false;
        }

        // Check phone length
        if (phone.length() < 10) {
            showError("Enter a valid phone number e.g. 07XXXXXXXX");
            return false;
        }

        // Check user is logged in
        if (userId == -1) {
            showError("Session expired. Please log in again.");
            return false;
        }

        return true;
    }

    // ── Navigate to MpesaPaymentActivity ─────────────────────────────
    private void goToPayment() {
        int    seats = Integer.parseInt(etSeats.getText().toString().trim());
        String phone = etPhone.getText().toString().trim();

        Intent intent = new Intent(this, MpesaPaymentActivity.class);
        intent.putExtra("flight_id", flightId);
        intent.putExtra("user_id",   userId);
        intent.putExtra("flight_no", flightNo);
        intent.putExtra("from",      from);
        intent.putExtra("to",        to);
        intent.putExtra("date",      date);
        intent.putExtra("dep",       dep);
        intent.putExtra("arr",       arr);
        intent.putExtra("seats",     seats);
        intent.putExtra("price",     pricePerSeat);
        intent.putExtra("phone",     phone);
        startActivity(intent);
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