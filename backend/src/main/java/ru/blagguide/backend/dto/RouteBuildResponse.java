package ru.blagguide.backend.dto;

import java.util.List;

public record RouteBuildResponse(
        double distanceMeters,
        double durationSeconds,
        List<List<Double>> coordinates
) {
}
