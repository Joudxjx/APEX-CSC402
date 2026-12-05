package com.example.apex.bookings;

import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.os.Bundle;
import android.util.Log;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.apex.DatabaseHelper;
import com.example.apex.R;
import com.example.apex.catalog.MovieCatalogActivity;
import com.google.zxing.BarcodeFormat;
import com.google.zxing.MultiFormatWriter;
import com.google.zxing.WriterException;
import com.google.zxing.common.BitMatrix;

import java.util.Locale;

public class BookingsActivity extends AppCompatActivity {

    private ImageView ivQRCode;
    private TextView tvMovieTitle, tvMovieGenre, tvMovieDate, tvMovieCinema, tvBookingId;
    private DatabaseHelper databaseHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_bookings);

        ViewCompat.setOnApplyWindowInsetsListener(
                findViewById(R.id.main), (v, insets) -> {
                    Insets systemBars = insets.getInsets(
                            WindowInsetsCompat.Type.systemBars());
                    v.setPadding(
                            systemBars.left,
                            systemBars.top,
                            systemBars.right,
                            systemBars.bottom
                    );
                    return insets;
                });

        databaseHelper = new DatabaseHelper(this);

        ivQRCode = findViewById(R.id.ivQRCode);
        tvMovieTitle = findViewById(R.id.tvMovieTitle);
        tvMovieGenre = findViewById(R.id.tvMovieGenre);
        tvMovieDate = findViewById(R.id.tvMovieDate);
        tvMovieCinema = findViewById(R.id.tvMovieCinema);
        tvBookingId = findViewById(R.id.tvBookingId);

        int userId = getIntent().getIntExtra("userId", -1);
        long bookingId = getIntent().getLongExtra("bookingId", -1L);

        findViewById(R.id.navHome).setOnClickListener(v -> {
            Intent intent = new Intent(BookingsActivity.this, MovieCatalogActivity.class);
            if (userId != -1) {
                intent.putExtra("userId", userId);
            }
            startActivity(intent);
        });

        String qrPayload = bindBookingDetails(bookingId);
        generateQRCode(qrPayload);
        if (savedInstanceState == null) {
            getSupportFragmentManager()
                    .beginTransaction()
                    .replace(
                            R.id.bottomNavContainer,
                            com.example.apex.BottomNavFragment.newInstance(com.example.apex.BottomNavFragment.TAB_TICKETS, userId)
                    )
                    .commit();
        }
    }

    private String bindBookingDetails(long bookingId) {
        if (bookingId != -1L) {
            DatabaseHelper.BookingTicketInfo info = databaseHelper.getBookingTicketInfo(bookingId);
            if (info != null) {
                tvMovieTitle.setText(info.movieTitle);

                String durationFormatted = info.durationMinutes > 0
                        ? formatDuration(info.durationMinutes)
                        : "N/A";
                tvMovieGenre.setText(info.genre + " · " + durationFormatted);

                tvMovieDate.setText("Date & Time: " + info.date + " at " + info.time);
                tvMovieCinema.setText(info.theaterName + " · Seats " + info.seatsText);
                tvBookingId.setText("Booking ID: " + info.bookingId);

                return info.toQrPayload();
            }
        }

        // Fallback when opened without a valid bookingId
        tvBookingId.setText("Booking ID: 40437775990056");
        return "APEX CINEMA TICKET\n" +
                "Ticket ID: 101\n" +
                "Booking ID: 40437775990056\n" +
                "Movie: Cosmic Horizon\n" +
                "Hall: 4\n" +
                "Seats: P6, P9\n" +
                "Status: CONFIRMED";
    }

    private String formatDuration(int totalMinutes) {
        int hours = totalMinutes / 60;
        int minutes = totalMinutes % 60;
        if (hours > 0 && minutes > 0) {
            return String.format(Locale.getDefault(), "%dh %02dm", hours, minutes);
        } else if (hours > 0) {
            return hours + "h";
        } else {
            return minutes + "m";
        }
    }

    private void generateQRCode(String ticketData) {
        Log.d("BookingsQR", "QR generation started");

        try {
            BitMatrix bitMatrix = new MultiFormatWriter().encode(
                    ticketData,
                    BarcodeFormat.QR_CODE,
                    300,
                    300
            );

            int width = bitMatrix.getWidth();
            int height = bitMatrix.getHeight();

            Bitmap bitmap = Bitmap.createBitmap(
                    width,
                    height,
                    Bitmap.Config.ARGB_8888
            );

            for (int x = 0; x < width; x++) {
                for (int y = 0; y < height; y++) {
                    bitmap.setPixel(
                            x,
                            y,
                            bitMatrix.get(x, y)
                                    ? Color.BLACK
                                    : Color.WHITE
                    );
                }
            }

            ivQRCode.setImageBitmap(bitmap);
            ivQRCode.invalidate();

            Log.d("BookingsQR", "QR Code displayed successfully");
        } catch (WriterException e) {
            Log.e("BookingsQR", "QR Code generation failed", e);
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (databaseHelper != null) {
            databaseHelper.close();
        }
    }
}