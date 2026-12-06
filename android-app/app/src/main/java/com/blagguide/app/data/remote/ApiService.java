package com.blagguide.app.data.remote;

import com.blagguide.app.data.local.CategoryEntity;
import com.blagguide.app.data.local.PlaceEntity;
import com.blagguide.app.model.AuthRequest;
import com.blagguide.app.model.AuthResponse;
import com.blagguide.app.model.UserDto;
import retrofit2.http.Body;
import retrofit2.http.POST;
import java.util.List;

import retrofit2.Call;
import retrofit2.http.GET;
import retrofit2.http.Path;
import retrofit2.http.Query;

public interface ApiService {

    @GET("api/categories")
    Call<List<CategoryEntity>> getCategories();

    @GET("api/places")
    Call<List<PlaceEntity>> getPlaces(
            @Query("categoryId") Long categoryId,
            @Query("search") String search
    );

    @GET("api/places/{id}")
    Call<PlaceEntity> getPlaceById(@Path("id") long id);

    @GET("api/places/nearby")
    Call<List<PlaceEntity>> getNearbyPlaces(
            @Query("lat") double lat,
            @Query("lon") double lon,
            @Query("radius") Integer radius
    );

    @POST("api/auth/register")
    Call<AuthResponse> register(@Body AuthRequest request);

    @POST("api/auth/login")
    Call<AuthResponse> login(@Body AuthRequest request);

    @GET("api/auth/me")
    Call<UserDto> getCurrentUser();
}