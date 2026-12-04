package ru.blagguide.backend.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import ru.blagguide.backend.dto.CategoryDto;
import ru.blagguide.backend.repository.CategoryRepository;

import java.util.List;

@RestController
@RequestMapping("/api/categories")
public class CategoryController {

    private final CategoryRepository categoryRepository;

    public CategoryController(CategoryRepository categoryRepository) {
        this.categoryRepository = categoryRepository;
    }

    @GetMapping
    public List<CategoryDto> getAllCategories() {
        return categoryRepository.findAllByOrderByIdAsc()
                .stream()
                .map(CategoryDto::from)
                .toList();
    }
}
