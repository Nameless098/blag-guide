package ru.blagguide.backend.dto;

import java.util.List;

public record RouteBuildRequest(
        List<List<Double>> coordinates
) {
}
