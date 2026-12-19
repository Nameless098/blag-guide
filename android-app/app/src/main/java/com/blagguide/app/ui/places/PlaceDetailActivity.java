package com.blagguide.app.ui.places;

import android.content.Intent;
import android.content.res.ColorStateList;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.blagguide.app.MainActivity;
import com.blagguide.app.R;
import com.blagguide.app.data.PlaceRepository;
import com.blagguide.app.data.local.PlaceEntity;
import com.blagguide.app.data.local.PrefsManager;
import com.bumptech.glide.Glide;
import com.google.android.material.button.MaterialButton;

public class PlaceDetailActivity extends AppCompatActivity {

    public static final String EXTRA_PLACE_ID = "extra_place_id";

    private ImageView ivPhoto;
    private ImageButton btnFavorite;
    private TextView tvPhotoYearBadge;
    private TextView tvCategory;
    private TextView tvYear;
    private TextView tvName;
    private TextView tvAddress;
    private TextView tvHistory;
    private MaterialButton btnVisited;
    private MaterialButton btnOnMap;
    private MaterialButton btnAudioguide;

    private PrefsManager prefsManager;
    private PlaceEntity currentPlace;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_place_detail);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.detail_root), (v, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(0, bars.top, 0, bars.bottom);
            return insets;
        });

        ivPhoto = findViewById(R.id.iv_detail_photo);
        ImageButton btnBack = findViewById(R.id.btn_detail_back);
        btnFavorite = findViewById(R.id.btn_detail_favorite);
        tvPhotoYearBadge = findViewById(R.id.tv_detail_photo_year_badge);
        tvCategory = findViewById(R.id.tv_detail_category);
        tvYear = findViewById(R.id.tv_detail_year);
        tvName = findViewById(R.id.tv_detail_name);
        tvAddress = findViewById(R.id.tv_detail_address);
        tvHistory = findViewById(R.id.tv_detail_history);
        btnVisited = findViewById(R.id.btn_detail_visited);
        btnOnMap = findViewById(R.id.btn_detail_on_map);
        btnAudioguide = findViewById(R.id.btn_detail_audioguide);

        prefsManager = new PrefsManager(this);

        btnBack.setOnClickListener(v -> finish());

        long placeId = getIntent().getLongExtra(EXTRA_PLACE_ID, -1L);
        if (placeId <= 0) {
            Toast.makeText(this, "Место не выбрано", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        PlaceRepository repository = new PlaceRepository(this);
        repository.loadPlaceById(placeId, new PlaceRepository.PlaceCallback() {
            @Override
            public void onLoaded(PlaceEntity place) {
                currentPlace = place;
                bindPlace(place);
            }

            @Override
            public void onError(String message) {
                Toast.makeText(PlaceDetailActivity.this, message, Toast.LENGTH_SHORT).show();
                finish();
            }
        });
    }

    private void bindPlace(final PlaceEntity place) {
        tvName.setText(place.getName());
        tvCategory.setText(place.getCategoryName() != null ? place.getCategoryName() : "Место");

        if (place.getAddress() != null && !place.getAddress().trim().isEmpty()) {
            tvAddress.setVisibility(View.VISIBLE);
            tvAddress.setText(place.getAddress());
        } else {
            tvAddress.setVisibility(View.GONE);
        }

        if (place.getHistoricalYear() != null) {
            String yearText = place.getHistoricalYear() + " г.";
            tvYear.setText(yearText);
            tvYear.setVisibility(View.VISIBLE);
            tvPhotoYearBadge.setText("Было в " + yearText);
            tvPhotoYearBadge.setVisibility(View.VISIBLE);
        } else {
            tvYear.setVisibility(View.GONE);
            tvPhotoYearBadge.setVisibility(View.GONE);
        }

        String history = place.getHistoryText();
        if (history == null || history.trim().isEmpty()) {
            history = place.getShortDescription();
        }
        tvHistory.setText(history != null ? history : "Описание готовится.");

        String photoUrl = place.getMainPhotoUrl();
        if (photoUrl != null && (photoUrl.startsWith("http://") || photoUrl.startsWith("https://"))) {
            Glide.with(this)
                    .load(photoUrl)
                    .placeholder(R.drawable.bg_place_placeholder)
                    .error(R.drawable.bg_place_placeholder)
                    .into(ivPhoto);
        } else {
            ivPhoto.setImageResource(R.drawable.bg_place_placeholder);
        }

        updateFavoriteUi();
        updateVisitedUi();

        btnFavorite.setOnClickListener(v -> {
            if (currentPlace == null) return;
            boolean fav = prefsManager.toggleFavorite(currentPlace.getId());
            updateFavoriteUi();
            Toast.makeText(this, fav ? "Добавлено в избранное" : "Убрано из избранного", Toast.LENGTH_SHORT).show();
        });

        btnVisited.setOnClickListener(v -> {
            if (currentPlace == null) return;
            boolean visited = prefsManager.toggleVisited(currentPlace.getId());
            updateVisitedUi();
            Toast.makeText(this, visited ? "Отмечено как посещённое" : "Отметка снята", Toast.LENGTH_SHORT).show();
        });

        btnAudioguide.setOnClickListener(v ->
                Toast.makeText(this, "Аудиогид появится в следующем обновлении", Toast.LENGTH_SHORT).show()
        );

        btnOnMap.setOnClickListener(v -> {
            if (currentPlace == null) return;
            Intent intent = new Intent(PlaceDetailActivity.this, MainActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
            intent.putExtra(MainActivity.EXTRA_FOCUS_PLACE_ID, currentPlace.getId());
            intent.putExtra(MainActivity.EXTRA_FOCUS_LAT, currentPlace.getLatitude());
            intent.putExtra(MainActivity.EXTRA_FOCUS_LON, currentPlace.getLongitude());
            startActivity(intent);
            finish();
        });
    }

    private void updateFavoriteUi() {
        if (currentPlace == null) return;
        boolean fav = prefsManager.isFavorite(currentPlace.getId());
        btnFavorite.setImageResource(fav ? R.drawable.ic_heart_filled : R.drawable.ic_heart_outline);
    }

    private void updateVisitedUi() {
        if (currentPlace == null) return;
        boolean visited = prefsManager.isVisited(currentPlace.getId());
        int successColor = ContextCompat.getColor(this, R.color.color_success);
        int primaryColor = ContextCompat.getColor(this, R.color.color_primary);
        if (visited) {
            btnVisited.setText("✓ Я здесь был");
            btnVisited.setBackgroundTintList(ColorStateList.valueOf(successColor));
        } else {
            btnVisited.setText("Я здесь был");
            btnVisited.setBackgroundTintList(ColorStateList.valueOf(primaryColor));
        }
    }
}
