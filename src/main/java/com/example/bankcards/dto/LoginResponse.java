package com.example.bankcards.dto;

import lombok.Data;

@Data
public class LoginResponse {
    private String token;
    private String type = "Bearer";
    private String username;
    private java.util.Set<String> roles;
}
