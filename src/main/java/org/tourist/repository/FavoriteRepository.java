package org.tourist.repository;



import org.springframework.stereotype.Repository;
import org.tourist.dto.FavoriteDto;
import org.tourist.entity.Destination;
import org.tourist.entity.Favorite;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

@Repository
public interface FavoriteRepository extends JpaRepository<Favorite, Long> {
    List<FavoriteDto> findByUserId(Long userId);
    Optional<FavoriteDto> findByUserIdAndDestination(Long userId, Destination destination);
    boolean existsByUserIdAndDestination(Long userId, Destination destination);
    void deleteByUserIdAndDestination(Long userId, Destination destination);
}
