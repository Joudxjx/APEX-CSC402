package com.example.apex.catalog;

import static com.example.apex.DatabaseHelper.*;

import android.content.Intent;
import android.os.Build;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.widget.EditText;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.apex.BottomNavFragment;
import com.example.apex.DatabaseHelper;
import com.example.apex.Movie;
import com.example.apex.MovieAdapter;
import com.example.apex.R;
import com.example.apex.details.MovieDetailsActivity;

import java.util.List;

public class MovieCatalogActivity extends AppCompatActivity {

    private DatabaseHelper dbHelper;
    private MovieAdapter movieAdapter;
    private EditText searchBar;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_movie_catalog);

        dbHelper = new DatabaseHelper(this);

        searchBar = findViewById(R.id.searchBar);
        RecyclerView recyclerViewMovies = findViewById(R.id.rvMovies);
        recyclerViewMovies.setLayoutManager(new LinearLayoutManager(this));

        int userId = getIntent().getIntExtra("userId", -1);

        movieAdapter = new MovieAdapter(this, movie -> {
            Intent intent = new Intent(MovieCatalogActivity.this, MovieDetailsActivity.class);
            intent.putExtra("movieId", movie.getMovieId());
            intent.putExtra("movieTitle", movie.getTitle());
            intent.putExtra("userId", userId);
            startActivity(intent);
        });

        recyclerViewMovies.setAdapter(movieAdapter);
        seedInitialMoviesIfEmpty();
        DatabaseHelper.seedTheatersAndShowtimesIfEmpty(this);
        loadMovies("");
        setupSearchListener();

        if (savedInstanceState == null) {
            getSupportFragmentManager()
                    .beginTransaction()
                    .replace(
                            R.id.bottomNavContainer,
                            BottomNavFragment.newInstance(BottomNavFragment.TAB_TICKETS, userId)
                    )
                    .commit();
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (searchBar != null) {
            loadMovies(searchBar.getText().toString().trim());
        }
    }

    private void setupSearchListener() {
        searchBar.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                loadMovies(s.toString().trim());
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });
    }

    private void loadMovies(String query) {
        List<Movie> movies = null;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.GINGERBREAD) {
            movies = query.isEmpty()
                    ? dbHelper.getAllMovies()
                    : dbHelper.searchMovies(query, "All");
        }
        movieAdapter.setMovies(movies);
    }

    private void seedInitialMoviesIfEmpty() {
        android.content.SharedPreferences prefs = getSharedPreferences("apex_prefs", MODE_PRIVATE);
        boolean isSeeded = prefs.getBoolean("movies_seeded", false);

        if (!isSeeded && dbHelper.getAllMovies().isEmpty()) {
            dbHelper.insertMovie(
                    "Dune",
                    148,
                    "Sci-Fi, Adventure",
                    4.8,
                    "dune",
                    "Paul Atreides arrives on Arrakis after his father accepts the stewardship of the dangerous planet. However, chaos ensues after a betrayal as forces clash to control melange, a precious resource."
            );
            dbHelper.insertMovie(
                    "Black Swan",
                    124,
                    "Horror, Thriller",
                    4.5,
                    "black_swan",
                    "An insecure ballerina finally gets the role she has always dreamed of, but as the pressures mount her line between reality and illusion starts to blur."
            );
            dbHelper.insertMovie(
                    "Coraline",
                    135,
                    "Fantasy, Animation",
                    4.2,
                    "coraline",
                    "Wandering her rambling old house in her boring new town, a young girl discovers a hidden door to a strangely idealized version of her life that seems too good to be true."
            );

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.GINGERBREAD) {
                prefs.edit().putBoolean("movies_seeded", true).apply();
            }
        }
    }
}