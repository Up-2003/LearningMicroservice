package com.ecommerce.user.service;

import com.ecommerce.user.dto.AuthRequest;
import com.ecommerce.user.dto.AuthResponse;
import com.ecommerce.user.dto.RegisterRequest;
import com.ecommerce.user.dto.UserResponse;

import java.util.Map;

public interface UserService {

    AuthResponse register(RegisterRequest request);

    AuthResponse login(AuthRequest request);

    UserResponse getCurrentUserProfile(String username);

    UserResponse getUserById(Long id);

    Map<String, Object> validateToken(String token);
}
