package ru.blagguide.backend.dto;

import ru.blagguide.backend.entity.Category;

public record CategoryDto(
        Long id,
        String name,
        String slug,
        String iconName
) {
    public static CategoryDto from(Category category) {
        return new CategoryDto(
                category.getId(),
                category.getName(),
                category.getSlug(),
                category.getIconName()
        );
    }
}
