package ru.blagguide.backend.dto;

import ru.blagguide.backend.entity.PlacePhoto;

public record PlacePhotoDto(
        Long id,
        String photoUrl,
        Boolean isHistorical,
        String caption
) {
    public static PlacePhotoDto from(PlacePhoto photo) {
        return new PlacePhotoDto(
                photo.getId(),
                photo.getPhotoUrl(),
                photo.getIsHistorical(),
                photo.getCaption()
        );
    }
}
