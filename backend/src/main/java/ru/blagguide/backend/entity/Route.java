package ru.blagguide.backend.entity;

import jakarta.persistence.*;
import org.locationtech.jts.geom.LineString;

import java.math.BigDecimal;

@Entity
@Table(name = "routes")
public class Route {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 150)
    private String title;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String description;

    @Column(name = "duration_minutes", nullable = false)
    private Integer durationMinutes;

    @Column(name = "distance_km", nullable = false, precision = 4, scale = 2)
    private BigDecimal distanceKm;

    @Column(name = "is_one_day_tour", nullable = false)
    private Boolean isOneDayTour = false;

    @Column(name = "cover_photo_url", length = 500)
    private String coverPhotoUrl;

    @Column(name = "path_geometry", columnDefinition = "geography(LineString, 4326)")
    private LineString pathGeometry;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public Integer getDurationMinutes() { return durationMinutes; }
    public void setDurationMinutes(Integer durationMinutes) { this.durationMinutes = durationMinutes; }

    public BigDecimal getDistanceKm() { return distanceKm; }
    public void setDistanceKm(BigDecimal distanceKm) { this.distanceKm = distanceKm; }

    public Boolean getIsOneDayTour() { return isOneDayTour; }
    public void setIsOneDayTour(Boolean isOneDayTour) { this.isOneDayTour = isOneDayTour; }

    public String getCoverPhotoUrl() { return coverPhotoUrl; }
    public void setCoverPhotoUrl(String coverPhotoUrl) { this.coverPhotoUrl = coverPhotoUrl; }

    public LineString getPathGeometry() { return pathGeometry; }
    public void setPathGeometry(LineString pathGeometry) { this.pathGeometry = pathGeometry; }
}
