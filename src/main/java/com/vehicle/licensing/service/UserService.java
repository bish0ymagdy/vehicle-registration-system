package com.vehicle.licensing.service;

import com.vehicle.licensing.dto.UserDto.UserRegistrationRequest;
import com.vehicle.licensing.dto.UserDto.UserResponse;
import com.vehicle.licensing.dto.UserDto.UserUpdateRequest;
import org.springframework.security.core.userdetails.UserDetailsService;

import java.util.List;

public interface UserService extends UserDetailsService {

    UserResponse createUser(UserRegistrationRequest request);
    UserResponse getUserById(Long id);
    UserResponse getUserByEmail(String email);
    UserResponse getUserByNationalId(String nationalId);
    List<UserResponse> getAllUsers();
    UserResponse updateUser(Long id, UserUpdateRequest request);
    void deleteUser(Long id);

}
