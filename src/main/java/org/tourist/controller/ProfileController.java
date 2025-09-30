package org.tourist.controller;


import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.tourist.dto.DestinationDto;
import org.tourist.dto.PasswordChangeDto;
import org.tourist.dto.SignUpDto;
import org.tourist.entity.User;
import org.tourist.service.AuthService;
import org.tourist.service.FavoriteService;
import org.tourist.service.UserService;

import java.io.IOException;
import java.util.List;

@RestController
@RequestMapping("/api/profile")
@CrossOrigin(origins = "http://127.0.0.1:5500")
@RequiredArgsConstructor
public class ProfileController {

    private final AuthService authService;
    private final FavoriteService favoriteService;
    private final UserService userService;
    private final PasswordEncoder passwordEncoder;

    // Get current user profile info
    @GetMapping
    public SignUpDto getProfile() {
        return authService.getCurrentUser();
    }

    // Update user profile info (name, phone)
    @PutMapping
    public SignUpDto updateProfile(@RequestBody SignUpDto updatedProfile) {
        return userService.updateUserProfile(updatedProfile);
    }

    // Upload profile photo
    @PostMapping(value = "/photo", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<String> uploadPhoto(@RequestParam("photo") MultipartFile photo) throws IOException {
        userService.updateProfilePhoto(photo);
        return ResponseEntity.ok("Profile photo updated successfully");
    }

    // Get user's favorite destinations
    @GetMapping("/favorites")
    public List<DestinationDto> getFavorites() {
        return favoriteService.getUserFavorites();
    }

    // Change password endpoint
    @PostMapping("/change-password")
    public ResponseEntity<String> changePassword(@RequestBody PasswordChangeDto dto) {
        SignUpDto currentUser  = authService.getCurrentUser ();
        User user = userService.findByEmail(currentUser .getEmail());

        if (!passwordEncoder.matches(dto.getCurrentPassword(), user.getPassword())) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Current password is incorrect");
        }

        if (dto.getNewPassword() == null || dto.getNewPassword().length() < 6) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("New password must be at least 6 characters");
        }

        user.setPassword(passwordEncoder.encode(dto.getNewPassword()));
        userService.save(user);

        return ResponseEntity.ok("Password changed successfully");
    }
}

