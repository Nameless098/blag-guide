package ru.blagguide.backend.dto;

import ru.blagguide.backend.entity.Category;
import ru.blagguide.backend.entity.Place;

public record PlaceSummaryDto(
        Long id,
        Long categoryId,
        String categoryName,
        String categorySlug,
        String name,
        String shortDescription,
        String address,
        Double latitude,
        Double longitude,
        String mainPhotoUrl,
        String historicalPhotoUrl,
        Integer historicalYear
) {
    public static PlaceSummaryDto from(Place place) {
        Category cat = place.getCategory();
        return new PlaceSummaryDto(
                place.getId(),
                cat != null ? cat.getId() : null,
                cat != null ? cat.getName() : null,
                cat != null ? cat.getSlug() : null,
                place.getName(),
                place.getShortDescription(),
                place.getAddress(),
                place.getLatitude(),
                place.getLongitude(),
                place.getMainPhotoUrl(),
                place.getHistoricalPhotoUrl(),
                place.getHistoricalYear()
        );
    }
}
