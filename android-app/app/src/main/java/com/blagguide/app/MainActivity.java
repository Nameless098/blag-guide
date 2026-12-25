package com.blagguide.app;

import android.content.Intent;
import android.os.Bundle;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.fragment.app.Fragment;

import com.blagguide.app.ui.map.MapFragment;
import com.blagguide.app.ui.places.PlacesFragment;
import com.blagguide.app.ui.profile.ProfileFragment;
import com.blagguide.app.ui.routes.RoutesFragment;
import com.google.android.material.bottomnavigation.BottomNavigationView;

public class MainActivity extends AppCompatActivity {

    public static final String EXTRA_FOCUS_PLACE_ID = "extra_focus_place_id";
    public static final String EXTRA_FOCUS_LAT = "extra_focus_lat";
    public static final String EXTRA_FOCUS_LON = "extra_focus_lon";

    private BottomNavigationView bottomNav;
    private Bundle pendingMapArgs;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, 0);
            return insets;
        });

        bottomNav = findViewById(R.id.bottom_navigation);
        bottomNav.setOnItemSelectedListener(item -> {
            Fragment selected = null;
            int id = item.getItemId();
            if (id == R.id.nav_places) {
                selected = new PlacesFragment();
            } else if (id == R.id.nav_map) {
                MapFragment mapFragment = new MapFragment();
                if (pendingMapArgs != null) {
                    mapFragment.setArguments(pendingMapArgs);
                    pendingMapArgs = null;
                }
                selected = mapFragment;
            } else if (id == R.id.nav_routes) {
                selected = new RoutesFragment();
            } else if (id == R.id.nav_profile) {
                selected = new ProfileFragment();
            }
            if (selected != null) {
                getSupportFragmentManager()
                        .beginTransaction()
                        .replace(R.id.fragment_container, selected)
                        .commit();
            }
            return true;
        });

        if (handleFocusIntent(getIntent())) {
            return;
        }

        if (savedInstanceState == null) {
            bottomNav.setSelectedItemId(R.id.nav_places);
        }
    }

    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        setIntent(intent);
        handleFocusIntent(intent);
    }

    private boolean handleFocusIntent(Intent intent) {
        if (intent == null || !intent.hasExtra(EXTRA_FOCUS_PLACE_ID)) {
            return false;
        }
        long placeId = intent.getLongExtra(EXTRA_FOCUS_PLACE_ID, -1L);
        double lat = intent.getDoubleExtra(EXTRA_FOCUS_LAT, 50.2567);
        double lon = intent.getDoubleExtra(EXTRA_FOCUS_LON, 127.5216);
        intent.removeExtra(EXTRA_FOCUS_PLACE_ID);

        Bundle args = new Bundle();
        args.putLong(MapFragment.ARG_FOCUS_PLACE_ID, placeId);
        args.putDouble(MapFragment.ARG_FOCUS_LAT, lat);
        args.putDouble(MapFragment.ARG_FOCUS_LON, lon);

        if (bottomNav.getSelectedItemId() == R.id.nav_map) {
            MapFragment mapFragment = new MapFragment();
            mapFragment.setArguments(args);
            getSupportFragmentManager()
                    .beginTransaction()
                    .replace(R.id.fragment_container, mapFragment)
                    .commit();
        } else {
            pendingMapArgs = args;
            bottomNav.setSelectedItemId(R.id.nav_map);
        }
        return true;
    }

    public void openPlacesCatalog() {
        if (bottomNav != null) {
            bottomNav.setSelectedItemId(R.id.nav_places);
        }
    }
}
