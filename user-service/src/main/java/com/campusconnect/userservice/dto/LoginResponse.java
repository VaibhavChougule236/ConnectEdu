package com.campusconnect.userservice.dto;
import lombok.Data;

@Data
public class LoginResponse {
    private Long userId;
    private String email;
    private String name;
    private String token;                
}
