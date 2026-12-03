package ru.blagguide.backend.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.blagguide.backend.entity.PlacePhoto;

import java.util.List;

public interface PlacePhotoRepository extends JpaRepository<PlacePhoto, Long> {

    List<PlacePhoto> findByPlaceIdOrderByIdAsc(Long placeId);
}
