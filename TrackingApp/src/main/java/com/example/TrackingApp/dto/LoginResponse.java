package com.example.TrackingApp.dto;


import lombok.*;

@Getter @Setter
@AllArgsConstructor
public class LoginResponse {
    private boolean success;
    private String token;
    private String role;       // ADMIN / USER
    private String redirectUrl; // frontend page to open
}

