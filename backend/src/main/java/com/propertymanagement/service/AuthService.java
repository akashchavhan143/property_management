package com.propertymanagement.service;

import com.propertymanagement.dto.request.SignupRequest;
import com.propertymanagement.dto.request.LoginRequest;
import com.propertymanagement.dto.response.AuthResponse;
import com.propertymanagement.dto.response.UserResponse;
import org.springframework.security.core.Authentication;

public interface AuthService {

    AuthResponse signup(SignupRequest request);

    AuthResponse login(LoginRequest request);

    AuthResponse refreshToken(String email);

    UserResponse getCurrentUser(Authentication authentication);

    void logout(String email);
}
