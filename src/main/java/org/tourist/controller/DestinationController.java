package org.tourist.controller;



import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.tourist.dto.DestinationDto;
import org.tourist.service.DestinationService;

import java.util.*;

@RestController
@RequestMapping("/api/destinations")
@RequiredArgsConstructor
@CrossOrigin(origins = "http://127.0.0.1:5500") // allow frontend
public class DestinationController {


    private final DestinationService service;

    @GetMapping
    public List<DestinationDto> getAll() {
        return service.getAll();
    }

    @GetMapping("/{id}")
    public DestinationDto getById(@PathVariable Long id) {
        return service.getById(id);
    }

    @PostMapping
    public ResponseEntity<DestinationDto> create(@RequestBody DestinationDto d) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.save(d));
    }


    @GetMapping("/search")
    public List<DestinationDto> search(@RequestParam String place){
       return service.search(place);
    }

    @GetMapping("/trending")
    public List<DestinationDto> trending(){
        return service.getTrending();
    }


    @DeleteMapping("/destinations")
    public ResponseEntity<Void> deleteDestination() {
        service.deleteAllDestination();
        return ResponseEntity.noContent().build();
    }

}