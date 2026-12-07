package com.example.apex;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.apex.BottomNavFragment;
import com.example.apex.DatabaseHelper;
import com.example.apex.MainActivity;
import com.example.apex.R;

public class ProfileActivity extends AppCompatActivity {

    private DatabaseHelper databaseHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_profile);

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

        TextView tvName = findViewById(R.id.tvProfileName);
        TextView tvEmail = findViewById(R.id.tvProfileEmail);
        TextView tvPhone = findViewById(R.id.tvProfilePhone);
        TextView tvBookings = findViewById(R.id.tvProfileBookings);
        Button btnLogout = findViewById(R.id.btnLogout);

        int userId = getIntent().getIntExtra("userId", -1);

        DatabaseHelper.UserProfileInfo profile = databaseHelper.getUserProfile(userId);
        if (profile != null) {
            tvName.setText(profile.name);
            tvEmail.setText("Email: " + profile.email);
            tvPhone.setText("Phone: " + profile.phone);
            tvBookings.setText("Total Bookings: " + profile.bookingCount);
        } else {
            tvName.setText("Not Signed In");
            tvEmail.setText("Email: —");
            tvPhone.setText("Phone: —");
            tvBookings.setText("Total Bookings: 0");
        }

        btnLogout.setOnClickListener(v -> {
            Toast.makeText(this, "Logged out", Toast.LENGTH_SHORT).show();
            Intent intent = new Intent(ProfileActivity.this, MainActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
        });

        if (savedInstanceState == null) {
            getSupportFragmentManager()
                    .beginTransaction()
                    .replace(
                            R.id.bottomNavContainer,
                            BottomNavFragment.newInstance(BottomNavFragment.TAB_PROFILE, userId)
                    )
                    .commit();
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
