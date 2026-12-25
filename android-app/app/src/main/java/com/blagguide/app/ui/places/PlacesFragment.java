package com.blagguide.app.ui.places;

import android.content.Context;
import android.content.Intent;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.blagguide.app.R;
import com.blagguide.app.data.PlaceRepository;
import com.blagguide.app.data.local.CategoryEntity;
import com.blagguide.app.data.local.PlaceEntity;
import com.blagguide.app.data.local.PrefsManager;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class PlacesFragment extends Fragment {

    private EditText etSearch;
    private TextView btnClearSearch;
    private ChipGroup chipGroupCategories;
    private RecyclerView rvPlaces;
    private LinearLayout layoutEmpty;
    private ProgressBar progressBar;

    private PlaceRepository repository;
    private PrefsManager prefsManager;
    private PlacesAdapter adapter;

    private final List<CategoryEntity> allCategories = new ArrayList<>();
    private final List<PlaceEntity> allPlaces = new ArrayList<>();
    @Nullable
    private Long selectedCategoryId = null;
    private String searchQuery = "";

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_places, container, false);

        etSearch = view.findViewById(R.id.et_search_places);
        btnClearSearch = view.findViewById(R.id.btn_clear_search);
        chipGroupCategories = view.findViewById(R.id.chip_group_places_categories);
        rvPlaces = view.findViewById(R.id.rv_places);
        layoutEmpty = view.findViewById(R.id.layout_places_empty);
        progressBar = view.findViewById(R.id.progress_places);

        Context ctx = requireContext();
        repository = new PlaceRepository(ctx);
        prefsManager = new PrefsManager(ctx);

        adapter = new PlacesAdapter(prefsManager, new PlacesAdapter.OnPlaceActionListener() {
            @Override
            public void onPlaceClick(PlaceEntity place) {
                Intent intent = new Intent(requireContext(), PlaceDetailActivity.class);
                intent.putExtra(PlaceDetailActivity.EXTRA_PLACE_ID, place.getId());
                startActivity(intent);
            }

            @Override
            public void onFavoriteToggle(PlaceEntity place, boolean isFavorite) {
                String msg = isFavorite ? "Добавлено в избранное" : "Убрано из избранного";
                Toast.makeText(requireContext(), msg, Toast.LENGTH_SHORT).show();
            }
        });

        rvPlaces.setLayoutManager(new LinearLayoutManager(ctx));
        rvPlaces.setAdapter(adapter);

        setupSearch();
        renderCategoryChips();
        loadData();

        return view;
    }

    @Override
    public void onResume() {
        super.onResume();
        if (adapter != null) {
            adapter.notifyDataSetChanged();
        }
    }

    private void setupSearch() {
        etSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) { }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                searchQuery = s != null ? s.toString().trim() : "";
                btnClearSearch.setVisibility(searchQuery.isEmpty() ? View.GONE : View.VISIBLE);
                applyFilters();
            }

            @Override
            public void afterTextChanged(Editable s) { }
        });

        btnClearSearch.setOnClickListener(v -> etSearch.setText(""));
    }

    private void loadData() {
        progressBar.setVisibility(View.VISIBLE);

        repository.loadCategories(new PlaceRepository.CategoriesCallback() {
            @Override
            public void onLoaded(List<CategoryEntity> categories, boolean fromCache) {
                if (!isAdded()) return;
                allCategories.clear();
                allCategories.addAll(categories);
                renderCategoryChips();
            }

            @Override
            public void onError(String message) {
                if (!isAdded()) return;
                renderCategoryChips();
            }
        });

        repository.loadPlaces(new PlaceRepository.PlacesCallback() {
            @Override
            public void onLoaded(List<PlaceEntity> places, boolean fromCache) {
                if (!isAdded()) return;
                progressBar.setVisibility(View.GONE);
                allPlaces.clear();
                allPlaces.addAll(places);
                applyFilters();
            }

            @Override
            public void onError(String message) {
                if (!isAdded()) return;
                progressBar.setVisibility(View.GONE);
                applyFilters();
                Toast.makeText(requireContext(), message, Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void renderCategoryChips() {
        chipGroupCategories.removeAllViews();

        Chip allChip = createCategoryChip("Все", null);
        allChip.setChecked(selectedCategoryId == null);
        chipGroupCategories.addView(allChip);

        for (int i = 0; i < allCategories.size(); i++) {
            CategoryEntity cat = allCategories.get(i);
            Chip chip = createCategoryChip(cat.getName(), cat.getId());
            chip.setChecked(selectedCategoryId != null && selectedCategoryId.equals(cat.getId()));
            chipGroupCategories.addView(chip);
        }
        updateChipStyles();
    }

    private Chip createCategoryChip(String label, @Nullable final Long categoryId) {
        Chip chip = new Chip(requireContext());
        chip.setText(label);
        chip.setCheckable(true);
        chip.setCheckedIconVisible(false);
        chip.setChipCornerRadius(100f);
        chip.setEnsureMinTouchTargetSize(true);
        chip.setOnClickListener(v -> {
            selectedCategoryId = categoryId;
            updateChipStyles();
            applyFilters();
        });
        return chip;
    }

    private void updateChipStyles() {
        int primary = ContextCompat.getColor(requireContext(), R.color.color_primary);
        int textPrimary = ContextCompat.getColor(requireContext(), R.color.color_text_primary);
        for (int i = 0; i < chipGroupCategories.getChildCount(); i++) {
            View child = chipGroupCategories.getChildAt(i);
            if (child instanceof Chip) {
                Chip chip = (Chip) child;
                boolean checked = chip.isChecked();
                chip.setChipBackgroundColor(ColorStateList.valueOf(checked ? primary : Color.WHITE));
                chip.setTextColor(checked ? Color.WHITE : textPrimary);
                chip.setChipStrokeWidth(checked ? 0f : 2f);
                chip.setChipStrokeColor(ColorStateList.valueOf(Color.parseColor("#E5E7EB")));
            }
        }
    }

    private void applyFilters() {
        List<PlaceEntity> filtered = new ArrayList<>();
        String queryLower = searchQuery.toLowerCase(Locale.ROOT);

        for (PlaceEntity place : allPlaces) {
            if (selectedCategoryId != null) {
                if (place.getCategoryId() == null || !selectedCategoryId.equals(place.getCategoryId())) {
                    continue;
                }
            }
            if (!queryLower.isEmpty()) {
                String name = place.getName() != null ? place.getName().toLowerCase(Locale.ROOT) : "";
                String addr = place.getAddress() != null ? place.getAddress().toLowerCase(Locale.ROOT) : "";
                if (!name.contains(queryLower) && !addr.contains(queryLower)) {
                    continue;
                }
            }
            filtered.add(place);
        }

        adapter.submitList(filtered);
        boolean isEmpty = filtered.isEmpty();
        rvPlaces.setVisibility(isEmpty ? View.GONE : View.VISIBLE);
        layoutEmpty.setVisibility(isEmpty ? View.VISIBLE : View.GONE);
    }
}
