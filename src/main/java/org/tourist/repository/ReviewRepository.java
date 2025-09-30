package org.tourist.repository;


import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import org.tourist.dto.DestinationDto;
import org.tourist.dto.ReviewDto;
import org.tourist.entity.Destination;
import org.tourist.entity.Review;


import java.util.List;

@Repository
public interface ReviewRepository extends JpaRepository<Review, Long> {
    List<Review> findByDestination(Destination destination);
}