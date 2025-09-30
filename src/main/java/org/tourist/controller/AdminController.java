package org.tourist.controller;

import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.tourist.dto.DestinationDto;
import org.tourist.dto.SignUpDto;
import org.tourist.entity.Destination;
import org.tourist.entity.Role;
import org.tourist.entity.User;
import org.tourist.repository.UserRepository;
import org.tourist.service.DestinationService;

import java.util.List;

@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
public class AdminController {

    private final DestinationService destinationService;
    private final UserRepository userRepository;
    private final ModelMapper modelMapper;

    // Admin can add new destinations
    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping("/destinations")
    public ResponseEntity<DestinationDto> addDestination(@RequestBody DestinationDto destination) {
        return ResponseEntity.ok(destinationService.save(destination));
    }

    // Admin can delete destinations
    // Only admin can delete destinations
//    @PreAuthorize("hasRole('ADMIN')")
//    @DeleteMapping("/destinations/{id}")
//    public ResponseEntity<Void> deleteDestination(@PathVariable Long id) {
//        destinationService.deleteDestination(id);
//        return ResponseEntity.noContent().build();
//    }

    // Admin can view all users
    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/users")
    public ResponseEntity<List<User>> getAllUsers() {
        return ResponseEntity.ok(userRepository.findAll());
    }

    // Admin can promote user to admin
    @PreAuthorize("hasRole('ADMIN')")
    @PutMapping("/users/{id}/promote")
    public ResponseEntity<SignUpDto> promoteToAdmin(@PathVariable Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found"));

        SignUpDto signUpDto = modelMapper.map(user,SignUpDto.class);
        signUpDto.setRole(Role.ADMIN);
        User newUser = modelMapper.map(signUpDto, User.class);
        return ResponseEntity.ok().body(modelMapper.map(userRepository.save(newUser),SignUpDto.class));
    }

    // Only admin can update destinations
    @PreAuthorize("hasRole('ADMIN')")
    @PutMapping("/{id}")
    public ResponseEntity<Destination> updateDestination(
            @PathVariable Long id,
            @RequestBody Destination destination) {
        return ResponseEntity.ok(destinationService.updateDestination(id, destination));
    }

}