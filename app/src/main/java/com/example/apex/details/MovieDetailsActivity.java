
package com.example.apex.details;

import android.content.Intent;
import android.content.res.ColorStateList;
import android.database.Cursor;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.apex.DatabaseHelper;
import com.example.apex.R;
import com.example.apex.seats.SeatSelectionActivity;
import com.google.android.material.button.MaterialButton;

import java.util.HashMap;

public class MovieDetailsActivity extends AppCompatActivity {

    private ImageView ivMoviePoster;

    private TextView tvMovieTitle, tvRating, tvGenre;
    private TextView tvDuration, tvDescription;
    private TextView tvNoShowtimes, tvSelectedShowtime;

    private RadioGroup rgShowtimes;
    private MaterialButton btnSelectSeats;

    private DatabaseHelper databaseHelper;

    private int movieId = -1;
    private int userId = -1;
    private int selectedShowtimeId = -1;
    private int selectedTheaterId = -1;

    private final HashMap<Integer, Integer> showtimeMap =
            new HashMap<>();

    private final HashMap<Integer, Integer> theaterMap =
            new HashMap<>();

    private final HashMap<Integer, String> labelMap =
            new HashMap<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);

        EdgeToEdge.enable(this);

        setContentView(R.layout.activity_movie_details);

        ViewCompat.setOnApplyWindowInsetsListener(
                findViewById(R.id.main),
                (v, insets) -> {

                    Insets systemBars = insets.getInsets(
                            WindowInsetsCompat.Type.systemBars()
                    );

                    v.setPadding(
                            systemBars.left,
                            systemBars.top,
                            systemBars.right,
                            systemBars.bottom
                    );

                    return insets;
                }
        );

        databaseHelper = new DatabaseHelper(this);

        initializeViews();

        // Receive selected movie and user IDs
        movieId = getIntent().getIntExtra("movieId", -1);
        userId = getIntent().getIntExtra("userId", -1);

        if (movieId <= 0) {

            Toast.makeText(
                    this,
                    "No movie selected",
                    Toast.LENGTH_SHORT
            ).show();

            finish();
            return;
        }

        if (!loadMovieDetails()) {
            finish();
            return;
        }

        loadShowtimes();

