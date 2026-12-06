package com.blagguide.app.data.local;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;

import java.util.List;

@Dao
public interface PlaceDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertCategories(List<CategoryEntity> categories);

    @Query("SELECT * FROM categories ORDER BY id ASC")
    List<CategoryEntity> getAllCategories();

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertPlaces(List<PlaceEntity> places);

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertPlace(PlaceEntity place);

    @Query("SELECT * FROM places ORDER BY id ASC")
    List<PlaceEntity> getAllPlaces();

    @Query("SELECT * FROM places WHERE categoryId = :categoryId ORDER BY id ASC")
    List<PlaceEntity> getPlacesByCategory(long categoryId);

    @Query("SELECT * FROM places WHERE id = :id LIMIT 1")
    PlaceEntity getPlaceById(long id);
}