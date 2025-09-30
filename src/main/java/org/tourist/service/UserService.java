package org.tourist.service;

import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import org.tourist.dto.SignUpDto;
import org.tourist.entity.User;
import org.tourist.repository.UserRepository;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final AuthService authService;
    private final ModelMapper modelMapper;

    private final Path uploadDir = Paths.get("uploads/profile-photos");

    public SignUpDto updateUserProfile(SignUpDto updatedProfile) {
        User user = userRepository.findByEmail(updatedProfile.getEmail())
                .orElseThrow(() -> new RuntimeException("User not found"));

        SignUpDto newUser = modelMapper.map(user,SignUpDto.class);
        newUser.setName(updatedProfile.getName());
        newUser.setPhone(updatedProfile.getPhone());
        // Add other fields if needed

        userRepository.save(modelMapper.map(newUser,User.class));
        return modelMapper.map(user, SignUpDto.class);
    }

    public void updateProfilePhoto(MultipartFile photo) throws IOException {
        System.out.println("before Call getCurrent method");
        SignUpDto currentUser = authService.getCurrentUser();
        System.out.println("After Call getCurrent method");
        User user = userRepository.findByEmail(currentUser.getEmail())
                .orElseThrow(() -> new RuntimeException("User not found"));

        if (!Files.exists(uploadDir)) {
            Files.createDirectories(uploadDir);
        }

        String filename = "user-" + user.getId() + "-" + System.currentTimeMillis() + "-" + photo.getOriginalFilename();
        Path filePath = uploadDir.resolve(filename);
        Files.write(filePath, photo.getBytes());

        // Save photo path or URL in user entity (add a field photoUrl in User entity)
        user.setPhotoUrl("/uploads/profile-photos/" + filename);
        userRepository.save(user);
    }


    public User findByEmail(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User  not found"));
    }

    public void save(User user) {
        userRepository.save(user);
    }

}