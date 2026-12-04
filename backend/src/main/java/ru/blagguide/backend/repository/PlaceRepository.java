package ru.blagguide.backend.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import ru.blagguide.backend.entity.Place;

import java.util.List;
import java.util.Optional;

public interface PlaceRepository extends JpaRepository<Place, Long>, JpaSpecificationExecutor<Place> {

    @Query("SELECT p FROM Place p LEFT JOIN FETCH p.category WHERE p.id = :id")
    Optional<Place> findByIdWithCategory(@Param("id") Long id);

    @Query(value = """
            SELECT p.id AS id,
                   p.category_id AS categoryId,
                   c.name AS categoryName,
                   c.slug AS categorySlug,
                   p.name AS name,
                   p.short_description AS shortDescription,
                   p.address AS address,
                   p.latitude AS latitude,
                   p.longitude AS longitude,
                   p.main_photo_url AS mainPhotoUrl,
                   p.historical_photo_url AS historicalPhotoUrl,
                   p.historical_year AS historicalYear,
                   ROUND(ST_Distance(p.location, ST_SetSRID(ST_MakePoint(:lon, :lat), 4326)::geography)::numeric, 1)::double precision AS distanceMeters
            FROM places p
            LEFT JOIN categories c ON c.id = p.category_id
            WHERE ST_DWithin(p.location, ST_SetSRID(ST_MakePoint(:lon, :lat), 4326)::geography, :radius)
            ORDER BY distanceMeters ASC
            """, nativeQuery = true)
    List<NearbyPlaceProjection> findNearby(
            @Param("lat") double lat,
            @Param("lon") double lon,
            @Param("radius") double radius
    );

    interface NearbyPlaceProjection {
        Long getId();
        Long getCategoryId();
        String getCategoryName();
        String getCategorySlug();
        String getName();
        String getShortDescription();
        String getAddress();
        Double getLatitude();
        Double getLongitude();
        String getMainPhotoUrl();
        String getHistoricalPhotoUrl();
        Integer getHistoricalYear();
        Double getDistanceMeters();
    }
}
