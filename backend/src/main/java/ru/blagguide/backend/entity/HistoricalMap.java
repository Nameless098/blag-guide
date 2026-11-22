package ru.blagguide.backend.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "historical_maps")
public class HistoricalMap {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 150)
    private String title;

    @Column(nullable = false)
    private Integer year;

    @Column(name = "overlay_url", nullable = false, length = 500)
    private String overlayUrl;

    @Column(name = "north_lat", nullable = false)
    private Double northLat;

    @Column(name = "south_lat", nullable = false)
    private Double southLat;

    @Column(name = "east_lon", nullable = false)
    private Double eastLon;

    @Column(name = "west_lon", nullable = false)
    private Double westLon;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public Integer getYear() { return year; }
    public void setYear(Integer year) { this.year = year; }

    public String getOverlayUrl() { return overlayUrl; }
    public void setOverlayUrl(String overlayUrl) { this.overlayUrl = overlayUrl; }

    public Double getNorthLat() { return northLat; }
    public void setNorthLat(Double northLat) { this.northLat = northLat; }

    public Double getSouthLat() { return southLat; }
    public void setSouthLat(Double southLat) { this.southLat = southLat; }

    public Double getEastLon() { return eastLon; }
    public void setEastLon(Double eastLon) { this.eastLon = eastLon; }

    public Double getWestLon() { return westLon; }
    public void setWestLon(Double westLon) { this.westLon = westLon; }
}
