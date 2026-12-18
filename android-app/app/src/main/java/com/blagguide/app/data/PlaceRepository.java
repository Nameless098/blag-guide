package com.blagguide.app.data;

import android.content.Context;
import android.location.Location;
import android.os.Handler;
import android.os.Looper;

import com.blagguide.app.data.local.AppDatabase;
import com.blagguide.app.data.local.CategoryEntity;
import com.blagguide.app.data.local.LocalCatalogLoader;
import com.blagguide.app.data.local.PlaceEntity;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

public class PlaceRepository {

    public interface PlacesCallback {
        void onLoaded(List<PlaceEntity> places, boolean fromCache);
        void onError(String message);
    }

    public interface PlaceCallback {
        void onLoaded(PlaceEntity place);
        void onError(String message);
    }

    public interface CategoriesCallback {
        void onLoaded(List<CategoryEntity> categories, boolean fromCache);
        void onError(String message);
    }

    private final Context appContext;
    private final AppDatabase db;
    private final Handler mainHandler = new Handler(Looper.getMainLooper());

    public PlaceRepository(Context context) {
        this.appContext = context.getApplicationContext();
        this.db = AppDatabase.getInstance(this.appContext);
    }

    public void loadPlaces(final PlacesCallback callback) {
        new Thread(new Runnable() {
            @Override
            public void run() {
                try {
                    LocalCatalogLoader.ensureSeeded(appContext, db);
                    final List<PlaceEntity> places = db.placeDao().getAllPlaces();
                    mainHandler.post(new Runnable() {
                        @Override
                        public void run() {
                            if (places != null && !places.isEmpty()) {
                                callback.onLoaded(places, false);
                            } else {
                                callback.onError("Локальный каталог мест пуст");
                            }
                        }
                    });
                } catch (final Exception ex) {
                    mainHandler.post(new Runnable() {
                        @Override
                        public void run() {
                            callback.onError("Ошибка чтения локальной БД: " + ex.getMessage());
                        }
                    });
                }
            }
        }).start();
    }

    public void loadCategories(final CategoriesCallback callback) {
        new Thread(new Runnable() {
            @Override
            public void run() {
                try {
                    LocalCatalogLoader.ensureSeeded(appContext, db);
                    final List<CategoryEntity> categories = db.placeDao().getAllCategories();
                    mainHandler.post(new Runnable() {
                        @Override
                        public void run() {
                            if (categories != null && !categories.isEmpty()) {
                                callback.onLoaded(categories, false);
                            } else {
                                callback.onError("Локальный список категорий пуст");
                            }
                        }
                    });
                } catch (final Exception ex) {
                    mainHandler.post(new Runnable() {
                        @Override
                        public void run() {
                            callback.onError("Ошибка чтения локальной БД: " + ex.getMessage());
                        }
                    });
                }
            }
        }).start();
    }

    public void loadNearbyPlaces(
            final double lat,
            final double lon,
            final double radiusMeters,
            final PlacesCallback callback
    ) {
        new Thread(new Runnable() {
            @Override
            public void run() {
                try {
                    LocalCatalogLoader.ensureSeeded(appContext, db);
                    List<PlaceEntity> all = db.placeDao().getAllPlaces();
                    final List<PlaceEntity> nearby = new ArrayList<>();
                    float[] results = new float[1];

                    if (all != null) {
                        for (PlaceEntity place : all) {
                            Location.distanceBetween(
                                    lat, lon,
                                    place.getLatitude(), place.getLongitude(),
                                    results
                            );
                            double dist = Math.round(results[0] * 10.0) / 10.0;
                            if (dist <= radiusMeters) {
                                place.setDistanceMeters(dist);
                                nearby.add(place);
                            }
                        }
                    }

                    Collections.sort(nearby, new Comparator<PlaceEntity>() {
                        @Override
                        public int compare(PlaceEntity a, PlaceEntity b) {
                            double da = a.getDistanceMeters() != null ? a.getDistanceMeters() : Double.MAX_VALUE;
                            double dbVal = b.getDistanceMeters() != null ? b.getDistanceMeters() : Double.MAX_VALUE;
                            return Double.compare(da, dbVal);
                        }
                    });

                    mainHandler.post(new Runnable() {
                        @Override
                        public void run() {
                            callback.onLoaded(nearby, false);
                        }
                    });
                } catch (final Exception ex) {
                    mainHandler.post(new Runnable() {
                        @Override
                        public void run() {
                            callback.onError("Ошибка геопоиска: " + ex.getMessage());
                        }
                    });
                }
            }
        }).start();
    }

    public void loadPlaceById(final long placeId, final PlaceCallback callback) {
        new Thread(new Runnable() {
            @Override
            public void run() {
                try {
                    LocalCatalogLoader.ensureSeeded(appContext, db);
                    final PlaceEntity place = db.placeDao().getPlaceById(placeId);
                    mainHandler.post(new Runnable() {
                        @Override
                        public void run() {
                            if (place != null) {
                                callback.onLoaded(place);
                            } else {
                                callback.onError("Место не найдено");
                            }
                        }
                    });
                } catch (final Exception ex) {
                    mainHandler.post(new Runnable() {
                        @Override
                        public void run() {
                            callback.onError("Ошибка чтения места: " + ex.getMessage());
                        }
                    });
                }
            }
        }).start();
    }
}
