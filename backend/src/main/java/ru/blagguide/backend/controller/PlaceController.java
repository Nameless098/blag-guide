package ru.blagguide.backend.controller;

import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.JoinType;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import ru.blagguide.backend.dto.NearbyPlaceDto;
import ru.blagguide.backend.dto.PlaceDetailDto;
import ru.blagguide.backend.dto.PlacePhotoDto;
import ru.blagguide.backend.dto.PlaceSummaryDto;
import ru.blagguide.backend.entity.Category;
import ru.blagguide.backend.entity.Place;
import ru.blagguide.backend.repository.PlacePhotoRepository;
import ru.blagguide.backend.repository.PlaceRepository;

import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping("/api/places")
public class PlaceController {

    private final PlaceRepository placeRepository;
    private final PlacePhotoRepository placePhotoRepository;

    public PlaceController(PlaceRepository placeRepository, PlacePhotoRepository placePhotoRepository) {
        this.placeRepository = placeRepository;
        this.placePhotoRepository = placePhotoRepository;
    }

    @GetMapping
    public List<PlaceSummaryDto> getPlaces(
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) String search,
            @RequestParam(required = false) String q
    ) {
        String rawSearch = (search != null && !search.isBlank()) ? search : q;
        String searchPattern = (rawSearch != null && !rawSearch.isBlank())
                ? "%" + rawSearch.trim().toLowerCase() + "%"
                : null;
        String categorySlug = (category != null && !category.isBlank())
                ? category.trim().toLowerCase()
                : null;

        Specification<Place> spec = (root, query, cb) -> {
            if (query != null && Place.class.equals(query.getResultType())) {
                root.fetch("category", JoinType.LEFT);
            }
            List<Predicate> predicates = new ArrayList<>();
            if (categoryId != null) {
                predicates.add(cb.equal(root.get("category").get("id"), categoryId));
            }
            if (categorySlug != null) {
                Join<Place, Category> catJoin = root.join("category", JoinType.LEFT);
                predicates.add(cb.equal(cb.lower(catJoin.get("slug")), categorySlug));
            }
            if (searchPattern != null) {
                predicates.add(cb.like(cb.lower(root.get("name")), searchPattern));
            }
            return cb.and(predicates.toArray(new Predicate[0]));
        };

        return placeRepository.findAll(spec, Sort.by(Sort.Direction.ASC, "id"))
                .stream()
                .map(PlaceSummaryDto::from)
                .toList();
    }

    @GetMapping("/nearby")
    public ResponseEntity<List<NearbyPlaceDto>> getNearbyPlaces(
            @RequestParam double lat,
            @RequestParam double lon,
            @RequestParam(defaultValue = "1000") double radius
    ) {
        if (lat < -90 || lat > 90 || lon < -180 || lon > 180 || radius <= 0) {
            return ResponseEntity.badRequest().build();
        }

        List<NearbyPlaceDto> result = placeRepository.findNearby(lat, lon, radius)
                .stream()
                .map(p -> new NearbyPlaceDto(
                        p.getId(),
                        p.getCategoryId(),
                        p.getCategoryName(),
                        p.getCategorySlug(),
                        p.getName(),
                        p.getShortDescription(),
                        p.getAddress(),
                        p.getLatitude(),
                        p.getLongitude(),
                        p.getMainPhotoUrl(),
                        p.getHistoricalPhotoUrl(),
                        p.getHistoricalYear(),
                        p.getDistanceMeters()
                ))
                .toList();

        return ResponseEntity.ok(result);
    }

    @GetMapping("/{id}")
    public ResponseEntity<PlaceDetailDto> getPlaceById(@PathVariable Long id) {
        return placeRepository.findByIdWithCategory(id)
                .map(place -> {
                    List<PlacePhotoDto> photos = placePhotoRepository.findByPlaceIdOrderByIdAsc(id)
                            .stream()
                            .map(PlacePhotoDto::from)
                            .toList();
                    return ResponseEntity.ok(PlaceDetailDto.from(place, photos));
                })
                .orElseGet(() -> ResponseEntity.notFound().build());
    }
}
