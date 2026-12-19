package com.blagguide.app.ui.map;

import android.Manifest;
import android.annotation.SuppressLint;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.res.ColorStateList;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.PointF;
import android.graphics.drawable.Drawable;
import android.location.Location;
import android.location.LocationListener;
import android.location.LocationManager;
import android.os.Bundle;
import android.os.Looper;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.SeekBar;
import android.widget.TextView;
import android.widget.Toast;
import android.content.SharedPreferences;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;

import com.blagguide.app.R;
import com.blagguide.app.data.PlaceRepository;
import com.blagguide.app.data.local.CategoryEntity;
import com.blagguide.app.data.local.PlaceEntity;
import com.blagguide.app.ui.places.PlaceDetailActivity;
import com.blagguide.app.ui.common.NoGpsDialogFragment;
import com.blagguide.app.ui.common.NoNetworkDialogFragment;
import com.blagguide.app.ui.start.StartActivity;
import com.blagguide.app.util.NetworkUtils;
import com.bumptech.glide.Glide;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import com.google.android.material.switchmaterial.SwitchMaterial;

import org.maplibre.android.MapLibre;
import org.maplibre.android.camera.CameraPosition;
import org.maplibre.android.camera.CameraUpdateFactory;
import org.maplibre.android.geometry.LatLng;
import org.maplibre.android.geometry.LatLngQuad;
import org.maplibre.android.location.LocationComponent;
import org.maplibre.android.location.LocationComponentActivationOptions;
import org.maplibre.android.location.LocationComponentOptions;
import org.maplibre.android.location.engine.LocationEngineRequest;
import org.maplibre.android.location.modes.CameraMode;
import org.maplibre.android.location.modes.RenderMode;
import org.maplibre.android.maps.MapLibreMap;
import org.maplibre.android.maps.MapView;
import org.maplibre.android.maps.OnMapReadyCallback;
import org.maplibre.android.maps.Style;
import org.maplibre.android.style.layers.Property;
import org.maplibre.android.style.layers.PropertyFactory;
import org.maplibre.android.style.layers.RasterLayer;
import org.maplibre.android.style.layers.SymbolLayer;
import org.maplibre.android.style.sources.GeoJsonSource;
import org.maplibre.android.style.sources.ImageSource;
import org.maplibre.geojson.Feature;
import org.maplibre.geojson.FeatureCollection;
import org.maplibre.geojson.Point;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class MapFragment extends Fragment {

    public static final String ARG_FOCUS_PLACE_ID = "arg_focus_place_id";
    public static final String ARG_FOCUS_LAT = "arg_focus_lat";
    public static final String ARG_FOCUS_LON = "arg_focus_lon";

    private static final String STYLE_URL = "https://tiles.openfreemap.org/styles/liberty";
    private static final String SERVER_ORIGIN = "https://blagovguide.duckdns.org";

    private static final String HISTORICAL_SOURCE_ID = "historical-map-source";
    private static final String HISTORICAL_LAYER_ID = "historical-map-layer";

    private static final String PLACES_SOURCE_ID = "places-source";
    private static final String PLACES_LAYER_ID = "places-layer";
    private static final String PIN_ICON_ID = "place-pin-icon";

    private static final String MANUAL_START_SOURCE_ID = "manual-start-source";
    private static final String MANUAL_START_LAYER_ID = "manual-start-layer";
    private static final String MANUAL_START_ICON_ID = "manual-start-pin-icon";
    private static final String KEY_MANUAL_START_LAT = "manual_start_lat";
    private static final String KEY_MANUAL_START_LON = "manual_start_lon";

    private static final double NORTH_LAT = 50.2735;
    private static final double SOUTH_LAT = 50.2445;
    private static final double WEST_LON  = 127.5030;
    private static final double EAST_LON  = 127.5900;
    private static final int MAX_MAP_TEXTURE_PX = 1536;
    private static final float MAP_ROTATION_DEG = 6.0f;

    private MapView mapView;
    private MapLibreMap mapLibreMap;
    private Style loadedStyle;

    private RasterLayer historicalLayer;
    private GeoJsonSource placesSource;

    private SwitchMaterial switchHistorical;
    private SeekBar seekBarOpacity;
    private ChipGroup chipGroupCategories;

    private LinearLayout bottomSheet;
    private ImageView ivSheetPhoto;
    private TextView tvSheetTitle;
    private TextView tvSheetSubtitle;
    private MaterialButton btnSheetDetails;

    private PlaceRepository repository;
    private final List<PlaceEntity> allPlaces = new ArrayList<>();
    private final List<CategoryEntity> allCategories = new ArrayList<>();
    private Long selectedCategoryId = null;
    private PlaceEntity selectedPlace = null;

    private LocationManager locationManager;
    private LocationListener pendingGpsListener;

    private GeoJsonSource manualStartSource;
    private LatLng manualStartPoint = null;
    private boolean isSelectingManualStart = false;
    private boolean hasShownNoGpsPrompt = false;
    private boolean hasShownNoNetworkPrompt = false;

    private MaterialCardView cardOutOfMapBanner;
    private MaterialCardView cardManualStartBanner;

    private final ActivityResultLauncher<String[]> locationPermissionLauncher =
            registerForActivityResult(new ActivityResultContracts.RequestMultiplePermissions(), result -> {
                if (hasLocationPermission() && isLocationEnabled()) {
                    if (loadedStyle != null) {
                        enableLocationComponent(loadedStyle);
                    }
                } else {
                    showNoGpsDialog();
                }
            });

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        Context ctx = requireContext();
        MapLibre.getInstance(ctx);

        View view = inflater.inflate(R.layout.fragment_map, container, false);
        mapView = view.findViewById(R.id.map_view);
        mapView.onCreate(savedInstanceState);

        switchHistorical = view.findViewById(R.id.switch_historical_map);
        seekBarOpacity = view.findViewById(R.id.seekbar_map_opacity);
        chipGroupCategories = view.findViewById(R.id.chip_group_map_categories);
        ImageButton btnMyLocation = view.findViewById(R.id.btn_my_location);

        bottomSheet = view.findViewById(R.id.layout_place_bottom_sheet);
        ivSheetPhoto = view.findViewById(R.id.iv_sheet_photo);
        tvSheetTitle = view.findViewById(R.id.tv_sheet_title);
        tvSheetSubtitle = view.findViewById(R.id.tv_sheet_subtitle);
        btnSheetDetails = view.findViewById(R.id.btn_sheet_details);
        cardOutOfMapBanner = view.findViewById(R.id.card_out_of_map_banner);
        cardManualStartBanner = view.findViewById(R.id.card_manual_start_banner);
        setupOutOfMapBanner(view);
        setupManualStartBanner(view);

        repository = new PlaceRepository(ctx);
        locationManager = (LocationManager) ctx.getSystemService(Context.LOCATION_SERVICE);

        renderCategoryChips();
        setupHistoricalControls();
        setupMyLocationButton(btnMyLocation);
        setupDetailsButton();

        mapView.getMapAsync(new OnMapReadyCallback() {
            @Override
            public void onMapReady(@NonNull MapLibreMap map) {
                mapLibreMap = map;

                CameraPosition startPosition = new CameraPosition.Builder()
                        .target(new LatLng(50.2567, 127.5216))
                        .zoom(14.0)
                        .build();
                map.setCameraPosition(startPosition);
                map.addOnCameraIdleListener(() -> checkOutOfHistoricalBounds());

                if (!NetworkUtils.isNetworkAvailable(ctx)) {
                    showNoNetworkDialog();
                }

                map.setStyle(STYLE_URL, new Style.OnStyleLoaded() {
                    @Override
                    public void onStyleLoaded(@NonNull Style style) {
                        if (!isAdded() || mapView == null) return;
                        loadedStyle = style;

                        // Сначала старая карта, потом сверху метки мест, ручной старт и GPS
                        addHistoricalLayer(ctx, style);
                        setupPlacesLayer(ctx, style);
                        setupManualStartLayer(ctx, style);
                        setupMapClickListener(map);
                        setupLocationOrAsk(style);

                        loadDataFromRepository();
                    }
                });
            }
        });

        return view;
    }

    private void setupHistoricalControls() {
        switchHistorical.setOnCheckedChangeListener((buttonView, isChecked) -> {
            checkOutOfHistoricalBounds();
            seekBarOpacity.setEnabled(isChecked);
            seekBarOpacity.setAlpha(isChecked ? 1.0f : 0.4f);
            if (historicalLayer != null) {
                historicalLayer.setProperties(
                        PropertyFactory.visibility(isChecked ? Property.VISIBLE : Property.NONE)
                );
            }
        });

        seekBarOpacity.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                if (historicalLayer != null) {
                    float opacity = 1.0f - (progress / 100f);
                    historicalLayer.setProperties(PropertyFactory.rasterOpacity(opacity));
                }
            }

            @Override
            public void onStartTrackingTouch(SeekBar seekBar) { }

            @Override
            public void onStopTrackingTouch(SeekBar seekBar) { }
        });
    }

    private void setupMyLocationButton(ImageButton btnMyLocation) {
        btnMyLocation.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (!hasLocationPermission()) {
                    requestLocationPermissions();
                    return;
                }
                if (mapLibreMap == null || loadedStyle == null) return;

                LocationComponent lc = mapLibreMap.getLocationComponent();
                if (!lc.isLocationComponentActivated()) {
                    enableLocationComponent(loadedStyle);
                }

                // Сначала берём из MapLibre, если пусто - напрямую из системы Android
                Location last = lc.getLastKnownLocation();
                if (last == null) {
                    last = getBestLastKnownLocation();
                    if (last != null) {
                        lc.forceLocationUpdate(last);
                    }
                }

                if (last != null) {
                    LatLng target = new LatLng(last.getLatitude(), last.getLongitude());
                    mapLibreMap.animateCamera(CameraUpdateFactory.newLatLngZoom(target, 15.5));
                } else {
                    requestSingleGpsFix(true);
                    Toast.makeText(requireContext(), "Ищем GPS-координаты...", Toast.LENGTH_SHORT).show();
                }

                if (!hasLocationPermission() || !isLocationEnabled()) {
                    showNoGpsDialog();
                    return;
                }
            }
        });
    }

    private void setupDetailsButton() {
        btnSheetDetails.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (selectedPlace == null) return;
                Intent intent = new Intent(requireContext(), PlaceDetailActivity.class);
                intent.putExtra(PlaceDetailActivity.EXTRA_PLACE_ID, selectedPlace.getId());
                startActivity(intent);
            }
        });
    }

    private void addHistoricalLayer(Context ctx, Style style) {
        Bitmap mapBitmap = loadScaledBitmap(ctx, R.drawable.map_blag_1910, MAX_MAP_TEXTURE_PX);
        if (mapBitmap == null) return;

        mapBitmap = rotateBitmap(mapBitmap, MAP_ROTATION_DEG);

        LatLngQuad quad = new LatLngQuad(
                new LatLng(NORTH_LAT, WEST_LON),
                new LatLng(NORTH_LAT, EAST_LON),
                new LatLng(SOUTH_LAT, EAST_LON),
                new LatLng(SOUTH_LAT, WEST_LON)
        );

        style.addSource(new ImageSource(HISTORICAL_SOURCE_ID, quad, mapBitmap));

        float startOpacity = 1.0f - (seekBarOpacity.getProgress() / 100f);
        boolean isVisible = switchHistorical.isChecked();

        historicalLayer = new RasterLayer(HISTORICAL_LAYER_ID, HISTORICAL_SOURCE_ID);
        historicalLayer.setProperties(
                PropertyFactory.rasterOpacity(startOpacity),
                PropertyFactory.visibility(isVisible ? Property.VISIBLE : Property.NONE)
        );
        style.addLayer(historicalLayer);
    }

    private void setupPlacesLayer(Context ctx, Style style) {
        Bitmap pinBitmap = createPinBitmap(ctx);
        style.addImage(PIN_ICON_ID, pinBitmap);

        placesSource = new GeoJsonSource(PLACES_SOURCE_ID);
        style.addSource(placesSource);

        SymbolLayer placesLayer = new SymbolLayer(PLACES_LAYER_ID, PLACES_SOURCE_ID)
                .withProperties(
                        PropertyFactory.iconImage(PIN_ICON_ID),
                        PropertyFactory.iconAllowOverlap(true),
                        PropertyFactory.iconIgnorePlacement(true),
                        PropertyFactory.iconAnchor(Property.ICON_ANCHOR_BOTTOM)
                );
        style.addLayer(placesLayer);
    }

    private void setupMapClickListener(MapLibreMap map) {
        map.addOnMapClickListener(new MapLibreMap.OnMapClickListener() {
            @Override
            public boolean onMapClick(@NonNull LatLng point) {
                if (isSelectingManualStart) {
                    saveAndShowManualStart(point);
                    return true;
                }

                PointF screenPoint = map.getProjection().toScreenLocation(point);
                List<Feature> features = map.queryRenderedFeatures(screenPoint, PLACES_LAYER_ID);

                if (!features.isEmpty()) {
                    Feature f = features.get(0);
                    if (f.hasProperty("place_id")) {
                        long placeId = f.getNumberProperty("place_id").longValue();
                        showPlaceBottomSheet(placeId);
                        return true;
                    }
                }
                bottomSheet.setVisibility(View.GONE);
                selectedPlace = null;
                return false;
            }
        });
    }

    private void loadDataFromRepository() {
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
                allPlaces.clear();
                allPlaces.addAll(places);
                updateMapMarkers();
                applyFocusFromArguments();
            }

            @Override
            public void onError(String message) {
                if (!isAdded()) return;
                Toast.makeText(requireContext(), "Не удалось загрузить места: " + message, Toast.LENGTH_SHORT).show();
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
        chip.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                selectedCategoryId = categoryId;
                updateChipStyles();
                updateMapMarkers();
                bottomSheet.setVisibility(View.GONE);
            }
        });
        return chip;
    }

    private void updateChipStyles() {
        int primary = ContextCompat.getColor(requireContext(), R.color.color_primary);
        int textPrimary = ContextCompat.getColor(requireContext(), R.color.color_text_primary);
        int white = Color.WHITE;
        int border = Color.parseColor("#D1D5DB");

        for (int i = 0; i < chipGroupCategories.getChildCount(); i++) {
            View child = chipGroupCategories.getChildAt(i);
            if (child instanceof Chip) {
                Chip chip = (Chip) child;
                if (chip.isChecked()) {
                    chip.setChipBackgroundColor(ColorStateList.valueOf(primary));
                    chip.setTextColor(white);
                    chip.setChipStrokeWidth(0f);
                } else {
                    chip.setChipBackgroundColor(ColorStateList.valueOf(white));
                    chip.setTextColor(textPrimary);
                    chip.setChipStrokeColor(ColorStateList.valueOf(border));
                    chip.setChipStrokeWidth(2f);
                }
            }
        }
    }

    private void updateMapMarkers() {
        if (placesSource == null) return;

        List<Feature> features = new ArrayList<>();
        for (int i = 0; i < allPlaces.size(); i++) {
            PlaceEntity place = allPlaces.get(i);
            if (selectedCategoryId != null) {
                if (place.getCategoryId() == null || !place.getCategoryId().equals(selectedCategoryId)) {
                    continue;
                }
            }
            Feature feature = Feature.fromGeometry(Point.fromLngLat(place.getLongitude(), place.getLatitude()));
            feature.addNumberProperty("place_id", place.getId());
            features.add(feature);
        }
        placesSource.setGeoJson(FeatureCollection.fromFeatures(features));
    }

    private void showPlaceBottomSheet(long placeId) {
        PlaceEntity found = null;
        for (int i = 0; i < allPlaces.size(); i++) {
            if (allPlaces.get(i).getId() == placeId) {
                found = allPlaces.get(i);
                break;
            }
        }
        if (found == null) return;

        selectedPlace = found;
        tvSheetTitle.setText(found.getName());

        String cat = found.getCategoryName() != null ? found.getCategoryName() : "Место";
        String distanceText = getFormattedDistance(found.getLatitude(), found.getLongitude());
        if (distanceText != null) {
            tvSheetSubtitle.setText(cat + " - " + distanceText);
        } else {
            tvSheetSubtitle.setText(cat);
        }

        String photoUrl = resolvePhotoUrl(found.getMainPhotoUrl());
        if (photoUrl != null) {
            Glide.with(this)
                    .load(photoUrl)
                    .placeholder(R.drawable.ic_places)
                    .error(R.drawable.ic_places)
                    .into(ivSheetPhoto);
        } else {
            ivSheetPhoto.setImageResource(R.drawable.ic_places);
        }

        bottomSheet.setVisibility(View.VISIBLE);
    }

    private void applyFocusFromArguments() {
        Bundle args = getArguments();
        if (args == null || !args.containsKey(ARG_FOCUS_PLACE_ID)) return;

        long placeId = args.getLong(ARG_FOCUS_PLACE_ID, -1L);
        double lat = args.getDouble(ARG_FOCUS_LAT, 50.2567);
        double lon = args.getDouble(ARG_FOCUS_LON, 127.5216);
        args.remove(ARG_FOCUS_PLACE_ID);

        if (mapLibreMap != null) {
            mapLibreMap.animateCamera(CameraUpdateFactory.newLatLngZoom(new LatLng(lat, lon), 16.0));
        }
        if (placeId > 0) {
            showPlaceBottomSheet(placeId);
        }
    }

    @Nullable
    private String getFormattedDistance(double placeLat, double placeLon) {
        if (mapLibreMap == null) return null;

        Location userLoc = null;
        if (hasLocationPermission()) {
            LocationComponent lc = mapLibreMap.getLocationComponent();
            userLoc = lc.isLocationComponentActivated() ? lc.getLastKnownLocation() : null;
            if (userLoc == null) {
                userLoc = getBestLastKnownLocation();
            }
        }

        double startLat;
        double startLon;
        if (userLoc != null) {
            startLat = userLoc.getLatitude();
            startLon = userLoc.getLongitude();
        } else if (manualStartPoint != null) {
            startLat = manualStartPoint.getLatitude();
            startLon = manualStartPoint.getLongitude();
        } else {
            return null;
        }

        float[] results = new float[1];
        Location.distanceBetween(startLat, startLon, placeLat, placeLon, results);
        float meters = results[0];

        if (meters < 1000f) {
            return Math.round(meters) + " м от вас";
        } else {
            return String.format(Locale.US, "%.1f км от вас", meters / 1000f);
        }
    }

    @Nullable
    private String resolvePhotoUrl(@Nullable String rawUrl) {
        if (rawUrl == null || rawUrl.trim().isEmpty()) return null;
        if (rawUrl.startsWith("http://") || rawUrl.startsWith("https://")) {
            return rawUrl;
        }
        if (rawUrl.startsWith("/")) {
            return SERVER_ORIGIN + rawUrl;
        }
        return SERVER_ORIGIN + "/" + rawUrl;
    }

    private void setupLocationOrAsk(Style style) {
        if (hasLocationPermission() && isLocationEnabled()) {
            enableLocationComponent(style);
        } else if (!hasShownNoGpsPrompt) {
            hasShownNoGpsPrompt = true;
            if (!hasLocationPermission()) {
                requestLocationPermissions();
            } else {
                showNoGpsDialog();
            }
        }
    }

    private boolean hasLocationPermission() {
        Context ctx = requireContext();
        boolean fine = ContextCompat.checkSelfPermission(ctx, Manifest.permission.ACCESS_FINE_LOCATION)
                == PackageManager.PERMISSION_GRANTED;
        boolean coarse = ContextCompat.checkSelfPermission(ctx, Manifest.permission.ACCESS_COARSE_LOCATION)
                == PackageManager.PERMISSION_GRANTED;
        return fine || coarse;
    }

    private void requestLocationPermissions() {
        locationPermissionLauncher.launch(new String[]{
                Manifest.permission.ACCESS_FINE_LOCATION,
                Manifest.permission.ACCESS_COARSE_LOCATION
        });
    }

    @SuppressLint("MissingPermission")
    private void enableLocationComponent(@NonNull Style style) {
        if (!hasLocationPermission() || mapLibreMap == null) return;
        Context ctx = requireContext();

        LocationComponentOptions options = LocationComponentOptions.builder(ctx)
                .accuracyAlpha(0.25f)
                .build();

        LocationEngineRequest request = new LocationEngineRequest.Builder(1000L)
                .setFastestInterval(500L)
                .setPriority(LocationEngineRequest.PRIORITY_HIGH_ACCURACY)
                .build();

        LocationComponent lc = mapLibreMap.getLocationComponent();
        lc.activateLocationComponent(
                LocationComponentActivationOptions.builder(ctx, style)
                        .locationComponentOptions(options)
                        .locationEngineRequest(request)
                        .useDefaultLocationEngine(true)
                        .build()
        );
        lc.setLocationComponentEnabled(true);
        lc.setCameraMode(CameraMode.NONE);
        lc.setRenderMode(RenderMode.COMPASS);

        // Сразу показываем последнюю известную точку, не дожидаясь движения
        Location last = getBestLastKnownLocation();
        if (last != null) {
            lc.forceLocationUpdate(last);
        } else {
            requestSingleGpsFix(false);
        }
    }

    @SuppressLint("MissingPermission")
    @Nullable
    private Location getBestLastKnownLocation() {
        if (!hasLocationPermission() || locationManager == null) return null;

        Location best = null;
        List<String> providers = locationManager.getProviders(true);
        for (int i = 0; i < providers.size(); i++) {
            Location loc = locationManager.getLastKnownLocation(providers.get(i));
            if (loc == null) continue;
            if (best == null || loc.getAccuracy() < best.getAccuracy()) {
                best = loc;
            }
        }
        return best;
    }

    @SuppressLint("MissingPermission")
    private void requestSingleGpsFix(final boolean moveCamera) {
        if (!hasLocationPermission() || locationManager == null) return;
        if (!locationManager.isProviderEnabled(LocationManager.GPS_PROVIDER)) return;

        if (pendingGpsListener != null) {
            locationManager.removeUpdates(pendingGpsListener);
        }

        pendingGpsListener = new LocationListener() {
            @Override
            public void onLocationChanged(@NonNull Location location) {
                if (locationManager != null) {
                    locationManager.removeUpdates(this);
                }
                pendingGpsListener = null;

                if (!isAdded() || mapLibreMap == null) return;
                LocationComponent lc = mapLibreMap.getLocationComponent();
                if (lc.isLocationComponentActivated()) {
                    lc.forceLocationUpdate(location);
                }
                if (moveCamera) {
                    LatLng target = new LatLng(location.getLatitude(), location.getLongitude());
                    mapLibreMap.animateCamera(CameraUpdateFactory.newLatLngZoom(target, 15.5));
                }
            }
        };

        locationManager.requestLocationUpdates(
                LocationManager.GPS_PROVIDER, 500L, 0f, pendingGpsListener, Looper.getMainLooper()
        );
    }

    private Bitmap createPinBitmap(Context ctx) {
        int sizePx = Math.round(36 * ctx.getResources().getDisplayMetrics().density);
        Bitmap bitmap = Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(bitmap);

        float center = sizePx / 2f;
        float radius = sizePx / 2f - 4f;

        Paint borderPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        borderPaint.setColor(Color.WHITE);
        canvas.drawCircle(center, center, radius + 3f, borderPaint);

        Paint fillPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        fillPaint.setColor(ContextCompat.getColor(ctx, R.color.color_primary));
        canvas.drawCircle(center, center, radius, fillPaint);

        Drawable icon = ContextCompat.getDrawable(ctx, R.drawable.ic_places);
        if (icon != null) {
            int pad = Math.round(sizePx * 0.24f);
            icon.setBounds(pad, pad, sizePx - pad, sizePx - pad);
            icon.setTint(Color.WHITE);
            icon.draw(canvas);
        }
        return bitmap;
    }

    @Nullable
    private Bitmap loadScaledBitmap(Context ctx, int resId, int maxSidePx) {
        BitmapFactory.Options bounds = new BitmapFactory.Options();
        bounds.inJustDecodeBounds = true;
        BitmapFactory.decodeResource(ctx.getResources(), resId, bounds);

        int inSampleSize = 1;
        int maxDim = Math.max(bounds.outWidth, bounds.outHeight);
        while (maxDim / inSampleSize > maxSidePx) {
            inSampleSize *= 2;
        }

        BitmapFactory.Options opts = new BitmapFactory.Options();
        opts.inSampleSize = inSampleSize;
        opts.inPreferredConfig = Bitmap.Config.ARGB_8888;
        return BitmapFactory.decodeResource(ctx.getResources(), resId, opts);
    }

    private Bitmap rotateBitmap(Bitmap source, float angleDegrees) {
        if (angleDegrees == 0f) return source;
        Matrix matrix = new Matrix();
        matrix.postRotate(angleDegrees);
        Bitmap rotated = Bitmap.createBitmap(
                source, 0, 0, source.getWidth(), source.getHeight(), matrix, true
        );
        if (rotated != source) {
            source.recycle();
        }
        return rotated;
    }

    private boolean isLocationEnabled() {
        if (locationManager == null) return false;
        return locationManager.isProviderEnabled(LocationManager.GPS_PROVIDER)
                || locationManager.isProviderEnabled(LocationManager.NETWORK_PROVIDER);
    }

    private void showNoGpsDialog() {
        if (!isAdded()) return;
        NoGpsDialogFragment dialog = NoGpsDialogFragment.newInstance(hasLocationPermission());
        dialog.setOnManualStartListener(() -> {
            isSelectingManualStart = true;
            cardManualStartBanner.setVisibility(View.VISIBLE);
            bottomSheet.setVisibility(View.GONE);
        });
        dialog.show(getParentFragmentManager(), "no_gps_dialog");
    }

    private void showNoNetworkDialog() {
        if (!isAdded() || hasShownNoNetworkPrompt) return;
        hasShownNoNetworkPrompt = true;
        NoNetworkDialogFragment dialog = new NoNetworkDialogFragment();
        dialog.setOnRetryListener(() -> {
            hasShownNoNetworkPrompt = false;
            if (mapLibreMap != null) {
                mapLibreMap.setStyle(STYLE_URL, style -> {
                    if (!isAdded() || mapView == null) return;
                    loadedStyle = style;
                    addHistoricalLayer(requireContext(), style);
                    setupPlacesLayer(requireContext(), style);
                    setupManualStartLayer(requireContext(), style);
                    loadDataFromRepository();
                });
            }
        });
        dialog.show(getParentFragmentManager(), "no_network_dialog");
    }

    private void setupOutOfMapBanner(View view) {
        MaterialButton btnCenter = view.findViewById(R.id.btn_return_to_center);
        MaterialButton btn2026 = view.findViewById(R.id.btn_switch_to_2026);

        btnCenter.setOnClickListener(v -> {
            if (mapLibreMap != null) {
                mapLibreMap.animateCamera(
                        CameraUpdateFactory.newLatLngZoom(new LatLng(50.2567, 127.5216), 14.0)
                );
            }
            cardOutOfMapBanner.setVisibility(View.GONE);
        });

        btn2026.setOnClickListener(v -> {
            switchHistorical.setChecked(false);
            cardOutOfMapBanner.setVisibility(View.GONE);
        });
    }

    private void setupManualStartBanner(View view) {
        MaterialButton btnCancel = view.findViewById(R.id.btn_cancel_manual_start);
        btnCancel.setOnClickListener(v -> {
            isSelectingManualStart = false;
            cardManualStartBanner.setVisibility(View.GONE);
        });
    }

    private void checkOutOfHistoricalBounds() {
        if (cardOutOfMapBanner == null || mapLibreMap == null) return;
        boolean historicalVisible = switchHistorical.isChecked() && seekBarOpacity.getProgress() < 100;
        if (!historicalVisible) {
            cardOutOfMapBanner.setVisibility(View.GONE);
            return;
        }
        LatLng center = mapLibreMap.getCameraPosition().target;
        if (center == null) return;

        boolean outOfBounds = center.getLatitude() > NORTH_LAT
                || center.getLatitude() < SOUTH_LAT
                || center.getLongitude() > EAST_LON
                || center.getLongitude() < WEST_LON;
        cardOutOfMapBanner.setVisibility(outOfBounds ? View.VISIBLE : View.GONE);
    }

    private void setupManualStartLayer(Context ctx, Style style) {
        Bitmap startBitmap = createColoredPinBitmap(ctx, R.color.color_success, R.drawable.ic_my_location);
        style.addImage(MANUAL_START_ICON_ID, startBitmap);

        manualStartSource = new GeoJsonSource(MANUAL_START_SOURCE_ID);
        style.addSource(manualStartSource);

        SymbolLayer manualStartLayer = new SymbolLayer(MANUAL_START_LAYER_ID, MANUAL_START_SOURCE_ID)
                .withProperties(
                        PropertyFactory.iconImage(MANUAL_START_ICON_ID),
                        PropertyFactory.iconAllowOverlap(true),
                        PropertyFactory.iconIgnorePlacement(true),
                        PropertyFactory.iconAnchor(Property.ICON_ANCHOR_BOTTOM)
                );
        style.addLayer(manualStartLayer);

        SharedPreferences prefs = ctx.getSharedPreferences(StartActivity.PREFS_NAME, Context.MODE_PRIVATE);
        if (prefs.contains(KEY_MANUAL_START_LAT) && prefs.contains(KEY_MANUAL_START_LON)) {
            double lat = Double.longBitsToDouble(prefs.getLong(KEY_MANUAL_START_LAT, 0L));
            double lon = Double.longBitsToDouble(prefs.getLong(KEY_MANUAL_START_LON, 0L));
            manualStartPoint = new LatLng(lat, lon);
            updateManualStartMarker();
        }
    }

    private void saveAndShowManualStart(LatLng point) {
        manualStartPoint = point;
        isSelectingManualStart = false;
        cardManualStartBanner.setVisibility(View.GONE);

        requireContext().getSharedPreferences(StartActivity.PREFS_NAME, Context.MODE_PRIVATE)
                .edit()
                .putLong(KEY_MANUAL_START_LAT, Double.doubleToRawLongBits(point.getLatitude()))
                .putLong(KEY_MANUAL_START_LON, Double.doubleToRawLongBits(point.getLongitude()))
                .apply();

        updateManualStartMarker();
        Toast.makeText(requireContext(), "Точка старта выбрана вручную", Toast.LENGTH_SHORT).show();
    }

    private void updateManualStartMarker() {
        if (manualStartSource == null || manualStartPoint == null) return;
        Feature feature = Feature.fromGeometry(
                Point.fromLngLat(manualStartPoint.getLongitude(), manualStartPoint.getLatitude())
        );
        manualStartSource.setGeoJson(FeatureCollection.fromFeatures(new Feature[]{feature}));
    }

    private Bitmap createColoredPinBitmap(Context ctx, int colorResId, int iconResId) {
        int sizePx = Math.round(38 * ctx.getResources().getDisplayMetrics().density);
        Bitmap bitmap = Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(bitmap);

        float center = sizePx / 2f;
        float radius = sizePx / 2f - 4f;

        Paint borderPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        borderPaint.setColor(Color.WHITE);
        canvas.drawCircle(center, center, radius + 3f, borderPaint);

        Paint fillPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        fillPaint.setColor(ContextCompat.getColor(ctx, colorResId));
        canvas.drawCircle(center, center, radius, fillPaint);

        Drawable icon = ContextCompat.getDrawable(ctx, iconResId);
        if (icon != null) {
            int pad = Math.round(sizePx * 0.24f);
            icon.setBounds(pad, pad, sizePx - pad, sizePx - pad);
            icon.setTint(Color.WHITE);
            icon.draw(canvas);
        }
        return bitmap;
    }

    @Override
    public void onStart() {
        super.onStart();
        if (mapView != null) mapView.onStart();
    }

    @Override
    public void onResume() {
        super.onResume();
        if (mapView != null) mapView.onResume();
    }

    @Override
    public void onPause() {
        super.onPause();
        if (mapView != null) mapView.onPause();
    }

    @Override
    public void onStop() {
        super.onStop();
        if (mapView != null) mapView.onStop();
    }

    @Override
    public void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        if (mapView != null) mapView.onSaveInstanceState(outState);
    }

    @Override
    public void onLowMemory() {
        super.onLowMemory();
        if (mapView != null) mapView.onLowMemory();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        if (locationManager != null && pendingGpsListener != null) {
            locationManager.removeUpdates(pendingGpsListener);
            pendingGpsListener = null;
        }
        if (mapView != null) {
            mapView.onDestroy();
            mapView = null;
        }
        mapLibreMap = null;
        loadedStyle = null;
        historicalLayer = null;
        placesSource = null;
    }
}