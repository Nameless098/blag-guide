package com.blagguide.app.data.local;

import android.content.Context;

import com.google.gson.Gson;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.List;

public class LocalCatalogLoader {

    private static class CatalogPayload {
        List<CategoryEntity> categories;
        List<PlaceEntity> places;
    }

    public static synchronized void ensureSeeded(Context context, AppDatabase db) {
        PlaceDao dao = db.placeDao();
        List<CategoryEntity> existingCats = dao.getAllCategories();
        List<PlaceEntity> existingPlaces = dao.getAllPlaces();
        if (existingCats != null && !existingCats.isEmpty()
                && existingPlaces != null && !existingPlaces.isEmpty()) {
            return;
        }

        try (InputStream is = context.getAssets().open("catalog.json");
             BufferedReader reader = new BufferedReader(new InputStreamReader(is, StandardCharsets.UTF_8))) {
            CatalogPayload payload = new Gson().fromJson(reader, CatalogPayload.class);
            if (payload != null) {
                if (payload.categories != null && !payload.categories.isEmpty()) {
                    dao.insertCategories(payload.categories);
                }
                if (payload.places != null && !payload.places.isEmpty()) {
                    dao.insertPlaces(payload.places);
                }
            }
        } catch (Exception ignored) {
        }
    }
}
