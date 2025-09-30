package org.tourist.service;



import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.tourist.dto.DestinationDto;
import org.tourist.dto.FavoriteDto;
import org.tourist.dto.ReviewDto;
import org.tourist.dto.SignUpDto;
import org.tourist.entity.Destination;
import org.tourist.entity.Favorite;
import org.tourist.entity.Review;
import org.tourist.entity.User;
import org.tourist.repository.DestinationRepository;
import org.tourist.repository.FavoriteRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class FavoriteService {

    private final FavoriteRepository favoriteRepo;
    private final DestinationRepository destinationRepo;
    private final AuthService authService;
    private final ModelMapper modelMapper;

    // Get user’s favorites
    public List<DestinationDto> getUserFavorites() {
        SignUpDto user = authService.getCurrentUser();
        List<FavoriteDto> favs = favoriteRepo.findByUserId(user.getId());
        if(favs != null){
            DestinationDto favoriteDto = new DestinationDto();
            favoriteDto.setFavorites(null);
            return List.of(favoriteDto);
        }
        try {
            return favs.stream()
                    .map(FavoriteDto::getDestination)
                    .collect(Collectors.toList());
        }catch (Exception e){
            return List.of(null);
        }
    }

    // Add destination to favorites
//    public void addToFavorites(Long destinationId) {
//        SignUpDto user = authService.getCurrentUser();
//        Destination destination = destinationRepo.findById(destinationId).orElseThrow();
//
//        if(favoriteRepo.existsByUserIdAndDestination(user.getId(), destination)) {
//            throw new RuntimeException("Already in favorites");
//        }
//
//        FavoriteDto fav = FavoriteDto.builder().build();
//
//        favoriteRepo.save(modelMapper.map(fav, Favorite.class));
//
//
//    }
    public void addToFavorites(Long destinationId) {
        SignUpDto user = authService.getCurrentUser();
        Destination destination = destinationRepo.findById(destinationId).orElseThrow();

        if (favoriteRepo.existsByUserIdAndDestination(user.getId(), destination)) {
            throw new RuntimeException("Already in favorites");
        }
        FavoriteDto favorite = new FavoriteDto();
        favorite.setUserId(user.getId());
        favorite.setDestination(modelMapper.map(destination,DestinationDto.class));
        favorite.setLocalDate(LocalDate.now());
        Favorite saved = modelMapper.map(favorite, Favorite.class);
        favoriteRepo.save(saved);
    }

    // Remove from favorites
    public void removeFromFavorites(Long destinationId) {
        SignUpDto user = authService.getCurrentUser();
        Destination destination = destinationRepo.findById(destinationId).orElseThrow();
        favoriteRepo.deleteByUserIdAndDestination(user.getId(), destination);
    }

    // Check status
    public boolean isFavorite(Long destinationId) {
        SignUpDto user = authService.getCurrentUser();
        Destination destination = destinationRepo.findById(destinationId).orElseThrow();
        return favoriteRepo.existsByUserIdAndDestination(user.getId(), destination);
    }
}
