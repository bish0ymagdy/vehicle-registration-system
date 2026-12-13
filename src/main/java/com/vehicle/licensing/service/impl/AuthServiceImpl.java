package com.vehicle.licensing.service.impl;

import com.vehicle.licensing.dto.UserDto.UserLoginRequest;
import com.vehicle.licensing.dto.UserDto.UserRegistrationRequest;
import com.vehicle.licensing.dto.UserDto.UserResponse;
import com.vehicle.licensing.mapper.UserMapper;
import com.vehicle.licensing.model.User;
import com.vehicle.licensing.model.security.AuthResponse;
import com.vehicle.licensing.repo.UserRepo;
import com.vehicle.licensing.security.JwtTokenHandler;
import com.vehicle.licensing.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl {

    private final UserService userService;
    private final UserRepo userRepository;
    private final UserMapper userMapper;
    private final JwtTokenHandler tokenHandler;
    private final AuthenticationManager authenticationManager;

    public UserResponse register(UserRegistrationRequest request) {
        return userService.createUser(request);
    }

    public AuthResponse login(UserLoginRequest request) {

        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getEmail(), request.getPassword())
        );

        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new RuntimeException("User not found"));

        String token = tokenHandler.generateTokenFromEmail(user.getEmail());

        return AuthResponse.builder()
                .accessToken(token)
                .tokenType("Bearer")
                .user(userMapper.toResponse(user))
                .build();
    }
}
