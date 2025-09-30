package org.tourist.controller;


import org.springframework.beans.factory.annotation.Autowired;
import org.tourist.dto.DestinationDto;
import org.tourist.service.FavoriteService;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/favorites")
@CrossOrigin(origins = "http://127.0.0.1:5500")
@RequiredArgsConstructor
public class FavoriteController {


    private final FavoriteService favService;

    // get user’s favorites (requires JWT)
    @GetMapping
    public List<DestinationDto> getFavorites() {
        return favService.getUserFavorites();
    }

    // add to favorites
    @PostMapping
    public String addToFavorites(@RequestBody DestinationDto req) {
//        favService.addToFavorites(req.getId());
        return "Added to favorites";
    }

    // remove
    @DeleteMapping("/{destinationId}")
    public String removeFavorite(@PathVariable Long destinationId) {
        favService.removeFromFavorites(destinationId);
        return "Removed from favorites";
    }

    // check if favorite
    @GetMapping("/{destinationId}/check")
    public boolean isFavorite(@PathVariable Long destinationId) {
        return favService.isFavorite(destinationId);
    }
}
