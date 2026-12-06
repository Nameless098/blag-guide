package com.blagguide.app.data;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;

import com.blagguide.app.data.local.AppDatabase;
import com.blagguide.app.data.local.CategoryEntity;
import com.blagguide.app.data.local.PlaceEntity;
import com.blagguide.app.data.remote.ApiService;
import com.blagguide.app.data.remote.RetrofitClient;

import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class PlaceRepository {

    public interface PlacesCallback {
        void onLoaded(List<PlaceEntity> places, boolean fromCache);
        void onError(String message);
    }

    public interface CategoriesCallback {
        void onLoaded(List<CategoryEntity> categories, boolean fromCache);
        void onError(String message);
    }

    private final AppDatabase db;
    private final ApiService api;
    private final Handler mainHandler = new Handler(Looper.getMainLooper());

    public PlaceRepository(Context context) {
        db = AppDatabase.getInstance(context);
        api = RetrofitClient.getApiService(context);
    }

    public void loadPlaces(final PlacesCallback callback) {
        api.getPlaces(null, null).enqueue(new Callback<List<PlaceEntity>>() {
            @Override
            public void onResponse(Call<List<PlaceEntity>> call, Response<List<PlaceEntity>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    final List<PlaceEntity> serverPlaces = response.body();

                    new Thread(new Runnable() {
                        @Override
                        public void run() {
                            // Не затираем историю места, если она уже была сохранена в телефоне
                            for (int i = 0; i < serverPlaces.size(); i++) {
                                PlaceEntity item = serverPlaces.get(i);
                                PlaceEntity old = db.placeDao().getPlaceById(item.getId());
                                if (old != null && item.getHistoryText() == null) {
                                    item.setHistoryText(old.getHistoryText());
                                }
                            }
                            db.placeDao().insertPlaces(serverPlaces);

                            mainHandler.post(new Runnable() {
                                @Override
                                public void run() {
                                    callback.onLoaded(serverPlaces, false);
                                }
                            });
                        }
                    }).start();
                } else {
                    loadPlacesFromCache(callback, "Ошибка сервера: " + response.code());
                }
            }

            @Override
            public void onFailure(Call<List<PlaceEntity>> call, Throwable t) {
                loadPlacesFromCache(callback, "Нет связи с сервером: " + t.getMessage());
            }
        });
    }

    public void loadCategories(final CategoriesCallback callback) {
        api.getCategories().enqueue(new Callback<List<CategoryEntity>>() {
            @Override
            public void onResponse(Call<List<CategoryEntity>> call, Response<List<CategoryEntity>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    final List<CategoryEntity> serverCategories = response.body();
                    new Thread(new Runnable() {
                        @Override
                        public void run() {
                            db.placeDao().insertCategories(serverCategories);
                            mainHandler.post(new Runnable() {
                                @Override
                                public void run() {
                                    callback.onLoaded(serverCategories, false);
                                }
                            });
                        }
                    }).start();
                } else {
                    loadCategoriesFromCache(callback, "Ошибка сервера: " + response.code());
                }
            }

            @Override
            public void onFailure(Call<List<CategoryEntity>> call, Throwable t) {
                loadCategoriesFromCache(callback, "Нет связи с сервером: " + t.getMessage());
            }
        });
    }

    private void loadPlacesFromCache(final PlacesCallback callback, final String errorReason) {
        new Thread(new Runnable() {
            @Override
            public void run() {
                final List<PlaceEntity> cached = db.placeDao().getAllPlaces();
                mainHandler.post(new Runnable() {
                    @Override
                    public void run() {
                        if (cached != null && !cached.isEmpty()) {
                            callback.onLoaded(cached, true);
                        } else {
                            callback.onError(errorReason);
                        }
                    }
                });
            }
        }).start();
    }

    private void loadCategoriesFromCache(final CategoriesCallback callback, final String errorReason) {
        new Thread(new Runnable() {
            @Override
            public void run() {
                final List<CategoryEntity> cached = db.placeDao().getAllCategories();
                mainHandler.post(new Runnable() {
                    @Override
                    public void run() {
                        if (cached != null && !cached.isEmpty()) {
                            callback.onLoaded(cached, true);
                        } else {
                            callback.onError(errorReason);
                        }
                    }
                });
            }
        }).start();
    }
}