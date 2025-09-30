package org.tourist.controller;



import org.springframework.beans.factory.annotation.Autowired;
import org.tourist.dto.LoginDto;
import org.tourist.dto.SignUpDto;
import org.tourist.service.AuthService;
import lombok.*;

import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = "http://127.0.0.1:5500")
@RequiredArgsConstructor
public class AuthController {

    @Autowired
    private AuthService authService;

    @PostMapping("/register")
    public String register(@RequestBody SignUpDto user) {
        System.out.println("I am run");
        authService.register(user);
        return "Registered successfully, please verify OTP sent to email.";
    }

    @PostMapping("/login")
    public String login(@RequestBody LoginDto req) {
        return authService.login(req.getEmail(), req.getPassword());
    }

    @PostMapping("/verify-otp")
    public String verifyOtp(@RequestBody SignUpDto req) {
        return authService.verifyOtp(req.getEmail(), req.getOtp());
    }

    @PostMapping("/resend-otp")
    public String resendOtp(@RequestBody SignUpDto req) {
        authService.resendOtp(req.getEmail());
        return "OTP resent.";
    }

    @GetMapping("/me")
    public SignUpDto me() {
        return authService.getCurrentUser();
    }

}
