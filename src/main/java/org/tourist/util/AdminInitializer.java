package org.tourist.util;

import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.event.EventListener;
import org.springframework.security.crypto.password.PasswordEncoder;
//import org.tourist.dto.SignUpDto;
import org.tourist.dto.SignUpDto;
import org.tourist.entity.Role;
import org.tourist.entity.User;
import org.tourist.repository.UserRepository;

@Configuration
@RequiredArgsConstructor
public class AdminInitializer {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final ModelMapper modelMapper;


    @Value("${app.admin.initial-password}")
    private String adminPassword;

    @Value("${app.admin.email}")  // Changed to match your log
    private String adminEmail;

    @Value("${app.admin.phone}")
    private String adminPhone;

    @EventListener(ApplicationReadyEvent.class)
    public void initializeAdmin() {
        System.out.println("admin password "+ adminPassword);
        if (!userRepository.existsByRole(Role.ADMIN)) {
           SignUpDto admin = SignUpDto.builder()
                    .name("Admin")
                    .email(adminEmail)
                    .phone(adminPhone)
                    .password(passwordEncoder.encode(adminPassword))
                    .role(Role.ADMIN)
                    .enabled(true)
                    .build();
//            SignUpDto admin = new SignUpDto()

            System.out.println("i am going for to store in db");
            User admin1 = modelMapper.map(admin, User.class);
            System.out.println("i am so close for to store in db");
            System.out.println("admin password "+ admin1.getPassword());
            userRepository.save(admin1);
            System.out.println("Initial admin user created with email: admin@example.com");
        }
    }
}
