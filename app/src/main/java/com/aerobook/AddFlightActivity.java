package com.aerobook;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

public class AddFlightActivity extends AppCompatActivity {

    // Views
    ImageButton btnBack;
    EditText    etFlightNo;
    EditText    etFrom;
    EditText    etTo;
    EditText    etDate;
    EditText    etDep;
    EditText    etArr;
    EditText    etSeats;
    EditText    etPrice;
    TextView    tvError;
    Button      btnAddFlight;

    // DB
    DatabaseHelper db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_flight);

        db = new DatabaseHelper(this);

        bindViews();
        setListeners();
    }

    // ── Bind Views ────────────────────────────────────────────────────
    private void bindViews() {
        btnBack     = findViewById(R.id.btnBack);
        etFlightNo  = findViewById(R.id.etFlightNo);
        etFrom      = findViewById(R.id.etFrom);
        etTo        = findViewById(R.id.etTo);
        etDate      = findViewById(R.id.etDate);
        etDep       = findViewById(R.id.etDep);
        etArr       = findViewById(R.id.etArr);
        etSeats     = findViewById(R.id.etSeats);
        etPrice     = findViewById(R.id.etPrice);
        tvError     = findViewById(R.id.tvError);
        btnAddFlight= findViewById(R.id.btnAddFlight);
    }

    // ── Listeners ─────────────────────────────────────────────────────
    private void setListeners() {

        btnBack.setOnClickListener(v -> finish());

        btnAddFlight.setOnClickListener(v -> {
            if (validateInputs()) {
                submitFlight();
            }
        });
    }

    // ── Validate all fields ───────────────────────────────────────────
    private boolean validateInputs() {
        hideError();

        String flightNo = etFlightNo.getText().toString().trim();
        String from     = etFrom.getText().toString().trim();
        String to       = etTo.getText().toString().trim();
        String date     = etDate.getText().toString().trim();
        String dep      = etDep.getText().toString().trim();
        String arr      = etArr.getText().toString().trim();
        String seats    = etSeats.getText().toString().trim();
        String price    = etPrice.getText().toString().trim();

        // Check empty fields
        if (TextUtils.isEmpty(flightNo) || TextUtils.isEmpty(from)  ||
                TextUtils.isEmpty(to)       || TextUtils.isEmpty(date)  ||
                TextUtils.isEmpty(dep)      || TextUtils.isEmpty(arr)   ||
                TextUtils.isEmpty(seats)    || TextUtils.isEmpty(price)) {
            showError("All fields are required");
            return false;
        }

        // Check From and To are not the same
        if (from.equalsIgnoreCase(to)) {
            showError("Origin and destination cannot be the same");
            return false;
        }

        // Check From and To are exactly 3 letters
        if (from.length() != 3) {
            showError("Origin must be a 3-letter IATA code e.g. NBO");
            return false;
        }
        if (to.length() != 3) {
            showError("Destination must be a 3-letter IATA code e.g. MBA");
            return false;
        }

        // Check date format YYYY-MM-DD
        if (!date.matches("\\d{4}-\\d{2}-\\d{2}")) {
            showError("Date must be in format YYYY-MM-DD");
            return false;
        }

        // Check time format HH:MM
        if (!dep.matches("\\d{2}:\\d{2}")) {
            showError("Departure time must be in format HH:MM e.g. 06:00");
            return false;
        }
        if (!arr.matches("\\d{2}:\\d{2}")) {
            showError("Arrival time must be in format HH:MM e.g. 07:10");
            return false;
        }

        // Check seats is a valid number
        try {
            int s = Integer.parseInt(seats);
            if (s <= 0) {
                showError("Seats must be greater than zero");
                return false;
            }
        } catch (NumberFormatException e) {
            showError("Enter a valid number for seats");
            return false;
        }

        // Check price is a valid number
        try {
            double p = Double.parseDouble(price);
            if (p <= 0) {
                showError("Price must be greater than zero");
                return false;
            }
        } catch (NumberFormatException e) {
            showError("Enter a valid amount for price");
            return false;
        }

        return true;
    }

    // ── Submit flight to database ─────────────────────────────────────
    private void submitFlight() {
        String flightNo = etFlightNo.getText().toString().trim().toUpperCase();
        String from     = etFrom.getText().toString().trim().toUpperCase();
        String to       = etTo.getText().toString().trim().toUpperCase();
        String date     = etDate.getText().toString().trim();
        String dep      = etDep.getText().toString().trim();
        String arr      = etArr.getText().toString().trim();
        int    seats    = Integer.parseInt(etSeats.getText().toString().trim());
        double price    = Double.parseDouble(etPrice.getText().toString().trim());

        // Disable button to prevent double submit
        btnAddFlight.setEnabled(false);
        btnAddFlight.setAlpha(0.6f);

        boolean success = db.addFlight(flightNo, from, to, date, dep, arr, seats, price);

        if (success) {
            Toast.makeText(this,
                    "Flight " + flightNo + " added successfully!",
                    Toast.LENGTH_SHORT).show();
            clearFields();
            finish();
        } else {
            showError("Flight number " + flightNo + " already exists. Use a different number.");
            btnAddFlight.setEnabled(true);
            btnAddFlight.setAlpha(1f);
        }
    }

    // ── Clear all fields ──────────────────────────────────────────────
    private void clearFields() {
        etFlightNo.setText("");
        etFrom.setText("");
        etTo.setText("");
        etDate.setText("");
        etDep.setText("");
        etArr.setText("");
        etSeats.setText("");
        etPrice.setText("");
        hideError();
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