// Handle showtime selection
        rgShowtimes.setOnCheckedChangeListener(
                (group, checkedId) -> {

                    if (!showtimeMap.containsKey(checkedId)) {

                        selectedShowtimeId = -1;
                        selectedTheaterId = -1;

                        btnSelectSeats.setEnabled(false);

                        tvSelectedShowtime.setText(
                                "No showtime selected"
                        );

                        return;
                    }

                    selectedShowtimeId =
                            showtimeMap.get(checkedId);

                    selectedTheaterId =
                            theaterMap.get(checkedId);

                    tvSelectedShowtime.setText(
                            "Selected: " + labelMap.get(checkedId)
                    );

                    btnSelectSeats.setEnabled(true);
                }
        );

        // Restore previously selected showtime
        if (savedInstanceState != null) {

            int previousId = savedInstanceState.getInt(
                    "selectedShowtimeId", -1
            );

            for (Integer viewId : showtimeMap.keySet()) {

                if (showtimeMap.get(viewId) == previousId) {

                    rgShowtimes.check(viewId);
                    break;
                }
            }
        }

        btnSelectSeats.setOnClickListener(
                v -> openSeatSelection()
        );
    }


    // Initialize XML components
    private void initializeViews() {

        ivMoviePoster = findViewById(R.id.ivMoviePoster);

        tvMovieTitle = findViewById(R.id.tvMovieTitle);
        tvRating = findViewById(R.id.tvRating);
        tvGenre = findViewById(R.id.tvGenre);
        tvDuration = findViewById(R.id.tvDuration);
        tvDescription = findViewById(R.id.tvDescription);

        tvNoShowtimes = findViewById(R.id.tvNoShowtimes);

        tvSelectedShowtime =
                findViewById(R.id.tvSelectedShowtime);

        rgShowtimes = findViewById(R.id.rgShowtimes);

        btnSelectSeats = findViewById(R.id.btnSelectSeats);

        findViewById(R.id.btnBack).setOnClickListener(
                v -> finish()
        );

        rgShowtimes.setSaveEnabled(false);
    }


    // Retrieve movie information from SQLite
    private boolean loadMovieDetails() {

        try (Cursor cursor =
                     databaseHelper.getMovieById(movieId)) {

            if (!cursor.moveToFirst()) {

                Toast.makeText(
                        this,
                        "Movie not found",
                        Toast.LENGTH_SHORT
                ).show();

                return false;
            }

            String title = cursor.getString(
                    cursor.getColumnIndexOrThrow("title")
            );

            String genre = cursor.getString(
                    cursor.getColumnIndexOrThrow("genre")
            );

            int duration = cursor.getInt(
                    cursor.getColumnIndexOrThrow("duration")
            );

            double rating = cursor.getDouble(
                    cursor.getColumnIndexOrThrow("rating")
            );

            String description = cursor.getString(
                    cursor.getColumnIndexOrThrow("description")
            );

            String posterImage = cursor.getString(
                    cursor.getColumnIndexOrThrow("posterImage")
            );

            tvMovieTitle.setText(title);

            tvGenre.setText(
                    genre == null ? "Unknown genre" : genre
            );

            tvDuration.setText(
                    duration > 0 ? duration + " min" : "N/A"
            );

            if (cursor.isNull(
                    cursor.getColumnIndexOrThrow("rating"))) {

                tvRating.setText("Not rated");

            } else {

                tvRating.setText("★ " + rating);
            }

            tvDescription.setText(
                    description == null ||
                            description.trim().isEmpty()
                            ? "No synopsis available."
                            : description
            );

            loadPoster(posterImage);

            return true;
        }
    }


    // Load poster from drawable folder
    private void loadPoster(String posterImage) {

        int resourceId = 0;

        if (posterImage != null &&
                !posterImage.trim().isEmpty()) {

            String imageName = posterImage.trim()
                    .replace("R.drawable.", "")
                    .replace(".jpg", "")
                    .replace(".jpeg", "")
                    .replace(".png", "")
                    .replace(".webp", "");

            resourceId = getResources().getIdentifier(
                    imageName,
                    "drawable",
                    getPackageName()
            );
        }

        if (resourceId != 0) {

            ivMoviePoster.setImageResource(resourceId);

        } else {

            ivMoviePoster.setImageResource(
                    android.R.drawable.ic_menu_gallery
            );
        }
    }


    // Retrieve available showtimes
    private void loadShowtimes() {

        rgShowtimes.removeAllViews();

        showtimeMap.clear();
        theaterMap.clear();
        labelMap.clear();

        btnSelectSeats.setEnabled(false);

        try (Cursor cursor =
                     databaseHelper.getShowtimesByMovieId(movieId)) {

            if (cursor.getCount() == 0) {

                tvNoShowtimes.setVisibility(View.VISIBLE);
                return;
            }

            tvNoShowtimes.setVisibility(View.GONE);

            while (cursor.moveToNext()) {
                int showtimeId = cursor.getInt(
                        cursor.getColumnIndexOrThrow("showtimeId")
                );

                int theaterId = cursor.getInt(
                        cursor.getColumnIndexOrThrow("theaterId")
                );

                String date = cursor.getString(
                        cursor.getColumnIndexOrThrow("date")
                );

                String time = cursor.getString(
                        cursor.getColumnIndexOrThrow("time")
                );

                String theaterName = cursor.getString(
                        cursor.getColumnIndexOrThrow("theaterName")
                );

                int availableSeats = cursor.getInt(
                        cursor.getColumnIndexOrThrow("availableSeats")
                );

                // Create a selectable showtime
                RadioButton radioButton = new RadioButton(this);

                int viewId = View.generateViewId();

                radioButton.setId(viewId);
                radioButton.setSaveEnabled(false);

                radioButton.setText(
                        theaterName + "\n" +
                                date + "  |  " + time + "\n" +
                                availableSeats + " seats available"
                );

                radioButton.setTextSize(14);

                radioButton.setTextColor(
                        getColor(R.color.apex_text)
                );

                radioButton.setButtonTintList(
                        ColorStateList.valueOf(
                                getColor(R.color.apex_primary)
                        )
                );

                radioButton.setBackgroundResource(
                        R.drawable.bg_showtime
                );

                radioButton.setPadding(
                        dp(16),
                        dp(12),
                        dp(16),
                        dp(12)
                );

                RadioGroup.LayoutParams params =
                        new RadioGroup.LayoutParams(
                                RadioGroup.LayoutParams.MATCH_PARENT,
                                RadioGroup.LayoutParams.WRAP_CONTENT
                        );

                params.setMargins(0, 0, 0, dp(10));

                radioButton.setLayoutParams(params);

                // Store database IDs
                showtimeMap.put(viewId, showtimeId);
                theaterMap.put(viewId, theaterId);

                labelMap.put(
                        viewId,
                        theaterName + " | " + date + " | " + time
                );

                rgShowtimes.addView(radioButton);
            }
        }
    }


    // Continue to seat selection
    private void openSeatSelection() {

        if (selectedShowtimeId <= 0) {

            Toast.makeText(
                    this,
                    "Please select a showtime",
                    Toast.LENGTH_SHORT
            ).show();

            return;
        }

        if (userId <= 0) {

            Toast.makeText(
                    this,
                    "Please log in before booking",
                    Toast.LENGTH_SHORT
            ).show();

            return;
        }

        Intent intent = new Intent(
                MovieDetailsActivity.this,
                SeatSelectionActivity.class
        );

        intent.putExtra("movieId", movieId);
        intent.putExtra("showtimeId", selectedShowtimeId);
        intent.putExtra("theaterId", selectedTheaterId);
        intent.putExtra("userId", userId);

        startActivity(intent);
    }


    // Convert dp to pixels
    private int dp(int value) {

        return Math.round(
                value *
                        getResources().getDisplayMetrics().density
        );
    }


    @Override
    protected void onSaveInstanceState(Bundle outState) {

        super.onSaveInstanceState(outState);

        outState.putInt(
                "selectedShowtimeId",
                selectedShowtimeId
        );
    }


    @Override
    protected void onDestroy() {

        super.onDestroy();

        if (databaseHelper != null) {
            databaseHelper.close();
        }
    }

}


