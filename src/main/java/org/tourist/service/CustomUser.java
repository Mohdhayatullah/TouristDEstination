

package org.tourist.service;

import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.tourist.dto.SignUpDto;
import org.tourist.entity.User;
import org.tourist.repository.UserRepository;

import java.util.Collections;

@Service
@RequiredArgsConstructor
public class CustomUser implements UserDetailsService {

    private final UserRepository userRepository;
    private final ModelMapper modelMapper;

    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        User newUser = userRepository.findByEmail(email)
            .orElseThrow(() -> new UsernameNotFoundException("User  not found with email: " + email));
        SignUpDto user = modelMapper.map(newUser,SignUpDto.class);
        // Return Spring Security User object
        return new org.springframework.security.core.userdetails.User(
            user.getEmail(),
            user.getPassword(),
            user.isEnabled(), // enabled only if verified
            true, // accountNonExpired
            true, // credentialsNonExpired
            true, // accountNonLocked
            Collections.emptyList() // authorities/roles - add if you have roles
        );
    }
}

