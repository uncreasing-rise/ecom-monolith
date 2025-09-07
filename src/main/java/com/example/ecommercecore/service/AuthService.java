package com.example.ecommercecore.service;

import com.example.ecommercecore.dto.auth.request.LoginRequest;
import com.example.ecommercecore.dto.auth.request.RegisterRequest;
import com.example.ecommercecore.dto.auth.response.AuthResponse;
import com.example.ecommercecore.dto.auth.response.UserInfoResponse;
import com.example.ecommercecore.entity.User;

/**
 * Interface for authentication-related business logic.
 */
public interface AuthService {

    /**
     * Registers a new user in the system.
     *
     * @param request DTO containing user registration details.
     * @return The newly created User entity.
     */
    User register(RegisterRequest request);

    /**
     * Authenticates a user based on their login credentials.
     *
     * @param request DTO containing login details (email, password).
     * @return The authenticated User entity.
     */
    User authenticate(LoginRequest request);

    /**
     * Refreshes the access token using a valid refresh token.
     *
     * @param refreshToken The refresh token provided by the client.
     * @return An AuthResponse containing a new access token and user info.
     */
    AuthResponse refreshAccessToken(String refreshToken);

    /**
     * Retrieves basic user information based on their email.
     *
     * @param email The user's email.
     * @return A DTO with the user's public information.
     */
    UserInfoResponse getUserInfoByEmail(String email);
}

