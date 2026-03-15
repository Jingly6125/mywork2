package com.aerobook;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class DatabaseHelper extends SQLiteOpenHelper {

    // Database info
    private static final String DB_NAME    = "aerobook.db";
    private static final int    DB_VERSION = 1;

    // ── Table: users ──────────────────────────────────────────────────
    public static final String TABLE_USERS      = "users";
    public static final String COL_USER_ID      = "user_id";
    public static final String COL_USER_NAME    = "full_name";
    public static final String COL_USER_EMAIL   = "email";
    public static final String COL_USER_PHONE   = "phone";
    public static final String COL_USER_PASS    = "password";

    // ── Table: admins ─────────────────────────────────────────────────
    public static final String TABLE_ADMINS     = "admins";
    public static final String COL_ADMIN_ID     = "admin_id";
    public static final String COL_ADMIN_USER   = "username";
    public static final String COL_ADMIN_PASS   = "password";
    public static final String COL_ADMIN_SECRET = "secret_code";

    // ── Table: flights ────────────────────────────────────────────────
    public static final String TABLE_FLIGHTS      = "flights";
    public static final String COL_FLIGHT_ID      = "flight_id";
    public static final String COL_FLIGHT_NO      = "flight_no";
    public static final String COL_FLIGHT_FROM    = "origin";
    public static final String COL_FLIGHT_TO      = "destination";
    public static final String COL_FLIGHT_DATE    = "flight_date";
    public static final String COL_FLIGHT_DEP     = "departure_time";
    public static final String COL_FLIGHT_ARR     = "arrival_time";
    public static final String COL_FLIGHT_SEATS   = "available_seats";
    public static final String COL_FLIGHT_PRICE   = "price_per_seat";
    public static final String COL_FLIGHT_STATUS  = "status";

    // ── Table: bookings ───────────────────────────────────────────────
    public static final String TABLE_BOOKINGS       = "bookings";
    public static final String COL_BOOKING_ID       = "booking_id";
    public static final String COL_BOOKING_REF      = "booking_ref";
    public static final String COL_BOOKING_USER_ID  = "user_id";
    public static final String COL_BOOKING_FLIGHT_ID= "flight_id";
    public static final String COL_BOOKING_SEATS    = "seats_booked";
    public static final String COL_BOOKING_PHONE    = "mpesa_phone";
    public static final String COL_BOOKING_TOTAL    = "total_cost";
    public static final String COL_BOOKING_STATUS   = "booking_status";
    public static final String COL_BOOKING_DATE     = "booking_date";

    // ─────────────────────────────────────────────────────────────────

    public DatabaseHelper(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
    }

    // ── CREATE TABLES ─────────────────────────────────────────────────
    @Override
    public void onCreate(SQLiteDatabase db) {

        // Users table
        db.execSQL("CREATE TABLE " + TABLE_USERS + " (" +
                COL_USER_ID    + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COL_USER_NAME  + " TEXT NOT NULL, " +
                COL_USER_EMAIL + " TEXT NOT NULL UNIQUE, " +
                COL_USER_PHONE + " TEXT NOT NULL, " +
                COL_USER_PASS  + " TEXT NOT NULL)");

        // Admins table
        db.execSQL("CREATE TABLE " + TABLE_ADMINS + " (" +
                COL_ADMIN_ID     + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COL_ADMIN_USER   + " TEXT NOT NULL UNIQUE, " +
                COL_ADMIN_PASS   + " TEXT NOT NULL, " +
                COL_ADMIN_SECRET + " TEXT NOT NULL)");

        // Flights table
        db.execSQL("CREATE TABLE " + TABLE_FLIGHTS + " (" +
                COL_FLIGHT_ID     + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COL_FLIGHT_NO     + " TEXT NOT NULL UNIQUE, " +
                COL_FLIGHT_FROM   + " TEXT NOT NULL, " +
                COL_FLIGHT_TO     + " TEXT NOT NULL, " +
                COL_FLIGHT_DATE   + " TEXT NOT NULL, " +
                COL_FLIGHT_DEP    + " TEXT NOT NULL, " +
                COL_FLIGHT_ARR    + " TEXT NOT NULL, " +
                COL_FLIGHT_SEATS  + " INTEGER NOT NULL, " +
                COL_FLIGHT_PRICE  + " REAL NOT NULL, " +
                COL_FLIGHT_STATUS + " TEXT DEFAULT 'SCHEDULED')");

        // Bookings table
        db.execSQL("CREATE TABLE " + TABLE_BOOKINGS + " (" +
                COL_BOOKING_ID        + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COL_BOOKING_REF       + " TEXT NOT NULL UNIQUE, " +
                COL_BOOKING_USER_ID   + " INTEGER NOT NULL, " +
                COL_BOOKING_FLIGHT_ID + " INTEGER NOT NULL, " +
                COL_BOOKING_SEATS     + " INTEGER NOT NULL, " +
                COL_BOOKING_PHONE     + " TEXT NOT NULL, " +
                COL_BOOKING_TOTAL     + " REAL NOT NULL, " +
                COL_BOOKING_STATUS    + " TEXT DEFAULT 'CONFIRMED', " +
                COL_BOOKING_DATE      + " TEXT NOT NULL)");

        // Seed default admin
        seedAdmin(db);

        // Seed sample flights
        seedFlights(db);
    }

    // ── UPGRADE ───────────────────────────────────────────────────────
    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_BOOKINGS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_FLIGHTS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_ADMINS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_USERS);
        onCreate(db);
    }

    // ── SEED DATA ─────────────────────────────────────────────────────
    private void seedAdmin(SQLiteDatabase db) {
        ContentValues cv = new ContentValues();
        cv.put(COL_ADMIN_USER,   "admin");
        cv.put(COL_ADMIN_PASS,   "admin123");
        cv.put(COL_ADMIN_SECRET, "AERO2024");
        db.insert(TABLE_ADMINS, null, cv);
    }

    private void seedFlights(SQLiteDatabase db) {
        String[][] flights = {
                {"KQ101", "NBO", "MBA", "2025-08-01", "06:00", "07:10", "120", "5500",  "SCHEDULED"},
                {"KQ102", "MBA", "NBO", "2025-08-01", "08:00", "09:10", "120", "5500",  "SCHEDULED"},
                {"KQ201", "NBO", "KIS", "2025-08-02", "07:00", "07:55", "80",  "3500",  "SCHEDULED"},
                {"KQ301", "NBO", "EBB", "2025-08-03", "09:00", "11:00", "150", "12000", "SCHEDULED"},
                {"KQ401", "NBO", "DAR", "2025-08-04", "10:00", "12:30", "100", "9500",  "SCHEDULED"}
        };

        for (String[] f : flights) {
            ContentValues cv = new ContentValues();
            cv.put(COL_FLIGHT_NO,     f[0]);
            cv.put(COL_FLIGHT_FROM,   f[1]);
            cv.put(COL_FLIGHT_TO,     f[2]);
            cv.put(COL_FLIGHT_DATE,   f[3]);
            cv.put(COL_FLIGHT_DEP,    f[4]);
            cv.put(COL_FLIGHT_ARR,    f[5]);
            cv.put(COL_FLIGHT_SEATS,  Integer.parseInt(f[6]));
            cv.put(COL_FLIGHT_PRICE,  Double.parseDouble(f[7]));
            cv.put(COL_FLIGHT_STATUS, f[8]);
            db.insert(TABLE_FLIGHTS, null, cv);
        }
    }

    // ═════════════════════════════════════════════════════════════════
    //  USER METHODS
    // ═════════════════════════════════════════════════════════════════

    // Register new user
    public boolean registerUser(String name, String email, String phone, String password) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put(COL_USER_NAME,  name);
        cv.put(COL_USER_EMAIL, email);
        cv.put(COL_USER_PHONE, phone);
        cv.put(COL_USER_PASS,  password);
        long result = db.insert(TABLE_USERS, null, cv);
        db.close();
        return result != -1;
    }

    // Login user — returns Cursor with user row or null
    public Cursor loginUser(String email, String password) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor c = db.rawQuery(
                "SELECT * FROM " + TABLE_USERS +
                        " WHERE " + COL_USER_EMAIL + " = ? AND " + COL_USER_PASS + " = ?",
                new String[]{email, password});
        if (c != null && c.getCount() > 0) return c;
        if (c != null) c.close();
        return null;
    }

    // Check if email already exists
    public boolean emailExists(String email) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor c = db.rawQuery(
                "SELECT " + COL_USER_ID + " FROM " + TABLE_USERS +
                        " WHERE " + COL_USER_EMAIL + " = ?",
                new String[]{email});
        boolean exists = (c != null && c.getCount() > 0);
        if (c != null) c.close();
        return exists;
    }

    // ═════════════════════════════════════════════════════════════════
    //  ADMIN METHODS
    // ═════════════════════════════════════════════════════════════════

    // Admin login — checks username, password and secret code
    public boolean adminLogin(String username, String password, String secret) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor c = db.rawQuery(
                "SELECT " + COL_ADMIN_ID + " FROM " + TABLE_ADMINS +
                        " WHERE " + COL_ADMIN_USER   + " = ? AND " +
                        COL_ADMIN_PASS   + " = ? AND " +
                        COL_ADMIN_SECRET + " = ?",
                new String[]{username, password, secret});
        boolean valid = (c != null && c.getCount() > 0);
        if (c != null) c.close();
        db.close();
        return valid;
    }

    // ═════════════════════════════════════════════════════════════════
    //  FLIGHT METHODS
    // ═════════════════════════════════════════════════════════════════

    // Search flights by origin, destination and date
    public Cursor searchFlights(String from, String to, String date) {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.rawQuery(
                "SELECT * FROM " + TABLE_FLIGHTS +
                        " WHERE " + COL_FLIGHT_FROM   + " = ? AND " +
                        COL_FLIGHT_TO     + " = ? AND " +
                        COL_FLIGHT_DATE   + " = ? AND " +
                        COL_FLIGHT_SEATS  + " > 0 AND " +
                        COL_FLIGHT_STATUS + " = 'SCHEDULED'",
                new String[]{from.toUpperCase(), to.toUpperCase(), date});
    }

    // Get single flight by flight number
    public Cursor getFlightByNo(String flightNo) {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.rawQuery(
                "SELECT * FROM " + TABLE_FLIGHTS +
                        " WHERE " + COL_FLIGHT_NO + " = ?",
                new String[]{flightNo.toUpperCase()});
    }

    // Get all flights (admin)
    public Cursor getAllFlights() {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.rawQuery(
                "SELECT * FROM " + TABLE_FLIGHTS + " ORDER BY " + COL_FLIGHT_DATE + " ASC",
                null);
    }

    // Add new flight (admin)
    public boolean addFlight(String flightNo, String from, String to, String date,
                             String dep, String arr, int seats, double price) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put(COL_FLIGHT_NO,    flightNo.toUpperCase());
        cv.put(COL_FLIGHT_FROM,  from.toUpperCase());
        cv.put(COL_FLIGHT_TO,    to.toUpperCase());
        cv.put(COL_FLIGHT_DATE,  date);
        cv.put(COL_FLIGHT_DEP,   dep);
        cv.put(COL_FLIGHT_ARR,   arr);
        cv.put(COL_FLIGHT_SEATS, seats);
        cv.put(COL_FLIGHT_PRICE, price);
        cv.put(COL_FLIGHT_STATUS,"SCHEDULED");
        long result = db.insert(TABLE_FLIGHTS, null, cv);
        db.close();
        return result != -1;
    }

    // Update flight status (admin)
    public boolean updateFlightStatus(int flightId, String status) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put(COL_FLIGHT_STATUS, status);
        int rows = db.update(TABLE_FLIGHTS, cv,
                COL_FLIGHT_ID + " = ?",
                new String[]{String.valueOf(flightId)});
        db.close();
        return rows > 0;
    }

    // Delete flight (admin)
    public boolean deleteFlight(int flightId) {
        SQLiteDatabase db = this.getWritableDatabase();
        int rows = db.delete(TABLE_FLIGHTS,
                COL_FLIGHT_ID + " = ?",
                new String[]{String.valueOf(flightId)});
        db.close();
        return rows > 0;
    }

    // Get total flights count (admin dashboard)
    public int getTotalFlights() {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor c = db.rawQuery("SELECT COUNT(*) FROM " + TABLE_FLIGHTS, null);
        int count = 0;
        if (c != null) {
            c.moveToFirst();
            count = c.getInt(0);
            c.close();
        }
        return count;
    }

    // ═════════════════════════════════════════════════════════════════
    //  BOOKING METHODS
    // ═════════════════════════════════════════════════════════════════

    // Create a new booking and reduce available seats
    public boolean createBooking(int userId, int flightId, int seats,
                                 String phone, double total) {
        SQLiteDatabase db = this.getWritableDatabase();
        db.beginTransaction();
        try {
            // Generate booking reference
            String ref = "AB" + System.currentTimeMillis();

            // Insert booking
            ContentValues cv = new ContentValues();
            cv.put(COL_BOOKING_REF,       ref);
            cv.put(COL_BOOKING_USER_ID,   userId);
            cv.put(COL_BOOKING_FLIGHT_ID, flightId);
            cv.put(COL_BOOKING_SEATS,     seats);
            cv.put(COL_BOOKING_PHONE,     phone);
            cv.put(COL_BOOKING_TOTAL,     total);
            cv.put(COL_BOOKING_STATUS,    "CONFIRMED");
            cv.put(COL_BOOKING_DATE,      new java.text.SimpleDateFormat(
                    "yyyy-MM-dd", java.util.Locale.getDefault())
                    .format(new java.util.Date()));
            long result = db.insert(TABLE_BOOKINGS, null, cv);
            if (result == -1) return false;

            // Reduce available seats
            db.execSQL("UPDATE " + TABLE_FLIGHTS +
                    " SET " + COL_FLIGHT_SEATS + " = " + COL_FLIGHT_SEATS + " - " + seats +
                    " WHERE " + COL_FLIGHT_ID + " = " + flightId);

            db.setTransactionSuccessful();
            return true;
        } finally {
            db.endTransaction();
            db.close();
        }
    }

    // Get all bookings with flight details joined (admin)
    public Cursor getAllBookingsWithDetails() {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.rawQuery(
                "SELECT b.*, " +
                        "u." + COL_USER_NAME  + " AS passenger_name, " +
                        "f." + COL_FLIGHT_NO  + " AS flight_number, " +
                        "f." + COL_FLIGHT_FROM + " AS flight_from, " +
                        "f." + COL_FLIGHT_TO   + " AS flight_to, " +
                        "f." + COL_FLIGHT_DATE + " AS flight_date " +
                        "FROM " + TABLE_BOOKINGS + " b " +
                        "JOIN " + TABLE_USERS   + " u ON b." + COL_BOOKING_USER_ID   + " = u." + COL_USER_ID +
                        " JOIN " + TABLE_FLIGHTS + " f ON b." + COL_BOOKING_FLIGHT_ID + " = f." + COL_FLIGHT_ID +
                        " ORDER BY b." + COL_BOOKING_ID + " DESC",
                null);
    }

    // Get bookings for a specific user (passenger dashboard)
    public Cursor getBookingsByUser(int userId) {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.rawQuery(
                "SELECT b.*, " +
                        "f." + COL_FLIGHT_NO   + " AS flight_number, " +
                        "f." + COL_FLIGHT_FROM + " AS flight_from, " +
                        "f." + COL_FLIGHT_TO   + " AS flight_to, " +
                        "f." + COL_FLIGHT_DATE + " AS flight_date, " +
                        "f." + COL_FLIGHT_DEP  + " AS flight_dep, " +
                        "f." + COL_FLIGHT_ARR  + " AS flight_arr " +
                        "FROM " + TABLE_BOOKINGS + " b " +
                        "JOIN " + TABLE_FLIGHTS  + " f ON b." + COL_BOOKING_FLIGHT_ID + " = f." + COL_FLIGHT_ID +
                        " WHERE b." + COL_BOOKING_USER_ID + " = ?" +
                        " ORDER BY b." + COL_BOOKING_ID + " DESC",
                new String[]{String.valueOf(userId)});
    }

    // Get the booking reference of the most recently inserted booking
    public String getLastBookingRef() {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor c = db.rawQuery(
                "SELECT " + COL_BOOKING_REF + " FROM " + TABLE_BOOKINGS +
                        " ORDER BY " + COL_BOOKING_ID + " DESC LIMIT 1",
                null);
        String ref = "";
        if (c != null) {
            if (c.moveToFirst()) ref = c.getString(0);
            c.close();
        }
        return ref;
    }

    // Get total bookings count (admin dashboard)
    public int getTotalBookings() {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor c = db.rawQuery("SELECT COUNT(*) FROM " + TABLE_BOOKINGS, null);
        int count = 0;
        if (c != null) {
            c.moveToFirst();
            count = c.getInt(0);
            c.close();
        }
        return count;
    }
}