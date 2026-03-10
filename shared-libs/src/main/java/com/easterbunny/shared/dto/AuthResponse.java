package com.easterbunny.shared.dto;

import lombok.Data;
import lombok.Builder;


@Data
@Builder
public class AuthResponse {
    private String token;
    private String username;
    private String role;
    private long expiresIn;
    // opcional: private String message;
}