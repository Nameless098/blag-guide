package com.blagguide.app.data.local;

import androidx.room.Entity;
import androidx.room.Ignore;
import androidx.room.PrimaryKey;

@Entity(tableName = "places")
public class PlaceEntity {

    @PrimaryKey
    private long id;
    private Long categoryId;
    private String categoryName;
    private String categorySlug;
    private String name;
    private String shortDescription;
    private String historyText;
    private String address;
    private double latitude;
    private double longitude;
    private String mainPhotoUrl;
    private String historicalPhotoUrl;
    private Integer historicalYear;

    // Это поле приходит только в запросе /nearby, в базе телефона его хранить не нужно
    @Ignore
    private Double distanceMeters;

    public PlaceEntity() {
    }

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }

    public Long getCategoryId() { return categoryId; }
    public void setCategoryId(Long categoryId) { this.categoryId = categoryId; }

    public String getCategoryName() { return categoryName; }
    public void setCategoryName(String categoryName) { this.categoryName = categoryName; }

    public String getCategorySlug() { return categorySlug; }
    public void setCategorySlug(String categorySlug) { this.categorySlug = categorySlug; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getShortDescription() { return shortDescription; }
    public void setShortDescription(String shortDescription) { this.shortDescription = shortDescription; }

    public String getHistoryText() { return historyText; }
    public void setHistoryText(String historyText) { this.historyText = historyText; }

    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }

    public double getLatitude() { return latitude; }
    public void setLatitude(double latitude) { this.latitude = latitude; }

    public double getLongitude() { return longitude; }
    public void setLongitude(double longitude) { this.longitude = longitude; }

    public String getMainPhotoUrl() { return mainPhotoUrl; }
    public void setMainPhotoUrl(String mainPhotoUrl) { this.mainPhotoUrl = mainPhotoUrl; }

    public String getHistoricalPhotoUrl() { return historicalPhotoUrl; }
    public void setHistoricalPhotoUrl(String historicalPhotoUrl) { this.historicalPhotoUrl = historicalPhotoUrl; }

    public Integer getHistoricalYear() { return historicalYear; }
    public void setHistoricalYear(Integer historicalYear) { this.historicalYear = historicalYear; }

    public Double getDistanceMeters() { return distanceMeters; }
    public void setDistanceMeters(Double distanceMeters) { this.distanceMeters = distanceMeters; }
}