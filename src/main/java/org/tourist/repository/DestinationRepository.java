package org.tourist.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.tourist.dto.DestinationDto;
import org.tourist.entity.Destination;

import java.util.HashSet;
import java.util.List;

public interface DestinationRepository extends JpaRepository<Destination, Long> {

    // search by name (used in /api/destinations/search?q=...)
    List<Destination> findByNameContainingIgnoreCase(String name);

    // trending (top reviewed)
    List<Destination> findTopAllByOrderByReviewCountDesc();
}
