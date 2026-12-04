package ru.blagguide.backend.dto;

import ru.blagguide.backend.entity.Category;
import ru.blagguide.backend.entity.Place;

import java.util.List;

public record PlaceDetailDto(
        Long id,
        Long categoryId,
        String categoryName,
        String categorySlug,
        String name,
        String shortDescription,
        String historyText,
        String address,
        Double latitude,
        Double longitude,
        String mainPhotoUrl,
        String historicalPhotoUrl,
        Integer historicalYear,
        List<PlacePhotoDto> photos
) {
    public static PlaceDetailDto from(Place place, List<PlacePhotoDto> photos) {
        Category cat = place.getCategory();
        return new PlaceDetailDto(
                place.getId(),
                cat != null ? cat.getId() : null,
                cat != null ? cat.getName() : null,
                cat != null ? cat.getSlug() : null,
                place.getName(),
                place.getShortDescription(),
                place.getHistoryText(),
                place.getAddress(),
                place.getLatitude(),
                place.getLongitude(),
                place.getMainPhotoUrl(),
                place.getHistoricalPhotoUrl(),
                place.getHistoricalYear(),
                photos
        );
    }
}
