package com.example.apex;

import android.content.Intent;
import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.apex.R;
import com.example.apex.bookings.BookingsActivity;
import com.example.apex.catalog.MovieCatalogActivity;

public class BottomNavFragment extends Fragment {

    public static final String TAB_HOME = "home";
    public static final String TAB_TICKETS = "tickets";
    public static final String TAB_PROFILE = "profile";

    private static final String ARG_ACTIVE_TAB = "active_tab";
    private static final String ARG_USER_ID = "user_id";

    private static final int COLOR_ACTIVE = Color.parseColor("#0EDDA5");
    private static final int COLOR_INACTIVE = Color.parseColor("#A9C2CF");

    public static BottomNavFragment newInstance(String activeTab, int userId) {
        BottomNavFragment fragment = new BottomNavFragment();
        Bundle args = new Bundle();
        args.putString(ARG_ACTIVE_TAB, activeTab);
        args.putInt(ARG_USER_ID, userId);
        fragment.setArguments(args);
        return fragment;
    }

    @Nullable
    @Override
    public View onCreateView(
            @NonNull LayoutInflater inflater,
            @Nullable ViewGroup container,
            @Nullable Bundle savedInstanceState
    ) {
        return inflater.inflate(R.layout.fragment_bottom_nav, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        String activeTab = TAB_HOME;
        int userId = -1;

        if (getArguments() != null) {
            activeTab = getArguments().getString(ARG_ACTIVE_TAB, TAB_HOME);
            userId = getArguments().getInt(ARG_USER_ID, -1);
        }

        LinearLayout navHome = view.findViewById(R.id.navHome);
        LinearLayout navTickets = view.findViewById(R.id.navTickets);
        LinearLayout navProfile = view.findViewById(R.id.navProfile);

        TextView tvHomeIcon = view.findViewById(R.id.tvNavHomeIcon);
        TextView tvHomeLabel = view.findViewById(R.id.tvNavHomeLabel);
        TextView tvTicketsIcon = view.findViewById(R.id.tvNavTicketsIcon);
        TextView tvTicketsLabel = view.findViewById(R.id.tvNavTicketsLabel);
        TextView tvProfileIcon = view.findViewById(R.id.tvNavProfileIcon);
        TextView tvProfileLabel = view.findViewById(R.id.tvNavProfileLabel);

        styleTab(tvHomeIcon, tvHomeLabel, TAB_HOME.equals(activeTab));
        styleTab(tvTicketsIcon, tvTicketsLabel, TAB_TICKETS.equals(activeTab));
        styleTab(tvProfileIcon, tvProfileLabel, TAB_PROFILE.equals(activeTab));

        final int currentUserId = userId;
        final String currentActiveTab = activeTab;

        navHome.setOnClickListener(v -> {
            if (TAB_HOME.equals(currentActiveTab) || getActivity() == null) return;
            Intent intent = new Intent(getActivity(), MovieCatalogActivity.class);
            if (currentUserId != -1) {
                intent.putExtra("userId", currentUserId);
            }
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
            startActivity(intent);
        });

        navTickets.setOnClickListener(v -> {
            if (TAB_TICKETS.equals(currentActiveTab) || getActivity() == null) return;
            Intent intent = new Intent(getActivity(), BookingsActivity.class);
            if (currentUserId != -1) {
                intent.putExtra("userId", currentUserId);
            }
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
            startActivity(intent);
        });

        navProfile.setOnClickListener(v -> {
            if (TAB_PROFILE.equals(currentActiveTab) || getActivity() == null) return;
            Intent intent = new Intent(getActivity(), ProfileActivity.class);
            if (currentUserId != -1) {
                intent.putExtra("userId", currentUserId);
            }
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
            startActivity(intent);
        });
    }

    private void styleTab(TextView icon, TextView label, boolean isActive) {
        int color = isActive ? COLOR_ACTIVE : COLOR_INACTIVE;
        icon.setTextColor(color);
        label.setTextColor(color);
        label.setTypeface(null, isActive ? Typeface.BOLD : Typeface.NORMAL);
    }
}
