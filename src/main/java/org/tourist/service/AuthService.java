package org.tourist.service;



import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.multipart.MultipartFile;
import org.tourist.dto.SignUpDto;
import org.tourist.entity.Role;
import org.tourist.entity.User;
import org.tourist.repository.UserRepository;
import org.tourist.util.JwtUtil;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final JwtUtil jwtUtil;
    private final ModelMapper modelMapper;
    private final EmailService emailService;


    private final PasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    // Register user
    public SignUpDto register (SignUpDto user) {
        SignUpDto newUser = new SignUpDto();
        newUser.setRole(Role.USER);
        newUser.setEmail(user.getEmail());
        newUser.setPhone(user.getPhone());
        newUser.setName(user.getName());
        newUser.setPassword(passwordEncoder.encode(user.getPassword()));

        // Generate OTP
        String otp = String.valueOf(new Random().nextInt(900000) + 100000);
        newUser.setOtp(otp);
        newUser.setEnabled(false);

        User userEntity = modelMapper.map(newUser, User.class);
       // Save user
        // SignUpDto saved = modelMapper.map(newUser,SignUpDto.class);
        userRepository.save(userEntity);
        emailService.sendOtpEmail(userEntity.getEmail(),otp);
            // TODO: send OTP to email (for now just print in console)
        System.out.println("DEBUG OTP for user " + user.getEmail() + " = " + otp);

        return newUser;
    }

    public SignUpDto createAdmin(SignUpDto signUpDto) {
        signUpDto.setRole(Role.ADMIN);
        signUpDto.setPassword(passwordEncoder.encode(signUpDto.getPassword()));
        signUpDto.setEnabled(true); // Admins are enabled by default

        User user = modelMapper.map(signUpDto, User.class);
        User savedUser = userRepository.save(user);
        return modelMapper.map(savedUser, SignUpDto.class);
    }

    // Verify OTP
    public String verifyOtp(String email, String otp) {
        User user = userRepository.findByEmail(email).orElseThrow(()-> new IllegalArgumentException("Mismatch Email"));
        SignUpDto newUser = modelMapper.map(user,SignUpDto.class);
        if(newUser.getOtp().equals(otp)) {
            newUser.setEnabled(true);
            newUser.setOtp(null); // clear otp
            userRepository.save(modelMapper.map(newUser, User.class));
            // Generate JWT
            return jwtUtil.generateToken(newUser.getEmail(), newUser.getRole());
        }
        throw new RuntimeException("Invalid OTP");
    }

    // Resend OTP
    public void resendOtp(String email) {
        User user = userRepository.findByEmail(email).orElseThrow(()->new IllegalArgumentException("Check Email"));
        SignUpDto newUser = modelMapper.map(user,SignUpDto.class);
        String otp = String.valueOf(new Random().nextInt(900000) + 100000);
        newUser.setOtp(otp);
        userRepository.save(user);
        System.out.println("DEBUG RESEND OTP for " + newUser.getEmail() + " = " + otp);
    }

    // Login
    public String login(String email, String password) {
        User user = userRepository.findByEmail(email).orElseThrow(()-> new IllegalArgumentException("Email not exist"));
        SignUpDto newUser = modelMapper.map(user,SignUpDto.class);
        if(!newUser.isEnabled()) {
            throw new RuntimeException("Account not verified, please verify OTP");
        }
        if(passwordEncoder.matches(password, newUser.getPassword())) {
            return jwtUtil.generateToken(newUser.getEmail(), newUser.getRole());
        }
        throw new RuntimeException("Invalid email/password");
    }

    public SignUpDto getCurrentUser() {
        String email = (String) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        User newUser = userRepository.findByEmail(email).orElseThrow();
        System.out.println(newUser.getId()+"/////"+newUser.getEmail()+"//////////////"+newUser.getPhone()+"//////////////"+newUser.getPassword());
        return modelMapper.map(newUser,SignUpDto.class);
    }

}
