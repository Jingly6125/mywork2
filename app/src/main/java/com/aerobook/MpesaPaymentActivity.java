package com.aerobook;

import android.content.Intent;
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

public class MpesaPaymentActivity extends AppCompatActivity {

    // Views
    ImageButton  btnBack;
    EditText     etPhone;
    Button       btnPayNow;
    Button       btnSimulate;
    TextView     tvError;
    TextView     tvProcessingMsg;
    LinearLayout layoutProcessing;

    // Summary views
    TextView tvSummaryRoute;
    TextView tvSummaryFlightNo;
    TextView tvSummaryDate;
    TextView tvSummarySeats;
    TextView tvSummaryTotal;

    // Data from BookFlightActivity
    int    flightId;
    int    userId;
    String flightNo;
    String from;
    String to;
    String date;
    String dep;
    String arr;
    int    seats;
    double price;
    double total;
    String phone;

    // DB
    DatabaseHelper db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_mpesa_payment);

        db = new DatabaseHelper(this);

        getIntentData();
        bindViews();
        populateSummary();
        setListeners();
    }

    // ── Get data passed from BookFlightActivity ───────────────────────
    private void getIntentData() {
        Intent i = getIntent();
        flightId = i.getIntExtra("flight_id", -1);
        userId   = i.getIntExtra("user_id",   -1);
        flightNo = i.getStringExtra("flight_no");
        from     = i.getStringExtra("from");
        to       = i.getStringExtra("to");
        date     = i.getStringExtra("date");
        dep      = i.getStringExtra("dep");
        arr      = i.getStringExtra("arr");
        seats    = i.getIntExtra("seats",  1);
        price    = i.getDoubleExtra("price", 0);
        phone    = i.getStringExtra("phone");
        total    = seats * price;
    }

    // ── Bind Views ────────────────────────────────────────────────────
    private void bindViews() {
        btnBack          = findViewById(R.id.btnBack);
        etPhone          = findViewById(R.id.etPhone);
        btnPayNow        = findViewById(R.id.btnPayNow);
        btnSimulate      = findViewById(R.id.btnSimulate);
        tvError          = findViewById(R.id.tvError);
        tvProcessingMsg  = findViewById(R.id.tvProcessingMsg);
        layoutProcessing = findViewById(R.id.layoutProcessing);
        tvSummaryRoute   = findViewById(R.id.tvSummaryRoute);
        tvSummaryFlightNo= findViewById(R.id.tvSummaryFlightNo);
        tvSummaryDate    = findViewById(R.id.tvSummaryDate);
        tvSummarySeats   = findViewById(R.id.tvSummarySeats);
        tvSummaryTotal   = findViewById(R.id.tvSummaryTotal);
    }

    // ── Populate order summary ────────────────────────────────────────
    private void populateSummary() {
        tvSummaryRoute.setText(from + " \u2192 " + to);
        tvSummaryFlightNo.setText(flightNo);
        tvSummaryDate.setText(date);
        tvSummarySeats.setText(String.valueOf(seats));
        tvSummaryTotal.setText("KES " + String.format("%,.0f", total));

        // Pre-fill phone if passed from booking screen
        if (phone != null && !phone.isEmpty()) {
            String display = phone;
            if (display.startsWith("254"))      display = display.substring(3);
            else if (display.startsWith("0"))   display = display.substring(1);
            etPhone.setText(display);
        }
    }

    // ── Listeners ─────────────────────────────────────────────────────
    private void setListeners() {

        btnBack.setOnClickListener(v -> finish());

        // Real M-Pesa STK push
        btnPayNow.setOnClickListener(v -> {
            if (!validatePhone()) return;
            String fullPhone = formatPhone(etPhone.getText().toString().trim());
            initiateStk(fullPhone);
        });

        // Simulate payment for testing
        btnSimulate.setOnClickListener(v -> {
            if (!validatePhone()) return;
            String fullPhone = formatPhone(etPhone.getText().toString().trim());
            simulatePayment(fullPhone);
        });
    }

    // ── Validate phone ────────────────────────────────────────────────
    private boolean validatePhone() {
        hideError();
        String raw = etPhone.getText().toString().trim();

        if (TextUtils.isEmpty(raw)) {
            showError("Please enter your M-Pesa phone number");
            return false;
        }
        if (raw.length() < 9) {
            showError("Enter a valid number e.g. 712345678");
            return false;
        }
        return true;
    }

    // ── Format phone to 254XXXXXXXXX ─────────────────────────────────
    private String formatPhone(String raw) {
        if (raw.startsWith("0"))    return "254" + raw.substring(1);
        if (raw.startsWith("254"))  return raw;
        return "254" + raw;
    }

    // ── Real STK push via MpesaHelper ─────────────────────────────────
    private void initiateStk(String fullPhone) {
        setButtonsEnabled(false);
        showProcessing("Sending STK push to " + fullPhone + "...");

        MpesaHelper.initiateStkPush(
                this,
                fullPhone,
                total,
                "AeroBook Flight " + flightNo,
                new MpesaHelper.MpesaCallback() {

                    @Override
                    public void onSuccess(String checkoutRequestId) {
                        tvProcessingMsg.setText(
                                "Check your phone and enter M-Pesa PIN...");

                        // Wait 15 seconds then confirm booking
                        new Handler().postDelayed(() ->
                                saveBookingAndProceed(fullPhone), 15000);
                    }

                    @Override
                    public void onFailure(String error) {
                        hideProcessing();
                        setButtonsEnabled(true);
                        showError("Payment failed: " + error);
                    }
                }
        );
    }

    // ── Simulate payment for testing ──────────────────────────────────
    private void simulatePayment(String fullPhone) {
        setButtonsEnabled(false);
        showProcessing("Simulating M-Pesa payment...");

        new Handler().postDelayed(() ->
                saveBookingAndProceed(fullPhone), 2000);
    }

    // ── Save booking to DB then navigate to confirmation ──────────────
    private void saveBookingAndProceed(String fullPhone) {
        boolean saved = db.createBooking(
                userId, flightId, seats, fullPhone, total);

        if (saved) {
            String bookingRef = db.getLastBookingRef();

            Intent intent = new Intent(this, FlightConfirmationActivity.class);
            intent.putExtra("booking_ref", bookingRef);
            intent.putExtra("flight_no",   flightNo);
            intent.putExtra("from",        from);
            intent.putExtra("to",          to);
            intent.putExtra("date",        date);
            intent.putExtra("dep",         dep);
            intent.putExtra("arr",         arr);
            intent.putExtra("seats",       seats);
            intent.putExtra("phone",       fullPhone);
            intent.putExtra("total",       total);
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
            startActivity(intent);
            finish();

        } else {
            hideProcessing();
            setButtonsEnabled(true);
            showError("Booking failed. Please try again.");
        }
    }

    // ── UI helpers ────────────────────────────────────────────────────
    private void showProcessing(String message) {
        tvProcessingMsg.setText(message);
        layoutProcessing.setVisibility(View.VISIBLE);
    }

    private void hideProcessing() {
        layoutProcessing.setVisibility(View.GONE);
    }

    private void showError(String message) {
        tvError.setText(message);
        tvError.setVisibility(View.VISIBLE);
    }

    private void hideError() {
        tvError.setVisibility(View.GONE);
    }

    private void setButtonsEnabled(boolean enabled) {
        btnPayNow.setEnabled(enabled);
        btnSimulate.setEnabled(enabled);
        btnBack.setEnabled(enabled);
        btnPayNow.setAlpha(enabled ? 1f : 0.6f);
        btnSimulate.setAlpha(enabled ? 1f : 0.6f);
    }
}