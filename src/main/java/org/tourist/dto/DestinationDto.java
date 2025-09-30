package org.tourist.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import lombok.*;
import org.tourist.entity.Destination;
import org.tourist.entity.Favorite;
import org.tourist.entity.Review;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class DestinationDto{

    @NotBlank(message = "title is required")
    private String name;

    @NotBlank(message = "country is required")
    private String country;

    @NotBlank(message = "region is required")
    private String region;

    @NotBlank(message = "description is required")
    private String description;

    @NotBlank(message = "images is required")
    private List<String> heroImageURL = new ArrayList<>();

    private String bestSeason;

    private double averageRating;

    private int reviewCount;

    private List<Favorite> favorites = new ArrayList<>();

    private List<Review> reviews = new ArrayList<>();
}
