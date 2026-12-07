package com.blagguide.app.ui.map;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.SeekBar;
import android.graphics.Matrix;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.blagguide.app.R;
import com.google.android.material.switchmaterial.SwitchMaterial;

import org.osmdroid.config.Configuration;
import org.osmdroid.tileprovider.tilesource.TileSourceFactory;
import org.osmdroid.util.GeoPoint;
import org.osmdroid.views.MapView;
import org.osmdroid.views.overlay.GroundOverlay;

public class MapFragment extends Fragment {

    // Границы исторического центра Благовещенска (от Набережной до ул. Северной)
    private static final double NORTH_LAT = 50.2735;
    private static final double SOUTH_LAT = 50.2445;
    private static final double WEST_LON  = 127.5030;
    private static final double EAST_LON  = 127.5900;

    private static final int MAX_MAP_TEXTURE_PX = 1536;

    private static final float MAP_ROTATION_DEG = 6.0f;

    private MapView mapView;
    private GroundOverlay historicalOverlay;
    private SeekBar seekBarOpacity;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        Context ctx = requireContext();
        // Обязательно до создания MapView, иначе тайлы не загрузятся
        Configuration.getInstance().load(ctx, ctx.getSharedPreferences("osmdroid", Context.MODE_PRIVATE));
        Configuration.getInstance().setUserAgentValue(ctx.getPackageName());

        View view = inflater.inflate(R.layout.fragment_map, container, false);
        mapView = view.findViewById(R.id.map_view);
        mapView.setTileSource(TileSourceFactory.MAPNIK);
        mapView.setMultiTouchControls(true);

        // Центр набережной / Триумфальной арки в Благовещенске
        GeoPoint blagCenter = new GeoPoint(50.2567, 127.5216);
        mapView.getController().setZoom(15.0);
        mapView.getController().setCenter(blagCenter);

        setupHistoricalMapOverlay(ctx, view);

        return view;
    }

    private void setupHistoricalMapOverlay(Context ctx, View view) {
        SwitchMaterial switchHistorical = view.findViewById(R.id.switch_historical_map);
        seekBarOpacity = view.findViewById(R.id.seekbar_map_opacity);

        Bitmap mapBitmap = loadScaledBitmap(ctx, R.drawable.map_blag_1910, MAX_MAP_TEXTURE_PX);
        if (mapBitmap != null) {
            mapBitmap = rotateBitmap(mapBitmap, MAP_ROTATION_DEG);
            historicalOverlay = new GroundOverlay();
            historicalOverlay.setPosition(
                    new GeoPoint(NORTH_LAT, WEST_LON),
                    new GeoPoint(SOUTH_LAT, EAST_LON)
            );
            historicalOverlay.setImage(mapBitmap);
            // 0.0f = полностью видна (1910), 1.0f = полностью прозрачна (2026)
            historicalOverlay.setTransparency(seekBarOpacity.getProgress() / 100f);
            mapView.getOverlays().add(historicalOverlay);
        }

        switchHistorical.setOnCheckedChangeListener((buttonView, isChecked) -> {
            seekBarOpacity.setEnabled(isChecked);
            seekBarOpacity.setAlpha(isChecked ? 1.0f : 0.4f);
            if (historicalOverlay != null) {
                historicalOverlay.setEnabled(isChecked);
                mapView.invalidate();
            }
        });

        seekBarOpacity.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                if (historicalOverlay != null) {
                    historicalOverlay.setTransparency(progress / 100f);
                    mapView.invalidate();
                }
            }

            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {
            }

            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {
            }
        });
    }

    /**
     * Загружает картинку карты с ограничением по размеру, чтобы не тормозила отрисовка
     * и не возникало OutOfMemoryError на слабых устройствах.
     */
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
    public void onDestroyView() {
        super.onDestroyView();
        if (mapView != null) {
            mapView.onDetach();
            mapView = null;
        }
        historicalOverlay = null;
    }
}