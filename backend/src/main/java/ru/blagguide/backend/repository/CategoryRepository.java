package ru.blagguide.backend.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.blagguide.backend.entity.Category;

import java.util.List;

public interface CategoryRepository extends JpaRepository<Category, Long> {

    List<Category> findAllByOrderByIdAsc();
}
