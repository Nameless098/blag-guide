package ru.blagguide.backend.dto;

public record NearbyPlaceDto(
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
        Integer historicalYear,
        Double distanceMeters
) {
}
