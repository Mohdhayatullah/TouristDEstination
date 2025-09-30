package org.tourist.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;

@Entity
@Data
public class Destination {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Size(max = 100)
    @Column(name = "name")
    private String name;

    @Column(nullable = false)
    private String country;

    private String region;

    @Lob
    @Column(length = 1000000)
    private String description;

    @ElementCollection                     // <-- important
    @CollectionTable(name = "destination_images",
            joinColumns = @JoinColumn(name = "destination_id"))
    @Column(name = "hero_image_url")
    private List<String> heroImageURL = new ArrayList<>();

    private String bestSeason;

    @Column(name = "average_rating")
    private double averageRating;

    @Column(name = "review_count")
    private int reviewCount;

    @OneToMany(mappedBy = "destination", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<Favorite> favorites = new ArrayList<>();

    @OneToMany(mappedBy = "destination", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<Review> reviews = new ArrayList<>();
}
