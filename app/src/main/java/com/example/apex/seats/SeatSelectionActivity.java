package com.example.apex.seats;

import android.content.Intent;
import android.database.Cursor;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.widget.Button;
import android.widget.GridLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.apex.DatabaseHelper;
import com.example.apex.R;
import com.example.apex.bookings.BookingsActivity;

import java.util.ArrayList;
import java.util.HashMap;

public class SeatSelectionActivity extends AppCompatActivity {

    private GridLayout seatGrid;
    private TextView txtSelectedSeats;
    private TextView txtTotalPrice;
    private Button btnConfirmBooking;

    private DatabaseHelper databaseHelper;

    private int theaterId;

    private int userId = -1;
    private int showtimeId = -1;

    private ArrayList<String> selectedSeats = new ArrayList<>();

    private HashMap<String, String> seatTypes = new HashMap<>();

    private final int BACKGROUND_COLOR = Color.rgb(1, 14, 12);
    private final int PRIMARY_COLOR = Color.rgb(14, 221, 165);
    private final int SECONDARY_COLOR = Color.rgb(8, 82, 125);

    private final double STANDARD_PRICE = 24.00;
    private final double PREMIUM_PRICE = 30.00;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_seat_selection);

        seatGrid = findViewById(R.id.seatGrid);
        txtSelectedSeats = findViewById(R.id.txtSelectedSeats);
        txtTotalPrice = findViewById(R.id.txtTotalPrice);
        btnConfirmBooking = findViewById(R.id.btnConfirmBooking);

        TextView btnBack = findViewById(R.id.btnBack);

        databaseHelper = new DatabaseHelper(this);
        // Get booking information from the previous screen
        userId = getIntent().getIntExtra("userId", -1);
        showtimeId = getIntent().getIntExtra("showtimeId", -1);

        int receivedTheaterId = getIntent().getIntExtra("theaterId", -1);

// Use the received theater ID, or initialize demo seats
        if (receivedTheaterId != -1) {
            theaterId = receivedTheaterId;
        } else {
            theaterId = databaseHelper.initializeDemoSeats();
        }

        btnBack.setOnClickListener(v -> finish());


        if (theaterId == -1) {
            Toast.makeText(
                    this,
                    "Unable to initialize seats",
                    Toast.LENGTH_LONG
            ).show();
            return;
        }

        // Load seats from database
        loadSeats();

        btnConfirmBooking.setOnClickListener(v -> confirmBooking());
    }

    // LOAD SEATS FROM DATABASE
    private void loadSeats() {

        seatGrid.removeAllViews();
        seatTypes.clear();

        Cursor cursor = databaseHelper.getSeatsByTheater(theaterId);

        if (cursor.moveToFirst()) {

            do {

                int seatId = cursor.getInt(0);
                String seatNumber = cursor.getString(1);
                String seatType = cursor.getString(2);
                String status = cursor.getString(3);

                seatTypes.put(seatNumber, seatType);

                createSeat(seatId, seatNumber, status);

            } while (cursor.moveToNext());

        } else {

            Toast.makeText(
                    this,
                    "No seats found",
                    Toast.LENGTH_SHORT
            ).show();
        }

        cursor.close();
    }

    // CREATE SEAT BUTTON
    private void createSeat(int seatId, String seatNumber, String status) {

        Button seat = new Button(this);

        seat.setText(seatNumber);
        seat.setTextSize(10);
        seat.setPadding(0, 0, 0, 0);
        seat.setMinWidth(0);
        seat.setMinimumWidth(0);
        seat.setMinHeight(0);
        seat.setMinimumHeight(0);

        boolean isBooked = status != null &&
                (status.equalsIgnoreCase("Booked") ||
                        status.equalsIgnoreCase("Reserved"));

        if (isBooked) {

            seat.setBackground(createSeatBackground(SECONDARY_COLOR));
            seat.setTextColor(Color.WHITE);
            seat.setEnabled(false);

        } else {

            seat.setBackground(createSeatBackground(Color.WHITE));
            seat.setTextColor(BACKGROUND_COLOR);

            seat.setOnClickListener(v ->
                    toggleSeat(seat, seatNumber)
            );
        }

        GridLayout.LayoutParams params = new GridLayout.LayoutParams();

        params.width = 0;
        params.height = 48;
        params.columnSpec = GridLayout.spec(GridLayout.UNDEFINED, 1f);

        params.setMargins(5, 6, 5, 6);

        seatGrid.addView(seat, params);
    }

    // SEAT BACKGROUND
    private GradientDrawable createSeatBackground(int color) {

        GradientDrawable background = new GradientDrawable();

        background.setShape(GradientDrawable.RECTANGLE);
        background.setCornerRadius(12);
        background.setColor(color);

        return background;
    }

    // SELECT OR UNSELECT SEAT
    private void toggleSeat(Button seat, String seatNumber) {

        if (selectedSeats.contains(seatNumber)) {

            selectedSeats.remove(seatNumber);

            seat.setBackground(createSeatBackground(Color.WHITE));
            seat.setTextColor(BACKGROUND_COLOR);

        } else {

            selectedSeats.add(seatNumber);

            seat.setBackground(createSeatBackground(PRIMARY_COLOR));
            seat.setTextColor(BACKGROUND_COLOR);
        }

        updateBookingSummary();
    }

    // CALCULATE SEAT PRICE
    private double getSeatPrice(String seatNumber) {

        String seatType = seatTypes.get(seatNumber);

        if (seatType != null &&
                seatType.equalsIgnoreCase("Premium")) {

            return PREMIUM_PRICE;
        }

        return STANDARD_PRICE;
    }

    // UPDATE BOOKING SUMMARY
    private void updateBookingSummary() {

        double total = 0;

        for (String seat : selectedSeats) {
            total += getSeatPrice(seat);
        }

        txtSelectedSeats.setText(
                "Selected Seats: " +
                        (selectedSeats.isEmpty()
                                ? "None"
                                : selectedSeats.toString())
        );

        txtTotalPrice.setText(
                String.format("Total: $%.2f", total)
        );
    }

    // CONFIRM BOOKING
    // CONFIRM BOOKING
    private void confirmBooking() {

        // Check if at least one seat is selected
        if (selectedSeats.isEmpty()) {
            Toast.makeText(
                    this,
                    "Please select at least one seat",
                    Toast.LENGTH_SHORT
            ).show();
            return;
        }

        // Check booking information
        if (userId == -1 || showtimeId == -1 || theaterId == -1) {
            Toast.makeText(
                    this,
                    "Booking information is missing",
                    Toast.LENGTH_LONG
            ).show();
            return;
        }

        // Create booking and tickets in database
        long bookingId = databaseHelper.createBookingWithTickets(
                userId,
                showtimeId,
                theaterId,
                selectedSeats
        );

        if (bookingId != -1) {
            Toast.makeText(
                    this,
                    "Booking confirmed successfully!",
                    Toast.LENGTH_LONG
            ).show();

            selectedSeats.clear();
            loadSeats();
            updateBookingSummary();

            Intent intent = new Intent(
                    SeatSelectionActivity.this,
                    BookingsActivity.class
            );
            intent.putExtra("bookingId", bookingId);
            intent.putExtra("userId", userId);
            startActivity(intent);

            updateBookingSummary();

        } else {

            Toast.makeText(
                    this,
                    "Booking failed. Please check seat availability.",
                    Toast.LENGTH_LONG
            ).show();

            // Refresh seats in case their status changed
            loadSeats();
        }

    }


}