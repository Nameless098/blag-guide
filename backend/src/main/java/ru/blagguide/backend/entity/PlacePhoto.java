package ru.blagguide.backend.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "place_photos")
public class PlacePhoto {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "place_id", nullable = false)
    private Place place;

    @Column(name = "photo_url", nullable = false, length = 500)
    private String photoUrl;

    @Column(name = "is_historical", nullable = false)
    private Boolean isHistorical = false;

    @Column(length = 255)
    private String caption;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Place getPlace() { return place; }
    public void setPlace(Place place) { this.place = place; }

    public String getPhotoUrl() { return photoUrl; }
    public void setPhotoUrl(String photoUrl) { this.photoUrl = photoUrl; }

    public Boolean getIsHistorical() { return isHistorical; }
    public void setIsHistorical(Boolean isHistorical) { this.isHistorical = isHistorical; }

    public String getCaption() { return caption; }
    public void setCaption(String caption) { this.caption = caption; }
}
